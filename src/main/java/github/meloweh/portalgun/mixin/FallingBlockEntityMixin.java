package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.entity.PortalGunCarriedBlockData;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalGrabManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin extends Entity implements PortalGunCarriedBlockData {
  @Unique
  private static final EntityDataAccessor<CompoundTag> PORTALGUN_CARRIED_BLOCK_ENTITY_DATA =
      SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.COMPOUND_TAG);

  private FallingBlockEntityMixin(EntityType<?> entityType, Level level) {
    super(entityType, level);
  }

  @Inject(method = "defineSynchedData", at = @At("TAIL"))
  private void portalgun$defineCarriedBlockEntityData(SynchedEntityData.Builder builder, CallbackInfo callback) {
    builder.define(PORTALGUN_CARRIED_BLOCK_ENTITY_DATA, new CompoundTag());
  }

  @Inject(
      method = "tick",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;onGround()Z"),
      cancellable = true)
  private void portalgun$passThroughPortalBeforeLanding(CallbackInfo callback) {
    FallingBlockEntity self = (FallingBlockEntity)(Object)this;
    if (PortalLinkManager.tryTeleportEntityThroughLinkedPortal(self)) {
      self.setOnGround(false);
      callback.cancel();
      return;
    }

    if (self.onGround() && PortalGrabManager.isPortalGunFallingBlock(self)) {
      if (PortalGrabManager.tryLandPortalGunFallingBlock(self)) {
        callback.cancel();
        return;
      }

      self.time = 1;
      self.setOnGround(false);
      callback.cancel();
      return;
    }

    if (PortalLinkManager.shouldPreventFallingBlockLandingInPortal(self)) {
      self.time = 1;
      self.setOnGround(false);
      callback.cancel();
    }
  }

  @Override
  public void portalgun$setCarriedBlockEntityData(CompoundTag tag) {
    entityData.set(PORTALGUN_CARRIED_BLOCK_ENTITY_DATA, tag == null ? new CompoundTag() : tag.copy());
  }

  @Override
  public CompoundTag portalgun$getCarriedBlockEntityData() {
    return entityData.get(PORTALGUN_CARRIED_BLOCK_ENTITY_DATA).copy();
  }
}
