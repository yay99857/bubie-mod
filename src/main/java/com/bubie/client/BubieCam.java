package com.bubie.client;

import com.bubie.Bubie;
import com.bubie.entity.BubieEntity;
import com.bubie.network.StationBubiesPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import javax.annotation.Nullable;

/**
 * The Bubie camera: borrows the game's camera entity (just like spectator mode) so the world is drawn from a loaded
 * Bubie's eyes with zero extra world render, zero server TPS cost, and full shader/Sodium compatibility.
 * <p>
 * The HUD has to go while the feed is up: 26.3 has no {@code Options.hideGui} any more, so the HUD frame is cancelled
 * instead.
 */
@EventBusSubscriber(modid = Bubie.MOD_ID, value = Dist.CLIENT)
public final class BubieCam {
    @Nullable
    private static BubieEntity watching;
    private static boolean active;
    private static float startHealth;

    private BubieCam() {
    }

    public static boolean isActive() {
        return active;
    }

    @Nullable
    public static BubieEntity watching() {
        return watching;
    }

    public static int watchingId() {
        return watching == null ? -1 : watching.getId();
    }

    /** The loaded Bubie for this tracker row, or null when far away, unloaded or in another dimension. */
    @Nullable
    public static BubieEntity find(StationBubiesPayload.Entry entry) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || entry.elsewhere() || entry.id() <= 0) return null;
        Entity entity = mc.level.getEntity(entry.id());
        return entity instanceof BubieEntity bubie && !bubie.isRemoved() ? bubie : null;
    }

    /** Switches the camera to that Bubie's head; returns false when the client does not have it loaded. */
    public static boolean watch(StationBubiesPayload.Entry entry) {
        Minecraft mc = Minecraft.getInstance();
        BubieEntity bubie = find(entry);
        if (bubie == null || mc.player == null) {
            stop();
            return false;
        }
        active = true;
        watching = bubie;
        startHealth = mc.player.getHealth();
        mc.setCameraEntity(bubie);
        return true;
    }

    /** Restores the player's own eyes. Safe to call when not watching. */
    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        boolean was = active;
        active = false;
        watching = null;
        if (!was) return;
        if (mc.player != null) mc.setCameraEntity(mc.player);
    }

    /** Drops the feed if the Bubie unloads/disappears or if the player takes damage. */
    public static void tick() {
        if (!active || watching == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || watching.isRemoved() || watching.level() != mc.level
                || mc.player.getHealth() < startHealth) {
            stop();
        } else {
            startHealth = mc.player.getHealth();
        }
    }

    /** While the feed is up the HUD would sit on top of the Bubie's own screen: skip that frame. */
    @SubscribeEvent
    static void onHud(RenderGuiEvent.Pre event) {
        if (active) event.setCanceled(true);
    }

    /** The camera overlay's own HUD (the title and its close button). */
    static void drawHud(GuiGraphicsExtractor g) {
    }
}
