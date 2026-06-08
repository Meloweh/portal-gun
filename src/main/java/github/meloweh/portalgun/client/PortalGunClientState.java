package github.meloweh.portalgun.client;

import java.util.HashSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.network.PortalGunActionPacket;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalLinkManager.PortalCrossing;
import github.meloweh.portalgun.server.PortalTransform;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import qouteall.imm_ptl.core.ClientWorldLoader;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PortalGunClientState {
  public static final int SHOOT_ANIMATION_DURATION = 8;
  public static final int GRAB_FAIL_SHAKE_DURATION = 8;
  public static final int GRAB_TRANSITION_DURATION = 2;

  private static final Set<String> AVAILABLE_PORTALS = new HashSet<>();
  private static final Map<Integer, AnimationState> ENTITY_ANIMATIONS = new HashMap<>();
  private static final Map<Integer, ClientGrabState> CLIENT_GRABS = new HashMap<>();
  private static final AnimationState FALLBACK_ANIMATION = new AnimationState();
  private static final ThreadLocal<LivingEntity> RENDERING_ENTITY = new ThreadLocal<>();
  private static final double CLIENT_BLOCK_GRAB_MOVE_FACTOR = 1.0D;
  private static final double CLIENT_ENTITY_GRAB_MOVE_FACTOR = 0.95D;
  private static final double COLLISION_EPSILON = 1.0E-6D;
  private static final double PORTAL_EXIT_TRACE_NUDGE = 0.05D;
  private static final double PORTAL_ENTRY_GRAB_NUDGE = 0.12D;
  private static final double PORTAL_GRAB_TRACE_MARGIN = 0.35D;
  private static final double PORTAL_EXIT_IGNORE_DISTANCE = 2.75D;
  private static final double PORTAL_CONTACT_MARGIN = 0.15D;
  private static final int MAX_PORTAL_TRACE_DEPTH = 5;

  private PortalGunClientState() {}

  @SubscribeEvent
  public static void onClientTick(ClientTickEvent.Post event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.player == null) {
      ENTITY_ANIMATIONS.clear();
      FALLBACK_ANIMATION.reset();
      return;
    }

    for (AnimationState state : ENTITY_ANIMATIONS.values()) {
      state.storePrevious();
    }
    FALLBACK_ANIMATION.storePrevious();
    if (minecraft.isPaused()) {
      return;
    }

    Iterator<Map.Entry<Integer, AnimationState>> iterator = ENTITY_ANIMATIONS.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<Integer, AnimationState> entry = iterator.next();
      if (minecraft.level != null && minecraft.level.getEntity(entry.getKey()) == null && entry.getKey() != minecraft.player.getId()) {
        iterator.remove();
        continue;
      }
      entry.getValue().tick();
    }
    FALLBACK_ANIMATION.tick();
    tickClientGrabs(minecraft);
  }

  public static void setPortalAvailable(String portalKey, boolean available) {
    if (available) {
      AVAILABLE_PORTALS.add(portalKey);
    }
    else {
      AVAILABLE_PORTALS.remove(portalKey);
      PortalLinkManager.forgetClientEndpoint(Minecraft.getInstance().level, portalKey);
    }
  }

  public static void clearPortalAvailability() {
    AVAILABLE_PORTALS.clear();
    ENTITY_ANIMATIONS.clear();
    CLIENT_GRABS.clear();
    FALLBACK_ANIMATION.reset();
    RENDERING_ENTITY.remove();
  }

  public static void setGrabLoopActive(boolean active) {
    localState().grabLoopActive = active;
  }

  public static void setGrabLoopActive(int entityId, boolean active) {
    stateFor(entityId).grabLoopActive = active;
  }

  public static void setGrabStatus(int entityId, int targetId, float distance, boolean blockEntity, boolean active) {
    stateFor(entityId).grabLoopActive = active;
    if (active) {
      CLIENT_GRABS.put(entityId, new ClientGrabState(targetId, distance, blockEntity));
    }
    else {
      ClientGrabState grab = CLIENT_GRABS.remove(entityId);
      if (grab != null) {
        releaseClientGrab(grab);
      }
    }
  }

  public static boolean isGrabLoopActive() {
    return localState().grabLoopActive;
  }

  public static boolean isGrabLoopActive(LivingEntity entity) {
    return stateFor(entity).grabLoopActive;
  }

  public static void beginRenderingEntity(LivingEntity entity) {
    RENDERING_ENTITY.set(entity);
  }

  public static void endRenderingEntity() {
    RENDERING_ENTITY.remove();
  }

  public static LivingEntity getRenderingEntity() {
    return RENDERING_ENTITY.get();
  }

  public static void applyLocalAction(ItemStack stack, PortalGunActionPacket.Action action) {
    if (!PortalGunItem.isPortalGun(stack)) {
      return;
    }
    if (isShootAction(action) && isGrabLoopActive()) {
      return;
    }

    switch (action) {
      case SHOOT_BLUE -> {
        PortalGunItem.setLastFired(stack, true);
        startFiringAnimation();
      }
      case SHOOT_ORANGE -> {
        PortalGunItem.setLastFired(stack, false);
        startFiringAnimation();
      }
      case RESET_BOTH, RESET_BLUE, RESET_ORANGE, GRAB, UNKNOWN -> {
      }
    }
  }

  private static boolean isShootAction(PortalGunActionPacket.Action action) {
    return action == PortalGunActionPacket.Action.SHOOT_BLUE || action == PortalGunActionPacket.Action.SHOOT_ORANGE;
  }

  public static void startFiringAnimation() {
    localState().firingTime = 0;
  }

  public static void startFiringAnimation(int entityId) {
    stateFor(entityId).firingTime = 0;
  }

  public static void startGrabFailShake() {
    startGrabFailShake(localEntityId());
  }

  public static void startGrabFailShake(int entityId) {
    AnimationState state = stateFor(entityId);
    state.grabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
    state.prevGrabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
  }

  public static float getFiringOffset(float partialTick) {
    return getFiringOffset(localState(), partialTick);
  }

  public static float getFiringOffset(LivingEntity entity, float partialTick) {
    return getFiringOffset(stateFor(entity), partialTick);
  }

  private static float getFiringOffset(AnimationState state, float partialTick) {
    float progress = (float) Math.pow((state.firingTime + partialTick) / (float) SHOOT_ANIMATION_DURATION, 0.8D);
    progress = Mth.clamp(progress, 0.0F, 1.0F);
    return Mth.sin(progress * Mth.PI);
  }

  public static float getGrabPoseProgress(float partialTick) {
    return getGrabPoseProgress(localState(), partialTick);
  }

  public static float getGrabPoseProgress(LivingEntity entity, float partialTick) {
    return getGrabPoseProgress(stateFor(entity), partialTick);
  }

  private static float getGrabPoseProgress(AnimationState state, float partialTick) {
    if (state.grabPoseTime <= 0 && state.prevGrabPoseTime <= 0) {
      return 0.0F;
    }
    float progress = Mth.lerp(partialTick, state.prevGrabPoseTime, state.grabPoseTime) / (float) GRAB_TRANSITION_DURATION;
    progress = Mth.clamp(progress, 0.0F, 1.0F);
    if (state.grabLoopActive) {
      return easeOutSine(progress);
    }
    return 1.0F - easeOutSine(1.0F - progress);
  }

  private static float easeOutSine(float progress) {
    return Mth.sin(progress * Mth.HALF_PI);
  }

  public static float getGrabFailShakeProgress(float partialTick) {
    return getGrabFailShakeProgress(localState(), partialTick);
  }

  public static float getGrabFailShakeProgress(LivingEntity entity, float partialTick) {
    return getGrabFailShakeProgress(stateFor(entity), partialTick);
  }

  private static float getGrabFailShakeProgress(AnimationState state, float partialTick) {
    if (state.grabFailShakeTime <= 0 && state.prevGrabFailShakeTime <= 0) {
      return 0.0F;
    }
    float shakeTime = Mth.lerp(partialTick, state.prevGrabFailShakeTime, state.grabFailShakeTime);
    return Mth.clamp(shakeTime / (float) GRAB_FAIL_SHAKE_DURATION, 0.0F, 1.0F);
  }

  public static boolean isPortalAvailable(ItemStack stack, boolean typeA) {
    return PortalGunItem.isPortalGun(stack) && AVAILABLE_PORTALS.contains(PortalGunItem.getPortalKey(stack, typeA));
  }

  public static boolean lastFiredBlue(ItemStack stack) {
    return PortalGunItem.lastFiredBlue(stack);
  }

  private static AnimationState localState() {
    return stateFor(localEntityId());
  }

  private static int localEntityId() {
    Minecraft minecraft = Minecraft.getInstance();
    return minecraft.player == null ? -1 : minecraft.player.getId();
  }

  private static AnimationState stateFor(LivingEntity entity) {
    return entity == null ? localState() : stateFor(entity.getId());
  }

  private static AnimationState stateFor(int entityId) {
    if (entityId < 0) {
      return FALLBACK_ANIMATION;
    }
    return ENTITY_ANIMATIONS.computeIfAbsent(entityId, ignored -> new AnimationState());
  }

  public static boolean isClientPredictedGrabbedBlock(Entity entity) {
    if (!(entity instanceof FallingBlockEntity) || !entity.isNoGravity()) {
      return false;
    }
    for (ClientGrabState grab : CLIENT_GRABS.values()) {
      if (grab.blockEntity && grab.targetId == entity.getId()) {
        return true;
      }
    }
    return false;
  }

  private static void tickClientGrabs(Minecraft minecraft) {
    if (minecraft.level == null) {
      CLIENT_GRABS.clear();
      return;
    }

    Iterator<Map.Entry<Integer, ClientGrabState>> iterator = CLIENT_GRABS.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<Integer, ClientGrabState> entry = iterator.next();
      Entity grabberEntity = minecraft.level.getEntity(entry.getKey());
      Entity target = minecraft.level.getEntity(entry.getValue().targetId);
      if (!(grabberEntity instanceof LivingEntity grabber) || target == null || target.isRemoved()) {
        continue;
      }

      updateClientGrab(grabber, target, entry.getValue());
    }
  }

  private static void updateClientGrab(LivingEntity grabber, Entity target, ClientGrabState grab) {
    grab.refreshPortalSeparation(grabber, target);
    GrabFocus focus = getClientGrabFocus(grabber, target, grab.distance);
    if (grab.suppressesDirectGrabFocus(focus)) {
      holdPortalSeparatedClientGrab(grabber, target, grab);
      return;
    }
    if (target.level() != focus.level()) {
      return;
    }

    Vec3 requestedMotion = focus.position().subtract(target.getBoundingBox().getCenter());
    double moveFactor = grab.blockEntity ? CLIENT_BLOCK_GRAB_MOVE_FACTOR : CLIENT_ENTITY_GRAB_MOVE_FACTOR;

    target.setNoGravity(true);
    if (grab.blockEntity) {
      target.noPhysics = true;
      target.yRotO = target.getYRot();
      target.setYRot(grabber.getYRot());
      requestedMotion = collideGrabbedBlock(target, requestedMotion);
    }

    target.move(MoverType.SELF, requestedMotion.scale(moveFactor));
    Vec3 residualMotion = focus.position().subtract(target.getBoundingBox().getCenter());
    target.setDeltaMovement(grab.blockEntity ? Vec3.ZERO : residualMotion);
    target.resetFallDistance();
    target.setOnGround(false);
    target.hasImpulse = true;
    if (target instanceof FallingBlockEntity fallingBlock) {
      fallingBlock.time = 1;
    }
  }

  private static void holdPortalSeparatedClientGrab(LivingEntity grabber, Entity target, ClientGrabState grab) {
    target.setNoGravity(true);
    target.noPhysics = grab.blockEntity;
    target.setDeltaMovement(Vec3.ZERO);
    target.resetFallDistance();
    target.setOnGround(false);
    target.hasImpulse = true;
    if (grab.blockEntity) {
      target.yRotO = target.getYRot();
      target.setYRot(grabber.getYRot());
    }
    if (target instanceof FallingBlockEntity fallingBlock) {
      fallingBlock.time = 1;
    }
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

  private static GrabFocus getClientGrabFocus(LivingEntity grabber, Entity target, double distance) {
    Level level = grabber.level();
    Vec3 start = grabber.getEyePosition();
    Vec3 direction = grabber.getLookAngle().normalize();
    double remainingDistance = distance + portalGrabTraceExtension(target);
    String locallyIgnoredPortalKey = clientIgnoredPortalKey(grabber, target);
    PortalCrossing firstCrossing = null;
    Level firstCrossingLevel = null;

    for (int depth = 0; depth <= MAX_PORTAL_TRACE_DEPTH && remainingDistance > 1.0E-4D; depth++) {
      Vec3 end = start.add(direction.scale(remainingDistance));
      PortalCrossing portalCrossing = PortalLinkManager.findFirstPortalCrossing(level, start, end, locallyIgnoredPortalKey);
      locallyIgnoredPortalKey = null;
      if (portalCrossing == null) {
        if (firstCrossing == null) {
          return new GrabFocus(grabber.level(), grabber.getEyePosition().add(grabber.getLookAngle().normalize().scale(distance)));
        }
        return resolveClientGrabFocus(level, end, target, firstCrossing, firstCrossingLevel);
      }

      if (firstCrossing == null) {
        firstCrossing = portalCrossing;
        firstCrossingLevel = level;
      }
      double consumedDistance = start.distanceTo(portalCrossing.hitPosition());
      remainingDistance -= consumedDistance;

      PortalTransform transform = PortalTransform.between(portalCrossing.source(), portalCrossing.destination());
      Vec3 transformedDirection = transform.transformVector(direction);
      if (transformedDirection.lengthSqr() < 1.0E-7D) {
        return resolveClientGrabFocus(level, portalCrossing.hitPosition(), target, firstCrossing, firstCrossingLevel);
      }

      Level destinationLevel = clientDestinationLevel(level, portalCrossing.destination());
      if (destinationLevel == null) {
        return resolveClientGrabFocus(level, portalCrossing.hitPosition(), target, firstCrossing, firstCrossingLevel);
      }

      direction = transformedDirection.normalize();
      level = destinationLevel;
      start = transform.transformPoint(portalCrossing.hitPosition()).add(direction.scale(PORTAL_EXIT_TRACE_NUDGE));
      locallyIgnoredPortalKey = portalCrossing.destination().portalKey();
      remainingDistance = Math.max(0.0D, remainingDistance - PORTAL_EXIT_TRACE_NUDGE);
    }

    return resolveClientGrabFocus(level, start, target, firstCrossing, firstCrossingLevel);
  }

  private static double portalGrabTraceExtension(Entity target) {
    if (!(target instanceof FallingBlockEntity)) {
      return 0.0D;
    }
    return Math.max(target.getBbWidth(), target.getBbHeight()) * 0.5D + PORTAL_GRAB_TRACE_MARGIN;
  }

  private static GrabFocus resolveClientGrabFocus(Level endLevel, Vec3 end, Entity target, PortalCrossing firstCrossing, Level firstCrossingLevel) {
    if (target != null && shouldUseClientEntryPortalFocus(target, firstCrossing, firstCrossingLevel)) {
      Vec3 entryFocus = firstCrossing.hitPosition()
          .subtract(PortalGeometry.directionVector(firstCrossing.source().facing()).scale(PORTAL_ENTRY_GRAB_NUDGE));
      return new GrabFocus(firstCrossingLevel, entryFocus);
    }
    return new GrabFocus(endLevel, end, firstCrossing != null);
  }

  private static boolean shouldUseClientEntryPortalFocus(Entity target, PortalCrossing crossing, Level crossingLevel) {
    if (crossing == null || crossingLevel == null || target.level() != crossingLevel) {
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

  private static Level clientDestinationLevel(Level level, PortalLinkManager.PortalEndpoint destination) {
    if (destination.dimension().equals(level.dimension())) {
      return level;
    }
    return ClientWorldLoader.getOptionalWorld(destination.dimension());
  }

  private static String clientIgnoredPortalKey(LivingEntity grabber, Entity target) {
    if (!grabber.isOnPortalCooldown()) {
      return null;
    }

    PortalLinkManager.PortalEndpoint endpoint = findTouchingLinkedPortal(grabber);
    if (endpoint == null) {
      endpoint = findNearbyLinkedPortal(grabber, PORTAL_EXIT_IGNORE_DISTANCE);
    }
    if (endpoint == null) {
      return null;
    }

    PortalLinkManager.PortalEndpoint targetPortal = findNearbyLinkedPortal(target, PORTAL_EXIT_IGNORE_DISTANCE);
    return targetPortal != null && targetPortal.portalKey().equals(endpoint.portalKey()) ? endpoint.portalKey() : null;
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

  private static void releaseClientGrab(ClientGrabState grab) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null) {
      return;
    }
    Entity target = minecraft.level.getEntity(grab.targetId);
    if (target != null && grab.blockEntity) {
      target.noPhysics = false;
    }
  }

  private static final class ClientGrabState {
    private final int targetId;
    private final float distance;
    private final boolean blockEntity;
    private String separatedEntryPortalKey;
    private String separatedExitPortalKey;

    private ClientGrabState(int targetId, float distance, boolean blockEntity) {
      this.targetId = targetId;
      this.distance = distance;
      this.blockEntity = blockEntity;
    }

    private void refreshPortalSeparation(LivingEntity grabber, Entity target) {
      PortalLinkManager.PortalEndpoint grabberPortal = findNearbyLinkedPortal(grabber, PORTAL_EXIT_IGNORE_DISTANCE);
      PortalLinkManager.PortalEndpoint targetPortal = findNearbyLinkedPortal(target, PORTAL_EXIT_IGNORE_DISTANCE);

      if (separatedExitPortalKey == null) {
        inferPortalSeparation(grabber, grabberPortal, targetPortal);
        return;
      }

      if (targetPortal != null && targetPortal.portalKey().equals(separatedEntryPortalKey)) {
        clearPortalSeparation();
        return;
      }

      if (grabberPortal != null && grabberPortal.portalKey().equals(separatedExitPortalKey)) {
        clearPortalSeparation();
      }
    }

    private void inferPortalSeparation(LivingEntity grabber, PortalLinkManager.PortalEndpoint grabberPortal,
                                       PortalLinkManager.PortalEndpoint targetPortal) {
      if (grabberPortal == null || targetPortal == null || grabberPortal.portalKey().equals(targetPortal.portalKey())) {
        return;
      }
      PortalLinkManager.PortalEndpoint pairedGrabberPortal = PortalLinkManager.getPairedEndpoint(grabber.level(), grabberPortal.portalKey());
      if (pairedGrabberPortal != null && pairedGrabberPortal.portalKey().equals(targetPortal.portalKey())) {
        separatedEntryPortalKey = grabberPortal.portalKey();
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
  }

  private record GrabFocus(Level level, Vec3 position, boolean crossedPortal) {
    private GrabFocus(Level level, Vec3 position) {
      this(level, position, false);
    }
  }

  private record Projection(double min, double max) {}

  private static final class AnimationState {
    private boolean grabLoopActive;
    private int firingTime = SHOOT_ANIMATION_DURATION;
    private int grabPoseTime;
    private int prevGrabPoseTime;
    private int grabFailShakeTime;
    private int prevGrabFailShakeTime;

    private void storePrevious() {
      prevGrabPoseTime = grabPoseTime;
      prevGrabFailShakeTime = grabFailShakeTime;
    }

    private void tick() {
      if (firingTime < SHOOT_ANIMATION_DURATION) {
        firingTime++;
      }
      if (grabLoopActive && grabPoseTime < GRAB_TRANSITION_DURATION) {
        grabPoseTime++;
      }
      else if (!grabLoopActive && grabPoseTime > 0) {
        grabPoseTime--;
      }
      if (grabFailShakeTime > 0) {
        grabFailShakeTime--;
      }
    }

    private void reset() {
      grabLoopActive = false;
      firingTime = SHOOT_ANIMATION_DURATION;
      grabPoseTime = 0;
      prevGrabPoseTime = 0;
      grabFailShakeTime = 0;
      prevGrabFailShakeTime = 0;
    }
  }
}
