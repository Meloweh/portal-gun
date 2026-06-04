package me.ichun.mods.portalgun.client;

import java.util.HashSet;
import java.util.Set;
import me.ichun.mods.portalgun.item.PortalGunItem;
import me.ichun.mods.portalgun.network.PortalGunActionPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class PortalGunClientState {
  private static final Set<String> AVAILABLE_PORTALS = new HashSet<>();

  private PortalGunClientState() {}

  public static void applyLocalAction(ItemStack stack, PortalGunActionPacket.Action action) {
    if (!PortalGunItem.isPortalGun(stack)) {
      return;
    }

    switch (action) {
      case SHOOT_BLUE -> {
        PortalGunItem.setLastFired(stack, true);
        AVAILABLE_PORTALS.add(PortalGunItem.getPortalKey(stack, true));
      }
      case SHOOT_ORANGE -> {
        PortalGunItem.setLastFired(stack, false);
        AVAILABLE_PORTALS.add(PortalGunItem.getPortalKey(stack, false));
      }
      case RESET_BOTH -> {
        AVAILABLE_PORTALS.remove(PortalGunItem.getPortalKey(stack, true));
        AVAILABLE_PORTALS.remove(PortalGunItem.getPortalKey(stack, false));
      }
      case RESET_BLUE -> AVAILABLE_PORTALS.remove(PortalGunItem.getPortalKey(stack, true));
      case RESET_ORANGE -> AVAILABLE_PORTALS.remove(PortalGunItem.getPortalKey(stack, false));
      case GRAB, UNKNOWN -> {
      }
    }
  }

  public static boolean isPortalAvailable(ItemStack stack, boolean typeA) {
    return PortalGunItem.isPortalGun(stack) && AVAILABLE_PORTALS.contains(PortalGunItem.getPortalKey(stack, typeA));
  }

  public static boolean lastFiredBlue(ItemStack stack) {
    CompoundTag tag = stack.getTag();
    return tag == null || tag.getBoolean("lastFired");
  }
}
