package me.cptidea.trueclothes.clothing;

import me.cptidea.trueclothes.ClothingSlot;

import java.util.Map;

/** Non-texture metadata of a clothing definition (loaded from JSON, synced to clients). */
public record ClothingMeta(
        ClothingSlot slot,
        Map<String, String> names,        // lang code -> display name (en_us = fallback)
        Map<String, String> descriptions, // lang code -> lore line (optional)
        boolean dyeable,
        int defaultColor,
        boolean translucent,
        String rarity,
        boolean hasMale,                  // a wide/male texture variant exists
        boolean hasFemale) {              // a slim/female texture variant exists

    public String name(String lang) {
        return names.getOrDefault(lang, names.getOrDefault("en_us", "Clothing"));
    }

    public String description(String lang) {
        if (descriptions.isEmpty()) return null;
        return descriptions.getOrDefault(lang, descriptions.get("en_us"));
    }

    /** "male", "female" or "unisex" for the tooltip gender segment. */
    public String genderKey() {
        if (hasMale && hasFemale) return "unisex";
        return hasFemale ? "female" : "male";
    }
}
