package me.cptidea.trueclothes.clothing;

import me.cptidea.trueclothes.ClothingSlot;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * A fully-loaded clothing definition: metadata + raw PNG bytes for each variant/mask.
 * The server reads these from datapacks; the same record is sent to clients, which turn the
 * bytes into dynamic textures. Empty byte arrays mean "variant absent".
 */
public record ClothingEntry(ResourceLocation id, ClothingMeta meta, byte[] male, byte[] female, byte[] dyeMask) {

    public static final StreamCodec<RegistryFriendlyByteBuf, ClothingEntry> STREAM_CODEC = StreamCodec.of(
            (buf, e) -> {
                buf.writeResourceLocation(e.id);
                writeMeta(buf, e.meta);
                buf.writeByteArray(e.male);
                buf.writeByteArray(e.female);
                buf.writeByteArray(e.dyeMask);
            },
            buf -> new ClothingEntry(
                    buf.readResourceLocation(),
                    readMeta(buf),
                    buf.readByteArray(),
                    buf.readByteArray(),
                    buf.readByteArray()));

    private static void writeMeta(FriendlyByteBuf buf, ClothingMeta m) {
        buf.writeEnum(m.slot());
        writeStringMap(buf, m.names());
        writeStringMap(buf, m.descriptions());
        buf.writeBoolean(m.dyeable());
        buf.writeVarInt(m.defaultColor());
        buf.writeBoolean(m.translucent());
        buf.writeUtf(m.rarity());
        buf.writeBoolean(m.hasMale());
        buf.writeBoolean(m.hasFemale());
    }

    private static ClothingMeta readMeta(FriendlyByteBuf buf) {
        ClothingSlot slot = buf.readEnum(ClothingSlot.class);
        Map<String, String> names = readStringMap(buf);
        Map<String, String> desc = readStringMap(buf);
        boolean dyeable = buf.readBoolean();
        int color = buf.readVarInt();
        boolean translucent = buf.readBoolean();
        String rarity = buf.readUtf();
        boolean hasMale = buf.readBoolean();
        boolean hasFemale = buf.readBoolean();
        return new ClothingMeta(slot, names, desc, dyeable, color, translucent, rarity, hasMale, hasFemale);
    }

    private static void writeStringMap(FriendlyByteBuf buf, Map<String, String> map) {
        buf.writeVarInt(map.size());
        for (Map.Entry<String, String> e : map.entrySet()) {
            buf.writeUtf(e.getKey());
            buf.writeUtf(e.getValue());
        }
    }

    private static Map<String, String> readStringMap(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        Map<String, String> map = new java.util.HashMap<>(Math.max(4, n));
        for (int i = 0; i < n; i++) {
            String k = buf.readUtf();
            map.put(k, buf.readUtf());
        }
        return map;
    }

    public boolean hasFemale() {
        return female != null && female.length > 0;
    }

    public boolean hasDyeMask() {
        return dyeMask != null && dyeMask.length > 0;
    }
}
