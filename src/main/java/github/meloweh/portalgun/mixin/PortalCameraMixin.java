package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.client.render.PortalWorldRenderInfo;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class PortalCameraMixin {
  @Shadow protected abstract void setPosition(Vec3 position);

  @Inject(method = "setup", at = @At("RETURN"))
  private void portalgun$applyPortalCameraPosition(BlockGetter level, Entity focusedEntity, boolean detached, boolean thirdPersonReverse,
      float partialTick, CallbackInfo callback) {
    if (PortalWorldRenderInfo.isRendering()) {
      setPosition(PortalWorldRenderInfo.cameraPosition());
    }
  }

  @Inject(method = "getFluidInCamera", at = @At("HEAD"), cancellable = true)
  private void portalgun$disablePortalCameraFluidFog(CallbackInfoReturnable<FogType> callback) {
    if (PortalWorldRenderInfo.isRendering()) {
      callback.setReturnValue(FogType.NONE);
    }
  }
}
