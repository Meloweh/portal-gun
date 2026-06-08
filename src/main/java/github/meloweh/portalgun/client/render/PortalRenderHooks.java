package github.meloweh.portalgun.client.render;

import java.util.List;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.config.PortalGunConfig;
import net.minecraft.client.DeltaTracker;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class PortalRenderHooks {
  private static int renderLevelDepth;
  private static int portalRenderDepth;
  private static DeltaTracker activeDeltaTracker = DeltaTracker.ZERO;
  private static List<PortalViewRequest> activePortalViews = List.of();
  private static int lastSubmittedPortalViewCount;
  private static int debugReports;

  private PortalRenderHooks() {}

  public static void beforeRenderLevel(DeltaTracker deltaTracker) {
    if (renderLevelDepth++ == 0) {
      activePortalViews = List.of();
      lastSubmittedPortalViewCount = 0;
      PortalStencilRenderer.prepareFrame();
    }
    activeDeltaTracker = deltaTracker;
  }

  public static void afterRenderLevel(DeltaTracker deltaTracker) {
    activeDeltaTracker = deltaTracker;
    renderLevelDepth = Math.max(0, renderLevelDepth - 1);
    if (renderLevelDepth == 0) {
      activePortalViews = List.of();
      PortalStencilRenderer.finishFrame();
    }
  }

  static void submitPortalViews(List<PortalViewRequest> portalViews, RenderLevelStageEvent event) {
    if (portalViews.isEmpty()) {
      return;
    }

    activeDeltaTracker = event.getPartialTick();
    activePortalViews = List.copyOf(portalViews);
    lastSubmittedPortalViewCount = activePortalViews.size();
    debug("PortalRenderHooks.submitPortalViews count={} depth={} stage={}", activePortalViews.size(), portalRenderDepth, event.getStage());
    PortalStencilRenderer.renderPortalViews(activePortalViews, event);
  }

  static DeltaTracker activeDeltaTracker() {
    return activeDeltaTracker;
  }

  static List<PortalViewRequest> activePortalViews() {
    return activePortalViews;
  }

  static int lastSubmittedPortalViewCount() {
    return lastSubmittedPortalViewCount;
  }

  static int portalRenderDepth() {
    return portalRenderDepth;
  }

  static void beginPortalView() {
    portalRenderDepth++;
  }

  static void endPortalView() {
    portalRenderDepth = Math.max(0, portalRenderDepth - 1);
  }

  public static boolean isRenderingPortalView() {
    return portalRenderDepth > 0;
  }

  public static void applyPortalViewStencil() {
    if (portalRenderDepth > 0) {
      PortalStencilRenderer.applyPortalViewStencil(portalRenderDepth);
    }
  }

  private static void debug(String message, Object... args) {
    if (!PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get() || debugReports >= 40) {
      return;
    }
    debugReports++;
    PortalGunMod.LOGGER.info("[PortalStencilDebug] " + message, args);
  }
}
