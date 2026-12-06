package com.bubie.client;

import com.bubie.entity.BubieEntity;
import com.bubie.entity.JobType;
import com.bubie.entity.MineMode;
import com.bubie.entity.WorkArea;
import com.bubie.job.TunnelPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * The work area being drawn in the 3D "Show in world" view (Shift + drag on the ground). Two shapes:
 * <ul>
 *   <li>a <b>box</b> around the ground where the drag started, in the job's usual shape; only the pit jobs (Quarry,
 *   Digger) let the wheel change how deep it goes, the one thing a rectangle on the ground can't show;</li>
 *   <li>a Miner's <b>tunnel</b>: the drag goes from the entrance to the far end (its direction is the tunnel's), its
 *   width is how far the branches reach, and the wheel sets the height (Y) the tunnel is dug at.</li>
 * </ul>
 * Client only; the result is sent to the server, which checks it again.
 */
public final class AreaDraft {
    /**
     * How a job's box stands around the ground: {@code below} layers from the ground block down (the ground counts),
     * {@code above} blocks over it. When {@code key} is set the wheel changes {@code below} (the depth).
     */
    public record Vertical(int below, int above, @Nullable String key) {
        public boolean editable() {
            return key != null;
        }

        public Vertical withBelow(int value) {
            return new Vertical(value, above, key);
        }
    }

    /** The defaults are those of the area a job takes around its chest (BubieEntity#areaAround). */
    public static Vertical defaults(JobType job) {
        return switch (job) {
            case QUARRY -> new Vertical(16, 1, "bubie.ui.view.depth");
            case DIGGER -> new Vertical(6, 4, "bubie.ui.view.depth");
            // a Lumberjack fells whole trees from their bottom log, however tall: the height changes nothing
            case LUMBERJACK -> new Vertical(3, 24, null);
            // the Vein Miner looks for open ores in caves: a big box, nothing to tune
            case MINER -> new Vertical(24, 4, null);
            default -> new Vertical(3, 5, null);
        };
    }

    /** Whether a job's area can be drawn here at all (the Builder works around its plan, not an area). */
    public static boolean drawable(JobType job) {
        return job != JobType.BUILDER && job.works();
    }

    /** A new tunnel starts this many blocks under the ground where the drag started, as the old Miner area did. */
    private static final int TUNNEL_BELOW = 24;

    @Nullable
    private static BlockPos a, b;
    private static int ground;
    private static Vertical vertical = defaults(JobType.COLLECTOR);
    private static Vertical base = vertical;
    private static boolean tunnel;
    private static int tunnelY, minY = -64, maxY = 320;
    @Nullable
    private static Direction tunnelDir;
    /** Whether the player changed the depth or the tunnel's height in this view (then a new drag keeps it). */
    private static boolean touched;
    private static int maxSide = 32;
    private static boolean dragging;

    private AreaDraft() {
    }

    /**
     * At the start of the view: the area the Bubie works in now, so the wheel changes it right away. That is its marked
     * area, or else the one it takes around its chest or Station; changing that one marks it.
     */
    public static void begin(BubieEntity bubie, int maxAreaSide) {
        maxSide = Math.max(4, maxAreaSide);
        dragging = false;
        touched = false;
        JobType job = bubie.getJob();
        tunnel = job == JobType.MINER && bubie.getMineMode() == MineMode.TUNNEL;
        Level level = bubie.level();
        minY = level.getMinBuildHeight() + 1;
        maxY = level.getMaxBuildHeight() - 2;
        base = vertical = defaults(job);
        tunnelDir = bubie.getTunnelDir();
        WorkArea current = bubie.getMarkedArea();
        if (current == null) current = bubie.getWorkArea();
        if (current == null || !drawable(job)) {
            a = b = null;
            return;
        }
        a = new BlockPos(current.min().getX(), 0, current.min().getZ());
        b = new BlockPos(current.max().getX(), 0, current.max().getZ());
        if (tunnel) {
            tunnelY = Mth.clamp(current.min().getY(), minY, maxY);
            ground = tunnelY + TUNNEL_BELOW;
            // the drawn corners follow the tunnel's way, so a new drag and this one read the same
            if (tunnelDir != null && tunnelDir.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
                BlockPos swap = a;
                a = b;
                b = swap;
            }
            return;
        }
        // read the ground and the depth back from the box, keeping the job's part above the ground
        ground = current.max().getY() - vertical.above();
        vertical = vertical.withBelow(Math.max(1, ground - current.min().getY() + 1));
        if (vertical.editable()) vertical = vertical.withBelow(clampBelow(vertical.below()));
    }

