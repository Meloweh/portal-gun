package github.meloweh.portalgun.server;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.item.LongFallBootsItem;
import github.meloweh.portalgun.world.PortalGunDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class PortalGunServerEvents {
  private PortalGunServerEvents() {}

  @SubscribeEvent
  public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
    if (event.getEntity() instanceof ServerPlayer player) {
      PortalLinkManager.syncAvailabilityTo(player);
      PortalGunInventoryTracker.remember(player);
      PortalGunPrivateMode.removeUnauthorizedRestrictedItems(player);
      PortalGunInventoryTracker.tick(player);
    }
  }

  @SubscribeEvent
  public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
    if (PortalGunPrivateMode.shouldRejectRestrictedItemPickup(event.getPlayer(), event.getItemEntity().getItem())) {
      event.setCanPickup(TriState.FALSE);
    }
  }

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post event) {
    if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
      PortalGunPrivateMode.removeUnauthorizedRestrictedItems(player);
      PortalGunInventoryTracker.tick(player);
    }
  }

  @SubscribeEvent
  public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
    if (event.getEntity() instanceof ServerPlayer player) {
      PortalGunInventoryTracker.forget(player);
    }
  }

  @SubscribeEvent
  public static void onLevelTick(LevelTickEvent.Post event) {
    PortalLinkManager.tickPortalTriggers(event.getLevel());
    if (event.getLevel() instanceof ServerLevel serverLevel) {
      PortalFluidTransfer.tick(serverLevel);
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
  public static void onLivingBreathe(LivingBreatheEvent event) {
    if (PortalMoonManager.shouldMoonEnvironmentAffect(event.getEntity())) {
      event.setCanBreathe(false);
      event.setConsumeAirAmount(1);
      event.setRefillAirAmount(0);
    }
  }

  @SubscribeEvent
  public static void onLivingFall(LivingFallEvent event) {
    if (LongFallBootsItem.isWearing(event.getEntity())) {
      event.setDistance(0.0F);
      event.setDamageMultiplier(0.0F);
      return;
    }
    if (event.getEntity().level().dimension().equals(PortalGunDimensions.MOON)) {
      event.setDistance((float)(event.getDistance() * PortalMoonManager.MOON_FALL_DISTANCE_MULTIPLIER));
    }
  }

  @SubscribeEvent
  public static void onServerStopped(ServerStoppedEvent event) {
    PortalLinkManager.clear();
    PortalFluidTransfer.clear();
    PortalGrabManager.clear();
    PortalGunInventoryTracker.clear();
  }

  @SubscribeEvent
  public static void onServerStarted(ServerStartedEvent event) {
    PortalGunPrivateMode.filterPrivateRecipes(event.getServer().getRecipeManager(), event.getServer().registryAccess());
  }

  @SubscribeEvent
  public static void onAddReloadListener(AddReloadListenerEvent event) {
    event.addListener((barrier, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor) ->
        barrier.wait(null).thenRunAsync(() ->
            PortalGunPrivateMode.filterPrivateRecipes(event.getServerResources().getRecipeManager(), event.getRegistryAccess()),
            gameExecutor));
  }
}
