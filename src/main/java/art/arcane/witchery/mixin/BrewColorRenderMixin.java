package art.arcane.witchery.mixin;

import art.arcane.witchery.brewing.BrewDye;
import art.arcane.witchery.client.renderer.BrewTintBuffer;
import art.arcane.witchery.registry.WitcheryEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Supply the tinted layer argument before Soft Imprints redirects the draw call.
@Mixin(value = LivingEntityRenderer.class, priority = 1100)
public abstract class BrewColorRenderMixin {
    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            ordinal = 0)
    private VertexConsumer witchery$tintBody(VertexConsumer vertices, LivingEntity entity) {
        int rgb = witchery$brewTint(entity);
        return rgb >= 0 ? new BrewTintBuffer(vertices, rgb) : vertices;
    }

    @ModifyArg(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/Entity;FFFFFF)V"),
            index = 1)
    private MultiBufferSource witchery$tintLayer(PoseStack pose, MultiBufferSource buffers, int light, Entity entity,
                                                float limbSwing, float limbAmount, float partialTick, float age,
                                                float headYaw, float headPitch) {
        int rgb = witchery$brewTint((LivingEntity) entity);
        return rgb >= 0 ? type -> new BrewTintBuffer(buffers.getBuffer(type), rgb) : buffers;
    }

    @Unique
    private static int witchery$brewTint(LivingEntity entity) {
        var effect = entity.getEffect(WitcheryEffects.COLORFUL.get());
        return effect == null ? -1 : BrewDye.byLegacyId(effect.getAmplifier()).rgb();
    }
}
