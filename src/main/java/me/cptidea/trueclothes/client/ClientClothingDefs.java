package me.cptidea.trueclothes.client;

import com.mojang.blaze3d.platform.NativeImage;
import me.cptidea.trueclothes.TrueClothes;
import me.cptidea.trueclothes.clothing.ClothingDefs;
import me.cptidea.trueclothes.clothing.ClothingEntry;
import me.cptidea.trueclothes.clothing.ClothingMeta;
import me.cptidea.trueclothes.net.SyncClothingDefsPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Client-side clothing definitions: decodes the synced PNG bytes into CPU {@link NativeImage}s
 * (read pixel-by-pixel during compositing) and keeps metadata. Also mirrors metadata into the
 * shared {@link ClothingDefs}.
 */
public final class ClientClothingDefs {
    /** Decoded textures for one definition; female/dyeMask may be null. */
    public record ClientEntry(ClothingMeta meta, NativeImage male, NativeImage female, NativeImage dyeMask) {
        public NativeImage textureFor(boolean slim) {
            if (slim) return female != null ? female : male;
            return male != null ? male : female;
        }
    }

    private static Map<ResourceLocation, ClientEntry> entries = Map.of();

    public static void handle(SyncClothingDefsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClothingIcons.clear();
            entries.values().forEach(ClientClothingDefs::closeEntry);

            Map<ResourceLocation, ClientEntry> map = new HashMap<>();
            Map<ResourceLocation, ClothingMeta> metaMap = new HashMap<>();
            for (ClothingEntry e : payload.entries()) {
                NativeImage male = decode(e.male());
                if (male == null) continue; // a garment must have at least the base texture
                NativeImage female = e.hasFemale() ? decode(e.female()) : null;
                NativeImage mask = e.hasDyeMask() ? decode(e.dyeMask()) : null;
                map.put(e.id(), new ClientEntry(e.meta(), male, female, mask));
                metaMap.put(e.id(), e.meta());
            }
            entries = Map.copyOf(map);
            ClothingDefs.setMeta(metaMap);
            TrueClothes.LOG.info("Received {} clothing definition(s) from server", entries.size());
        });
    }

    public static ClientEntry get(ResourceLocation id) {
        return entries.get(id);
    }

    public static Map<ResourceLocation, ClientEntry> all() {
        return entries;
    }

    private static NativeImage decode(byte[] bytes) {
        try {
            return NativeImage.read(new ByteArrayInputStream(bytes));
        } catch (Exception ex) {
            TrueClothes.LOG.error("Could not decode clothing texture", ex);
            return null;
        }
    }

    private static void closeEntry(ClientEntry e) {
        if (e.male() != null) e.male().close();
        if (e.female() != null) e.female().close();
        if (e.dyeMask() != null) e.dyeMask().close();
    }

    private ClientClothingDefs() {}
}
