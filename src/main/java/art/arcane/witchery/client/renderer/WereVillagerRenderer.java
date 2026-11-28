package art.arcane.witchery.client.renderer;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class WereVillagerRenderer extends VillagerRenderer {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("witchery", "were_villager"), "main");

    public WereVillagerRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new VillagerModel<>(context.bakeLayer(LAYER));
    }

    public static LayerDefinition layer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, -10, -4, 8, 10, 8), PartPose.ZERO);
        // Modern biome and profession textures still use these two hat parts.
        var hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-4, -10, -4, 8, 10, 8, new CubeDeformation(0.51F)), PartPose.ZERO);
        hat.addOrReplaceChild("hat_rim", CubeListBuilder.create().texOffs(30, 47)
                .addBox(-8, -8, -6, 16, 16, 1), PartPose.rotation(-Mth.HALF_PI, 0, 0));
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0)
                .addBox(-1, -1, -6, 2, 4, 2), PartPose.offset(0, -2, 0));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-4, 0, -3, 8, 12, 6)
                .texOffs(0, 38).addBox(-4, 0, -3, 8, 18, 6, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("arms", CubeListBuilder.create()
                .texOffs(44, 22).addBox(-8, -2, -2, 4, 8, 4)
                .texOffs(44, 22).addBox(4, -2, -2, 4, 8, 4)
                .texOffs(40, 38).addBox(-4, 2, -2, 8, 4, 4),
                PartPose.offsetAndRotation(0, 3, -1, -0.75F, 0, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22)
                .addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).mirror()
                .addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2, 12, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
