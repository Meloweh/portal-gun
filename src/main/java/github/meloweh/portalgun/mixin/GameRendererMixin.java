package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.client.PortalGunZoom;
import github.meloweh.portalgun.client.render.PortalRenderState;
import github.meloweh.portalgun.client.render.PortalRenderHooks;
import github.meloweh.portalgun.client.render.PortalWorldRenderInfo;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
  @Inject(method = "renderLevel", at = @At("HEAD"))
  private void portalgun$beforeRenderLevel(DeltaTracker deltaTracker, CallbackInfo callback) {
    PortalRenderHooks.beforeRenderLevel(deltaTracker);
  }

  @Inject(method = "renderLevel", at = @At("RETURN"))
  private void portalgun$afterRenderLevel(DeltaTracker deltaTracker, CallbackInfo callback) {
    PortalRenderHooks.afterRenderLevel(deltaTracker);
  }

  @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
  private void portalgun$applyPortalGunZoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Double> callback) {
    if (useFovSetting && PortalGunZoom.isActive()) {
      callback.setReturnValue(callback.getReturnValue() * PortalGunZoom.FOV_SCALE);
    }
  }

  @Inject(method = "getProjectionMatrix", at = @At("HEAD"), cancellable = true)
  private void portalgun$portalProjectionAspect(double fov, CallbackInfoReturnable<Matrix4f> callback) {
    Float aspect = PortalRenderState.projectionAspect();
    if (aspect == null) {
      return;
    }

    callback.setReturnValue(new Matrix4f().setPerspective((float)(fov * Math.PI / 180.0D), aspect, 0.05F,
        ((GameRenderer)(Object)this).getDepthFar()));
  }

  @Redirect(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;rotation(Lorg/joml/Quaternionfc;)Lorg/joml/Matrix4f;", remap = false))
  private Matrix4f portalgun$applyPortalCameraTransform(Matrix4f matrix, Quaternionfc quaternion) {
    Matrix4f result = matrix.rotation(quaternion);
    if (PortalWorldRenderInfo.isRendering()) {
      PortalWorldRenderInfo.applyAdditionalTransformations(result);
    }
    return result;
  }

}
