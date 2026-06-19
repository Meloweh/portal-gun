package github.meloweh.portalgun.entity;

import github.meloweh.portalgun.block.HighEnergyPelletBlock;
import github.meloweh.portalgun.blockentity.HighEnergyPelletBlockEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalGeometry.PortalBasis;
import github.meloweh.portalgun.server.PortalGeometry.PortalSpan;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalLinkManager.PortalCrossing;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import github.meloweh.portalgun.server.PortalTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import qouteall.imm_ptl.core.teleportation.ServerTeleportationManager;

public class HighEnergyPelletEntity extends Projectile implements IEntityWithComplexSpawn {
  private static final EntityDataAccessor<Float> MOTION_X = SynchedEntityData.defineId(HighEnergyPelletEntity.class, EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Float> MOTION_Y = SynchedEntityData.defineId(HighEnergyPelletEntity.class, EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Float> MOTION_Z = SynchedEntityData.defineId(HighEnergyPelletEntity.class, EntityDataSerializers.FLOAT);

  private static final double SPEED = 0.275D;
  private static final int MAX_BOUNCES = 10;
  private static final int MAX_LIFETIME = 1200;
  private static final double MAX_ORIGIN_DISTANCE_SQR = 300.0D * 300.0D;
  private static final float DAMAGE = 20.0F;
  private static final float IMPACT_SOUND_VOLUME = 0.32F;
  private static final double PORTAL_EXIT_NUDGE = 0.05D;
  private static final double PORTAL_BLOCK_HIT_HANDOFF_DISTANCE = 0.35D;
  private static final double PORTAL_BLOCK_HIT_BOUND_MARGIN = 0.12D;
  private static final double PORTAL_HIT_EPSILON = 1.0E-5D;

  private ResourceKey<Level> originDimension = Level.OVERWORLD;
  private BlockPos originPos = BlockPos.ZERO;
  private int bounces;

  public HighEnergyPelletEntity(EntityType<? extends HighEnergyPelletEntity> type, Level level) {
    super(type, level);
    setNoGravity(true);
  }

  public static HighEnergyPelletEntity spawnFromBlock(ServerLevel level, BlockPos sourcePos, Direction facing,
      ResourceKey<Level> originDimension, BlockPos originPos) {
    HighEnergyPelletEntity pellet = new HighEnergyPelletEntity(PortalGunRegistries.HIGH_ENERGY_PELLET.get(), level);
    Vec3 direction = PortalGeometry.directionVector(facing);
    Vec3 position = Vec3.atCenterOf(sourcePos).add(direction.scale(0.62D));
    Vec3 movement = direction.scale(SPEED);
    pellet.originDimension = originDimension;
    pellet.originPos = originPos.immutable();
    pellet.setPos(position);
    pellet.setPelletMovement(movement);
    pellet.updateRotationFromMotion(movement);
    level.addFreshEntity(pellet);
    return pellet;
  }

  public ResourceKey<Level> getOriginDimension() {
    return originDimension;
  }

  public BlockPos getOriginPos() {
    return originPos;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(MOTION_X, 0.0F);
    builder.define(MOTION_Y, 0.0F);
    builder.define(MOTION_Z, 0.0F);
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      tickClient();
      return;
    }

    if (tickCount > MAX_LIFETIME || getDeltaMovement().lengthSqr() < 1.0E-7D || tooFarFromOrigin()) {
      expireAndScheduleRespawn();
      return;
    }

    Vec3 movement = getDeltaMovement();
    Vec3 from = position();
    Vec3 to = from.add(movement);
    if (!isPlayablePosition(to)) {
      expireAndScheduleRespawn();
      return;
    }

    HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
    PortalCrossing portalCrossing = PortalLinkManager.findFirstPortalCrossing(level(), from, to, null);
    if (portalCrossing != null && isBeforeHit(from, portalCrossing, hit)) {
      passThroughPortal(portalCrossing, movement);
      return;
    }

    if (hit.getType() == HitResult.Type.ENTITY) {
      onHitEntity((EntityHitResult) hit);
      return;
    }
    if (hit.getType() == HitResult.Type.BLOCK) {
      PortalCrossing blockHandoff = findPortalBlockHandoff(from, to, (BlockHitResult) hit, movement);
      if (blockHandoff != null) {
        passThroughPortal(blockHandoff, movement);
        return;
      }
      onHitBlock((BlockHitResult) hit, movement);
      return;
    }

    setPos(to);
    updateRotationFromMotion(movement);
  }

  private void tickClient() {
    Vec3 movement = getDeltaMovement();
    if (movement.lengthSqr() < 1.0E-7D) {
      movement = getSyncedMovement();
      if (movement.lengthSqr() < 1.0E-7D) {
        return;
      }
      setDeltaMovement(movement);
    }

    setPos(position().add(movement));
    updateRotationFromMotion(movement);
  }

  private boolean tooFarFromOrigin() {
    return level().dimension().equals(originDimension) && originPos != null
        && position().distanceToSqr(Vec3.atCenterOf(originPos)) > MAX_ORIGIN_DISTANCE_SQR;
  }

  private boolean isPlayablePosition(Vec3 position) {
    if (!(level() instanceof ServerLevel serverLevel)) {
      return true;
    }
    BlockPos blockPos = BlockPos.containing(position);
    if (blockPos.getY() < serverLevel.getMinBuildHeight() || blockPos.getY() >= serverLevel.getMaxBuildHeight()) {
      return false;
    }
    return serverLevel.isLoaded(blockPos);
  }

  private static boolean isBeforeHit(Vec3 from, PortalCrossing crossing, HitResult hit) {
    return hit.getType() == HitResult.Type.MISS
        || crossing.hitPosition().distanceToSqr(from) <= hit.getLocation().distanceToSqr(from) + PORTAL_HIT_EPSILON;
  }

  private PortalCrossing findPortalBlockHandoff(Vec3 from, Vec3 to, BlockHitResult hit, Vec3 movement) {
    if (movement.lengthSqr() < 1.0E-7D) {
      return null;
    }

    PortalCrossing nearest = null;
    double nearestDistance = Double.POSITIVE_INFINITY;
    for (PortalEndpoint source : PortalLinkManager.getEndpoints(level())) {
      PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(level(), source.portalKey());
      if (destination == null || source.portalKey().equals(destination.portalKey())) {
        continue;
      }

      PortalCrossing crossing = portalBlockHandoff(source, destination, from, to, hit, movement);
      if (crossing == null) {
        continue;
      }

      double distance = crossing.hitPosition().distanceToSqr(from);
      if (distance < nearestDistance) {
        nearest = crossing;
        nearestDistance = distance;
      }
    }
    return nearest;
  }

  private static PortalCrossing portalBlockHandoff(PortalEndpoint source, PortalEndpoint destination, Vec3 from, Vec3 to,
      BlockHitResult hit, Vec3 movement) {
    if (hit.getDirection() != source.facing()) {
      return null;
    }

    PortalBasis basis = PortalGeometry.basis(source);
    Vec3 center = PortalGeometry.planeCenter(source);
    if (movement.dot(basis.normal()) >= -1.0E-7D) {
      return null;
    }

    Vec3 localHit = PortalGeometry.localPosition(hit.getLocation(), center, basis);
    if (Math.abs(localHit.z) > PORTAL_BLOCK_HIT_HANDOFF_DISTANCE) {
      return null;
    }
    PortalSpan span = PortalGeometry.span(source, basis);
    if (localHit.x < span.minRight() - PORTAL_BLOCK_HIT_BOUND_MARGIN
        || localHit.x > span.maxRight() + PORTAL_BLOCK_HIT_BOUND_MARGIN
        || localHit.y < span.minUp() - PORTAL_BLOCK_HIT_BOUND_MARGIN
        || localHit.y > span.maxUp() + PORTAL_BLOCK_HIT_BOUND_MARGIN) {
      return null;
    }

    double fromDistance = from.subtract(center).dot(basis.normal());
    double toDistance = to.subtract(center).dot(basis.normal());
    if (fromDistance < -PORTAL_BLOCK_HIT_HANDOFF_DISTANCE || toDistance > PORTAL_BLOCK_HIT_HANDOFF_DISTANCE) {
      return null;
    }

    double fraction = 1.0D;
    double deltaDistance = toDistance - fromDistance;
    Vec3 hitPosition = hit.getLocation().subtract(basis.normal().scale(localHit.z));
    if (Math.abs(deltaDistance) > 1.0E-7D) {
      double planeFraction = -fromDistance / deltaDistance;
      if (planeFraction >= 0.0D && planeFraction <= 1.0D) {
        fraction = planeFraction;
        hitPosition = from.add(to.subtract(from).scale(planeFraction));
      }
    }
    return new PortalCrossing(source, destination, hitPosition, Mth.clamp(fraction, 0.0D, 1.0D));
  }

  private void passThroughPortal(PortalCrossing crossing, Vec3 movement) {
    PortalTransform transform = PortalTransform.between(crossing.source(), crossing.destination());
    Vec3 transformedMovement = transform.transformVector(movement);
    Vec3 transformedHit = transform.transformPoint(crossing.hitPosition());
    Vec3 exitDirection = transformedMovement.lengthSqr() > 1.0E-7D
        ? transformedMovement.normalize()
        : PortalGeometry.directionVector(crossing.destination().facing());
    Vec3 remainingMovement = transformedMovement.scale(Math.max(0.0D, 1.0D - Mth.clamp(crossing.fraction(), 0.0D, 1.0D)));
    Vec3 target = transformedHit.add(exitDirection.scale(PORTAL_EXIT_NUDGE)).add(remainingMovement);
    ServerLevel destinationLevel = level() instanceof ServerLevel serverLevel
        ? serverLevel.getServer().getLevel(crossing.destination().dimension())
        : null;
    if (level() instanceof ServerLevel && destinationLevel == null) {
      expireAndScheduleRespawn();
      return;
    }

    HighEnergyPelletEntity pellet = this;
    if (!crossing.destination().dimension().equals(level().dimension())) {
      if (level().isClientSide()) {
        discard();
        return;
      }
      pellet = ServerTeleportationManager.teleportRegularEntityTo(this, crossing.destination().dimension(), target);
    }
    else {
      pellet.setPos(target);
    }
    pellet.originDimension = originDimension;
    pellet.originPos = originPos;
    pellet.bounces = bounces;
    pellet.setPelletMovement(transformedMovement);
    pellet.updateRotationFromMotion(transformedMovement);
    pellet.hasImpulse = true;
  }

  @Override
  protected void onHitEntity(EntityHitResult hit) {
    super.onHitEntity(hit);
    if (!level().isClientSide() && hit.getEntity() instanceof LivingEntity living) {
      living.hurt(level().damageSources().mobProjectile(this, null), DAMAGE);
      Vec3 knockback = getDeltaMovement().lengthSqr() > 1.0E-7D ? getDeltaMovement().normalize().scale(1.2D) : Vec3.ZERO;
      living.push(knockback.x, 0.4D, knockback.z);
      playSoundAt(hit.getLocation(), PortalGunRegistries.HEP_PELLET_IMPACT.get(), IMPACT_SOUND_VOLUME, randomPitch());
    }
    expireAndScheduleRespawn();
  }

  private void onHitBlock(BlockHitResult hit, Vec3 movement) {
    if (tryCapture(hit, movement)) {
      return;
    }
    playSoundAt(hit.getLocation(), PortalGunRegistries.HEP_PELLET_IMPACT.get(), IMPACT_SOUND_VOLUME, randomPitch());

    Direction hitDirection = hit.getDirection();
    Vec3 bounced = switch (hitDirection.getAxis()) {
      case X -> new Vec3(-movement.x, movement.y, movement.z);
      case Y -> new Vec3(movement.x, -movement.y, movement.z);
      case Z -> new Vec3(movement.x, movement.y, -movement.z);
    };
    if (bounced.lengthSqr() < 1.0E-7D) {
      expireAndScheduleRespawn();
      return;
    }

    bounces++;
    if (bounces >= MAX_BOUNCES) {
      expireAndScheduleRespawn();
      return;
    }

    setPelletMovement(bounced);
    setPos(hit.getLocation().add(bounced.normalize().scale(0.05D)));
    updateRotationFromMotion(bounced);
  }

  private boolean tryCapture(BlockHitResult hit, Vec3 movement) {
    if (level().isClientSide()) {
      return false;
    }

    BlockState state = level().getBlockState(hit.getBlockPos());
    if (!(state.getBlock() instanceof HighEnergyPelletBlock block) || !block.isCatcher()
        || !(level().getBlockEntity(hit.getBlockPos()) instanceof HighEnergyPelletBlockEntity catcher)) {
      return false;
    }

    Direction facing = state.getValue(HighEnergyPelletBlock.FACING);
    Vec3 front = PortalGeometry.directionVector(facing);
    if (movement.lengthSqr() < 1.0E-7D || movement.normalize().dot(front) > -0.2D) {
      return false;
    }

    if (!catcher.capturePellet(this)) {
      return false;
    }
    discard();
    return true;
  }

  private void expireAndScheduleRespawn() {
    if (!level().isClientSide() && level().getServer() != null) {
      HighEnergyPelletBlockEntity.scheduleLauncherRespawn(level().getServer(), originDimension, originPos);
    }
    discard();
  }

  private void playSoundAt(Vec3 position, SoundEvent sound, float volume, float pitch) {
    if (!level().isClientSide()) {
      level().playSound(null, position.x, position.y, position.z, sound, SoundSource.BLOCKS, volume, pitch);
    }
  }

  private float randomPitch() {
    return 0.95F + random.nextFloat() * 0.1F;
  }

  @Override
  protected boolean canHitEntity(Entity entity) {
    return super.canHitEntity(entity) && !(entity instanceof HighEnergyPelletEntity);
  }

  @Override
  public boolean shouldBeSaved() {
    return false;
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {
    originDimension = readDimension(tag.getString("originDimension"));
    originPos = tag.contains("originX")
        ? new BlockPos(tag.getInt("originX"), tag.getInt("originY"), tag.getInt("originZ"))
        : BlockPos.ZERO;
    bounces = tag.getInt("bounces");
    setPelletMovement(new Vec3(tag.getDouble("motionX"), tag.getDouble("motionY"), tag.getDouble("motionZ")));
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {
    tag.putString("originDimension", originDimension.location().toString());
    tag.putInt("originX", originPos.getX());
    tag.putInt("originY", originPos.getY());
    tag.putInt("originZ", originPos.getZ());
    tag.putInt("bounces", bounces);
    Vec3 movement = getDeltaMovement();
    tag.putDouble("motionX", movement.x);
    tag.putDouble("motionY", movement.y);
    tag.putDouble("motionZ", movement.z);
  }

  @Override
  public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
    Vec3 movement = getDeltaMovement();
    buffer.writeUtf(originDimension.location().toString());
    buffer.writeBlockPos(originPos);
    buffer.writeVarInt(bounces);
    buffer.writeDouble(movement.x);
    buffer.writeDouble(movement.y);
    buffer.writeDouble(movement.z);
  }

  @Override
  public void readSpawnData(RegistryFriendlyByteBuf buffer) {
    originDimension = readDimension(buffer.readUtf());
    originPos = buffer.readBlockPos().immutable();
    bounces = buffer.readVarInt();
    Vec3 movement = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    setDeltaMovement(movement);
    updateRotationFromMotion(movement);
  }

  @Override
  public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
    super.onSyncedDataUpdated(key);
    if (level().isClientSide() && isMotionData(key)) {
      Vec3 movement = getSyncedMovement();
      if (movement.lengthSqr() >= 1.0E-7D) {
        setDeltaMovement(movement);
        updateRotationFromMotion(movement);
      }
    }
  }

  private boolean isMotionData(EntityDataAccessor<?> key) {
    return MOTION_X.equals(key) || MOTION_Y.equals(key) || MOTION_Z.equals(key);
  }

  private Vec3 getSyncedMovement() {
    return new Vec3(entityData.get(MOTION_X), entityData.get(MOTION_Y), entityData.get(MOTION_Z));
  }

  private void setPelletMovement(Vec3 movement) {
    setDeltaMovement(movement);
    if (!level().isClientSide()) {
      entityData.set(MOTION_X, (float) movement.x);
      entityData.set(MOTION_Y, (float) movement.y);
      entityData.set(MOTION_Z, (float) movement.z);
    }
  }

  public static ResourceKey<Level> readDimension(String dimensionId) {
    ResourceLocation id = ResourceLocation.tryParse(dimensionId);
    return id == null ? Level.OVERWORLD : ResourceKey.create(Registries.DIMENSION, id);
  }

  private void updateRotationFromMotion(Vec3 movement) {
    double horizontal = movement.horizontalDistance();
    setYRot((float) (Mth.atan2(movement.x, movement.z) * Mth.RAD_TO_DEG));
    setXRot((float) (Mth.atan2(movement.y, horizontal) * Mth.RAD_TO_DEG));
  }

  @Override
  public boolean isPickable() {
    return false;
  }

  @Override
  public boolean fireImmune() {
    return true;
  }
}
