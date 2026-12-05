package com.bubie.entity.ai;

import com.bubie.entity.BubieEntity;
import com.bubie.entity.Mode;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * WORK mode: hands every tick to the job runner. It also runs the one-shot trip home that the menu's deliver button
 * starts, so a following or staying Bubie can go and unload without the owner changing its mode.
 */
public class WorkGoal extends Goal {
    private final BubieEntity bubie;

    public WorkGoal(BubieEntity bubie) {
        this.bubie = bubie;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return bubie.getMode() == Mode.WORK || bubie.runner().isDelivering();
    }

    @Override
    /** Higher priority than following: it takes the move flags for the length of the trip. */
    public boolean canContinueToUse() {
        return bubie.getMode() == Mode.WORK || bubie.runner().isDelivering();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        bubie.runner().tick();
    }

    @Override
    public void stop() {
        bubie.runner().pause();
    }
}
