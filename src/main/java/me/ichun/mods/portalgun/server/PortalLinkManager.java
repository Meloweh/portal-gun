package me.ichun.mods.portalgun.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import me.ichun.mods.portalgun.entity.PortalGunPortal;
import me.ichun.mods.portalgun.entity.PortalProjectile;
import me.ichun.mods.portalgun.network.PortalAvailabilityPacket;
import me.ichun.mods.portalgun.network.PortalGunNetwork;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PortalLinkManager {
  private static final Map<ResourceKey<Level>, Map<String, PortalEndpoint>> SERVER_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, PortalEndpoint>> CLIENT_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, MoonEndpoint>> SERVER_MOON_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, MoonEndpoint>> CLIENT_MOON_ENDPOINTS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Map<String, UUID>> SERVER_PORTAL_ENTITY_IDS = new HashMap<>();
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

  private PortalLinkManager() {}

  public static void registerPlaceholderPortal(Level level, String portalKey, boolean typeA, int colour, Direction facing, Direction extension, List<BlockPos> positions) {
    if (portalKey == null || portalKey.isBlank() || portalKey.startsWith("unknown:") || positions.isEmpty()) {
      return;
    }

    PortalEndpoint endpoint = new PortalEndpoint(level.dimension(), portalKey, typeA, colour, facing, extension, List.copyOf(positions), averageCenter(positions));
    moonEndpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).remove(portalKey);
    PortalEndpoint previous = endpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(portalKey, endpoint);
    storePhysicalEndpoint(level, endpoint);
    if (!level.isClientSide() && !endpoint.equals(previous)) {
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, true));
    }
  }

  public static void registerFromBlockEntity(Level level, PortalBlockEntity portal) {
    registerPlaceholderPortal(level, portal.getPortalKey(), portal.isTypeA(), portal.getColour(), portal.getFacing(), portal.getExtension(), getPortalPositions(portal));
  }

  public static void registerFromEntity(Level level, PortalGunPortal portal) {
    PortalEndpoint endpoint = portal.asEndpoint();
    moonEndpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).remove(endpoint.portalKey());
    PortalEndpoint previous = endpoints(level).computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(endpoint.portalKey(), endpoint);
    storePhysicalEndpoint(level, endpoint);
    if (!level.isClientSide()) {
      SERVER_PORTAL_ENTITY_IDS.computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(endpoint.portalKey(), portal.getUUID());
      if (!endpoint.equals(previous)) {
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(endpoint.portalKey(), true));
      }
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
    PortalEndpoint endpoint = removeEndpoint(level, portalKey);
    MoonEndpoint moonEndpoint = removeMoonEndpoint(level, portalKey);
    boolean removedEntity = removePortalEntity(level, portalKey, endpoint);
    if (endpoint == null) {
      if (moonEndpoint != null && !level.isClientSide()) {
        removeStoredEndpoint(level, portalKey);
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, false));
      }
      return moonEndpoint != null || removedEntity;
    }

    return removePortalBlocks(level, endpoint) || removedEntity;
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
      AABB searchBounds = portalBounds(endpoint).inflate(8.0D);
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
    for (BlockPos pos : endpoint.positions()) {
      if (level.getBlockState(pos).is(PortalGunRegistries.PORTAL_BLOCK.get())) {
        level.removeBlock(pos, false);
        removed = true;
      }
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
      byKey.remove(portalKey);
      if (!level.isClientSide()) {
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
    if (endpoint != null && endpointMatchesPortal(endpoint, portal)) {
      byKey.remove(portal.getPortalKey());
      if (byKey.isEmpty()) {
        endpoints.remove(level.dimension());
      }
    }

    if (!level.isClientSide()) {
      Map<String, UUID> entityIds = SERVER_PORTAL_ENTITY_IDS.get(level.dimension());
      if (entityIds != null && portal.getUUID().equals(entityIds.get(portal.getPortalKey()))) {
        entityIds.remove(portal.getPortalKey());
        if (entityIds.isEmpty()) {
          SERVER_PORTAL_ENTITY_IDS.remove(level.dimension());
        }
      }
      removeStoredEndpoint(level, portal.getPortalKey());
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portal.getPortalKey(), false));
    }
  }

  public static void syncAvailabilityTo(ServerPlayer player) {
    restoreSavedEndpoints(player.serverLevel());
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
    SERVER_MOON_ENDPOINTS.clear();
    CLIENT_MOON_ENDPOINTS.clear();
    SERVER_PORTAL_ENTITY_IDS.clear();
    MONITORED_ENTITIES.clear();
    LAST_PORTAL_TICKS.clear();
  }

  public static void clearClient() {
    CLIENT_ENDPOINTS.clear();
    CLIENT_MOON_ENDPOINTS.clear();
  }

  public static boolean shouldSuppressBlockCollision(Entity entity, BlockPos blockPos, BlockState state, AABB collisionBox) {
    if (!canSuppressPortalCollision(entity) || state.is(PortalGunRegistries.PORTAL_BLOCK.get())) {
      return false;
    }

    Map<String, PortalEndpoint> byKey = endpoints(entity.level()).get(entity.level().dimension());
    if (!hasEndpointPair(byKey)) {
      if (entity.level() instanceof ServerLevel serverLevel) {
        restoreSavedEndpoints(serverLevel);
      }
      refreshPortalBlockEntities(entity.level(), collisionBox.inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
      refreshPortalEntities(entity.level(), collisionBox.inflate(PORTAL_ENDPOINT_REFRESH_DISTANCE));
      byKey = endpoints(entity.level()).get(entity.level().dimension());
    }
    if (!hasEndpointPair(byKey)) {
      return false;
    }

    AABB blockBounds = new AABB(blockPos);
    for (PortalEndpoint endpoint : byKey.values()) {
      if (getEndpoint(entity.level(), pairedKey(endpoint.portalKey())) == null) {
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
      if (getEndpoint(entity.level(), pairedKey(endpoint.portalKey())) != null && isEntityMonitoredFor(entity, endpoint.portalKey()) && isEntityInPortalCollisionPassage(entity, endpoint)) {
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

    refreshPortalEntitiesAroundPlayers(level);
    Map<String, PortalEndpoint> byKey = SERVER_ENDPOINTS.get(level.dimension());
    if (!hasEndpointPair(byKey)) {
      if (level instanceof ServerLevel serverLevel) {
        restoreSavedEndpoints(serverLevel);
      }
      refreshPortalBlockEntitiesAroundPlayers(level);
      refreshPortalEntitiesAroundPlayers(level);
      byKey = SERVER_ENDPOINTS.get(level.dimension());
    }
    if (!hasEndpointPair(byKey)) {
      return;
    }

    for (PortalEndpoint endpoint : List.copyOf(byKey.values())) {
      if (getEndpoint(level, pairedKey(endpoint.portalKey())) == null) {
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
    if (!hasEndpointPair(byKey)) {
      return;
    }

    for (PortalEndpoint endpoint : List.copyOf(byKey.values())) {
      if (getEndpoint(level, pairedKey(endpoint.portalKey())) == null) {
        continue;
      }

      AABB scanBounds = portalFrontScanBounds(endpoint);
      for (Entity entity : getPortalScanEntities(level, scanBounds, extraEntity)) {
        monitorEntity(entity, endpoint);
      }
    }
  }

  public static void handleEntityInside(Level level, BlockPos portalPos, Entity entity, String portalKey) {
    if (level.isClientSide() || entity.isPassenger() || entity.isVehicle() || entity.isRemoved() || entity.isOnPortalCooldown()) {
      return;
    }
    Integer lastPortalTick = LAST_PORTAL_TICKS.get(entity);
    if (lastPortalTick != null && entity.tickCount - lastPortalTick < TELEPORT_COOLDOWN_TICKS) {
      return;
    }
    entity.getPersistentData().remove(TAG_LAST_PORTAL_TICK);

    PortalEndpoint source = getEndpoint(level, portalKey);
    PortalEndpoint destination = getEndpoint(level, pairedKey(portalKey));
    if (source == null || destination == null) {
      return;
    }
    if (!shouldTriggerPortal(entity, source)) {
      return;
    }

    PortalTransform transform = PortalTransform.between(source, destination);
    Vec3 transformedOffset = transform.transformPlanarOffset(entity.position().subtract(transform.sourcePlaneCenter()));
    double exitDistance = exitDistanceFromPlane(entity, destination.facing());
    Vec3 target = transform.destinationPlaneCenter()
        .add(transformedOffset)
        .add(transform.destinationNormal().scale(exitDistance));

    Vec3 transformedMotion = transform.transformVector(entity.getDeltaMovement());
    if (transformedMotion.lengthSqr() < 0.0025D) {
      transformedMotion = directionVector(destination.facing()).scale(0.08D);
    }

    Vec3 transformedLook = transform.transformVector(entity.getLookAngle()).normalize();
    float newYaw = (float) (Mth.atan2(transformedLook.x, transformedLook.z) * Mth.RAD_TO_DEG);
    float newPitch = (float) (Mth.atan2(-transformedLook.y, transformedLook.horizontalDistance()) * Mth.RAD_TO_DEG);

    newPitch = Mth.clamp(newPitch, -90.0F, 90.0F);
    if (entity instanceof ServerPlayer player) {
      player.connection.teleport(target.x, target.y, target.z, newYaw, newPitch);
      player.setYHeadRot(newYaw);
    }
    else {
      entity.teleportTo(target.x, target.y, target.z);
      entity.setYRot(newYaw);
      entity.setXRot(newPitch);
    }
    entity.setDeltaMovement(transformedMotion);
    entity.resetFallDistance();
    entity.setPortalCooldown(TELEPORT_COOLDOWN_TICKS);
    LAST_PORTAL_TICKS.put(entity, entity.tickCount);
    entity.hasImpulse = true;
    monitorEntity(entity, destination);

    level.playSound(null, target.x, target.y, target.z, PortalGunRegistries.PORTAL_EXIT.get(), SoundSource.BLOCKS, 0.35F, 1.0F);
  }

  public static PortalEndpoint getEndpoint(Level level, String portalKey) {
    Map<String, PortalEndpoint> byKey = endpoints(level).get(level.dimension());
    return byKey == null ? null : byKey.get(portalKey);
  }

  public static PortalEndpoint getPairedEndpoint(Level level, String portalKey) {
    return getEndpoint(level, pairedKey(portalKey));
  }

  public static PortalCrossing findFirstPortalCrossing(Level level, Vec3 from, Vec3 to, String ignoredPortalKey) {
    Map<String, PortalEndpoint> byKey = endpoints(level).get(level.dimension());
    if (!hasEndpointPair(byKey)) {
      return null;
    }

    PortalCrossing nearest = null;
    double nearestFraction = Double.POSITIVE_INFINITY;
    for (PortalEndpoint source : byKey.values()) {
      if (source.portalKey().equals(ignoredPortalKey)) {
        continue;
      }

      PortalEndpoint destination = byKey.get(pairedKey(source.portalKey()));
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
    if (!level.isClientSide() && removed != null) {
      removeStoredEndpoint(level, portalKey);
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, false));
    }
    return removed;
  }

  private static void storePhysicalEndpoint(Level level, PortalEndpoint endpoint) {
    if (level instanceof ServerLevel serverLevel) {
      PortalSavedData.get(serverLevel).putPortal(endpoint);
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
    for (PortalEndpoint endpoint : savedData.portals()) {
      if (!endpoint.dimension().equals(level.dimension())) {
        continue;
      }
      if (!isSavedEndpointStillValid(level, endpoint)) {
        savedData.removePortal(endpoint.portalKey());
        physicalByKey.remove(endpoint.portalKey());
        continue;
      }
      PortalEndpoint previous = physicalByKey.putIfAbsent(endpoint.portalKey(), endpoint);
      if (previous == null) {
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(endpoint.portalKey(), true));
      }
    }

    Map<String, MoonEndpoint> moonByKey = SERVER_MOON_ENDPOINTS.computeIfAbsent(level.dimension(), ignored -> new HashMap<>());
    for (MoonEndpoint endpoint : savedData.moonPortals()) {
      MoonEndpoint previous = moonByKey.putIfAbsent(endpoint.portalKey(), endpoint);
      if (previous == null) {
        PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(endpoint.portalKey(), true));
      }
    }
  }

  private static boolean isSavedEndpointStillValid(ServerLevel level, PortalEndpoint endpoint) {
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

  private static boolean hasPortalEntity(ServerLevel level, PortalEndpoint endpoint) {
    AABB searchBounds = portalBounds(endpoint).inflate(1.0D);
    return !level.getEntitiesOfClass(PortalGunPortal.class, searchBounds,
        portal -> endpoint.portalKey().equals(portal.getPortalKey()) && endpoint.facing() == portal.getFacing()
            && endpoint.extension() == portal.getExtension()).isEmpty();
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
      PortalEndpoint physicalPair = getEndpoint(level, pairedKey(moonEndpoint.portalKey()));
      if (physicalPair != null) {
        portals.add(physicalPair);
      }
    }
    return portals;
  }

  private static boolean hasEndpointPair(Map<String, PortalEndpoint> byKey) {
    if (byKey == null || byKey.isEmpty()) {
      return false;
    }

    for (String portalKey : byKey.keySet()) {
      if (byKey.containsKey(pairedKey(portalKey))) {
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

  private static Vec3 averageCenter(List<BlockPos> positions) {
    double x = 0.0D;
    double y = 0.0D;
    double z = 0.0D;
    for (BlockPos pos : positions) {
      x += pos.getX() + 0.5D;
      y += pos.getY() + 0.5D;
      z += pos.getZ() + 0.5D;
    }
    double count = Math.max(1, positions.size());
    return new Vec3(x / count, y / count, z / count);
  }

  private static Vec3 directionVector(Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  private static Vec3 portalPlaneCenter(PortalEndpoint endpoint) {
    return endpoint.center().subtract(directionVector(endpoint.facing()).scale(0.5D));
  }

  private static boolean shouldTriggerPortal(Entity entity, PortalEndpoint endpoint) {
    PortalBasis basis = PortalBasis.from(endpoint);
    Vec3 center = portalPlaneCenter(endpoint);
    if (PortalTransform.crossesPortal(endpoint, entity, PORTAL_BOUND_MARGIN)) {
      return true;
    }
    if (shouldTriggerPlayerPortal(entity, endpoint, basis, center)) {
      return true;
    }
    if (crossesPortalInside(entity, endpoint, basis, center)) {
      return true;
    }

    Vec3 previousPosition = new Vec3(entity.xo, entity.yo, entity.zo);
    Vec3 movement = entity.position().subtract(previousPosition);
    AABB currentBox = entity.getBoundingBox();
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
    Vec3 center = portalPlaneCenter(endpoint);
    double minRight = Double.POSITIVE_INFINITY;
    double maxRight = Double.NEGATIVE_INFINITY;
    double minUp = Double.POSITIVE_INFINITY;
    double maxUp = Double.NEGATIVE_INFINITY;

    for (BlockPos pos : endpoint.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(endpoint.center());
      double blockRight = blockCenter.dot(basis.right());
      double blockUp = blockCenter.dot(basis.up());
      minRight = Math.min(minRight, blockRight - 0.5D);
      maxRight = Math.max(maxRight, blockRight + 0.5D);
      minUp = Math.min(minUp, blockUp - 0.5D);
      maxUp = Math.max(maxUp, blockUp + 0.5D);
    }

    if (endpoint.positions().isEmpty()) {
      minRight = -0.5D;
      maxRight = 0.5D;
      minUp = -0.5D;
      maxUp = 0.5D;
    }

    Projection entityRight = projectAabb(box, center, basis.right());
    Projection entityUp = projectAabb(box, center, basis.up());
    return entityRight.max() >= minRight - margin && entityRight.min() <= maxRight + margin
        && entityUp.max() >= minUp - margin && entityUp.min() <= maxUp + margin;
  }

  private static boolean isPointWithinPortalBounds(Vec3 point, PortalEndpoint endpoint, PortalBasis basis, double margin) {
    PortalSpan span = portalSpan(endpoint, basis);
    Vec3 center = portalPlaneCenter(endpoint);
    double right = point.subtract(center).dot(basis.right());
    double up = point.subtract(center).dot(basis.up());
    return right >= span.minRight() - margin && right <= span.maxRight() + margin
        && up >= span.minUp() - margin && up <= span.maxUp() + margin;
  }

  private static Double portalSegmentIntersection(PortalEndpoint endpoint, Vec3 fromWorld, Vec3 toWorld, double margin) {
    PortalBasis basis = PortalBasis.from(endpoint);
    Vec3 center = portalPlaneCenter(endpoint);
    Vec3 from = localPosition(fromWorld, center, basis);
    Vec3 to = localPosition(toWorld, center, basis);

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
    PortalSpan span = portalSpan(endpoint, basis);
    if (hit.x < span.minRight() - margin || hit.x > span.maxRight() + margin
        || hit.y < span.minUp() - margin || hit.y > span.maxUp() + margin) {
      return null;
    }
    return fraction;
  }

  private static Vec3 localPosition(Vec3 worldPosition, Vec3 center, PortalBasis basis) {
    Vec3 offset = worldPosition.subtract(center);
    return new Vec3(offset.dot(basis.right()), offset.dot(basis.up()), offset.dot(basis.normal()));
  }

  private static boolean isEntityFullyWithinPortalSpan(AABB box, PortalEndpoint endpoint, PortalBasis basis) {
    PortalSpan span = portalSpan(endpoint, basis);
    Vec3 center = portalPlaneCenter(endpoint);
    Projection entityRight = projectAabb(box, center, basis.right());
    Projection entityUp = projectAabb(box, center, basis.up());
    return entityRight.min() >= span.minRight() && entityRight.max() <= span.maxRight()
        && entityUp.min() >= span.minUp() && entityUp.max() <= span.maxUp();
  }

  private static PortalSpan portalSpan(PortalEndpoint endpoint, PortalBasis basis) {
    double minRight = Double.POSITIVE_INFINITY;
    double maxRight = Double.NEGATIVE_INFINITY;
    double minUp = Double.POSITIVE_INFINITY;
    double maxUp = Double.NEGATIVE_INFINITY;

    for (BlockPos pos : endpoint.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(endpoint.center());
      double blockRight = blockCenter.dot(basis.right());
      double blockUp = blockCenter.dot(basis.up());
      minRight = Math.min(minRight, blockRight - 0.5D);
      maxRight = Math.max(maxRight, blockRight + 0.5D);
      minUp = Math.min(minUp, blockUp - 0.5D);
      maxUp = Math.max(maxUp, blockUp + 0.5D);
    }

    if (endpoint.positions().isEmpty()) {
      minRight = -0.5D;
      maxRight = 0.5D;
      minUp = -0.5D;
      maxUp = 0.5D;
    }
    return new PortalSpan(minRight, maxRight, minUp, maxUp);
  }

  private static double exitDistanceFromPlane(Entity entity, Direction facing) {
    Projection relative = projectAabb(entity.getBoundingBox(), entity.position(), directionVector(facing));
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
    PortalBasis basis = PortalBasis.from(endpoint);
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

    return isCollisionBoxInPortalPassage(entity, endpoint, PortalBasis.from(endpoint), entity.getBoundingBox().expandTowards(entity.getDeltaMovement()).inflate(0.02D), collisionRemovalDepth(entity));
  }

  private static boolean isCollisionBoxInPortalPassage(Entity entity, PortalEndpoint endpoint, PortalBasis basis, AABB collisionBox, double maxRemovalDepth) {
    if (!canSuppressPortalCollision(entity)) {
      return false;
    }

    if (!overlapsPortalBounds(collisionBox, endpoint, basis, PORTAL_COLLISION_BOUND_MARGIN)) {
      return false;
    }

    Projection plane = projectAabb(collisionBox, portalPlaneCenter(endpoint), basis.normal());
    return plane.min() <= PORTAL_COLLISION_ENTER_DISTANCE && plane.max() >= -maxRemovalDepth;
  }

  private static double collisionRemovalDepth(Entity entity) {
    return Math.max(Math.max(entity.getBbWidth(), entity.getBbHeight()) + entity.getDeltaMovement().length(), 1.0D);
  }

  private static AABB collisionRemovalBounds(PortalEndpoint endpoint, double depth) {
    return portalFlatPlaneBounds(endpoint, 1.0E-4D)
        .expandTowards(directionVector(endpoint.facing()).scale(-depth))
        .inflate(1.0E-5D);
  }

  private static AABB portalFlatPlaneBounds(PortalEndpoint endpoint, double thickness) {
    AABB bounds = portalBounds(endpoint);
    Vec3 center = portalPlaneCenter(endpoint);
    return switch (endpoint.facing().getAxis()) {
      case X -> new AABB(center.x - thickness, bounds.minY, bounds.minZ, center.x + thickness, bounds.maxY, bounds.maxZ);
      case Y -> new AABB(bounds.minX, center.y - thickness, bounds.minZ, bounds.maxX, center.y + thickness, bounds.maxZ);
      case Z -> new AABB(bounds.minX, bounds.minY, center.z - thickness, bounds.maxX, bounds.maxY, center.z + thickness);
    };
  }

  private static AABB portalFrontScanBounds(PortalEndpoint endpoint) {
    return portalFlatPlaneBounds(endpoint, 0.02D)
        .expandTowards(directionVector(endpoint.facing()).scale(PORTAL_FRONT_SCAN_DISTANCE))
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

  private static AABB portalBounds(PortalEndpoint endpoint) {
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double minZ = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    double maxZ = Double.NEGATIVE_INFINITY;
    for (BlockPos pos : endpoint.positions()) {
      minX = Math.min(minX, pos.getX());
      minY = Math.min(minY, pos.getY());
      minZ = Math.min(minZ, pos.getZ());
      maxX = Math.max(maxX, pos.getX() + 1.0D);
      maxY = Math.max(maxY, pos.getY() + 1.0D);
      maxZ = Math.max(maxZ, pos.getZ() + 1.0D);
    }
    if (endpoint.positions().isEmpty()) {
      Vec3 center = endpoint.center();
      minX = center.x - 0.5D;
      minY = center.y - 0.5D;
      minZ = center.z - 0.5D;
      maxX = center.x + 0.5D;
      maxY = center.y + 0.5D;
      maxZ = center.z + 0.5D;
    }
    return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
  }

  public record PortalEndpoint(ResourceKey<Level> dimension, String portalKey, boolean typeA, int colour, Direction facing, Direction extension,
                               List<BlockPos> positions, Vec3 center) {}

  public record PortalCrossing(PortalEndpoint source, PortalEndpoint destination, Vec3 hitPosition, double fraction) {}

  public record MoonEndpoint(String portalKey, boolean typeA, int colour) {}

  private record Projection(double min, double max) {}

  private record PortalSpan(double minRight, double maxRight, double minUp, double maxUp) {}

  private record PortalBasis(Vec3 right, Vec3 up, Vec3 normal) {
    static PortalBasis from(PortalEndpoint endpoint) {
      Vec3 normal = directionVector(endpoint.facing()).normalize();
      Vec3 up = directionVector(endpoint.extension()).normalize();
      Vec3 right = up.cross(normal).normalize();
      if (right.lengthSqr() < 1.0E-6D) {
        right = normal.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
      }
      if (right.lengthSqr() < 1.0E-6D) {
        right = normal.cross(new Vec3(1.0D, 0.0D, 0.0D)).normalize();
      }
      up = normal.cross(right).normalize();
      return new PortalBasis(right, up, normal);
    }
  }
}