    public static void end() {
        a = b = null;
        dragging = false;
    }

    public static boolean exists() {
        return a != null && b != null;
    }

    public static boolean dragging() {
        return dragging;
    }

    public static boolean isTunnel() {
        return tunnel;
    }

    /** Whether the wheel (and the corner's − and +) changes this area: a pit's depth, or a tunnel's height. */
    public static boolean editable() {
        return tunnel || vertical.editable();
    }

    /** The name of what the wheel changes, or null. */
    @Nullable
    public static String key() {
        return tunnel ? "bubie.ui.view.tunnel_y" : vertical.key();
    }

    /** What the wheel changes: the depth in layers, or the tunnel's Y. */
    public static int value() {
        return tunnel ? tunnelY : vertical.below();
    }

    @Nullable
    public static Direction tunnelDir() {
        return tunnel ? tunnelDir : null;
    }

    public static int maxSide() {
        return maxSide;
    }

    /** Shift + press on a block: a new area starts there, on that block's height. */
    public static void press(BlockPos at) {
        a = b = at.atY(0);
        ground = at.getY();
        dragging = true;
        if (touched) return;
        if (tunnel) {
            tunnelY = Mth.clamp(ground - TUNNEL_BELOW, minY, maxY);
        } else {
            vertical = base;
            if (vertical.editable()) vertical = vertical.withBelow(clampBelow(vertical.below()));
        }
    }

    /** While dragging: the opposite corner follows the mouse, never past the largest side allowed. */
    public static void drag(BlockPos at) {
        if (!dragging || a == null) return;
        int dx = Mth.clamp(at.getX() - a.getX(), -(maxSide - 1), maxSide - 1);
        int dz = Mth.clamp(at.getZ() - a.getZ(), -(maxSide - 1), maxSide - 1);
        b = new BlockPos(a.getX() + dx, 0, a.getZ() + dz);
        if (tunnel) tunnelDir = TunnelPlan.dragDirection(a, b);
    }

    public static void release() {
        dragging = false;
    }

    /** One step of the wheel (or of − and +); returns whether it changed. */
    public static boolean step(int delta) {
        if (tunnel) {
            int next = Mth.clamp(tunnelY + delta, minY, maxY);
            if (next == tunnelY) return false;
            tunnelY = next;
        } else {
            if (!vertical.editable()) return false;
            int next = clampBelow(vertical.below() + delta);
            if (next == vertical.below()) return false;
            vertical = vertical.withBelow(next);
        }
        touched = true;
        return true;
    }

    /** The depth stays between 1 and what still fits the largest side with the part above the ground. */
    private static int clampBelow(int value) {
        return Mth.clamp(value, 1, Math.max(1, maxSide - vertical.above()));
    }

    /** The box as it would be sent, or null while there is none. A tunnel's box is the tunnel itself: 2 high. */
    @Nullable
    public static WorkArea area() {
        if (a == null || b == null) return null;
        int bottom = tunnel ? tunnelY : ground - vertical.below() + 1;
        int top = tunnel ? tunnelY + 1 : ground + vertical.above();
        return WorkArea.of(new BlockPos(a.getX(), bottom, a.getZ()), new BlockPos(b.getX(), top, b.getZ()));
    }

    /** The tunnel as it would be dug, or null when this is not a tunnel. */
    @Nullable
    public static TunnelPlan plan() {
        WorkArea area = area();
        return tunnel && area != null ? TunnelPlan.of(area, tunnelDir) : null;
    }

    /**
     * What is most common at a tunnel's height in the Overworld (Minecraft's ore distribution since 1.18), so a
     * height means something; null elsewhere.
     */
    @Nullable
    public static Component oreHint(Level level) {
        if (!tunnel || level.dimension() != Level.OVERWORLD) return null;
        String ore = tunnelY <= -40 ? "deep" : tunnelY <= -8 ? "gold" : tunnelY <= 8 ? "lapis"
                : tunnelY <= 32 ? "iron" : tunnelY <= 64 ? "copper" : "coal";
        return Component.translatable("bubie.ui.view.ores." + ore);
    }
}
