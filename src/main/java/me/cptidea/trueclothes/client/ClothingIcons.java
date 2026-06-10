package me.cptidea.trueclothes.client;

import com.mojang.blaze3d.platform.NativeImage;
import me.cptidea.trueclothes.ClothingItem;
import me.cptidea.trueclothes.TrueClothes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Builds front-view inventory icons for clothing items, on demand, from the synced definition
 * texture (with dye baked in). The icon is a 16x32 humanoid-front image (built from the FRONT
 * cube faces) registered as a dynamic texture and cached by (definition, dye color).
 */
public final class ClothingIcons {
    private static final int W = 16, H = 32;

    // FRONT faces in the 64x64 skin sheet -> placement in the 16x32 icon canvas.
    private static final int[][] FACES = {
            // srcX, srcY, w, h, dstX, dstY
            {8, 8, 8, 8, 4, 0},     // head
            {44, 20, 4, 12, 0, 8},  // right arm
            {20, 20, 8, 12, 4, 8},  // torso
            {36, 52, 4, 12, 12, 8}, // left arm
            {4, 20, 4, 12, 4, 20},  // right leg
            {20, 52, 4, 12, 8, 20}, // left leg
    };

    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();

    public static ResourceLocation get(ItemStack stack) {
        ResourceLocation id = ClothingItem.definitionId(stack);
        if (id == null) return null;
        ClientClothingDefs.ClientEntry def = ClientClothingDefs.get(id);
        if (def == null || def.male() == null) return null;

        int dye = def.meta().dyeable() ? ClothingItem.dyeColor(stack) : -1;
        String key = id + "#" + dye;
        ResourceLocation cached = CACHE.get(key);
        if (cached != null) return cached;

        try {
            NativeImage icon = build(def.male(), def.dyeMask(), dye);
            ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID,
                    "icon/" + id.getNamespace() + "/" + id.getPath() + "/" + (dye < 0 ? "plain" : Integer.toHexString(dye)));
            Minecraft.getInstance().getTextureManager().register(loc, new DynamicTexture(icon));
            CACHE.put(key, loc);
            return loc;
        } catch (Exception e) {
            TrueClothes.LOG.error("Could not build clothing icon for {}", id, e);
            return null;
        }
    }

    private static NativeImage build(NativeImage src, NativeImage mask, int dye) {
        NativeImage out = new NativeImage(W, H, false);
        out.fillRect(0, 0, W, H, 0);
        for (int[] f : FACES) {
            int sx = f[0], sy = f[1], w = f[2], h = f[3], dx = f[4], dy = f[5];
            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    if (sx + i >= src.getWidth() || sy + j >= src.getHeight()) continue;
                    int c = src.getPixelRGBA(sx + i, sy + j);
                    if (((c >>> 24) & 0xFF) == 0) continue;
                    if (dye >= 0) {
                        float weight = 1.0f;
                        if (mask != null && sx + i < mask.getWidth() && sy + j < mask.getHeight()) {
                            weight = (mask.getPixelRGBA(sx + i, sy + j) & 0xFF) / 255.0f;
                        }
                        c = tint(c, dye, weight);
                    }
                    out.setPixelRGBA(dx + i, dy + j, c);
                }
            }
        }
        return out;
    }

    private static int tint(int abgr, int dyeRgb, float weight) {
        int a = (abgr >>> 24) & 0xFF, b = (abgr >>> 16) & 0xFF, g = (abgr >>> 8) & 0xFF, r = abgr & 0xFF;
        int dr = (dyeRgb >> 16) & 0xFF, dg = (dyeRgb >> 8) & 0xFF, db = dyeRgb & 0xFF;
        r = lerp(r, r * dr / 255, weight);
        g = lerp(g, g * dg / 255, weight);
        b = lerp(b, b * db / 255, weight);
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    private static int lerp(int from, int to, float t) {
        return Math.max(0, Math.min(255, Math.round(from + (to - from) * t)));
    }

    /** Release cached icon textures (call on definition resync / resource reload). */
    public static void clear() {
        TextureManager tm = Minecraft.getInstance().getTextureManager();
        CACHE.values().forEach(tm::release);
        CACHE.clear();
    }

    private ClothingIcons() {}
}
