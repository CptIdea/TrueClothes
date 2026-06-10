package me.cptidea.trueclothes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TCRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, TrueClothes.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<ClothingDyeRecipe>> CLOTHING_DYE =
            RECIPE_SERIALIZERS.register("clothing_dye",
                    () -> new SimpleCraftingRecipeSerializer<>(ClothingDyeRecipe::new));

    private TCRecipes() {}
}
