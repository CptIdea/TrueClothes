package me.cptidea.trueclothes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TCItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, TrueClothes.MODID);

    /** Single data-driven clothing item; the specific garment lives in its DataComponents. */
    public static final DeferredHolder<Item, ClothingItem> CLOTHING =
            ITEMS.register("clothing", () -> new ClothingItem(new Item.Properties().stacksTo(1)));

    private TCItems() {}
}
