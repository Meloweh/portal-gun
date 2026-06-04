package me.ichun.mods.portalgun.entity;

import java.util.ArrayList;
import java.util.List;
import me.ichun.mods.portalgun.block.PortalBlock;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import me.ichun.mods.portalgun.item.PortalGunItem;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class PortalProjectile extends Entity {
  private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(PortalProjectile.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> TYPE_A = SynchedEntityData.defineId(PortalProjectile.class, EntityDataSerializers.BOOLEAN);
  private static final double SPEED = 4.99D;
  private static final int MAX_TICKS = 80;
  private static final double MAX_DISTANCE_SQUARED = 100.0D * 100.0D;

  private int portalWidth = 1;
  private int portalHeight = 2;
  private String portalKey = "unknown:a";
  private Vec3 spawnPosition = Vec3.ZERO;

  public PortalProjectile(EntityType<? extends PortalProjectile> type, Level level) {
    super(type, level);
    setNoGravity(true);
  }

  public static void shoot(Level level, Player player, ItemStack stack, boolean typeA) {
    PortalProjectile projectile = new PortalProjectile(PortalGunRegistries.PORTAL_PROJECTILE.get(), level);
    projectile.portalWidth = PortalGunItem.getPortalWidth(stack);
    projectile.portalHeight = PortalGunItem.getPortalHeight(stack);
    projectile.portalKey = PortalGunItem.getPortalKey(stack, typeA);
    projectile.entityData.set(COLOUR, PortalGunItem.getPortalColour(stack, typeA));
    projectile.entityData.set(TYPE_A, typeA);

    Vec3 eye = player.getEyePosition();
    Vec3 look = player.getLookAngle().normalize();
    projectile.spawnPosition = eye;
    projectile.setPos(eye.x, eye.y - 0.1D, eye.z);
    projectile.setDeltaMovement(look.scale(SPEED));
    projectile.setRot(player.getYRot(), player.getXRot());
    level.addFreshEntity(projectile);
  }

  public int getColour() {
    return entityData.get(COLOUR);
  }

  public boolean isTypeA() {
    return entityData.get(TYPE_A);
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
  protected void defineSynchedData() {
    entityData.define(COLOUR, 0x37A6FF);
    entityData.define(TYPE_A, true);
  }

  @Override
  public void tick() {
    super.tick();

    if (tickCount > MAX_TICKS || spawnPosition.distanceToSqr(position()) > MAX_DISTANCE_SQUARED) {
      discard();
      return;
    }

    Vec3 movement = getDeltaMovement();
    Vec3 from = position();
    Vec3 to = from.add(movement);
    HitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    if (hit.getType() == HitResult.Type.BLOCK) {
      handleBlockHit((BlockHitResult) hit);
      discard();
      return;
    }

    move(MoverType.SELF, movement);
    updateRotationFromMotion(movement);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {
    entityData.set(COLOUR, tag.getInt("colour"));
    entityData.set(TYPE_A, tag.getBoolean("typeA"));
    portalWidth = Math.max(1, tag.getInt("portalWidth"));
    portalHeight = Math.max(2, tag.getInt("portalHeight"));
    portalKey = tag.getString("portalKey");
    spawnPosition = new Vec3(tag.getDouble("spawnX"), tag.getDouble("spawnY"), tag.getDouble("spawnZ"));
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
  }

  @Override
  public Packet<ClientGamePacketListener> getAddEntityPacket() {
    return NetworkHooks.getEntitySpawningPacket(this);
  }

  @Override
  public boolean isPickable() {
    return false;
  }

  @Override
  public boolean fireImmune() {
    return true;
  }

  private void handleBlockHit(BlockHitResult hit) {
    if (level().isClientSide()) {
      return;
    }

    boolean placed = placePlaceholderPortal(hit);
    level().playSound(null, blockPosition(), placed
            ? (isTypeA() ? PortalGunRegistries.PORTAL_OPEN_BLUE.get() : PortalGunRegistries.PORTAL_OPEN_RED.get())
            : PortalGunRegistries.PORTAL_INVALID_SURFACE.get(),
        SoundSource.BLOCKS, placed ? 0.4F : 0.3F, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.1F);
  }

  private boolean placePlaceholderPortal(BlockHitResult hit) {
    Direction face = hit.getDirection();
    BlockPos surfacePos = hit.getBlockPos();
    BlockState surface = level().getBlockState(surfacePos);
    if (!surface.isFaceSturdy(level(), surfacePos, face)) {
      return false;
    }

    Direction extension = face.getAxis().isVertical() ? horizontalDirectionFromMotion() : Direction.UP;
    List<BlockPos> portalPositions = new ArrayList<>();
    BlockPos base = surfacePos.relative(face);
    for (int y = 0; y < Math.max(2, portalHeight); y++) {
      portalPositions.add(base.relative(extension, y));
    }

    for (BlockPos pos : portalPositions) {
      if (!canReplaceWithPortal(pos)) {
        return false;
      }
    }

    removePreviousPlaceholderPortal();
    int height = Math.max(2, portalHeight);
    BlockState portalState = PortalGunRegistries.PORTAL_BLOCK.get().defaultBlockState()
        .setValue(PortalBlock.FACING, face)
        .setValue(PortalBlock.TYPE_A, isTypeA());
    for (int i = 0; i < portalPositions.size(); i++) {
      BlockPos pos = portalPositions.get(i);
      level().setBlock(pos, portalState, Block.UPDATE_ALL);
      if (level().getBlockEntity(pos) instanceof PortalBlockEntity portalBlockEntity) {
        portalBlockEntity.configure(portalKey, isTypeA(), getColour(), face, extension, i, height);
      }
    }
    rememberPlaceholderPortal(portalPositions, face, extension);
    return true;
  }

  private boolean canReplaceWithPortal(BlockPos pos) {
    BlockState state = level().getBlockState(pos);
    return state.isAir() || state.getCollisionShape(level(), pos).isEmpty() || state.is(PortalGunRegistries.PORTAL_BLOCK.get());
  }

  private Direction horizontalDirectionFromMotion() {
    Vec3 movement = getDeltaMovement();
    if (Math.abs(movement.x) > Math.abs(movement.z)) {
      return movement.x >= 0.0D ? Direction.EAST : Direction.WEST;
    }
    return movement.z >= 0.0D ? Direction.SOUTH : Direction.NORTH;
  }

  private void removePreviousPlaceholderPortal() {
    removePlaceholderPortal(level(), portalKey);
  }

  private static boolean removePlaceholderPortal(Level level, String portalKey) {
    return PortalLinkManager.removePlaceholderPortal(level, portalKey);
  }

  private void rememberPlaceholderPortal(List<BlockPos> portalPositions, Direction face, Direction extension) {
    PortalLinkManager.registerPlaceholderPortal(level(), portalKey, isTypeA(), getColour(), face, extension, portalPositions);
  }

  private void updateRotationFromMotion(Vec3 movement) {
    double horizontal = movement.horizontalDistance();
    setYRot((float) (Mth.atan2(movement.x, movement.z) * Mth.RAD_TO_DEG));
    setXRot((float) (Mth.atan2(movement.y, horizontal) * Mth.RAD_TO_DEG));
  }
}
