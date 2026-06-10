package me.cptidea.trueclothes.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.CommonComponents;

/** A small palette swatch. Fills with its color; a -1 color draws an "X" (clear/undye). */
public class ColorSwatchButton extends AbstractButton {
    private final int color;
    private final Runnable onPress;

    public ColorSwatchButton(int x, int y, int size, int color, Runnable onPress) {
        super(x, y, size, size, CommonComponents.EMPTY);
        this.color = color;
        this.onPress = onPress;
    }

    @Override
    public void onPress() {
        onPress.run();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY(), w = width, h = height;
        int border = isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF000000;
        g.fill(x, y, x + w, y + h, border);
        if (color < 0) {
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF606060);
            // simple X to mean "clear"
            g.fill(x + 2, y + h / 2, x + w - 2, y + h / 2 + 1, 0xFFFFFFFF);
        } else {
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000 | (color & 0xFFFFFF));
        }
    }

    @Override
    protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
    }
}
