package com.bubie.entity.ai;

import com.bubie.entity.BubieEntity;
import com.bubie.entity.Face;
import com.bubie.entity.Mode;
import com.bubie.entity.Status;
import com.bubie.job.BlockBreaker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;
import java.util.EnumSet;

/** FOLLOW mode: keeps close to the owner and teleports to them when left far behind, like a pet. */
public class FollowOwnerGoal extends Goal {
    private static final double START = 3.5, STOP = 2.0, TELEPORT = 20.0;
    private final BubieEntity bubie;
    private LivingEntity owner;
    private int recalc;
    /** Ticks before the next torch check: a look at the light once a second, not every tick. */
    private int torchCooldown;

    public FollowOwnerGoal(BubieEntity bubie) {
        this.bubie = bubie;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (bubie.getMode() != Mode.FOLLOW) return false;
        LivingEntity o = bubie.getOwner();
        if (o == null || !o.isAlive() || o.isSpectator()) return false;
        if (bubie.distanceToSqr(o) < START * START) return false;
        owner = o;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return bubie.getMode() == Mode.FOLLOW && owner != null && owner.isAlive() && owner.level() == bubie.level()
                && bubie.distanceToSqr(owner) > STOP * STOP;
    }

    @Override
    public void start() {
        recalc = 0;
        torchCooldown = 0;
        bubie.setStatus(Status.FOLLOWING);
    }

    @Override
    public void stop() {
        owner = null;
        bubie.getNavigation().stop();
    }

    @Override
    public void tick() {
        bubie.getLookControl().setLookAt(owner, 10.0F, bubie.getMaxHeadXRot());
        if (torchCooldown > 0) torchCooldown--;
        if (torchCooldown == 0) torchCooldown = placeTorch(bubie, owner.blockPosition()) ? 60 : 20;
        if (--recalc > 0) return;
        recalc = 10;
        if (bubie.distanceToSqr(owner) > TELEPORT * TELEPORT) {
            if (owner.onGround()) bubie.teleportNear(owner.blockPosition());
        } else {
            bubie.getNavigation().moveTo(owner, 1.25);
        }
    }

    /**
     * Puts a torch down when it is dark, it has one and the spot is free: following its owner through a cave leaves a
     * trail of light behind. The torch is placed as the owner (a fake player), so claims and protection mods have their
     * say. Returns whether one went down; the goal only looks once a second at most.
     * <p>
     * Static so the game test can drive it: following needs a real player as the owner, and a test world has none.
     */
    public static boolean placeTorch(BubieEntity bubie, @Nullable BlockPos fallback) {
        if (!(bubie.level() instanceof ServerLevel server) || !bubie.hasEnergy()) return false;
        if (bubie.count(Items.TORCH) <= 0) return false;
        BlockPos target = darkSpot(server, bubie.blockPosition()) ? bubie.blockPosition()
                : fallback != null && darkSpot(server, fallback) ? fallback : null;
        if (target == null) return false;
        ItemStack one = bubie.takeOne(stack -> stack.is(Items.TORCH));
        if (one.isEmpty()) return false;
        if (!BlockBreaker.place(bubie, target, one)) return false;
        server.playSound(null, target, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.5F, 1.1F);
        bubie.spendEnergy(10);
        bubie.showMood(Face.HAPPY, 20);
        return true;
    }

    /** A dark, dry, empty spot a standing torch would survive on. */
    private static boolean darkSpot(ServerLevel server, BlockPos pos) {
        return server.getBrightness(LightLayer.BLOCK, pos) <= 5
                && server.getFluidState(pos).isEmpty()
                && server.getBlockState(pos).isAir()
                && Blocks.TORCH.defaultBlockState().canSurvive(server, pos);
    }
}
