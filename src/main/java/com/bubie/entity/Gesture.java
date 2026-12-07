package com.bubie.entity;

import javax.annotation.Nullable;

/**
 * A short body animation with a start and an end (the keyframes live in client/BubieAnimations). The server picks the
 * moment and tells the players around with a one-byte entity event, so everyone sees the same gesture at the same time.
 * Shutting down is not a gesture: it plays during the vanilla death ticks (see BubieRenderer).
 */
public enum Gesture {
    /** Placed on the ground: the screen powers on like an old TV and the body wakes up. */
    BOOT(34),
    /** A job finished: two little hops with the arms up. */
    CELEBRATE(26),
    /** Something it can't fix alone (a 404): shoulders up, head tilted. */
    SHRUG(22),
    /** Fully charged at its Station: arms up over the head. */
    STRETCH(34),
    /** Idle: looks left and right. */
    LOOK_AROUND(42);

    /** Entity event ids from here on (vanilla uses well under 100). */
    public static final int EVENT_BASE = 100;

    /** How long it plays, in ticks (the keyframes end there too). */
    public final int ticks;

    Gesture(int ticks) {
        this.ticks = ticks;
    }

    public byte event() {
        return (byte) (EVENT_BASE + ordinal());
    }

    @Nullable
    public static Gesture byEvent(byte id) {
        int i = id - EVENT_BASE;
        Gesture[] all = values();
        return i >= 0 && i < all.length ? all[i] : null;
    }
}
