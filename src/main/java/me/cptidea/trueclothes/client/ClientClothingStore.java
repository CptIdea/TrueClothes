package me.cptidea.trueclothes.client;

import me.cptidea.trueclothes.ClothingItem;
import me.cptidea.trueclothes.net.SyncClothingPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side mirror of every visible player's outfit, keyed by entity id: the worn garments in
 * equip order (oldest first). Each layer is a definition id + dye color; the compositor resolves
 * the actual texture/mask via {@link ClientClothingDefs}. Later layers draw on top.
 */
public final class ClientClothingStore {
    /** One worn garment: which definition, and its dye color (-1 = undyed). */
    public record Layer(ResourceLocation definitionId, int dyeColor) {}

    private static final Map<Integer, List<Layer>> BY_ENTITY = new ConcurrentHashMap<>();

    public static void handle(SyncClothingPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> setOutfit(payload.entityId(), payload.stacks()));
    }

    /** Replace a player's outfit from an equip-ordered list of garment stacks (oldest first). */
    public static void setOutfit(int entityId, List<ItemStack> orderedStacks) {
        List<Layer> layers = new ArrayList<>();
        for (ItemStack stack : orderedStacks) {
            ResourceLocation id = ClothingItem.definitionId(stack);
            if (id != null) {
                layers.add(new Layer(id, ClothingItem.dyeColor(stack)));
            }
        }
        if (layers.isEmpty()) {
            BY_ENTITY.remove(entityId);
        } else {
            BY_ENTITY.put(entityId, List.copyOf(layers));
        }
    }

    /** Worn layers for this player (equip order), or null if nothing is worn. */
    public static List<Layer> layersFor(int entityId) {
        return BY_ENTITY.get(entityId);
    }

    public static void forget(int entityId) {
        BY_ENTITY.remove(entityId);
    }

    private ClientClothingStore() {}
}
