package github.meloweh.portalgun.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import github.meloweh.portalgun.server.PortalRayTrace;
import github.meloweh.portalgun.server.PortalTransform;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TurretEntity extends Mob {
  private static final EntityDataAccessor<Byte> VARIANT = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.BYTE);
  private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.BYTE);
  private static final EntityDataAccessor<Integer> DEPLOYMENT = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Float> BASE_YAW = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Boolean> LASER_ACTIVE = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> FIRING = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Byte> FIRING_BARREL = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.BYTE);
  private static final EntityDataAccessor<Integer> MUZZLE_FLASH_SEED = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.INT);
  private static final TagKey<EntityType<?>> IGNORED_TARGETS = TagKey.create(Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "turret_ignored"));

  private static final int FULL_DEPLOYMENT = 10;
  private static final int TARGET_SCAN_INTERVAL = 5;
  private static final int TARGET_MEMORY_TICKS = 35;
  private static final int FIRE_INTERVAL = 2;
  private static final int FIRE_BURST_SOUND_INTERVAL = 5;
  private static final int FIRE_LOOP_SOUND_INTERVAL = 24;
  private static final int SEARCH_VOICE_INTERVAL = 800;
  private static final float TURRET_SOUND_VOLUME_MULTIPLIER = 0.8F;
  private static final float VOICE_VOLUME_MULTIPLIER = 0.6F;
  private static final float MUZZLE_FLASH_DURATION_TICKS = 1.75F;
  private static final int BURNING_EXPLOSION_TICKS = 30;
  private static final int TIPPED_LIFETIME_TICKS = 20 * 60 * 3;
  private static final int UPRIGHT_GRAB_RELEASE_GRACE_TICKS = 10;
  private static final float AIM_ARC = 40.0F;
  private static final float SEARCH_SCAN_SPEED = 1.35F;
  private static final float SEARCH_PITCH_SPEED = 1.5F;
  private static final double MODEL_AIM_HEIGHT = 13.5D / 16.0D;
  private static final double MODEL_LASER_FORWARD_OFFSET = 5.1D / 16.0D;
  private static final double MODEL_BARREL_FORWARD_OFFSET = 3.8D / 16.0D;
  private static final double BARREL_SIDE_OFFSET = 0.23D;
  private static final double BARREL_VERTICAL_OFFSET = 0.06D;
  private static final double BULLET_FORWARD_OFFSET = 0.75D;
  private static final double STOP_TURRET_SOUND_DISTANCE = 64.0D;
  private static final double STOP_TURRET_SOUND_DISTANCE_SQR = STOP_TURRET_SOUND_DISTANCE * STOP_TURRET_SOUND_DISTANCE;

  private TargetSolution target;
  private int targetMemory;
  private int fireCooldown;
  private int fireBurstSoundCooldown;
  private int fireLoopSoundCooldown;
  private int lastFireSound = -1;
  private int burningTicks;
  private int voiceCooldown;
  private int nextVoiceAllowedTick;
  private int idleTicks;
  private int airborneTicks;
  private int uprightReleaseGraceTicks;
  private float muzzleFlashAge = MUZZLE_FLASH_DURATION_TICKS;
  private float searchYawOffset;
  private float searchYawVelocity = SEARCH_SCAN_SPEED;
  private float searchPitch;
  private int nextBarrel;
  private int tippedTicks;
  private UUID ownerUuid;
  private String ownerName = "";
  private boolean grabbed;
  private boolean grabbedUpright;
  private boolean searchScanInitialized;
  private final List<TurretLaserSegmentEntity> portalLaserSegments = new ArrayList<>();

  public TurretEntity(EntityType<? extends TurretEntity> type, Level level) {
    super(type, level);
    xpReward = 0;
  }

  public static AttributeSupplier.Builder createAttributes() {
    return Mob.createMobAttributes()
        .add(Attributes.MAX_HEALTH, 15.0D)
        .add(Attributes.MOVEMENT_SPEED, 0.0D)
        .add(Attributes.FOLLOW_RANGE, 128.0D)
        .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(VARIANT, (byte) TurretVariant.SENTRY.ordinal());
    builder.define(STATE, (byte) TurretState.RETRACTED.ordinal());
    builder.define(DEPLOYMENT, 0);
    builder.define(BASE_YAW, 0.0F);
    builder.define(LASER_ACTIVE, false);
    builder.define(FIRING, false);
    builder.define(FIRING_BARREL, (byte) -1);
    builder.define(MUZZLE_FLASH_SEED, 0);
  }

  public TurretVariant getVariant() {
    return TurretVariant.byId(entityData.get(VARIANT));
  }

  public void setVariant(TurretVariant variant) {
    entityData.set(VARIANT, (byte) variant.ordinal());
  }

  public TurretState getTurretState() {
    return TurretState.byId(entityData.get(STATE));
  }

  private void setTurretState(TurretState state) {
    TurretState current = getTurretState();
    if (current != state) {
      entityData.set(STATE, (byte) state.ordinal());
      if (current == TurretState.TIPPED || state == TurretState.TIPPED) {
        tippedTicks = 0;
      }
    }
  }

  public int getDeployment() {
    return entityData.get(DEPLOYMENT);
  }

  private void setDeployment(int deployment) {
    entityData.set(DEPLOYMENT, Mth.clamp(deployment, 0, FULL_DEPLOYMENT));
  }

  public float getDeploymentProgress(float partialTick) {
    return getDeployment() / (float) FULL_DEPLOYMENT;
  }

  public float getBaseYaw() {
    return entityData.get(BASE_YAW);
  }

  public void setBaseYaw(float yaw) {
    entityData.set(BASE_YAW, Mth.wrapDegrees(yaw));
    alignBodyYawToBase();
  }

  public void initializePlacedYaw(float yaw) {
    yaw = Mth.wrapDegrees(yaw);
    setBaseYaw(yaw);
    setYRot(yaw);
    yRotO = yaw;
    setYHeadRot(yaw);
    yHeadRotO = yaw;
    setXRot(0.0F);
    xRotO = 0.0F;
    alignBodyYawToBase();
  }

  public void alignBodyYawToBase() {
    float yaw = getBaseYaw();
    yBodyRot = yaw;
    yBodyRotO = yaw;
  }

  public float getRelativeAimYaw() {
    return Mth.wrapDegrees(getYRot() - getBaseYaw());
  }

  public boolean isLaserActive() {
    return entityData.get(LASER_ACTIVE);
  }

  public boolean isFiring() {
    return entityData.get(FIRING);
  }

  private void setFiring(boolean firing) {
    entityData.set(FIRING, firing);
    if (!firing) {
      fireBurstSoundCooldown = 0;
      fireLoopSoundCooldown = 0;
    }
  }

  public int getFiringBarrel() {
    return entityData.get(FIRING_BARREL);
  }

  public int getMuzzleFlashSeed() {
    return entityData.get(MUZZLE_FLASH_SEED);
  }

  public boolean hasMuzzleFlash() {
    return muzzleFlashAge < MUZZLE_FLASH_DURATION_TICKS;
  }

  public float getMuzzleFlashIntensity(float partialTick) {
    float age = muzzleFlashAge + partialTick;
    return Mth.clamp(1.0F - age / MUZZLE_FLASH_DURATION_TICKS, 0.0F, 1.0F);
  }

  public void setOwner(Player player) {
    setOwner(player.getUUID(), player.getGameProfile().getName());
  }

  public void setOwner(UUID ownerUuid, String ownerName) {
    this.ownerUuid = ownerUuid;
    this.ownerName = ownerName == null ? "" : ownerName;
  }

  public boolean hasSameOwner(TurretEntity other) {
    return ownerUuid != null && ownerUuid.equals(other.ownerUuid);
  }

  public boolean isOwnedBy(Entity entity) {
    return ownerUuid != null && entity != null && ownerUuid.equals(entity.getUUID());
  }

  public boolean isOwnedPet(Entity entity) {
    return ownerUuid != null && entity instanceof OwnableEntity ownable && ownerUuid.equals(ownable.getOwnerUUID());
  }

  public boolean hasWhitelistedOwner(MinecraftServer server) {
    return ownerUuid != null && PortalGunWhitelistMode.isWhitelisted(server, ownerUuid, ownerName);
  }

  @Override
  public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
    super.onSyncedDataUpdated(key);
    if (level().isClientSide()) {
      if (BASE_YAW.equals(key)) {
        alignBodyYawToBase();
      }
      else if (FIRING_BARREL.equals(key)) {
        muzzleFlashAge = 0.0F;
      }
    }
  }

  public void onGrabbed(Player player) {
    grabbed = true;
    grabbedUpright = getTurretState() != TurretState.TIPPED && getTurretState() != TurretState.BURNING;
    setFiring(false);
    if (grabbedUpright) {
      target = null;
      targetMemory = 0;
      idleTicks = 0;
      setDeployment(FULL_DEPLOYMENT);
      setBaseYaw(player.getYRot());
      centerAimOnBase();
      setTurretState(TurretState.SEARCHING);
      entityData.set(LASER_ACTIVE, true);
      searchScanInitialized = false;
    }
    else {
      target = null;
      targetMemory = 0;
      entityData.set(LASER_ACTIVE, false);
      setTurretState(TurretState.TIPPED);
    }
    playVoice(PortalGunRegistries.TURRET_PICKUP.get(), 0.8F);
  }

  public void onGrabbedTick(Player player) {
    grabbed = true;
    if (grabbedUpright) {
      setBaseYaw(player.getYRot());
      entityData.set(LASER_ACTIVE, true);
      return;
    }
    setBaseYaw(player.getYRot());
    setAimRotation(player.getYRot(), 0.0F);
    alignBodyYawToBase();
    entityData.set(LASER_ACTIVE, false);
    setFiring(false);
  }

  public void onReleased(Vec3 releaseMotion) {
    if (grabbedUpright) {
      grabbed = false;
      grabbedUpright = false;
      uprightReleaseGraceTicks = UPRIGHT_GRAB_RELEASE_GRACE_TICKS;
      setTurretState(getDeployment() > 0 ? TurretState.SEARCHING : TurretState.RETRACTED);
      searchScanInitialized = false;
      return;
    }
    grabbed = false;
    grabbedUpright = false;
    if (releaseMotion.horizontalDistanceSqr() > 0.035D || Math.abs(releaseMotion.y) > 0.2D) {
      setTurretState(TurretState.TIPPED);
      playVoice(PortalGunRegistries.TURRET_LAUNCHED.get(), 0.85F);
    }
  }

  @Override
  public void tick() {
    if (!level().isClientSide() && PortalGunWhitelistMode.isWhitelistMode()
        && !hasWhitelistedOwner(level().getServer())) {
      clearPortalLaserSegments();
      discard();
      return;
    }

    super.tick();
    alignBodyYawToBase();

    if (level().isClientSide()) {
      if (muzzleFlashAge < MUZZLE_FLASH_DURATION_TICKS) {
        muzzleFlashAge = Math.min(MUZZLE_FLASH_DURATION_TICKS, muzzleFlashAge + 1.0F);
      }
      return;
    }

    tickServer();
    updatePortalLaserSegments();
  }

  private void tickServer() {
    if (isOnFire()) {
      burningTicks++;
      setTurretState(TurretState.BURNING);
      entityData.set(LASER_ACTIVE, false);
      setFiring(false);
      if (burningTicks >= BURNING_EXPLOSION_TICKS) {
        explode();
      }
      return;
    }
    burningTicks = 0;

    if (grabbed && !grabbedUpright) {
      entityData.set(LASER_ACTIVE, false);
      setFiring(false);
      return;
    }

    if (!grabbed && uprightReleaseGraceTicks > 0) {
      uprightReleaseGraceTicks--;
    }

    if (!grabbedUpright && uprightReleaseGraceTicks <= 0
        && !onGround() && getDeltaMovement().horizontalDistanceSqr() > 0.02D) {
      setTurretState(TurretState.TIPPED);
    }
    if (!onGround()) {
      airborneTicks++;
    }
    else if (airborneTicks > 3) {
      if (getTurretState() == TurretState.TIPPED) {
        playVoice(PortalGunRegistries.TURRET_COLLIDE.get(), 0.75F);
      }
      airborneTicks = 0;
    }

    if (getTurretState() == TurretState.TIPPED) {
      entityData.set(LASER_ACTIVE, false);
      setFiring(false);
      tickTipped();
      return;
    }

    if (getVariant() == TurretVariant.ORACLE) {
      tickOracle();
      return;
    }

    tickCombat();
  }

  private void updatePortalLaserSegments() {
    if (!isLaserActive() || !(level() instanceof ServerLevel)) {
      clearPortalLaserSegments();
      return;
    }

    double range = PortalGunConfig.TURRET_RANGE.get();
    Vec3 bodyForward = Vec3.directionFromRotation(0.0F, getBaseYaw());
    Vec3 start = getAimOrigin().add(bodyForward.scale(MODEL_LASER_FORWARD_OFFSET));
    PortalRayTrace.Result trace = PortalRayTrace.trace(this, start, getViewVector(1.0F), range, true, null);
    List<PortalRayTrace.Segment> segments = trace.segments();

    double distanceFromOrigin = 0.0D;
    int activeSegments = 0;
    for (int i = 0; i < segments.size(); i++) {
      PortalRayTrace.Segment segment = segments.get(i);
      double segmentLength = segment.start().distanceTo(segment.end());
      if (i > 0 && segment.level() instanceof ServerLevel segmentLevel) {
        refreshPortalLaserSegment(activeSegments++, segmentLevel, segment,
            distanceFromOrigin, range);
      }
      distanceFromOrigin += segmentLength;
    }

    discardPortalLaserSegmentsFrom(activeSegments);
  }

  private void refreshPortalLaserSegment(int index, ServerLevel level, PortalRayTrace.Segment traceSegment,
      double startDistance, double maxDistance) {
    TurretLaserSegmentEntity segment = index < portalLaserSegments.size() ? portalLaserSegments.get(index) : null;
    if (segment == null || segment.isRemoved() || segment.level() != level) {
      if (segment != null && !segment.isRemoved()) {
        segment.discard();
      }
      segment = TurretLaserSegmentEntity.create(level);
      segment.refresh(traceSegment.start(), traceSegment.end(), startDistance, maxDistance);
      if (index < portalLaserSegments.size()) {
        portalLaserSegments.set(index, segment);
      }
      else {
        portalLaserSegments.add(segment);
      }
      level.addFreshEntity(segment);
      return;
    }
    segment.refresh(traceSegment.start(), traceSegment.end(), startDistance, maxDistance);
  }

  private void clearPortalLaserSegments() {
    discardPortalLaserSegmentsFrom(0);
  }

  private void discardPortalLaserSegmentsFrom(int firstDiscarded) {
    for (int i = firstDiscarded; i < portalLaserSegments.size(); i++) {
      TurretLaserSegmentEntity segment = portalLaserSegments.get(i);
      if (segment != null && !segment.isRemoved()) {
        segment.discard();
      }
    }
    if (firstDiscarded < portalLaserSegments.size()) {
      portalLaserSegments.subList(firstDiscarded, portalLaserSegments.size()).clear();
    }
  }

  private void tickCombat() {
    if (tickCount % TARGET_SCAN_INTERVAL == 0 || !isTargetStillValid(target)) {
      TargetSolution acquired = acquireTarget();
      if (acquired != null) {
        target = acquired;
        targetMemory = TARGET_MEMORY_TICKS;
        idleTicks = 0;
        searchScanInitialized = false;
      }
      else if ((targetMemory -= TARGET_SCAN_INTERVAL) <= 0) {
        target = null;
      }
    }

    if (target == null) {
      setFiring(false);
      tickSearching();
      return;
    }

    target = refreshTargetSolution(target);
    if (target == null || !canAimAt(target.aimPoint())) {
      target = null;
      targetMemory = 0;
      setFiring(false);
      tickSearching();
      return;
    }
    aimAt(target.aimPoint());

    if (getDeployment() < FULL_DEPLOYMENT) {
      if (getDeployment() == 0) {
        playTurretSound(PortalGunRegistries.TURRET_MECHANICAL_DEPLOY.get(), SoundSource.NEUTRAL, 0.7F, 1.0F);
      }
      setTurretState(TurretState.DEPLOYING);
      setDeployment(getDeployment() + 1);
      if (getDeployment() == FULL_DEPLOYMENT) {
        playVoice(PortalGunRegistries.TURRET_DEPLOY.get(), 0.85F);
      }
      setFiring(false);
      return;
    }

    boolean becameActive = getTurretState() != TurretState.ACTIVE;
    setTurretState(TurretState.ACTIVE);
    if (becameActive) {
      playTurretSound(PortalGunRegistries.TURRET_MECHANICAL_ACTIVE.get(), SoundSource.NEUTRAL, 0.55F, 1.0F);
      playVoice(PortalGunRegistries.TURRET_ACTIVE.get(), 0.75F);
    }
    entityData.set(LASER_ACTIVE, true);
    setFiring(getVariant() != TurretVariant.DEFECTIVE);
    if (isFiring()) {
      tickFiringSounds();
    }
    if (--fireCooldown <= 0) {
      fireCooldown = FIRE_INTERVAL;
      if (getVariant() == TurretVariant.DEFECTIVE) {
        playVoice(PortalGunRegistries.TURRET_DEFECTIVE.get(), 0.75F);
      }
      else {
        fireAt(target.aimPoint());
      }
    }
  }

  private void tickSearching() {
    idleTicks++;
    entityData.set(LASER_ACTIVE, getDeployment() > 0);
    setFiring(false);
    if (getDeployment() > 0) {
      if (!grabbedUpright && idleTicks > 100) {
        if (getTurretState() != TurretState.RETRACTING) {
          playTurretSound(PortalGunRegistries.TURRET_MECHANICAL_RETRACT.get(), SoundSource.NEUTRAL, 0.65F, 1.0F);
          playVoice(PortalGunRegistries.TURRET_RETIRE.get(), 0.7F);
        }
        setTurretState(TurretState.RETRACTING);
        centerAimOnBase();
        setDeployment(getDeployment() - 1);
        if (getDeployment() == 0) {
          setTurretState(TurretState.RETRACTED);
          entityData.set(LASER_ACTIVE, false);
          centerAimOnBase();
        }
        return;
      }
      setTurretState(TurretState.SEARCHING);
      tickSearchAim();
      if (tickCount % SEARCH_VOICE_INTERVAL == 0) {
        playVoice(random.nextBoolean() ? PortalGunRegistries.TURRET_AUTOSEARCH.get() : PortalGunRegistries.TURRET_SEARCH.get(), 0.65F);
      }
    }
    else {
      setTurretState(TurretState.RETRACTED);
      centerAimOnBase();
      if (tickCount % 40 == 0) {
        targetMemory--;
      }
    }
  }

  private void tickOracle() {
    setFiring(false);
    if (getDeployment() < FULL_DEPLOYMENT) {
      setTurretState(TurretState.DEPLOYING);
      setDeployment(getDeployment() + 1);
    }
    else {
      setTurretState(TurretState.ACTIVE);
      setAimRotation(getBaseYaw() + Mth.sin(tickCount * 0.02F) * 12.0F, 0.0F);
      entityData.set(LASER_ACTIVE, false);
    }

    if (--voiceCooldown <= 0) {
      voiceCooldown = 1800 + random.nextInt(2600);
      playVoice(PortalGunRegistries.TURRET_ORACLE.get(), 0.9F);
    }
  }

  private void tickTipped() {
    if (++tippedTicks >= TIPPED_LIFETIME_TICKS) {
      kill();
      return;
    }
    if (onGround() && getDeltaMovement().horizontalDistanceSqr() < 0.0025D) {
      if (--voiceCooldown <= 0) {
        voiceCooldown = 1000 + random.nextInt(1000);
        playVoice(PortalGunRegistries.TURRET_TIPPED.get(), 0.75F);
      }
    }
  }

  private TargetSolution acquireTarget() {
    double range = PortalGunConfig.TURRET_RANGE.get();
    Vec3 eye = getAimOrigin();
    TargetSolution direct = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range),
            this::canTarget)
        .stream()
        .map(candidate -> directSolution(candidate, eye, range))
        .filter(solution -> solution != null)
        .min(Comparator.comparingDouble(solution -> solution.aimPoint().distanceToSqr(eye)))
        .orElse(null);
    if (direct != null || !PortalGunConfig.TURRET_SEES_THROUGH_PORTALS.get() || !(level() instanceof ServerLevel serverLevel)) {
      return direct;
    }

    return acquirePortalTarget(serverLevel, eye, range);
  }

  private TargetSolution directSolution(LivingEntity candidate, Vec3 eye, double range) {
    Vec3 aim = candidate.getEyePosition();
    Vec3 offset = aim.subtract(eye);
    if (offset.lengthSqr() > range * range || !isInsideAimArc(offset)) {
      return null;
    }
    PortalRayTrace.Result trace = PortalRayTrace.trace(this, eye, offset, offset.length(), true, null);
    return trace.blockHit() == null && trace.firstCrossing() == null
        ? new TargetSolution(candidate, aim, true)
        : null;
  }

  private TargetSolution acquirePortalTarget(ServerLevel sourceLevel, Vec3 eye, double range) {
    TargetSolution nearest = null;
    double nearestDistance = Double.POSITIVE_INFINITY;
    for (PortalEndpoint source : PortalLinkManager.getEndpoints(sourceLevel)) {
      PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(sourceLevel, source.portalKey());
      if (destination == null) {
        continue;
      }
      ServerLevel destinationLevel = sourceLevel.getServer().getLevel(destination.dimension());
      if (destinationLevel == null) {
        continue;
      }

      PortalTransform reverseTransform = PortalTransform.between(destination, source);
      AABB searchBounds = new AABB(destination.center(), destination.center()).inflate(range);
      List<LivingEntity> candidates = destinationLevel.getEntitiesOfClass(LivingEntity.class, searchBounds, this::canTarget);
      for (LivingEntity candidate : candidates) {
        Vec3 virtualAim = reverseTransform.transformPoint(candidate.getEyePosition());
        Vec3 offset = virtualAim.subtract(eye);
        double distance = offset.length();
        if (distance > range || !isInsideAimArc(offset)) {
          continue;
        }

        PortalRayTrace.Result trace = PortalRayTrace.trace(this, eye, offset, distance + 0.2D, true, null);
        if (trace.blockHit() != null || trace.firstCrossing() == null || trace.endLevel() != destinationLevel) {
          continue;
        }
        if (!source.portalKey().equals(trace.firstCrossing().source().portalKey())) {
          continue;
        }

        double distanceSqr = virtualAim.distanceToSqr(eye);
        if (distanceSqr < nearestDistance) {
          nearest = new TargetSolution(candidate, virtualAim, false);
          nearestDistance = distanceSqr;
        }
      }
    }
    return nearest;
  }

  private boolean isTargetStillValid(TargetSolution solution) {
    return solution != null && canTarget(solution.target()) && solution.target().level() instanceof ServerLevel;
  }

  private TargetSolution refreshTargetSolution(TargetSolution solution) {
    if (!isTargetStillValid(solution)) {
      return null;
    }
    return solution.direct()
        ? new TargetSolution(solution.target(), solution.target().getEyePosition(), true)
        : solution;
  }

  private boolean canTarget(LivingEntity candidate) {
    if (candidate == this || !candidate.isAlive() || candidate.isRemoved() || candidate.getType().is(IGNORED_TARGETS)
        || candidate instanceof TurretEntity turret && !canTargetTurret(turret)) {
      return false;
    }
    if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) {
      return false;
    }
    if (candidate instanceof Player player && PortalGunWhitelistMode.isWhitelistMode() && PortalGunWhitelistMode.isWhitelisted(player)) {
      return false;
    }
    if (isOwnedBy(candidate)) {
      return false;
    }
    if (isOwnedPet(candidate)) {
      return false;
    }

    int mode = PortalGunConfig.TURRET_TARGET_MODE.get();
    if (mode >= 2 && (candidate instanceof Player || candidate instanceof TamableAnimal tamable && tamable.isTame())) {
      return false;
    }
    if (mode >= 3 && (candidate instanceof Animal || candidate instanceof AbstractVillager)) {
      return false;
    }
    return mode < 4 || !(candidate instanceof Enemy);
  }

  private boolean canTargetTurret(TurretEntity turret) {
    return ownerUuid != null && turret.ownerUuid != null && !hasSameOwner(turret);
  }

  private boolean isInsideAimArc(Vec3 direction) {
    float targetYaw = (float) (Mth.atan2(-direction.x, direction.z) * Mth.RAD_TO_DEG);
    return Math.abs(Mth.wrapDegrees(targetYaw - getBaseYaw())) <= AIM_ARC;
  }

  private boolean canAimAt(Vec3 aimPoint) {
    Vec3 direction = aimPoint.subtract(getAimOrigin());
    return direction.lengthSqr() >= 1.0E-6D && isInsideAimArc(direction);
  }

  private void aimAt(Vec3 aimPoint) {
    Vec3 direction = aimPoint.subtract(getAimOrigin());
    double horizontal = direction.horizontalDistance();
    float yaw = (float) (Mth.atan2(-direction.x, direction.z) * Mth.RAD_TO_DEG);
    float pitch = (float) -(Mth.atan2(direction.y, horizontal) * Mth.RAD_TO_DEG);
    float clampedYaw = getBaseYaw() + Mth.clamp(Mth.wrapDegrees(yaw - getBaseYaw()), -AIM_ARC, AIM_ARC);
    setAimRotation(clampedYaw, Mth.clamp(pitch, -45.0F, 45.0F));
  }

  private void setAimRotation(float yaw, float pitch) {
    setYRot(yaw);
    setYHeadRot(yaw);
    setXRot(pitch);
  }

  private void centerAimOnBase() {
    setAimRotation(getBaseYaw(), 0.0F);
  }

  private void tickSearchAim() {
    if (!searchScanInitialized) {
      searchYawOffset = Mth.clamp(getRelativeAimYaw(), -AIM_ARC, AIM_ARC);
      searchPitch = Mth.clamp(getXRot(), -45.0F, 45.0F);
      if (Math.abs(searchYawOffset) >= AIM_ARC - SEARCH_SCAN_SPEED) {
        searchYawVelocity = searchYawOffset > 0.0F ? -SEARCH_SCAN_SPEED : SEARCH_SCAN_SPEED;
      }
      else if (Math.abs(searchYawVelocity) < 1.0E-4F) {
        searchYawVelocity = SEARCH_SCAN_SPEED;
      }
      searchScanInitialized = true;
    }

    setAimRotation(getBaseYaw() + searchYawOffset, searchPitch);
    searchPitch = approach(searchPitch, -2.0F, SEARCH_PITCH_SPEED);
    searchYawOffset += searchYawVelocity;
    if (searchYawOffset > AIM_ARC) {
      searchYawOffset = AIM_ARC;
      searchYawVelocity = -SEARCH_SCAN_SPEED;
    }
    else if (searchYawOffset < -AIM_ARC) {
      searchYawOffset = -AIM_ARC;
      searchYawVelocity = SEARCH_SCAN_SPEED;
    }
  }

  private static float approach(float value, float target, float step) {
    if (value < target) {
      return Math.min(value + step, target);
    }
    return Math.max(value - step, target);
  }

  private Vec3 getAimOrigin() {
    return position().add(0.0D, MODEL_AIM_HEIGHT, 0.0D);
  }

  public Vec3 getMuzzlePosition(int barrel, float partialTick) {
    return getBarrelPosition(barrel, partialTick, MODEL_BARREL_FORWARD_OFFSET);
  }

  private Vec3 getBarrelPosition(int barrel, float partialTick, double forwardOffset) {
    Vec3 origin = getPosition(partialTick).add(0.0D, MODEL_AIM_HEIGHT, 0.0D);
    Vec3 shotDirection = getViewVector(partialTick);
    float yaw = Mth.rotLerp(partialTick, yHeadRotO, yHeadRot);
    Vec3 right = Vec3.directionFromRotation(0.0F, yaw - 90.0F);
    double sideOffset = (barrel & 1) == 0 ? BARREL_SIDE_OFFSET : -BARREL_SIDE_OFFSET;
    double verticalOffset = barrel < 2 ? BARREL_VERTICAL_OFFSET : -BARREL_VERTICAL_OFFSET;
    return origin.add(shotDirection.scale(forwardOffset))
        .add(right.scale(sideOffset))
        .add(0.0D, verticalOffset, 0.0D);
  }

  private void fireAt(Vec3 aimPoint) {
    Vec3 origin = getAimOrigin();
    Vec3 direction = aimPoint.subtract(origin);
    if (direction.lengthSqr() < 1.0E-6D || !isInsideAimArc(direction)) {
      setFiring(false);
      return;
    }

    Vec3 shotDirection = direction.normalize();
    int barrel = nextBarrel;
    nextBarrel = (nextBarrel + 1) & 3;
    entityData.set(FIRING_BARREL, (byte) barrel);
    entityData.set(MUZZLE_FLASH_SEED, random.nextInt());
    TurretBulletEntity.shoot(level(), this,
        getBarrelPosition(barrel, 1.0F, BULLET_FORWARD_OFFSET), shotDirection);
    gameEvent(GameEvent.PROJECTILE_SHOOT);
  }

  private void tickFiringSounds() {
    if (--fireLoopSoundCooldown <= 0) {
      fireLoopSoundCooldown = FIRE_LOOP_SOUND_INTERVAL;
      playTurretSound(PortalGunRegistries.TURRET_LOOP.get(), SoundSource.HOSTILE, 0.24F, 1.0F);
    }
    if (--fireBurstSoundCooldown <= 0) {
      fireBurstSoundCooldown = FIRE_BURST_SOUND_INTERVAL;
      playTurretSound(nextFireSound(), SoundSource.HOSTILE, 1.0F, nextFireSoundPitch());
    }
  }

  private SoundEvent nextFireSound() {
    int index = random.nextInt(3);
    if (index == lastFireSound) {
      index = (index + 1 + random.nextInt(2)) % 3;
    }
    lastFireSound = index;
    return switch (index) {
      case 0 -> PortalGunRegistries.TURRET_FIRE_1.get();
      case 1 -> PortalGunRegistries.TURRET_FIRE_2.get();
      default -> PortalGunRegistries.TURRET_FIRE_3.get();
    };
  }

  private float nextFireSoundPitch() {
    return 1.0F / (0.9F + random.nextFloat() * 0.2F);
  }

  private void playTurretSound(SoundEvent sound, SoundSource source, float volume, float pitch) {
    level().playSound(null, getX(), getY(), getZ(), sound, source, volume * TURRET_SOUND_VOLUME_MULTIPLIER, pitch);
  }

  private void playVoice(SoundEvent sound, float volume) {
    if (tickCount < nextVoiceAllowedTick) {
      return;
    }
    level().playSound(null, getX(), getY(), getZ(), sound, SoundSource.NEUTRAL,
        volume * VOICE_VOLUME_MULTIPLIER * TURRET_SOUND_VOLUME_MULTIPLIER,
        0.97F + random.nextFloat() * 0.06F);
    nextVoiceAllowedTick = tickCount + voiceDurationTicks(sound);
  }

  private static int voiceDurationTicks(SoundEvent sound) {
    if (sound == PortalGunRegistries.TURRET_ORACLE.get()
        || sound == PortalGunRegistries.TURRET_DEFECTIVE.get()) {
      return 90;
    }
    if (sound == PortalGunRegistries.TURRET_LAUNCHED.get()
        || sound == PortalGunRegistries.TURRET_WITNESS_DEATH.get()
        || sound == PortalGunRegistries.TURRET_TIPPED.get()
        || sound == PortalGunRegistries.TURRET_PICKUP.get()) {
      return 65;
    }
    return 45;
  }

  private void stopTurretSounds() {
    if (!(level() instanceof ServerLevel serverLevel)) {
      return;
    }

    Vec3 position = position();
    for (ServerPlayer player : serverLevel.players()) {
      if (player.distanceToSqr(position) <= STOP_TURRET_SOUND_DISTANCE_SQR) {
        stopTurretSounds(player, SoundSource.NEUTRAL);
        stopTurretSounds(player, SoundSource.HOSTILE);
      }
    }
  }

  private static void stopTurretSounds(ServerPlayer player, SoundSource source) {
    for (SoundEvent sound : turretStopSounds()) {
      player.connection.send(new ClientboundStopSoundPacket(sound.getLocation(), source));
    }
  }

  private static List<SoundEvent> turretStopSounds() {
    return List.of(
        PortalGunRegistries.TURRET_ACTIVE.get(),
        PortalGunRegistries.TURRET_AUTOSEARCH.get(),
        PortalGunRegistries.TURRET_COLLIDE.get(),
        PortalGunRegistries.TURRET_DEPLOY.get(),
        PortalGunRegistries.TURRET_DISABLED.get(),
        PortalGunRegistries.TURRET_FIZZLER.get(),
        PortalGunRegistries.TURRET_PICKUP.get(),
        PortalGunRegistries.TURRET_RETIRE.get(),
        PortalGunRegistries.TURRET_SEARCH.get(),
        PortalGunRegistries.TURRET_SHOT_AT.get(),
        PortalGunRegistries.TURRET_TIPPED.get(),
        PortalGunRegistries.TURRET_FIRE.get(),
        PortalGunRegistries.TURRET_FIRE_1.get(),
        PortalGunRegistries.TURRET_FIRE_2.get(),
        PortalGunRegistries.TURRET_FIRE_3.get(),
        PortalGunRegistries.TURRET_LAUNCHED.get(),
        PortalGunRegistries.TURRET_ORACLE.get(),
        PortalGunRegistries.TURRET_DEFECTIVE.get(),
        PortalGunRegistries.TURRET_WITNESS_DEATH.get(),
        PortalGunRegistries.TURRET_SQUASHED.get(),
        PortalGunRegistries.TURRET_SHOT_BY_LASER.get(),
        PortalGunRegistries.TURRET_LIGHT_BRIDGE_BLOCK.get(),
        PortalGunRegistries.TURRET_STUCK_IN_TUBE.get(),
        PortalGunRegistries.TURRET_MECHANICAL_DEPLOY.get(),
        PortalGunRegistries.TURRET_MECHANICAL_RETRACT.get(),
        PortalGunRegistries.TURRET_MECHANICAL_ACTIVE.get(),
        PortalGunRegistries.TURRET_ALARM.get(),
        PortalGunRegistries.TURRET_PING.get(),
        PortalGunRegistries.TURRET_DIE.get(),
        PortalGunRegistries.TURRET_LOOP.get());
  }

  private void explode() {
    if (!(level() instanceof ServerLevel serverLevel)) {
      return;
    }
    float power = PortalGunConfig.TURRET_EXPLOSION_POWER.get().floatValue();
    discard();
    if (power > 0.0F) {
      serverLevel.explode(this, getX(), getY(), getZ(), power, Level.ExplosionInteraction.MOB);
    }
  }

  @Override
  public boolean hurt(DamageSource source, float amount) {
    if (PortalGunConfig.TURRET_INVINCIBLE.get() && !source.is(DamageTypes.GENERIC_KILL)) {
      return false;
    }
    boolean hurt = super.hurt(source, amount);
    if (hurt && isAlive()) {
      Entity directEntity = source.getDirectEntity();
      if (directEntity instanceof Projectile) {
        playVoice(PortalGunRegistries.TURRET_SHOT_AT.get(), 0.8F);
      }
      if (directEntity != null) {
        Vec3 impact = position().subtract(directEntity.position());
        if (impact.horizontalDistanceSqr() > 0.01D) {
          setTurretState(TurretState.TIPPED);
        }
      }
    }
    return hurt;
  }

  @Override
  protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
    super.dropCustomDeathLoot(level, source, recentlyHit);
    if (PortalGunConfig.TURRET_DROPS.get()) {
      spawnAtLocation(getVariantItem());
    }
  }

  @Override
  public void die(DamageSource source) {
    if (!dead) {
      for (TurretEntity turret : level().getEntitiesOfClass(TurretEntity.class, getBoundingBox().inflate(12.0D),
          turret -> turret != this && turret.isAlive())) {
        turret.playVoice(PortalGunRegistries.TURRET_WITNESS_DEATH.get(), 0.7F);
      }
    }
    super.die(source);
  }

  @Override
  public void remove(Entity.RemovalReason reason) {
    if (!level().isClientSide()) {
      stopTurretSounds();
      clearPortalLaserSegments();
    }
    super.remove(reason);
  }

  @Override
  protected SoundEvent getDeathSound() {
    return PortalGunRegistries.TURRET_DIE.get();
  }

  @Override
  protected float getSoundVolume() {
    return super.getSoundVolume() * TURRET_SOUND_VOLUME_MULTIPLIER;
  }

  @Override
  public ItemStack getPickResult() {
    return new ItemStack(getVariantItem());
  }

  private net.minecraft.world.level.ItemLike getVariantItem() {
    return switch (getVariant()) {
      case SENTRY -> PortalGunRegistries.SENTRY_TURRET_ITEM.get();
      case ORACLE -> PortalGunRegistries.ORACLE_TURRET_ITEM.get();
      case DEFECTIVE -> PortalGunRegistries.DEFECTIVE_TURRET_ITEM.get();
    };
  }

  @Override
  protected InteractionResult mobInteract(Player player, InteractionHand hand) {
    if (player.isShiftKeyDown() && isOwnedBy(player)) {
      if (!level().isClientSide()) {
        ItemStack stack = new ItemStack(getVariantItem());
        if (!player.getInventory().add(stack)) {
          player.drop(stack, false);
        }
        stopTurretSounds();
        discard();
      }
      return InteractionResult.sidedSuccess(level().isClientSide());
    }

    if (getTurretState() != TurretState.TIPPED || !player.getItemInHand(hand).isEmpty()) {
      return super.mobInteract(player, hand);
    }
    if (!level().isClientSide()) {
      setBaseYaw(player.getYRot());
      setAimRotation(player.getYRot(), 0.0F);
      setTurretState(getDeployment() > 0 ? TurretState.SEARCHING : TurretState.RETRACTED);
      voiceCooldown = 0;
      playVoice(PortalGunRegistries.TURRET_ACTIVE.get(), 0.75F);
    }
    return InteractionResult.sidedSuccess(level().isClientSide());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag tag) {
    super.readAdditionalSaveData(tag);
    setVariant(TurretVariant.byId(tag.getByte("variant")));
    setTurretState(TurretState.byId(tag.getByte("state")));
    setDeployment(tag.getInt("deployment"));
    setBaseYaw(tag.getFloat("baseYaw"));
    burningTicks = tag.getInt("burningTicks");
    idleTicks = tag.getInt("idleTicks");
    tippedTicks = tag.getInt("tippedTicks");
    ownerUuid = tag.hasUUID("ownerUuid") ? tag.getUUID("ownerUuid") : null;
    ownerName = tag.getString("ownerName");
    if (getDeployment() == 0 || getTurretState() == TurretState.RETRACTED) {
      centerAimOnBase();
    }
  }

  @Override
  public void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    tag.putByte("variant", (byte) getVariant().ordinal());
    tag.putByte("state", (byte) getTurretState().ordinal());
    tag.putInt("deployment", getDeployment());
    tag.putFloat("baseYaw", getBaseYaw());
    tag.putInt("burningTicks", burningTicks);
    tag.putInt("idleTicks", idleTicks);
    tag.putInt("tippedTicks", tippedTicks);
    if (ownerUuid != null) {
      tag.putUUID("ownerUuid", ownerUuid);
      tag.putString("ownerName", ownerName);
    }
  }

  @Override
  public boolean canBeLeashed() {
    return false;
  }

  @Override
  public boolean removeWhenFarAway(double distanceToClosestPlayer) {
    return false;
  }

  @Override
  public MobCategory getClassification(boolean forSpawnCount) {
    return MobCategory.MISC;
  }

  public enum TurretState {
    RETRACTED,
    DEPLOYING,
    ACTIVE,
    SEARCHING,
    RETRACTING,
    TIPPED,
    BURNING;

    private static TurretState byId(int id) {
      TurretState[] values = values();
      return values[Math.floorMod(id, values.length)];
    }
  }

  private record TargetSolution(LivingEntity target, Vec3 aimPoint, boolean direct) {}
}
