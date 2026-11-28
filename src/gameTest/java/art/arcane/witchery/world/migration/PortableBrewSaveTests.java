package art.arcane.witchery.world.migration;

import art.arcane.witchery.Witchery;
import art.arcane.witchery.crafting.UrnUpgradeRecipe;
import art.arcane.witchery.item.BrewBagItem;
import art.arcane.witchery.item.LeonardsUrnItem;
import art.arcane.witchery.item.WitcheryIngredient;
import art.arcane.witchery.menu.BrewBagMenu;
import art.arcane.witchery.menu.LeonardsUrnMenu;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.apache.commons.io.FileUtils;

import java.nio.file.Files;
import java.util.List;

@GameTestHolder(Witchery.MODID)
@PrefixGameTestTemplate(false)
public final class PortableBrewSaveTests {
    @GameTest(template = "qa_coven_arena")
    public static void preservesUnavailableBottlesWhenEditingPortableInventories(GameTestHelper helper) throws Exception {
        var bag = ItemStack.of(TagParser.parseTag("""
                {id:"witchery:brewbag",Count:1b,tag:{WITCColor:321,Inventory:{Items:[
                  {id:4100s,Count:2b,Damage:57s,Slot:2b,tag:{Marker:"bag"}},
                  {id:"witchery:brew_of_vines",Count:1b,Slot:4b},
                  {id:"minecraft:air",Count:1b,Slot:5b},
                  {id:4100s,Count:0b,Damage:57s,Slot:6b}
                ]}}}
                """));
        var urn = ItemStack.of(TagParser.parseTag("""
                {id:"witchery:leonardsurn",Count:1b,tag:{UrnTier:1,Inventory:{Items:[
                  {id:"witchery:brewbottle",Count:1b,Slot:0b,tag:{Splash:1b,Items:[
                      {id:"minecraft:spider_eye",Count:1b},{id:"minecraft:gunpowder",Count:1b}]}},
                  {id:4101s,Count:1b,Damage:0s,Slot:1b,tag:{Color:123,Splash:1b,Items:[
                      {id:375s,Count:1b,Damage:0s},{id:289s,Count:1b,Damage:0s}]}}
                ]}}}
                """));
        var extra = ItemStack.of(TagParser.parseTag("""
                {id:"witchery:leonardsurn",Count:1b,tag:{Inventory:{Items:[
                  {id:4101s,Count:1b,Damage:0s,Slot:0b,tag:{Color:456,Splash:1b,Items:[
                      {id:353s,Count:1b,Damage:0s},{id:289s,Count:1b,Damage:0s}]}}
                ]}}}
                """));
        var player = helper.makeMockSurvivalPlayer();
        var inventory = player.getInventory();
        inventory.setItem(0, bag);
        var bagMenu = new BrewBagMenu(1, inventory, bag, 0);
        helper.assertTrue(!bagMenu.getSlot(2).hasItem() && bagMenu.getSlot(4).hasItem(), "Only the mapped bottle is visible");
        bagMenu.clicked(4, 0, ClickType.PICKUP, player);
        helper.assertTrue(bagMenu.getCarried().is(WitcheryIngredient.BREW_OF_VINES.item())
                        && entries(bag).size() == 1 && entries(bag).get(0).equals(TagParser.parseTag(
                                "{id:4100s,Count:2b,Damage:57s,Slot:2b,tag:{Marker:\"bag\"}}")),
                "Taking a known bottle retains the exact unavailable bottle and omits empty stacks");

        inventory.setItem(0, urn);
        var urnMenu = new LeonardsUrnMenu(2, inventory, urn, 0);
        helper.assertTrue(urnMenu.getSlot(0).hasItem() && !urnMenu.getSlot(1).hasItem(), "The Urn exposes its mapped slot");
        urnMenu.clicked(0, 0, ClickType.PICKUP, player);
        var crafting = new TransientCraftingContainer(urnMenu, 2, 1);
        crafting.setItem(0, urn);
        crafting.setItem(1, extra);
        var recipe = new UrnUpgradeRecipe(ResourceLocation.parse("witchery:urn_upgrade"), CraftingBookCategory.MISC);
        var upgraded = recipe.assemble(crafting, helper.getLevel().registryAccess());
        helper.assertTrue(!urnMenu.getCarried().isEmpty() && LeonardsUrnItem.tier(upgraded) == 2 && entries(upgraded).size() == 2,
                "Moving the available bottle and upgrading the Urn retain both unavailable entries");

        var root = Files.createTempDirectory("witchery-portable-brew-registry");
        try {
            var snapshot = TagParser.parseTag("""
                    {ItemData:[{K:"\u0002witchery:ingredient",V:4100},{K:"\u0002witchery:brewbottle",V:4101},
                      {K:"\u0002minecraft:spider_eye",V:375},{K:"\u0002minecraft:sugar",V:353},{K:"\u0002minecraft:gunpowder",V:289}]}
                    """);
            NbtIo.writeCompressed(snapshot, root.resolve("witchery-legacy-ids.dat").toFile());
            var ids = LegacyWorldIds.find(root);
            var fixer = helper.getLevel().getServer().getFixerUpper();
            var bagSave = bag.save(new CompoundTag());
            var urnSave = upgraded.save(new CompoundTag());
            ids.repairStoredItems(bagSave, fixer);
            ids.repairStoredItems(urnSave, fixer);
            var loadedBag = BrewBagItem.contents(ItemStack.of(bagSave));
            var loadedUrn = LeonardsUrnItem.contents(ItemStack.of(urnSave));
            helper.assertTrue(loadedBag.get(2).is(WitcheryIngredient.BREW_OF_VINES.item()) && loadedBag.get(2).getCount() == 2
                            && loadedBag.get(2).getTag().getString("Marker").equals("bag") && loadedBag.get(4).isEmpty(),
                    "The captured registry reactivates the original bottle in its slot");
            helper.assertTrue(loadedUrn.get(0).isEmpty() && LeonardsUrnItem.splash(loadedUrn.get(1)).color() == 123
                            && LeonardsUrnItem.splash(loadedUrn.get(2)).color() == 456,
                    "Both original splash mixtures reactivate in order after the upgrade");
        } finally {
            FileUtils.deleteDirectory(root.toFile());
        }

        bagMenu.getSlot(2).set(new ItemStack(WitcheryIngredient.BREW_OF_VINES.item()));
        bagMenu.getSlot(2).set(ItemStack.EMPTY);
        helper.assertTrue(entries(bag).isEmpty(), "A new assignment replaces the pending bottle and normal removal clears the slot");
        helper.succeed();
    }

    private static List<Tag> entries(ItemStack container) {
        return container.getTagElement("Inventory").getList("Items", Tag.TAG_COMPOUND);
    }
}
