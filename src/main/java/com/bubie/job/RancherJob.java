package com.bubie.job;

import com.bubie.entity.BubieEntity;
import com.bubie.entity.Face;
import com.bubie.entity.WorkArea;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Rancher: the cozy job. It looks after the animals of its area the way a player would: shears ready sheep, milks cows
 * (and bowls mooshrooms), feeds a pair so they breed, and picks up what they leave behind (eggs, wool) on the way to the
 * chest. It is all vanilla animals, no mod needed, and it keeps the shears, the buckets, the bowls and the feed in its
 * own storage instead of leaving them in the chest.
 * <p>
 * The animals are entities, not blocks, so this job finds them itself (once a second at most) and hands the runner the
 * block the animal stands on, one action per trip.
 */
public class RancherJob extends Job {
    /** Animals are looked at once a second, never more: the cost of an idle Rancher is nothing. */
    private static final int SCAN_EVERY = 20;
    /**
     * Arm's reach of the animal. The runner already stops as soon as it can reach the block the animal stands on
     * (4.5 blocks), so this matches that: a longer check would make it stand there failing forever.
     */
    private static final double REACH = 4.5 * 4.5;
    /** A cow gives milk again a minute later. */
    private static final int MILK_COOLDOWN = 1200;
    /** An animal it could not reach is left alone for a while instead of being chased forever. */
    private static final int FAIL_COOLDOWN = 200;
    /** No breeding above this many animals in the area: a farm should not grow without a limit. */
    private static final int HERD_LIMIT = 12;

    private enum Kind { SHEAR, MILK, BOWL, FEED }

    /** What to do next, and to which animal. */
    private record Task(int entityId, BlockPos pos, Kind kind, @Nullable Item food) {
    }

    /** What the Rancher feeds animals with (kept in its own storage, never unloaded into the chest). */
    private static final List<Item> FEED = List.of(Items.WHEAT, Items.CARROT, Items.POTATO, Items.BEETROOT,
            Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS,
            Items.TORCHFLOWER_SEEDS, Items.PITCHER_POD, Items.DANDELION);
    private static final Set<Item> KEEP = new HashSet<>(FEED);

    /** When each cow was last milked, so a minute passes before the next try. */
    private final Map<UUID, Long> milked = new HashMap<>();
    /** Animals it could not reach, until when. */
    private final Map<UUID, Long> failed = new HashMap<>();
    @Nullable
    private Task pending;
    private long scannedAt = -SCAN_EVERY;

    public RancherJob(BubieEntity bubie, WorkArea area) {
        super(bubie, area);
    }

    /** The work is done on arrival: no block to break, no progress bar. */
    @Override
    public boolean instant() {
        return true;
    }

    @Override
    public boolean plugsFluids() {
        return false;
    }

