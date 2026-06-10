package me.cptidea.trueclothes.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.cptidea.trueclothes.client.SkinCompositor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {

    /** Third-person (and inventory) full-body skin. */
    @Inject(
            method = "getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("RETURN"),
            cancellable = true)
    private void trueclothes$composite(AbstractClientPlayer player, CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation composited = SkinCompositor.getCompositeSkin(player, cir.getReturnValue());
        if (composited != null) {
            cir.setReturnValue(composited);
        }
    }

    /**
     * First-person hand: renderHand resolves the skin directly via getSkin().texture(),
     * bypassing getTextureLocation, so the clothing never showed on your own arm. Swap the
     * local skin texture for the composited one.
     */
    @ModifyVariable(method = "renderHand", at = @At("STORE"), ordinal = 0)
    private ResourceLocation trueclothes$handSkin(ResourceLocation original, PoseStack poseStack,
                                                  MultiBufferSource buffer, int light, AbstractClientPlayer player) {
        ResourceLocation composited = SkinCompositor.getCompositeSkin(player, original);
        return composited != null ? composited : original;
    }
}
