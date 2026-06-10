package me.cptidea.trueclothes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/**
 * Renders a clothing item as a flat, unlit front-view sprite (texture from {@link ClothingIcons}).
 * Uses the text render type so the sprite shows true texture colors (no diffuse shading dimming it).
 * The quad is 1 tall x 0.5 wide (1:2) and centred by the item renderer.
 */
public class ClothingItemRenderer extends BlockEntityWithoutLevelRenderer {
    public ClothingItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        ResourceLocation tex = ClothingIcons.get(stack);
        if (tex == null) return;

        VertexConsumer vc = buffers.getBuffer(RenderType.text(tex));
        Matrix4f m = pose.last().pose();
        float x0 = 0.25f, x1 = 0.75f, y0 = 0f, y1 = 1f, z = 0.5f;

        // front face (UV top at model top)
        vert(vc, m, x0, y1, z, 0, 0);
        vert(vc, m, x1, y1, z, 1, 0);
        vert(vc, m, x1, y0, z, 1, 1);
        vert(vc, m, x0, y0, z, 0, 1);
        // back face (so it shows from behind too)
        vert(vc, m, x0, y0, z, 0, 1);
        vert(vc, m, x1, y0, z, 1, 1);
        vert(vc, m, x1, y1, z, 1, 0);
        vert(vc, m, x0, y1, z, 0, 0);
    }

    private static void vert(VertexConsumer vc, Matrix4f m, float x, float y, float z, float u, float v) {
        vc.addVertex(m, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }
}
