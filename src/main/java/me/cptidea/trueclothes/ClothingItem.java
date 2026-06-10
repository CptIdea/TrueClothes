package me.cptidea.trueclothes;

import me.cptidea.trueclothes.clothing.ClothingDefs;
import me.cptidea.trueclothes.clothing.ClothingMeta;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * The single clothing item. What it actually is comes from its {@link TCComponents#DEFINITION}
 * component (an id into the data-driven {@link ClothingDefs}); an optional {@link TCComponents#DYE}
 * holds its color. Name, slot, tooltip are read from the definition.
 */
public class ClothingItem extends Item {
    public ClothingItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(ResourceLocation definitionId) {
        ItemStack stack = new ItemStack(TCItems.CLOTHING.get());
        stack.set(TCComponents.DEFINITION.get(), definitionId);
        return stack;
    }

    public static ResourceLocation definitionId(ItemStack stack) {
        return stack.get(TCComponents.DEFINITION.get());
    }

    public static ClothingMeta metaOf(ItemStack stack) {
        ResourceLocation id = definitionId(stack);
        return id == null ? null : ClothingDefs.get(id);
    }

    public static ClothingSlot slotOf(ItemStack stack) {
        ClothingMeta meta = metaOf(stack);
        return meta == null ? null : meta.slot();
    }

    /** Dye color, or -1 if undyed. */
    public static int dyeColor(ItemStack stack) {
        Integer color = stack.get(TCComponents.DYE.get());
        return color == null ? -1 : color;
    }

    @Override
    public Component getName(ItemStack stack) {
        ClothingMeta meta = metaOf(stack);
        if (meta == null) return Component.translatable("item.trueclothes.clothing");
        return Component.literal(meta.name(TCLang.current()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ClothingMeta meta = metaOf(stack);
        if (meta == null) {
            tooltip.add(Component.translatable("tooltip.trueclothes.unconfigured").withStyle(ChatFormatting.RED));
            return;
        }

        // Single line: Slot | Gender | Dyeable | Color   (each a distinct color, bold;
        // separators stay thin/grey — build from an empty root so bold isn't inherited).
        MutableComponent line = Component.empty();
        line.append(seg(
                Component.translatable("trueclothes.slot." + meta.slot().name().toLowerCase()),
                ChatFormatting.DARK_AQUA));
        line.append(sep()).append(seg(
                Component.translatable("trueclothes.gender." + meta.genderKey()),
                ChatFormatting.BLUE));
        if (meta.dyeable()) {
            line.append(sep()).append(seg(
                    Component.translatable("tooltip.trueclothes.dyeable"),
                    ChatFormatting.DARK_GREEN));
        }
        int dye = dyeColor(stack);
        if (dye >= 0) {
            DyeColor nearest = nearestDye(dye);
            line.append(sep()).append(seg(
                    Component.translatable("color.minecraft." + nearest.getName()),
                    ChatFormatting.DARK_PURPLE));
        }
        tooltip.add(line);

        String desc = meta.description(TCLang.current());
        if (desc != null && !desc.isEmpty()) {
            tooltip.add(Component.literal(desc).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    private static MutableComponent seg(Component text, ChatFormatting color) {
        return text.copy().withStyle(color, ChatFormatting.BOLD);
    }

    private static MutableComponent sep() {
        return Component.literal(" | ").withStyle(ChatFormatting.DARK_GRAY);
    }

    private static DyeColor nearestDye(int rgb) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        DyeColor best = DyeColor.WHITE;
        long bestDist = Long.MAX_VALUE;
        for (DyeColor d : DyeColor.values()) {
            int c = d.getFireworkColor();
            long dr = ((c >> 16) & 0xFF) - r, dg = ((c >> 8) & 0xFF) - g, db = (c & 0xFF) - b;
            long dist = dr * dr + dg * dg + db * db;
            if (dist < bestDist) {
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }
}
