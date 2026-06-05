package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
import me.ichun.mods.portalgun.server.PortalTransform;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

final class PortalPeekRenderer {
  private static final Map<String, PortalViewRequest> QUEUED_VIEWS = new LinkedHashMap<>();

  private PortalPeekRenderer() {}

  static boolean renderPortalView(PortalBlockEntity portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
    int maxRecursions = PortalGunConfig.PORTAL_RECURSION_LEVELS.get();
    if (!PortalGunConfig.SEE_THROUGH_PORTALS.get() || maxRecursions <= 0) {
      return false;
    }
    int recursionDepth = PortalRenderHooks.portalRenderDepth();
    if (portal.getPortalKey().equals(PortalRenderState.suppressedPortalKey())) {
      return true;
    }
    if (recursionDepth > 0) {
      return true;
    }
    if (recursionDepth >= maxRecursions) {
      return recursionDepth > 0;
    }

    Minecraft minecraft = Minecraft.getInstance();
    Level level = portal.getLevel();
    if (minecraft.level == null || level == null || minecraft.level != level) {
      return false;
    }

    PortalLinkManager.registerFromBlockEntity(level, portal);
    PortalEndpoint source = PortalLinkManager.getEndpoint(level, portal.getPortalKey());
    PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(level, portal.getPortalKey());
    if (source == null || destination == null) {
      return false;
    }

    Camera camera = minecraft.gameRenderer.getMainCamera();
    if (!camera.isInitialized()) {
      return false;
    }

    PortalTransform transform = PortalTransform.between(source, destination);
    Vec3 cameraPosition = camera.getPosition();
    Vec3 cameraLook = toVec3(camera.getLookVector());
    Vec3 cameraUp = toVec3(camera.getUpVector());
    QUEUED_VIEWS.putIfAbsent(recursionDepth + ":" + portal.getPortalKey(), new PortalViewRequest(
        recursionDepth,
        portal.getPortalKey(),
        source,
        destination,
        cameraPosition,
        transform.transformPoint(cameraPosition),
        cameraLook,
        transform.transformVector(cameraLook).normalize(),
        cameraUp,
        transform.transformVector(cameraUp).normalize(),
        partialTick,
        maxRecursions));

    return true;
  }

  static void renderQueuedPortalViews(RenderLevelStageEvent event) {
    if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
      PortalRenderHooks.submitPortalViews(List.copyOf(QUEUED_VIEWS.values()), event);
      QUEUED_VIEWS.clear();
    }
    else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
      QUEUED_VIEWS.clear();
    }
  }

  private static Vec3 toVec3(Vector3f vector) {
    return new Vec3(vector.x, vector.y, vector.z);
  }
}
