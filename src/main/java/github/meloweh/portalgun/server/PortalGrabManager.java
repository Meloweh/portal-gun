package github.meloweh.portalgun.server;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.entity.PortalProjectile;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.network.PortalGrabStatusPacket;
import github.meloweh.portalgun.network.PortalGunNetwork;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalLinkManager.PortalCrossing;
import github.meloweh.portalgun.server.PortalLinkManager.PortalTeleportResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PortalGrabManager {
  private static final Map<UUID, GrabState> ACTIVE_GRABS = new HashMap<>();
  private static final String TAG_PORTAL_GUN_FALLING_BLOCK = "portalgunGrabbedBlock";
  private static final double TRACE_DISTANCE = 5.0D;
  private static final double BASE_GRAB_DISTANCE = 3.15D;
  private static final double MAX_GRAB_DISTANCE = 6.0D;
  private static final double GRIP_BREAK_DISTANCE = 3.0D;
  private static final double BLOCK_GRAB_MOVE_FACTOR = 1.0D;
  private static final double ENTITY_GRAB_MOVE_FACTOR = 0.95D;
  private static final double BLOCK_RELEASE_FOCUS_MOTION_THRESHOLD = 0.075D;
  private static final double COLLISION_EPSILON = 1.0E-6D;
  private static final double RELEASE_SNAP_CONTACT_EPSILON = 0.025D;
  private static final double PORTAL_EXIT_TRACE_NUDGE = 0.05D;
  private static final double PORTAL_ENTRY_GRAB_NUDGE = 0.12D;
  private static final double PORTAL_GRAB_TRACE_MARGIN = 0.35D;
  private static final double PORTAL_EXIT_IGNORE_DISTANCE = 2.75D;
  private static final double PORTAL_CONTACT_MARGIN = 0.15D;
  private static final int MAX_PORTAL_TRACE_DEPTH = 5;
  private static final int PORTAL_GRAB_HANDOFF_GRACE_TICKS = 8;
  private static final int PORTAL_CONTACT_GRIP_GRACE_TICKS = 20;

  private PortalGrabManager() {}

  public static boolean toggleGrab(ServerPlayer player, ItemStack stack) {
    GrabState activeGrab = ACTIVE_GRABS.remove(player.getUUID());
    if (activeGrab != null) {
      releaseGrab(activeGrab, true);
      return true;
    }

    PortalGunItem.ensureTags(stack, player);
    int strength = PortalGunItem.getGrabStrength(stack);
    GrabTarget target = findGrabTarget(player, strength);
    if (target == null) {
      return false;
    }

    double distance = BASE_GRAB_DISTANCE;
    double width = target.entity().getBbWidth();
    if (width > 2.0D) {
      distance = Mth.clamp(BASE_GRAB_DISTANCE + width - 2.0D, BASE_GRAB_DISTANCE, MAX_GRAB_DISTANCE);
    }

    stopExistingGrabFor(target.entity());
    GrabState grab = new GrabState(player, target.entity(), target.blockEntity(), distance);
    ACTIVE_GRABS.put(player.getUUID(), grab);
    target.entity().setNoGravity(true);
    target.entity().noPhysics = target.blockEntity();
    target.entity().setDeltaMovement(Vec3.ZERO);
    markTargetChanged(target.entity());
    if (target.blockEntity()) {
      target.entity().setYRot(player.getYRot());
      target.entity().yRotO = target.entity().getYRot();
    }
    PortalGunNetwork.sendToTrackingAndSelf(player, new PortalGrabStatusPacket(player.getId(), target.entity().getId(), (float) distance, target.blockEntity(), true));
    play(player, PortalGunRegistries.OBJECT_USE_START.get());
    return true;
  }

  public static void tick(ServerLevel level) {
    Iterator<Map.Entry<UUID, GrabState>> iterator = ACTIVE_GRABS.entrySet().iterator();
    while (iterator.hasNext()) {
      GrabState grab = iterator.next().getValue();
      if (grab.player().level() != level) {
        continue;
      }

      if (shouldStop(grab)) {
        releaseGrab(grab, false);
        iterator.remove();
        continue;
      }

      if (!updateGrab(grab)) {
        releaseGrab(grab, false);
        iterator.remove();
      }
    }
  }

  public static void clear() {
    ACTIVE_GRABS.clear();
  }

  public static boolean isActivelyGrabbedBlock(Entity entity) {
    if (!(entity instanceof FallingBlockEntity)) {
      return false;
    }
    for (GrabState grab : ACTIVE_GRABS.values()) {
      if (grab.blockEntity() && grab.target() == entity) {
        return true;
      }
    }
    return false;
  }

  public static boolean hasActiveGrab(ServerPlayer player) {
    return ACTIVE_GRABS.containsKey(player.getUUID());
  }

  public static boolean isPortalGunFallingBlock(FallingBlockEntity block) {
    return block.getPersistentData().getBoolean(TAG_PORTAL_GUN_FALLING_BLOCK);
  }

  public static boolean tryLandPortalGunFallingBlock(FallingBlockEntity block) {
    if (block.level().isClientSide() || !isPortalGunFallingBlock(block)) {
      return false;
    }

    Optional<BlockPos> snapPosition = findReleasedBlockSnapPosition(block);
    if (snapPosition.isPresent() && block.level().setBlock(snapPosition.get(), block.getBlockState(), 3)) {
      block.discard();
      return true;
    }
    return false;
  }

  private static GrabTarget findGrabTarget(ServerPlayer player, int strength) {
    if (PortalGunConfig.ENTITY_GRAB_WEIGHT_BASE.get() <= 0) {
      return null;
    }

    PortalTrace trace = tracePortalAware(player, TRACE_DISTANCE, true, null);
    for (TraceSegment segment : trace.segments()) {
      Entity entity = findEntityTarget(segment.level(), player, segment.start(), segment.end(), strength);
      if (entity != null) {
        return new GrabTarget(entity, false);
      }
    }

    if (trace.blockHit() == null || !(trace.blockLevel() instanceof ServerLevel blockLevel) || strength <= 1) {
      return null;
    }

    FallingBlockEntity blockEntity = createGrabbedBlock(blockLevel, trace.blockHit().getBlockPos(), strength);
    return blockEntity == null ? null : new GrabTarget(blockEntity, true);
  }

  private static PortalTrace tracePortalAware(ServerPlayer player, double distance, boolean stopAtBlocks, String ignoredPortalKey) {
    Level level = player.level();
    Vec3 start = player.getEyePosition();
    Vec3 direction = player.getLookAngle().normalize();
    double remainingDistance = distance;
    List<TraceSegment> segments = new ArrayList<>();
    String locallyIgnoredPortalKey = ignoredPortalKey;
    PortalCrossing firstCrossing = null;
    Level firstCrossingLevel = null;

    for (int depth = 0; depth <= MAX_PORTAL_TRACE_DEPTH && remainingDistance > 1.0E-4D; depth++) {
      Vec3 end = start.add(direction.scale(remainingDistance));
      BlockHitResult blockHit = stopAtBlocks
          ? level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
          : null;
      Vec3 blockedEnd = blockHit != null && blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getLocation() : end;
      PortalCrossing portalCrossing = PortalLinkManager.findFirstPortalCrossing(level, start, blockedEnd, locallyIgnoredPortalKey);
      locallyIgnoredPortalKey = null;
      if (portalCrossing != null) {
        if (firstCrossing == null) {
          firstCrossing = portalCrossing;
          firstCrossingLevel = level;
        }
        segments.add(new TraceSegment(level, start, portalCrossing.hitPosition()));
        double consumedDistance = start.distanceTo(portalCrossing.hitPosition());
        remainingDistance -= consumedDistance;

        PortalTransform transform = PortalTransform.between(portalCrossing.source(), portalCrossing.destination());
        Vec3 transformedDirection = transform.transformVector(direction);
        if (transformedDirection.lengthSqr() < 1.0E-7D) {
          return new PortalTrace(segments, null, null, level, portalCrossing.hitPosition(), firstCrossing, firstCrossingLevel);
        }

        Level destinationLevel = destinationLevel(level, portalCrossing.destination());
        if (destinationLevel == null) {
          return new PortalTrace(segments, null, null, level, portalCrossing.hitPosition(), firstCrossing, firstCrossingLevel);
        }

        direction = transformedDirection.normalize();
        level = destinationLevel;
        start = transform.transformPoint(portalCrossing.hitPosition()).add(direction.scale(PORTAL_EXIT_TRACE_NUDGE));
        locallyIgnoredPortalKey = portalCrossing.destination().portalKey();
        remainingDistance = Math.max(0.0D, remainingDistance - PORTAL_EXIT_TRACE_NUDGE);
        continue;
      }

      segments.add(new TraceSegment(level, start, blockedEnd));
      if (blockHit != null && blockHit.getType() == HitResult.Type.BLOCK) {
        return new PortalTrace(segments, blockHit, level, level, blockHit.getLocation(), firstCrossing, firstCrossingLevel);
      }
      return new PortalTrace(segments, null, null, level, end, firstCrossing, firstCrossingLevel);
    }

    return new PortalTrace(segments, null, null, level, start, firstCrossing, firstCrossingLevel);
  }

  private static Level destinationLevel(Level level, PortalLinkManager.PortalEndpoint destination) {
    if (destination.dimension().equals(level.dimension())) {
      return level;
    }
    if (level instanceof ServerLevel serverLevel) {
      return serverLevel.getServer().getLevel(destination.dimension());
    }
    return null;
  }

  private static Entity findEntityTarget(Level level, ServerPlayer player, Vec3 start, Vec3 end, int strength) {
    Entity nearest = null;
    double nearestDistance = start.distanceToSqr(end);
    AABB searchBounds = new AABB(start, end).inflate(1.0D);
    for (Entity candidate : level.getEntities(player, searchBounds, entity -> canGrabEntity(entity, strength))) {
      AABB pickBox = candidate.getBoundingBox().inflate(candidate.getPickRadius() + 0.35D);
      Optional<Vec3> clip = pickBox.clip(start, end);
      if (pickBox.contains(start)) {
        return candidate;
      }
      if (clip.isEmpty()) {
        continue;
      }

      double distance = start.distanceToSqr(clip.get());
      if (distance < nearestDistance) {
        nearest = candidate;
        nearestDistance = distance;
      }
    }
    return nearest;
  }

  private static boolean canGrabEntity(Entity entity, int strength) {
    if (!entity.isAlive() || !entity.isPickable() || entity instanceof PortalProjectile || entity.isPassenger() || entity.isVehicle()) {
      return false;
    }

    double configuredWeightScale = PortalGunConfig.ENTITY_GRAB_WEIGHT_BASE.get() / 100.0D;
    if (configuredWeightScale <= 0.0D) {
      return false;
    }

    double volumeScale = Math.cbrt(entity.getBbHeight() * entity.getBbWidth() * entity.getBbWidth());
    double maxScale = switch (Mth.clamp(strength, 1, 4)) {
      case 1 -> 1.0D;
      case 2 -> 1.5D;
      case 3 -> 2.25D;
      default -> 3.0D;
    };
    return volumeScale < maxScale * configuredWeightScale;
  }

  private static FallingBlockEntity createGrabbedBlock(ServerLevel level, BlockPos pos, int strength) {
    BlockState state = level.getBlockState(pos);
    if (state.isAir() || state.is(PortalGunRegistries.PORTAL_BLOCK.get()) || state.liquid() || state.getDestroySpeed(level, pos) < 0.0F) {
      return null;
    }
    if (state.hasBlockEntity() || state.getCollisionShape(level, pos).isEmpty()) {
      return null;
    }

    FallingBlockEntity blockEntity = FallingBlockEntity.fall(level, pos, state);
    blockEntity.dropItem = false;
    blockEntity.time = 1;
    blockEntity.setNoGravity(true);
    blockEntity.setDeltaMovement(Vec3.ZERO);
    blockEntity.hasImpulse = true;
    markPortalGunFallingBlock(blockEntity);
    return blockEntity;
  }

  private static void stopExistingGrabFor(Entity target) {
    Iterator<Map.Entry<UUID, GrabState>> iterator = ACTIVE_GRABS.entrySet().iterator();
    while (iterator.hasNext()) {
      GrabState grab = iterator.next().getValue();
      if (grab.target() == target) {
        releaseGrab(grab, false);
        iterator.remove();
      }
    }
  }

  private static boolean shouldStop(GrabState grab) {
    ServerPlayer player = grab.player();
    Entity target = grab.target();
    return player.isRemoved()
        || !player.isAlive()
        || target.isRemoved()
        || !target.isAlive()
        || !PortalGunItem.isPortalGun(getHeldPortalGun(player));
  }

  private static boolean updateGrab(GrabState grab) {
    Entity target = grab.target();
    grab.updatePortalExitProtection(target);
    grab.refreshPortalContactGripGrace(target);
    grab.refreshPlayerPortalContactGripGrace(target);
    grab.refreshPortalSeparation(target);
    GrabFocus focus = getGrabFocus(grab.player(), grab.distance(), grab.ignoredPortalKey(), target);
    if (grab.suppressesDirectGrabFocus(focus)) {
      holdPortalSeparatedGrab(grab, target);
      return true;
    }
    if (target.level() != focus.level()) {
      if (!grab.keepDuringPortalHandoff()) {
        return false;
      }
      target.setNoGravity(true);
      target.noPhysics = grab.blockEntity();
      target.setDeltaMovement(Vec3.ZERO);
      target.resetFallDistance();
      markTargetChanged(target);
      if (target instanceof FallingBlockEntity fallingBlock) {
        fallingBlock.dropItem = false;
        fallingBlock.time = 1;
      }
      return true;
    }

    Vec3 focusPosition = focus.position();
    Vec3 focusMotion = grab.lastFocus() == null ? Vec3.ZERO : focusPosition.subtract(grab.lastFocus());
    grab.setLastFocus(focusPosition);
    grab.setLastFocusMotion(focusMotion);

    Vec3 requestedMotion = motionToFocus(target, focusPosition);
    double moveFactor = grab.blockEntity() ? BLOCK_GRAB_MOVE_FACTOR : ENTITY_GRAB_MOVE_FACTOR;
    Vec3 immediateMove = requestedMotion.scale(moveFactor);
    if (grab.blockEntity()) {
      target.noPhysics = true;
      immediateMove = collideGrabbedBlock(target, immediateMove);
    }
    target.move(MoverType.SELF, immediateMove);

    Vec3 residualMotion = motionToFocus(target, focusPosition);
    grab.setLastGrabMotion(grab.blockEntity() ? immediateMove : residualMotion);
    target.setDeltaMovement(grab.blockEntity() ? Vec3.ZERO : residualMotion);
    target.resetFallDistance();
    target.setOnGround(false);
    markTargetChanged(target);
    if (target instanceof FallingBlockEntity fallingBlock) {
      fallingBlock.time = 1;
      fallingBlock.setNoGravity(true);
      fallingBlock.setYRot(grab.player().getYRot());
      fallingBlock.yRotO = fallingBlock.getYRot();
    }
    PortalTeleportResult teleportResult = grab.blockEntity()
        ? PortalLinkManager.teleportGrabbedEntityThroughLinkedPortal(target, grab.ignoredPortalKey())
        : null;
    if (teleportResult != null) {
      Entity teleportedTarget = teleportResult.entity();
      teleportedTarget.setNoGravity(true);
      teleportedTarget.noPhysics = true;
      teleportedTarget.setDeltaMovement(Vec3.ZERO);
      teleportedTarget.resetFallDistance();
      if (teleportedTarget instanceof FallingBlockEntity fallingBlock) {
        fallingBlock.dropItem = false;
        fallingBlock.time = 1;
        fallingBlock.setYRot(grab.player().getYRot());
        fallingBlock.yRotO = fallingBlock.getYRot();
        markPortalGunFallingBlock(fallingBlock);
      }
      grab.setTarget(teleportedTarget);
      grab.startPortalHandoff(teleportResult.destination().portalKey());
      grab.finishOrStartPortalSeparation(teleportResult.source().portalKey(), teleportResult.destination().portalKey());
      grab.setLastFocus(null);
      syncGrabbedTargetHandoff(grab.player(), teleportedTarget);
      return true;
    }
    if (grab.isInPortalHandoffGrace()) {
      grab.clearPortalHandoff();
      return true;
    }
    grab.clearPortalHandoff();
    if (grab.keepGripDuringPortalContact()) {
      return true;
    }
    return target.getBoundingBox().getCenter().distanceTo(focusPosition) <= GRIP_BREAK_DISTANCE;
  }

  private static void holdPortalSeparatedGrab(GrabState grab, Entity target) {
    target.setNoGravity(true);
    target.noPhysics = grab.blockEntity();
    target.setDeltaMovement(Vec3.ZERO);
    target.resetFallDistance();
    target.setOnGround(false);
    markTargetChanged(target);
    if (target instanceof FallingBlockEntity fallingBlock) {
      fallingBlock.dropItem = false;
      fallingBlock.time = 1;
      fallingBlock.setYRot(grab.player().getYRot());
      fallingBlock.yRotO = fallingBlock.getYRot();
      markPortalGunFallingBlock(fallingBlock);
    }
    grab.setLastFocus(null);
    grab.setLastFocusMotion(Vec3.ZERO);
    grab.setLastGrabMotion(Vec3.ZERO);
  }

  private static GrabFocus getGrabFocus(ServerPlayer player, double distance) {
    return getGrabFocus(player, distance, null, null);
  }

  private static GrabFocus getGrabFocus(ServerPlayer player, double distance, String ignoredPortalKey, Entity target) {
    double traceDistance = target == null ? distance : distance + portalGrabTraceExtension(target);
    PortalTrace trace = tracePortalAware(player, traceDistance, false, ignoredPortalKey);
    if (trace.firstCrossing() == null) {
      Vec3 baseFocus = player.getEyePosition().add(player.getLookAngle().normalize().scale(distance));
      return new GrabFocus(player.level(), baseFocus);
    }
    if (target != null && shouldUseEntryPortalFocus(target, trace, ignoredPortalKey)) {
      PortalCrossing crossing = trace.firstCrossing();
      Vec3 entryFocus = crossing.hitPosition()
          .subtract(PortalGeometry.directionVector(crossing.source().facing()).scale(PORTAL_ENTRY_GRAB_NUDGE));
      return new GrabFocus(trace.firstCrossingLevel(), entryFocus);
    }
    return new GrabFocus(trace.endLevel(), trace.end(), true);
  }

  private static double portalGrabTraceExtension(Entity target) {
    if (!(target instanceof FallingBlockEntity)) {
      return 0.0D;
    }
    return Math.max(target.getBbWidth(), target.getBbHeight()) * 0.5D + PORTAL_GRAB_TRACE_MARGIN;
  }

  private static boolean shouldUseEntryPortalFocus(Entity target, PortalTrace trace, String ignoredPortalKey) {
    PortalCrossing crossing = trace.firstCrossing();
    Level crossingLevel = trace.firstCrossingLevel();
    if (crossing == null || crossingLevel == null || ignoredPortalKey != null || target.level() != crossingLevel) {
      return false;
    }
    if (!crossing.source().dimension().equals(target.level().dimension())) {
      return false;
    }
    if (!crossing.destination().dimension().equals(target.level().dimension())) {
      return true;
    }

    Vec3 targetCenter = target.getBoundingBox().getCenter();
    double sourceDistance = targetCenter.distanceToSqr(PortalGeometry.planeCenter(crossing.source()));
    double destinationDistance = targetCenter.distanceToSqr(PortalGeometry.planeCenter(crossing.destination()));
    return sourceDistance <= destinationDistance + 0.25D;
  }

  private static Vec3 motionToFocus(Entity target, Vec3 focus) {
    return focus.subtract(target.getBoundingBox().getCenter());
  }

  private static Vec3 collideGrabbedBlock(Entity target, Vec3 motion) {
    if (motion.lengthSqr() <= COLLISION_EPSILON) {
      return Vec3.ZERO;
    }

    List<VoxelShape> entityCollisions = List.of();
    Vec3 collidedMotion = Entity.collideBoundingBox(target, motion, target.getBoundingBox(), target.level(), entityCollisions);
    if (collidedMotion.lengthSqr() <= COLLISION_EPSILON || isBlockCollisionFree(target, collidedMotion)) {
      return collidedMotion;
    }

    double low = 0.0D;
    double high = 1.0D;
    for (int i = 0; i < 8; i++) {
      double mid = (low + high) * 0.5D;
      Vec3 testMotion = motion.scale(mid);
      if (isBlockCollisionFree(target, testMotion)) {
        low = mid;
      }
      else {
        high = mid;
      }
    }
    return motion.scale(low);
  }

  private static boolean isBlockCollisionFree(Entity target, Vec3 motion) {
    return target.level().noBlockCollision(target, target.getBoundingBox().move(motion).deflate(COLLISION_EPSILON));
  }

  private static void moveGrabbedBlockToNearestFreeSpot(Entity target) {
    if (isBlockCollisionFree(target, Vec3.ZERO)) {
      return;
    }

    double[] horizontalOffsets = {0.0D, 0.25D, -0.25D, 0.5D, -0.5D, 0.75D, -0.75D, 1.0D, -1.0D};
    for (double y = 0.0D; y <= 1.5D; y += 0.25D) {
      for (double x : horizontalOffsets) {
        for (double z : horizontalOffsets) {
          Vec3 offset = new Vec3(x, y, z);
          if (isBlockCollisionFree(target, offset)) {
            target.move(MoverType.SELF, offset);
            target.setDeltaMovement(Vec3.ZERO);
            return;
          }
        }
      }
    }
  }

  private static boolean trySnapReleasedBlockAtRelease(FallingBlockEntity block) {
    if (!isTouchingSnapSurface(block)) {
      return false;
    }

    Optional<BlockPos> snapPosition = findReleasedBlockSnapPosition(block);
    if (snapPosition.isEmpty()) {
      return false;
    }

    if (block.level().setBlock(snapPosition.get(), block.getBlockState(), 3)) {
      block.discard();
      return true;
    }
    return false;
  }

  private static boolean isTouchingSnapSurface(FallingBlockEntity block) {
    AABB contactBox = block.getBoundingBox().inflate(RELEASE_SNAP_CONTACT_EPSILON);
    for (VoxelShape collision : block.level().getBlockCollisions(block, contactBox)) {
      if (!collision.isEmpty() && collision.bounds().intersects(contactBox)) {
        return true;
      }
    }
    return false;
  }

  private static Optional<BlockPos> findReleasedBlockSnapPosition(FallingBlockEntity block) {
    ServerLevel level = (ServerLevel) block.level();
    BlockState state = block.getBlockState();
    Vec3 center = block.getBoundingBox().getCenter();
    List<BlockPos> candidates = new ArrayList<>();
    addSnapCandidates(candidates, block.blockPosition());
    addSnapCandidates(candidates, BlockPos.containing(center.x, center.y, center.z));
    candidates.sort(Comparator.comparingDouble(pos -> Vec3.atCenterOf(pos).distanceToSqr(center)));

    for (BlockPos candidate : candidates) {
      if (canSnapReleasedBlockTo(level, candidate, state)) {
        return Optional.of(candidate);
      }
    }
    return Optional.empty();
  }

  private static void addSnapCandidates(List<BlockPos> candidates, BlockPos origin) {
    for (int x = -1; x <= 1; x++) {
      for (int y = -1; y <= 1; y++) {
        for (int z = -1; z <= 1; z++) {
          BlockPos candidate = origin.offset(x, y, z);
          if (!candidates.contains(candidate)) {
            candidates.add(candidate);
          }
        }
      }
    }
  }

  private static boolean canSnapReleasedBlockTo(ServerLevel level, BlockPos pos, BlockState state) {
    BlockState existing = level.getBlockState(pos);
    if (!existing.canBeReplaced(new DirectionalPlaceContext(level, pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP))) {
      return false;
    }
    if (!state.canSurvive(level, pos)) {
      return false;
    }
    if (!level.noBlockCollision(null, new AABB(pos).deflate(COLLISION_EPSILON))) {
      return false;
    }

    for (Direction direction : Direction.values()) {
      BlockPos supportPos = pos.relative(direction);
      BlockState support = level.getBlockState(supportPos);
      if (support.isFaceSturdy(level, supportPos, direction.getOpposite())) {
        return true;
      }
    }
    return false;
  }

  private static void releaseGrab(GrabState grab, boolean throwOnRelease) {
    Entity target = grab.target();
    if (!target.isRemoved()) {
      Vec3 currentMotion = motionToFocus(target, getGrabFocus(grab.player(), grab.distance()).position());
      boolean justTeleported = target.isOnPortalCooldown() || target.level() != grab.player().level();
      Vec3 releaseMotion = Vec3.ZERO;
      if (justTeleported && throwOnRelease && !grab.blockEntity()) {
        releaseMotion = target.getDeltaMovement();
      }
      else if (!justTeleported && throwOnRelease) {
        if (grab.blockEntity()) {
          releaseMotion = grab.lastFocusMotion().length() > BLOCK_RELEASE_FOCUS_MOTION_THRESHOLD ? grab.lastGrabMotion() : Vec3.ZERO;
        }
        else {
          releaseMotion = currentMotion.length() > grab.lastGrabMotion().length() ? currentMotion : grab.lastGrabMotion();
        }
      }

      boolean snappedBlock = false;
      if (grab.blockEntity() && target instanceof FallingBlockEntity fallingBlock) {
        markPortalGunFallingBlock(fallingBlock);
        fallingBlock.dropItem = true;
        snappedBlock = !justTeleported && trySnapReleasedBlockAtRelease(fallingBlock);
        if (!snappedBlock && !justTeleported) {
          moveGrabbedBlockToNearestFreeSpot(target);
        }
      }
      if (!snappedBlock) {
        target.setNoGravity(false);
        target.noPhysics = false;
        target.setDeltaMovement(releaseMotion);
        target.setOnGround(false);
        target.resetFallDistance();
        markTargetChanged(target);
        if (target instanceof FallingBlockEntity fallingBlock) {
          fallingBlock.time = 1;
        }
      }
    }

    play(grab.player(), PortalGunRegistries.OBJECT_USE_STOP.get());
    PortalGunNetwork.sendToTrackingAndSelf(grab.player(), new PortalGrabStatusPacket(grab.player().getId(), target.getId(), (float) grab.distance(), grab.blockEntity(), false));
  }

  private static ItemStack getHeldPortalGun(ServerPlayer player) {
    ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
    if (PortalGunItem.isPortalGun(mainHand)) {
      return mainHand;
    }

    ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
    return PortalGunItem.isPortalGun(offHand) ? offHand : ItemStack.EMPTY;
  }

  private static void play(ServerPlayer player, net.minecraft.sounds.SoundEvent sound) {
    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
        sound, SoundSource.PLAYERS, 0.14F, 1.0F + (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.1F);
  }

  private static void markTargetChanged(Entity target) {
    target.hasImpulse = true;
    if (target instanceof ServerPlayer) {
      target.hurtMarked = true;
    }
  }

  private static void markPortalGunFallingBlock(FallingBlockEntity block) {
    CompoundTag data = block.getPersistentData();
    data.putBoolean(TAG_PORTAL_GUN_FALLING_BLOCK, true);
  }

  private static void syncGrabbedTargetHandoff(ServerPlayer player, Entity target) {
    if (!(target.level() instanceof ServerLevel targetLevel)) {
      return;
    }

    ClientboundTeleportEntityPacket packet = new ClientboundTeleportEntityPacket(target);
    targetLevel.getChunkSource().broadcast(target, packet);
    if (player.level() == targetLevel) {
      player.connection.send(packet);
    }
  }

  private record GrabFocus(Level level, Vec3 position, boolean crossedPortal) {
    private GrabFocus(Level level, Vec3 position) {
      this(level, position, false);
    }
  }

  private record PortalTrace(List<TraceSegment> segments, BlockHitResult blockHit, Level blockLevel, Level endLevel, Vec3 end,
                             PortalCrossing firstCrossing, Level firstCrossingLevel) {}

  private record TraceSegment(Level level, Vec3 start, Vec3 end) {}

  private record GrabTarget(Entity entity, boolean blockEntity) {}

  private static final class GrabState {
    private final ServerPlayer player;
    private Entity target;
    private final boolean blockEntity;
    private final double distance;
    private Vec3 lastGrabMotion = Vec3.ZERO;
    private Vec3 lastFocusMotion = Vec3.ZERO;
    private Vec3 lastFocus;
    private String ignoredPortalKey;
    private String separatedEntryPortalKey;
    private String separatedExitPortalKey;
    private int portalHandoffGraceTicks;
    private int portalContactGripGraceTicks;

    private GrabState(ServerPlayer player, Entity target, boolean blockEntity, double distance) {
      this.player = player;
      this.target = target;
      this.blockEntity = blockEntity;
      this.distance = distance;
    }

    private ServerPlayer player() {
      return player;
    }

    private Entity target() {
      return target;
    }

    private void setTarget(Entity target) {
      this.target = target;
    }

    private boolean blockEntity() {
      return blockEntity;
    }

    private double distance() {
      return distance;
    }

    private Vec3 lastGrabMotion() {
      return lastGrabMotion;
    }

    private void setLastGrabMotion(Vec3 lastGrabMotion) {
      this.lastGrabMotion = lastGrabMotion;
    }

    private Vec3 lastFocusMotion() {
      return lastFocusMotion;
    }

    private void setLastFocusMotion(Vec3 lastFocusMotion) {
      this.lastFocusMotion = lastFocusMotion;
    }

    private Vec3 lastFocus() {
      return lastFocus;
    }

    private void setLastFocus(Vec3 lastFocus) {
      this.lastFocus = lastFocus;
    }

    private String ignoredPortalKey() {
      return ignoredPortalKey;
    }

    private void startPortalHandoff(String ignoredPortalKey) {
      this.ignoredPortalKey = ignoredPortalKey;
      this.portalHandoffGraceTicks = PORTAL_GRAB_HANDOFF_GRACE_TICKS;
    }

    private void finishOrStartPortalSeparation(String sourcePortalKey, String destinationPortalKey) {
      if (destinationPortalKey.equals(separatedEntryPortalKey)) {
        clearPortalSeparation();
        return;
      }
      separatedEntryPortalKey = sourcePortalKey;
      separatedExitPortalKey = destinationPortalKey;
    }

    private void refreshPortalSeparation(Entity target) {
      PortalLinkManager.PortalEndpoint playerPortal = findNearbyLinkedPortal(player, PORTAL_EXIT_IGNORE_DISTANCE);
      PortalLinkManager.PortalEndpoint targetPortal = findNearbyLinkedPortal(target, PORTAL_EXIT_IGNORE_DISTANCE);

      if (separatedExitPortalKey == null) {
        inferPortalSeparation(playerPortal, targetPortal);
        return;
      }

      if (targetPortal != null && targetPortal.portalKey().equals(separatedEntryPortalKey)) {
        clearPortalSeparation();
        return;
      }

      if (playerPortal != null && playerPortal.portalKey().equals(separatedExitPortalKey)) {
        clearPortalSeparation();
      }
    }

    private void inferPortalSeparation(PortalLinkManager.PortalEndpoint playerPortal, PortalLinkManager.PortalEndpoint targetPortal) {
      if (playerPortal == null || targetPortal == null || playerPortal.portalKey().equals(targetPortal.portalKey())) {
        return;
      }
      PortalLinkManager.PortalEndpoint pairedPlayerPortal = PortalLinkManager.getPairedEndpoint(player.level(), playerPortal.portalKey());
      if (pairedPlayerPortal != null && pairedPlayerPortal.portalKey().equals(targetPortal.portalKey())) {
        separatedEntryPortalKey = playerPortal.portalKey();
        separatedExitPortalKey = targetPortal.portalKey();
      }
    }

    private boolean suppressesDirectGrabFocus(GrabFocus focus) {
      return separatedExitPortalKey != null && !focus.crossedPortal();
    }

    private void clearPortalSeparation() {
      separatedEntryPortalKey = null;
      separatedExitPortalKey = null;
    }

    private boolean isInPortalHandoffGrace() {
      return portalHandoffGraceTicks > 0;
    }

    private void updatePortalExitProtection(Entity target) {
      if (ignoredPortalKey == null) {
        return;
      }
      PortalLinkManager.PortalEndpoint ignoredEndpoint = PortalLinkManager.getEndpoint(target.level(), ignoredPortalKey);
      if (ignoredEndpoint != null && isNearPortalExit(target, ignoredEndpoint)) {
        return;
      }
      if (portalHandoffGraceTicks <= 0) {
        ignoredPortalKey = null;
      }
    }

    private void refreshPortalContactGripGrace(Entity target) {
      if (isTouchingLinkedPortal(target)) {
        portalContactGripGraceTicks = PORTAL_CONTACT_GRIP_GRACE_TICKS;
      }
    }

    private void refreshPlayerPortalContactGripGrace(Entity target) {
      PortalLinkManager.PortalEndpoint playerPortal = findTouchingLinkedPortal(player);
      if (playerPortal == null && player.isOnPortalCooldown()) {
        playerPortal = findNearbyLinkedPortal(player, PORTAL_EXIT_IGNORE_DISTANCE);
      }
      if (player.isOnPortalCooldown() || playerPortal != null) {
        portalContactGripGraceTicks = PORTAL_CONTACT_GRIP_GRACE_TICKS;
      }
      if (player.isOnPortalCooldown() && playerPortal != null && shouldIgnorePlayerPortal(playerPortal, target)) {
        ignoredPortalKey = playerPortal.portalKey();
        portalHandoffGraceTicks = Math.max(portalHandoffGraceTicks, PORTAL_GRAB_HANDOFF_GRACE_TICKS);
      }
    }

    private boolean shouldIgnorePlayerPortal(PortalLinkManager.PortalEndpoint playerPortal, Entity target) {
      PortalLinkManager.PortalEndpoint targetPortal = findNearbyLinkedPortal(target, PORTAL_EXIT_IGNORE_DISTANCE);
      return targetPortal != null && targetPortal.portalKey().equals(playerPortal.portalKey());
    }

    private boolean keepGripDuringPortalContact() {
      if (portalContactGripGraceTicks <= 0) {
        return false;
      }
      portalContactGripGraceTicks--;
      return true;
    }

    private boolean keepDuringPortalHandoff() {
      if (portalHandoffGraceTicks <= 0) {
        ignoredPortalKey = null;
        return false;
      }
      portalHandoffGraceTicks--;
      return true;
    }

    private void clearPortalHandoff() {
      if (portalHandoffGraceTicks > 0) {
        portalHandoffGraceTicks--;
      }
    }
  }

  private static boolean isNearPortalExit(Entity target, PortalLinkManager.PortalEndpoint endpoint) {
    if (!endpoint.dimension().equals(target.level().dimension())) {
      return false;
    }
    Vec3 targetCenter = target.getBoundingBox().getCenter();
    Vec3 portalCenter = PortalGeometry.planeCenter(endpoint);
    if (targetCenter.distanceToSqr(portalCenter) > PORTAL_EXIT_IGNORE_DISTANCE * PORTAL_EXIT_IGNORE_DISTANCE) {
      return false;
    }
    PortalGeometry.PortalBasis basis = PortalGeometry.basis(endpoint);
    double planeDistance = Math.abs(targetCenter.subtract(portalCenter).dot(basis.normal()));
    return planeDistance <= PORTAL_EXIT_IGNORE_DISTANCE;
  }

  private static boolean isTouchingLinkedPortal(Entity target) {
    return findTouchingLinkedPortal(target) != null;
  }

  private static PortalLinkManager.PortalEndpoint findTouchingLinkedPortal(Entity target) {
    for (PortalLinkManager.PortalEndpoint endpoint : PortalLinkManager.getEndpoints(target.level())) {
      PortalLinkManager.PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(target.level(), endpoint.portalKey());
      if (destination == null || endpoint.portalKey().equals(destination.portalKey())) {
        continue;
      }
      if (isTouchingPortal(target.getBoundingBox(), endpoint)) {
        return endpoint;
      }
    }
    return null;
  }

  private static PortalLinkManager.PortalEndpoint findNearbyLinkedPortal(Entity target, double maxDistance) {
    PortalLinkManager.PortalEndpoint closest = null;
    double closestDistance = maxDistance * maxDistance;
    for (PortalLinkManager.PortalEndpoint endpoint : PortalLinkManager.getEndpoints(target.level())) {
      PortalLinkManager.PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(target.level(), endpoint.portalKey());
      if (destination == null || endpoint.portalKey().equals(destination.portalKey()) || !endpoint.dimension().equals(target.level().dimension())) {
        continue;
      }

      Vec3 targetCenter = target.getBoundingBox().getCenter();
      Vec3 portalCenter = PortalGeometry.planeCenter(endpoint);
      double distance = targetCenter.distanceToSqr(portalCenter);
      if (distance >= closestDistance) {
        continue;
      }
      PortalGeometry.PortalBasis basis = PortalGeometry.basis(endpoint);
      double planeDistance = Math.abs(targetCenter.subtract(portalCenter).dot(basis.normal()));
      if (planeDistance <= maxDistance) {
        closest = endpoint;
        closestDistance = distance;
      }
    }
    return closest;
  }

  private static boolean isTouchingPortal(AABB box, PortalLinkManager.PortalEndpoint endpoint) {
    PortalGeometry.PortalBasis basis = PortalGeometry.basis(endpoint);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    PortalGeometry.PortalSpan span = PortalGeometry.span(endpoint, basis);
    Projection right = projectAabb(box, center, basis.right());
    Projection up = projectAabb(box, center, basis.up());
    if (right.max() < span.minRight() - PORTAL_CONTACT_MARGIN || right.min() > span.maxRight() + PORTAL_CONTACT_MARGIN
        || up.max() < span.minUp() - PORTAL_CONTACT_MARGIN || up.min() > span.maxUp() + PORTAL_CONTACT_MARGIN) {
      return false;
    }

    Projection plane = projectAabb(box, center, basis.normal());
    return plane.min() <= PORTAL_CONTACT_MARGIN && plane.max() >= -PORTAL_CONTACT_MARGIN;
  }

  private static Projection projectAabb(AABB box, Vec3 origin, Vec3 axis) {
    double min = Double.POSITIVE_INFINITY;
    double max = Double.NEGATIVE_INFINITY;
    for (double x : new double[] {box.minX, box.maxX}) {
      for (double y : new double[] {box.minY, box.maxY}) {
        for (double z : new double[] {box.minZ, box.maxZ}) {
          double projected = new Vec3(x, y, z).subtract(origin).dot(axis);
          min = Math.min(min, projected);
          max = Math.max(max, projected);
        }
      }
    }
    return new Projection(min, max);
  }

  private record Projection(double min, double max) {}
}
