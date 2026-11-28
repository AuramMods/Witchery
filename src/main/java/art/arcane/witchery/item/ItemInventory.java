package art.arcane.witchery.item;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

final class ItemInventory {
    private ItemInventory() {}

    static NonNullList<ItemStack> load(ItemStack container, int size) {
        var contents = NonNullList.withSize(size, ItemStack.EMPTY);
        var inventory = container.getTagElement("Inventory");
        if (inventory == null) return contents;
        for (Tag tag : inventory.getList("Items", Tag.TAG_COMPOUND)) {
            var entry = (CompoundTag) tag;
            int slot = slot(entry);
            if (slot < size) contents.set(slot, WitcheryIngredient.loadInventoryStack(entry));
        }
        return contents;
    }

    static void save(ItemStack container, List<ItemStack> contents) {
        var inventory = container.getOrCreateTagElement("Inventory");
        var pending = new CompoundTag[contents.size()];
        for (Tag tag : inventory.getList("Items", Tag.TAG_COMPOUND)) {
            var entry = (CompoundTag) tag;
            int slot = slot(entry);
            if (slot < contents.size() && contents.get(slot).isEmpty() && hasItemRecord(entry)
                    && WitcheryIngredient.loadInventoryStack(entry.copy()).isEmpty()) {
                // An unavailable item may become usable once the original registry is recovered.
                pending[slot] = entry;
            }
        }
        var items = new ListTag();
        for (int slot = 0; slot < contents.size(); slot++) {
            ItemStack stack = contents.get(slot);
            if (!stack.isEmpty()) {
                var entry = new CompoundTag();
                entry.putByte("Slot", (byte) slot);
                items.add(stack.save(entry));
            } else if (pending[slot] != null) {
                items.add(pending[slot]);
            }
        }
        inventory.put("Items", items);
    }

    static void appendFirstSlot(ItemStack container, int targetSlot, ItemStack source) {
        var inventory = container.getOrCreateTagElement("Inventory");
        var items = inventory.getList("Items", Tag.TAG_COMPOUND);
        items.removeIf(tag -> slot((CompoundTag) tag) == targetSlot);
        var from = source.getTagElement("Inventory");
        if (from != null) {
            for (Tag tag : from.getList("Items", Tag.TAG_COMPOUND)) {
                var entry = (CompoundTag) tag;
                if (slot(entry) == 0 && hasItemRecord(entry)) {
                    var added = entry.copy();
                    added.putByte("Slot", (byte) targetSlot);
                    items.add(added);
                }
            }
        }
        inventory.put("Items", items);
    }

    private static int slot(CompoundTag entry) {
        return entry.getByte("Slot") & 255;
    }

    private static boolean hasItemRecord(CompoundTag entry) {
        if (entry.getByte("Count") <= 0) return false;
        if (entry.contains("id", Tag.TAG_ANY_NUMERIC)) return entry.getInt("id") != 0;
        var id = ResourceLocation.tryParse(entry.getString("id"));
        return id != null && !id.getPath().isEmpty() && !id.toString().equals("minecraft:air");
    }
}
