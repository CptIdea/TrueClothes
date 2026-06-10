package me.cptidea.trueclothes;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The player's clothing slots: {@link ClothingSlot#COUNT} types x {@link #COLUMNS} sub-slots.
 * Both sub-slots of a type accept any {@link ClothingItem} of that type.
 * <p>
 * Each occupied slot remembers the order it was put on (a monotonic counter); garments are
 * rendered in that equip order, so later-worn pieces draw over earlier ones regardless of
 * type or column — letting you tuck a shirt into pants, build jumpsuits, or throw a coat
 * over everything just by the order you equip them.
 */
public class ClothingInventory extends ItemStackHandler {
    public static final int COLUMNS = 2;
    public static final int SIZE = ClothingSlot.COUNT * COLUMNS;

    private int[] order = new int[SIZE];
    private int counter = 0;

    public ClothingInventory() {
        super(SIZE);
    }

    @Override
    public void setSize(int size) {
        // Always keep exactly SIZE slots, even when loading older save data that
        // persisted a different size (otherwise getStackInSlot(i) goes out of range).
        super.setSize(SIZE);
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (order == null || slot < 0 || slot >= order.length) return;
        if (getStackInSlot(slot).isEmpty()) {
            order[slot] = 0;
        } else if (order[slot] == 0) {
            order[slot] = ++counter;
        }
    }

    /** Equip-order counter for a slot (0 = empty/never equipped); higher = put on more recently. */
    public int orderOf(int slot) {
        return slot >= 0 && slot < order.length ? order[slot] : 0;
    }

    /** Equipped garments, oldest-equipped first (paint order); empties excluded. */
    public List<ItemStack> orderedStacks() {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < getSlots(); i++) {
            if (!getStackInSlot(i).isEmpty()) indices.add(i);
        }
        indices.sort(Comparator.comparingInt(i -> order[i]));
        List<ItemStack> out = new ArrayList<>(indices.size());
        for (int i : indices) out.add(getStackInSlot(i));
        return out;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (stack.isEmpty()) return true;
        ClothingSlot type = ClothingItem.slotOf(stack);
        return type != null && type.ordinal() == slot / COLUMNS;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = super.serializeNBT(provider);
        tag.putIntArray("EquipOrder", order.clone());
        tag.putInt("EquipCounter", counter);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        super.deserializeNBT(provider, tag);
        int[] saved = tag.getIntArray("EquipOrder");
        order = new int[SIZE];
        if (saved.length == SIZE) System.arraycopy(saved, 0, order, 0, SIZE);
        counter = tag.getInt("EquipCounter");
    }
}
