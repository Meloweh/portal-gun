package me.ichun.mods.portalgun.mixin;

import me.ichun.mods.portalgun.client.render.PortalRenderState;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
  @Inject(method = "getProjectionMatrix", at = @At("HEAD"), cancellable = true)
  private void portalgun$portalProjectionAspect(double fov, CallbackInfoReturnable<Matrix4f> callback) {
    Float aspect = PortalRenderState.projectionAspect();
    if (aspect == null) {
      return;
    }

    callback.setReturnValue(new Matrix4f().setPerspective((float)(fov * Math.PI / 180.0D), aspect, 0.05F,
        ((GameRenderer)(Object)this).getDepthFar()));
  }
}
