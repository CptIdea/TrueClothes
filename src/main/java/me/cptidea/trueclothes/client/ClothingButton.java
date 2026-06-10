package me.cptidea.trueclothes.client;

import me.cptidea.trueclothes.TrueClothes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Small inventory-screen button that opens the clothing screen, drawn with a shirt glyph. */
public class ClothingButton extends Button {
    public static final int SIZE = 16;
    private static final ResourceLocation GLYPH =
            ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID, "textures/gui/clothing_icon.png");

    public ClothingButton(int x, int y, OnPress onPress) {
        super(x, y, SIZE, SIZE, Component.translatable("container.trueclothes.clothing"), onPress, DEFAULT_NARRATION);
        setTooltip(Tooltip.create(Component.translatable("container.trueclothes.clothing")));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY(), w = this.width, h = this.height;
        // no panel — just the shirt glyph, with a faint highlight on hover
        if (isHoveredOrFocused()) {
            g.fill(x, y, x + w, y + h, 0x33FFFFFF);
        }
        g.blit(GLYPH, x, y, w, h, 0f, 0f, 16, 16, 16, 16);
    }
}
