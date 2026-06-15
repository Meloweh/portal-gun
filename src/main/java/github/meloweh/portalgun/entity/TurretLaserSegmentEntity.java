package github.meloweh.portalgun.entity;

import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class TurretLaserSegmentEntity extends Entity {
  private static final EntityDataAccessor<Vector3f> END_OFFSET =
      SynchedEntityData.defineId(TurretLaserSegmentEntity.class, EntityDataSerializers.VECTOR3);
  private static final EntityDataAccessor<Float> START_DISTANCE =
      SynchedEntityData.defineId(TurretLaserSegmentEntity.class, EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Float> MAX_DISTANCE =
      SynchedEntityData.defineId(TurretLaserSegmentEntity.class, EntityDataSerializers.FLOAT);
  private static final int STALE_TICKS = 5;

  private int ticksSinceRefresh;

  public TurretLaserSegmentEntity(EntityType<? extends TurretLaserSegmentEntity> type, Level level) {
    super(type, level);
    noPhysics = true;
    noCulling = true;
  }

  public static TurretLaserSegmentEntity create(Level level) {
    return new TurretLaserSegmentEntity(PortalGunRegistries.TURRET_LASER_SEGMENT.get(), level);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(END_OFFSET, new Vector3f());
    builder.define(START_DISTANCE, 0.0F);
    builder.define(MAX_DISTANCE, 1.0F);
  }

  public void refresh(Vec3 start, Vec3 end, double startDistance, double maxDistance) {
    setPos(start);
    entityData.set(END_OFFSET, end.subtract(start).toVector3f());
    entityData.set(START_DISTANCE, (float) startDistance);
    entityData.set(MAX_DISTANCE, (float) Math.max(1.0D, maxDistance));
    ticksSinceRefresh = 0;
  }

  public Vec3 getEndOffset() {
    Vector3f offset = entityData.get(END_OFFSET);
    return new Vec3(offset.x(), offset.y(), offset.z());
  }

  public float getStartDistance() {
    return entityData.get(START_DISTANCE);
  }

  public float getMaxDistance() {
    return entityData.get(MAX_DISTANCE);
  }

  @Override
  public void tick() {
    super.tick();
    if (!level().isClientSide() && ++ticksSinceRefresh > STALE_TICKS) {
      discard();
    }
  }

  @Override
  public AABB getBoundingBoxForCulling() {
    return new AABB(position(), position().add(getEndOffset())).inflate(0.1D);
  }

  @Override
  public boolean shouldRenderAtSqrDistance(double distance) {
    return true;
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {
  }

  @Override
  public boolean isPickable() {
    return false;
  }
}
