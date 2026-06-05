package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

final class PortalPeekRenderer {
  private PortalPeekRenderer() {}

  static boolean renderPortalView(PortalBlockEntity portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
    return false;
  }

  static void renderQueuedPortalViews(RenderLevelStageEvent event) {
  }
}
