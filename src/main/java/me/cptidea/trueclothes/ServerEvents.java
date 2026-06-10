package me.cptidea.trueclothes;

import me.cptidea.trueclothes.clothing.ClothingLoader;
import me.cptidea.trueclothes.clothing.ServerClothing;
import me.cptidea.trueclothes.net.SyncClothingDefsPayload;
import me.cptidea.trueclothes.net.SyncClothingPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Keeps clients informed of which player wears what (game event bus). */
@EventBusSubscriber(modid = TrueClothes.MODID)
public final class ServerEvents {

    /** When a viewer starts tracking a player, tell them that player's clothing. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target
                && event.getEntity() instanceof ServerPlayer viewer) {
            PacketDistributor.sendToPlayer(viewer,
                    new SyncClothingPayload(target.getId(), ClothingData.stacks(target)));
        }
    }

    /** On login, push the player's own outfit back to themselves. */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            broadcast(player);
        }
    }

    /** After respawn the player is a new entity instance — re-sync (kept clothing, kept order). */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            broadcast(player);
        }
    }

    /** Dimension changes also re-create tracking; re-sync to be safe. */
    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            broadcast(player);
        }
    }

    private static void broadcast(ServerPlayer player) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                player, new SyncClothingPayload(player.getId(), ClothingData.stacks(player)));
    }

    // --- data-driven clothing definitions ---

    /** Register the datapack reader for clothing definitions. */
    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new ClothingLoader());
    }

    /** Send all clothing definitions to clients on join and on /reload. */
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        SyncClothingDefsPayload payload = new SyncClothingDefsPayload(List.copyOf(ServerClothing.all().values()));
        if (event.getPlayer() != null) {
            PacketDistributor.sendToPlayer(event.getPlayer(), payload);
        } else {
            event.getPlayerList().getPlayers().forEach(p -> PacketDistributor.sendToPlayer(p, payload));
        }
    }

    private ServerEvents() {}
}
