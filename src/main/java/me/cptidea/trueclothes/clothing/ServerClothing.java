package me.cptidea.trueclothes.clothing;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/** Server-side registry of loaded clothing definitions (filled by {@link ClothingLoader}). */
public final class ServerClothing {
    private static Map<ResourceLocation, ClothingEntry> entries = Map.of();

    public static void setAll(Map<ResourceLocation, ClothingEntry> loaded) {
        entries = Map.copyOf(loaded);
    }

    public static Map<ResourceLocation, ClothingEntry> all() {
        return entries;
    }

    public static ClothingEntry get(ResourceLocation id) {
        return entries.get(id);
    }

    private ServerClothing() {}
}
