package com.bubie.entity;

/**
 * How the Courier works. GATHER empties the containers of its area into its own chest (the old behaviour); SORT turns
 * that around, like a Copper Golem with Item Frames: it takes from its own chest and files each item into the container
 * the area has for it.
 */
public enum CourierMode {
    /** Collects from the containers of the area into its chest (a Builder's shopping list still rules). */
    GATHER,
    /** Takes from its chest and files each item into the container that matches it. */
    SORT;

    public static CourierMode byId(int id) {
        CourierMode[] values = values();
        return values[Math.floorMod(id, values.length)];
    }

    public String key() {
        return "bubie.courier." + name().toLowerCase();
    }

    public String tipKey() {
        return key() + ".tip";
    }
}
