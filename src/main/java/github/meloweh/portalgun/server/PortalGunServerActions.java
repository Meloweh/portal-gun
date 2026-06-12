package github.meloweh.portalgun.server;

import github.meloweh.portalgun.entity.PortalProjectile;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.network.PortalGunActionPacket;
import github.meloweh.portalgun.network.PortalGunAnimationPacket;
import github.meloweh.portalgun.network.PortalGunNetwork;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PortalGunServerActions {
  private PortalGunServerActions() {}

  public static void handle(ServerPlayer player, PortalGunActionPacket packet) {
    PortalGunActionPacket.Action action = packet.action();
    ItemStack stack = getHeldPortalGun(player);
    if (stack.isEmpty()) {
      if (action == PortalGunActionPacket.Action.GRAB) {
        PortalGunWhitelistMode.grantPortalGunFromGrab(player);
      }
      return;
    }

    if (!PortalGunWhitelistMode.canOwnPortalGun(player)) {
      PortalGunWhitelistMode.removeUnauthorizedPortalGunItems(player);
      return;
    }

    switch (action) {
      case SHOOT_BLUE -> shoot(player, stack, true, packet.aimOrigin(), packet.aimDirection());
      case SHOOT_ORANGE -> shoot(player, stack, false, packet.aimOrigin(), packet.aimDirection());
      case RESET_BOTH -> reset(player, stack, null);
      case RESET_BLUE -> reset(player, stack, true);
      case RESET_ORANGE -> reset(player, stack, false);
      case GRAB -> {
        if (!PortalGrabManager.toggleGrab(player, stack)) {
          playGrabFailure(player);
        }
      }
      case UNKNOWN -> {
      }
    }
  }

  private static ItemStack getHeldPortalGun(ServerPlayer player) {
    ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
    if (PortalGunItem.isPortalGun(mainHand)) {
      return mainHand;
    }

    ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
    return PortalGunItem.isPortalGun(offHand) ? offHand : ItemStack.EMPTY;
  }

  private static void shoot(ServerPlayer player, ItemStack stack, boolean typeA, Vec3 aimOrigin, Vec3 aimDirection) {
    if (player.getCooldowns().isOnCooldown(stack.getItem()) || PortalGrabManager.hasActiveGrab(player)) {
      return;
    }

    PortalGunItem.ensureTags(stack, player);
    PortalProjectile.shoot(player.level(), player, stack, typeA, aimOrigin, aimDirection);
    PortalGunItem.setLastFired(stack, typeA);
    player.getInventory().setChanged();
    player.getCooldowns().addCooldown(stack.getItem(), 4);
    PortalGunNetwork.sendToTrackingAndSelf(player, new PortalGunAnimationPacket(player.getId(), PortalGunAnimationPacket.Animation.FIRE));
    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
        typeA ? PortalGunRegistries.PORTAL_GUN_FIRE_BLUE.get() : PortalGunRegistries.PORTAL_GUN_FIRE_RED.get(),
        SoundSource.PLAYERS, 0.14F, 1.0F + (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.1F);
  }

  private static void reset(ServerPlayer player, ItemStack stack, Boolean typeA) {
    PortalGunItem.ensureTags(stack, player);
    boolean removed = PortalProjectile.removePlaceholderPortals(player.level(), stack, typeA);
    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
        removed ? PortalGunRegistries.PORTAL_FIZZLE.get() : PortalGunRegistries.PORTAL_FIZZLER_SHIMMY.get(),
        SoundSource.PLAYERS, 0.14F, 1.0F);
  }

  private static void playGrabFailure(ServerPlayer player) {
    PortalGunNetwork.sendToTrackingAndSelf(player, new PortalGunAnimationPacket(player.getId(), PortalGunAnimationPacket.Animation.GRAB_FAIL));
    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
        PortalGunRegistries.OBJECT_USE_FAILURE.get(), SoundSource.PLAYERS,
        0.14F, 1.0F + (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.1F);
  }
}
