package me.cptidea.trueclothes.net;

import me.cptidea.trueclothes.TrueClothes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Server -> client: player {@code entityId}'s full outfit (one entry per clothing slot, may be empty). */
public record SyncClothingPayload(int entityId, List<ItemStack> stacks) implements CustomPacketPayload {
    public static final Type<SyncClothingPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID, "sync_clothing"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncClothingPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SyncClothingPayload::entityId,
                    ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), SyncClothingPayload::stacks,
                    SyncClothingPayload::new);

    @Override
    public Type<SyncClothingPayload> type() {
        return TYPE;
    }
}
