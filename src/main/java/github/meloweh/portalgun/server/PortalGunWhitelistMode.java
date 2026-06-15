package github.meloweh.portalgun.server;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

public final class PortalGunWhitelistMode {
  public static boolean WHITELIST_MODE = false;
  public static final String[] WHITELIST = {"AuraXP"};

  private PortalGunWhitelistMode() {}

  public static boolean isWhitelistMode() {
    return WHITELIST_MODE;
  }

  public static boolean isWhitelisted(String playerName) {
    for (String whitelistedPlayer : WHITELIST) {
      if (whitelistedPlayer.equalsIgnoreCase(playerName)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isWhitelisted(Player player) {
    if (isWhitelisted(player.getGameProfile().getName())) {
      return true;
    }

    if (player instanceof ServerPlayer serverPlayer) {
      return serverPlayer.server.getPlayerList().getWhiteList().isWhiteListed(serverPlayer.getGameProfile());
    }
    return false;
  }

  public static boolean isWhitelisted(MinecraftServer server, UUID playerUuid, String playerName) {
    if (playerName != null && isWhitelisted(playerName)) {
      return true;
    }
    if (server == null || playerUuid == null) {
      return false;
    }

    ServerPlayer onlinePlayer = server.getPlayerList().getPlayer(playerUuid);
    if (onlinePlayer != null) {
      return isWhitelisted(onlinePlayer);
    }

    String profileName = playerName == null || playerName.isBlank() ? "unknown" : playerName;
    return server.getPlayerList().getWhiteList().isWhiteListed(new GameProfile(playerUuid, profileName));
  }

  public static boolean canOwnPortalGun(Player player) {
    return canOwnModItems(player);
  }

  public static boolean canOwnModItems(Player player) {
    return !WHITELIST_MODE || isWhitelisted(player);
  }

  public static boolean canUseModRecipes(Player player) {
    return canOwnModItems(player);
  }

  public static boolean canTakeModItem(Player player, ItemStack stack) {
    return canOwnModItems(player) || !isPortalGunModItem(stack);
  }

  public static boolean shouldRejectPortalGunPickup(Player player, ItemStack stack) {
    return WHITELIST_MODE && PortalGunItem.isPortalGun(stack) && !isWhitelisted(player);
  }

  public static boolean shouldRejectModItemPickup(Player player, ItemStack stack) {
    return WHITELIST_MODE && isPortalGunModItem(stack) && !isWhitelisted(player);
  }

  public static boolean isPortalGunModItem(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
    return PortalGunMod.MOD_ID.equals(itemId.getNamespace());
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

  public static boolean removeUnauthorizedPortalGunItems(ServerPlayer player) {
    return removeUnauthorizedModItems(player);
  }

  public static boolean removeUnauthorizedModItems(ServerPlayer player) {
    if (canOwnModItems(player)) {
      return false;
    }

    boolean removed = false;
    Inventory inventory = player.getInventory();
    for (int i = 0; i < inventory.getContainerSize(); i++) {
      if (isPortalGunModItem(inventory.getItem(i))) {
        inventory.setItem(i, ItemStack.EMPTY);
        removed = true;
      }
    }

    if (isPortalGunModItem(player.containerMenu.getCarried())) {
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
    if (!WHITELIST_MODE || !isWhitelisted(player) || hasPortalGun(player)) {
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

  public static void syncRecipeVisibility(ServerPlayer player) {
    RecipeManager recipeManager = player.server.getRecipeManager();
    HolderLookup.Provider registries = player.server.registryAccess();
    player.connection.send(new ClientboundUpdateRecipesPacket(visibleRecipesFor(player, recipeManager, registries)));
  }

  public static void syncRecipeVisibility(Iterable<ServerPlayer> players) {
    for (ServerPlayer player : players) {
      syncRecipeVisibility(player);
    }
  }

  private static List<RecipeHolder<?>> visibleRecipesFor(ServerPlayer player, RecipeManager recipeManager, HolderLookup.Provider registries) {
    if (!WHITELIST_MODE || isWhitelisted(player)) {
      return List.copyOf(recipeManager.getOrderedRecipes());
    }

    List<RecipeHolder<?>> recipes = new ArrayList<>();
    for (RecipeHolder<?> recipe : recipeManager.getOrderedRecipes()) {
      if (!isPortalGunModRecipe(recipe, registries)) {
        recipes.add(recipe);
      }
    }
    return recipes;
  }

  public static boolean isPortalGunModRecipe(RecipeHolder<?> recipe, HolderLookup.Provider registries) {
    return PortalGunMod.MOD_ID.equals(recipe.id().getNamespace())
        || isPortalGunModItem(recipe.value().getResultItem(registries));
  }
}
