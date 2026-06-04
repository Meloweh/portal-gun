package me.ichun.mods.portalgun.client;

import me.ichun.mods.portalgun.PortalGunMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class PortalGunClientNetworkEvents {
  private PortalGunClientNetworkEvents() {}

  @SubscribeEvent
  public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
    PortalGunClientState.clearPortalAvailability();
  }
}
