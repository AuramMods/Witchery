package art.arcane.witchery.mixin;

import art.arcane.witchery.integration.ThaumaturgeCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.aura.AuraGenHandler", remap = false)
abstract class ThaumaturgeAuraGenerationMixin {
    @Inject(method = "initializeIfNeeded(Lnet/minecraft/server/level/ServerLevel;"
            + "Lnet/minecraft/world/level/chunk/LevelChunk;Lcom/leclowndu93150/thaumaturge/content/aura/AuraData;)V",
            at = @At("HEAD"), cancellable = true, require = 0, expect = 0)
    private static void witchery$excludeNaturalAuraLegacy(ServerLevel level, LevelChunk chunk, @Coerce Object aura,
            CallbackInfo callback) {
        if (ThaumaturgeCompat.excludesGeneration(level)) callback.cancel();
    }

    @Inject(method = "initializeIfNeeded(Lnet/minecraft/server/level/ServerLevel;"
            + "Lnet/minecraft/world/level/chunk/LevelChunk;Lcom/leclowndu93150/thaumaturge/content/aura/AuraData;)Z",
            at = @At("HEAD"), cancellable = true, require = 0, expect = 0)
    private static void witchery$excludeNaturalAura(ServerLevel level, LevelChunk chunk, @Coerce Object aura,
            CallbackInfoReturnable<Boolean> callback) {
        // False means biome data is still pending. An excluded dimension can proceed without natural aura.
        if (ThaumaturgeCompat.excludesGeneration(level)) callback.setReturnValue(true);
    }
}
