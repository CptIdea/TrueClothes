package me.cptidea.trueclothes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Shapeless crafting: one dyeable clothing item + one or more dyes -> the clothing with its
 * {@link TCComponents#DYE} set to the averaged dye color. Disabled if dyeing is off in config.
 */
public class ClothingDyeRecipe extends CustomRecipe {
    public ClothingDyeRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!TCConfig.DYEING_ENABLED.get()) return false;
        ItemStack clothing = ItemStack.EMPTY;
        boolean hasDye = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (s.isEmpty()) continue;
            if (s.getItem() instanceof DyeItem) {
                hasDye = true;
            } else if (s.getItem() instanceof ClothingItem && ClothingDyeRecipe.isDyeable(s)) {
                if (!clothing.isEmpty()) return false; // only one garment
                clothing = s;
            } else {
                return false; // anything else invalidates
            }
        }
        return !clothing.isEmpty() && hasDye;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack clothing = ItemStack.EMPTY;
        List<DyeColor> dyes = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (s.isEmpty()) continue;
            if (s.getItem() instanceof DyeItem dye) {
                dyes.add(dye.getDyeColor());
            } else if (s.getItem() instanceof ClothingItem) {
                clothing = s;
            }
        }
        if (clothing.isEmpty() || dyes.isEmpty()) return ItemStack.EMPTY;

        long r = 0, g = 0, b = 0;
        for (DyeColor dye : dyes) {
            int c = dye.getFireworkColor();
            r += (c >> 16) & 0xFF;
            g += (c >> 8) & 0xFF;
            b += c & 0xFF;
        }
        int color = (((int) (r / dyes.size())) << 16) | (((int) (g / dyes.size())) << 8) | ((int) (b / dyes.size()));

        ItemStack out = clothing.copy();
        out.setCount(1);
        out.set(TCComponents.DYE.get(), color);
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TCRecipes.CLOTHING_DYE.get();
    }

    private static boolean isDyeable(ItemStack stack) {
        var meta = ClothingItem.metaOf(stack);
        return meta != null && meta.dyeable();
    }
}
