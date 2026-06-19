package github.meloweh.portalgun.entity;

import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RadioEntity extends Entity {
  private static final EntityDataAccessor<Boolean> ON = SynchedEntityData.defineId(RadioEntity.class, EntityDataSerializers.BOOLEAN);

  public RadioEntity(EntityType<? extends RadioEntity> type, Level level) {
    super(type, level);
    blocksBuilding = true;
  }

  public boolean isOn() {
    return entityData.get(ON);
  }

  public void setOn(boolean on) {
    entityData.set(ON, on);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(ON, true);
  }

  @Override
  public void tick() {
    super.tick();
    tickPhysics();
  }

  private void tickPhysics() {
    if (noPhysics) {
      return;
    }

    Vec3 movement = getDeltaMovement();
    if (!isNoGravity()) {
      movement = movement.add(0.0D, -0.04D, 0.0D);
    }

    move(MoverType.SELF, movement);
    if (onGround()) {
      movement = new Vec3(movement.x * 0.5D, 0.0D, movement.z * 0.5D);
    }
    else {
      movement = movement.scale(0.98D);
    }
    setDeltaMovement(movement);
  }

  @Override
  public InteractionResult interact(Player player, InteractionHand hand) {
    if (!level().isClientSide()) {
      setOn(!isOn());
    }
    return InteractionResult.sidedSuccess(level().isClientSide());
  }

  @Override
  public boolean hurt(DamageSource source, float amount) {
    if (isInvulnerableTo(source)) {
      return false;
    }

    if (!level().isClientSide()) {
      spawnAtLocation(new ItemStack(PortalGunRegistries.RADIO_ITEM.get()));
      discard();
    }
    return true;
  }

  @Override
  public boolean isPickable() {
    return true;
  }

  @Override
  public boolean isPushable() {
    return true;
  }

  @Override
  public ItemStack getPickResult() {
    return new ItemStack(PortalGunRegistries.RADIO_ITEM.get());
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {
    setOn(!tag.contains("on") || tag.getBoolean("on"));
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {
    tag.putBoolean("on", isOn());
  }
}
