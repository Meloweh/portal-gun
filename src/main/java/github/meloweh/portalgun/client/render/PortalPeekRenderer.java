package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.blockentity.PortalBlockEntity;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import github.meloweh.portalgun.server.PortalTransform;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

final class PortalPeekRenderer {
  private static final Map<String, PortalViewRequest> QUEUED_VIEWS = new LinkedHashMap<>();
  private static int debugReports;

  private PortalPeekRenderer() {}

  static boolean renderPortalView(PortalBlockEntity portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
    Level level = portal.getLevel();
    if (level == null) {
      return false;
    }

    PortalLinkManager.registerFromBlockEntity(level, portal);
    return renderPortalView(level, portal.getPortalKey(), PortalLinkManager.getEndpoint(level, portal.getPortalKey()), partialTick, true, 1.0D);
  }

  static boolean renderPortalView(PortalGunPortal portal, float partialTick) {
    if (!portal.isPortalVisible()) {
      return false;
    }

    Level level = portal.level();
    PortalLinkManager.registerFromEntity(level, portal);
    return renderPortalView(level, portal.getPortalKey(), portal.asEndpoint(), partialTick, false, portal.getOpenScale(partialTick));
  }

  private static boolean renderPortalView(Level level, String portalKey, PortalEndpoint source, float partialTick, boolean requirePhysicalEndpoints,
      double sourceOpenScale) {
    int maxRecursions = PortalGunConfig.PORTAL_RECURSION_LEVELS.get();
    if (!PortalGunConfig.SEE_THROUGH_PORTALS.get() || maxRecursions <= 0) {
      return false;
    }
    int recursionDepth = PortalRenderHooks.portalRenderDepth();
    if (portalKey.equals(PortalRenderState.suppressedPortalKey())) {
      return true;
    }
    if (recursionDepth >= maxRecursions) {
      return recursionDepth > 0;
    }

    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || level == null || minecraft.level != level) {
      return false;
    }

    PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(level, portalKey);
    if (source == null || destination == null) {
      debug("Portal view not queued for {}: source={}, destination={}", portalKey, source != null, destination != null);
      return false;
    }
    if (source.portalKey().equals(destination.portalKey())
        || !PortalLinkManager.isRenderableEndpointPresent(level, source)
        || !PortalLinkManager.isRenderableEndpointPresent(level, destination)
        || requirePhysicalEndpoints && (!PortalLinkManager.isPhysicalEndpointPresent(level, source)
        || !PortalLinkManager.isPhysicalEndpointPresent(level, destination))) {
      debug("Portal view not queued for {}: source/destination endpoint is stale or not renderable", portalKey);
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
    PortalViewRequest request = new PortalViewRequest(
        recursionDepth,
        portalKey,
        source,
        destination,
        cameraPosition,
        transform.transformPoint(cameraPosition),
        cameraLook,
        transform.transformVector(cameraLook).normalize(),
        cameraUp,
        transform.transformVector(cameraUp).normalize(),
        partialTick,
        maxRecursions,
        sourceOpenScale);
    if (!QUEUED_VIEWS.containsKey(recursionDepth + ":" + portalKey)) {
      debug("Queued portal view key={} recursion={} sourceBlocks={} destinationBlocks={} sourceFacing={} destinationFacing={}",
          portalKey, recursionDepth, source.positions().size(), destination.positions().size(), source.facing(), destination.facing());
      QUEUED_VIEWS.put(recursionDepth + ":" + portalKey, request);
    }

    return true;
  }

  static void queueKnownPortalViews(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    Level level = minecraft.level;
    if (level == null || event.getLevelRenderer() != minecraft.levelRenderer) {
      return;
    }

    float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
    for (PortalEndpoint source : PortalLinkManager.getEndpoints(level)) {
      if (PortalLinkManager.getPairedEndpoint(level, source.portalKey()) != null) {
        renderPortalView(level, source.portalKey(), source, partialTick, false, findPortalOpenScale(level, source, partialTick));
      }
    }
  }

  static void renderQueuedPortalViews(RenderLevelStageEvent event) {
    if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
      if (!QUEUED_VIEWS.isEmpty()) {
        debug("Submitting {} queued portal view(s) at {}", QUEUED_VIEWS.size(), event.getStage());
      }
      List<PortalViewRequest> queuedViews = List.copyOf(QUEUED_VIEWS.values());
      QUEUED_VIEWS.clear();
      PortalRenderHooks.submitPortalViews(queuedViews, event);
    }
  }

  private static Vec3 toVec3(Vector3f vector) {
    return new Vec3(vector.x, vector.y, vector.z);
  }

  private static double findPortalOpenScale(Level level, PortalEndpoint source, float partialTick) {
    if (!source.entityBacked()) {
      return 1.0D;
    }

    AABB searchBounds = PortalGeometry.endpointBounds(source).inflate(2.0D);
    for (PortalGunPortal portal : level.getEntitiesOfClass(PortalGunPortal.class, searchBounds,
        portal -> source.portalKey().equals(portal.getPortalKey()) && !portal.isRemoved())) {
      return portal.getOpenScale(partialTick);
    }
    return 1.0D;
  }

  private static void debug(String message, Object... args) {
    if (!PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get() || debugReports >= 80) {
      return;
    }
    debugReports++;
    PortalGunMod.LOGGER.info("[PortalStencilDebug] " + message, args);
  }
}
