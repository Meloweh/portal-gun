package me.ichun.mods.portalgun.client.render;

import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class PortalRenderStageEvents {
  private PortalRenderStageEvents() {}

  public static void onRenderLevelStage(RenderLevelStageEvent event) {
    PortalPeekRenderer.renderQueuedPortalViews(event);
  }
}
