package me.cptidea.trueclothes.client;

import com.mojang.blaze3d.platform.InputConstants;
import me.cptidea.trueclothes.TCConfig;
import me.cptidea.trueclothes.TCItems;
import me.cptidea.trueclothes.TCMenus;
import me.cptidea.trueclothes.TrueClothes;
import me.cptidea.trueclothes.net.OpenClothingMenuPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Client setup: screen + keybind registration (mod bus) and key polling (game bus).
 *  The target bus is inferred per-event, so a single subscriber handles both. */
@EventBusSubscriber(modid = TrueClothes.MODID, value = Dist.CLIENT)
public final class TrueClothesClient {

    public static final KeyMapping OPEN_CLOTHING = new KeyMapping(
            "key.trueclothes.open",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_N,
            "key.categories.trueclothes");

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(TCMenus.CLOTHING_MENU.get(), ClothingScreen::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CLOTHING);
    }

    /** Use a flat front-view sprite renderer for the clothing item (model is builtin/entity). */
    @SubscribeEvent
    public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private final BlockEntityWithoutLevelRenderer renderer = new ClothingItemRenderer();

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return renderer;
            }
        }, TCItems.CLOTHING.get());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (OPEN_CLOTHING.consumeClick()) {
            PacketDistributor.sendToServer(OpenClothingMenuPayload.INSTANCE);
        }
    }

    /** Free a player's composited skin texture when they leave view (no GPU-texture leak). */
    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() && event.getEntity() instanceof AbstractClientPlayer player) {
            SkinCompositor.forget(player.getId());
        }
    }

    /** Drop all composited skins on resource reload (pack/skin change) so they rebuild fresh. */
    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) rm -> SkinCompositor.clearAll());
    }

    /** Add the "open clothing" button to the vanilla survival inventory (Baubles-style). */
    @SubscribeEvent
    public static void onInventoryInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen inv) {
            int x = inv.getGuiLeft() + TCConfig.BUTTON_X.get();
            int y = inv.getGuiTop() + TCConfig.BUTTON_Y.get();
            event.addListener(new ClothingButton(x, y,
                    btn -> PacketDistributor.sendToServer(OpenClothingMenuPayload.INSTANCE)));
        }
    }

    private TrueClothesClient() {}
}
