package github.meloweh.portalgun.client.render;

import github.meloweh.portalgun.config.PortalGunConfig;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class PortalRenderStageEvents {
  private PortalRenderStageEvents() {}

  public static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get() && event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
      PortalStencilRenderer.drawDebugCornerMarker();
    }
    PortalPeekRenderer.queueKnownPortalViews(event);
    PortalPeekRenderer.renderQueuedPortalViews(event);
  }
}
