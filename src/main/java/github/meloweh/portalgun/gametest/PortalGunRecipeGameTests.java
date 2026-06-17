package github.meloweh.portalgun.gametest;

import java.util.List;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.item.WhitelistRestrictedBlockItem;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(PortalGunMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PortalGunRecipeGameTests {
  private PortalGunRecipeGameTests() {}

  @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
  public static void migratedCraftingRecipesMatch(GameTestHelper helper) {
    assertCrafts(helper, "sentry_turret", grid(
        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT,
        Items.IRON_INGOT, Items.REDSTONE, Items.IRON_INGOT,
        Items.OBSIDIAN, null, Items.OBSIDIAN), PortalGunRegistries.SENTRY_TURRET_ITEM.get());

    assertCrafts(helper, "long_fall_boot", grid(
        Items.IRON_INGOT, null, Items.IRON_INGOT,
        Items.IRON_INGOT, Items.OBSIDIAN, Items.IRON_INGOT,
        Items.IRON_INGOT, Items.OBSIDIAN, Items.IRON_INGOT), PortalGunRegistries.LONG_FALL_BOOT.get());

    assertCrafts(helper, "long_fall_boots", CraftingInput.of(2, 1, List.of(
        new ItemStack(PortalGunRegistries.LONG_FALL_BOOT.get()),
        new ItemStack(PortalGunRegistries.LONG_FALL_BOOT.get()))), PortalGunRegistries.LONG_FALL_BOOTS.get());

    assertCrafts(helper, "long_fall_boots_disassembly", CraftingInput.of(1, 1, List.of(
        new ItemStack(PortalGunRegistries.LONG_FALL_BOOTS.get()))), PortalGunRegistries.LONG_FALL_BOOT.get());

    assertCrafts(helper, "spring_platform", grid(
        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT,
        Items.REDSTONE, Items.GLASS, Items.REDSTONE,
        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT), PortalGunRegistries.SPRING_PLATFORM_ITEM.get());

    RecipeHolder<?> dispenserRecipe = assertCrafts(helper, "aperture_dispenser", grid(
        Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT,
        Items.IRON_INGOT, Items.DISPENSER, Items.IRON_INGOT,
        Items.IRON_INGOT, Items.REDSTONE, Items.IRON_INGOT), PortalGunRegistries.APERTURE_DISPENSER_ITEM.get());
    helper.assertTrue(PortalGunWhitelistMode.isPortalGunModRecipe(dispenserRecipe, helper.getLevel().registryAccess()),
        "Aperture dispenser recipe must be handled by whitelist-mode recipe filtering");

    RecipeHolder<?> pelletLauncherRecipe = assertCrafts(helper, "high_energy_pellet_launcher", grid(
        Items.QUARTZ_BLOCK, Items.GLASS, Items.QUARTZ_BLOCK,
        Items.QUARTZ_BLOCK, Items.REDSTONE_BLOCK, Items.QUARTZ_BLOCK,
        Items.OBSIDIAN, Items.OBSIDIAN, Items.OBSIDIAN), PortalGunRegistries.HIGH_ENERGY_PELLET_LAUNCHER_ITEM.get());
    helper.assertTrue(PortalGunWhitelistMode.isPortalGunModRecipe(pelletLauncherRecipe, helper.getLevel().registryAccess()),
        "High energy pellet launcher recipe must be handled by whitelist-mode recipe filtering");
    helper.assertTrue(PortalGunRegistries.HIGH_ENERGY_PELLET_LAUNCHER_ITEM.get() instanceof WhitelistRestrictedBlockItem,
        "High energy pellet launcher item must use whitelist-mode placement restrictions");

    RecipeHolder<?> pelletCatcherRecipe = assertCrafts(helper, "high_energy_pellet_catcher", grid(
        Items.OBSIDIAN, null, Items.OBSIDIAN,
        Items.QUARTZ_BLOCK, Items.DIAMOND, Items.QUARTZ_BLOCK,
        Items.OBSIDIAN, Items.QUARTZ_BLOCK, Items.OBSIDIAN), PortalGunRegistries.HIGH_ENERGY_PELLET_CATCHER_ITEM.get());
    helper.assertTrue(PortalGunWhitelistMode.isPortalGunModRecipe(pelletCatcherRecipe, helper.getLevel().registryAccess()),
        "High energy pellet catcher recipe must be handled by whitelist-mode recipe filtering");
    helper.assertTrue(PortalGunRegistries.HIGH_ENERGY_PELLET_CATCHER_ITEM.get() instanceof WhitelistRestrictedBlockItem,
        "High energy pellet catcher item must use whitelist-mode placement restrictions");

    ItemStack longFallBoots = new ItemStack(PortalGunRegistries.LONG_FALL_BOOTS.get());
    helper.assertTrue(!longFallBoots.isDamageableItem(), "Long Fall Boots must be indestructible");
    helper.assertTrue(longFallBoots.isEnchantable(), "Long Fall Boots must support enchanting");
    helper.assertTrue(longFallBoots.is(ItemTags.FOOT_ARMOR), "Long Fall Boots must be classified as foot armor");
    helper.assertTrue(longFallBoots.is(ItemTags.FOOT_ARMOR_ENCHANTABLE),
        "Long Fall Boots must support normal boot enchantments");

    helper.succeed();
  }

  private static CraftingInput grid(Item... items) {
    return CraftingInput.of(3, 3, java.util.Arrays.stream(items)
        .map(item -> item == null ? ItemStack.EMPTY : new ItemStack(item))
        .toList());
  }

  private static RecipeHolder<?> assertCrafts(GameTestHelper helper, String recipePath, CraftingInput input, Item expectedResult) {
    ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, recipePath);
    RecipeHolder<?> holder = helper.getLevel().getRecipeManager().byKey(recipeId)
        .orElseThrow(() -> new AssertionError("Missing recipe " + recipeId));
    helper.assertTrue(holder.value() instanceof CraftingRecipe, recipeId + " is not a crafting recipe");

    CraftingRecipe recipe = (CraftingRecipe)holder.value();
    helper.assertTrue(recipe.matches(input, helper.getLevel()), recipeId + " does not match its migrated crafting grid");
    helper.assertTrue(recipe.assemble(input, helper.getLevel().registryAccess()).is(expectedResult),
        recipeId + " produces the wrong item");
    return holder;
  }
}
