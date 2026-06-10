package me.cptidea.trueclothes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TCMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, TrueClothes.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<ClothingMenu>> CLOTHING_MENU =
            MENUS.register("clothing",
                    () -> new MenuType<>(ClothingMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private TCMenus() {}
}
