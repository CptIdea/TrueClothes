package me.cptidea.trueclothes;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Convenience accessors for the player's equipped clothing. */
public final class ClothingData {

    public static ClothingInventory inventory(Player player) {
        return player.getData(TCAttachments.CLOTHING_INV);
    }

    /** Equipped garments in the order they were put on (paint order); empties excluded. */
    public static List<ItemStack> stacks(Player player) {
        return inventory(player).orderedStacks();
    }

    private ClothingData() {}
}
