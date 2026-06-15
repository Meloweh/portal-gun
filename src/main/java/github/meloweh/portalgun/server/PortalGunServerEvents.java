package github.meloweh.portalgun.server;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.item.LongFallBootsItem;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.world.PortalGunDimensions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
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
      PortalGunWhitelistMode.syncRecipeVisibility(player);
      PortalGunWhitelistMode.removeUnauthorizedModItems(player);
      PortalGunInventoryTracker.tick(player);
    }
  }

  @SubscribeEvent
  public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
    if (PortalGunWhitelistMode.shouldRejectModItemPickup(event.getPlayer(), event.getItemEntity().getItem())) {
      event.setCanPickup(TriState.FALSE);
    }
  }

  @SubscribeEvent
  public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
    if (event.getLevel().isClientSide() || !(event.getEntity() instanceof TurretEntity turret)
        || !PortalGunWhitelistMode.isWhitelistMode()) {
      return;
    }

    if (!turret.hasWhitelistedOwner(event.getLevel().getServer())) {
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onCommand(CommandEvent event) {
    if (!PortalGunWhitelistMode.isWhitelistMode() || !isTurretSummonCommand(event.getParseResults())) {
      return;
    }

    CommandSourceStack source = event.getParseResults().getContext().getSource();
    if (source.getEntity() instanceof ServerPlayer player && !PortalGunWhitelistMode.isWhitelisted(player)) {
      source.sendFailure(Component.translatable("message.portalgun.whitelist_turret_spawn_denied"));
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
    if (shouldRejectTurretSpawnEgg(event.getEntity(), event.getItemStack())) {
      event.setCancellationResult(InteractionResult.FAIL);
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
    if (shouldRejectTurretSpawnEgg(event.getEntity(), event.getItemStack())) {
      event.setCancellationResult(InteractionResult.FAIL);
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onAnvilUpdate(AnvilUpdateEvent event) {
    ItemStack left = event.getLeft();
    ItemStack right = event.getRight();
    if (!left.is(PortalGunRegistries.LONG_FALL_BOOTS.get()) || !right.is(PortalGunRegistries.LONG_FALL_BOOTS.get())) {
      return;
    }

    ItemStack result = left.copy();
    result.setCount(1);
    ItemEnchantments.Mutable mergedEnchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(result));
    ItemEnchantments rightEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(right);
    int operationCost = 0;
    boolean changed = false;

    for (var entry : rightEnchantments.entrySet()) {
      Holder<Enchantment> enchantmentHolder = entry.getKey();
      Enchantment enchantment = enchantmentHolder.value();
      int currentLevel = mergedEnchantments.getLevel(enchantmentHolder);
      int incomingLevel = entry.getIntValue();
      int mergedLevel = currentLevel == incomingLevel ? incomingLevel + 1 : Math.max(currentLevel, incomingLevel);
      mergedLevel = Math.min(mergedLevel, enchantment.getMaxLevel());
      if (mergedLevel <= currentLevel || !left.supportsEnchantment(enchantmentHolder)
          || conflictsWithExisting(mergedEnchantments, enchantmentHolder)) {
        continue;
      }

      mergedEnchantments.set(enchantmentHolder, mergedLevel);
      operationCost += enchantment.getAnvilCost() * mergedLevel;
      changed = true;
    }

    int renameCost = applyAnvilName(event.getName(), left, result);
    changed |= renameCost > 0;
    operationCost += renameCost;
    if (!changed) {
      return;
    }

    EnchantmentHelper.setEnchantments(result, mergedEnchantments.toImmutable());
    int repairCost = Math.max(
        left.getOrDefault(DataComponents.REPAIR_COST, Integer.valueOf(0)),
        right.getOrDefault(DataComponents.REPAIR_COST, Integer.valueOf(0)));
    result.set(DataComponents.REPAIR_COST, AnvilMenu.calculateIncreasedRepairCost(repairCost));
    event.setOutput(result);
    event.setCost(Math.max(1L, event.getCost() + operationCost));
    event.setMaterialCost(1);
  }

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post event) {
    if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
      PortalGunWhitelistMode.removeUnauthorizedModItems(player);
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
    PortalMoonManager.clear(event.getServer());
    PortalLinkManager.clear();
    PortalFluidTransfer.clear();
    PortalGrabManager.clear();
    PortalGunInventoryTracker.clear();
  }

  @SubscribeEvent
  public static void onDatapackSync(OnDatapackSyncEvent event) {
    if (event.getPlayer() != null) {
      return;
    }

    var players = event.getRelevantPlayers().toList();
    event.getPlayerList().getServer().execute(() -> PortalGunWhitelistMode.syncRecipeVisibility(players));
  }

  static boolean isTurretSummonCommand(ParseResults<CommandSourceStack> parseResults) {
    CommandContextBuilder<CommandSourceStack> context = parseResults.getContext();
    boolean summonNode = false;
    while (context != null) {
      summonNode |= context.getNodes().stream()
          .map(node -> node.getNode().getName())
          .anyMatch(name -> "summon".equals(name) || name.endsWith(":summon"));
      ParsedArgument<CommandSourceStack, ?> entityArgument = context.getArguments().get("entity");
      if (summonNode && entityArgument != null
          && entityArgument.getResult() instanceof Holder.Reference<?> holder
          && holder.value() == PortalGunRegistries.SENTRY_TURRET.get()) {
        return true;
      }
      context = context.getChild();
    }
    return false;
  }

  private static boolean shouldRejectTurretSpawnEgg(Player player, ItemStack stack) {
    if (player.level().isClientSide() || !PortalGunWhitelistMode.isWhitelistMode()
        || PortalGunWhitelistMode.isWhitelisted(player)) {
      return false;
    }
    return stack.getItem() instanceof SpawnEggItem spawnEgg
        && spawnEgg.getType(stack) == PortalGunRegistries.SENTRY_TURRET.get();
  }

  private static boolean conflictsWithExisting(ItemEnchantments.Mutable existingEnchantments, Holder<Enchantment> candidate) {
    for (Holder<Enchantment> existing : existingEnchantments.keySet()) {
      if (!existing.equals(candidate) && !Enchantment.areCompatible(candidate, existing)) {
        return true;
      }
    }
    return false;
  }

  private static int applyAnvilName(String name, ItemStack source, ItemStack result) {
    if (name != null && !StringUtil.isBlank(name)) {
      if (!name.equals(source.getHoverName().getString())) {
        result.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return 1;
      }
    }
    else if (source.has(DataComponents.CUSTOM_NAME)) {
      result.remove(DataComponents.CUSTOM_NAME);
      return 1;
    }
    return 0;
  }
}
