package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.client.PortalGunZoom;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
  @ModifyArg(
      method = "turnPlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"),
      index = 0)
  private double portalgun$scaleZoomLookX(double value) {
    return PortalGunZoom.isActive() ? value * PortalGunZoom.MOUSE_SCALE : value;
  }

  @ModifyArg(
      method = "turnPlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"),
      index = 1)
  private double portalgun$scaleZoomLookY(double value) {
    return PortalGunZoom.isActive() ? value * PortalGunZoom.MOUSE_SCALE : value;
  }
}
