package github.meloweh.portalgun.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import github.meloweh.portalgun.blockentity.PortalBlockEntity;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.entity.PortalProjectile;
import github.meloweh.portalgun.network.PortalAvailabilityPacket;
import github.meloweh.portalgun.network.PortalGunNetwork;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGeometry.PortalBasis;
import github.meloweh.portalgun.server.PortalGeometry.PortalSpan;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.teleportation.ServerTeleportationManager;

public final class PortalLinkManager {
  private static final float PORTAL_EXIT_SOUND_VOLUME = 0.189F;
  private static final Map<ResourceKey<Level>, Map<String, PortalEndpoint>> SERVER_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, PortalEndpoint>> CLIENT_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Long2ObjectOpenHashMap<List<String>>> SERVER_COLLISION_INDEX = new HashMap<>();
  private static final Map<ResourceKey<Level>, Long2ObjectOpenHashMap<List<String>>> CLIENT_COLLISION_INDEX = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, MoonEndpoint>> SERVER_MOON_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, MoonEndpoint>> CLIENT_MOON_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, UUID>> SERVER_PORTAL_ENTITY_IDS = new HashMap<>();
  private static final Set<ResourceKey<Level>> RESTORED_SERVER_DIMENSIONS = new HashSet<>();
  private static final Map<Entity, Map<String, Integer>> MONITORED_ENTITIES = new WeakHashMap<>();
  private static final Map<Entity, Integer> LAST_PORTAL_TICKS = new WeakHashMap<>();
  private static final String TAG_LAST_PORTAL_TICK = "portalgunLastPortalTick";
  private static final int TELEPORT_COOLDOWN_TICKS = 10;
  private static final int PORTAL_MONITOR_GRACE_TICKS = 3;
  private static final double PLAYER_WALL_TELEPORT_OFFSET = 1.0D / 256.0D;
  private static final double PORTAL_PLANE_TRIGGER_EPSILON = 0.22D;
  private static final double PORTAL_BOUND_MARGIN = 0.25D;
  private static final double PORTAL_COLLISION_BOUND_MARGIN = 0.03D;
  private static final double PORTAL_COLLISION_ENTER_DISTANCE = 0.12D;
  private static final double PORTAL_FRONT_SCAN_DISTANCE = 3.0D;
  private static final double PLAYER_WALL_HANDOFF_DISTANCE = 0.325D;
  private static final double PORTAL_ENDPOINT_REFRESH_DISTANCE = 4.0D;
  private static final double PORTAL_COLLISION_INDEX_DEPTH = 8.0D;
  private static final double PORTAL_COLLISION_INDEX_MARGIN = 1.0D;
  private static final double PORTAL_ENTITY_FIT_MARGIN = 0.05D;
  private static final double PORTAL_GRABBED_BLOCK_FIT_MARGIN = 0.35D;

  private PortalLinkManager() {}

