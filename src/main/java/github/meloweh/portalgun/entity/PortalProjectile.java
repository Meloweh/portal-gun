package github.meloweh.portalgun.entity;

import java.util.ArrayList;
import java.util.List;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalLinkManager.PortalCrossing;
import github.meloweh.portalgun.server.PortalMoonManager;
import github.meloweh.portalgun.server.PortalTransform;
import github.meloweh.portalgun.world.PortalGunDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import qouteall.imm_ptl.core.teleportation.ServerTeleportationManager;

public class PortalProjectile extends Entity implements IEntityWithComplexSpawn {
  private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(PortalProjectile.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> TYPE_A = SynchedEntityData.defineId(PortalProjectile.class, EntityDataSerializers.BOOLEAN);
  private static final double SPEED = 4.99D;
  private static final double CURSOR_AIM_RAYCAST_LIMIT = 511.0D;

  private int portalWidth = 1;
  private int portalHeight = 2;
  private String portalKey = "unknown:a";
  private Vec3 spawnPosition = Vec3.ZERO;
  private Vec3 renderOffset = Vec3.ZERO;
  private int impactTicks;

  public PortalProjectile(EntityType<? extends PortalProjectile> type, Level level) {
    super(type, level);
    setNoGravity(true);
  }

  public static void shoot(Level level, Player player, ItemStack stack, boolean typeA) {
    shoot(level, player, stack, typeA, player.getEyePosition(), player.getLookAngle());
  }

  public static void shoot(Level level, Player player, ItemStack stack, boolean typeA, Vec3 requestedAimOrigin, Vec3 requestedAimDirection) {
    PortalProjectile projectile = new PortalProjectile(PortalGunRegistries.PORTAL_PROJECTILE.get(), level);
    projectile.portalWidth = PortalGunItem.getPortalWidth(stack);
    projectile.portalHeight = PortalGunItem.getPortalHeight(stack);
    projectile.portalKey = PortalGunItem.getPortalKey(stack, typeA);
    projectile.entityData.set(COLOUR, PortalGunItem.getPortalColour(stack, typeA));
    projectile.entityData.set(TYPE_A, typeA);

    Vec3 serverEye = player.getEyePosition();
    Vec3 look = sanitizeAimDirection(requestedAimDirection, player.getLookAngle());
    Vec3 aimOrigin = sanitizeAimOrigin(requestedAimOrigin, serverEye);
    Vec3 muzzle = serverEye.add(getMuzzleRenderOffset(player, stack, look));
    Vec3 target = findCursorAimTarget(level, player, aimOrigin, look);
    Vec3 initialMovement = target.subtract(aimOrigin);
    if (initialMovement.lengthSqr() < 1.0E-7D) {
      initialMovement = look;
    }
    initialMovement = initialMovement.normalize().scale(SPEED);

    projectile.spawnPosition = aimOrigin;
    projectile.renderOffset = muzzle.subtract(aimOrigin);
    projectile.setPos(aimOrigin.x, aimOrigin.y, aimOrigin.z);
    projectile.setDeltaMovement(initialMovement);
    projectile.updateRotationFromMotion(initialMovement);
    level.addFreshEntity(projectile);
  }

  private static Vec3 sanitizeAimOrigin(Vec3 aimOrigin, Vec3 fallback) {
    if (!isFinite(aimOrigin) || aimOrigin.distanceToSqr(fallback) > 9.0D) {
      return fallback;
    }
    return aimOrigin;
  }

  private static Vec3 sanitizeAimDirection(Vec3 aimDirection, Vec3 fallback) {
    Vec3 direction = isFinite(aimDirection) && aimDirection.lengthSqr() > 1.0E-7D ? aimDirection : fallback;
    if (!isFinite(direction) || direction.lengthSqr() < 1.0E-7D) {
      return new Vec3(0.0D, 0.0D, 1.0D);
    }
    return direction.normalize();
  }

  private static boolean isFinite(Vec3 vec) {
    return Double.isFinite(vec.x) && Double.isFinite(vec.y) && Double.isFinite(vec.z);
  }

  private static Vec3 findCursorAimTarget(Level level, Player player, Vec3 eye, Vec3 look) {
    double rayDistance = Math.min(CURSOR_AIM_RAYCAST_LIMIT, Math.max(1, PortalGunConfig.MAX_SHOOT_DISTANCE.get()));
    Vec3 farTarget = eye.add(look.scale(rayDistance));
    HitResult hit = level.clip(new ClipContext(eye, farTarget, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
    return hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : farTarget;
  }

  public int getColour() {
    return entityData.get(COLOUR);
  }

  public boolean isTypeA() {
    return entityData.get(TYPE_A);
  }

  public Vec3 getRenderOffset(float partialTick) {
    if (impactTicks > 0 || renderOffset.lengthSqr() < 1.0E-7D) {
      return Vec3.ZERO;
    }

    float progress = 1.0F - Mth.clamp((tickCount + partialTick) / 5.0F, 0.0F, 1.0F);
    return renderOffset.scale(progress);
  }

  public static boolean removePlaceholderPortals(Level level, ItemStack stack, Boolean typeA) {
    if (typeA == null) {
      boolean removedA = removePlaceholderPortal(level, PortalGunItem.getPortalKey(stack, true));
      boolean removedB = removePlaceholderPortal(level, PortalGunItem.getPortalKey(stack, false));
      return removedA || removedB;
    }
    return removePlaceholderPortal(level, PortalGunItem.getPortalKey(stack, typeA));
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(COLOUR, 0x37A6FF);
    builder.define(TYPE_A, true);
  }

  @Override
  public void tick() {
    super.tick();

    if (hasExpired()) {
      discard();
      return;
    }

    if (impactTicks > 0) {
      if (--impactTicks <= 0) {
        discard();
      }
      return;
    }

    Vec3 movement = getDeltaMovement();
    Vec3 from = position();
    Vec3 to = from.add(movement);
    if (tryCreateMoonPortal(to)) {
      return;
    }

    HitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    PortalCrossing portalCrossing = PortalLinkManager.findFirstPortalCrossing(level(), from, to, null);
    if (portalCrossing != null && isPortalCrossingBeforeBlockHit(from, portalCrossing, hit)) {
      passThroughPortal(portalCrossing, movement);
      return;
    }

    if (hit.getType() == HitResult.Type.BLOCK) {
      setPos(hit.getLocation());
      setDeltaMovement(Vec3.ZERO);
      handleBlockHit((BlockHitResult) hit, movement);
      impactTicks = 2;
      return;
    }

    setPos(to.x, to.y, to.z);
    updateRotationFromMotion(movement);
  }

  private static boolean isPortalCrossingBeforeBlockHit(Vec3 from, PortalCrossing portalCrossing, HitResult hit) {
    return hit.getType() != HitResult.Type.BLOCK
        || portalCrossing.hitPosition().distanceToSqr(from) <= hit.getLocation().distanceToSqr(from) + 1.0E-6D;
  }

  private void passThroughPortal(PortalCrossing portalCrossing, Vec3 movement) {
    PortalTransform transform = PortalTransform.between(portalCrossing.source(), portalCrossing.destination());
    Vec3 transformedMovement = transform.transformVector(movement);
    Vec3 transformedHit = transform.transformPoint(portalCrossing.hitPosition());
    Vec3 exitDirection = transformedMovement.lengthSqr() > 1.0E-7D
        ? transformedMovement.normalize()
        : PortalGeometry.directionVector(portalCrossing.destination().facing());
    Vec3 remainingMovement = transformedMovement.scale(Math.max(0.0D, 1.0D - portalCrossing.fraction()));
    Vec3 target = transformedHit.add(exitDirection.scale(0.05D)).add(remainingMovement);
    Vec3 transformedSpawnPosition = transform.transformPoint(spawnPosition);
    Vec3 transformedRenderOffset = transform.transformVector(renderOffset);

    PortalProjectile projectile = this;
    if (!portalCrossing.destination().dimension().equals(level().dimension())) {
      if (level().isClientSide()) {
        discard();
        return;
      }
      projectile = ServerTeleportationManager.teleportRegularEntityTo(this, portalCrossing.destination().dimension(), target);
    }
    else {
      projectile.setPos(target.x, target.y, target.z);
    }
    projectile.spawnPosition = transformedSpawnPosition;
    projectile.renderOffset = transformedRenderOffset;
    projectile.setDeltaMovement(transformedMovement);
    projectile.updateRotationFromMotion(transformedMovement);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {
    entityData.set(COLOUR, tag.getInt("colour"));
    entityData.set(TYPE_A, tag.getBoolean("typeA"));
    portalWidth = Math.max(1, tag.getInt("portalWidth"));
    portalHeight = Math.max(2, tag.getInt("portalHeight"));
    portalKey = tag.getString("portalKey");
    spawnPosition = new Vec3(tag.getDouble("spawnX"), tag.getDouble("spawnY"), tag.getDouble("spawnZ"));
    renderOffset = new Vec3(tag.getDouble("renderOffsetX"), tag.getDouble("renderOffsetY"), tag.getDouble("renderOffsetZ"));
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {
    tag.putInt("colour", getColour());
    tag.putBoolean("typeA", isTypeA());
    tag.putInt("portalWidth", portalWidth);
    tag.putInt("portalHeight", portalHeight);
    tag.putString("portalKey", portalKey);
    tag.putDouble("spawnX", spawnPosition.x);
    tag.putDouble("spawnY", spawnPosition.y);
    tag.putDouble("spawnZ", spawnPosition.z);
    tag.putDouble("renderOffsetX", renderOffset.x);
    tag.putDouble("renderOffsetY", renderOffset.y);
    tag.putDouble("renderOffsetZ", renderOffset.z);
  }

  @Override
  public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
    Vec3 movement = getDeltaMovement();
    buffer.writeDouble(spawnPosition.x);
    buffer.writeDouble(spawnPosition.y);
    buffer.writeDouble(spawnPosition.z);
    buffer.writeDouble(movement.x);
    buffer.writeDouble(movement.y);
    buffer.writeDouble(movement.z);
    buffer.writeDouble(renderOffset.x);
    buffer.writeDouble(renderOffset.y);
    buffer.writeDouble(renderOffset.z);
    buffer.writeVarInt(portalWidth);
    buffer.writeVarInt(portalHeight);
    buffer.writeUtf(portalKey);
  }

  @Override
  public void readSpawnData(RegistryFriendlyByteBuf buffer) {
    spawnPosition = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    setDeltaMovement(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    renderOffset = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    portalWidth = Math.max(1, buffer.readVarInt());
    portalHeight = Math.max(2, buffer.readVarInt());
    portalKey = buffer.readUtf();
  }

  @Override
  public boolean isPickable() {
    return false;
  }

  @Override
  public boolean fireImmune() {
    return true;
  }

  private void handleBlockHit(BlockHitResult hit, Vec3 impactMovement) {
    if (level().isClientSide()) {
      return;
    }

    boolean placed = placePlaceholderPortal(hit, impactMovement);
    level().playSound(null, blockPosition(), placed
            ? (isTypeA() ? PortalGunRegistries.PORTAL_OPEN_BLUE.get() : PortalGunRegistries.PORTAL_OPEN_RED.get())
            : PortalGunRegistries.PORTAL_INVALID_SURFACE.get(),
        SoundSource.BLOCKS, placed ? 0.28F : 0.21F, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.1F);
  }

  private boolean tryCreateMoonPortal(Vec3 nextPosition) {
    if (!PortalGunConfig.MOON_PORTALS.get()
        || level().isClientSide()
        || getDeltaMovement().y <= 0.0D
        || !canShootCelestialPortal()) {
      return false;
    }
    if (nextPosition.y < level().getMaxBuildHeight()) {
      return false;
    }

    int skyY = Mth.clamp(Mth.floor(getY()), level().getMinBuildHeight() + 1, level().getMaxBuildHeight() - 1);
    BlockPos skyPos = BlockPos.containing(getX(), skyY, getZ());
    if (!level().canSeeSkyFromBelowWater(skyPos)) {
      return false;
    }

    boolean placed = PortalMoonManager.createCelestialPortal((net.minecraft.server.level.ServerLevel) level(), portalKey, isTypeA(), getColour(),
        portalWidth, portalHeight);
    level().playSound(null, getX(), getY(), getZ(),
        placed ? (isTypeA() ? PortalGunRegistries.PORTAL_OPEN_BLUE.get() : PortalGunRegistries.PORTAL_OPEN_RED.get())
            : PortalGunRegistries.PORTAL_INVALID_SURFACE.get(),
        SoundSource.BLOCKS, placed ? 0.28F : 0.21F, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.1F);
    discard();
    return true;
  }

  private boolean canShootCelestialPortal() {
    if (!level().dimensionType().hasSkyLight()) {
      return false;
    }
    if (level().dimension().equals(PortalGunDimensions.MOON)) {
      return true;
    }
    return level().dimensionType().natural() && level().isNight();
  }

  private boolean hasExpired() {
    int maxDistance = Math.max(1, PortalGunConfig.MAX_SHOOT_DISTANCE.get());
    double maxDistanceWithMargin = maxDistance + SPEED;
    return tickCount > maxDistance / SPEED + 10.0D
        || spawnPosition.distanceToSqr(position()) > maxDistanceWithMargin * maxDistanceWithMargin;
  }

  private boolean placePlaceholderPortal(BlockHitResult hit, Vec3 impactMovement) {
    Direction face = hit.getDirection();
    BlockPos surfacePos = hit.getBlockPos();
    BlockState surface = level().getBlockState(surfacePos);
    if (!surface.isFaceSturdy(level(), surfacePos, face)) {
      return false;
    }

    Direction extension = face.getAxis().isVertical() ? horizontalDirectionFromMotion(impactMovement) : Direction.UP;
    int width = Math.max(1, portalWidth);
    int height = Math.max(2, portalHeight);
    PortalCandidate candidate = findPortalPlacement(surfacePos, hit.getLocation(), face, extension, width, height);
    if (candidate == null) {
      return false;
    }

    removePreviousPlaceholderPortal();
    PortalGunPortal portal = PortalGunPortal.create(level(), portalKey, isTypeA(), getColour(), face, extension, candidate.positions(), width, height);
    level().addFreshEntity(portal);
    PortalLinkManager.registerFromEntity(level(), portal);
    portal.refreshImmersiveLink();
    PortalLinkManager.refreshPairedPortalEntityLink(level(), portalKey);
    return true;
  }

  private PortalCandidate findPortalPlacement(BlockPos surfacePos, Vec3 hitLocation, Direction face, Direction extension, int width, int height) {
    Direction widthDirection = portalWidthDirection(face, extension);
    PortalCandidate bestCandidate = null;
    double bestDistance = Double.MAX_VALUE;
    for (int hitWidthIndex = 0; hitWidthIndex < width; hitWidthIndex++) {
      for (int hitHeightIndex = 0; hitHeightIndex < height; hitHeightIndex++) {
        BlockPos supportOrigin = surfacePos.relative(widthDirection, -hitWidthIndex).relative(extension, -hitHeightIndex);
        List<BlockPos> positions = getValidPortalPositions(supportOrigin, face, extension, widthDirection, width, height);
        if (positions.isEmpty() || overlapsOtherPortal(positions)) {
          continue;
        }

        Vec3 center = PortalGeometry.averageCenter(positions);
        double distance = center.distanceToSqr(hitLocation);
        if (distance < bestDistance) {
          bestDistance = distance;
          bestCandidate = new PortalCandidate(positions);
        }
      }
    }
    return bestCandidate;
  }

  private List<BlockPos> getValidPortalPositions(BlockPos supportOrigin, Direction face, Direction extension, Direction widthDirection, int width, int height) {
    List<BlockPos> positions = new ArrayList<>(width * height);
    for (int heightIndex = 0; heightIndex < height; heightIndex++) {
      for (int widthIndex = 0; widthIndex < width; widthIndex++) {
        BlockPos supportPos = supportOrigin.relative(widthDirection, widthIndex).relative(extension, heightIndex);
        if (!level().getBlockState(supportPos).isFaceSturdy(level(), supportPos, face)) {
          return List.of();
        }

        BlockPos portalPos = supportPos.relative(face);
        if (!canReplaceWithPortal(portalPos)) {
          return List.of();
        }
        positions.add(portalPos);
      }
    }
    return positions;
  }

  private boolean overlapsOtherPortal(List<BlockPos> positions) {
    if (positions.isEmpty()) {
      return false;
    }

    AABB bounds = PortalGeometry.blockBounds(positions).inflate(0.05D);
    for (PortalGunPortal portal : level().getEntitiesOfClass(PortalGunPortal.class, bounds,
        portal -> !portal.isRemoved() && !portalKey.equals(portal.getPortalKey()))) {
      for (BlockPos pos : positions) {
        if (portal.getPortalPositions().contains(pos)) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean canReplaceWithPortal(BlockPos pos) {
    BlockState state = level().getBlockState(pos);
    return state.isAir() || state.getCollisionShape(level(), pos).isEmpty() || state.is(PortalGunRegistries.PORTAL_BLOCK.get());
  }

  private Direction horizontalDirectionFromMotion(Vec3 movement) {
    if (Math.abs(movement.x) > Math.abs(movement.z)) {
      return movement.x >= 0.0D ? Direction.EAST : Direction.WEST;
    }
    return movement.z >= 0.0D ? Direction.SOUTH : Direction.NORTH;
  }

  private static Direction portalWidthDirection(Direction face, Direction extension) {
    if (face == Direction.NORTH || face == Direction.SOUTH) {
      return Direction.EAST;
    }
    if (face == Direction.WEST || face == Direction.EAST) {
      return Direction.SOUTH;
    }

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

  private void removePreviousPlaceholderPortal() {
    removePlaceholderPortal(level(), portalKey);
  }

  private static boolean removePlaceholderPortal(Level level, String portalKey) {
    return PortalLinkManager.removePlaceholderPortal(level, portalKey);
  }

  private void updateRotationFromMotion(Vec3 movement) {
    double horizontal = movement.horizontalDistance();
    setYRot((float) (Mth.atan2(movement.x, movement.z) * Mth.RAD_TO_DEG));
    setXRot((float) (Mth.atan2(movement.y, horizontal) * Mth.RAD_TO_DEG));
  }

  private static Vec3 getMuzzleRenderOffset(Player player, ItemStack stack, Vec3 look) {
    Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
    if (right.lengthSqr() < 1.0E-4D) {
      double yaw = player.getYRot() * Mth.DEG_TO_RAD;
      right = new Vec3(-Mth.cos((float) yaw), 0.0D, -Mth.sin((float) yaw));
    }
    right = right.normalize();
    if (!isHeldInRightHand(player, stack)) {
      right = right.scale(-1.0D);
    }

    return look.scale(0.28D).add(right.scale(0.34D)).add(0.0D, -0.38D, 0.0D);
  }

  private static boolean isHeldInRightHand(Player player, ItemStack stack) {
    ItemStack mainHand = player.getMainHandItem();
    if (mainHand == stack || PortalGunItem.isPortalGun(mainHand)) {
      return player.getMainArm() == HumanoidArm.RIGHT;
    }

    ItemStack offHand = player.getOffhandItem();
    if (offHand == stack || PortalGunItem.isPortalGun(offHand)) {
      return player.getMainArm() == HumanoidArm.LEFT;
    }

    return true;
  }

  private record PortalCandidate(List<BlockPos> positions) {}
}
