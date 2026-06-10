package me.cptidea.trueclothes.clothing;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;

/**
 * Side-agnostic store of clothing <em>metadata</em> (slot, names, dye flags…), populated on the
 * server from datapacks and on the client from the sync packet. Textures live elsewhere
 * (server: bytes in {@link ServerClothing}; client: images in {@code ClientClothingDefs}).
 */
public final class ClothingDefs {
    private static Map<ResourceLocation, ClothingMeta> meta = Map.of();

    public static void setMeta(Map<ResourceLocation, ClothingMeta> m) {
        meta = Map.copyOf(m);
    }

    public static ClothingMeta get(ResourceLocation id) {
        return meta.get(id);
    }

    public static Set<ResourceLocation> ids() {
        return meta.keySet();
    }

    private ClothingDefs() {}
}
