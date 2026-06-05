package me.ichun.mods.portalgun.server;

import me.ichun.mods.portalgun.PortalGunMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class PortalGunServerEvents {
  private PortalGunServerEvents() {}

  @SubscribeEvent
  public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
    if (event.getEntity() instanceof ServerPlayer player) {
      PortalLinkManager.syncAvailabilityTo(player);
    }
  }

  @SubscribeEvent
  public static void onLevelTick(LevelTickEvent.Post event) {
    PortalLinkManager.tickPortalTriggers(event.getLevel());
    if (event.getLevel() instanceof ServerLevel serverLevel) {
      PortalGrabManager.tick(serverLevel);
      PortalMoonManager.tick(serverLevel);
    }
  }

  @SubscribeEvent
  public static void onChunkLoad(ChunkEvent.Load event) {
    if (event.getChunk() instanceof LevelChunk chunk) {
      PortalLinkManager.registerPortalBlockEntities(chunk.getLevel(), chunk.getBlockEntities().values());
    }
  }

  @SubscribeEvent
  public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
    if (event.getSource().is(DamageTypes.IN_WALL) && PortalLinkManager.isEntityInPortalCollisionPassage(event.getEntity())) {
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onServerStopped(ServerStoppedEvent event) {
    PortalLinkManager.clear();
    PortalGrabManager.clear();
  }
}
