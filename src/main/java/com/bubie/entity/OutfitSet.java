package com.bubie.entity;

/**
 * A collection of outfits shown together in the editor (Christmas, and later Halloween, Summer, jobs…).
 * Lists only grow at the end: the packed look stores the {@link Outfit#ordinal()} of the chosen outfit.
 */
public enum OutfitSet {
    NONE("none"),
    CHRISTMAS("christmas");

    private final String id;

    OutfitSet(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }
}