  public static void registerPlaceholderPortal(Level level, String portalKey, boolean typeA, int colour, Direction facing, Direction extension, List<BlockPos> positions) {
    if (portalKey == null || portalKey.isBlank() || portalKey.startsWith("unknown:") || positions.isEmpty()) {
      return;
    }

    PortalEndpoint endpoint = new PortalEndpoint(level.dimension(), portalKey, typeA, colour, facing, extension, List.copyOf(positions),
        PortalGeometry.averageCenter(positions), false);
    moonEndpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).remove(portalKey);
    PortalEndpoint previous = endpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(portalKey, endpoint);
    if (!endpoint.equals(previous)) {
      rebuildCollisionIndex(level);
      storePhysicalEndpoint(level, endpoint);
      PortalDebugLog.info("register block endpoint key={} endpoint={} previous={}", portalKey, endpointSummary(level, endpoint), previous != null);
    }
    if (!level.isClientSide() && !endpoint.equals(previous)) {
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, true));
    }
  }

  public static boolean registerFromBlockEntity(Level level, PortalBlockEntity portal) {
    if (!shouldRegisterBlockBackedPortal(level, portal)) {
      removeStalePortalBlock(level, portal);
      return false;
    }
    registerPlaceholderPortal(level, portal.getPortalKey(), portal.isTypeA(), portal.getColour(), portal.getFacing(), portal.getExtension(), getPortalPositions(portal));
    if (level instanceof ServerLevel serverLevel) {
      migrateLegacyBlockPortal(serverLevel, portal);
    }
    return true;
  }

  private static void migrateLegacyBlockPortal(ServerLevel level, PortalBlockEntity blockPortal) {
    PortalEndpoint endpoint = getEndpointInDimension(SERVER_ENDPOINTS, level.dimension(), blockPortal.getPortalKey());
    if (endpoint == null || endpoint.entityBacked() || hasPortalEntity(level, endpoint)) {
      return;
    }
    for (BlockPos pos : endpoint.positions()) {
      if (!level.isLoaded(pos) || !level.isLoaded(pos.relative(endpoint.facing().getOpposite()))) {
        return;
      }
    }

    PortalGunPortal portal = PortalGunPortal.create(
        level, endpoint.portalKey(), endpoint.typeA(), endpoint.colour(), endpoint.facing(), endpoint.extension(),
        endpoint.positions(), blockPortal.getPortalWidth(), blockPortal.getPortalHeight()
    );
    if (!level.addFreshEntity(portal)) {
      return;
    }
    registerFromEntity(level, portal);
    removePortalBlocks(level, endpoint);
    portal.refreshImmersiveLink();
    refreshPairedPortalEntityLink(level, endpoint.portalKey());
    PortalDebugLog.info("migrated legacy block portal key={} dim={} positions={} uuid={}",
        endpoint.portalKey(), PortalDebugLog.dim(level.dimension()), endpoint.positions().size(), portal.getUUID());
  }

  public static void registerFromEntity(Level level, PortalGunPortal portal) {
    PortalEndpoint endpoint = portal.asEndpoint();
    moonEndpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).remove(endpoint.portalKey());
    PortalEndpoint previous = endpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(endpoint.portalKey(), endpoint);
    if (!endpoint.equals(previous)) {
      rebuildCollisionIndex(level);
      storePhysicalEndpoint(level, endpoint);
      PortalDebugLog.info("register entity endpoint key={} endpoint={} previous={}", endpoint.portalKey(), endpointSummary(level, endpoint), previous != null);
    }
    if (!level.isClientSide()) {
      SERVER_PORTAL_ENTITY_IDS.computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(endpoint.portalKey(), portal.getUUID());
      if (!endpoint.equals(previous)) {
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(endpoint.portalKey(), true));
      }
    }
  }

  private static boolean shouldRegisterBlockBackedPortal(Level level, PortalBlockEntity portal) {
    String portalKey = portal.getPortalKey();
    if (portalKey == null || portalKey.isBlank() || portalKey.startsWith("unknown:")) {
      return false;
    }
    if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
      return true;
    }

    PortalEndpoint liveEndpoint = getEndpointInDimension(SERVER_ENDPOINTS, level.dimension(), portalKey);
    if (isMatchingBlockBackedEndpoint(liveEndpoint, portal, level.dimension())) {
      return true;
    }

    for (PortalEndpoint savedEndpoint : PortalSavedData.get(serverLevel).portals()) {
      if (isMatchingBlockBackedEndpoint(savedEndpoint, portal, level.dimension())) {
        return true;
      }
    }
    return false;
  }

  private static boolean isMatchingBlockBackedEndpoint(PortalEndpoint endpoint, PortalBlockEntity portal, ResourceKey<Level> dimension) {
    return endpoint != null
        && !endpoint.entityBacked()
        && endpoint.dimension().equals(dimension)
        && endpoint.portalKey().equals(portal.getPortalKey())
        && endpoint.positions().contains(portal.getBlockPos());
  }

  private static void removeStalePortalBlock(Level level, PortalBlockEntity portal) {
    String portalKey = portal.getPortalKey();
    if (level.isClientSide() || portalKey == null || portalKey.isBlank() || portalKey.startsWith("unknown:") || !level.isLoaded(portal.getBlockPos())) {
      return;
    }
    if (level.getBlockState(portal.getBlockPos()).is(PortalGunRegistries.PORTAL_BLOCK.get())) {
      level.removeBlock(portal.getBlockPos(), false);
    }
  }

  public static void refreshPairedPortalEntityLink(Level level, String portalKey) {
    refreshPortalEntityLink(level, pairedKey(portalKey));
  }

  public static void refreshPortalEntityLink(Level level, String portalKey) {
    if (!(level instanceof ServerLevel serverLevel) || portalKey == null || portalKey.isBlank()) {
      return;
    }

    PortalEndpoint endpoint = getEndpointAcrossDimensions(level, portalKey);
    if (endpoint == null) {
      return;
    }

    ServerLevel endpointLevel = serverLevel.getServer().getLevel(endpoint.dimension());
    if (endpointLevel == null) {
      return;
    }

    Map<String, UUID> entityIds = SERVER_PORTAL_ENTITY_IDS.get(endpoint.dimension());
    UUID entityId = entityIds == null ? null : entityIds.get(portalKey);
    if (entityId != null && endpointLevel.getEntity(entityId) instanceof PortalGunPortal portal && !portal.isRemoved()) {
      portal.refreshImmersiveLink();
      return;
    }

    AABB searchBounds = PortalGeometry.endpointBounds(endpoint).inflate(8.0D);
    for (PortalGunPortal portal : endpointLevel.getEntitiesOfClass(PortalGunPortal.class, searchBounds,
        portal -> portalKey.equals(portal.getPortalKey()) && !portal.isRemoved())) {
      SERVER_PORTAL_ENTITY_IDS.computeIfAbsent(endpoint.dimension(), ignored -> new HashMap<>()).put(portalKey, portal.getUUID());
      portal.refreshImmersiveLink();
    }
  }

  public static void registerMoonPortal(Level level, String portalKey, boolean typeA, int colour) {
    if (level.isClientSide() || portalKey == null || portalKey.isBlank() || portalKey.startsWith("unknown:")) {
      return;
    }

    PortalEndpoint previousPhysical = removeEndpoint(level, portalKey);
    if (previousPhysical != null) {
      removePortalBlocks(level, previousPhysical);
    }
    MoonEndpoint previousMoon = SERVER_MOON_ENDPOINTS.computeIfAbsent(level.dimension(), ignored -> new HashMap<>())
        .put(portalKey, new MoonEndpoint(portalKey, typeA, colour));
    storeMoonEndpoint(level, new MoonEndpoint(portalKey, typeA, colour));
    if (previousMoon == null) {
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, true));
    }
  }

  public static void registerPortalBlockEntities(Level level, Iterable<? extends BlockEntity> blockEntities) {
    for (BlockEntity blockEntity : blockEntities) {
      if (blockEntity instanceof PortalBlockEntity portalBlockEntity) {
        registerFromBlockEntity(level, portalBlockEntity);
      }
    }
  }

  private static void refreshPortalBlockEntitiesAroundPlayers(Level level) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return;
    }

    for (ServerPlayer player : serverLevel.players()) {
      refreshPortalBlockEntities(level, player.getBoundingBox().inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
    }
  }

  private static void refreshPortalEntitiesAroundPlayers(Level level) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return;
    }

    for (ServerPlayer player : serverLevel.players()) {
      refreshPortalEntities(level, player.getBoundingBox().inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
    }
  }

  private static void refreshPortalBlockEntities(Level level, AABB bounds) {
    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
    int minX = Mth.floor(bounds.minX);
    int minY = Mth.floor(bounds.minY);
    int minZ = Mth.floor(bounds.minZ);
    int maxX = Mth.floor(bounds.maxX);
    int maxY = Mth.floor(bounds.maxY);
    int maxZ = Mth.floor(bounds.maxZ);

    for (int x = minX; x <= maxX; x++) {
      for (int y = minY; y <= maxY; y++) {
        for (int z = minZ; z <= maxZ; z++) {
          mutable.set(x, y, z);
          if (!level.isLoaded(mutable) || !level.getBlockState(mutable).is(PortalGunRegistries.PORTAL_BLOCK.get())) {
            continue;
          }
          if (level.getBlockEntity(mutable) instanceof PortalBlockEntity portalBlockEntity) {
            registerFromBlockEntity(level, portalBlockEntity);
          }
        }
      }
    }
  }

  private static void refreshPortalEntities(Level level, AABB bounds) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return;
    }

    for (PortalGunPortal portal : serverLevel.getEntitiesOfClass(PortalGunPortal.class, bounds, portal -> !portal.isRemoved())) {
      registerFromEntity(level, portal);
    }
  }

  public static boolean removePlaceholderPortal(Level level, String portalKey) {
    if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
      boolean removed = false;
      PortalDebugLog.info("reset begin key={} sourceDim={} knownEndpoints={} savedBefore={}",
          portalKey, PortalDebugLog.dim(level.dimension()), countServerEndpoints(), countSavedEndpoints(serverLevel.getServer()));
      restoreSavedEndpointsOnce(serverLevel.getServer());
      for (ServerLevel targetLevel : serverLevel.getServer().getAllLevels()) {
        removed |= removePlaceholderPortalInLevel(targetLevel, portalKey);
      }
      PortalDebugLog.info("reset end key={} sourceDim={} removed={} knownEndpoints={} savedAfter={}",
          portalKey, PortalDebugLog.dim(level.dimension()), removed, countServerEndpoints(), countSavedEndpoints(serverLevel.getServer()));
      return removed;
    }
    return removePlaceholderPortalInLevel(level, portalKey);
  }

  private static boolean removePlaceholderPortalInLevel(Level level, String portalKey) {
    PortalEndpoint endpoint = removeEndpoint(level, portalKey);
    MoonEndpoint moonEndpoint = removeMoonEndpoint(level, portalKey);
    boolean removedEntity = removePortalEntity(level, portalKey, endpoint);
    if (endpoint == null) {
      if (moonEndpoint != null && !level.isClientSide()) {
        removeStoredEndpoint(level, portalKey);
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, false));
      }
      if (!level.isClientSide() && (moonEndpoint != null || removedEntity)) {
        refreshPairedPortalEntityLink(level, portalKey);
      }
      return moonEndpoint != null || removedEntity;
    }

    boolean removedBlocks = removePortalBlocks(level, endpoint);
    if (!level.isClientSide()) {
      PortalDebugLog.info("reset level key={} dim={} endpoint={} removedEntity={} removedBlocks={}",
          portalKey, PortalDebugLog.dim(level.dimension()), endpointSummary(level, endpoint), removedEntity, removedBlocks);
    }
    if (!level.isClientSide() && (removedBlocks || removedEntity)) {
      refreshPairedPortalEntityLink(level, portalKey);
    }
    return removedBlocks || removedEntity;
  }

  private static boolean removePortalEntity(Level level, String portalKey, PortalEndpoint endpoint) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return false;
    }

    boolean removed = false;
    Map<String, UUID> entityIds = SERVER_PORTAL_ENTITY_IDS.get(level.dimension());
    UUID entityId = entityIds == null ? null : entityIds.remove(portalKey);
    if (entityId != null && serverLevel.getEntity(entityId) instanceof PortalGunPortal portal) {
      portal.discard();
      removed = true;
    }

    if (endpoint != null) {
      AABB searchBounds = PortalGeometry.endpointBounds(endpoint).inflate(8.0D);
      for (PortalGunPortal portal : serverLevel.getEntitiesOfClass(PortalGunPortal.class, searchBounds, portal -> portalKey.equals(portal.getPortalKey()))) {
        portal.discard();
        removed = true;
      }
    }
    return removed;
  }

  private static boolean removePortalBlocks(Level level, PortalEndpoint endpoint) {
    if (endpoint == null) {
      return false;
    }

    boolean removed = false;
    int skippedUnloaded = 0;
    for (BlockPos pos : endpoint.positions()) {
      if (!level.isLoaded(pos)) {
        skippedUnloaded++;
        continue;
      }
      if (level.getBlockState(pos).is(PortalGunRegistries.PORTAL_BLOCK.get())) {
        level.removeBlock(pos, false);
        removed = true;
      }
    }
    if (!level.isClientSide() && skippedUnloaded > 0) {
      PortalDebugLog.info("reset skipped unloaded portal blocks key={} dim={} skipped={} endpoint={}",
          endpoint.portalKey(), PortalDebugLog.dim(level.dimension()), skippedUnloaded, endpointSummary(level, endpoint));
    }
    return removed;
  }

  public static void forgetIfEndpointContains(Level level, String portalKey, BlockPos pos) {
    Map<ResourceKey<Level>, Map<String, PortalEndpoint>> endpoints = endpoints(level);
    Map<String, PortalEndpoint> byKey = endpoints.get(level.dimension());
    if (byKey == null) {
      return;
    }

    PortalEndpoint endpoint = byKey.get(portalKey);
    if (endpoint != null && endpoint.positions().contains(pos)) {
      if (endpoint.entityBacked()) {
        return;
      }
      byKey.remove(portalKey);
      rebuildCollisionIndex(level);
      if (!level.isClientSide()) {
        if (level instanceof ServerLevel serverLevel) {
          PortalChunkLoader.release(serverLevel, endpoint);
        }
        removeStoredEndpoint(level, portalKey);
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, false));
      }
      if (byKey.isEmpty()) {
        endpoints.remove(level.dimension());
      }
    }
  }

  public static void forgetPortalEntity(Level level, PortalGunPortal portal) {
    if (portal.getPortalKey().isBlank() || portal.getPortalKey().startsWith("unknown:")) {
      return;
    }

    Map<ResourceKey<Level>, Map<String, PortalEndpoint>> endpoints = endpoints(level);
    Map<String, PortalEndpoint> byKey = endpoints.get(level.dimension());
    PortalEndpoint endpoint = byKey == null ? null : byKey.get(portal.getPortalKey());
    boolean removedEndpoint = false;
    if (endpoint != null && endpointMatchesPortal(endpoint, portal)) {
      byKey.remove(portal.getPortalKey());
      removedEndpoint = true;
      rebuildCollisionIndex(level);
      if (byKey.isEmpty()) {
        endpoints.remove(level.dimension());
      }
    }

    if (!level.isClientSide()) {
      boolean removedTrackedId = false;
      Map<String, UUID> entityIds = SERVER_PORTAL_ENTITY_IDS.get(level.dimension());
      if (entityIds != null && portal.getUUID().equals(entityIds.get(portal.getPortalKey()))) {
        entityIds.remove(portal.getPortalKey());
        removedTrackedId = true;
        if (entityIds.isEmpty()) {
          SERVER_PORTAL_ENTITY_IDS.remove(level.dimension());
        }
      }
      if (removedEndpoint || removedTrackedId) {
        if (removedEndpoint && level instanceof ServerLevel serverLevel) {
          PortalChunkLoader.release(serverLevel, endpoint);
        }
        removeStoredEndpoint(level, portal.getPortalKey());
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portal.getPortalKey(), false));
      }
    }
  }

  public static void syncAvailabilityTo(ServerPlayer player) {
    restoreSavedEndpointsOnce(player.server);
    refreshPortalBlockEntities(player.level(), player.getBoundingBox().inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
    refreshPortalEntities(player.level(), player.getBoundingBox().inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
    for (Map<String, PortalEndpoint> endpointsByKey : SERVER_ENDPOINTS.values()) {
      for (String portalKey : endpointsByKey.keySet()) {
        PortalGunNetwork.sendToPlayer(player, new PortalAvailabilityPacket(portalKey, true));
      }
    }
    for (Map<String, MoonEndpoint> endpointsByKey : SERVER_MOON_ENDPOINTS.values()) {
      for (String portalKey : endpointsByKey.keySet()) {
        PortalGunNetwork.sendToPlayer(player, new PortalAvailabilityPacket(portalKey, true));
      }
    }
  }

  public static void clear() {
    SERVER_ENDPOINTS.clear();
    CLIENT_ENDPOINTS.clear();
    SERVER_COLLISION_INDEX.clear();
    CLIENT_COLLISION_INDEX.clear();
    SERVER_MOON_ENDPOINTS.clear();
    CLIENT_MOON_ENDPOINTS.clear();
    SERVER_PORTAL_ENTITY_IDS.clear();
    RESTORED_SERVER_DIMENSIONS.clear();
    MONITORED_ENTITIES.clear();
    LAST_PORTAL_TICKS.clear();
    PortalChunkLoader.clearRuntime();
  }

  public static void clearClient() {
    CLIENT_ENDPOINTS.clear();
    CLIENT_COLLISION_INDEX.clear();
    CLIENT_MOON_ENDPOINTS.clear();
  }

  public static void forgetClientEndpoint(Level level, String portalKey) {
    if (level == null || !level.isClientSide() || portalKey == null || portalKey.isBlank()) {
      return;
    }

    removeClientEndpoint(CLIENT_ENDPOINTS, portalKey);
    removeClientEndpoint(CLIENT_MOON_ENDPOINTS, portalKey);
    CLIENT_COLLISION_INDEX.clear();
  }

  public static boolean shouldSuppressBlockCollision(Entity entity, BlockPos blockPos, BlockState state, AABB collisionBox) {
    if (!canSuppressPortalCollision(entity) || state.is(PortalGunRegistries.PORTAL_BLOCK.get())) {
      return false;
    }

    Map<String, PortalEndpoint> byKey = endpoints(entity.level()).get(entity.level().dimension());
    if (byKey == null || byKey.isEmpty()) {
      return false;
    }

    List<String> candidatePortalKeys = collisionCandidatePortalKeys(entity, blockPos);
    if (candidatePortalKeys != null && candidatePortalKeys.isEmpty()) {
      return false;
    }

    AABB blockBounds = new AABB(blockPos);
    if (candidatePortalKeys == null) {
      for (PortalEndpoint endpoint : byKey.values()) {
        if (endpoint.entityBacked()) {
          continue;
        }
        if (getPairedEndpoint(entity.level(), endpoint.portalKey()) == null) {
          continue;
        }
        if (!isEntityMonitoredFor(entity, endpoint.portalKey())) {
          continue;
        }
        if (shouldSuppressBlockCollision(entity, endpoint, blockBounds, collisionBox)) {
          return true;
        }
      }
      return false;
    }

    for (String portalKey : candidatePortalKeys) {
      PortalEndpoint endpoint = byKey.get(portalKey);
      if (endpoint == null || endpoint.entityBacked()) {
        continue;
      }
      if (getPairedEndpoint(entity.level(), endpoint.portalKey()) == null) {
        continue;
      }
      if (!isEntityMonitoredFor(entity, endpoint.portalKey())) {
        continue;
      }
      if (shouldSuppressBlockCollision(entity, endpoint, blockBounds, collisionBox)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isEntityInPortalCollisionPassage(Entity entity) {
    Map<String, PortalEndpoint> byKey = endpoints(entity.level()).get(entity.level().dimension());
    if (byKey == null || byKey.isEmpty()) {
      return false;
    }

    for (PortalEndpoint endpoint : byKey.values()) {
      if (endpoint.entityBacked()) {
        continue;
      }
      if (getPairedEndpoint(entity.level(), endpoint.portalKey()) != null && isEntityMonitoredFor(entity, endpoint.portalKey()) && isEntityInPortalCollisionPassage(entity, endpoint)) {
        return true;
      }
    }
    return false;
  }

  public static void tickPortalTriggers(Level level) {
    if (level.isClientSide()) {
      tickPortalCollisionMonitoring(level);
      return;
    }

    if (level instanceof ServerLevel serverLevel && RESTORED_SERVER_DIMENSIONS.add(level.dimension())) {
      restoreSavedEndpoints(serverLevel);
    }
    refreshPortalEntitiesAroundPlayers(level);
    Map<String, PortalEndpoint> byKey = SERVER_ENDPOINTS.get(level.dimension());
    if (!hasLinkedEndpointIn(level, byKey)) {
      refreshPortalBlockEntitiesAroundPlayers(level);
      refreshPortalEntitiesAroundPlayers(level);
      byKey = SERVER_ENDPOINTS.get(level.dimension());
    }
    if (!hasLinkedEndpointIn(level, byKey)) {
      return;
    }

    for (PortalEndpoint endpoint : List.copyOf(byKey.values())) {
      if (endpoint.entityBacked()) {
        continue;
      }
      if (getPairedEndpoint(level, endpoint.portalKey()) == null) {
        continue;
      }

      AABB scanBounds = portalFrontScanBounds(endpoint);
      for (Entity entity : getPortalScanEntities(level, scanBounds, null)) {
        monitorEntity(entity, endpoint);
        if (shouldTriggerPortal(entity, endpoint)) {
          handleEntityInside(level, BlockPos.containing(endpoint.center()), entity, endpoint.portalKey());
        }
      }
    }
  }

  public static void tickPortalCollisionMonitoring(Level level) {
    tickPortalCollisionMonitoring(level, null);
  }

  public static void tickPortalCollisionMonitoring(Level level, Entity extraEntity) {
    Map<String, PortalEndpoint> byKey = endpoints(level).get(level.dimension());
    if (!hasLinkedEndpointIn(level, byKey)) {
      return;
    }

    for (PortalEndpoint endpoint : List.copyOf(byKey.values())) {
      if (endpoint.entityBacked()) {
        continue;
      }
      if (getPairedEndpoint(level, endpoint.portalKey()) == null) {
        continue;
      }

      AABB scanBounds = portalFrontScanBounds(endpoint);
      for (Entity entity : getPortalScanEntities(level, scanBounds, extraEntity)) {
        monitorEntity(entity, endpoint);
      }
    }
  }

  public static boolean tryTeleportEntityThroughLinkedPortal(Entity entity) {
    return teleportEntityThroughLinkedPortal(entity) != null;
  }

  public static PortalTeleportResult teleportEntityThroughLinkedPortal(Entity entity) {
    return teleportEntityThroughLinkedPortal(entity, false, null);
  }

  public static PortalTeleportResult teleportGrabbedEntityThroughLinkedPortal(Entity entity) {
    return teleportGrabbedEntityThroughLinkedPortal(entity, null);
  }

  public static PortalTeleportResult teleportGrabbedEntityThroughLinkedPortal(Entity entity, String ignoredPortalKey) {
    return teleportEntityThroughLinkedPortal(entity, true, ignoredPortalKey);
  }

  public static boolean tryTeleportMovingProjectileThroughLinkedPortal(Entity entity, HitResult vanillaHit) {
    return teleportMovingProjectileThroughLinkedPortal(entity, vanillaHit) != null;
  }

  public static PortalTeleportResult teleportMovingProjectileThroughLinkedPortal(Entity entity, HitResult vanillaHit) {
    if (entity.level().isClientSide() || !canTriggerPortal(entity) || entity.isOnPortalCooldown()) {
      return null;
    }
    Integer lastPortalTick = LAST_PORTAL_TICKS.get(entity);
    if (lastPortalTick != null && entity.tickCount - lastPortalTick < TELEPORT_COOLDOWN_TICKS) {
      return null;
    }

    Vec3 movement = entity.getDeltaMovement();
    if (movement.lengthSqr() < 1.0E-7D) {
      return null;
    }

    Vec3 from = entity.position();
    PortalCrossing crossing = findFirstPortalCrossing(entity.level(), from, from.add(movement), null);
    if (crossing == null || !isPortalCrossingBeforeHit(from, crossing, vanillaHit)) {
      return null;
    }
    return teleportMovingProjectileThroughPortal(entity, crossing, movement);
  }

  private static PortalTeleportResult teleportEntityThroughLinkedPortal(Entity entity, boolean allowGrabbedEntity, String ignoredPortalKey) {
    if (entity.level().isClientSide() || !canTriggerPortal(entity)) {
      return null;
    }
    if (!allowGrabbedEntity && PortalGrabManager.isActivelyGrabbed(entity)) {
      return null;
    }

    Map<String, PortalEndpoint> byKey = getUsableEndpointsFor(entity);
    if (!hasLinkedEndpointIn(entity.level(), byKey)) {
      return null;
    }

    for (PortalEndpoint endpoint : List.copyOf(byKey.values())) {
      if (endpoint.portalKey().equals(ignoredPortalKey)) {
        continue;
      }
      PortalEndpoint destination = getPairedEndpoint(entity.level(), endpoint.portalKey());
      if (destination == null || endpoint.portalKey().equals(destination.portalKey())) {
        continue;
      }
      boolean allowInsideFallback = !allowGrabbedEntity;
      if (!shouldTriggerPortal(entity, endpoint, allowInsideFallback)) {
        continue;
      }

      monitorEntity(entity, endpoint);
      PortalTeleportResult result = handleEntityInsideResult(entity.level(), entity, endpoint.portalKey(), allowGrabbedEntity);
      if (result != null) {
        return result;
      }
    }
    return null;
  }

  private static PortalTeleportResult teleportMovingProjectileThroughPortal(Entity entity, PortalCrossing crossing, Vec3 movement) {
    if (!(entity.level() instanceof ServerLevel sourceLevel)) {
      return null;
    }
    ServerLevel destinationLevel = sourceLevel.getServer().getLevel(crossing.destination().dimension());
    if (destinationLevel == null) {
      return null;
    }

    PortalTransform transform = PortalTransform.between(crossing.source(), crossing.destination());
    Vec3 transformedMovement = transform.transformVector(movement);
    Vec3 transformedHit = transform.transformPoint(crossing.hitPosition());
    Vec3 exitDirection = transformedMovement.lengthSqr() > 1.0E-7D
        ? transformedMovement.normalize()
        : PortalGeometry.directionVector(crossing.destination().facing());
    Vec3 remainingMovement = transformedMovement.scale(Math.max(0.0D, 1.0D - Mth.clamp(crossing.fraction(), 0.0D, 1.0D)));
    Vec3 target = transformedHit.add(exitDirection.scale(0.05D)).add(remainingMovement);

    Entity teleportedEntity = entity;
    if (crossing.destination().dimension().equals(entity.level().dimension())) {
      entity.teleportTo(target.x, target.y, target.z);
    }
    else {
      teleportedEntity = ServerTeleportationManager.teleportRegularEntityTo(entity, crossing.destination().dimension(), target);
    }

    teleportedEntity.setDeltaMovement(transformedMovement);
    alignEntityToMotion(teleportedEntity, transformedMovement);
    teleportedEntity.resetFallDistance();
    teleportedEntity.setPortalCooldown(TELEPORT_COOLDOWN_TICKS);
    LAST_PORTAL_TICKS.put(teleportedEntity, teleportedEntity.tickCount);
    teleportedEntity.hasImpulse = true;
    monitorEntity(teleportedEntity, crossing.destination());

    playPortalExitSound(destinationLevel, target);
    return new PortalTeleportResult(teleportedEntity, crossing.source(), crossing.destination());
  }

  private static boolean isPortalCrossingBeforeHit(Vec3 from, PortalCrossing crossing, HitResult hit) {
    return hit == null || hit.getType() == HitResult.Type.MISS
        || crossing.hitPosition().distanceToSqr(from) <= hit.getLocation().distanceToSqr(from) + 1.0E-6D;
  }

  private static void alignEntityToMotion(Entity entity, Vec3 movement) {
    if (movement.lengthSqr() < 1.0E-7D) {
      return;
    }
    double horizontal = movement.horizontalDistance();
    float yaw = (float)(Mth.atan2(movement.x, movement.z) * Mth.RAD_TO_DEG);
    float pitch = (float)(Mth.atan2(movement.y, horizontal) * Mth.RAD_TO_DEG);
    entity.setYRot(yaw);
    entity.setXRot(pitch);
    entity.yRotO = yaw;
    entity.xRotO = pitch;
  }

  public static boolean shouldPreventFallingBlockLandingInPortal(Entity entity) {
    if (entity.level().isClientSide() || !canSuppressPortalCollision(entity)) {
      return false;
    }
    if (entity.level().getBlockState(entity.blockPosition()).is(PortalGunRegistries.PORTAL_BLOCK.get())) {
      return true;
    }

    Map<String, PortalEndpoint> byKey = getUsableEndpointsFor(entity);
    if (!hasLinkedEndpointIn(entity.level(), byKey)) {
      return false;
    }

    AABB landingBox = entity.getBoundingBox().expandTowards(entity.getDeltaMovement()).inflate(0.03D);
    for (PortalEndpoint endpoint : byKey.values()) {
      if (getPairedEndpoint(entity.level(), endpoint.portalKey()) == null) {
        continue;
      }
      if (isCollisionBoxInPortalPassage(entity, endpoint, PortalGeometry.basis(endpoint), landingBox, collisionRemovalDepth(entity))) {
        return true;
      }
    }
    return false;
  }

  private static Map<String, PortalEndpoint> getUsableEndpointsFor(Entity entity) {
    Map<String, PortalEndpoint> byKey = endpoints(entity.level()).get(entity.level().dimension());
    if (!hasLinkedEndpointIn(entity.level(), byKey)) {
      refreshPortalBlockEntities(entity.level(), entity.getBoundingBox().inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
      refreshPortalEntities(entity.level(), entity.getBoundingBox().inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
      byKey = endpoints(entity.level()).get(entity.level().dimension());
    }
    return byKey == null ? Map.of() : byKey;
  }

  public static boolean handleEntityInside(Level level, BlockPos portalPos, Entity entity, String portalKey) {
    return handleEntityInsideResult(level, entity, portalKey, false) != null;
  }

  private static PortalTeleportResult handleEntityInsideResult(Level level, Entity entity, String portalKey, boolean allowGrabbedEntity) {
    if (level.isClientSide() || entity.isPassenger() || entity.isVehicle() || entity.isRemoved() || entity.isOnPortalCooldown()) {
      return null;
    }
    if (!allowGrabbedEntity && PortalGrabManager.isActivelyGrabbed(entity)) {
      return null;
    }
    Integer lastPortalTick = LAST_PORTAL_TICKS.get(entity);
    if (lastPortalTick != null && entity.tickCount - lastPortalTick < TELEPORT_COOLDOWN_TICKS) {
      return null;
    }
    entity.getPersistentData().remove(TAG_LAST_PORTAL_TICK);

    PortalEndpoint source = getEndpoint(level, portalKey);
    PortalEndpoint destination = getPairedEndpoint(level, portalKey);
    if (source == null || destination == null) {
      return null;
    }
    boolean allowInsideFallback = !allowGrabbedEntity;
    if (!shouldTriggerPortal(entity, source, allowInsideFallback)) {
      return null;
    }
    if (!(level instanceof ServerLevel sourceLevel)) {
      return null;
    }
    ServerLevel destinationLevel = sourceLevel.getServer().getLevel(destination.dimension());
    if (destinationLevel == null) {
      return null;
    }

    PortalTransform transform = PortalTransform.between(source, destination);
    Vec3 transformedOffset = transform.transformPlanarOffset(entity.position().subtract(transform.sourcePlaneCenter()));
    double exitDistance = exitDistanceFromPlane(entity, destination.facing());
    Vec3 target = transform.destinationPlaneCenter()
        .add(transformedOffset)
        .add(transform.destinationNormal().scale(exitDistance));

    Vec3 transformedMotion = transform.transformVector(entity.getDeltaMovement());
    if (transformedMotion.lengthSqr() < 0.0025D) {
      transformedMotion = PortalGeometry.directionVector(destination.facing()).scale(0.08D);
    }

    Vec3 transformedLook = transform.transformVector(entity.getLookAngle()).normalize();
    float newYaw = (float) (Mth.atan2(transformedLook.x, transformedLook.z) * Mth.RAD_TO_DEG);
    float newPitch = (float) (Mth.atan2(-transformedLook.y, transformedLook.horizontalDistance()) * Mth.RAD_TO_DEG);

    newPitch = Mth.clamp(newPitch, -90.0F, 90.0F);
    Entity teleportedEntity = entity;
    if (entity instanceof ServerPlayer player) {
      player.setYRot(newYaw);
      player.setXRot(newPitch);
      player.setYHeadRot(newYaw);
      if (destination.dimension().equals(level.dimension())) {
        player.connection.teleport(target.x, target.y, target.z, newYaw, newPitch);
      }
      else {
        ServerTeleportationManager.of(player.server).forceTeleportPlayer(player, destination.dimension(), target, true);
      }
    }
    else {
      if (destination.dimension().equals(level.dimension())) {
        entity.teleportTo(target.x, target.y, target.z);
      }
      else {
        teleportedEntity = ServerTeleportationManager.teleportRegularEntityTo(entity, destination.dimension(), target);
      }
      teleportedEntity.setYRot(newYaw);
      teleportedEntity.setXRot(newPitch);
    }
    teleportedEntity.setDeltaMovement(transformedMotion);
    teleportedEntity.resetFallDistance();
    teleportedEntity.setPortalCooldown(TELEPORT_COOLDOWN_TICKS);
    LAST_PORTAL_TICKS.put(teleportedEntity, teleportedEntity.tickCount);
    teleportedEntity.hasImpulse = true;
    monitorEntity(teleportedEntity, destination);

    playPortalExitSound(destinationLevel, target);
    return new PortalTeleportResult(teleportedEntity, source, destination);
  }

  public static void playPortalExitSound(Level level, Vec3 position) {
    level.playSound(null, position.x, position.y, position.z, PortalGunRegistries.PORTAL_EXIT.get(), SoundSource.BLOCKS,
        PORTAL_EXIT_SOUND_VOLUME, 1.0F);
  }

  public static PortalEndpoint getEndpoint(Level level, String portalKey) {
    return getEndpointInDimension(endpoints(level), level.dimension(), portalKey);
  }

  public static PortalEndpoint getPairedEndpoint(Level level, String portalKey) {
    return getEndpointAcrossDimensions(level, pairedKey(portalKey));
  }

  public static List<PortalEndpoint> getEndpoints(Level level) {
    Map<String, PortalEndpoint> byKey = endpoints(level).get(level.dimension());
    if (byKey == null || byKey.isEmpty()) {
      return List.of();
    }
    return List.copyOf(byKey.values());
  }

  public static PortalCrossing findFirstPortalCrossing(Level level, Vec3 from, Vec3 to, String ignoredPortalKey) {
    Map<String, PortalEndpoint> byKey = endpoints(level).get(level.dimension());
    if (!hasLinkedEndpointIn(level, byKey)) {
      return null;
    }

    PortalCrossing nearest = null;
    double nearestFraction = Double.POSITIVE_INFINITY;
    for (PortalEndpoint source : byKey.values()) {
      if (source.portalKey().equals(ignoredPortalKey)) {
        continue;
      }

      PortalEndpoint destination = getPairedEndpoint(level, source.portalKey());
      if (destination == null || source.portalKey().equals(destination.portalKey())) {
        continue;
      }

      Double fraction = portalSegmentIntersection(source, from, to, PORTAL_BOUND_MARGIN);
      if (fraction == null || fraction >= nearestFraction) {
        continue;
      }

      Vec3 hitPosition = from.add(to.subtract(from).scale(fraction));
      nearest = new PortalCrossing(source, destination, hitPosition, fraction);
      nearestFraction = fraction;
    }
    return nearest;
  }

  public static boolean isPhysicalEndpointPresent(Level level, PortalEndpoint endpoint) {
    if (level == null || endpoint == null || endpoint.positions().isEmpty() || !endpoint.dimension().equals(level.dimension())) {
      return false;
    }

    for (BlockPos pos : endpoint.positions()) {
      if (!level.isLoaded(pos)) {
        return false;
      }

      BlockState state = level.getBlockState(pos);
      if (!state.is(PortalGunRegistries.PORTAL_BLOCK.get())) {
        return false;
      }

      if (!(level.getBlockEntity(pos) instanceof PortalBlockEntity portalBlockEntity)) {
        return false;
      }
      if (!endpoint.portalKey().equals(portalBlockEntity.getPortalKey())
          || portalBlockEntity.getFacing() != endpoint.facing()
          || portalBlockEntity.getExtension() != endpoint.extension()) {
        return false;
      }
    }
    return true;
  }

  public static boolean isRenderableEndpointPresent(Level level, PortalEndpoint endpoint) {
    if (level == null || endpoint == null || !endpoint.dimension().equals(level.dimension())) {
      return false;
    }
    if (endpoint.entityBacked()) {
      return hasPortalEntity(level, endpoint);
    }
    return isPhysicalEndpointPresent(level, endpoint) || hasPortalEntity(level, endpoint);
  }

  public static boolean isPortalEndpointAreaValid(Level level, PortalEndpoint endpoint) {
    if (level == null || endpoint == null || endpoint.positions().isEmpty() || !endpoint.dimension().equals(level.dimension())) {
      return false;
    }

    for (BlockPos pos : endpoint.positions()) {
      if (!level.isLoaded(pos)) {
        continue;
      }

      BlockState portalCell = level.getBlockState(pos);
      if (!portalCell.isAir() && !portalCell.is(PortalGunRegistries.PORTAL_BLOCK.get()) && !portalCell.getCollisionShape(level, pos).isEmpty()) {
        return false;
      }

      BlockPos supportPos = pos.relative(endpoint.facing().getOpposite());
      if (!level.getBlockState(supportPos).isFaceSturdy(level, supportPos, endpoint.facing())) {
        return false;
      }
    }
    return true;
  }

  private static PortalEndpoint removeEndpoint(Level level, String portalKey) {
    Map<ResourceKey<Level>, Map<String, PortalEndpoint>> endpoints = endpoints(level);
    Map<String, PortalEndpoint> byKey = endpoints.get(level.dimension());
    if (byKey == null) {
      return null;
    }

    PortalEndpoint removed = byKey.remove(portalKey);
    if (byKey.isEmpty()) {
      endpoints.remove(level.dimension());
    }
    if (removed != null) {
      rebuildCollisionIndex(level);
    }
    if (!level.isClientSide() && removed != null) {
      if (level instanceof ServerLevel serverLevel) {
        PortalChunkLoader.release(serverLevel, removed);
      }
      removeStoredEndpoint(level, portalKey);
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, false));
    }
    return removed;
  }

  private static void storePhysicalEndpoint(Level level, PortalEndpoint endpoint) {
    if (level instanceof ServerLevel serverLevel) {
      PortalSavedData.get(serverLevel).putPortal(endpoint);
      PortalChunkLoader.retain(serverLevel, endpoint);
    }
  }

  private static void storeMoonEndpoint(Level level, MoonEndpoint endpoint) {
    if (level instanceof ServerLevel serverLevel) {
      PortalSavedData.get(serverLevel).putMoonPortal(endpoint);
    }
  }

  private static void removeStoredEndpoint(Level level, String portalKey) {
    if (level instanceof ServerLevel serverLevel) {
      PortalSavedData.get(serverLevel).removePortal(portalKey);
    }
  }

  private static void restoreSavedEndpoints(ServerLevel level) {
    PortalSavedData savedData = PortalSavedData.get(level);
    Map<String, PortalEndpoint> physicalByKey = SERVER_ENDPOINTS.computeIfAbsent(level.dimension(), ignored -> new HashMap<>());
    boolean physicalChanged = false;
    for (PortalEndpoint endpoint : savedData.portals()) {
      if (!endpoint.dimension().equals(level.dimension())) {
        continue;
      }
      if (!isSavedEndpointStillValid(level, endpoint)) {
        PortalDebugLog.info("restore removed invalid saved endpoint key={} endpoint={}", endpoint.portalKey(), endpointSummary(level, endpoint));
        savedData.removePortal(endpoint.portalKey());
        physicalChanged |= physicalByKey.remove(endpoint.portalKey()) != null;
        PortalChunkLoader.release(level, endpoint);
        continue;
      }
      PortalEndpoint previous = physicalByKey.putIfAbsent(endpoint.portalKey(), endpoint);
      PortalChunkLoader.retain(level, endpoint);
      if (previous == null) {
        physicalChanged = true;
        PortalDebugLog.info("restore endpoint key={} endpoint={}", endpoint.portalKey(), endpointSummary(level, endpoint));
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(endpoint.portalKey(), true));
      }
    }
    if (physicalChanged) {
      rebuildCollisionIndex(level);
    }

    Map<String, MoonEndpoint> moonByKey = SERVER_MOON_ENDPOINTS.computeIfAbsent(level.dimension(), ignored -> new HashMap<>());
    for (MoonEndpoint endpoint : savedData.moonPortals()) {
      MoonEndpoint previous = moonByKey.putIfAbsent(endpoint.portalKey(), endpoint);
      if (previous == null) {
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(endpoint.portalKey(), true));
      }
    }
  }

  private static void restoreSavedEndpointsOnce(MinecraftServer server) {
    PortalDebugLog.info("restore all levels begin levels={} saved={}", size(server.getAllLevels()), countSavedEndpoints(server));
    for (ServerLevel level : server.getAllLevels()) {
      if (RESTORED_SERVER_DIMENSIONS.add(level.dimension())) {
        restoreSavedEndpoints(level);
      }
    }
    PortalDebugLog.info("restore all levels end knownEndpoints={} saved={}", countServerEndpoints(), countSavedEndpoints(server));
  }

  private static boolean isSavedEndpointStillValid(ServerLevel level, PortalEndpoint endpoint) {
    if (endpoint.entityBacked()) {
      return hasPortalEntity(level, endpoint) || isPortalEndpointAreaValid(level, endpoint);
    }

    if (hasPortalEntity(level, endpoint)) {
      return true;
    }

    for (BlockPos pos : endpoint.positions()) {
      if (level.isLoaded(pos) && !level.getBlockState(pos).is(PortalGunRegistries.PORTAL_BLOCK.get())) {
        return false;
      }
    }
    return true;
  }

  private static boolean hasPortalEntity(Level level, PortalEndpoint endpoint) {
    AABB searchBounds = PortalGeometry.endpointBounds(endpoint).inflate(1.0D);
    return !level.getEntitiesOfClass(PortalGunPortal.class, searchBounds,
        portal -> endpoint.portalKey().equals(portal.getPortalKey()) && endpoint.facing() == portal.getFacing()
            && endpoint.extension() == portal.getExtension()
            && endpoint.positions().equals(portal.getPortalPositions())).isEmpty();
  }

  private static boolean endpointMatchesPortal(PortalEndpoint endpoint, PortalGunPortal portal) {
    return endpoint.portalKey().equals(portal.getPortalKey())
        && endpoint.facing() == portal.getFacing()
        && endpoint.extension() == portal.getExtension()
        && endpoint.positions().equals(portal.getPortalPositions());
  }

  private static Map<ResourceKey<Level>, Map<String, PortalEndpoint>> endpoints(Level level) {
    return level.isClientSide() ? CLIENT_ENDPOINTS : SERVER_ENDPOINTS;
  }

  private static Map<ResourceKey<Level>, Map<String, MoonEndpoint>> moonEndpoints(Level level) {
    return level.isClientSide() ? CLIENT_MOON_ENDPOINTS : SERVER_MOON_ENDPOINTS;
  }

  private static Map<ResourceKey<Level>, Long2ObjectOpenHashMap<List<String>>> collisionIndexes(Level level) {
    return level.isClientSide() ? CLIENT_COLLISION_INDEX : SERVER_COLLISION_INDEX;
  }

  private static void rebuildCollisionIndex(Level level) {
    Map<ResourceKey<Level>, Long2ObjectOpenHashMap<List<String>>> indexes = collisionIndexes(level);
    Map<String, PortalEndpoint> byKey = endpoints(level).get(level.dimension());
    if (byKey == null || byKey.isEmpty()) {
      indexes.remove(level.dimension());
      return;
    }

    Long2ObjectOpenHashMap<List<String>> index = new Long2ObjectOpenHashMap<>();
    for (PortalEndpoint endpoint : byKey.values()) {
      indexCollisionEndpoint(index, endpoint);
    }
    if (index.isEmpty()) {
      indexes.remove(level.dimension());
    }
    else {
      indexes.put(level.dimension(), index);
    }
  }

  private static void indexCollisionEndpoint(Long2ObjectOpenHashMap<List<String>> index, PortalEndpoint endpoint) {
    if (endpoint.entityBacked()) {
      return;
    }

    AABB bounds = collisionRemovalBounds(endpoint, PORTAL_COLLISION_INDEX_DEPTH).inflate(PORTAL_COLLISION_INDEX_MARGIN);
    int minX = Mth.floor(bounds.minX) - 1;
    int minY = Mth.floor(bounds.minY) - 1;
    int minZ = Mth.floor(bounds.minZ) - 1;
    int maxX = Mth.floor(bounds.maxX) + 1;
    int maxY = Mth.floor(bounds.maxY) + 1;
    int maxZ = Mth.floor(bounds.maxZ) + 1;

    for (int x = minX; x <= maxX; x++) {
      for (int y = minY; y <= maxY; y++) {
        for (int z = minZ; z <= maxZ; z++) {
          index.computeIfAbsent(BlockPos.asLong(x, y, z), ignored -> new ArrayList<>(1)).add(endpoint.portalKey());
        }
      }
    }
  }

  private static List<String> collisionCandidatePortalKeys(Entity entity, BlockPos blockPos) {
    if (collisionRemovalDepth(entity) > PORTAL_COLLISION_INDEX_DEPTH) {
      return null;
    }

    Map<ResourceKey<Level>, Long2ObjectOpenHashMap<List<String>>> indexes = collisionIndexes(entity.level());
    Long2ObjectOpenHashMap<List<String>> index = indexes.get(entity.level().dimension());
    if (index == null) {
      rebuildCollisionIndex(entity.level());
      index = indexes.get(entity.level().dimension());
    }
    if (index == null) {
      return List.of();
    }

    List<String> portalKeys = index.get(blockPos.asLong());
    return portalKeys == null ? List.of() : portalKeys;
  }

  private static PortalEndpoint getEndpointInDimension(Map<ResourceKey<Level>, Map<String, PortalEndpoint>> endpoints, ResourceKey<Level> dimension,
      String portalKey) {
    Map<String, PortalEndpoint> byKey = endpoints.get(dimension);
    return byKey == null ? null : byKey.get(portalKey);
  }

  private static PortalEndpoint getEndpointAcrossDimensions(Level level, String portalKey) {
    Map<ResourceKey<Level>, Map<String, PortalEndpoint>> endpoints = endpoints(level);
    PortalEndpoint localEndpoint = getEndpointInDimension(endpoints, level.dimension(), portalKey);
    if (localEndpoint != null) {
      return localEndpoint;
    }

    for (Map<String, PortalEndpoint> byKey : endpoints.values()) {
      PortalEndpoint endpoint = byKey.get(portalKey);
      if (endpoint != null) {
        return endpoint;
      }
    }
    return null;
  }

  private static <T> void removeClientEndpoint(Map<ResourceKey<Level>, Map<String, T>> endpoints, String portalKey) {
    List<ResourceKey<Level>> emptyDimensions = new ArrayList<>();
    for (Map.Entry<ResourceKey<Level>, Map<String, T>> entry : endpoints.entrySet()) {
      entry.getValue().remove(portalKey);
      if (entry.getValue().isEmpty()) {
        emptyDimensions.add(entry.getKey());
      }
    }
    for (ResourceKey<Level> dimension : emptyDimensions) {
      endpoints.remove(dimension);
    }
  }

  private static MoonEndpoint removeMoonEndpoint(Level level, String portalKey) {
    Map<ResourceKey<Level>, Map<String, MoonEndpoint>> endpoints = moonEndpoints(level);
    Map<String, MoonEndpoint> byKey = endpoints.get(level.dimension());
    if (byKey == null) {
      return null;
    }

    MoonEndpoint removed = byKey.remove(portalKey);
    if (byKey.isEmpty()) {
      endpoints.remove(level.dimension());
    }
    return removed;
  }

  public static List<PortalEndpoint> getMoonVacuumPortals(Level level) {
    Map<String, MoonEndpoint> byKey = SERVER_MOON_ENDPOINTS.get(level.dimension());
    if (byKey == null || byKey.isEmpty()) {
      return List.of();
    }

    List<PortalEndpoint> portals = new ArrayList<>();
    for (MoonEndpoint moonEndpoint : byKey.values()) {
      PortalEndpoint physicalPair = getPairedEndpoint(level, moonEndpoint.portalKey());
      if (physicalPair != null) {
        portals.add(physicalPair);
      }
    }
    return portals;
  }

  private static boolean hasLinkedEndpointIn(Level level, Map<String, PortalEndpoint> byKey) {
    if (byKey == null || byKey.isEmpty()) {
      return false;
    }

    for (String portalKey : byKey.keySet()) {
      if (getPairedEndpoint(level, portalKey) != null) {
        return true;
      }
    }
    return false;
  }

  private static String pairedKey(String portalKey) {
    if (portalKey.endsWith(":a")) {
      return portalKey.substring(0, portalKey.length() - 2) + ":b";
    }
    if (portalKey.endsWith(":b")) {
      return portalKey.substring(0, portalKey.length() - 2) + ":a";
    }
    return portalKey;
  }

  private static List<BlockPos> getPortalPositions(PortalBlockEntity portal) {
    List<BlockPos> positions = new ArrayList<>();
    Direction widthDirection = portalWidthDirection(portal.getFacing(), portal.getExtension());
    BlockPos base = portal.getBlockPos()
        .relative(widthDirection.getOpposite(), portal.getWidthIndex())
        .relative(portal.getExtension().getOpposite(), portal.getHeightIndex());
    for (int heightIndex = 0; heightIndex < Math.max(1, portal.getPortalHeight()); heightIndex++) {
      for (int widthIndex = 0; widthIndex < Math.max(1, portal.getPortalWidth()); widthIndex++) {
        positions.add(base.relative(widthDirection, widthIndex).relative(portal.getExtension(), heightIndex));
      }
    }
    return positions;
  }

  private static boolean shouldTriggerPortal(Entity entity, PortalEndpoint endpoint) {
    return shouldTriggerPortal(entity, endpoint, true);
  }

  private static boolean shouldTriggerPortal(Entity entity, PortalEndpoint endpoint, boolean allowInsideFallback) {
    PortalBasis basis = PortalGeometry.basis(endpoint);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    AABB currentBox = entity.getBoundingBox();
    if (!isEntityFullyWithinPortalSpan(currentBox, endpoint, basis, portalFitMargin(entity))) {
      return false;
    }

    if (PortalTransform.crossesPortal(endpoint, entity, PORTAL_BOUND_MARGIN)) {
      return true;
    }
    if (shouldTriggerPlayerPortal(entity, endpoint, basis, center)) {
      return true;
    }
    if (allowInsideFallback && crossesPortalInside(entity, endpoint, basis, center)) {
      return true;
    }

    Vec3 previousPosition = new Vec3(entity.xo, entity.yo, entity.zo);
    Vec3 movement = entity.position().subtract(previousPosition);
    if (!overlapsPortalBounds(currentBox, endpoint, basis)) {
      return false;
    }

    AABB previousBox = currentBox.move(previousPosition.subtract(entity.position()));
    Projection previousPlane = projectAabb(previousBox, center, basis.normal());
    Projection currentPlane = projectAabb(currentBox, center, basis.normal());
    boolean crossedPlane = previousPlane.min() > PORTAL_PLANE_TRIGGER_EPSILON && currentPlane.min() <= PORTAL_PLANE_TRIGGER_EPSILON;
    boolean intersectsPlane = currentPlane.min() <= PORTAL_PLANE_TRIGGER_EPSILON && currentPlane.max() >= -PORTAL_PLANE_TRIGGER_EPSILON;
    boolean movedIntoPortal = movement.dot(basis.normal()) < -1.0E-5D || entity.getDeltaMovement().dot(basis.normal()) < -1.0E-5D;
    if (crossedPlane || intersectsPlane && movedIntoPortal) {
      return true;
    }

    return isPlayerAtWallHandoff(entity, endpoint, center, basis, previousPosition);
  }

  private static boolean shouldTriggerPlayerPortal(Entity entity, PortalEndpoint endpoint, PortalBasis basis, Vec3 center) {
    if (!(entity instanceof ServerPlayer) || !endpoint.facing().getAxis().isHorizontal()) {
      return false;
    }
    if (!isEntityMonitoredFor(entity, endpoint.portalKey())) {
      return false;
    }

    AABB currentBox = entity.getBoundingBox();
    if (!isEntityFullyWithinPortalSpan(currentBox, endpoint, basis)) {
      return false;
    }

    Vec3 previousPosition = new Vec3(entity.xo, entity.yo, entity.zo);
    double currentCoreDistance = entity.position().subtract(center).dot(basis.normal());
    double previousCoreDistance = previousPosition.subtract(center).dot(basis.normal());
    boolean movingIntoPortal = previousCoreDistance - currentCoreDistance > 1.0E-5D || entity.getDeltaMovement().dot(basis.normal()) < -1.0E-5D;
    if (!movingIntoPortal) {
      return false;
    }

    Projection currentPlane = projectAabb(currentBox, center, basis.normal());
    AABB previousBox = currentBox.move(previousPosition.subtract(entity.position()));
    Projection previousPlane = projectAabb(previousBox, center, basis.normal());
    boolean crossedPlane = previousPlane.min() > PLAYER_WALL_TELEPORT_OFFSET && currentPlane.min() <= PLAYER_WALL_TELEPORT_OFFSET;
    boolean atHandoffDepth = currentCoreDistance <= PLAYER_WALL_HANDOFF_DISTANCE && currentCoreDistance >= -PORTAL_BOUND_MARGIN
        && currentPlane.min() <= PORTAL_COLLISION_ENTER_DISTANCE;
    return crossedPlane || atHandoffDepth;
  }

  private static boolean isPlayerAtWallHandoff(Entity entity, PortalEndpoint endpoint, Vec3 center, PortalBasis basis, Vec3 previousPosition) {
    if (!(entity instanceof ServerPlayer) || !endpoint.facing().getAxis().isHorizontal()) {
      return false;
    }

    double currentCoreDistance = entity.position().subtract(center).dot(basis.normal());
    double previousCoreDistance = previousPosition.subtract(center).dot(basis.normal());
    boolean nearPortalPlane = currentCoreDistance >= -PORTAL_PLANE_TRIGGER_EPSILON && currentCoreDistance <= PLAYER_WALL_HANDOFF_DISTANCE;
    boolean movingIntoPortal = previousCoreDistance - currentCoreDistance > 1.0E-5D || entity.getDeltaMovement().dot(basis.normal()) < -1.0E-5D;
    return nearPortalPlane && movingIntoPortal;
  }

  private static boolean crossesPortalInside(Entity entity, PortalEndpoint endpoint, PortalBasis basis, Vec3 center) {
    Vec3 crossingPosition = portalCrossingPosition(entity);
    if (!isPointWithinPortalBounds(crossingPosition, endpoint, basis, PORTAL_BOUND_MARGIN)) {
      return false;
    }

    double offset = 0.0D;
    if (entity instanceof ServerPlayer && endpoint.facing().getAxis().isHorizontal()) {
      double coreDistance = Math.abs(entity.position().subtract(center).dot(basis.normal()));
      offset = Math.min(PLAYER_WALL_TELEPORT_OFFSET, coreDistance);
      if (!isEntityFullyWithinPortalSpan(entity.getBoundingBox(), endpoint, basis)) {
        return false;
      }
    }

    return !isPointInPortalScan(crossingPosition, center, basis.normal(), offset)
        && isPointInPortalInside(crossingPosition, center, basis.normal(), offset);
  }

  private static Vec3 portalCrossingPosition(Entity entity) {
    return new Vec3(entity.getX(), entity.getEyeY(), entity.getZ()).add(entity.getDeltaMovement());
  }

  private static boolean isPointInPortalScan(Vec3 point, Vec3 center, Vec3 normal, double offset) {
    double distance = point.subtract(center).dot(normal) - offset;
    return distance >= 0.0D && distance <= PORTAL_FRONT_SCAN_DISTANCE;
  }

  private static boolean isPointInPortalInside(Vec3 point, Vec3 center, Vec3 normal, double offset) {
    double distance = point.subtract(center).dot(normal) - offset;
    return distance <= 0.0D && distance >= -100.0D;
  }

  private static boolean overlapsPortalBounds(AABB box, PortalEndpoint endpoint, PortalBasis basis) {
    return overlapsPortalBounds(box, endpoint, basis, PORTAL_BOUND_MARGIN);
  }

  private static boolean overlapsPortalBounds(AABB box, PortalEndpoint endpoint, PortalBasis basis, double margin) {
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    PortalSpan span = PortalGeometry.span(endpoint, basis);
    Projection entityRight = projectAabb(box, center, basis.right());
    Projection entityUp = projectAabb(box, center, basis.up());
    return entityRight.max() >= span.minRight() - margin && entityRight.min() <= span.maxRight() + margin
        && entityUp.max() >= span.minUp() - margin && entityUp.min() <= span.maxUp() + margin;
  }

  private static boolean isPointWithinPortalBounds(Vec3 point, PortalEndpoint endpoint, PortalBasis basis, double margin) {
    PortalSpan span = PortalGeometry.span(endpoint, basis);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    double right = point.subtract(center).dot(basis.right());
    double up = point.subtract(center).dot(basis.up());
    return right >= span.minRight() - margin && right <= span.maxRight() + margin
        && up >= span.minUp() - margin && up <= span.maxUp() + margin;
  }

  private static Double portalSegmentIntersection(PortalEndpoint endpoint, Vec3 fromWorld, Vec3 toWorld, double margin) {
    PortalBasis basis = PortalGeometry.basis(endpoint);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    Vec3 from = PortalGeometry.localPosition(fromWorld, center, basis);
    Vec3 to = PortalGeometry.localPosition(toWorld, center, basis);

    if (from.z <= 0.0D || to.z > 0.0D) {
      return null;
    }

    double deltaZ = to.z - from.z;
    if (Math.abs(deltaZ) < 1.0E-7D) {
      return null;
    }

    double fraction = -from.z / deltaZ;
    if (fraction < 0.0D || fraction > 1.0D) {
      return null;
    }

    Vec3 hit = from.add(to.subtract(from).scale(fraction));
    PortalSpan span = PortalGeometry.span(endpoint, basis);
    if (hit.x < span.minRight() - margin || hit.x > span.maxRight() + margin
        || hit.y < span.minUp() - margin || hit.y > span.maxUp() + margin) {
      return null;
    }
    return fraction;
  }

  private static boolean isEntityFullyWithinPortalSpan(AABB box, PortalEndpoint endpoint, PortalBasis basis) {
    return isEntityFullyWithinPortalSpan(box, endpoint, basis, 0.0D);
  }

  private static boolean isEntityFullyWithinPortalSpan(AABB box, PortalEndpoint endpoint, PortalBasis basis, double margin) {
    PortalSpan span = PortalGeometry.span(endpoint, basis);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    Projection entityRight = projectAabb(box, center, basis.right());
    Projection entityUp = projectAabb(box, center, basis.up());
    return entityRight.min() >= span.minRight() - margin && entityRight.max() <= span.maxRight() + margin
        && entityUp.min() >= span.minUp() - margin && entityUp.max() <= span.maxUp() + margin;
  }

  private static double exitDistanceFromPlane(Entity entity, Direction facing) {
    Projection relative = projectAabb(entity.getBoundingBox(), entity.position(), PortalGeometry.directionVector(facing));
    return -relative.min() + 0.06D;
  }

  private static Projection projectAabb(AABB box, Vec3 origin, Vec3 axis) {
    double min = Double.POSITIVE_INFINITY;
    double max = Double.NEGATIVE_INFINITY;
    for (int xIndex = 0; xIndex < 2; xIndex++) {
      double x = xIndex == 0 ? box.minX : box.maxX;
      for (int yIndex = 0; yIndex < 2; yIndex++) {
        double y = yIndex == 0 ? box.minY : box.maxY;
        for (int zIndex = 0; zIndex < 2; zIndex++) {
          double z = zIndex == 0 ? box.minZ : box.maxZ;
          double value = new Vec3(x, y, z).subtract(origin).dot(axis);
          min = Math.min(min, value);
          max = Math.max(max, value);
        }
      }
    }
    return new Projection(min, max);
  }

  private static Direction portalWidthDirection(Direction facing, Direction extension) {
    if (facing == Direction.NORTH || facing == Direction.SOUTH) {
      return Direction.EAST;
    }
    if (facing == Direction.WEST || facing == Direction.EAST) {
      return Direction.SOUTH;
    }

    int x = facing.getStepY() * extension.getStepZ() - facing.getStepZ() * extension.getStepY();
    int y = facing.getStepZ() * extension.getStepX() - facing.getStepX() * extension.getStepZ();
    int z = facing.getStepX() * extension.getStepY() - facing.getStepY() * extension.getStepX();
    for (Direction direction : Direction.values()) {
      if (direction.getStepX() == x && direction.getStepY() == y && direction.getStepZ() == z) {
        return direction;
      }
    }
    return Direction.EAST;
  }

  private static boolean canTriggerPortal(Entity entity) {
    return !entity.isRemoved() && !entity.isPassenger() && !entity.isVehicle();
  }

  private static boolean canSuppressPortalCollision(Entity entity) {
    return canTriggerPortal(entity) && !(entity instanceof PortalProjectile);
  }

  private static boolean shouldSuppressBlockCollision(Entity entity, PortalEndpoint endpoint, AABB blockBounds, AABB collisionBox) {
    PortalBasis basis = PortalGeometry.basis(endpoint);
    double maxRemovalDepth = collisionRemovalDepth(entity);
    if (!blockBounds.intersects(collisionRemovalBounds(endpoint, maxRemovalDepth))) {
      return false;
    }
    return isCollisionBoxInPortalPassage(entity, endpoint, basis, collisionBox.inflate(0.02D), maxRemovalDepth);
  }

  private static boolean isEntityInPortalCollisionPassage(Entity entity, PortalEndpoint endpoint) {
    if (!canSuppressPortalCollision(entity)) {
      return false;
    }

    return isCollisionBoxInPortalPassage(entity, endpoint, PortalGeometry.basis(endpoint), entity.getBoundingBox().expandTowards(entity.getDeltaMovement()).inflate(0.02D), collisionRemovalDepth(entity));
  }

  private static boolean isCollisionBoxInPortalPassage(Entity entity, PortalEndpoint endpoint, PortalBasis basis, AABB collisionBox, double maxRemovalDepth) {
    if (!canSuppressPortalCollision(entity)) {
      return false;
    }

    if (!isEntityFullyWithinPortalSpan(entity.getBoundingBox(), endpoint, basis, portalFitMargin(entity))) {
      return false;
    }

    if (!overlapsPortalBounds(collisionBox, endpoint, basis, PORTAL_COLLISION_BOUND_MARGIN)) {
      return false;
    }

    Projection plane = projectAabb(collisionBox, PortalGeometry.planeCenter(endpoint), basis.normal());
    return plane.min() <= PORTAL_COLLISION_ENTER_DISTANCE && plane.max() >= -maxRemovalDepth;
  }

  private static double collisionRemovalDepth(Entity entity) {
    return Math.max(Math.max(entity.getBbWidth(), entity.getBbHeight()) + entity.getDeltaMovement().length(), 1.0D);
  }

  private static double portalFitMargin(Entity entity) {
    return PortalGrabManager.isActivelyGrabbedBlock(entity) ? PORTAL_GRABBED_BLOCK_FIT_MARGIN : PORTAL_ENTITY_FIT_MARGIN;
  }

  private static AABB collisionRemovalBounds(PortalEndpoint endpoint, double depth) {
    return portalFlatPlaneBounds(endpoint, 1.0E-4D)
        .expandTowards(PortalGeometry.directionVector(endpoint.facing()).scale(-depth))
        .inflate(1.0E-5D);
  }

  private static AABB portalFlatPlaneBounds(PortalEndpoint endpoint, double thickness) {
    AABB bounds = PortalGeometry.endpointBounds(endpoint);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    return switch (endpoint.facing().getAxis()) {
      case X -> new AABB(center.x - thickness, bounds.minY, bounds.minZ, center.x + thickness, bounds.maxY, bounds.maxZ);
      case Y -> new AABB(bounds.minX, center.y - thickness, bounds.minZ, bounds.maxX, center.y + thickness, bounds.maxZ);
      case Z -> new AABB(bounds.minX, bounds.minY, center.z - thickness, bounds.maxX, bounds.maxY, center.z + thickness);
    };
  }

  private static AABB portalFrontScanBounds(PortalEndpoint endpoint) {
    return portalFlatPlaneBounds(endpoint, 0.02D)
        .expandTowards(PortalGeometry.directionVector(endpoint.facing()).scale(PORTAL_FRONT_SCAN_DISTANCE))
        .inflate(0.05D);
  }

  private static List<Entity> getPortalScanEntities(Level level, AABB scanBounds, Entity extraEntity) {
    List<Entity> entities = new ArrayList<>(level.getEntities((Entity) null, scanBounds, PortalLinkManager::canSuppressPortalCollision));
    if (level instanceof ServerLevel serverLevel) {
      for (ServerPlayer player : serverLevel.players()) {
        if (canSuppressPortalCollision(player) && player.getBoundingBox().intersects(scanBounds) && !entities.contains(player)) {
          entities.add(player);
        }
      }
    }
    if (extraEntity != null && canSuppressPortalCollision(extraEntity) && extraEntity.getBoundingBox().intersects(scanBounds) && !entities.contains(extraEntity)) {
      entities.add(extraEntity);
    }
    return entities;
  }

  private static void monitorEntity(Entity entity, PortalEndpoint endpoint) {
    MONITORED_ENTITIES.computeIfAbsent(entity, ignored -> new HashMap<>()).put(endpoint.portalKey(), entity.tickCount + PORTAL_MONITOR_GRACE_TICKS);
  }

  private static boolean isEntityMonitoredFor(Entity entity, String portalKey) {
    Map<String, Integer> portals = MONITORED_ENTITIES.get(entity);
    if (portals == null) {
      return false;
    }

    portals.entrySet().removeIf(entry -> entry.getValue() < entity.tickCount);
    if (portals.isEmpty()) {
      MONITORED_ENTITIES.remove(entity);
      return false;
    }
    return portals.containsKey(portalKey);
  }

  private static String endpointSummary(Level level, PortalEndpoint endpoint) {
    if (endpoint == null) {
      return "null";
    }

    int loadedPositions = 0;
    if (level != null && endpoint.dimension().equals(level.dimension())) {
      for (BlockPos pos : endpoint.positions()) {
        if (level.isLoaded(pos)) {
          loadedPositions++;
        }
      }
    }

    return "dim=" + PortalDebugLog.dim(endpoint.dimension())
        + ",entity=" + endpoint.entityBacked()
        + ",facing=" + endpoint.facing()
        + ",extension=" + endpoint.extension()
        + ",positions=" + endpoint.positions().size()
        + ",loadedPositions=" + loadedPositions
        + ",first=" + (endpoint.positions().isEmpty() ? "none" : PortalDebugLog.pos(endpoint.positions().getFirst()))
        + ",center=" + formatVec(endpoint.center());
  }

  private static String formatVec(Vec3 vec) {
    return String.format(java.util.Locale.ROOT, "%.3f,%.3f,%.3f", vec.x, vec.y, vec.z);
  }

  private static int countServerEndpoints() {
    int count = 0;
    for (Map<String, PortalEndpoint> endpointsByKey : SERVER_ENDPOINTS.values()) {
      count += endpointsByKey.size();
    }
    return count;
  }

  private static int countSavedEndpoints(MinecraftServer server) {
    int count = 0;
    for (ServerLevel level : server.getAllLevels()) {
      count += PortalSavedData.get(level).portals().size();
    }
    return count;
  }

  private static int size(Iterable<?> values) {
    int count = 0;
    for (Object ignored : values) {
      count++;
    }
    return count;
  }

  public record PortalEndpoint(ResourceKey<Level> dimension, String portalKey, boolean typeA, int colour, Direction facing, Direction extension,
                               List<BlockPos> positions, Vec3 center, boolean entityBacked) {}

  public record PortalTeleportResult(Entity entity, PortalEndpoint source, PortalEndpoint destination) {}

  public record PortalCrossing(PortalEndpoint source, PortalEndpoint destination, Vec3 hitPosition, double fraction) {}

  public record MoonEndpoint(String portalKey, boolean typeA, int colour) {}

  private record Projection(double min, double max) {}

}
