package me.cptidea.trueclothes;

/**
 * The four clothing slots, armor-style. A {@link ClothingItem} is bound to exactly one
 * and only fits there — but its texture may paint any pixels of the skin (even all of
 * them); the slot is just where the garment is worn, not which pixels it may touch.
 * <p>
 * The ordinal is the slot index in the player's clothing inventory. Paint priority is the
 * reverse: higher pieces win where they overlap — head over chest over legs over feet
 * (so they are painted bottom-up, HEAD last / on top).
 */
public enum ClothingSlot {
    HEAD,
    CHEST,
    LEGS,
    FEET;

    public static final int COUNT = 4;
    public static final ClothingSlot[] VALUES = values();
}
