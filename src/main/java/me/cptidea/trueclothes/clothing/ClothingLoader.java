package me.cptidea.trueclothes.clothing;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.cptidea.trueclothes.ClothingSlot;
import me.cptidea.trueclothes.TrueClothes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.InputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads clothing definitions (and their referenced PNG bytes) from datapacks:
 *   data/&lt;ns&gt;/clothing/&lt;id&gt;.json   + the .png files it references (also under data/).
 * Bad/missing files are logged and skipped — never fatal.
 */
public class ClothingLoader extends SimplePreparableReloadListener<Map<ResourceLocation, ClothingEntry>> {
    private static final Gson GSON = new Gson();
    private static final String DIR = "clothing";

    @Override
    protected Map<ResourceLocation, ClothingEntry> prepare(ResourceManager rm, ProfilerFiller profiler) {
        Map<ResourceLocation, ClothingEntry> out = new HashMap<>();
        for (Map.Entry<ResourceLocation, Resource> e :
                rm.listResources(DIR, loc -> loc.getPath().endsWith(".json")).entrySet()) {
            ResourceLocation file = e.getKey();
            ResourceLocation id = idFromFile(file);
            try (Reader reader = e.getValue().openAsReader()) {
                JsonObject json = GsonHelper.fromJson(GSON, reader, JsonObject.class);
                out.put(id, parse(rm, id, json));
            } catch (Exception ex) {
                TrueClothes.LOG.error("Skipping invalid clothing definition {}", file, ex);
            }
        }
        return out;
    }

    @Override
    protected void apply(Map<ResourceLocation, ClothingEntry> loaded, ResourceManager rm, ProfilerFiller profiler) {
        ServerClothing.setAll(loaded);
        Map<ResourceLocation, ClothingMeta> meta = new HashMap<>();
        loaded.forEach((id, e) -> meta.put(id, e.meta()));
        ClothingDefs.setMeta(meta);
        TrueClothes.LOG.info("Loaded {} clothing definition(s)", loaded.size());
    }

    private static ClothingEntry parse(ResourceManager rm, ResourceLocation id, JsonObject json) throws Exception {
        ClothingSlot slot = ClothingSlot.valueOf(GsonHelper.getAsString(json, "slot").toUpperCase());
        Map<String, String> names = readStringMap(json, "name");
        Map<String, String> desc = readStringMap(json, "description");
        boolean translucent = GsonHelper.getAsBoolean(json, "translucent", false);
        String rarity = GsonHelper.getAsString(json, "rarity", "common");

        JsonObject textures = GsonHelper.getAsJsonObject(json, "textures");
        boolean hasMale = textures.has("male");
        boolean hasFemale = textures.has("female");
        byte[] male = hasMale ? readBytes(rm, ResourceLocation.parse(GsonHelper.getAsString(textures, "male"))) : new byte[0];
        byte[] female = hasFemale
                ? readBytes(rm, ResourceLocation.parse(GsonHelper.getAsString(textures, "female")))
                : new byte[0];

        boolean dyeable = false;
        int defaultColor = 0xFFFFFF;
        byte[] dyeMask = new byte[0];
        if (json.has("dye")) {
            JsonObject dye = GsonHelper.getAsJsonObject(json, "dye");
            dyeable = GsonHelper.getAsBoolean(dye, "dyeable", false);
            defaultColor = parseColor(GsonHelper.getAsString(dye, "default", "#FFFFFF"));
            if (dye.has("mask")) {
                dyeMask = readBytes(rm, ResourceLocation.parse(GsonHelper.getAsString(dye, "mask")));
            }
        }

        ClothingMeta meta = new ClothingMeta(slot, names, desc, dyeable, defaultColor, translucent, rarity, hasMale, hasFemale);
        return new ClothingEntry(id, meta, male, female, dyeMask);
    }

    private static Map<String, String> readStringMap(JsonObject json, String key) {
        Map<String, String> map = new HashMap<>();
        if (json.has(key) && json.get(key).isJsonObject()) {
            for (Map.Entry<String, com.google.gson.JsonElement> e : json.getAsJsonObject(key).entrySet()) {
                map.put(e.getKey(), e.getValue().getAsString());
            }
        }
        return map;
    }

    private static byte[] readBytes(ResourceManager rm, ResourceLocation loc) throws Exception {
        Resource res = rm.getResource(loc).orElseThrow(() ->
                new IllegalStateException("Texture not found in datapack: " + loc));
        try (InputStream in = res.open()) {
            return in.readAllBytes();
        }
    }

    private static int parseColor(String hex) {
        return (int) (Long.parseLong(hex.replace("#", ""), 16) & 0xFFFFFF);
    }

    private static ResourceLocation idFromFile(ResourceLocation file) {
        String path = file.getPath(); // e.g. "clothing/blazer.json"
        String trimmed = path.substring(DIR.length() + 1, path.length() - ".json".length());
        return ResourceLocation.fromNamespaceAndPath(file.getNamespace(), trimmed);
    }
}
