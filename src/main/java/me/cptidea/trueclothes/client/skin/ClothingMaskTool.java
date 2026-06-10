package me.cptidea.trueclothes.client.skin;

import com.mojang.blaze3d.platform.NativeImage;
import me.cptidea.trueclothes.skin.SkinRegions;

import java.util.Set;

/**
 * Cuts a garment out of a skin: keeps the pixels of the selected {@link SkinRegions}
 * and clears (makes transparent) everything else. The result is a clothing texture in
 * the same 64x64 skin UV layout, ready to be composited back onto any skin.
 * <p>
 * This is the in-code twin of the editor masks in {@code tools/masks/}: same regions,
 * so a garment cut here matches one cut by hand with the PNG masks.
 */
public final class ClothingMaskTool {

    /** Returns a new 64x64 image containing only {@code keep}; the source is untouched. */
    public static NativeImage cut(NativeImage skin, Set<SkinRegions> keep) {
        NativeImage out = new NativeImage(NativeImage.Format.RGBA, skin.getWidth(), skin.getHeight(), false);
        out.fillRect(0, 0, out.getWidth(), out.getHeight(), 0);
        for (int y = 0; y < skin.getHeight(); y++) {
            for (int x = 0; x < skin.getWidth(); x++) {
                if (inAny(keep, x, y)) {
                    out.setPixelRGBA(x, y, skin.getPixelRGBA(x, y));
                }
            }
        }
        return out;
    }

    /** Clears everything outside {@code keep} in-place. */
    public static void keepOnly(NativeImage skin, Set<SkinRegions> keep) {
        for (int y = 0; y < skin.getHeight(); y++) {
            for (int x = 0; x < skin.getWidth(); x++) {
                if (!inAny(keep, x, y)) {
                    skin.setPixelRGBA(x, y, 0);
                }
            }
        }
    }

    private static boolean inAny(Set<SkinRegions> regions, int x, int y) {
        for (SkinRegions region : regions) {
            if (region.contains(x, y)) return true;
        }
        return false;
    }

    private ClothingMaskTool() {}
}
