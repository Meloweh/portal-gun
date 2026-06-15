package github.meloweh.portalgun.server;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.entity.PortalProjectile;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.world.PortalGunDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class PortalMoonManager {
  public static final double MOON_GRAVITY_MULTIPLIER = 0.165D;
  public static final double MOON_FALL_DISTANCE_MULTIPLIER = MOON_GRAVITY_MULTIPLIER * MOON_GRAVITY_MULTIPLIER;
  private static final int BLOCK_PULL_INTERVAL_TICKS = 5;
  private static final int MOON_FREEZE_TICKS_PER_TICK = 3;
  private static final int MOON_ENVIRONMENT_DAMAGE_INTERVAL_TICKS = 20;
  private static final int MAX_BLOCK_ATTEMPTS = 160;
  private static final int MAX_BLOCKS_PER_TICK = 3;
  private static final int REMOTE_PORTAL_REGIONS = 24;
  private static final int REMOTE_PORTAL_CANDIDATES_PER_REGION = 4;
  private static final int REMOTE_PORTAL_LOAD_TIMEOUT_TICKS = 200;
  private static final int MOON_RANDOM_RADIUS = 8192;
  private static final int EARTH_RANDOM_RADIUS = 4096;
  private static final double SUCTION_BASE_STRENGTH = 0.10D;
  private static final double SUCTION_DISTANCE_STRENGTH = 0.28D;
  private static final double REPULSION_BASE_STRENGTH = 0.16D;
  private static final double REPULSION_DISTANCE_STRENGTH = 0.50D;
  private static final TicketType<ChunkPos> REMOTE_PORTAL_TICKET =
      TicketType.create("portalgun_remote_portal", Comparator.comparingLong(ChunkPos::toLong));
  private static final Map<MinecraftServer, Map<String, PendingRemotePortal>> PENDING_REMOTE_PORTALS = new WeakHashMap<>();

  private PortalMoonManager() {}

  public static boolean createCelestialPortal(ServerLevel sourceLevel, Vec3 sourcePosition, String portalKey, boolean typeA, int colour, int width,
      int height) {
    ResourceKey<Level> targetDimension = sourceLevel.dimension().equals(PortalGunDimensions.MOON)
        ? Level.OVERWORLD
        : PortalGunDimensions.MOON;
    MinecraftServer server = sourceLevel.getServer();
    if (server.getLevel(targetDimension) == null) {
      return false;
    }

    Map<String, PendingRemotePortal> pendingByKey = PENDING_REMOTE_PORTALS.computeIfAbsent(server, ignored -> new HashMap<>());
    PendingRemotePortal previous = pendingByKey.remove(portalKey);
    if (previous != null) {
      previous.releaseTicket(server);
    }
    pendingByKey.put(portalKey, new PendingRemotePortal(
        sourceLevel.dimension(), targetDimension, sourcePosition, portalKey, typeA, colour,
        Math.max(1, width), Math.max(2, height), sourceLevel.getRandom().nextLong(), sourceLevel.getGameTime()
    ));
    PortalDebugLog.info("remote portal queued key={} sourceDim={} targetDim={} width={} height={}",
        portalKey, PortalDebugLog.dim(sourceLevel.dimension()), PortalDebugLog.dim(targetDimension), Math.max(1, width), Math.max(2, height));
    return true;
  }

  public static void tick(ServerLevel level) {
    tickPendingRemotePortals(level);

    if (level.dimension().equals(PortalGunDimensions.MOON)) {
      tickMoonEnvironment(level);
    }

    int range = PortalGunConfig.MOON_PORTAL_RANGE.get();
    if (!PortalGunConfig.MOON_PORTALS.get() || range <= 0) {
      return;
    }

    for (PortalLinkManager.PortalEndpoint portal : PortalLinkManager.getMoonVacuumPortals(level)) {
      applyLegacyVacuum(level, portal, range);
    }

    for (PortalLinkManager.PortalEndpoint portal : PortalLinkManager.getEndpoints(level)) {
      PortalLinkManager.PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(level, portal.portalKey());
      if (destination == null) {
        continue;
      }

      boolean sourceIsMoon = portal.dimension().equals(PortalGunDimensions.MOON);
      boolean destinationIsMoon = destination.dimension().equals(PortalGunDimensions.MOON);
      if (!sourceIsMoon && destinationIsMoon) {
        applyCelestialVacuum(level, portal, range, VacuumMode.SUCTION);
      }
      else if (sourceIsMoon && !destinationIsMoon) {
        applyCelestialVacuum(level, portal, range, VacuumMode.REPULSION);
      }
    }
  }

  public static void clear(MinecraftServer server) {
    Map<String, PendingRemotePortal> pending = PENDING_REMOTE_PORTALS.remove(server);
    if (pending != null) {
      for (PendingRemotePortal request : pending.values()) {
        request.releaseTicket(server);
      }
    }
  }

  private static void tickPendingRemotePortals(ServerLevel level) {
    Map<String, PendingRemotePortal> pending = PENDING_REMOTE_PORTALS.get(level.getServer());
    if (pending == null || pending.isEmpty()) {
      return;
    }

    for (PendingRemotePortal request : List.copyOf(pending.values())) {
      if (request.targetDimension.equals(level.dimension()) && request.tick(level)) {
        pending.remove(request.portalKey, request);
      }
    }
    if (pending.isEmpty()) {
      PENDING_REMOTE_PORTALS.remove(level.getServer());
    }
  }

  private static void tickMoonEnvironment(ServerLevel level) {
    for (Entity entity : level.getAllEntities()) {
      if (entity instanceof LivingEntity living) {
        tickMoonEnvironment(living);
      }
    }
  }

  private static void tickMoonEnvironment(LivingEntity living) {
    if (!shouldMoonEnvironmentAffect(living)) {
      return;
    }

    living.setTicksFrozen(Math.min(living.getTicksRequiredToFreeze(), living.getTicksFrozen() + MOON_FREEZE_TICKS_PER_TICK));
    if (living.tickCount % MOON_ENVIRONMENT_DAMAGE_INTERVAL_TICKS == 0 && living.isFullyFrozen()) {
      living.hurt(living.damageSources().freeze(), 1.0F);
    }
  }

  public static boolean shouldMoonEnvironmentAffect(LivingEntity living) {
    return living.level().dimension().equals(PortalGunDimensions.MOON)
        && living.isAlive()
        && !living.isRemoved()
        && !living.isSpectator()
        && (!(living instanceof Player player) || !player.getAbilities().invulnerable);
  }

  private static void applyLegacyVacuum(ServerLevel level, PortalLinkManager.PortalEndpoint portal, int range) {
    Vec3 center = PortalGeometry.planeCenter(portal);
    Vec3 normal = PortalGeometry.directionVector(portal.facing());
    Vec3 visibilityOrigin = center.add(normal.scale(0.75D));
    AABB pullArea = new AABB(
        center.x - range, center.y - range, center.z - range,
        center.x + range, center.y + range, center.z + range);

    AABB consumePlane = portalFlatPlaneBounds(portal, 0.02D).inflate(0.4D);
    for (Entity entity : level.getEntities((Entity) null, pullArea,
        entity -> !(entity instanceof ServerPlayer) && !(entity instanceof PortalProjectile) && !entity.isRemoved())) {
      applyLegacyVacuumToEntity(level, entity, center, visibilityOrigin, range, consumePlane);
    }
    for (ServerPlayer player : level.players()) {
      if (player.getBoundingBox().intersects(pullArea)) {
        applyLegacyVacuumToEntity(level, player, center, visibilityOrigin, range, consumePlane);
      }
    }

    if (level.getGameTime() % BLOCK_PULL_INTERVAL_TICKS == 0L) {
      pullBlocks(level, portal, center, visibilityOrigin, Math.min(range, 10), 0.25D);
    }
  }

  private static void applyCelestialVacuum(ServerLevel level, PortalLinkManager.PortalEndpoint portal, int range, VacuumMode mode) {
    Vec3 center = PortalGeometry.planeCenter(portal);
    Vec3 normal = PortalGeometry.directionVector(portal.facing()).normalize();
    Vec3 visibilityOrigin = center.add(normal.scale(0.75D));
    AABB forceArea = new AABB(
        center.x - range, center.y - range, center.z - range,
        center.x + range, center.y + range, center.z + range);

    for (Entity entity : level.getEntities((Entity) null, forceArea, entity -> !(entity instanceof ServerPlayer) && canApplyCelestialVacuum(entity))) {
      applyCelestialVacuumToEntity(level, entity, center, normal, visibilityOrigin, range, mode);
    }
    for (ServerPlayer player : level.players()) {
      if (player.getBoundingBox().intersects(forceArea)) {
        applyCelestialVacuumToEntity(level, player, center, normal, visibilityOrigin, range, mode);
      }
    }

    if (mode == VacuumMode.SUCTION && level.getGameTime() % BLOCK_PULL_INTERVAL_TICKS == 0L) {
      pullBlocks(level, portal, center, visibilityOrigin, Math.min(range, 10), 0.34D);
    }
  }

  private static boolean canApplyCelestialVacuum(Entity entity) {
    return !(entity instanceof PortalProjectile)
        && !(entity instanceof PortalGunPortal)
        && !entity.isRemoved()
        && !entity.isSpectator();
  }

  private static void applyLegacyVacuumToEntity(ServerLevel level, Entity entity, Vec3 center, Vec3 visibilityOrigin, int range, AABB consumePlane) {
    if (entity instanceof PortalProjectile || entity.isRemoved() || entity.isSpectator()) {
      return;
    }

    Vec3 entityCenter = entity.getBoundingBox().getCenter();
    if (!(entity instanceof ServerPlayer) && !canSee(level, visibilityOrigin, entityCenter, null)) {
      return;
    }
    if (entity.getBoundingBox().intersects(consumePlane)) {
      consume(entity);
      return;
    }

    double distance = Math.max(0.001D, entityCenter.distanceTo(center));
    Vec3 pull = center.subtract(entityCenter).normalize();
    double strength = 0.08D + (1.0D - Math.min(1.0D, distance / range)) * 0.22D;
    applyVacuumImpulse(entity, pull, strength);
  }

  private static boolean applyCelestialVacuumToEntity(ServerLevel level, Entity entity, Vec3 center, Vec3 normal, Vec3 visibilityOrigin, int range,
      VacuumMode mode) {
    if (!canApplyCelestialVacuum(entity)) {
      return false;
    }

    Vec3 entityCenter = entity.getBoundingBox().getCenter();
    if (!(entity instanceof ServerPlayer) && !canSee(level, visibilityOrigin, entityCenter, null)) {
      return false;
    }

    double distanceFactor = 1.0D - Math.min(1.0D, Math.max(0.0D, entityCenter.distanceTo(center)) / range);
    if (mode == VacuumMode.SUCTION) {
      Vec3 direction = center.subtract(entityCenter);
      if (direction.lengthSqr() < 1.0E-6D) {
        direction = normal;
      }
      applyVacuumImpulse(entity, direction.normalize(), SUCTION_BASE_STRENGTH + distanceFactor * SUCTION_DISTANCE_STRENGTH);
    }
    else {
      applyVacuumImpulse(entity, normal, REPULSION_BASE_STRENGTH + distanceFactor * REPULSION_DISTANCE_STRENGTH);
    }
    return true;
  }

  private static void applyVacuumImpulse(Entity entity, Vec3 direction, double strength) {
    entity.setDeltaMovement(entity.getDeltaMovement().add(direction.scale(strength)));
    entity.resetFallDistance();
    entity.hasImpulse = true;
    if (entity instanceof ServerPlayer) {
      entity.hurtMarked = true;
    }
  }

  private static void consume(Entity entity) {
    if (entity instanceof ServerPlayer player) {
      player.resetFallDistance();
      player.setDeltaMovement(0.0D, -1.0D, 0.0D);
      player.connection.teleport(player.getX(), -500.0D, player.getZ(), player.getYRot(), player.getXRot());
      return;
    }

    entity.discard();
  }

  private static void pullBlocks(ServerLevel level, PortalLinkManager.PortalEndpoint portal, Vec3 center, Vec3 visibilityOrigin, int range,
      double blockSpeed) {
    RandomSource random = level.getRandom();
    BlockPos origin = BlockPos.containing(center);
    int moved = 0;
    int attempts = Math.min(MAX_BLOCK_ATTEMPTS, (range * 2 + 1) * (range * 2 + 1) * (range * 2 + 1));
    for (int attempt = 0; attempt < attempts && moved < MAX_BLOCKS_PER_TICK; attempt++) {
      BlockPos pos = origin.offset(
          random.nextInt(range * 2 + 1) - range,
          random.nextInt(range * 2 + 1) - range,
          random.nextInt(range * 2 + 1) - range);
      BlockState state = level.getBlockState(pos);
      if (!canPullBlock(level, pos, state)) {
        continue;
      }

      Vec3 blockCenter = Vec3.atCenterOf(pos);
      if (blockCenter.distanceTo(center) > range || !canSee(level, visibilityOrigin, blockCenter, pos)) {
        continue;
      }

      FallingBlockEntity blockEntity = FallingBlockEntity.fall(level, pos, state);
      blockEntity.dropItem = false;
      blockEntity.time = 1;
      Vec3 pull = center.subtract(blockEntity.getBoundingBox().getCenter()).normalize().scale(blockSpeed);
      blockEntity.setDeltaMovement(pull);
      blockEntity.hasImpulse = true;
      moved++;
    }
  }

  private static boolean canPullBlock(ServerLevel level, BlockPos pos, BlockState state) {
    return !state.isAir()
        && !state.is(PortalGunRegistries.PORTAL_BLOCK.get())
        && !state.liquid()
        && !state.hasBlockEntity()
        && state.getDestroySpeed(level, pos) >= 0.0F
        && !state.getCollisionShape(level, pos).isEmpty();
  }

  private static boolean canSee(ServerLevel level, Vec3 start, Vec3 end, BlockPos allowedHit) {
    BlockHitResult result = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
    return result.getType() == HitResult.Type.MISS || allowedHit != null && result.getBlockPos().equals(allowedHit);
  }

  private static RemotePortalPlacement buildFloorPlacement(ServerLevel level, String portalKey, BlockPos supportOrigin, Direction extension,
      int width, int height) {
    Direction widthDirection = portalWidthDirection(Direction.UP, extension);
    List<BlockPos> positions = new ArrayList<>(width * height);
    for (int heightIndex = 0; heightIndex < height; heightIndex++) {
      for (int widthIndex = 0; widthIndex < width; widthIndex++) {
        BlockPos supportPos = supportOrigin.relative(widthDirection, widthIndex).relative(extension, heightIndex);
        if (!level.getBlockState(supportPos).isFaceSturdy(level, supportPos, Direction.UP)) {
          return null;
        }

        BlockPos portalPos = supportPos.above();
        if (!canReplaceWithPortal(level, portalPos)) {
          return null;
        }
        positions.add(portalPos);
      }
    }

    if (overlapsOtherPortal(level, portalKey, positions)) {
      return null;
    }
    return new RemotePortalPlacement(List.copyOf(positions), extension);
  }

  private static boolean canReplaceWithPortal(ServerLevel level, BlockPos pos) {
    BlockState state = level.getBlockState(pos);
    return state.isAir() || state.getCollisionShape(level, pos).isEmpty() || state.is(PortalGunRegistries.PORTAL_BLOCK.get());
  }

  private static boolean overlapsOtherPortal(ServerLevel level, String portalKey, List<BlockPos> positions) {
    AABB bounds = PortalGeometry.blockBounds(positions).inflate(0.05D);
    for (PortalGunPortal portal : level.getEntitiesOfClass(PortalGunPortal.class, bounds,
        portal -> !portal.isRemoved() && !portalKey.equals(portal.getPortalKey()))) {
      for (BlockPos pos : positions) {
        if (portal.getPortalPositions().contains(pos)) {
          return true;
        }
      }
    }
    return false;
  }

  private static Direction rotateHorizontal(Direction direction, int rotations) {
    Direction rotated = direction;
    for (int i = 0; i < rotations; i++) {
      rotated = rotated.getClockWise();
    }
    return rotated;
  }

  private static Direction portalWidthDirection(Direction face, Direction extension) {
    int x = face.getStepY() * extension.getStepZ() - face.getStepZ() * extension.getStepY();
    int y = face.getStepZ() * extension.getStepX() - face.getStepX() * extension.getStepZ();
    int z = face.getStepX() * extension.getStepY() - face.getStepY() * extension.getStepX();
    for (Direction direction : Direction.values()) {
      if (direction.getStepX() == x && direction.getStepY() == y && direction.getStepZ() == z) {
        return direction;
      }
    }
    return Direction.EAST;
  }

  private static AABB portalFlatPlaneBounds(PortalLinkManager.PortalEndpoint endpoint, double thickness) {
    AABB bounds = PortalGeometry.endpointBounds(endpoint).inflate(1.0E-5D);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    return switch (endpoint.facing().getAxis()) {
      case X -> new AABB(center.x - thickness, bounds.minY, bounds.minZ, center.x + thickness, bounds.maxY, bounds.maxZ);
      case Y -> new AABB(bounds.minX, center.y - thickness, bounds.minZ, bounds.maxX, center.y + thickness, bounds.maxZ);
      case Z -> new AABB(bounds.minX, bounds.minY, center.z - thickness, bounds.maxX, bounds.maxY, center.z + thickness);
    };
  }

  private record RemotePortalPlacement(List<BlockPos> positions, Direction extension) {}

  private static final class PendingRemotePortal {
    private final ResourceKey<Level> sourceDimension;
    private final ResourceKey<Level> targetDimension;
    private final Vec3 sourcePosition;
    private final String portalKey;
    private final boolean typeA;
    private final int colour;
    private final int width;
    private final int height;
    private final RandomSource random;
    private final long queuedGameTime;
    private ChunkPos ticketedChunk;
    private long ticketedAtGameTime;
    private int regionsTried;
    private int candidatesTriedInRegion;
    private RemotePortalPlacement placement;

    private PendingRemotePortal(ResourceKey<Level> sourceDimension, ResourceKey<Level> targetDimension, Vec3 sourcePosition, String portalKey,
        boolean typeA, int colour, int width, int height, long seed, long queuedGameTime) {
      this.sourceDimension = sourceDimension;
      this.targetDimension = targetDimension;
      this.sourcePosition = sourcePosition;
      this.portalKey = portalKey;
      this.typeA = typeA;
      this.colour = colour;
      this.width = width;
      this.height = height;
      this.random = RandomSource.create(seed);
      this.queuedGameTime = queuedGameTime;
    }

    private boolean tick(ServerLevel targetLevel) {
      if (placement != null) {
        if (!retainedPortalChunksLoaded(targetLevel, placement)) {
          return false;
        }
        place(targetLevel);
        releaseTicket(targetLevel.getServer());
        return true;
      }

      if (ticketedChunk == null) {
        if (regionsTried >= REMOTE_PORTAL_REGIONS) {
          fail(targetLevel.getServer());
          return true;
        }
        requestNextRegion(targetLevel);
        return false;
      }

      if (!candidateAreaLoaded(targetLevel, ticketedChunk, width, height)) {
        if (targetLevel.getGameTime() - ticketedAtGameTime > REMOTE_PORTAL_LOAD_TIMEOUT_TICKS) {
          releaseTicket(targetLevel.getServer());
        }
        return false;
      }

      placement = findPlacementInLoadedRegion(targetLevel);
      candidatesTriedInRegion++;
      if (placement != null) {
        return false;
      }
      if (candidatesTriedInRegion >= REMOTE_PORTAL_CANDIDATES_PER_REGION) {
        releaseTicket(targetLevel.getServer());
      }
      return false;
    }

    private void requestNextRegion(ServerLevel targetLevel) {
      BlockPos center = targetDimension.equals(PortalGunDimensions.MOON) ? BlockPos.ZERO : targetLevel.getSharedSpawnPos();
      int radius = targetDimension.equals(PortalGunDimensions.MOON) ? MOON_RANDOM_RADIUS : EARTH_RANDOM_RADIUS;
      int x = center.getX() + random.nextInt(radius * 2 + 1) - radius;
      int z = center.getZ() + random.nextInt(radius * 2 + 1) - radius;
      ticketedChunk = new ChunkPos(x >> 4, z >> 4);
      ticketedAtGameTime = targetLevel.getGameTime();
      regionsTried++;
      candidatesTriedInRegion = 0;
      targetLevel.getChunkSource().addRegionTicket(
          REMOTE_PORTAL_TICKET, ticketedChunk, ticketRadius(width, height), ticketedChunk
      );
    }

    private RemotePortalPlacement findPlacementInLoadedRegion(ServerLevel targetLevel) {
      int x = ticketedChunk.getMinBlockX() + random.nextInt(16);
      int z = ticketedChunk.getMinBlockZ() + random.nextInt(16);
      int y = targetLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
      if (y <= targetLevel.getMinBuildHeight() || y >= targetLevel.getMaxBuildHeight() - 2) {
        return null;
      }

      BlockPos supportOrigin = new BlockPos(x, y - 1, z);
      Direction firstExtension = Direction.Plane.HORIZONTAL.getRandomDirection(random);
      for (int rotation = 0; rotation < 4; rotation++) {
        Direction extension = rotateHorizontal(firstExtension, rotation);
        RemotePortalPlacement candidate = buildFloorPlacement(targetLevel, portalKey, supportOrigin, extension, width, height);
        if (candidate != null) {
          return candidate;
        }
      }
      return null;
    }

    private void place(ServerLevel targetLevel) {
      MinecraftServer server = targetLevel.getServer();
      ServerLevel sourceLevel = server.getLevel(sourceDimension);
      if (sourceLevel == null) {
        fail(server);
        return;
      }

      PortalLinkManager.removePlaceholderPortal(sourceLevel, portalKey);
      PortalGunPortal portal = PortalGunPortal.create(targetLevel, portalKey, typeA, colour, Direction.UP, placement.extension(),
          placement.positions(), width, height);
      targetLevel.addFreshEntity(portal);
      PortalLinkManager.registerFromEntity(targetLevel, portal);
      portal.refreshImmersiveLink();
      PortalLinkManager.refreshPairedPortalEntityLink(targetLevel, portalKey);
      PortalLinkManager.refreshPairedPortalEntityLink(sourceLevel, portalKey);
      playResultSound(sourceLevel, sourcePosition, true);
      targetLevel.playSound(null, BlockPos.containing(PortalGeometry.averageCenter(placement.positions())),
          typeA ? PortalGunRegistries.PORTAL_OPEN_BLUE.get() : PortalGunRegistries.PORTAL_OPEN_RED.get(),
          SoundSource.BLOCKS, 0.28F, randomPitch(targetLevel));
      PortalDebugLog.info("remote portal placed key={} sourceDim={} targetDim={} regions={} candidates={} elapsedTicks={}",
          portalKey, PortalDebugLog.dim(sourceDimension), PortalDebugLog.dim(targetDimension), regionsTried,
          (regionsTried - 1) * REMOTE_PORTAL_CANDIDATES_PER_REGION + candidatesTriedInRegion,
          targetLevel.getGameTime() - queuedGameTime);
    }

    private void fail(MinecraftServer server) {
      ServerLevel sourceLevel = server.getLevel(sourceDimension);
      if (sourceLevel != null) {
        playResultSound(sourceLevel, sourcePosition, false);
      }
      releaseTicket(server);
      PortalDebugLog.info("remote portal failed key={} sourceDim={} targetDim={} regions={} elapsedTicks={}",
          portalKey, PortalDebugLog.dim(sourceDimension), PortalDebugLog.dim(targetDimension), regionsTried,
          sourceLevel == null ? -1L : sourceLevel.getGameTime() - queuedGameTime);
    }

    private void releaseTicket(MinecraftServer server) {
      if (ticketedChunk == null) {
        return;
      }
      ServerLevel targetLevel = server.getLevel(targetDimension);
      if (targetLevel != null) {
        targetLevel.getChunkSource().removeRegionTicket(
            REMOTE_PORTAL_TICKET, ticketedChunk, ticketRadius(width, height), ticketedChunk
        );
      }
      ticketedChunk = null;
      candidatesTriedInRegion = 0;
    }

    private static int ticketRadius(int width, int height) {
      return Math.max(2, (Math.max(width, height) + 15) / 16 + 1);
    }

    private static boolean candidateAreaLoaded(ServerLevel level, ChunkPos center, int width, int height) {
      int extent = Math.max(width, height);
      int minChunkX = (center.getMinBlockX() - extent) >> 4;
      int maxChunkX = (center.getMaxBlockX() + extent) >> 4;
      int minChunkZ = (center.getMinBlockZ() - extent) >> 4;
      int maxChunkZ = (center.getMaxBlockZ() + extent) >> 4;
      for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
        for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
          if (level.getChunkSource().getChunkNow(chunkX, chunkZ) == null) {
            return false;
          }
        }
      }
      return true;
    }

    private static boolean retainedPortalChunksLoaded(ServerLevel level, RemotePortalPlacement placement) {
      Vec3 center = PortalGeometry.averageCenter(placement.positions());
      for (long chunk : PortalChunkLoader.retainedChunks(center)) {
        if (level.getChunkSource().getChunkNow(ChunkPos.getX(chunk), ChunkPos.getZ(chunk)) == null) {
          return false;
        }
      }
      return true;
    }

    private void playResultSound(ServerLevel level, Vec3 position, boolean success) {
      level.playSound(null, position.x, position.y, position.z,
          success
              ? (typeA ? PortalGunRegistries.PORTAL_OPEN_BLUE.get() : PortalGunRegistries.PORTAL_OPEN_RED.get())
              : PortalGunRegistries.PORTAL_INVALID_SURFACE.get(),
          SoundSource.BLOCKS, success ? 0.28F : 0.21F, randomPitch(level));
    }

    private float randomPitch(ServerLevel level) {
      return 1.0F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.1F;
    }
  }

  private enum VacuumMode {
    SUCTION,
    REPULSION
  }
}
