package me.ichun.mods.portalgun.server;

import java.util.List;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.entity.PortalProjectile;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class PortalMoonManager {
  private static final int BLOCK_PULL_INTERVAL_TICKS = 5;
  private static final int MAX_BLOCK_ATTEMPTS = 160;
  private static final int MAX_BLOCKS_PER_TICK = 3;

  private PortalMoonManager() {}

  public static void tick(ServerLevel level) {
    int range = PortalGunConfig.MOON_PORTAL_RANGE.get();
    if (!PortalGunConfig.MOON_PORTALS.get() || range <= 0) {
      return;
    }

    List<PortalLinkManager.PortalEndpoint> portals = PortalLinkManager.getMoonVacuumPortals(level);
    if (portals.isEmpty()) {
      return;
    }

    for (PortalLinkManager.PortalEndpoint portal : portals) {
      applyVacuum(level, portal, range);
    }
  }

  private static void applyVacuum(ServerLevel level, PortalLinkManager.PortalEndpoint portal, int range) {
    Vec3 center = PortalGeometry.planeCenter(portal);
    Vec3 normal = PortalGeometry.directionVector(portal.facing());
    Vec3 visibilityOrigin = center.add(normal.scale(0.75D));
    AABB pullArea = new AABB(
        center.x - range, center.y - range, center.z - range,
        center.x + range, center.y + range, center.z + range);

    AABB consumePlane = portalFlatPlaneBounds(portal, 0.02D).inflate(0.4D);
    for (Entity entity : level.getEntities((Entity) null, pullArea, entity -> !(entity instanceof PortalProjectile) && !entity.isRemoved())) {
      Vec3 entityCenter = entity.getBoundingBox().getCenter();
      if (!canSee(level, visibilityOrigin, entityCenter, null)) {
        continue;
      }
      if (entity.getBoundingBox().intersects(consumePlane)) {
        consume(entity);
        continue;
      }

      double distance = Math.max(0.001D, entityCenter.distanceTo(center));
      Vec3 pull = center.subtract(entityCenter).normalize();
      double strength = 0.08D + (1.0D - Math.min(1.0D, distance / range)) * 0.22D;
      entity.setDeltaMovement(entity.getDeltaMovement().add(pull.scale(strength)));
      entity.resetFallDistance();
      entity.hasImpulse = true;
    }

    if (level.getGameTime() % BLOCK_PULL_INTERVAL_TICKS == 0L) {
      pullBlocks(level, portal, center, visibilityOrigin, Math.min(range, 10));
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

  private static void pullBlocks(ServerLevel level, PortalLinkManager.PortalEndpoint portal, Vec3 center, Vec3 visibilityOrigin, int range) {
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
      Vec3 pull = center.subtract(blockEntity.getBoundingBox().getCenter()).normalize().scale(0.25D);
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

  private static AABB portalFlatPlaneBounds(PortalLinkManager.PortalEndpoint endpoint, double thickness) {
    AABB bounds = PortalGeometry.endpointBounds(endpoint).inflate(1.0E-5D);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    return switch (endpoint.facing().getAxis()) {
      case X -> new AABB(center.x - thickness, bounds.minY, bounds.minZ, center.x + thickness, bounds.maxY, bounds.maxZ);
      case Y -> new AABB(bounds.minX, center.y - thickness, bounds.minZ, bounds.maxX, center.y + thickness, bounds.maxZ);
      case Z -> new AABB(bounds.minX, bounds.minY, center.z - thickness, bounds.maxX, bounds.maxY, center.z + thickness);
    };
  }
}
