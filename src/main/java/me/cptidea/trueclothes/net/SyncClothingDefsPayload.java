package me.cptidea.trueclothes.net;

import me.cptidea.trueclothes.TrueClothes;
import me.cptidea.trueclothes.clothing.ClothingEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Server -> client: the full set of clothing definitions (metadata + texture bytes). */
public record SyncClothingDefsPayload(List<ClothingEntry> entries) implements CustomPacketPayload {
    public static final Type<SyncClothingDefsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID, "sync_clothing_defs"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncClothingDefsPayload> CODEC =
            StreamCodec.composite(
                    ClothingEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), SyncClothingDefsPayload::entries,
                    SyncClothingDefsPayload::new);

    @Override
    public Type<SyncClothingDefsPayload> type() {
        return TYPE;
    }
}
