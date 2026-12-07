package com.bubie.client;

import com.bubie.entity.BubieEntity;
import com.bubie.item.WirelessStationItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;

import javax.annotation.Nullable;

/**
 * Full-screen CRT viewfinder drawn over the Bubie's live POV.
 * Esc or the top-right camera button returns to the Station screen (if opened from it),
 * the Wireless Station tracker (if opened from it), or to the game.
 */
public class BubieCamScreen extends Screen {
    private static final int ARM = 20, T = 3, M = 6, BTN = BubieUi.CAM_ICON;

    @Nullable
    private final InteractionHand hand;
    @Nullable
    private final Screen parent;
    private int ticks;

    public BubieCamScreen(@Nullable InteractionHand hand) {
        this(hand, null);
    }

    public BubieCamScreen(@Nullable InteractionHand hand, @Nullable Screen parent) {
        super(Component.empty());
        this.hand = hand;
        this.parent = parent;
    }

    private int btnX() {
        return width - M - BTN - 4;
    }

    private int btnY() {
        return M + 8;
    }

    /** The feed itself is the background: no blur and no dark tint over the live world. */
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void tick() {
        ticks++;
        if (minecraft == null || minecraft.player == null) {
            leave();
            return;
        }
        BubieCam.tick();
        if (!BubieCam.isActive()) leave();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int w = width, h = height;
        // Subtle 1px outer frame & CRT scanlines
        g.fill(0, 0, w, 1, BubieUi.RED);
        g.fill(0, h - 1, w, h, BubieUi.RED);
        g.fill(0, 0, 1, h, BubieUi.RED);
        g.fill(w - 1, 0, w, h, BubieUi.RED);
        for (int y = 0; y < h; y += 4) g.fill(0, y, w, y + 1, 0x0B000000);

        // Amber viewfinder corner brackets
        g.fill(M, M, M + ARM, M + T, BubieUi.AMBER);
        g.fill(M, M, M + T, M + ARM, BubieUi.AMBER);
        g.fill(w - M - ARM, M, w - M, M + T, BubieUi.AMBER);
        g.fill(w - M - T, M, w - M, M + ARM, BubieUi.AMBER);
        g.fill(M, h - M - T, M + ARM, h - M, BubieUi.AMBER);
        g.fill(M, h - M - ARM, M + T, h - M, BubieUi.AMBER);
        g.fill(w - M - ARM, h - M - T, w - M, h - M, BubieUi.AMBER);
        g.fill(w - M - T, h - M - ARM, w - M, h - M, BubieUi.AMBER);

        // Top-left CRT telemetry tag: LIVE badge + Bubie name + battery %
        boolean blink = (ticks / 12) % 2 == 0;
        int lx = M + 24, ly = M + 5;
        g.fill(lx - 4, ly - 2, lx + 124, ly + 22, 0x881B181E);
        g.text(font, Component.translatable("bubie.ui.cam.live"), lx, ly,
                blink ? BubieUi.RED : BubieUi.AMBER, false);
        BubieEntity bubie = BubieCam.watching();
        if (bubie != null) {
            String name = font.plainSubstrByWidth(bubie.getDisplayName().getString(), 88);
            g.text(font, name, lx, ly + 10, BubieUi.AMBER_LIGHT, false);
            String pct = Math.round(bubie.energyFraction() * 100) + "%";
            g.text(font, pct, lx + 120 - font.width(pct), ly + 10,
                    bubie.energyFraction() < 0.1F ? BubieUi.RED : BubieUi.GREEN, false);
        }

        // Top-right close camera button
        int bx = btnX(), by = btnY();
        boolean hover = mouseX >= bx && mouseX < bx + BTN && mouseY >= by && mouseY < by + BTN;
        g.fill(bx - 1, by - 1, bx + BTN + 1, by + BTN + 1, BubieUi.SCREEN_DEEP);
        BubieUi.camIcon(g, bx, by, true, hover, true);
        if (hover) g.setTooltipForNextFrame(font, Component.translatable("bubie.ui.cam.stop"), mouseX, mouseY);

        // Bottom hint pill
        Component hint = Component.translatable("bubie.ui.cam.hint");
        int hw = font.width(hint);
        int hx = (w - hw) / 2, hy = h - M - 14;
        g.fill(hx - 5, hy - 2, hx + hw + 5, hy + 10, 0x881B181E);
        g.text(font, hint, hx, hy, BubieUi.AMBER_LIGHT, false);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        if (button == 0 && mouseX >= btnX() && mouseX < btnX() + BTN && mouseY >= btnY() && mouseY < btnY() + BTN) {
            if (minecraft != null) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
            leave();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void leave() {
        BubieCam.stop();
        Minecraft mc = Minecraft.getInstance();
        if (parent != null && mc.player != null
                && (!(parent instanceof AbstractContainerScreen<?> container) || mc.player.containerMenu == container.getMenu())) {
            mc.gui.setScreen(parent);
        } else if (hand != null && mc.player != null && WirelessStationItem.link(mc.player.getItemInHand(hand)) != null) {
            mc.gui.setScreen(new TrackerScreen(hand));
        } else {
            mc.gui.setScreen(null);
        }
    }

    @Override
    public void removed() {
        BubieCam.stop();
        super.removed();
    }

    @Override
    public void onClose() {
        leave();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
