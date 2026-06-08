package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import github.meloweh.portalgun.mixin.CameraAccessor;
import github.meloweh.portalgun.mixin.MinecraftAccessor;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

final class PortalOffscreenRenderer {
  private static final Map<String, CachedView> VIEWS = new HashMap<>();
  private static final double SURFACE_EPSILON = 0.006D;
  private static final double EXIT_CAMERA_NUDGE = 0.05D;
  private static PortalCameraEntity cameraMarker;
  private static Level markerLevel;

  private PortalOffscreenRenderer() {}

  static void renderPortalViews(List<PortalViewRequest> requests, RenderLevelStageEvent event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || minecraft.player == null || event.getLevelRenderer() != minecraft.levelRenderer) {
      return;
    }

    Map<String, RenderedPortalTexture> renderedTextures = new HashMap<>();
    for (PortalViewRequest request : requests) {
      String viewKey = request.portalKey() + "#" + request.recursionDepth();
      RenderedPortalTexture texture = renderedTextures.get(viewKey);
      if (texture == null) {
        CachedView view = VIEWS.computeIfAbsent(viewKey, ignored -> new CachedView());
        texture = renderPortalTexture(minecraft, view, request, event);
        if (texture != null) {
          renderedTextures.put(viewKey, texture);
        }
      }
      if (texture != null) {
        minecraft.getMainRenderTarget().bindWrite(false);
        drawPortalTexture(texture.textureId(), request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(),
            event.getProjectionMatrix(), texture.targetView());
      }
    }
  }

  @Nullable
  private static RenderedPortalTexture renderPortalTexture(Minecraft minecraft, CachedView view, PortalViewRequest request,
      RenderLevelStageEvent event) {
    RenderTarget originalTarget = minecraft.getMainRenderTarget();
    TargetView targetView = targetView(originalTarget, request.source());
    view.ensureTarget(targetView.width(), targetView.height());
    if (view.target == null) {
      return null;
    }

    Vec3 transformedPosition = request.destinationCameraPosition().add(directionVector(request.destination().facing()).scale(EXIT_CAMERA_NUDGE));
    Vec3 transformedLook = request.destinationLook();
    if (transformedLook.lengthSqr() < 1.0E-6D) {
      transformedLook = directionVector(request.destination().facing());
    }

    float yaw = (float)(Mth.atan2(transformedLook.x, transformedLook.z) * Mth.RAD_TO_DEG);
    float pitch = (float)(Mth.atan2(-transformedLook.y, transformedLook.horizontalDistance()) * Mth.RAD_TO_DEG);
    pitch = Mth.clamp(pitch, -90.0F, 90.0F);

    PortalCameraEntity marker = marker(minecraft.level);
    marker.lerpTo(transformedPosition.x, transformedPosition.y, transformedPosition.z, yaw, pitch, 0);
    marker.setYRot(yaw);
    marker.setXRot(pitch);
    marker.xo = marker.xOld = transformedPosition.x;
    marker.yo = marker.yOld = transformedPosition.y;
    marker.zo = marker.zOld = transformedPosition.z;
    marker.yRotO = yaw;
    marker.xRotO = pitch;

    MinecraftAccessor minecraftAccessor = (MinecraftAccessor)minecraft;
    Entity originalCameraEntity = minecraft.getCameraEntity();
    Entity originalCrosshairPickEntity = minecraft.crosshairPickEntity;
    CameraType originalCameraType = minecraft.options.getCameraType();
    HitResult originalHitResult = minecraft.hitResult;
    boolean originalHideGui = minecraft.options.hideGui;
    Matrix4f originalProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    VertexSorting originalSorting = RenderSystem.getVertexSorting();
    Float originalPortalAspect = PortalRenderState.projectionAspect();
    String originalSuppressedPortalKey = PortalRenderState.suppressedPortalKey();
    CameraAccessor cameraAccessor = (CameraAccessor)minecraft.gameRenderer.getMainCamera();
    float originalEyeHeight = cameraAccessor.portalgun$getEyeHeight();
    float originalEyeHeightOld = cameraAccessor.portalgun$getEyeHeightOld();
    boolean rendered = false;

    try {
      minecraftAccessor.portalgun$setMainRenderTarget(view.target);
      minecraftAccessor.portalgun$setCameraEntityRaw(marker);
      cameraAccessor.portalgun$setEyeHeight(0.0F);
      cameraAccessor.portalgun$setEyeHeightOld(0.0F);
      minecraft.options.setCameraType(CameraType.FIRST_PERSON);
      minecraft.options.hideGui = true;
      minecraft.gameRenderer.setRenderHand(false);
      PortalRenderHooks.beginPortalView();
      PortalRenderState.setPortalRenderTarget(view.target);
      PortalRenderState.suppressPortalKey(request.destination().portalKey());
      view.target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      view.target.bindWrite(true);
      view.target.clear(Minecraft.ON_OSX);
      minecraft.gameRenderer.renderLevel(event.getPartialTick());
      rendered = true;
    }
    finally {
      PortalRenderState.clearPortalRenderTarget();
      PortalRenderState.restoreProjectionAspect(originalPortalAspect);
      PortalRenderState.restoreSuppressedPortalKey(originalSuppressedPortalKey);
      PortalRenderHooks.endPortalView();
      minecraft.gameRenderer.setRenderHand(PortalRenderHooks.portalRenderDepth() == 0);
      cameraAccessor.portalgun$setEyeHeight(originalEyeHeight);
      cameraAccessor.portalgun$setEyeHeightOld(originalEyeHeightOld);
      minecraft.options.hideGui = originalHideGui;
      minecraft.options.setCameraType(originalCameraType);
      minecraft.hitResult = originalHitResult;
      minecraft.crosshairPickEntity = originalCrosshairPickEntity;
      minecraftAccessor.portalgun$setCameraEntityRaw(originalCameraEntity);
      minecraftAccessor.portalgun$setMainRenderTarget(originalTarget);
      minecraft.gameRenderer.resetProjectionMatrix(originalProjection);
      RenderSystem.setProjectionMatrix(originalProjection, originalSorting);
      originalTarget.bindWrite(true);
      restoreMainCamera(minecraft, originalCameraEntity, originalCameraType, event.getPartialTick().getGameTimeDeltaPartialTick(true));
    }

    return rendered ? new RenderedPortalTexture(view.target.getColorTextureId(), targetView) : null;
  }

  private static void drawPortalTexture(int textureId, PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, TargetView targetView) {
    Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    VertexSorting previousSorting = RenderSystem.getVertexSorting();
    RenderSystem.setProjectionMatrix(new Matrix4f(projectionMatrix), previousSorting);

    Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
    modelViewStack.pushMatrix();
    modelViewStack.identity();
    modelViewStack.mul(modelViewMatrix);
    RenderSystem.applyModelViewMatrix();
    try {
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.setShaderTexture(0, textureId);

      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      drawPortalGeometry(buffer, source, cameraPosition, targetView);
      MeshData mesh = buffer.build();
      if (mesh != null) {
        BufferUploader.drawWithShader(mesh);
      }
    }
    finally {
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      modelViewStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
    }
  }

  private static void drawPortalGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, TargetView targetView) {
    PortalBasis basis = PortalBasis.from(source);
    PortalSpan span = PortalSpan.from(source, basis);
    Vec3 planeCenter = planeCenter(source);
    for (BlockPos pos : source.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(planeCenter);
      double minRight = blockCenter.dot(basis.right()) - 0.5D;
      double maxRight = blockCenter.dot(basis.right()) + 0.5D;
      double minUp = blockCenter.dot(basis.up()) - 0.5D;
      double maxUp = blockCenter.dot(basis.up()) + 0.5D;

      vertex(vertices, planePoint(planeCenter, basis, minRight, minUp).subtract(cameraPosition), span.u(minRight, targetView), span.v(minUp, targetView));
      vertex(vertices, planePoint(planeCenter, basis, maxRight, minUp).subtract(cameraPosition), span.u(maxRight, targetView), span.v(minUp, targetView));
      vertex(vertices, planePoint(planeCenter, basis, maxRight, maxUp).subtract(cameraPosition), span.u(maxRight, targetView), span.v(maxUp, targetView));
      vertex(vertices, planePoint(planeCenter, basis, minRight, maxUp).subtract(cameraPosition), span.u(minRight, targetView), span.v(maxUp, targetView));
    }
  }

  private static void vertex(BufferBuilder vertices, Vec3 point, float u, float v) {
    vertices.addVertex((float)point.x, (float)point.y, (float)point.z)
        .setUv(u, v)
        .setColor(255, 255, 255, 255);
  }

  private static Vec3 planePoint(Vec3 planeCenter, PortalBasis basis, double right, double up) {
    return planeCenter
        .add(basis.right().scale(right))
        .add(basis.up().scale(up))
        .add(basis.normal().scale(SURFACE_EPSILON));
  }

  private static TargetView targetView(RenderTarget originalTarget, PortalEndpoint source) {
    PortalBasis basis = PortalBasis.from(source);
    PortalSpan span = PortalSpan.from(source, basis);
    float portalAspect = Math.max(0.125F, Math.min(8.0F, (float)(span.maxRight() - span.minRight()) / (float)(span.maxUp() - span.minUp())));
    float windowAspect = (float)Math.max(1, originalTarget.width) / Math.max(1, originalTarget.height);
    float u0 = 0.0F;
    float u1 = 1.0F;
    float v0 = 0.0F;
    float v1 = 1.0F;
    if (portalAspect < windowAspect) {
      float cropWidth = portalAspect / windowAspect;
      u0 = (1.0F - cropWidth) * 0.5F;
      u1 = 1.0F - u0;
    }
    else if (portalAspect > windowAspect) {
      float cropHeight = windowAspect / portalAspect;
      v0 = (1.0F - cropHeight) * 0.5F;
      v1 = 1.0F - v0;
    }
    return new TargetView(Math.max(128, originalTarget.width), Math.max(128, originalTarget.height), u0, u1, v0, v1);
  }

  private static void restoreMainCamera(Minecraft minecraft, Entity originalCameraEntity, CameraType originalCameraType, float partialTick) {
    if (minecraft.level == null) {
      return;
    }

    Entity restoredEntity = originalCameraEntity == null ? minecraft.player : originalCameraEntity;
    if (restoredEntity == null) {
      return;
    }

    Camera camera = minecraft.gameRenderer.getMainCamera();
    camera.setup(minecraft.level, restoredEntity, !originalCameraType.isFirstPerson(), originalCameraType.isMirrored(), partialTick);
  }

  private static PortalCameraEntity marker(Level level) {
    if (cameraMarker == null || markerLevel != level) {
      cameraMarker = new PortalCameraEntity(level);
      markerLevel = level;
    }
    return cameraMarker;
  }

  private static Vec3 planeCenter(PortalEndpoint endpoint) {
    return endpoint.center().subtract(directionVector(endpoint.facing()).scale(0.5D));
  }

  private static Vec3 directionVector(Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  private record PortalBasis(Vec3 right, Vec3 up, Vec3 normal) {
    static PortalBasis from(PortalEndpoint endpoint) {
      Vec3 normal = directionVector(endpoint.facing()).normalize();
      Vec3 up = directionVector(endpoint.extension()).normalize();
      Vec3 right = up.cross(normal).normalize();
      if (right.lengthSqr() < 1.0E-6D) {
        right = normal.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
      }
      if (right.lengthSqr() < 1.0E-6D) {
        right = normal.cross(new Vec3(1.0D, 0.0D, 0.0D)).normalize();
      }
      up = normal.cross(right).normalize();
      return new PortalBasis(right, up, normal);
    }
  }

  private record PortalSpan(double minRight, double maxRight, double minUp, double maxUp) {
    static PortalSpan from(PortalEndpoint endpoint, PortalBasis basis) {
      double minRight = Double.POSITIVE_INFINITY;
      double maxRight = Double.NEGATIVE_INFINITY;
      double minUp = Double.POSITIVE_INFINITY;
      double maxUp = Double.NEGATIVE_INFINITY;
      Vec3 center = planeCenter(endpoint);
      for (BlockPos pos : endpoint.positions()) {
        Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(center);
        double blockRight = blockCenter.dot(basis.right());
        double blockUp = blockCenter.dot(basis.up());
        minRight = Math.min(minRight, blockRight - 0.5D);
        maxRight = Math.max(maxRight, blockRight + 0.5D);
        minUp = Math.min(minUp, blockUp - 0.5D);
        maxUp = Math.max(maxUp, blockUp + 0.5D);
      }
      if (endpoint.positions().isEmpty()) {
        minRight = -0.5D;
        maxRight = 0.5D;
        minUp = -0.5D;
        maxUp = 0.5D;
      }
      return new PortalSpan(minRight, maxRight, minUp, maxUp);
    }

    float u(double right, TargetView targetView) {
      return lerp(targetView.u0(), targetView.u1(), (float)((right - minRight) / Math.max(1.0E-6D, maxRight - minRight)));
    }

    float v(double up, TargetView targetView) {
      return lerp(targetView.v1(), targetView.v0(), (float)((up - minUp) / Math.max(1.0E-6D, maxUp - minUp)));
    }
  }

  private static float lerp(float from, float to, float delta) {
    return from + (to - from) * delta;
  }

  private record TargetView(int width, int height, float u0, float u1, float v0, float v1) {}

  private record RenderedPortalTexture(int textureId, TargetView targetView) {}

  private static final class CachedView {
    private TextureTarget target;

    private void ensureTarget(int width, int height) {
      if (target == null) {
        target = new TextureTarget(width, height, true, Minecraft.ON_OSX);
      }
      else if (target.width != width || target.height != height) {
        target.resize(width, height, Minecraft.ON_OSX);
      }
    }
  }

  private static final class PortalCameraEntity extends Marker {
    private PortalCameraEntity(Level level) {
      super(EntityType.MARKER, level);
      noPhysics = true;
    }
  }
}
