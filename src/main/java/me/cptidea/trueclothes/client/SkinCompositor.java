package me.cptidea.trueclothes.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import me.cptidea.trueclothes.TrueClothes;
import me.cptidea.trueclothes.skin.SkinRegions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Builds (and caches) a player skin with all worn garments baked in, in equip order.
 * Each garment's texture is resolved per body model, dyed via its mask, and either hard-painted
 * or alpha-blended (translucent). Reads the base skin back from the GPU; any failure falls back
 * to the untouched skin; the result is cached and rebuilt only when the inputs change.
 */
public final class SkinCompositor {
    private static final int SKIN_SIZE = 64;

    private record Key(ResourceLocation base, boolean slim, List<ClientClothingStore.Layer> layers) {}

    private record Entry(Key key, ResourceLocation result) {}

    private static final Map<Integer, Entry> CACHE = new ConcurrentHashMap<>();

    public static ResourceLocation getCompositeSkin(AbstractClientPlayer player, ResourceLocation base) {
        List<ClientClothingStore.Layer> layers = ClientClothingStore.layersFor(player.getId());
        if (layers == null || layers.isEmpty() || base == null) {
            release(player.getId());
            return base;
        }

        boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        Key key = new Key(base, slim, layers);
        Entry cached = CACHE.get(player.getId());
        if (cached != null && cached.key().equals(key)) {
            return cached.result();
        }

        try {
            ResourceLocation result = rebuild(player.getId(), base, slim, layers);
            CACHE.put(player.getId(), new Entry(key, result));
            return result;
        } catch (Throwable t) {
            TrueClothes.LOG.error("Failed to composite clothing for {}, using plain skin",
                    player.getName().getString(), t);
            return base;
        }
    }

    private static ResourceLocation rebuild(int entityId, ResourceLocation base, boolean slim,
                                            List<ClientClothingStore.Layer> layers) {
        Minecraft mc = Minecraft.getInstance();
        NativeImage skin = readFromGpu(base);
        try {
            for (ClientClothingStore.Layer layer : layers) {
                ClientClothingDefs.ClientEntry def = ClientClothingDefs.get(layer.definitionId());
                if (def == null) continue; // not synced / missing: skip this layer
                NativeImage garment = def.textureFor(slim);
                if (garment == null) continue;
                paint(skin, garment, def.dyeMask(), def.meta().dyeable() ? layer.dyeColor() : -1,
                        def.meta().translucent());
            }
        } catch (Throwable t) {
            skin.close();
            throw new RuntimeException(t);
        }

        ResourceLocation resultLoc = ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID, "composited/" + entityId);
        mc.getTextureManager().register(resultLoc, new DynamicTexture(skin));
        return resultLoc;
    }

    private static NativeImage readFromGpu(ResourceLocation loc) {
        RenderSystem.assertOnRenderThread();
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(loc);
        RenderSystem.bindTexture(texture.getId());
        NativeImage image = new NativeImage(NativeImage.Format.RGBA, SKIN_SIZE, SKIN_SIZE, false);
        image.downloadTexture(0, false);
        return image;
    }

    /**
     * Paint one garment onto the skin. Non-transparent pixels are dyed (if dyed + dyeable, weighted
     * by the mask), then either overwrite the skin pixel (clearing the matching second-layer twin so
     * it can't hide the garment) or alpha-blend onto it (translucent).
     */
    private static void paint(NativeImage skin, NativeImage garment, NativeImage dyeMask, int dye, boolean translucent) {
        int w = Math.min(skin.getWidth(), garment.getWidth());
        int h = Math.min(skin.getHeight(), garment.getHeight());
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = garment.getPixelRGBA(x, y);
                int alpha = (c >>> 24) & 0xFF;
                if (alpha == 0) continue;

                if (dye >= 0) {
                    float weight = 1.0f;
                    if (dyeMask != null && x < dyeMask.getWidth() && y < dyeMask.getHeight()) {
                        weight = (dyeMask.getPixelRGBA(x, y) & 0xFF) / 255.0f; // red channel as mask
                    }
                    c = tint(c, dye, weight);
                }

                if (translucent) {
                    skin.setPixelRGBA(x, y, blend(c, skin.getPixelRGBA(x, y)));
                } else {
                    skin.setPixelRGBA(x, y, c);
                    int twin = SkinRegions.overlayTwin(x, y);
                    if (twin >= 0) {
                        int ox = twin % 64, oy = twin / 64;
                        if (ox < skin.getWidth() && oy < skin.getHeight()) skin.setPixelRGBA(ox, oy, 0);
                    }
                }
            }
        }
    }

    /** NativeImage packs ABGR. Multiply the garment's RGB by the dye, lerped by weight. */
    private static int tint(int abgr, int dyeRgb, float weight) {
        int a = (abgr >>> 24) & 0xFF, b = (abgr >>> 16) & 0xFF, g = (abgr >>> 8) & 0xFF, r = abgr & 0xFF;
        int dr = (dyeRgb >> 16) & 0xFF, dg = (dyeRgb >> 8) & 0xFF, db = dyeRgb & 0xFF;
        r = lerp(r, r * dr / 255, weight);
        g = lerp(g, g * dg / 255, weight);
        b = lerp(b, b * db / 255, weight);
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    /** Alpha-blend src (ABGR) over dst (ABGR). */
    private static int blend(int src, int dst) {
        int sa = (src >>> 24) & 0xFF;
        if (sa == 255) return src;
        float a = sa / 255.0f;
        int sb = (src >>> 16) & 0xFF, sg = (src >>> 8) & 0xFF, sr = src & 0xFF;
        int db = (dst >>> 16) & 0xFF, dg = (dst >>> 8) & 0xFF, dr = dst & 0xFF, da = (dst >>> 24) & 0xFF;
        int r = Math.round(sr * a + dr * (1 - a));
        int g = Math.round(sg * a + dg * (1 - a));
        int b = Math.round(sb * a + db * (1 - a));
        int outA = Math.max(da, sa);
        return (outA << 24) | (b << 16) | (g << 8) | r;
    }

    private static int lerp(int from, int to, float t) {
        return Math.max(0, Math.min(255, Math.round(from + (to - from) * t)));
    }

    private static void release(int entityId) {
        Entry e = CACHE.remove(entityId);
        if (e != null) Minecraft.getInstance().getTextureManager().release(e.result());
    }

    public static void forget(int entityId) {
        release(entityId);
        ClientClothingStore.forget(entityId);
    }

    public static void clearAll() {
        var manager = Minecraft.getInstance().getTextureManager();
        for (Entry e : CACHE.values()) manager.release(e.result());
        CACHE.clear();
    }

    private SkinCompositor() {}
}
