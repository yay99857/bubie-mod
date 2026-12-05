package com.bubie.client;

import com.bubie.Bubie;
import com.bubie.entity.BubieEntity;
import com.bubie.network.StationBubiesPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

/**
 * The Bubie camera: borrows the game's camera entity (just like spectator mode) so the world is drawn from a loaded
 * Bubie's eyes with zero extra world render, zero server TPS cost, and full shader/Sodium compatibility.
 * <p>
 * The HUD goes away while the feed is up: 26.3 has no {@code Options.hideGui} any more, so this flips the same flag the
 * F1 key does and puts it back afterwards.
 */
public final class BubieCam {
    @Nullable
    private static BubieEntity watching;
    private static boolean active;
    private static boolean wasHudHidden;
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
        if (!active) wasHudHidden = mc.gui.hud.isHidden();
        active = true;
        watching = bubie;
        startHealth = mc.player.getHealth();
        BubieUi.hideHud(mc, true);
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
        BubieUi.hideHud(mc, wasHudHidden);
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
}
