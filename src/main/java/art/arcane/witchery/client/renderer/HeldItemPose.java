package art.arcane.witchery.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import org.jetbrains.annotations.Nullable;

public final class HeldItemPose {
    private record HeldStack(LivingEntity holder, ItemStack stack) {}

    private static final ThreadLocal<HeldStack> HELD = new ThreadLocal<>();

    private HeldItemPose() {}

    public static void renderWithHolder(LivingEntity holder, ItemStack stack, Runnable render) {
        HeldStack previous = HELD.get();
        HELD.set(new HeldStack(holder, stack));
        try {
            render.run();
        } finally {
            if (previous == null) HELD.remove();
            else HELD.set(previous);
        }
    }

    @Nullable
    static LivingEntity holder(ItemStack stack) {
        HeldStack held = HELD.get();
        return held != null && held.stack() == stack ? held.holder() : null;
    }

    static boolean using(@Nullable LivingEntity holder, ItemStack stack) {
        return holder != null && holder.isUsingItem() && holder.getUseItem() == stack;
    }

    static void apply(PoseStack pose, ItemDisplayContext context, ItemStack stack, boolean using) {
        // ItemRenderer centers the model. Mirror the original right-handed grip for a modern left hand.
        pose.translate(0.5, 0.5, 0.5);
        if (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            pose.scale(-1, 1, 1);
        }
        boolean blocking = using && stack.getUseAnimation() == UseAnim.BLOCK;
        if (context.firstPerson()) {
            pose.mulPose(Axis.YP.rotationDegrees(45));
            pose.scale(0.4F, 0.4F, 0.4F);
            if (blocking) {
                pose.translate(-0.5, 0.2, 0);
                pose.mulPose(Axis.YP.rotationDegrees(30));
                pose.mulPose(Axis.XP.rotationDegrees(-80));
                pose.mulPose(Axis.YP.rotationDegrees(60));
            }
        } else {
            // Express the original attachment relative to the modern humanoid arm transform.
            pose.translate(-0.0625, -0.125, 0.625);
            pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.translate(-0.0625, 0.4375, 0.0625);
            if (blocking) {
                pose.translate(0.05, 0, -0.1);
                pose.mulPose(Axis.YP.rotationDegrees(-50));
                pose.mulPose(Axis.XP.rotationDegrees(-10));
                pose.mulPose(Axis.ZP.rotationDegrees(-60));
            }
            pose.translate(0, 0.1875, 0);
            pose.scale(0.625F, -0.625F, 0.625F);
            pose.mulPose(Axis.XP.rotationDegrees(-100));
            pose.mulPose(Axis.YP.rotationDegrees(45));
        }

        // Forge 1.7.10's equipped-item helper used this transform for custom handheld models.
        pose.translate(0, -0.3, 0);
        pose.scale(1.5F, 1.5F, 1.5F);
        pose.mulPose(Axis.YP.rotationDegrees(50));
        pose.mulPose(Axis.ZP.rotationDegrees(-25));
        pose.translate(-0.9375, -0.0625, 0);
    }

    static void grip(PoseStack pose, float yaw, float roll, float x, float y, float z) {
        pose.mulPose(Axis.XP.rotationDegrees(100));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.translate(x, y, z);
    }
}
