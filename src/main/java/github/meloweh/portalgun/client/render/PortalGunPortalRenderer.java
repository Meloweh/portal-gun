package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalGeometry.PortalBasis;
import github.meloweh.portalgun.server.PortalGeometry.PortalSpan;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import qouteall.imm_ptl.core.CHelper;
import qouteall.imm_ptl.core.IPCGlobal;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

public class PortalGunPortalRenderer extends EntityRenderer<PortalGunPortal> {
  private static final double SURFACE_EPSILON = 0.006D;
  private static final double SHADER_FRAME_PLANE_SCALE = 2.45D;
  private static final double OCCLUSION_TARGET_OFFSET = 0.03D;
  private static final double OCCLUSION_MARGIN = 0.12D;
  private static final int OCCLUSION_SAMPLES_PER_AXIS = 5;
  private static final double OCCLUSION_SAMPLE_INSET = 0.08D;

  public PortalGunPortalRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public void render(PortalGunPortal portal, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    IPCGlobal.renderer.renderPortalInEntityRenderer(portal);

    if (!portal.isInFrontOfPortal(CHelper.getCurrentCameraPos())) {
      return;
    }

    renderPortalOverlay(portal, partialTick, poseStack, buffer);
    super.render(portal, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  @Override
  public @NotNull ResourceLocation getTextureLocation(PortalGunPortal portal) {
    return PortalBlockEntityRenderer.OUTLINE_TEXTURE;
  }

  @Override
  public boolean shouldRender(PortalGunPortal portal, Frustum frustum, double cameraX, double cameraY, double cameraZ) {
    if (portal.distanceToSqr(cameraX, cameraY, cameraZ) > PortalRenderDistance.currentViewDistanceSqr()) {
      return false;
    }
    return super.shouldRender(portal, frustum, cameraX, cameraY, cameraZ);
  }

  private static void renderPortalOverlay(PortalGunPortal portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
    int colour = portal.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;
    double openScale = portal.getOpenScale(partialTick);
    boolean canRenderFrame = PortalFrameVisibility.canRenderFrame(portal.getPortalKey());

    boolean renderingPortalView = PortalRendering.isRendering();
    if (!renderingPortalView && isOccludedFromCamera(portal)) {
      if (!canRenderFrame) {
        return;
      }
      VertexConsumer outline = buffer.getBuffer(PortalRenderTypes.occludedOutline());
      drawPortalQuad(outline, poseStack.last(), portal, openScale, red, green, blue, 1.0F);
      return;
    }
    if (portal.isVisible() && PortalRenderTypes.hasPortalShader()) {
      if (shouldRenderSinglePortalFallback(portal) && canRenderFrame) {
        PortalFrameOverlayRenderer.queueStandalonePortal(portal, partialTick);
      }
      else if (canRenderFrame) {
        PortalFrameOverlayRenderer.queueVisibleFrame(portal, partialTick);
      }
      return;
    }
    if (!portal.isVisible() && PortalRenderTypes.hasPortalShader() && PortalRenderTypes.isIrisShaderpackActive()) {
      if (canRenderFrame) {
        PortalFrameOverlayRenderer.queueStandalonePortal(portal, partialTick);
      }
      return;
    }
    if (!portal.isVisible() && !canRenderFrame) {
      return;
    }

    float closeAlpha = portal.isVisible() ? 0.82F : 1.0F;
    VertexConsumer front = buffer.getBuffer(PortalRenderTypes.portal());
    double planeScale = PortalRenderTypes.usesPortalRenderTypeShader() ? SHADER_FRAME_PLANE_SCALE * openScale : openScale;
    drawPortalQuad(front, poseStack.last(), portal, planeScale, red, green, blue, closeAlpha);
  }

  private static boolean shouldRenderSinglePortalFallback(PortalGunPortal portal) {
    if (PortalRendering.getPortalLayer() >= PortalRendering.getMaxPortalLayer()) {
      return true;
    }
    if (PortalRendering.isInvalidRecursionRendering(portal)) {
      return true;
    }
    return PortalRendering.isRendering() && PortalRendering.getRenderingPortal().cannotRenderInMe(portal);
  }

  private static void drawPortalQuad(VertexConsumer vertices, PoseStack.Pose pose, PortalGunPortal portal, double planeScale, float red, float green,
      float blue, float alpha) {
    PortalEndpoint endpoint = portal.asEndpoint();
    PortalBasis basis = PortalGeometry.basis(endpoint);
    PortalSpan span = scaledSpan(PortalGeometry.visualSpan(endpoint, basis), planeScale);
    Vec3 planeCenter = PortalGeometry.planeCenter(endpoint);
    Vec3 origin = portal.position();
    Vec3 p1 = planePoint(planeCenter, basis, span.minRight(), span.minUp()).subtract(origin);
    Vec3 p2 = planePoint(planeCenter, basis, span.maxRight(), span.minUp()).subtract(origin);
    Vec3 p3 = planePoint(planeCenter, basis, span.maxRight(), span.maxUp()).subtract(origin);
    Vec3 p4 = planePoint(planeCenter, basis, span.minRight(), span.maxUp()).subtract(origin);

    vertex(vertices, pose, p1, span.u(span.minRight()), span.v(span.minUp()), basis.normal(), red, green, blue, alpha);
    vertex(vertices, pose, p2, span.u(span.maxRight()), span.v(span.minUp()), basis.normal(), red, green, blue, alpha);
    vertex(vertices, pose, p3, span.u(span.maxRight()), span.v(span.maxUp()), basis.normal(), red, green, blue, alpha);
    vertex(vertices, pose, p4, span.u(span.minRight()), span.v(span.maxUp()), basis.normal(), red, green, blue, alpha);
  }

  private static PortalSpan scaledSpan(PortalSpan span, double scale) {
    if (scale == 1.0D) {
      return span;
    }
    double centerRight = (span.minRight() + span.maxRight()) * 0.5D;
    double centerUp = (span.minUp() + span.maxUp()) * 0.5D;
    double halfRight = (span.maxRight() - span.minRight()) * 0.5D * scale;
    double halfUp = (span.maxUp() - span.minUp()) * 0.5D * scale;
    return new PortalSpan(centerRight - halfRight, centerRight + halfRight, centerUp - halfUp, centerUp + halfUp);
  }

  private static Vec3 planePoint(Vec3 planeCenter, PortalBasis basis, double right, double up) {
    return planeCenter
        .add(basis.right().scale(right))
        .add(basis.up().scale(up))
        .add(basis.normal().scale(SURFACE_EPSILON));
  }

  private static boolean isOccludedFromCamera(PortalGunPortal portal) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null) {
      return false;
    }

    PortalEndpoint endpoint = portal.asEndpoint();
    PortalBasis basis = PortalGeometry.basis(endpoint);
    PortalSpan span = PortalGeometry.visualSpan(endpoint, basis);
    Vec3 camera = CHelper.getCurrentCameraPos();
    Vec3 planeCenter = PortalGeometry.planeCenter(endpoint);
    Vec3 targetOffset = basis.normal().scale(OCCLUSION_TARGET_OFFSET);
    double minRight = Mth.lerp(OCCLUSION_SAMPLE_INSET, span.minRight(), span.maxRight());
    double maxRight = Mth.lerp(OCCLUSION_SAMPLE_INSET, span.maxRight(), span.minRight());
    double minUp = Mth.lerp(OCCLUSION_SAMPLE_INSET, span.minUp(), span.maxUp());
    double maxUp = Mth.lerp(OCCLUSION_SAMPLE_INSET, span.maxUp(), span.minUp());

    for (int rightIndex = 0; rightIndex < OCCLUSION_SAMPLES_PER_AXIS; rightIndex++) {
      double right = Mth.lerp(rightIndex / (double)(OCCLUSION_SAMPLES_PER_AXIS - 1), minRight, maxRight);
      for (int upIndex = 0; upIndex < OCCLUSION_SAMPLES_PER_AXIS; upIndex++) {
        double up = Mth.lerp(upIndex / (double)(OCCLUSION_SAMPLES_PER_AXIS - 1), minUp, maxUp);
        Vec3 target = planeCenter.add(basis.right().scale(right)).add(basis.up().scale(up)).add(targetOffset);
        if (!isTargetOccluded(minecraft, camera, target)) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean isTargetOccluded(Minecraft minecraft, Vec3 camera, Vec3 target) {
    double targetDistance = camera.distanceTo(target);
    if (targetDistance <= OCCLUSION_MARGIN) {
      return false;
    }

    Vec3 from = camera;
    Vec3 direction = target.subtract(camera).normalize();
    for (int ignoredFluidHits = 0; ignoredFluidHits < 8; ignoredFluidHits++) {
      BlockHitResult hit = minecraft.level.clip(new ClipContext(from, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, minecraft.player));
      if (hit.getType() == HitResult.Type.MISS) {
        return false;
      }

      BlockState hitState = minecraft.level.getBlockState(hit.getBlockPos());
      if (!hitState.getFluidState().isEmpty()) {
        from = hit.getLocation().add(direction.scale(0.05D));
        if (from.distanceToSqr(camera) + OCCLUSION_MARGIN * OCCLUSION_MARGIN >= targetDistance * targetDistance) {
          return false;
        }
        continue;
      }
      return camera.distanceTo(hit.getLocation()) + OCCLUSION_MARGIN < targetDistance;
    }
    return false;
  }

  private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, Vec3 point, float u, float v, Vec3 normal, float red,
      float green, float blue, float alpha) {
    Matrix4f matrix = pose.pose();
    vertices.addVertex(matrix, (float)point.x, (float)point.y, (float)point.z)
        .setColor(red, green, blue, alpha)
        .setUv(u, v)
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(LightTexture.FULL_BRIGHT)
        .setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
  }
}
