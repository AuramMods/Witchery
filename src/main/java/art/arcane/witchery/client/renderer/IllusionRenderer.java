package art.arcane.witchery.client.renderer;

import art.arcane.witchery.entity.Illusion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class IllusionRenderer<M extends EntityModel<Illusion>> extends MobRenderer<Illusion, M> {
    public static final ModelLayerLocation CREEPER_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("witchery", "illusion_creeper"), "main");
    public static final ModelLayerLocation SPIDER_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("witchery", "illusion_spider"), "main");

    private final ResourceLocation texture;

    private IllusionRenderer(EntityRendererProvider.Context context, M model, String variant) {
        super(context, model, 0);
        texture = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/" + variant + "/" + variant + ".png");
    }

    public static IllusionRenderer<?> creeper(EntityRendererProvider.Context context) {
        return new IllusionRenderer<>(context, new CreeperModel<>(context.bakeLayer(CREEPER_LAYER)), "creeper");
    }

    public static IllusionRenderer<?> spider(EntityRendererProvider.Context context) {
        return new IllusionRenderer<>(context, new SpiderModel<>(context.bakeLayer(SPIDER_LAYER)), "spider");
    }

    public static IllusionRenderer<?> zombie(EntityRendererProvider.Context context) {
        return new IllusionRenderer<>(context, new ZombieApparitionModel(context.bakeLayer(ModelLayers.ZOMBIE)), "zombie");
    }

    public static LayerDefinition creeperLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, 4, 0));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-4, 0, -2, 8, 12, 4), PartPose.offset(0, 4, 0));
        var foot = CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 6, 4);
        // CreeperModel binds each named leg to the opposite gait phase from 1.7.10.
        root.addOrReplaceChild("left_hind_leg", foot, PartPose.offset(-2, 16, 4));
        root.addOrReplaceChild("right_hind_leg", foot, PartPose.offset(2, 16, 4));
        root.addOrReplaceChild("left_front_leg", foot, PartPose.offset(-2, 16, -4));
        root.addOrReplaceChild("right_front_leg", foot, PartPose.offset(2, 16, -4));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition spiderLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 4)
                .addBox(-4, -4, -8, 8, 8, 8), PartPose.offset(0, 15, -3));
        root.addOrReplaceChild("body0", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3, -3, -3, 6, 6, 6), PartPose.offset(0, 15, 0));
        root.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(0, 12)
                .addBox(-5, -4, -6, 10, 8, 12), PartPose.offset(0, 15, 9));
        var rightLeg = CubeListBuilder.create().texOffs(18, 0).addBox(-15, -1, -1, 16, 2, 2);
        var leftLeg = CubeListBuilder.create().texOffs(18, 0).addBox(-1, -1, -1, 16, 2, 2);
        String[] rows = {"hind_leg", "middle_hind_leg", "middle_front_leg", "front_leg"};
        for (int i = 0; i < rows.length; i++) {
            root.addOrReplaceChild("right_" + rows[i], rightLeg, PartPose.offset(-4, 15, 2 - i));
            root.addOrReplaceChild("left_" + rows[i], leftLeg, PartPose.offset(4, 15, 2 - i));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ResourceLocation getTextureLocation(Illusion entity) {
        return texture;
    }

    @Override
    public boolean shouldRender(Illusion entity, Frustum frustum, double x, double y, double z) {
        return isVictim(entity) && super.shouldRender(entity, frustum, x, y, z);
    }

    @Override
    public void render(Illusion entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (isVictim(entity)) super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    private static boolean isVictim(Illusion entity) {
        var player = Minecraft.getInstance().player;
        return player != null && player.getGameProfile().getName().equals(entity.victimName());
    }

    private static final class ZombieApparitionModel extends LegacyBipedModel<Illusion> {
        private ZombieApparitionModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Illusion mob, float swing, float amount, float age, float yaw, float pitch) {
            super.setupAnim(mob, swing, amount, age, yaw, pitch);
            // The original biped moved its shoulders around a right-handed swing.
            body.yRot = Mth.sin(Mth.sqrt(attackTime) * Mth.TWO_PI) * 0.2F;
            rightArm.x = -Mth.cos(body.yRot) * 5;
            leftArm.x = -rightArm.x;
            rightArm.z = Mth.sin(body.yRot) * 5;
            leftArm.z = -rightArm.z;
            float sweep = Mth.sin(attackTime * Mth.PI);
            float recovery = Mth.sin((1 - (1 - attackTime) * (1 - attackTime)) * Mth.PI);
            rightArm.yRot = -(0.1F - sweep * 0.6F);
            leftArm.yRot = -rightArm.yRot;
            rightArm.xRot = leftArm.xRot = -Mth.HALF_PI - (sweep * 1.2F - recovery * 0.4F);
            rightArm.zRot = leftArm.zRot = 0;
            AnimationUtils.bobArms(rightArm, leftArm, age);
        }
    }
}
