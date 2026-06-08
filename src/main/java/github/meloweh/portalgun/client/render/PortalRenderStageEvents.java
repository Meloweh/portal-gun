package github.meloweh.portalgun.client.render;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.config.PortalGunConfig;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class PortalRenderStageEvents {
  private static boolean reportedAfterLevelDebugEvent;

  private PortalRenderStageEvents() {}

  public static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get() && event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
      if (!reportedAfterLevelDebugEvent) {
        reportedAfterLevelDebugEvent = true;
        PortalGunMod.LOGGER.info("[PortalStencilDebug] AFTER_LEVEL render event reached");
      }
      PortalStencilRenderer.drawDebugCornerMarker();
    }
    PortalPeekRenderer.queueKnownPortalViews(event);
    PortalPeekRenderer.renderQueuedPortalViews(event);
  }
}
