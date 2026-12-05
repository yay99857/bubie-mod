package com.bubie.menu;

import com.bubie.Bubie;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps a far-away Station's chunk loaded while a player refuels it from the Wireless Station, so what goes into the
 * slot is saved with the Station. One chunk per player, let go when the menu closes or the player leaves.
 */
public final class WirelessChunks {
    /** No menu survives a restart: any ticket found at load is left over. */
    public static final TicketController CONTROLLER = new TicketController(Bubie.id("wireless_fuel"),
            (level, helper) -> helper.getEntityTickets().keySet().forEach(helper::removeAllTickets));

    private record Held(ServerLevel level, int cx, int cz) {
    }

    private static final Map<UUID, Held> HELD = new ConcurrentHashMap<>();

    private WirelessChunks() {
    }

    public static void register(RegisterTicketControllersEvent event) {
        event.register(CONTROLLER);
    }

    /** Loads the Station's chunk now and keeps it loaded for this player. */
    public static void hold(Player player, ServerLevel level, BlockPos station) {
        release(player);
        int cx = station.getX() >> 4, cz = station.getZ() >> 4;
        CONTROLLER.forceChunk(level, player.getUUID(), cx, cz, true, false);
        HELD.put(player.getUUID(), new Held(level, cx, cz));
        level.getChunk(cx, cz); // there now, not a few ticks later
    }

    public static void release(Player player) {
        Held held = HELD.remove(player.getUUID());
        if (held != null) CONTROLLER.forceChunk(held.level(), player.getUUID(), held.cx(), held.cz(), false, false);
    }

    /** Whether a player is holding a Station's chunk open (for the tests). */
    public static boolean holding(Player player) {
        return HELD.containsKey(player.getUUID());
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        release(event.getEntity());
    }
}
