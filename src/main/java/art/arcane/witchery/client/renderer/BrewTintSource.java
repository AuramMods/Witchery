package art.arcane.witchery.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;

public record BrewTintSource(MultiBufferSource original, LivingEntity entity, int rgb) implements MultiBufferSource {
    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return new BrewTintBuffer(original.getBuffer(type), rgb);
    }
}
