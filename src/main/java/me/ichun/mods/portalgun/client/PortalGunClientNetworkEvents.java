package me.ichun.mods.portalgun.client;

import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.client.sound.PortalGunGrabSound;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.item.PortalGunItem;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PortalGunClientNetworkEvents {
  private static PortalGunGrabSound grabLoopSound;
  private static boolean equipSoundStateInitialized;
  private static boolean wasHoldingPortalGun;

  private PortalGunClientNetworkEvents() {}

  @SubscribeEvent
  public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
    PortalGunClientState.clearPortalAvailability();
    PortalLinkManager.clearClient();
    grabLoopSound = null;
    resetEquipSoundState();
  }

  @SubscribeEvent
  public static void onClientTick(ClientTickEvent.Post event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level != null) {
      PortalLinkManager.tickPortalCollisionMonitoring(minecraft.level, minecraft.player);
      tickGrabLoop(minecraft);
      tickPortalGunEquipSound(minecraft);
    }
    else {
      resetEquipSoundState();
    }
  }

  private static void tickGrabLoop(Minecraft minecraft) {
    if (!PortalGunClientState.isGrabLoopActive()) {
      grabLoopSound = null;
      return;
    }

    if (grabLoopSound == null || grabLoopSound.isStopped()) {
      grabLoopSound = new PortalGunGrabSound();
      minecraft.getSoundManager().play(grabLoopSound);
    }
  }

  private static void tickPortalGunEquipSound(Minecraft minecraft) {
    LocalPlayer player = minecraft.player;
    if (player == null) {
      resetEquipSoundState();
      return;
    }

    boolean holdingPortalGun = PortalGunItem.isPortalGun(player.getMainHandItem()) || PortalGunItem.isPortalGun(player.getOffhandItem());
    if (!equipSoundStateInitialized) {
      equipSoundStateInitialized = true;
      wasHoldingPortalGun = holdingPortalGun;
      return;
    }

    if (holdingPortalGun && !wasHoldingPortalGun && PortalGunConfig.EQUIP_ITEM_SOUND.get()) {
      player.level().playLocalSound(player.getX(), player.getEyeY(), player.getZ(),
          PortalGunRegistries.PORTAL_GUN_ACTIVATION.get(), SoundSource.PLAYERS, 0.2F, 1.0F, false);
    }
    wasHoldingPortalGun = holdingPortalGun;
  }

  private static void resetEquipSoundState() {
    equipSoundStateInitialized = false;
    wasHoldingPortalGun = false;
  }
}
