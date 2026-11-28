package art.arcane.witchery.mixin;

import art.arcane.witchery.client.renderer.HeldItemPose;
import art.arcane.witchery.item.CaneSwordItem;
import art.arcane.witchery.item.HandBowItem;
import art.arcane.witchery.item.HuntsmanSpearItem;
import art.arcane.witchery.item.MysticBranchItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemRenderer.class)
abstract class HeldItemRenderMixin {
    @Redirect(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V"))
    private void witchery$passHolder(ItemRenderer renderer, ItemStack stack, ItemDisplayContext display, boolean left,
                                     PoseStack pose, MultiBufferSource buffers, int light, int overlay, BakedModel model,
                                     LivingEntity holder, ItemStack rendered, ItemDisplayContext context, boolean leftHand,
                                     PoseStack transform, MultiBufferSource target, Level level, int packedLight,
                                     int packedOverlay, int seed) {
        var item = stack.getItem();
        if (holder != null && (item instanceof HandBowItem || item instanceof MysticBranchItem
                || item instanceof HuntsmanSpearItem || item instanceof CaneSwordItem)) {
            HeldItemPose.renderWithHolder(holder, stack, () -> renderer.render(stack, display, left, pose, buffers, light, overlay, model));
        } else {
            renderer.render(stack, display, left, pose, buffers, light, overlay, model);
        }
    }
}
