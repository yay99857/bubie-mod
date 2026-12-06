package com.bubie.entity.ai;

import com.bubie.Bubie;
import com.bubie.BubieConfig;
import com.bubie.entity.BubieEntity;
import com.bubie.entity.JobType;
import com.bubie.entity.Mode;
import com.bubie.entity.Status;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * A working Bubie with a station goes home when its battery is low, at night (if the server allows it) or when it has
 * nothing to do and is not full: an idle Bubie might as well top up instead of standing in the field. It stays there
 * until it is charged (and it is day again). The station does the charging.
 */
public class RestGoal extends Goal {
    /** Below this it comes home to charge. */
    private static final float COME_HOME = 0.1F;
    /** An idle Bubie tops up when it is under this. */
    private static final float TOP_UP_BELOW = 0.80F;
    /** It is done charging at this. */
    private static final float CHARGED = 0.95F;
    /** A station that has not moved the needle for this long is out of fuel: let the Bubie go back to work. */
    private static final int NO_POWER_TICKS = 100;
    /** Cooldown before retrying an unpowered station for charging/top-up. */
    private static final int NO_POWER_COOLDOWN = 400;

    private final BubieEntity bubie;
    private BlockPos home;
    private int ticks, lastEnergy, sameEnergyTicks;
    private long noPowerUntil;

    public RestGoal(BubieEntity bubie) {
        this.bubie = bubie;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean lowBattery(float below) {
        return BubieConfig.REQUIRE_ENERGY.get() && bubie.energyFraction() < below;
    }

    private boolean night() {
        // the Guard's work is the night
        return BubieConfig.REST_AT_NIGHT.get() && bubie.level().isNight() && bubie.getJob() != JobType.GUARD && !bubie.isDummy();
    }

    /** With a Station (in this world) to charge at. */
    private boolean homeExists() {
        BlockPos h = bubie.getHome();
        return h != null && bubie.isHomeInThisDimension() && bubie.level().isLoaded(h)
                && bubie.level().getBlockState(h).is(Bubie.STATION.get());
    }

    /** Nothing left to do and not full: worth a trip to the station. */
    private boolean idleNeedsTopUp() {
        if (!BubieConfig.REQUIRE_ENERGY.get()) return false;
        Status s = bubie.getStatus();
        return (s == Status.NOTHING_TO_DO || s == Status.DONE) && bubie.energyFraction() < TOP_UP_BELOW;
    }

    @Override
    public boolean canUse() {
        if (bubie.getMode() != Mode.WORK || !homeExists()) return false;
        if (night()) return true;
        if (bubie.level().getGameTime() < noPowerUntil) return false;
        return lowBattery(COME_HOME) || idleNeedsTopUp();
    }

    @Override
    public boolean canContinueToUse() {
        if (bubie.getMode() != Mode.WORK || !homeExists()) return false;
        if (bubie.energyFraction() < CHARGED) {
            // a station with no fuel can't charge it: back off before retrying instead of oscillating every tick
            if (sameEnergyTicks > NO_POWER_TICKS) {
                if (bubie.getEnergy() == 0) return true; // dead battery: stay here showing NO_ENERGY
                noPowerUntil = bubie.level().getGameTime() + NO_POWER_COOLDOWN;
                return false;
            }
            return true;
        }
        return night();
    }

    @Override
    public void start() {
        home = bubie.getHome();
        ticks = 0;
        sameEnergyTicks = 0;
        lastEnergy = bubie.getEnergy();
        bubie.runner().pause();
    }

    @Override
    public void stop() {
        bubie.getNavigation().stop();
        // fully charged at home: a good stretch before going back to work
        if (home != null && bubie.energyFraction() >= CHARGED
                && bubie.distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) <= 3 * 3) {
            bubie.playGesture(com.bubie.entity.Gesture.STRETCH);
        }
    }

    @Override
    public void tick() {
        ticks++;
        double dist = bubie.distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        if (dist > 2.6 * 2.6) {
            bubie.setStatus(Status.GOING_HOME);
            if (ticks % 20 == 1) bubie.getNavigation().moveTo(bubie.getNavigation().createPath(home, 1), 1.0);
            if (ticks > 400 && BubieConfig.TELEPORT_WHEN_STUCK.get()) {
                bubie.teleportNear(home);
                ticks = 0;
            }
            return;
        }
        bubie.getNavigation().stop();
        bubie.getLookControl().setLookAt(home.getX() + 0.5, home.getY() + 0.5, home.getZ() + 0.5);
        int energy = bubie.getEnergy();
        if (energy != lastEnergy) {
            sameEnergyTicks = 0;
            lastEnergy = energy;
        } else {
            sameEnergyTicks++;
        }
        if (lowBattery(CHARGED)) {
            // A station without power: say so instead of sleeping forever.
            bubie.setStatus(energy == 0 && sameEnergyTicks > NO_POWER_TICKS ? Status.NO_ENERGY : Status.CHARGING);
        } else {
            bubie.setStatus(Status.RESTING);
        }
    }
}
