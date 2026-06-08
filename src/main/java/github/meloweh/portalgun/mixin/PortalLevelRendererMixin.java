package github.meloweh.portalgun.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import github.meloweh.portalgun.client.render.PortalRenderHooks;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
public abstract class PortalLevelRendererMixin {
  @Redirect(
      method = "renderLevel",
      at = @At(
          value = "INVOKE",
          target = "Lcom/mojang/blaze3d/systems/RenderSystem;clear(IZ)V"))
  private void portalgun$skipPortalViewFramebufferClear(int mask, boolean getError) {
    if (PortalRenderHooks.isRenderingPortalView()) {
      PortalRenderHooks.applyPortalViewStencil();
      return;
    }
    RenderSystem.clear(mask, getError);
  }
}
