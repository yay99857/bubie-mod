package com.bubie.job;

import com.bubie.Bubie;
import com.bubie.entity.BubieEntity;
import com.bubie.entity.Face;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * Picking a Bubie's chest or home by clicking a block in the 3D "Show in world" view. The same rules as the Clipboard
 * (a Bubie Station is a home, any block with an item handler is a chest) and as the menu (only who may command it,
 * from at most 12 blocks away). The client's choice of kind is checked again here.
 */
public final class WorldTargets {
    public static final int CHEST = 0, HOME = 1;
    /** How far the clicked block may be from the Bubie, at least (a bigger allowed area raises it). */
    private static final int MIN_REACH = 48;

    public enum Result { CHEST_SET, HOME_SET, NOT_ALLOWED, OTHER_DIMENSION, TOO_FAR, NOT_CONTAINER, NOT_STATION }

    private WorldTargets() {
    }

    public static Result apply(ServerPlayer player, BubieEntity bubie, int kind, BlockPos pos) {
        if (!bubie.canCommand(player) || bubie.distanceToSqr(player) > 12 * 12) return Result.NOT_ALLOWED;
        Level level = bubie.level();
        if (player.level() != level) return Result.OTHER_DIMENSION;
        int reach = Math.max(MIN_REACH, bubie.maxAreaSide());
        if (!level.isLoaded(pos) || pos.distToCenterSqr(bubie.position()) > (double) reach * reach) return Result.TOO_FAR;
        Result result;
        if (kind == HOME) {
            if (!level.getBlockState(pos).is(Bubie.STATION.get())) return Result.NOT_STATION;
            bubie.setHome(pos);
            result = Result.HOME_SET;
        } else if (kind == CHEST) {
            if (level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null) == null) return Result.NOT_CONTAINER;
            bubie.setChest(pos);
            result = Result.CHEST_SET;
        } else {
            return Result.NOT_CONTAINER;
        }
        bubie.showMood(Face.HAPPY, 40);
        bubie.playSound(SoundEvents.NOTE_BLOCK_BIT.value(), 0.8F, 1.8F);
        return result;
    }
}
