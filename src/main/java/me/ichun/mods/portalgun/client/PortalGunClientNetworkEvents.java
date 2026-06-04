package me.ichun.mods.portalgun.client;

import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.client.sound.PortalGunGrabSound;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class PortalGunClientNetworkEvents {
  private static PortalGunGrabSound grabLoopSound;

  private PortalGunClientNetworkEvents() {}

  @SubscribeEvent
  public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
    PortalGunClientState.clearPortalAvailability();
    PortalLinkManager.clearClient();
    grabLoopSound = null;
  }

  @SubscribeEvent
  public static void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.END) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level != null) {
      PortalLinkManager.tickPortalCollisionMonitoring(minecraft.level, minecraft.player);
      tickGrabLoop(minecraft);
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
}
