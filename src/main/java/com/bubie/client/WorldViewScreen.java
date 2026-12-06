package com.bubie.client;

import com.bubie.entity.BubieEntity;
import com.bubie.job.WorldTargets;
import com.bubie.network.PickTargetPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;

/**
 * "Show in world": the camera leaves the player's head and orbits the Bubie's area ({@link OrbitCamera}). Dragging
 * turns it, the wheel zooms, a click on a chest or a Bubie Station makes it the Bubie's chest or home, and Esc flies
 * back. Drawn over the live world, in the same CRT viewfinder as the Bubie Cam.
 */
public class WorldViewScreen extends Screen {
    private static final int ARM = 20, T = 3, M = 6;
    /** A press that moves less than this (in GUI pixels) is a click, not a drag. */
    private static final double CLICK_SLOP = 3.0;

    private final BubieEntity bubie;
    private boolean started;
    private double pressX, pressY, dragged;
    private boolean pressing;
    private int mouseX, mouseY;

    public WorldViewScreen(BubieEntity bubie) {
        super(Component.translatable("bubie.ui.show"));
        this.bubie = bubie;
    }

    @Override
    protected void init() {
        if (!started) {
            started = true;
            OrbitCamera.start(bubie);
        }
    }

    @Override
    public void tick() {
        if (started && !OrbitCamera.isActive() && minecraft != null) minecraft.setScreen(null);
    }

    /** The live world is the background: no blur, no tint. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        if (!pressing || dragged < CLICK_SLOP) OrbitCamera.pick(mouseX, mouseY, width, height);
        super.render(g, mouseX, mouseY, partialTick);
        int w = width, h = height;
        for (int y = 0; y < h; y += 4) g.fill(0, y, w, y + 1, 0x0B000000);
        corners(g, w, h);
        if (OrbitCamera.phase() == OrbitCamera.Phase.IN) return;

        // top left: whose view this is, and its chest and home as the server has them (synced, so a click shows here)
        int x = M + 24, y = M + 5;
        Component chest = place("bubie.ui.view.chest", bubie.getChest());
        Component home = place("bubie.ui.view.home", bubie.getHome());
        int cardW = Math.max(110, Math.max(font.width(chest), font.width(home)) + 8);
        g.fill(x - 4, y - 2, x + cardW - 4, y + 32, 0x881B181E);
        String name = font.plainSubstrByWidth(bubie.getDisplayName().getString(), cardW - 8);
        g.drawString(font, name, x, y, BubieUi.AMBER, false);
        g.drawString(font, chest, x, y + 11, bubie.getChest() == null ? BubieUi.AMBER_DARK : 0xFF5CBFBF, false);
        g.drawString(font, home, x, y + 21, bubie.getHome() == null ? BubieUi.AMBER_DARK : BubieUi.AMBER_LIGHT, false);

        // next to the cursor: what a click would do
        if (OrbitCamera.phase() == OrbitCamera.Phase.ORBIT && OrbitCamera.hovered() != null && OrbitCamera.hoveredKind() >= 0
                && (!pressing || dragged < CLICK_SLOP)) {
            Component tip = !OrbitCamera.inReach() ? Component.translatable("bubie.ui.view.too_far")
                    : Component.translatable(OrbitCamera.hoveredKind() == WorldTargets.HOME ? "bubie.ui.view.pick_home" : "bubie.ui.view.pick_chest");
            int tw = font.width(tip);
            int tx = Math.min(mouseX + 12, w - tw - 6), ty = Math.max(mouseY - 14, 4);
            g.fill(tx - 4, ty - 2, tx + tw + 4, ty + 10, 0xCC1B181E);
            g.drawString(font, tip, tx, ty, OrbitCamera.inReach() ? BubieUi.AMBER_LIGHT : BubieUi.RED, false);
        }

        // bottom: how it works
        Component hint = Component.translatable("bubie.ui.view.hint");
        int hw = font.width(hint);
        int hx = (w - hw) / 2, hy = h - M - 14;
        g.fill(hx - 5, hy - 2, hx + hw + 5, hy + 10, 0x881B181E);
        g.drawString(font, hint, hx, hy, BubieUi.AMBER_LIGHT, false);
    }

    private static Component place(String key, @Nullable BlockPos pos) {
        return Component.translatable(key, pos == null ? Component.translatable("bubie.ui.view.none")
                : Component.literal(pos.getX() + " " + pos.getY() + " " + pos.getZ()));
    }

    private void corners(GuiGraphics g, int w, int h) {
        int c = BubieUi.AMBER;
        g.fill(M, M, M + ARM, M + T, c);
        g.fill(M, M, M + T, M + ARM, c);
        g.fill(w - M - ARM, M, w - M, M + T, c);
        g.fill(w - M - T, M, w - M, M + ARM, c);
        g.fill(M, h - M - T, M + ARM, h - M, c);
        g.fill(M, h - M - ARM, M + T, h - M, c);
        g.fill(w - M - ARM, h - M - T, w - M, h - M, c);
        g.fill(w - M - T, h - M - ARM, w - M, h - M, c);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            pressing = true;
            pressX = mx;
            pressY = my;
            dragged = 0;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0 && pressing) {
            dragged = Math.max(dragged, Math.hypot(mx - pressX, my - pressY));
            if (dragged >= CLICK_SLOP) OrbitCamera.rotate(dx, dy);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0 && pressing) {
            pressing = false;
            if (dragged < CLICK_SLOP) choose();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        OrbitCamera.zoom(scrollY);
        return true;
    }

    /** A click on a chest or a Station: the server checks it again and the card above shows the result. */
    private void choose() {
        if (minecraft == null || OrbitCamera.phase() != OrbitCamera.Phase.ORBIT) return;
        BlockPos at = OrbitCamera.hovered();
        int kind = OrbitCamera.hoveredKind();
        if (at == null || kind < 0) return;
        if (!OrbitCamera.inReach()) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F));
            return;
        }
        PacketDistributor.sendToServer(new PickTargetPayload(bubie.getId(), kind, at));
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    /** Esc flies back to the player's eyes first; the screen closes itself when the camera is home. */
    @Override
    public void onClose() {
        OrbitCamera.leave();
        if (!OrbitCamera.isActive() && minecraft != null) minecraft.setScreen(null);
    }

    @Override
    public void removed() {
        OrbitCamera.stop();
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
