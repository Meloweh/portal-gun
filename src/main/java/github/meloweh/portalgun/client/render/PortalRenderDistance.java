package github.meloweh.portalgun.client.render;

import net.minecraft.client.Minecraft;

final class PortalRenderDistance {
  private static final int CHUNK_SIZE = 16;
  private static final int RENDER_MARGIN_BLOCKS = 16;
  private static final int MINIMUM_DISTANCE_BLOCKS = 96;

  private PortalRenderDistance() {}

  static int currentViewDistanceBlocks() {
    Minecraft minecraft = Minecraft.getInstance();
    int viewDistance = minecraft.options.getEffectiveRenderDistance() * CHUNK_SIZE + RENDER_MARGIN_BLOCKS;
    return Math.max(MINIMUM_DISTANCE_BLOCKS, viewDistance);
  }

  static double currentViewDistanceSqr() {
    double distance = currentViewDistanceBlocks();
    return distance * distance;
  }
}