    /** Shears, buckets, bowls and feed stay in its storage; everything the animals give goes to the chest. */
    @Override
    public int keep(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ShearsItem || item == Items.BUCKET || item == Items.BOWL || KEEP.contains(item)) return 64;
        return 0;
    }

    @Override
    public boolean isTarget(ServerLevel level, BlockPos pos, BlockState state) {
        return pending != null && pending.pos().equals(pos);
    }

    @Override
    @Nullable
    public BlockPos next(JobRunner runner) {
        long now = bubie.level().getGameTime();
        if (pending == null && now - scannedAt < SCAN_EVERY) return null; // waiting to look again
        if (now - scannedAt >= SCAN_EVERY) {
            scannedAt = now;
            pending = scan(now);
        }
        return pending == null ? JobRunner.NOTHING : pending.pos();
    }

    /** The next animal to look after: sheep first, then cows, then a pair to feed. */
    @Nullable
    private Task scan(long now) {
        if (!(bubie.level() instanceof ServerLevel level)) return null;
        milked.entrySet().removeIf(e -> e.getValue() <= now);
        failed.entrySet().removeIf(e -> e.getValue() <= now);
        AABB box = area.box();
        List<LivingEntity> animals = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive));

        for (LivingEntity animal : animals) {
            if (!(animal instanceof Sheep sheep)) continue;
            if (sheep.isBaby() || !sheep.readyForShearing() || blocked(sheep, now)) continue;
            if (!readyShears()) continue;
            return new Task(sheep.getId(), sheep.blockPosition(), Kind.SHEAR, null);
        }

        for (LivingEntity animal : animals) {
            if (animal.isBaby() || blocked(animal, now) || milked.containsKey(animal.getUUID())) continue;
            if (animal instanceof MushroomCow cow && bubie.count(Items.BOWL) > 0) {
                return new Task(cow.getId(), cow.blockPosition(), Kind.BOWL, null);
            }
            if (animal instanceof Cow cow && bubie.count(Items.BUCKET) > 0) {
                return new Task(cow.getId(), cow.blockPosition(), Kind.MILK, null);
            }
        }

        // a full farm is left alone: no endless herd
        long herd = animals.stream().filter(a -> a instanceof Animal).count();
        if (herd < HERD_LIMIT) {
            for (int i = 0; i < animals.size(); i++) {
                if (!(animals.get(i) instanceof Animal a) || !readyToBreed(a) || blocked(a, now)) continue;
                for (int j = i + 1; j < animals.size(); j++) {
                    if (!(animals.get(j) instanceof Animal b) || b.getClass() != a.getClass()) continue;
                    if (!readyToBreed(b) || blocked(b, now)) continue;
                    Item food = foodFor(a, b);
                    if (food != null) return new Task(a.getId(), a.blockPosition(), Kind.FEED, food);
                }
            }
        }
        return null;
    }

    private static boolean readyToBreed(Animal animal) {
        return !animal.isBaby() && animal.getAge() == 0 && animal.canFallInLove() && !animal.isInLove();
    }

    private boolean blocked(LivingEntity animal, long now) {
        Long until = failed.get(animal.getUUID());
        return until != null && until > now;
    }

    /** The food both animals take that it has at least two of. */
    @Nullable
    private Item foodFor(Animal a, Animal b) {
        for (Item food : FEED) {
            if (bubie.count(food) < 2) continue;
            ItemStack one = new ItemStack(food);
            if (a.isFood(one) && b.isFood(one)) return food;
        }
        return null;
    }

    /** A pair of shears with life left in the hand: if there is none, take one from the storage. */
    private boolean readyShears() {
        if (usableShears(bubie.getTool())) return true;
        ItemStack fromStorage = bubie.takeOne(RancherJob::usableShears);
        if (fromStorage.isEmpty()) return false;
        ItemStack old = bubie.getTool().copy();
        bubie.setItemSlot(EquipmentSlot.MAINHAND, fromStorage);
        if (!old.isEmpty()) {
            ItemStack rest = bubie.insert(old);
            if (!rest.isEmpty() && bubie.level() instanceof ServerLevel server) bubie.spawnAtLocation(server, rest);
        }
        return true;
    }

    private static boolean usableShears(ItemStack stack) {
        if (!(stack.getItem() instanceof ShearsItem)) return false;
        return !stack.isDamageableItem() || stack.getMaxDamage() - stack.getDamageValue() > 1;
    }

    @Override
    public boolean perform(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool) {
        Task task = pending;
        pending = null;
        if (task == null) return false;
        Entity found = level.getEntity(task.entityId());
        if (!(found instanceof LivingEntity animal) || !animal.isAlive() || animal.level() != level) return false;
        if (animal.distanceToSqr(bubie) > REACH) {
            failed.put(animal.getUUID(), level.getGameTime() + FAIL_COOLDOWN);
            return false;
        }
        long now = level.getGameTime();
        switch (task.kind()) {
            case SHEAR -> {
                if (!(animal instanceof Sheep sheep) || !sheep.readyForShearing()) return false;
                ItemStack shears = bubie.getTool();
                if (!usableShears(shears)) return false;
                sheep.shear(level, SoundSource.NEUTRAL, shears);
                if (shears.isDamageableItem()) shears.hurtAndBreak(1, bubie, EquipmentSlot.MAINHAND);
                bubie.spendEnergy(15);
                bubie.showMood(Face.HAPPY, 25);
            }
            case MILK -> {
                if (!(animal instanceof Cow cow) || cow.isBaby()) return false;
                if (bubie.takeOne(stack -> stack.is(Items.BUCKET)).isEmpty()) return false;
                give(new ItemStack(Items.MILK_BUCKET), level);
                level.playSound(null, cow.blockPosition(), SoundEvents.COW_MILK, SoundSource.NEUTRAL, 0.8F, 1.0F);
                milked.put(cow.getUUID(), now + MILK_COOLDOWN);
                bubie.showMood(Face.HAPPY, 20);
            }
            case BOWL -> {
                if (!(animal instanceof MushroomCow cow) || cow.isBaby()) return false;
                if (bubie.takeOne(stack -> stack.is(Items.BOWL)).isEmpty()) return false;
                give(new ItemStack(Items.MUSHROOM_STEW), level);
                level.playSound(null, cow.blockPosition(), SoundEvents.MOOSHROOM_MILK, SoundSource.NEUTRAL, 0.8F, 1.0F);
                milked.put(cow.getUUID(), now + MILK_COOLDOWN);
                bubie.showMood(Face.HAPPY, 20);
            }
            case FEED -> {
                Item food = task.food();
                if (food == null || !(animal instanceof Animal a) || !readyToBreed(a)) return false;
                if (bubie.takeOne(stack -> stack.is(food)).isEmpty()) return false;
                a.setInLoveTime(600);
                level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.8F, 1.0F);
                bubie.showMood(Face.HAPPY, 30);
            }
        }
        return true;
    }

    /** Puts what the animal gave into the storage, or on the ground when it is full. */
    private void give(ItemStack stack, ServerLevel level) {
        ItemStack rest = bubie.insert(stack);
        if (!rest.isEmpty()) bubie.spawnAtLocation(level, rest);
    }

    /** Its status line while it works (the balloon says what it is up to). */
    public static Component name() {
        return Component.translatable("bubie.job.rancher");
    }
}
