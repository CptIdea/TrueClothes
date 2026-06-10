package me.cptidea.trueclothes.net;

import me.cptidea.trueclothes.TrueClothes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: dye the player's last-equipped dyeable garment to {@code color} (-1 = clear). */
public record DyeEquippedPayload(int color) implements CustomPacketPayload {
    public static final Type<DyeEquippedPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrueClothes.MODID, "dye_equipped"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DyeEquippedPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, DyeEquippedPayload::color, DyeEquippedPayload::new);

    @Override
    public Type<DyeEquippedPayload> type() {
        return TYPE;
    }
}
