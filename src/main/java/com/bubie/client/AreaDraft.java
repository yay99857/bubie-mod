package com.bubie.client;

import com.bubie.entity.BubieEntity;
import com.bubie.entity.JobType;
import com.bubie.entity.WorkArea;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import javax.annotation.Nullable;

/**
 * The work area being drawn in the 3D "Show in world" view: Shift + drag on the ground marks the rectangle, and the
 * depth (or, for the Lumberjack, the height) sets how far it goes down or up from the ground where the drag started.
 * Client only; the result is sent to the server, which checks it again.
 */
public final class AreaDraft {
    /**
     * How a job's area stands around the ground: {@code below} layers from the ground block down (the ground counts),
     * {@code above} blocks over it. One of the two is what the player edits, and {@code key} names it in the view.
     */
    public record Vertical(int below, int above, boolean editsBelow, @Nullable String key) {
        public boolean editable() {
            return key != null;
        }

        public int value() {
            return editsBelow ? below : above;
        }

        public Vertical with(int value) {
            return editsBelow ? new Vertical(value, above, true, key) : new Vertical(below, value, false, key);
        }

        public int fixed() {
            return editsBelow ? above : below;
        }
    }

    /** The defaults are those of the area a job takes around its chest (BubieEntity#areaAround). */
    public static Vertical defaults(JobType job) {
        return switch (job) {
            case QUARRY -> new Vertical(16, 1, true, "bubie.ui.view.depth");
            case DIGGER -> new Vertical(6, 4, true, "bubie.ui.view.depth");
            case MINER -> new Vertical(24, 4, true, "bubie.ui.view.depth");
            case LUMBERJACK -> new Vertical(3, 24, false, "bubie.ui.view.height");
            default -> new Vertical(3, 5, false, null);
        };
    }

    /** Whether a job's area can be drawn here at all (the Builder works around its plan, not an area). */
    public static boolean drawable(JobType job) {
        return job != JobType.BUILDER;
    }

    @Nullable
    private static BlockPos a, b;
    private static int ground;
    private static Vertical vertical = defaults(JobType.COLLECTOR);
    /** The job's usual shape: where a new drag starts unless the player already chose a depth in this view. */
    private static Vertical base = vertical;
    /** Whether the player changed the depth in this view (then a new drag keeps it). */
    private static boolean touched;
    private static int maxSide = 32;
    private static boolean dragging;

    private AreaDraft() {
    }

    /**
     * At the start of the view: the area the Bubie works in now, so the wheel changes its depth right away. That is
     * its marked area, or else the one it takes around its chest or Station (a Quarry's pit in front of the chest);
     * changing the depth of that one marks it.
     */
    public static void begin(BubieEntity bubie, int maxAreaSide) {
        maxSide = Math.max(4, maxAreaSide);
        dragging = false;
        touched = false;
        Vertical v = defaults(bubie.getJob());
        base = v;
        WorkArea marked = bubie.getMarkedArea();
        if (marked == null) marked = bubie.getWorkArea();
        if (marked == null || !drawable(bubie.getJob())) {
            a = b = null;
            vertical = v;
            return;
        }
        a = new BlockPos(marked.min().getX(), 0, marked.min().getZ());
        b = new BlockPos(marked.max().getX(), 0, marked.max().getZ());
        // read the ground and the edited value back from the box, keeping the job's fixed part
        if (v.editsBelow()) {
            ground = marked.max().getY() - v.above();
            vertical = v.with(Math.max(1, ground - marked.min().getY() + 1));
        } else {
            ground = marked.min().getY() + v.below() - 1;
            vertical = v.with(Math.max(1, marked.max().getY() - ground));
        }
        vertical = vertical.with(clampValue(vertical, vertical.value()));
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

    public static Vertical vertical() {
        return vertical;
    }

    public static int maxSide() {
        return maxSide;
    }

    /**
     * Shift + press on a block: a new rectangle starts there, on that block's height, with the job's usual depth (an
     * old area marked with the Clipboard may be only a few blocks deep), unless the player already chose one here.
     */
    public static void press(BlockPos at) {
        a = b = at.atY(0);
        ground = at.getY();
        dragging = true;
        if (!touched) vertical = base.with(clampValue(base, base.value()));
    }

    /** While dragging: the opposite corner follows the mouse, never past the largest side allowed. */
    public static void drag(BlockPos at) {
        if (!dragging || a == null) return;
        int dx = Mth.clamp(at.getX() - a.getX(), -(maxSide - 1), maxSide - 1);
        int dz = Mth.clamp(at.getZ() - a.getZ(), -(maxSide - 1), maxSide - 1);
        b = new BlockPos(a.getX() + dx, 0, a.getZ() + dz);
    }

    public static void release() {
        dragging = false;
    }

    /** One step of the depth (or height) control; returns whether it changed. */
    public static boolean step(int delta) {
        if (!vertical.editable()) return false;
        int next = clampValue(vertical, vertical.value() + delta);
        if (next == vertical.value()) return false;
        vertical = vertical.with(next);
        touched = true;
        return true;
    }

    /** The edited value stays between 1 and what still fits the largest side with the job's fixed part. */
    private static int clampValue(Vertical v, int value) {
        return Mth.clamp(value, 1, Math.max(1, maxSide - v.fixed()));
    }

    /** The box as it would be sent, or null while there is none. */
    @Nullable
    public static WorkArea area() {
        if (a == null || b == null) return null;
        int bottom = ground - vertical.below() + 1, top = ground + vertical.above();
        return WorkArea.of(new BlockPos(a.getX(), bottom, a.getZ()), new BlockPos(b.getX(), top, b.getZ()));
    }
}
