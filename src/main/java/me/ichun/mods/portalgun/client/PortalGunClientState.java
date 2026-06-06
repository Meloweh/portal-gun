package me.ichun.mods.portalgun.client;

import java.util.HashSet;
import java.util.Set;
import me.ichun.mods.portalgun.item.PortalGunItem;
import me.ichun.mods.portalgun.network.PortalGunActionPacket;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

public final class PortalGunClientState {
  private static final Set<String> AVAILABLE_PORTALS = new HashSet<>();
  private static boolean grabLoopActive;

  private PortalGunClientState() {}

  public static void setPortalAvailable(String portalKey, boolean available) {
    if (available) {
      AVAILABLE_PORTALS.add(portalKey);
    }
    else {
      AVAILABLE_PORTALS.remove(portalKey);
      PortalLinkManager.forgetClientEndpoint(Minecraft.getInstance().level, portalKey);
    }
  }

  public static void clearPortalAvailability() {
    AVAILABLE_PORTALS.clear();
    grabLoopActive = false;
  }

  public static void setGrabLoopActive(boolean active) {
    grabLoopActive = active;
  }

  public static boolean isGrabLoopActive() {
    return grabLoopActive;
  }

  public static void applyLocalAction(ItemStack stack, PortalGunActionPacket.Action action) {
    if (!PortalGunItem.isPortalGun(stack)) {
      return;
    }

    switch (action) {
      case SHOOT_BLUE -> PortalGunItem.setLastFired(stack, true);
      case SHOOT_ORANGE -> PortalGunItem.setLastFired(stack, false);
      case RESET_BOTH, RESET_BLUE, RESET_ORANGE, GRAB, UNKNOWN -> {
      }
    }
  }

  public static boolean isPortalAvailable(ItemStack stack, boolean typeA) {
    return PortalGunItem.isPortalGun(stack) && AVAILABLE_PORTALS.contains(PortalGunItem.getPortalKey(stack, typeA));
  }

  public static boolean lastFiredBlue(ItemStack stack) {
    return PortalGunItem.lastFiredBlue(stack);
  }
}
