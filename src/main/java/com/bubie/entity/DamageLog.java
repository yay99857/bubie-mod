package com.bubie.entity;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * What a Dummy Bubie was hit with: the last hits, newest first, and the current streak (hits with no pause longer than
 * {@link #STREAK_GAP} ticks) for its total and damage per second. Server side; the open menu gets a copy.
 */
public final class DamageLog {
    /** How many hits it remembers. */
    public static final int MAX = 40;
    /** A pause this long (5 s) ends a streak: the next hit starts a new one. */
    public static final int STREAK_GAP = 100;

    /**
     * One hit.
     *
     * @param time     game time of the hit
     * @param attacker who hit (a player's or mob's name), or empty for the world (fire, lava, a fall...)
     * @param weapon   what it was hit with (the item in the attacker's hand, an arrow...), or empty
     * @param type     the damage type, as the game names it ("player", "arrow", "onFire"...)
     * @param amount   the damage that landed, after armor (what would have come off its health)
     * @param raw      the damage before armor
     */
    public record Hit(long time, String attacker, String weapon, String type, float amount, float raw) {
        void write(FriendlyByteBuf buf) {
            buf.writeVarLong(time);
            buf.writeUtf(attacker, 64);
            buf.writeUtf(weapon, 64);
            buf.writeUtf(type, 64);
            buf.writeFloat(amount);
            buf.writeFloat(raw);
        }

        static Hit read(FriendlyByteBuf buf) {
            return new Hit(buf.readVarLong(), buf.readUtf(64), buf.readUtf(64), buf.readUtf(64), buf.readFloat(), buf.readFloat());
        }
    }

    /** The current streak: its hits, total and damage per second. */
    public record Streak(int hits, float total, float biggest, float dps, float seconds) {
        public static final Streak NONE = new Streak(0, 0, 0, 0, 0);
    }

    private final Deque<Hit> hits = new ArrayDeque<>();
    private int version;

    public void add(Hit hit) {
        hits.addFirst(hit);
        while (hits.size() > MAX) hits.removeLast();
        version++;
    }

    public void clear() {
        if (hits.isEmpty()) return;
        hits.clear();
        version++;
    }

    /** Goes up with every change, so the menu sends a copy only when there is something new. */
    public int version() {
        return version;
    }

    /** Newest first. */
    public List<Hit> hits() {
        return new ArrayList<>(hits);
    }

    /** Damage as players read it: one decimal, no trailing ".0" ("7", "7.5"). */
    public static String format(float amount) {
        float rounded = Math.round(amount * 10.0F) / 10.0F;
        return rounded == (int) rounded ? String.valueOf((int) rounded) : String.valueOf(rounded);
    }

    public static void write(FriendlyByteBuf buf, List<Hit> hits) {
        buf.writeVarInt(hits.size());
        for (Hit hit : hits) hit.write(buf);
    }

    public static List<Hit> read(FriendlyByteBuf buf) {
        int n = Math.min(buf.readVarInt(), MAX);
        List<Hit> hits = new ArrayList<>(n);
        for (int i = 0; i < n; i++) hits.add(Hit.read(buf));
        return hits;
    }

    /**
     * The streak the newest hit belongs to, as of {@code now}: none once {@link #STREAK_GAP} ticks have gone by since
     * it. Its damage per second counts from its first hit to its last (one second at least, so a single hit reads as
     * its own damage).
     */
    public static Streak streak(List<Hit> newestFirst, long now) {
        if (newestFirst.isEmpty() || now - newestFirst.get(0).time() > STREAK_GAP) return Streak.NONE;
        int n = 0;
        float total = 0, biggest = 0;
        long last = newestFirst.get(0).time(), first = last, previous = last;
        for (Hit hit : newestFirst) {
            if (previous - hit.time() > STREAK_GAP) break;
            n++;
            total += hit.amount();
            biggest = Math.max(biggest, hit.amount());
            first = hit.time();
            previous = hit.time();
        }
        float seconds = Math.max(1.0F, (last - first) / 20.0F);
        return new Streak(n, total, biggest, total / seconds, (last - first) / 20.0F);
    }
}
