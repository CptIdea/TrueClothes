package me.cptidea.trueclothes.skin;

import java.util.List;

/**
 * The standard 64x64 player-skin UV layout, as the exact set of pixel rectangles
 * each body part occupies (the six cube faces). Wide (classic, 4px-arm) model.
 * <p>
 * Mirrors {@code tools/gen_masks.py} pixel-for-pixel; if you change one, change both.
 * Used to "cut" a garment out of a skin and to know, for any base-layer pixel, where
 * its second-layer (overlay) twin lives — so the overlay can be cleared exactly over
 * the pixels a garment replaces, instead of hiding the whole second layer.
 */
public enum SkinRegions {
    // base layer ............................. (overlay offset to its 2nd-layer twin)
    HEAD(false, 32, 0, r(8, 0, 8, 8), r(16, 0, 8, 8), r(0, 8, 8, 8), r(8, 8, 8, 8), r(16, 8, 8, 8), r(24, 8, 8, 8)),
    TORSO(false, 0, 16, r(20, 16, 8, 4), r(28, 16, 8, 4), r(16, 20, 4, 12), r(20, 20, 8, 12), r(28, 20, 4, 12), r(32, 20, 8, 12)),
    RIGHT_ARM(false, 0, 16, r(44, 16, 4, 4), r(48, 16, 4, 4), r(40, 20, 4, 12), r(44, 20, 4, 12), r(48, 20, 4, 12), r(52, 20, 4, 12)),
    LEFT_ARM(false, 16, 0, r(36, 48, 4, 4), r(40, 48, 4, 4), r(32, 52, 4, 12), r(36, 52, 4, 12), r(40, 52, 4, 12), r(44, 52, 4, 12)),
    RIGHT_LEG(false, 0, 16, r(4, 16, 4, 4), r(8, 16, 4, 4), r(0, 20, 4, 12), r(4, 20, 4, 12), r(8, 20, 4, 12), r(12, 20, 4, 12)),
    LEFT_LEG(false, -16, 0, r(20, 48, 4, 4), r(24, 48, 4, 4), r(16, 52, 4, 12), r(20, 52, 4, 12), r(24, 52, 4, 12), r(28, 52, 4, 12)),
    // overlay (second) layer
    HAT(true, 0, 0, r(40, 0, 8, 8), r(48, 0, 8, 8), r(32, 8, 8, 8), r(40, 8, 8, 8), r(48, 8, 8, 8), r(56, 8, 8, 8)),
    JACKET(true, 0, 0, r(20, 32, 8, 4), r(28, 32, 8, 4), r(16, 36, 4, 12), r(20, 36, 8, 12), r(28, 36, 4, 12), r(32, 36, 8, 12)),
    RIGHT_SLEEVE(true, 0, 0, r(44, 32, 4, 4), r(48, 32, 4, 4), r(40, 36, 4, 12), r(44, 36, 4, 12), r(48, 36, 4, 12), r(52, 36, 4, 12)),
    LEFT_SLEEVE(true, 0, 0, r(52, 48, 4, 4), r(56, 48, 4, 4), r(48, 52, 4, 12), r(52, 52, 4, 12), r(56, 52, 4, 12), r(60, 52, 4, 12)),
    RIGHT_PANTS(true, 0, 0, r(4, 32, 4, 4), r(8, 32, 4, 4), r(0, 36, 4, 12), r(4, 36, 4, 12), r(8, 36, 4, 12), r(12, 36, 4, 12)),
    LEFT_PANTS(true, 0, 0, r(4, 48, 4, 4), r(8, 48, 4, 4), r(0, 52, 4, 12), r(4, 52, 4, 12), r(8, 52, 4, 12), r(12, 52, 4, 12));

    /** Pixel rectangle [x, y) .. [x+w, y+h). */
    public record Rect(int x, int y, int w, int h) {
        public boolean contains(int px, int py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private final boolean overlay;
    private final int overlayDx;
    private final int overlayDy;
    private final List<Rect> faces;

    SkinRegions(boolean overlay, int overlayDx, int overlayDy, Rect... faces) {
        this.overlay = overlay;
        this.overlayDx = overlayDx;
        this.overlayDy = overlayDy;
        this.faces = List.of(faces);
    }

    private static Rect r(int x, int y, int w, int h) {
        return new Rect(x, y, w, h);
    }

    /** True if this region belongs to the second/overlay skin layer. */
    public boolean isOverlay() {
        return overlay;
    }

    public List<Rect> faces() {
        return faces;
    }

    /** Whether pixel (x,y) on the 64x64 sheet belongs to this region. */
    public boolean contains(int x, int y) {
        for (Rect rect : faces) {
            if (rect.contains(x, y)) return true;
        }
        return false;
    }

    /**
     * For a base-layer pixel, the coordinate of its second-layer (overlay) twin,
     * packed as {@code y * 64 + x}; or {@code -1} if (x,y) is not on a base region.
     * Clearing that overlay pixel stops the second layer from hiding a garment drawn
     * onto the base pixel — without touching the rest of the second layer.
     */
    public static int overlayTwin(int x, int y) {
        for (SkinRegions region : values()) {
            if (!region.overlay && region.contains(x, y)) {
                int ox = x + region.overlayDx;
                int oy = y + region.overlayDy;
                return oy * 64 + ox;
            }
        }
        return -1;
    }
}
