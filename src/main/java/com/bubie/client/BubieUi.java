package com.bubie.client;

import com.bubie.entity.Face;
import com.bubie.entity.Look;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * The look of the bubie.gg windows: a cream casing with a bevel, a dark "screen" inside and amber light.
 * The colours of the casing, slots, buttons and highlights follow the Bubie shown in the window ({@link Theme}),
 * while the Station and Wireless Station keep {@link Theme#DEFAULT}.
 */
public final class BubieUi {
    public static final int RED = 0xFFE86A5A, GREEN = 0xFF8FD18A;
    /** The default (ivory/amber) palette, for windows with no Bubie of their own. */
    public static final int OUTLINE = 0xFF3B3537;
    public static final int CREAM_HI = 0xFFFFF9EE, CREAM = 0xFFF3E7D5, CREAM_SHADE = 0xFFDDCBB2, CREAM_DEEP = 0xFFBFA586;
    public static final int SCREEN = 0xFF2A2629, SCREEN_DEEP = 0xFF1B181E, SCREEN_LINE = 0xFF3A3436;
    public static final int AMBER = 0xFFF4BF69, AMBER_LIGHT = 0xFFFFE6B0, AMBER_DARK = 0xFFC98F3A;
    public static final int INK = 0xFF3B3537, INK_SOFT = 0xFF605B54, DIM = 0xFF9E978C;

    /**
     * Every colour a window draws with, derived from the casing ramp of one Bubie. Precomputed per casing colour,
     * so drawing never allocates. {@link #DEFAULT} is the classic ivory casing with amber light.
     */
    public record Theme(
            int outline,
            int casingHi, int casing, int casingShade, int casingDeep,
            int slotBg, int lockedSlotBg,
            int ink, int inkSoft, int inkMuted,
            int screen, int screenDeep, int screenLine, int screenHover,
            int accentLight, int accent, int accentDark,
            int dim, int stageGrid) {

        public static final Theme DEFAULT = new Theme(
                0xFF3B3537,
                0xFFFFF9EE, 0xFFF3E7D5, 0xFFDDCBB2, 0xFFBFA586,
                0xFFE8DEC9, 0xFFE2D6C2,
                0xFF3B3537, 0xFF605B54, 0xFFBFA586,
                0xFF2A2629, 0xFF1B181E, 0xFF3A3436, 0xFF4A4347,
                0xFFFFE6B0, 0xFFF4BF69, 0xFFC98F3A,
                0xFF9E978C, 0x22F4BF69);

        private static final Theme[] BY_SHELL = new Theme[Look.SHELLS.size()];

        static {
            for (int i = 0; i < BY_SHELL.length; i++) BY_SHELL[i] = i == 0 ? DEFAULT : build(i);
        }

        public static Theme of(Look look) {
            return forShell(look == null ? 0 : look.shell());
        }

        public static Theme forShell(int shell) {
            return BY_SHELL[Math.floorMod(shell, BY_SHELL.length)];
        }

        private static Theme build(int shell) {
            int[] ramp = Look.SHELLS.get(shell).ramp();
            // shell ramps are RGB; every window colour needs an opaque alpha
            int casingHi = 0xFF000000 | ramp[0], casing = 0xFF000000 | ramp[1];
            int casingShade = 0xFF000000 | ramp[2], casingDeep = 0xFF000000 | ramp[3];
            boolean dark = luminance(casing) < 140;
            int outline = dark ? 0xFF1F1C24 : 0xFF3B3537;
            int ink = dark ? 0xFFF3F0F7 : 0xFF3B3537;
            int inkSoft = dark ? 0xFFD2CDD9 : 0xFF605B54;
            int inkMuted = dark ? 0xFFA6A0AE : casingDeep;
            int accentLight, accent, accentDark;
            if (dark) {
                // charcoal: lift the graphite ramp so the buttons stay readable on the dark screen
                accentLight = 0xFFDDD9E3;
                accent = 0xFFB8B2C2;
                accentDark = 0xFF8A8590;
            } else {
                accentLight = 0xFF000000 | ramp[0];
                accent = 0xFF000000 | ramp[1];
                accentDark = 0xFF000000 | ramp[2];
            }
            int slotBg = lerp(casing, casingShade, 0.45F);
            int lockedSlotBg = lerp(casing, casingShade, 0.70F);
            int stageGrid = 0x22000000 | (accent & 0xFFFFFF);
            return new Theme(outline, casingHi, casing, casingShade, casingDeep, slotBg, lockedSlotBg,
                    ink, inkSoft, inkMuted, 0xFF2A2629, 0xFF1B181E, 0xFF3A3436, 0xFF4A4347,
                    accentLight, accent, accentDark, 0xFF9E978C, stageGrid);
        }
    }

    /** Side of the little camera and info buttons, in pixels. */
    public static final int CAM_ICON = 12;

    /** The little "i" info button beside the camera button in the tracker. */
    public static void infoIcon(GuiGraphicsExtractor g, int x, int y, boolean hover) {
        int s = CAM_ICON;
        int fg = hover ? AMBER_LIGHT : AMBER;
        g.fill(x, y, x + s, y + s, hover ? AMBER : SCREEN_DEEP);
        g.fill(x + 1, y + 1, x + s - 1, y + s - 1, SCREEN);
        g.fill(x + 5, y + 2, x + 7, y + 4, fg); // dot of 'i'
        g.fill(x + 5, y + 5, x + 7, y + 9, fg); // stem of 'i'
        g.fill(x + 4, y + 9, x + 8, y + 10, fg); // base serif
    }

    private BubieUi() {
    }

    /** The little camera button used by the tracker rows and by the camera view's close button. */
    public static void camIcon(GuiGraphicsExtractor g, int x, int y, boolean active, boolean hover, boolean live) {
        int cam = CAM_ICON;
        int body = active ? AMBER_LIGHT : live ? (hover ? AMBER_LIGHT : AMBER) : SCREEN_LINE;
        g.fill(x, y, x + cam, y + cam, active ? RED : hover && live ? AMBER : SCREEN_DEEP);
        g.fill(x + 1, y + 1, x + cam - 1, y + cam - 1, SCREEN);
        g.fill(x + 4, y + 2, x + 8, y + 4, body); // viewfinder
        g.fill(x + 2, y + 4, x + 10, y + 10, body); // camera body
        g.fill(x + 5, y + 6, x + 8, y + 9, SCREEN_DEEP); // lens
        if (active) g.fill(x + 9, y + 2, x + 11, y + 4, RED);
    }


    /** The casing: outline, light top-left edge, shaded bottom-right edge, stepped corners. */
    public static void casing(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        casing(g, Theme.DEFAULT, x, y, w, h);
    }

    public static void casing(GuiGraphicsExtractor g, Theme t, int x, int y, int w, int h) {
        g.fill(x + 2, y, x + w - 2, y + h, t.outline());
        g.fill(x, y + 2, x + w, y + h - 2, t.outline());
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, t.outline());
        g.fill(x + 2, y + 1, x + w - 2, y + h - 1, t.casing());
        g.fill(x + 1, y + 2, x + w - 1, y + h - 2, t.casing());
        g.fill(x + 2, y + 2, x + w - 2, y + 3, t.casingHi());
        g.fill(x + 2, y + 2, x + 3, y + h - 2, t.casingHi());
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, t.casingShade());
        g.fill(x + w - 3, y + 2, x + w - 2, y + h - 2, t.casingShade());
    }

    /** The recessed dark screen. */
    public static void screen(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        screen(g, Theme.DEFAULT, x, y, w, h);
    }

    public static void screen(GuiGraphicsExtractor g, Theme t, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, t.casingDeep());
        g.fill(x, y, x + w + 1, y + h + 1, t.casingHi());
        g.fill(x, y, x + w, y + h, t.screen());
        g.fill(x, y, x + w, y + 2, t.screenDeep());
        g.fill(x, y, x + 2, y + h, t.screenDeep());
    }

    /** A slot pocket on the casing. */
    public static void slot(GuiGraphicsExtractor g, int x, int y) {
        slot(g, Theme.DEFAULT, x, y);
    }

    public static void slot(GuiGraphicsExtractor g, Theme t, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, t.casingDeep());
        g.fill(x, y, x + 17, y + 17, t.casingHi());
        g.fill(x, y, x + 16, y + 16, t.slotBg());
    }

    /** A locked slot (needs an SSD). */
    public static void lockedSlot(GuiGraphicsExtractor g, int x, int y) {
        lockedSlot(g, Theme.DEFAULT, x, y);
    }

    public static void lockedSlot(GuiGraphicsExtractor g, Theme t, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, t.casingShade());
        g.fill(x, y, x + 16, y + 16, t.lockedSlotBg());
        for (int i = 0; i < 16; i += 4) g.fill(x + i, y + 15 - i, x + i + 2, y + 16 - i, t.casingDeep());
    }

    public static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, float fraction, int color) {
        bar(g, Theme.DEFAULT, x, y, w, h, fraction, color);
    }

    public static void bar(GuiGraphicsExtractor g, Theme t, int x, int y, int w, int h, float fraction, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, t.outline());
        g.fill(x, y, x + w, y + h, t.screenDeep());
        int filled = Math.round(w * Math.max(0, Math.min(1, fraction)));
        if (filled > 0) {
            g.fill(x, y, x + filled, y + h, color);
            // health and alerts keep a lighter shade of their own colour; the rest use the theme's light
            int shine = color == RED || color == GREEN ? mix(color, 0xFFFFFFFF, 0.45F) : t.accentLight();
            g.fill(x, y, x + filled, y + 1, shine);
        }
    }

    /** A flat button on the dark screen; the active one lights up in the theme's accent. */
    public static void button(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h, Component text, boolean active, boolean hover) {
        button(g, Theme.DEFAULT, font, x, y, w, h, text, active, hover);
    }

    public static void button(GuiGraphicsExtractor g, Theme t, Font font, int x, int y, int w, int h, Component text, boolean active, boolean hover) {
        int bg = active ? t.accent() : hover ? t.screenHover() : t.screenLine();
        g.fill(x, y, x + w, y + h, bg);
        if (!active) g.fill(x, y + h - 1, x + w, y + h, t.screenDeep());
        else g.fill(x, y + h - 1, x + w, y + h, t.accentDark());
        int color = active ? t.screenDeep() : hover ? t.accentLight() : t.accent();
        int tw = font.width(text);
        g.text(font, text, x + (w - tw) / 2, y + (h - 8) / 2, color, false);
    }

    /** Hides or shows the HUD, as F1 does (for screenshots and the trailer). */
    public static void hideHud(net.minecraft.client.Minecraft mc, boolean hidden) {
        if (mc.gui.hud.isHidden() != hidden) mc.gui.hud.toggle();
    }

    /** The Bubie's screen with its face, at any size (scale = GUI pixels per site pixel). */
    public static void face(GuiGraphicsExtractor g, Look look, Face face, int x, int y, int scale) {
        int w = LookTextures.SCREEN_W * scale, h = LookTextures.SCREEN_H * scale;
        g.fill(x - scale, y - scale, x + w + scale, y + h + scale, Theme.DEFAULT.screenDeep());
        g.fill(x, y, x + w, y + h, Theme.DEFAULT.screen());
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, LookTextures.face(look, face, false), x, y,
                LookTextures.SCREEN_X, LookTextures.SCREEN_Y, w, h, LookTextures.SCREEN_W, LookTextures.SCREEN_H,
                LookTextures.FACE_SIZE, LookTextures.FACE_SIZE);
    }

    /** Perceived brightness of an 0xRRGGBB colour. */
    private static int luminance(int rgb) {
        int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
        return (299 * r + 587 * g + 114 * b) / 1000;
    }

    private static int lerp(int a, int b, float t) {
        return 0xFF000000 | mix(a, b, t);
    }

    /** Blends the RGB channels of two colours (alpha ignored). */
    private static int mix(int a, int b, float t) {
        int r = Math.round((a >> 16 & 0xFF) * (1 - t) + (b >> 16 & 0xFF) * t);
        int g = Math.round((a >> 8 & 0xFF) * (1 - t) + (b >> 8 & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
