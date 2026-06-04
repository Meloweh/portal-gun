package me.ichun.mods.portalgun.server;

import me.ichun.mods.portalgun.PortalGunMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PortalGunServerEvents {
  private PortalGunServerEvents() {}

  @SubscribeEvent
  public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
    if (event.getEntity() instanceof ServerPlayer player) {
      PortalLinkManager.syncAvailabilityTo(player);
    }
  }

  @SubscribeEvent
  public static void onLevelTick(TickEvent.LevelTickEvent event) {
    if (event.phase == TickEvent.Phase.END) {
      PortalLinkManager.tickPortalTriggers(event.level);
    }
  }

  @SubscribeEvent
  public static void onServerStopped(ServerStoppedEvent event) {
    PortalLinkManager.clear();
  }
}
