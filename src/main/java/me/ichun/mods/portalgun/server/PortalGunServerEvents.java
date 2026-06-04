package me.ichun.mods.portalgun.server;

import me.ichun.mods.portalgun.PortalGunMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ChunkEvent;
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
      if (event.level instanceof ServerLevel serverLevel) {
        PortalGrabManager.tick(serverLevel);
        PortalMoonManager.tick(serverLevel);
      }
    }
  }

  @SubscribeEvent
  public static void onChunkLoad(ChunkEvent.Load event) {
    if (event.getChunk() instanceof LevelChunk chunk) {
      PortalLinkManager.registerPortalBlockEntities(chunk.getLevel(), chunk.getBlockEntities().values());
    }
  }

  @SubscribeEvent
  public static void onLivingAttack(LivingAttackEvent event) {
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
