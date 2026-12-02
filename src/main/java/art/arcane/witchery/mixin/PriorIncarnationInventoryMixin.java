package art.arcane.witchery.mixin;

import art.arcane.witchery.ritual.PriorIncarnation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Inventory.class)
public abstract class PriorIncarnationInventoryMixin {
    // Vanilla and BigInventory both delegate pickups to this overload.
    @Redirect(method = "add(Lnet/minecraft/world/item/ItemStack;)Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;add(ILnet/minecraft/world/item/ItemStack;)Z"))
    private boolean witchery$insertDeathDrop(Inventory inventory, int slot, ItemStack stack) {
        return PriorIncarnation.insertDeathDrop(inventory, slot, stack);
    }
}
