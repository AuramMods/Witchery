package art.arcane.witchery.block.entity;

import art.arcane.witchery.Witchery;
import art.arcane.witchery.power.AltarPower;
import art.arcane.witchery.registry.WitcheryBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashMap;
import java.util.Map;

@GameTestHolder(Witchery.MODID)
@PrefixGameTestTemplate(false)
public final class AltarPowerValidationTests {
    private static AltarBlockEntity build(GameTestHelper helper, BlockPos corner, float power) {
        var level = helper.getLevel();
        var last = corner.east(2).south();
        for (BlockPos part : BlockPos.betweenClosed(corner, last)) {
            level.setBlockAndUpdate(part, WitcheryBlocks.getRequired("altar").get().defaultBlockState());
        }
        AltarBlockEntity.form(level, last);
        var core = ((AltarBlockEntity) level.getBlockEntity(last)).resolveCore(level);
        var saved = core.saveWithoutMetadata();
        saved.putFloat("Power", power);
        saved.putInt("MaxPower", 10);
        core.load(saved);
        return core;
    }

    @GameTest(template = "qa_coven_arena", batch = "witchery_altar_power_validation")
    public static void workstationDrawsFromAWholeAltarOnly(GameTestHelper helper) {
        var level = helper.getLevel();
        var corner = helper.absolutePos(new BlockPos(5, 4, 5));
        var station = corner.west();
        var core = build(helper, corner, 10);
        var source = new AltarPower.WorkstationSource();
        for (int draw = 1; draw <= 4; draw++) {
            helper.assertTrue(source.activeTick(level, station, 2) && core.power() == 10 - 2 * draw, "Draw " + draw + " takes exactly what it asked for");
        }
        helper.assertFalse(source.activeTick(level, station, 3) || core.power() != 2, "Too little power takes nothing");
        helper.assertFalse(core.consumeFromCore(Float.NaN) || core.consumeFromCore(-1) || core.power() != 2, "Nonsense amounts take nothing");
        for (int draw = 0; draw < 3; draw++) source.activeTick(level, station, 0);
        level.removeBlock(corner, false);
        helper.assertFalse(source.activeTick(level, station, 1) || source.activeTick(level, station, 1), "A broken altar gives nothing, remembered or not");
        helper.assertFalse(core.consumePower(1), "Not even when asked directly");
        helper.succeed();
    }

    @GameTest(template = "qa_coven_arena", batch = "witchery_altar_power_validation")
    public static void searchAgreesWithEveryBlockAsked(GameTestHelper helper) {
        var level = helper.getLevel();
        var corner = helper.absolutePos(new BlockPos(5, 4, 9));
        var core = build(helper, corner, 5);
        Map<BlockPos, AltarBlockEntity> cores = new HashMap<>();
        int found = 0;
        for (BlockPos part : BlockPos.betweenClosed(corner, corner.east(2).south())) {
            var altar = (AltarBlockEntity) level.getBlockEntity(part);
            helper.assertTrue(altar.isCore(level, cores) == altar.isCore(level), "Both ways agree about " + part);
            if (altar.isCore(level, cores)) found++;
        }
        helper.assertTrue(found == 1 && cores.size() == 6, "One walk answers for all six blocks");
        helper.assertTrue(AltarPower.nearest(level, corner.west()) == core, "The search finds the core");
        level.setBlockAndUpdate(corner.west(), WitcheryBlocks.getRequired("altar").get().defaultBlockState());
        helper.assertTrue(AltarPower.nearest(level, corner.above(2)) == null, "Seven blocks are no altar");
        helper.succeed();
    }
}
