package art.arcane.witchery.mixin;

import art.arcane.witchery.brewing.BrewDye;
import art.arcane.witchery.client.renderer.BrewTintSource;
import art.arcane.witchery.registry.WitcheryEffects;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(LivingEntityRenderer.class)
public abstract class BrewColorRenderMixin {
    // The body and its layers share a buffer source, even when another mod redirects their draw calls.
    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            argsOnly = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getRenderType(Lnet/minecraft/world/entity/LivingEntity;ZZZ)Lnet/minecraft/client/renderer/RenderType;"))
    private MultiBufferSource witchery$tintModelBuffers(MultiBufferSource buffers, LivingEntity entity) {
        var effect = entity.getEffect(WitcheryEffects.COLORFUL.get());
        return effect == null ? buffers : new BrewTintSource(buffers, entity, BrewDye.byLegacyId(effect.getAmplifier()).rgb());
    }

    // Nameplates and Forge's post-render event receive the caller's original buffers.
    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            argsOnly = true, slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSpectator()Z")),
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private MultiBufferSource witchery$restoreModelBuffers(MultiBufferSource buffers, LivingEntity entity) {
        return buffers instanceof BrewTintSource tint && tint.entity() == entity ? tint.original() : buffers;
    }
}
