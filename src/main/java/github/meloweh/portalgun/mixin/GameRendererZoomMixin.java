package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.client.PortalGunZoom;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererZoomMixin {
  @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
  private void portalgun$applyPortalGunZoom(Camera camera, float partialTick, boolean useFovSetting,
      CallbackInfoReturnable<Double> callback) {
    if (useFovSetting && PortalGunZoom.isActive()) {
      callback.setReturnValue(callback.getReturnValue() * PortalGunZoom.FOV_SCALE);
    }
  }
}
