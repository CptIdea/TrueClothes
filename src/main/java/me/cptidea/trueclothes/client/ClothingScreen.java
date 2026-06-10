package me.cptidea.trueclothes.client;

import me.cptidea.trueclothes.ClothingMenu;
import me.cptidea.trueclothes.TCConfig;
import me.cptidea.trueclothes.TrueClothes;
import me.cptidea.trueclothes.net.DyeEquippedPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class ClothingScreen extends AbstractContainerScreen<ClothingMenu> {
    private static final ResourceLocation BG =
            ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID, "textures/gui/clothing.png");

    // The 16 vanilla dye colors; -1 is appended as a "clear" swatch.
    private static final int[] PALETTE = {
            0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21,
    };

    public ClothingScreen(ClothingMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 208;
        this.titleLabelY = 6;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        if (!TCConfig.DYEING_ENABLED.get()) return;
        int size = 9;
        int y = this.topPos + 94;
        int x = this.leftPos + 6;
        for (int color : PALETTE) {
            addRenderableWidget(new ColorSwatchButton(x, y, size, color, () -> dye(color)));
            x += size;
        }
        addRenderableWidget(new ColorSwatchButton(x, y, size, -1, () -> dye(-1)));
    }

    private void dye(int color) {
        PacketDistributor.sendToServer(new DyeEquippedPayload(color));
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

        if (this.minecraft != null && this.minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    g,
                    this.leftPos + 9, this.topPos + 18,
                    this.leftPos + 97, this.topPos + 88,
                    38, 0.0625F,
                    mouseX, mouseY,
                    this.minecraft.player);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }
}
