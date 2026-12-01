package art.arcane.witchery.client.model;

import art.arcane.witchery.registry.WitcheryBlocks;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class TerrainModels {
    private TerrainModels() {}

    public static void wrapBlockModels(ModelEvent.ModifyBakingResult event) {
        Map<BakedModel, Stockade> stockades = new IdentityHashMap<>();
        Map<BakedModel, PitGrass> pitGrass = new IdentityHashMap<>();
        var models = event.getModels();
        for (String path : List.of("stockade", "icestockade", "pitgrass")) {
            var block = WitcheryBlocks.getRequired(path).get();
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                var id = BlockModelShaper.stateToModelLocation(state);
                var model = models.get(id);
                if (model == null) continue;
                models.put(id, path.equals("pitgrass") ? pitGrass.computeIfAbsent(model, PitGrass::new)
                        : stockades.computeIfAbsent(model, Stockade::new));
            }
        }
    }

    private static final class Stockade extends BakedModelWrapper<BakedModel> {
        private static final ModelProperty<HiddenFaces> HIDDEN_FACES = new ModelProperty<>();

        private Stockade(BakedModel original) {
            super(original);
        }

        @Override
        public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
            ModelData parent = super.getModelData(level, pos, state, data);
            Block block = state.getBlock();
            BlockPos below = pos.below();
            BlockPos above = pos.above();
            boolean hideTop = level.getBlockState(above).is(block) && !hasLedge(level, pos, above, block);
            boolean hideBottom = level.getBlockState(below).is(block) && !hasLedge(level, below, pos, block);
            return hideTop || hideBottom ? parent.derive().with(HIDDEN_FACES, new HiddenFaces(hideTop, hideBottom)).build() : parent;
        }

        // The original keeps the face if a row on the lower stockade continues beneath an open axis above.
        private static boolean hasLedge(BlockAndTintGetter level, BlockPos lower, BlockPos upper, Block block) {
            return (hasRow(level, lower, block, Direction.EAST) && !hasRow(level, upper, block, Direction.EAST))
                    || (hasRow(level, lower, block, Direction.NORTH) && !hasRow(level, upper, block, Direction.NORTH));
        }

        private static boolean hasRow(BlockAndTintGetter level, BlockPos pos, Block block, Direction axis) {
            return level.getBlockState(pos.relative(axis)).is(block)
                    || level.getBlockState(pos.relative(axis.getOpposite())).is(block);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                        ModelData data, @Nullable RenderType renderType) {
            List<BakedQuad> quads = super.getQuads(state, side, random, data, renderType);
            HiddenFaces hidden = data.get(HIDDEN_FACES);
            if (hidden == null) return quads;
            return quads.stream().filter(quad -> !hidden.contains(quad.getDirection())).toList();
        }

        private record HiddenFaces(boolean top, boolean bottom) {
            boolean contains(Direction face) {
                return (top && face == Direction.UP) || (bottom && face == Direction.DOWN);
            }
        }
    }

    private static final class PitGrass extends BakedModelWrapper<BakedModel> {
        private static final ResourceLocation GRASS_OVERLAY = ResourceLocation.parse("minecraft:block/grass_block_side_overlay");

        private PitGrass(BakedModel original) {
            super(original);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                        ModelData data, @Nullable RenderType renderType) {
            List<BakedQuad> quads = super.getQuads(state, side, random, data, renderType);
            if (state == null || side == null || !side.getAxis().isHorizontal() || quads.size() <= 1
                    || Minecraft.getInstance().options.graphicsMode().get() != GraphicsStatus.FAST) return quads;
            return quads.stream().filter(quad -> !quad.getSprite().contents().name().equals(GRASS_OVERLAY)).toList();
        }
    }
}
