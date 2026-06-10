package me.cptidea.trueclothes;

import me.cptidea.trueclothes.net.SyncClothingPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class ClothingMenu extends AbstractContainerMenu {
    // Slot layout: 0..7 = clothing (type*COLUMNS + column), then main inventory, then hotbar.
    private static final int CLOTHING_END = ClothingInventory.SIZE;   // 8
    private static final int INV_START = CLOTHING_END;                // 8
    private static final int INV_END = INV_START + 27;                // 35
    private static final int HOTBAR_END = INV_END + 9;                // 44

    // Clothing grid sits to the right of the player preview: rows = type (HEAD..FEET),
    // columns = the two sub-slots.
    private static final int[] COL_X = {112, 130};
    private static final int[] ROW_Y = {20, 38, 56, 74};

    // Empty-slot hints reused from vanilla armor sprites, one per type.
    private static final ResourceLocation[] SLOT_BG = {
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
    };

    private final IItemHandler clothing;
    private final ServerPlayer serverPlayer; // non-null only on the server
    private List<String> lastBroadcast;

    public ClothingMenu(int containerId, Inventory playerInv) {
        super(TCMenus.CLOTHING_MENU.get(), containerId);
        this.clothing = playerInv.player.getData(TCAttachments.CLOTHING_INV);
        this.serverPlayer = playerInv.player instanceof ServerPlayer sp ? sp : null;

        for (ClothingSlot type : ClothingSlot.VALUES) {
            for (int col = 0; col < ClothingInventory.COLUMNS; col++) {
                int index = type.ordinal() * ClothingInventory.COLUMNS + col;
                Slot slot = addSlot(new SlotItemHandler(clothing, index, COL_X[col], ROW_Y[type.ordinal()]) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return clothing.isItemValid(index, stack);
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }
                });
                slot.setBackground(InventoryMenu.BLOCK_ATLAS, SLOT_BG[type.ordinal()]);
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 126 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 186));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < CLOTHING_END) {
                // clothing slot -> player inventory
                if (!moveItemStackTo(stack, INV_START, HOTBAR_END, true)) return ItemStack.EMPTY;
            } else if (ClothingItem.slotOf(stack) != null) {
                // inventory -> either of its type's two sub-slots (first free)
                int base = ClothingItem.slotOf(stack).ordinal() * ClothingInventory.COLUMNS;
                if (!moveItemStackTo(stack, base, base + ClothingInventory.COLUMNS, false)) return ItemStack.EMPTY;
            } else if (index < INV_END) {
                if (!moveItemStackTo(stack, INV_END, HOTBAR_END, false)) return ItemStack.EMPTY;
            } else {
                if (!moveItemStackTo(stack, INV_START, INV_END, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    /** Each server tick while open: if the outfit changed, push the authoritative equip-ordered
     *  list to self + trackers. The client renders from this, so order never drifts. */
    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (serverPlayer == null) return;
        List<ItemStack> ordered = ClothingData.stacks(serverPlayer);
        // include dye so a color change re-syncs, not just item/order changes
        List<String> signature = ordered.stream()
                .map(s -> ClothingItem.definitionId(s) + "#" + ClothingItem.dyeColor(s))
                .toList();
        if (!signature.equals(lastBroadcast)) {
            lastBroadcast = signature;
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                    serverPlayer, new SyncClothingPayload(serverPlayer.getId(), ordered));
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player instanceof ServerPlayer sp) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                    sp, new SyncClothingPayload(sp.getId(), ClothingData.stacks(sp)));
        }
    }
}
