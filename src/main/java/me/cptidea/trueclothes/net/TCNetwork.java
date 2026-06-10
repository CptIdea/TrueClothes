package me.cptidea.trueclothes.net;

import me.cptidea.trueclothes.ClothingData;
import me.cptidea.trueclothes.ClothingInventory;
import me.cptidea.trueclothes.ClothingItem;
import me.cptidea.trueclothes.ClothingMenu;
import me.cptidea.trueclothes.TCComponents;
import me.cptidea.trueclothes.TCConfig;
import me.cptidea.trueclothes.clothing.ClothingMeta;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class TCNetwork {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                OpenClothingMenuPayload.TYPE,
                OpenClothingMenuPayload.CODEC,
                TCNetwork::onOpenMenu);

        registrar.playToServer(
                DyeEquippedPayload.TYPE,
                DyeEquippedPayload.CODEC,
                TCNetwork::onDyeEquipped);

        // The handlers reference client-only code; use lambdas (not method refs) so the
        // client classes are not resolved during registration on a dedicated server.
        registrar.playToClient(
                SyncClothingPayload.TYPE,
                SyncClothingPayload.CODEC,
                (payload, context) ->
                        me.cptidea.trueclothes.client.ClientClothingStore.handle(payload, context));

        registrar.playToClient(
                SyncClothingDefsPayload.TYPE,
                SyncClothingDefsPayload.CODEC,
                (payload, context) ->
                        me.cptidea.trueclothes.client.ClientClothingDefs.handle(payload, context));
    }

    private static void onOpenMenu(OpenClothingMenuPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (id, inv, p) -> new ClothingMenu(id, inv),
                        Component.translatable("container.trueclothes.clothing")));
            }
        });
    }

    private static void onDyeEquipped(DyeEquippedPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!TCConfig.DYEING_ENABLED.get()) return;
            if (!(context.player() instanceof ServerPlayer serverPlayer)) return;
            ClothingInventory inv = ClothingData.inventory(serverPlayer);

            // pick the most-recently-equipped dyeable garment
            int target = -1, bestOrder = -1;
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                ClothingMeta meta = ClothingItem.metaOf(s);
                if (meta != null && meta.dyeable() && inv.orderOf(i) > bestOrder) {
                    bestOrder = inv.orderOf(i);
                    target = i;
                }
            }
            if (target < 0) return;

            ItemStack garment = inv.getStackInSlot(target);
            if (payload.color() < 0) {
                garment.remove(TCComponents.DYE.get());
            } else {
                garment.set(TCComponents.DYE.get(), payload.color() & 0xFFFFFF);
            }
            // the open ClothingMenu's per-tick broadcastChanges re-syncs the outfit (incl. dye)
        });
    }

    private TCNetwork() {}
}
