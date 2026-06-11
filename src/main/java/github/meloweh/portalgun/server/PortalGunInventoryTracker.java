package github.meloweh.portalgun.server;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import github.meloweh.portalgun.item.PortalGunItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class PortalGunInventoryTracker {
  private static final Map<UUID, Set<String>> PLAYER_PORTAL_KEYS = new HashMap<>();

  private PortalGunInventoryTracker() {}

  public static void remember(ServerPlayer player) {
    PLAYER_PORTAL_KEYS.put(player.getUUID(), collectPortalKeys(player));
  }

  public static void tick(ServerPlayer player) {
    Set<String> currentKeys = collectPortalKeys(player);
    Set<String> previousKeys = PLAYER_PORTAL_KEYS.put(player.getUUID(), currentKeys);
    if (previousKeys == null) {
      return;
    }

    for (String portalKey : previousKeys) {
      if (!currentKeys.contains(portalKey)) {
        PortalLinkManager.removePlaceholderPortal(player.level(), portalKey);
      }
    }
  }

  public static void forget(ServerPlayer player) {
    PLAYER_PORTAL_KEYS.remove(player.getUUID());
  }

  public static void clear() {
    PLAYER_PORTAL_KEYS.clear();
  }

  private static Set<String> collectPortalKeys(ServerPlayer player) {
    Set<String> portalKeys = new HashSet<>();
    Inventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      addPortalKeys(inventory.getItem(slot), portalKeys);
    }
    addPortalKeys(player.containerMenu.getCarried(), portalKeys);
    return portalKeys;
  }

  private static void addPortalKeys(ItemStack stack, Set<String> portalKeys) {
    if (!PortalGunItem.isPortalGun(stack)) {
      return;
    }
    addPortalKey(PortalGunItem.getPortalKey(stack, true), portalKeys);
    addPortalKey(PortalGunItem.getPortalKey(stack, false), portalKeys);
  }

  private static void addPortalKey(String portalKey, Set<String> portalKeys) {
    if (portalKey != null && !portalKey.isBlank() && !portalKey.startsWith("unknown:")) {
      portalKeys.add(portalKey);
    }
  }
}
