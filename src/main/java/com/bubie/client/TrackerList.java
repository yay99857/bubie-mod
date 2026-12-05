package com.bubie.client;

import com.bubie.entity.Face;
import com.bubie.entity.JobType;
import com.bubie.entity.Look;
import com.bubie.entity.Mode;
import com.bubie.entity.Status;
import com.bubie.network.StationBubiesPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

/**
 * The tracker: one row per Bubie of a Station with its face, job/status, distance/direction, battery, and
 * action icons ("i" read-only info + camera live POV). Shared by {@link StationScreen} and {@link TrackerScreen}.
 */
public final class TrackerList {
    public static final int ROW = 46;
    public static final int CAM = BubieUi.CAM_ICON;
    private static final int BTN_GAP = 2;
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    private TrackerList() {
    }

    /** A row action button hit box collected while drawing so the screen can hit-test it. */
    public record RowHit(int x, int y, int w, int h, StationBubiesPayload.Entry entry) {
        public boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    /** Action column state passed by screens that support Info ("i") and live Bubie POV camera buttons. */
    public record ActionColumn(int mouseX, int mouseY, int watchingId, Set<Integer> live,
                               List<RowHit> camHits, List<RowHit> infoHits) {
    }

    /** How far the list can be scrolled, in pixels. */
    public static int maxScroll(List<StationBubiesPayload.Entry> list, int h) {
        return Math.max(0, list.size() * ROW - h);
    }

    public static void draw(GuiGraphics g, Font font, int x, int y, int w, int h, List<StationBubiesPayload.Entry> list, int scroll) {
        draw(g, font, x, y, w, h, list, scroll, null);
    }

    public static void draw(GuiGraphics g, Font font, int x, int y, int w, int h, List<StationBubiesPayload.Entry> list, int scroll,
                            @Nullable ActionColumn actions) {
        if (list.isEmpty()) {
            int ty = y;
            for (FormattedCharSequence line : font.split(Component.translatable("bubie.ui.station.none"), w)) {
                g.drawString(font, line, x, ty, BubieUi.DIM, false);
                ty += 10;
            }
            return;
        }
        Player player = Minecraft.getInstance().player;
        int max = maxScroll(list, h);
        boolean bar = max > 0;
        int rw = bar ? w - 5 : w;
        g.enableScissor(x, y, x + w, y + h);
        int ry = y - scroll;
        for (int i = 0; i < list.size(); i++) {
            StationBubiesPayload.Entry e = list.get(i);
            if (ry + ROW > y && ry < y + h) {
                row(g, font, x, ry, rw, y, y + h, e, player, actions);
                if (i + 1 < list.size()) g.fill(x, ry + ROW - 2, x + rw, ry + ROW - 1, BubieUi.SCREEN_LINE);
            }
            ry += ROW;
        }
        g.disableScissor();
        if (bar) {
            int total = list.size() * ROW, knob = Math.max(12, h * h / total), ky = y + (h - knob) * scroll / max;
            g.fill(x + w - 3, y, x + w - 1, y + h, BubieUi.SCREEN_DEEP);
            g.fill(x + w - 3, ky, x + w - 1, ky + knob, BubieUi.AMBER);
        }
    }

    private static void row(GuiGraphics g, Font font, int x, int y, int w, int clipTop, int clipBottom,
                            StationBubiesPayload.Entry e, Player player, @Nullable ActionColumn actions) {
        Status status = Status.byId(e.status());
        Look look = Look.unpack(e.look());
        BubieUi.Theme theme = BubieUi.Theme.of(look);
        BubieUi.face(g, look, Face.byId(e.face()), x, y + 2, 1);

        int actionStrip = actions == null ? 0 : (CAM * 2 + BTN_GAP + 4);
        int topTextW = w;
        int lowerTextW = w - actionStrip;
        int tx = x + LookTextures.SCREEN_W + 4, tw = topTextW - LookTextures.SCREEN_W - 4;

        // Distance and compass arrow relative to player facing (top right, above the action buttons)
        Component far = Component.translatable("bubie.ui.tracker.elsewhere");
        BlockPos pos = e.blockPos();
        if (!e.elsewhere() && player != null) {
            double dx = pos.getX() + 0.5 - player.getX(), dz = pos.getZ() + 0.5 - player.getZ();
            double dy = pos.getY() - player.getY();
            int blocks = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
            float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - player.getYRot());
            String arrow = blocks < 2 ? "•" : ARROWS[Math.floorMod(Math.round(turn / 45.0F), 8)];
            far = Component.literal(arrow + " ").append(Component.translatable("bubie.ui.tracker.distance", blocks));
        }
        int fw = e.elsewhere() ? 0 : font.width(far);
        g.drawString(font, font.plainSubstrByWidth(e.name(), Math.max(8, tw - fw - 3)), tx, y, theme.accentLight(), false);
        if (!e.elsewhere()) g.drawString(font, far, x + topTextW - fw, y, theme.accent(), false);

        Component doing = e.job() >= 0 ? Component.translatable(JobType.byId(e.job()).key())
                : Component.translatable(Mode.byId(-1 - e.job()).key());
        g.drawString(font, font.plainSubstrByWidth(doing.getString(), Math.max(8, tw)), tx, y + 9, theme.accent(), false);
        g.drawString(font, font.plainSubstrByWidth(Component.translatable(status.key()).getString(), Math.max(12, lowerTextW)),
                x, y + 19, status.problem ? BubieUi.RED : BubieUi.DIM, false);
        String where = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        if (e.elsewhere()) where = where + " (" + far.getString() + ")";
        g.drawString(font, font.plainSubstrByWidth(where, Math.max(12, lowerTextW)), x, y + 29, BubieUi.DIM, false);
        BubieUi.bar(g, theme, x, y + 40, w, 2, e.energy() / 100F, e.energy() < 10 ? BubieUi.RED : theme.accent());
        if (actions == null) return;

        int by = y + 22;
        boolean visible = by >= clipTop && by + CAM <= clipBottom;
        int camX = x + w - CAM;
        int infoX = camX - CAM - BTN_GAP;

        boolean infoHover = visible && actions.mouseX() >= infoX && actions.mouseX() < infoX + CAM
                && actions.mouseY() >= by && actions.mouseY() < by + CAM;
        BubieUi.infoIcon(g, infoX, by, infoHover);
        if (visible) actions.infoHits().add(new RowHit(infoX, by, CAM, CAM, e));

        boolean active = e.id() == actions.watchingId();
        boolean live = actions.live().contains(e.id());
        boolean camHover = visible && actions.mouseX() >= camX && actions.mouseX() < camX + CAM
                && actions.mouseY() >= by && actions.mouseY() < by + CAM;
        BubieUi.camIcon(g, camX, by, active, camHover, live);
        if (visible) actions.camHits().add(new RowHit(camX, by, CAM, CAM, e));
    }
}
