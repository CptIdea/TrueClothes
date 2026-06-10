package me.cptidea.trueclothes;

import me.cptidea.trueclothes.clothing.ClothingDefs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Comparator;
import java.util.function.Supplier;

public final class TCTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TrueClothes.MODID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.trueclothes"))
                    .icon(() -> new ItemStack(TCItems.CLOTHING.get()))
                    .displayItems((params, output) ->
                            ClothingDefs.ids().stream()
                                    .sorted(Comparator.comparing(ResourceLocation::toString))
                                    .forEach(id -> output.accept(ClothingItem.of(id))))
                    .build());

    private TCTabs() {}
}
