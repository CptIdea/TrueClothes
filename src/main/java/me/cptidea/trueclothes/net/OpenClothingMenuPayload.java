package me.cptidea.trueclothes.net;

import me.cptidea.trueclothes.TrueClothes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: "open my clothing screen". Carries no data. */
public record OpenClothingMenuPayload() implements CustomPacketPayload {
    public static final OpenClothingMenuPayload INSTANCE = new OpenClothingMenuPayload();

    public static final Type<OpenClothingMenuPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID, "open_clothing_menu"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenClothingMenuPayload> CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<OpenClothingMenuPayload> type() {
        return TYPE;
    }
}
