package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalMoonManager;
import github.meloweh.portalgun.world.PortalGunDimensions;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MoonGravityMixin {
  @Inject(method = "getGravity", at = @At("RETURN"), cancellable = true)
  private void portalgun$reduceMoonGravity(CallbackInfoReturnable<Double> callback) {
    Entity entity = (Entity)(Object)this;
    if (callback.getReturnValueD() != 0.0D && entity.level().dimension().equals(PortalGunDimensions.MOON)) {
      callback.setReturnValue(callback.getReturnValueD() * PortalMoonManager.MOON_GRAVITY_MULTIPLIER);
    }
  }
}
