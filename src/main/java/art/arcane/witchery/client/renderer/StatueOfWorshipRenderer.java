package art.arcane.witchery.client.renderer;

import art.arcane.witchery.Witchery;
import art.arcane.witchery.block.StatueOfWorshipBlock;
import art.arcane.witchery.block.entity.StatueOfWorshipBlockEntity;
import art.arcane.witchery.client.ClientPlayerAppearance;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public final class StatueOfWorshipRenderer implements BlockEntityRenderer<StatueOfWorshipBlockEntity> {
    public static final ModelLayerLocation STONE_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Witchery.MODID, "statueofworship"), "stone");
    public static final ModelLayerLocation SLIM_STONE_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Witchery.MODID, "statueofworship"), "slim_stone");
    private static final ResourceLocation STONE = ResourceLocation.fromNamespaceAndPath(
            Witchery.MODID, "textures/block/statueofworship.png");
    private static final ClientPlayerAppearance STEVE = new ClientPlayerAppearance(
            ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png"), "default");

    private final HumanoidModel<LivingEntity> normal;
    private final HumanoidModel<LivingEntity> slim;
    private final HumanoidModel<LivingEntity> stone;
    private final HumanoidModel<LivingEntity> slimStone;

    public StatueOfWorshipRenderer(BlockEntityRendererProvider.Context context) {
        normal = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER));
        slim = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM));
        stone = new HumanoidModel<>(context.bakeLayer(STONE_LAYER));
        slimStone = new HumanoidModel<>(context.bakeLayer(SLIM_STONE_LAYER));
        pose(normal);
        pose(slim);
        pose(stone);
        pose(slimStone);
    }

    public static LayerDefinition layer() {
        return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0), 64, 32);
    }

    public static LayerDefinition slimLayer() {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var root = mesh.getRoot();
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-2, -2, -2, 3, 12, 4), PartPose.offset(-5, 2.5F, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror()
                .addBox(-1, -2, -2, 3, 12, 4), PartPose.offset(5, 2.5F, 0));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void pose(HumanoidModel<?> model) {
        // The old renderer held an item in each hand and sampled the biped pose at age -0.1.
        float age = -0.1F;
        float swing = Mth.sin(age * 0.067F) * 0.05F;
        float roll = Mth.cos(age * 0.09F) * 0.05F + 0.05F;
        model.young = true;
        model.rightArm.setRotation(-Mth.PI / 10 + swing, 0, roll);
        model.leftArm.setRotation(-Mth.PI / 10 - swing, 0, -roll);
        model.rightLeg.z = model.leftLeg.z = 0.1F;
    }

    @Override
    public void render(StatueOfWorshipBlockEntity statue, float partialTick, PoseStack pose, MultiBufferSource buffer,
                       int light, int overlay) {
        var appearance = statue.owner().isEmpty() ? STEVE : ClientPlayerAppearance.of(statue.owner());
        draw(appearance, statue.getBlockState().getValue(StatueOfWorshipBlock.FACING), pose, buffer, light, overlay);
    }

    public void renderItem(PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        draw(STEVE, Direction.NORTH, pose, buffer, light, overlay);
    }

    private void draw(ClientPlayerAppearance appearance, Direction facing, PoseStack pose, MultiBufferSource buffer,
                      int light, int overlay) {
        boolean slimSkin = "slim".equals(appearance.model());
        var skin = slimSkin ? slim : normal;
        var surface = slimSkin ? slimStone : stone;
        pose.pushPose();
        pose.translate(0.5, 1.5, 0.5);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.mulPose(Axis.YP.rotationDegrees(facing.toYRot() - 180));
        skin.renderToBuffer(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(appearance.texture())),
                light, overlay, 0.7F, 0.7F, 0.7F, 1);
        surface.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(STONE)),
                light, overlay, 0.8F, 0.8F, 0.8F, 1);
        pose.popPose();
    }
}
