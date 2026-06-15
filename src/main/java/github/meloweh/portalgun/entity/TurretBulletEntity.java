package github.meloweh.portalgun.entity;

import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalLinkManager.PortalCrossing;
import github.meloweh.portalgun.server.PortalTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.TintedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.teleportation.ServerTeleportationManager;

public class TurretBulletEntity extends Projectile {
  private static final double SPEED = 4.0D;
  private static final int MAX_LIFETIME = 40;

  public TurretBulletEntity(EntityType<? extends TurretBulletEntity> type, Level level) {
    super(type, level);
    setNoGravity(true);
  }

  public static void shoot(Level level, TurretEntity owner, Vec3 origin, Vec3 direction) {
    if (level.isClientSide() || direction.lengthSqr() < 1.0E-7D) {
      return;
    }
    TurretBulletEntity bullet = new TurretBulletEntity(PortalGunRegistries.TURRET_BULLET.get(), level);
    Vec3 movement = direction.normalize().scale(SPEED);
    bullet.setOwner(owner);
    bullet.setPos(origin);
    bullet.setDeltaMovement(movement);
    bullet.updateRotationFromMotion(movement);
    level.addFreshEntity(bullet);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
  }

  @Override
  public void tick() {
    super.tick();
    if (tickCount > MAX_LIFETIME || getDeltaMovement().lengthSqr() < 1.0E-7D) {
      discard();
      return;
    }

    Vec3 movement = getDeltaMovement();
    Vec3 from = position();
    Vec3 to = from.add(movement);
    HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
    PortalCrossing portalCrossing = PortalLinkManager.findFirstPortalCrossing(level(), from, to, null);
    if (portalCrossing != null && isBeforeHit(from, portalCrossing, hit)) {
      passThroughPortal(portalCrossing, movement);
      return;
    }

    if (hit.getType() == HitResult.Type.ENTITY) {
      onHitEntity((EntityHitResult) hit);
      discard();
      return;
    }
    if (hit.getType() == HitResult.Type.BLOCK) {
      BlockHitResult blockHit = (BlockHitResult) hit;
      if (tryBreakGlass(blockHit)) {
        Vec3 nudge = movement.normalize().scale(0.05D);
        setPos(blockHit.getLocation().add(nudge));
        return;
      }
      setPos(blockHit.getLocation());
      discard();
      return;
    }

    setPos(to);
    updateRotationFromMotion(movement);
  }

  private static boolean isBeforeHit(Vec3 from, PortalCrossing crossing, HitResult hit) {
    return hit.getType() == HitResult.Type.MISS
        || crossing.hitPosition().distanceToSqr(from) <= hit.getLocation().distanceToSqr(from) + 1.0E-6D;
  }

  private void passThroughPortal(PortalCrossing crossing, Vec3 movement) {
    PortalTransform transform = PortalTransform.between(crossing.source(), crossing.destination());
    Vec3 transformedMovement = transform.transformVector(movement);
    Vec3 transformedHit = transform.transformPoint(crossing.hitPosition());
    Vec3 exitDirection = transformedMovement.lengthSqr() > 1.0E-7D
        ? transformedMovement.normalize()
        : PortalGeometry.directionVector(crossing.destination().facing());
    Vec3 remainingMovement = transformedMovement.scale(Math.max(0.0D, 1.0D - crossing.fraction()));
    Vec3 target = transformedHit.add(exitDirection.scale(0.05D)).add(remainingMovement);

    TurretBulletEntity bullet = this;
    if (!crossing.destination().dimension().equals(level().dimension())) {
      if (level().isClientSide()) {
        discard();
        return;
      }
      bullet = ServerTeleportationManager.teleportRegularEntityTo(this, crossing.destination().dimension(), target);
    }
    else {
      bullet.setPos(target);
    }
    bullet.setDeltaMovement(transformedMovement);
    bullet.updateRotationFromMotion(transformedMovement);
  }

  @Override
  protected void onHitEntity(EntityHitResult hit) {
    super.onHitEntity(hit);
    if (level().isClientSide()) {
      return;
    }
    Entity owner = getOwner();
    LivingEntity livingOwner = owner instanceof LivingEntity living ? living : null;
    hit.getEntity().hurt(level().damageSources().mobProjectile(this, livingOwner),
        PortalGunConfig.TURRET_DAMAGE.get().floatValue());
  }

  @Override
  protected boolean canHitEntity(Entity entity) {
    if (!super.canHitEntity(entity)) {
      return false;
    }
    if (!(getOwner() instanceof TurretEntity ownerTurret)) {
      return true;
    }
    if (ownerTurret.isOwnedBy(entity)) {
      return false;
    }
    if (ownerTurret.isOwnedPet(entity)) {
      return false;
    }
    return !(entity instanceof TurretEntity targetTurret && ownerTurret.hasSameOwner(targetTurret));
  }

  private boolean tryBreakGlass(BlockHitResult hit) {
    if (!(level() instanceof ServerLevel serverLevel)) {
      return false;
    }
    int mode = PortalGunConfig.TURRET_BULLETS_BREAK_GLASS.get();
    if (mode <= 0) {
      return false;
    }

    BlockPos pos = hit.getBlockPos();
    BlockState state = serverLevel.getBlockState(pos);
    Block block = state.getBlock();
    boolean pane = block == Blocks.GLASS_PANE || block instanceof StainedGlassPaneBlock;
    boolean fullGlass = block == Blocks.GLASS || block instanceof StainedGlassBlock || block instanceof TintedGlassBlock;
    if (!pane && (mode < 2 || !fullGlass)) {
      return false;
    }
    return serverLevel.destroyBlock(pos, true, getOwner());
  }

  private void updateRotationFromMotion(Vec3 movement) {
    double horizontal = movement.horizontalDistance();
    setYRot((float) (Mth.atan2(movement.x, movement.z) * Mth.RAD_TO_DEG));
    setXRot((float) (Mth.atan2(movement.y, horizontal) * Mth.RAD_TO_DEG));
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
