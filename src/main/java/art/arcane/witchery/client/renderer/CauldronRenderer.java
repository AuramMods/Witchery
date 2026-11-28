package art.arcane.witchery.client.renderer;

import art.arcane.witchery.Witchery;
import art.arcane.witchery.block.entity.WitchesCauldronBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

public final class CauldronRenderer implements BlockEntityRenderer<WitchesCauldronBlockEntity> {
    private static final ResourceLocation LIQUID = ResourceLocation.fromNamespaceAndPath(Witchery.MODID, "block/brew_still");
    private static final RenderType SURFACE = RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS);
    private static final float NEAR_EDGE = 2 / 16F;
    private static final float FAR_EDGE = 14 / 16F;
    private static final int SURFACE_LIGHT = 200;

    public CauldronRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WitchesCauldronBlockEntity cauldron, float partialTick, PoseStack stack,
                       MultiBufferSource buffers, int light, int overlay) {
        double fullness = cauldron.clientFillFraction();
        if (fullness <= 0) return;

        int color = cauldron.clientBrewColor();
        if (color < 0) color = WitchesCauldronBlockEntity.DEFAULT_LIQUID_COLOR;
        float surfaceY = (float) (0.2 + 0.5 * fullness);
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(LIQUID);
        var pose = stack.last();
        var vertices = buffers.getBuffer(SURFACE);
        vertex(pose, vertices, FAR_EDGE, surfaceY, NEAR_EDGE, sprite.getU0(), sprite.getV1(), color, overlay);
        vertex(pose, vertices, NEAR_EDGE, surfaceY, NEAR_EDGE, sprite.getU1(), sprite.getV1(), color, overlay);
        vertex(pose, vertices, NEAR_EDGE, surfaceY, FAR_EDGE, sprite.getU1(), sprite.getV0(), color, overlay);
        vertex(pose, vertices, FAR_EDGE, surfaceY, FAR_EDGE, sprite.getU0(), sprite.getV0(), color, overlay);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer vertices, float x, float y, float z,
                               float u, float v, int color, int overlay) {
        vertices.vertex(pose.pose(), x, y, z).color((color >> 16 & 255) / 256F,
                        (color >> 8 & 255) / 256F, (color & 255) / 256F, 1)
                .uv(u, v).overlayCoords(overlay).uv2(SURFACE_LIGHT).normal(pose.normal(), 0, 1, 0).endVertex();
    }
}
