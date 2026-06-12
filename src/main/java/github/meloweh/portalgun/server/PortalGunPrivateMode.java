package github.meloweh.portalgun.server;

import java.util.ArrayList;
import java.util.List;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.item.TurretItem;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

public final class PortalGunPrivateMode {
  public static boolean PRIVATE_MODE = false;
  public static final String[] WHITELIST = {"AuraXP", "Dev", "dev"};

  private static final ResourceLocation PORTAL_GUN_RECIPE_ID = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "portalgun");
  private static final List<ResourceLocation> RESTRICTED_RECIPE_IDS = List.of(
      PORTAL_GUN_RECIPE_ID,
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "sentry_turret"),
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "defective_turret_from_oracle"),
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "defective_turret_from_sentry"),
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "long_fall_boot"),
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "long_fall_boots"),
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "long_fall_boots_disassembly"),
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "spring_platform"));

  private PortalGunPrivateMode() {}

  public static boolean isPrivateMode() {
    return PRIVATE_MODE;
  }

  public static boolean isWhitelisted(String playerName) {
    for (String whitelistedPlayer : WHITELIST) {
      if (whitelistedPlayer.equals(playerName)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isWhitelisted(Player player) {
    return isWhitelisted(player.getGameProfile().getName());
  }

  public static boolean canOwnPortalGun(Player player) {
    return !PRIVATE_MODE || isWhitelisted(player);
  }

  public static boolean canOwnRestrictedItems(Player player) {
    return !PRIVATE_MODE || isWhitelisted(player);
  }

  public static boolean shouldRejectPortalGunPickup(Player player, ItemStack stack) {
    return PRIVATE_MODE && PortalGunItem.isPortalGun(stack) && !isWhitelisted(player);
  }

  public static boolean shouldRejectRestrictedItemPickup(Player player, ItemStack stack) {
    return PRIVATE_MODE && isRestrictedItem(stack) && !isWhitelisted(player);
  }

  public static boolean isRestrictedItem(ItemStack stack) {
    return PortalGunItem.isPortalGun(stack)
        || stack.is(PortalGunRegistries.LONG_FALL_BOOT.get())
        || stack.is(PortalGunRegistries.LONG_FALL_BOOTS.get())
        || stack.is(PortalGunRegistries.SPRING_PLATFORM_ITEM.get())
        || stack.getItem() instanceof TurretItem;
  }

  public static boolean hasPortalGun(Player player) {
    Inventory inventory = player.getInventory();
    for (int i = 0; i < inventory.getContainerSize(); i++) {
      if (PortalGunItem.isPortalGun(inventory.getItem(i))) {
        return true;
      }
    }
    return PortalGunItem.isPortalGun(player.containerMenu.getCarried());
  }

  public static boolean removeUnauthorizedPortalGuns(ServerPlayer player) {
    return removeUnauthorizedRestrictedItems(player);
  }

  public static boolean removeUnauthorizedRestrictedItems(ServerPlayer player) {
    if (canOwnRestrictedItems(player)) {
      return false;
    }

    boolean removed = false;
    Inventory inventory = player.getInventory();
    for (int i = 0; i < inventory.getContainerSize(); i++) {
      if (isRestrictedItem(inventory.getItem(i))) {
        inventory.setItem(i, ItemStack.EMPTY);
        removed = true;
      }
    }

    if (isRestrictedItem(player.containerMenu.getCarried())) {
      player.containerMenu.setCarried(ItemStack.EMPTY);
      removed = true;
    }

    if (removed) {
      inventory.setChanged();
      player.containerMenu.broadcastChanges();
    }
    return removed;
  }

  public static boolean grantPortalGunFromGrab(ServerPlayer player) {
    if (!PRIVATE_MODE || !isWhitelisted(player) || hasPortalGun(player)) {
      return false;
    }

    ItemStack stack = new ItemStack(PortalGunRegistries.PORTAL_GUN.get());
    PortalGunItem.setRandomTags(stack, player);
    boolean added = player.getInventory().add(stack);
    if (!added && !stack.isEmpty()) {
      player.drop(stack, false);
    }
    player.getInventory().setChanged();
    player.containerMenu.broadcastChanges();
    return true;
  }

  public static void filterPrivateRecipes(RecipeManager recipeManager, HolderLookup.Provider registries) {
    if (!PRIVATE_MODE) {
      return;
    }

    List<RecipeHolder<?>> recipes = new ArrayList<>();
    int removed = 0;
    for (RecipeHolder<?> recipe : recipeManager.getRecipes()) {
      if (isRestrictedRecipe(recipe, registries)) {
        removed++;
      }
      else {
        recipes.add(recipe);
      }
    }

    if (removed > 0) {
      recipeManager.replaceRecipes(recipes);
      PortalGunMod.LOGGER.info("Private mode removed {} restricted Portal Gun recipe(s)", removed);
    }
  }

  private static boolean isRestrictedRecipe(RecipeHolder<?> recipe, HolderLookup.Provider registries) {
    return RESTRICTED_RECIPE_IDS.contains(recipe.id()) || isRestrictedItem(recipe.value().getResultItem(registries));
  }
}
