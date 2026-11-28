package art.arcane.witchery.client.renderer;

import art.arcane.witchery.Witchery;
import art.arcane.witchery.config.WitcheryClientConfig;
import art.arcane.witchery.item.CaneSwordItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class LegacyHeldItemRenderer extends BlockEntityWithoutLevelRenderer {
    public enum Kind {
        BRANCH("mysticbranch"), SPEAR("huntsmanspear"), CANE("canesword");

        private final ResourceLocation texture;

        Kind(String name) {
            texture = ResourceLocation.fromNamespaceAndPath(Witchery.MODID, "textures/entities/" + name + ".png");
        }
    }

    private final Minecraft minecraft;
    private final Kind kind;
    private final ModelPart root;
    private final Model model;

    private LegacyHeldItemRenderer(Minecraft minecraft, Kind kind) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
        this.minecraft = minecraft;
        this.kind = kind;
        root = switch (kind) {
            case BRANCH -> branch();
            case SPEAR -> spear();
            case CANE -> cane();
        };
        model = new Model(RenderType::entityCutoutNoCull) {
            @Override
            public void renderToBuffer(PoseStack pose, VertexConsumer vertices, int light, int overlay,
                                       float red, float green, float blue, float alpha) {
                root.render(pose, vertices, light, overlay, red, green, blue, alpha);
            }
        };
    }

    public static IClientItemExtensions extension(Kind kind) {
        return new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new LegacyHeldItemRenderer(Minecraft.getInstance(), kind);
                return renderer;
            }
        };
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        var holder = HeldItemPose.holder(stack);
        boolean firstPerson = context.firstPerson();
        boolean invisibleBranch = kind == Kind.BRANCH && holder instanceof Player && holder.isInvisible();
        if (invisibleBranch && !firstPerson) return;

        pose.pushPose();
        HeldItemPose.apply(pose, context, stack, HeldItemPose.using(holder, stack));
        switch (kind) {
            case BRANCH -> HeldItemPose.grip(pose, -51, -81, 0.125F - 0.08F, 0.12F + 0.25F, -0.85F + 0.1F);
            case SPEAR -> {
                HeldItemPose.grip(pose, -51, -81, 0.1F, 0.12F, -0.72F);
                if (holder instanceof Player) swingSpear(pose, firstPerson, holder.getAttackAnim(minecraft.getFrameTime()));
            }
            case CANE -> {
                HeldItemPose.grip(pose, 19, -86, 0.125F + 0.35F, 0.12F, 0);
                poseCane(pose, firstPerson, CaneSwordItem.isDrawn(stack));
            }
        }
        var renderType = invisibleBranch ? RenderType.entityTranslucent(kind.texture) : model.renderType(kind.texture);
        model.renderToBuffer(pose, buffers.getBuffer(renderType), light, overlay, 1, 1, 1, 1);
        if (holder != null && minecraft.options.graphicsMode().get() != GraphicsStatus.FAST
                && WitcheryClientConfig.RENDER_3D_GLINT.get() && (kind != Kind.CANE || stack.isEnchanted())) {
            var tint = kind == Kind.CANE ? BossGlintLayer.Tint.CANE : BossGlintLayer.Tint.HUNTSMAN;
            BossGlintLayer.draw(model, holder.tickCount, pose, buffers, light, tint, false);
        }
        pose.popPose();
    }

    private static void swingSpear(PoseStack pose, boolean firstPerson, float swing) {
        if (swing <= 0) return;
        if (firstPerson) {
            pose.translate(0, 0.15, 0);
            pose.mulPose(Axis.XP.rotationDegrees(50 * (swing > 0.5F ? swing : 1 - swing)));
        } else {
            if ((double) swing > 0.3) pose.mulPose(Axis.XP.rotationDegrees(50));
            pose.mulPose(Axis.YP.rotationDegrees(-20));
        }
    }

    private void poseCane(PoseStack pose, boolean firstPerson, boolean drawn) {
        root.getChild("sheath").visible = !drawn;
        root.getChild("blade").visible = drawn;
        if (firstPerson) {
            if (drawn) {
                pose.translate(0.4, 0.3, -0.2);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.mulPose(Axis.ZP.rotationDegrees(1));
                pose.mulPose(Axis.YP.rotationDegrees(20));
            } else {
                pose.mulPose(Axis.XP.rotationDegrees(70));
                pose.translate(0, -0.5, -0.9);
            }
        } else if (drawn) {
            pose.mulPose(Axis.XP.rotationDegrees(80));
            pose.mulPose(Axis.ZP.rotationDegrees(10));
            pose.translate(0, -0.3, -0.5);
        }
    }

    private static ModelPart branch() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        part(root, "fork_tip", 12, 0, 0, -4, 0, 1, 4, 1,
                PartPose.offsetAndRotation(0, -8, 0, 0.1858931F, 0, 0.2230717F));
        part(root, "tall_tip", 20, 0, -0.5F, -5.2F, -1.2F, 1, 5, 1,
                PartPose.offsetAndRotation(1, -9, 1, -0.2230717F, 0, -0.4089647F));
        part(root, "main_fork", 4, 0, -1, -6, 0, 1, 6, 1,
                PartPose.offsetAndRotation(1, -4, 0, 0.2230717F, -0.0371786F, 0.4089647F));
        part(root, "short_fork", 8, 0, -1, -3.5F, -0.5F, 1, 4, 1,
                PartPose.offsetAndRotation(1, -4.9F, 1, -0.5948578F, 0, -0.4089647F));
        part(root, "end_tip", 16, 0, -0.2F, -4.8F, 0.4F, 1, 5, 1,
                PartPose.offsetAndRotation(1, -12, -1, -0.3717861F, 0, 0));
        part(root, "handle", 0, 0, 0, -8, 0, 1, 8, 1, PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    private static ModelPart spear() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        part(root, "shaft", 0, 0, -0.5F, -18, -0.5F, 1, 32, 1, PartPose.ZERO);
        part(root, "front", 6, 3, -1.5F, -6, 0, 3, 6, 0, PartPose.offset(0, -17, 0));
        part(root, "side", 6, 0, 0, -6, -1.5F, 0, 6, 3, PartPose.offset(0, -17, 0));
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    private static ModelPart cane() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var blade = root.addOrReplaceChild("blade", CubeListBuilder.create(), PartPose.ZERO);
        part(blade, "tip", 24, 0, -1, -17, -1, 2, 2, 2, PartPose.offset(-5.8F, 11 + 3.15F * 16, -1.6F));
        part(blade, "middle", 24, 5, -1, -15, -1, 2, 4, 2, PartPose.offset(-5.8F, 11 + 2.1F * 16, -1.6F));
        part(blade, "base", 24, 12, -1, -8, -1, 2, 9, 2, PartPose.offset(-5.8F, 8, -1.6F));
        part(root, "pommel", 0, 0, -1.5F, -1, -1.5F, 3, 2, 3, PartPose.offset(-5.8F, 10, -1.6F));
        part(root, "sheath", 0, 6, -1, 0, -1, 2, 13, 2, PartPose.offset(-5.8F, 11, -1.6F));

        var model = LayerDefinition.create(mesh, 32, 32).bakeRoot();
        var bladeModel = model.getChild("blade");
        scale(bladeModel.getChild("tip"), 0.2F, 4.3F, 0.2F);
        scale(bladeModel.getChild("middle"), 0.15F, 3.7F, 0.7F);
        scale(bladeModel.getChild("base"), 0.21F, 1.4F, 0.5F);
        scale(model.getChild("pommel"), 0.8F, 1.1F, 0.8F);
        scale(model.getChild("sheath"), 0.8F, 1, 0.8F);
        return model;
    }

    private static void part(PartDefinition root, String name, int u, int v, float x, float y, float z,
                             int width, int height, int depth, PartPose pose) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, width, height, depth), pose);
    }

    private static void scale(ModelPart part, float x, float y, float z) {
        part.xScale = x;
        part.yScale = y;
        part.zScale = z;
    }
}
