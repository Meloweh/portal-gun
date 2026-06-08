package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalGrabManager;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {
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
}
