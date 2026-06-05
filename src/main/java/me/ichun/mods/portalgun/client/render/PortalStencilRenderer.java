package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.List;
import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.mixin.CameraAccessor;
import me.ichun.mods.portalgun.mixin.GameRendererAccessor;
import me.ichun.mods.portalgun.mixin.MinecraftAccessor;
import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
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
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

final class PortalStencilRenderer {
  private static final double SURFACE_EPSILON = 0.006D;
  private static final double EXIT_CAMERA_NUDGE = 0.05D;
  private static final int STENCIL_MASK = 0xFF;
  private static PortalCameraEntity cameraMarker;
  private static Level markerLevel;
  private static int debugReports;
  private static int directProgram;
  private static int directVertexArray;
  private static int directVertexBuffer;
  private static int directColorUniform;

  private PortalStencilRenderer() {}

  static void prepareFrame() {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null) {
      return;
    }

    ensureStencilTarget(minecraft.getMainRenderTarget());
    minecraft.getMainRenderTarget().bindWrite(false);
    GL11.glEnable(GL11.GL_STENCIL_TEST);
    GL11.glClearStencil(0);
    GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
    debugStencilWriteProbe(minecraft.getMainRenderTarget());
    GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
    setStencilLimitation(0);
  }

  static void finishFrame() {
    GL11.glStencilMask(STENCIL_MASK);
    GL11.glDisable(GL11.GL_STENCIL_TEST);
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    RenderSystem.colorMask(true, true, true, true);
  }

  static void renderPortalViews(List<PortalViewRequest> requests, RenderLevelStageEvent event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || minecraft.player == null || event.getLevelRenderer() != minecraft.levelRenderer) {
      return;
    }

    ensureStencilTarget(minecraft.getMainRenderTarget());
    minecraft.getMainRenderTarget().bindWrite(false);
    GL11.glEnable(GL11.GL_STENCIL_TEST);
    debug("renderPortalViews count={} target={} stencilEnabled={} stencilAttachmentSize={} framebufferStatus={}",
        requests.size(), minecraft.getMainRenderTarget().frameBufferId, minecraft.getMainRenderTarget().isStencilEnabled(),
        stencilAttachmentSize(), GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER));

    for (PortalViewRequest request : requests) {
      if (request.recursionDepth() != 0) {
        continue;
      }
      renderPortal(request, event);
    }

    setStencilLimitation(0);
  }

  private static void ensureStencilTarget(RenderTarget target) {
    if (!target.isStencilEnabled()) {
      target.enableStencil();
    }
  }

  private static void renderPortal(PortalViewRequest request, RenderLevelStageEvent event) {
    int outerStencilValue = 0;
    int portalStencilValue = 1;

    int stencilQuads = renderPortalAreaToStencil(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix(),
        outerStencilValue);
    debug("Rendered portal stencil area key={} sourceFacing={} blocks={} quads={} camera={}", request.portalKey(), request.source().facing(),
        request.source().positions().size(), stencilQuads, event.getCamera().getPosition());
    debugStencilCenter(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix());
    clearDepthInsidePortal(portalStencilValue);
    setStencilLimitation(portalStencilValue);
    if (PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get()) {
      drawStencilDebugFill();
    }
    else {
      renderPortalWorld(request, event);
    }
    restorePortalAreaDepth(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix(),
        portalStencilValue);
    clampStencilValue(outerStencilValue);
    renderPortalFrameOverlay(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix());
  }

  private static int renderPortalAreaToStencil(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, int outerStencilValue) {
    GL11.glEnable(GL11.GL_STENCIL_TEST);
    GL11.glStencilMask(STENCIL_MASK);
    GL11.glStencilFunc(GL11.GL_EQUAL, outerStencilValue, STENCIL_MASK);
    GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_INCR);
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    RenderSystem.colorMask(true, true, true, true);
    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
    int previousCullFaceMode = GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);
    RenderSystem.disableCull();
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    GL11.glDisable(GL11.GL_SCISSOR_TEST);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    GL11.glDepthFunc(GL11.GL_ALWAYS);

    try {
      return drawProjectedPortalArea(source, cameraPosition, modelViewMatrix, projectionMatrix, 0, 0, 0, 0);
    }
    finally {
      GL11.glDepthFunc(previousDepthFunc);
      if (!blendWasEnabled) {
        RenderSystem.disableBlend();
      }
      if (scissorWasEnabled) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
      }
      RenderSystem.colorMask(true, true, true, true);
      if (cullWasEnabled) {
        RenderSystem.enableCull();
      }
      else {
        RenderSystem.disableCull();
      }
      GL11.glCullFace(previousCullFaceMode);
    }
  }

  private static void clearDepthInsidePortal(int stencilValue) {
    setStencilLimitation(stencilValue);
    RenderSystem.colorMask(false, false, false, false);
    RenderSystem.depthMask(true);
    RenderSystem.enableDepthTest();
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    GL11.glDepthFunc(GL11.GL_ALWAYS);
    GL11.glDepthRange(1.0D, 1.0D);

    drawScreenQuad();

    GL11.glDepthRange(0.0D, 1.0D);
    GL11.glDepthFunc(previousDepthFunc);
    RenderSystem.colorMask(true, true, true, true);
  }

  private static void renderPortalWorld(PortalViewRequest request, RenderLevelStageEvent event) {
    Minecraft minecraft = Minecraft.getInstance();
    Vec3 destinationNormal = directionVector(request.destination().facing()).normalize();
    Vec3 transformedPosition = request.destinationCameraPosition().subtract(destinationNormal.scale(EXIT_CAMERA_NUDGE));
    Vec3 transformedLook = request.destinationLook();
    if (transformedLook.lengthSqr() < 1.0E-6D) {
      transformedLook = destinationNormal;
    }

    float yaw = (float)(Mth.atan2(transformedLook.x, transformedLook.z) * Mth.RAD_TO_DEG);
    float pitch = (float)(Mth.atan2(-transformedLook.y, transformedLook.horizontalDistance()) * Mth.RAD_TO_DEG);
    pitch = Mth.clamp(pitch, -90.0F, 90.0F);
    Matrix4f portalCameraTransform = inversePortalRotation(request.source(), request.destination());

    GameRendererAccessor gameRendererAccessor = (GameRendererAccessor)minecraft.gameRenderer;
    Camera originalCamera = minecraft.gameRenderer.getMainCamera();
    Camera portalCamera = new Camera();
    Entity originalCameraEntity = minecraft.getCameraEntity();
    Entity originalCrosshairPickEntity = minecraft.crosshairPickEntity;
    CameraType originalCameraType = minecraft.options.getCameraType();
    HitResult originalHitResult = minecraft.hitResult;
    boolean originalHideGui = minecraft.options.hideGui;
    Matrix4f originalProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    VertexSorting originalSorting = RenderSystem.getVertexSorting();
    Float originalPortalAspect = PortalRenderState.projectionAspect();
    String originalSuppressedPortalKey = PortalRenderState.suppressedPortalKey();
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
    boolean stencilWasEnabled = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
    int previousCullFaceMode = GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    boolean beganPortalView = false;
    boolean pushedWorldRenderInfo = false;

    try {
      gameRendererAccessor.portalgun$setMainCameraRaw(portalCamera);
      minecraft.options.setCameraType(CameraType.FIRST_PERSON);
      minecraft.options.hideGui = true;
      minecraft.gameRenderer.setRenderHand(false);
      PortalRenderHooks.beginPortalView();
      beganPortalView = true;
      PortalWorldRenderInfo.push(new PortalWorldRenderInfo(transformedPosition, portalCameraTransform, false));
      pushedWorldRenderInfo = true;
      PortalRenderState.setPortalRenderTarget(minecraft.getMainRenderTarget());
      PortalRenderState.setTerrainCameraPosition(transformedPosition);
      PortalRenderState.setClipPlane(planeCenter(request.destination()).add(destinationNormal.scale(SURFACE_EPSILON)), destinationNormal);
      PortalRenderState.suppressPortalKey(request.destination().portalKey());
      Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
      setStencilLimitation(1);
      minecraft.gameRenderer.renderLevel(event.getPartialTick());
    }
    finally {
      if (pushedWorldRenderInfo) {
        PortalWorldRenderInfo.pop();
      }
      PortalRenderState.clearTerrainCameraPosition();
      PortalRenderState.clearClipPlane();
      PortalRenderState.clearPortalRenderTarget();
      PortalRenderState.restoreProjectionAspect(originalPortalAspect);
      PortalRenderState.restoreSuppressedPortalKey(originalSuppressedPortalKey);
      if (beganPortalView) {
        PortalRenderHooks.endPortalView();
      }
      minecraft.gameRenderer.setRenderHand(PortalRenderHooks.portalRenderDepth() == 0);
      minecraft.options.hideGui = originalHideGui;
      minecraft.options.setCameraType(originalCameraType);
      minecraft.hitResult = originalHitResult;
      minecraft.crosshairPickEntity = originalCrosshairPickEntity;
      gameRendererAccessor.portalgun$setMainCameraRaw(originalCamera);
      minecraft.gameRenderer.resetProjectionMatrix(originalProjection);
      RenderSystem.setProjectionMatrix(originalProjection, originalSorting);
      minecraft.getMainRenderTarget().bindWrite(false);
      restorePortalWorldGlState(cullWasEnabled, previousCullFaceMode, depthWasEnabled, previousDepthFunc, blendWasEnabled, scissorWasEnabled,
          stencilWasEnabled);
      restoreMainCamera(minecraft, originalCameraEntity, originalCameraType, event.getPartialTick().getGameTimeDeltaPartialTick(true));
      if (minecraft.level != null) {
        minecraft.getEntityRenderDispatcher().prepare(minecraft.level, originalCamera, originalCrosshairPickEntity);
      }
    }
  }

  private static void restorePortalAreaDepth(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int stencilValue) {
    setStencilLimitation(stencilValue);
    RenderSystem.colorMask(false, false, false, false);
    RenderSystem.depthMask(true);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    GL11.glDepthFunc(GL11.GL_ALWAYS);

    drawPortalArea(source, cameraPosition, modelViewMatrix, projectionMatrix, 0, 0, 0, 0);

    GL11.glDepthFunc(previousDepthFunc);
    RenderSystem.colorMask(true, true, true, true);
  }

  private static void renderPortalFrameOverlay(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
    boolean stencilWasEnabled = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    VertexSorting previousSorting = RenderSystem.getVertexSorting();
    RenderSystem.setProjectionMatrix(new Matrix4f(projectionMatrix), previousSorting);

    Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
    modelViewStack.pushMatrix();
    modelViewStack.identity();
    modelViewStack.mul(modelViewMatrix);
    RenderSystem.applyModelViewMatrix();
    try {
      GL11.glDisable(GL11.GL_STENCIL_TEST);
      RenderSystem.enableDepthTest();
      GL11.glDepthFunc(GL11.GL_LEQUAL);
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.setShaderTexture(0, PortalBlockEntityRenderer.OUTLINE_TEXTURE);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      drawPortalFrameGeometry(buffer, source, cameraPosition);
      MeshData mesh = buffer.build();
      if (mesh != null) {
        BufferUploader.drawWithShader(mesh);
      }
    }
    finally {
      GL11.glDepthFunc(previousDepthFunc);
      if (depthWasEnabled) {
        RenderSystem.enableDepthTest();
      }
      else {
        RenderSystem.disableDepthTest();
      }
      RenderSystem.depthMask(true);
      if (blendWasEnabled) {
        RenderSystem.enableBlend();
      }
      else {
        RenderSystem.disableBlend();
      }
      if (cullWasEnabled) {
        RenderSystem.enableCull();
      }
      else {
        RenderSystem.disableCull();
      }
      if (stencilWasEnabled) {
        GL11.glEnable(GL11.GL_STENCIL_TEST);
      }
      else {
        GL11.glDisable(GL11.GL_STENCIL_TEST);
      }
      modelViewStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
    }
  }

  private static void clampStencilValue(int maximumValue) {
    GL11.glStencilMask(STENCIL_MASK);
    GL11.glStencilFunc(GL11.GL_LESS, maximumValue, STENCIL_MASK);
    GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_REPLACE, GL11.GL_REPLACE);
    RenderSystem.depthMask(false);
    RenderSystem.colorMask(false, false, false, false);
    RenderSystem.disableDepthTest();

    drawScreenQuad();

    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    RenderSystem.colorMask(true, true, true, true);
    setStencilLimitation(maximumValue);
  }

  private static void restorePortalWorldGlState(boolean cullWasEnabled, int previousCullFaceMode, boolean depthWasEnabled, int previousDepthFunc,
      boolean blendWasEnabled, boolean scissorWasEnabled, boolean stencilWasEnabled) {
    if (cullWasEnabled) {
      RenderSystem.enableCull();
    }
    else {
      RenderSystem.disableCull();
    }
    GL11.glCullFace(previousCullFaceMode);

    if (depthWasEnabled) {
      RenderSystem.enableDepthTest();
    }
    else {
      RenderSystem.disableDepthTest();
    }
    GL11.glDepthFunc(previousDepthFunc);
    RenderSystem.depthMask(true);
    RenderSystem.colorMask(true, true, true, true);

    if (blendWasEnabled) {
      RenderSystem.enableBlend();
    }
    else {
      RenderSystem.disableBlend();
    }
    if (scissorWasEnabled) {
      GL11.glEnable(GL11.GL_SCISSOR_TEST);
    }
    else {
      GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }
    if (stencilWasEnabled) {
      GL11.glEnable(GL11.GL_STENCIL_TEST);
      setStencilLimitation(1);
    }
    else {
      GL11.glDisable(GL11.GL_STENCIL_TEST);
    }
  }

  private static void setStencilLimitation(int stencilValue) {
    GL11.glStencilMask(0);
    GL11.glStencilFunc(GL11.GL_EQUAL, stencilValue, STENCIL_MASK);
    GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
  }

  private static void drawPortalArea(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int red, int green, int blue, int alpha) {
    withWorldMatrices(modelViewMatrix, projectionMatrix, () -> {
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
      drawPortalGeometry(buffer, source, cameraPosition, red, green, blue, alpha);
      MeshData mesh = buffer.build();
      if (mesh != null) {
        BufferUploader.drawWithShader(mesh);
      }
    });
  }

  private static int drawProjectedPortalArea(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int red, int green, int blue, int alpha) {
    float[] vertices = new float[Math.max(1, source.positions().size()) * 54];
    int floatCount = drawProjectedPortalGeometry(vertices, source, cameraPosition, modelViewMatrix, projectionMatrix);
    if (floatCount > 0) {
      drawDirectClipTriangles(vertices, floatCount, red, green, blue, alpha);
    }
    return floatCount / 18;
  }

  private static void drawPortalGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, int red, int green, int blue,
      int alpha) {
    PortalBasis basis = PortalBasis.from(source);
    Vec3 planeCenter = planeCenter(source);
    for (BlockPos pos : source.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(planeCenter);
      double minRight = blockCenter.dot(basis.right()) - 0.5D;
      double maxRight = blockCenter.dot(basis.right()) + 0.5D;
      double minUp = blockCenter.dot(basis.up()) - 0.5D;
      double maxUp = blockCenter.dot(basis.up()) + 0.5D;

      quad(vertices, planePoint(planeCenter, basis, minRight, minUp).subtract(cameraPosition),
          planePoint(planeCenter, basis, maxRight, minUp).subtract(cameraPosition),
          planePoint(planeCenter, basis, maxRight, maxUp).subtract(cameraPosition),
          planePoint(planeCenter, basis, minRight, maxUp).subtract(cameraPosition), red, green, blue, alpha);
    }
  }

  private static void drawPortalFrameGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition) {
    PortalBasis basis = PortalBasis.from(source);
    PortalSpan span = PortalSpan.from(source, basis);
    Vec3 planeCenter = planeCenter(source);
    int colour = source.colour();
    int red = (colour >> 16) & 0xFF;
    int green = (colour >> 8) & 0xFF;
    int blue = colour & 0xFF;
    for (BlockPos pos : source.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(planeCenter);
      double minRight = blockCenter.dot(basis.right()) - 0.5D;
      double maxRight = blockCenter.dot(basis.right()) + 0.5D;
      double minUp = blockCenter.dot(basis.up()) - 0.5D;
      double maxUp = blockCenter.dot(basis.up()) + 0.5D;

      vertex(vertices, planePoint(planeCenter, basis, minRight, minUp).subtract(cameraPosition), span.u(minRight), span.v(minUp), red, green, blue);
      vertex(vertices, planePoint(planeCenter, basis, maxRight, minUp).subtract(cameraPosition), span.u(maxRight), span.v(minUp), red, green, blue);
      vertex(vertices, planePoint(planeCenter, basis, maxRight, maxUp).subtract(cameraPosition), span.u(maxRight), span.v(maxUp), red, green, blue);
      vertex(vertices, planePoint(planeCenter, basis, minRight, maxUp).subtract(cameraPosition), span.u(minRight), span.v(maxUp), red, green, blue);
    }
  }

  private static int drawProjectedPortalGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, int red, int green, int blue, int alpha) {
    PortalBasis basis = PortalBasis.from(source);
    Vec3 planeCenter = planeCenter(source);
    int quads = 0;
    for (BlockPos pos : source.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(planeCenter);
      double minRight = blockCenter.dot(basis.right()) - 0.5D;
      double maxRight = blockCenter.dot(basis.right()) + 0.5D;
      double minUp = blockCenter.dot(basis.up()) - 0.5D;
      double maxUp = blockCenter.dot(basis.up()) + 0.5D;

      Vector4f p1 = projectToNdc(planePoint(planeCenter, basis, minRight, minUp), cameraPosition, modelViewMatrix, projectionMatrix);
      Vector4f p2 = projectToNdc(planePoint(planeCenter, basis, maxRight, minUp), cameraPosition, modelViewMatrix, projectionMatrix);
      Vector4f p3 = projectToNdc(planePoint(planeCenter, basis, maxRight, maxUp), cameraPosition, modelViewMatrix, projectionMatrix);
      Vector4f p4 = projectToNdc(planePoint(planeCenter, basis, minRight, maxUp), cameraPosition, modelViewMatrix, projectionMatrix);
      if (!isProjectedPointUsable(p1) || !isProjectedPointUsable(p2) || !isProjectedPointUsable(p3) || !isProjectedPointUsable(p4)) {
        continue;
      }

      quad(vertices, new Vec3(p1.x(), p1.y(), 0.0D), new Vec3(p2.x(), p2.y(), 0.0D), new Vec3(p3.x(), p3.y(), 0.0D),
          new Vec3(p4.x(), p4.y(), 0.0D), red, green, blue, alpha);
      quads++;
    }
    return quads;
  }

  private static int drawProjectedPortalGeometry(float[] vertices, PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix) {
    PortalBasis basis = PortalBasis.from(source);
    Vec3 planeCenter = planeCenter(source);
    int floatCount = 0;
    Vector4f[] input = new Vector4f[4];
    Vector4f[] clipped = new Vector4f[6];
    for (BlockPos pos : source.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(planeCenter);
      double minRight = blockCenter.dot(basis.right()) - 0.5D;
      double maxRight = blockCenter.dot(basis.right()) + 0.5D;
      double minUp = blockCenter.dot(basis.up()) - 0.5D;
      double maxUp = blockCenter.dot(basis.up()) + 0.5D;

      input[0] = projectToClip(planePoint(planeCenter, basis, minRight, minUp), cameraPosition, modelViewMatrix, projectionMatrix);
      input[1] = projectToClip(planePoint(planeCenter, basis, maxRight, minUp), cameraPosition, modelViewMatrix, projectionMatrix);
      input[2] = projectToClip(planePoint(planeCenter, basis, maxRight, maxUp), cameraPosition, modelViewMatrix, projectionMatrix);
      input[3] = projectToClip(planePoint(planeCenter, basis, minRight, maxUp), cameraPosition, modelViewMatrix, projectionMatrix);
      int clippedCount = clipAgainstNearPlane(input, 4, clipped);
      if (clippedCount < 3) {
        continue;
      }

      for (int i = 1; i < clippedCount - 1; i++) {
        floatCount = appendProjectedClipTriangle(vertices, floatCount, clipped[0], clipped[i], clipped[i + 1]);
      }
    }
    return floatCount;
  }

  private static void drawScreenQuad() {
    drawScreenQuad(0, 0, 0, 0);
  }

  private static void drawStencilDebugFill() {
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    RenderSystem.disableDepthTest();
    RenderSystem.depthMask(false);
    RenderSystem.colorMask(true, true, true, true);
    drawScreenQuad(255, 0, 255, 180);
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    GL11.glDepthFunc(previousDepthFunc);
  }

  static void drawDebugCornerMarker() {
    boolean stencilWasEnabled = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    if (stencilWasEnabled) {
      GL11.glDisable(GL11.GL_STENCIL_TEST);
    }
    RenderSystem.disableDepthTest();
    RenderSystem.depthMask(false);
    RenderSystem.colorMask(true, true, true, true);
    drawScreenQuad(-1.0D, 0.86D, -0.86D, 1.0D, 255, 32, 32, 255);
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    GL11.glDepthFunc(previousDepthFunc);
    if (stencilWasEnabled) {
      GL11.glEnable(GL11.GL_STENCIL_TEST);
    }
  }

  private static void drawScreenQuad(int red, int green, int blue, int alpha) {
    drawScreenQuad(-1.0D, -1.0D, 1.0D, 1.0D, red, green, blue, alpha);
  }

  private static void drawScreenQuad(double minX, double minY, double maxX, double maxY, int red, int green, int blue, int alpha) {
    float[] vertices = new float[18];
    int floatCount = appendClipQuad(vertices, 0, (float)minX, (float)minY, (float)maxX, (float)minY, (float)maxX, (float)maxY, (float)minX,
        (float)maxY);
    drawDirectClipTriangles(vertices, floatCount, red, green, blue, alpha);
  }

  private static void withWorldMatrices(Matrix4f modelViewMatrix, Matrix4f projectionMatrix, Runnable render) {
    Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    VertexSorting previousSorting = RenderSystem.getVertexSorting();
    RenderSystem.setProjectionMatrix(new Matrix4f(projectionMatrix), previousSorting);

    Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
    modelViewStack.pushMatrix();
    modelViewStack.identity();
    modelViewStack.mul(modelViewMatrix);
    RenderSystem.applyModelViewMatrix();
    try {
      render.run();
    }
    finally {
      modelViewStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
    }
  }

  private static void quad(BufferBuilder vertices, Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4, int red, int green, int blue, int alpha) {
    vertex(vertices, p1, red, green, blue, alpha);
    vertex(vertices, p2, red, green, blue, alpha);
    vertex(vertices, p3, red, green, blue, alpha);
    vertex(vertices, p1, red, green, blue, alpha);
    vertex(vertices, p3, red, green, blue, alpha);
    vertex(vertices, p4, red, green, blue, alpha);
  }

  private static void vertex(BufferBuilder vertices, Vec3 point, int red, int green, int blue, int alpha) {
    vertices.addVertex((float)point.x, (float)point.y, (float)point.z)
        .setColor(red, green, blue, alpha);
  }

  private static void vertex(BufferBuilder vertices, Vec3 point, float u, float v, int red, int green, int blue) {
    vertices.addVertex((float)point.x, (float)point.y, (float)point.z)
        .setUv(u, v)
        .setColor(red, green, blue, 255);
  }

  private static int appendClipQuad(float[] vertices, int offset, float x1, float y1, float x2, float y2, float x3, float y3, float x4,
      float y4) {
    offset = appendClipVertex(vertices, offset, x1, y1);
    offset = appendClipVertex(vertices, offset, x2, y2);
    offset = appendClipVertex(vertices, offset, x3, y3);
    offset = appendClipVertex(vertices, offset, x1, y1);
    offset = appendClipVertex(vertices, offset, x3, y3);
    return appendClipVertex(vertices, offset, x4, y4);
  }

  private static int appendClipVertex(float[] vertices, int offset, float x, float y) {
    vertices[offset++] = x;
    vertices[offset++] = y;
    vertices[offset++] = 0.0F;
    return offset;
  }

  private static int appendProjectedClipTriangle(float[] vertices, int offset, Vector4f p1, Vector4f p2, Vector4f p3) {
    offset = appendProjectedClipVertex(vertices, offset, p1);
    offset = appendProjectedClipVertex(vertices, offset, p2);
    return appendProjectedClipVertex(vertices, offset, p3);
  }

  private static int appendProjectedClipVertex(float[] vertices, int offset, Vector4f point) {
    if (Math.abs(point.w()) < 1.0E-6F) {
      return offset;
    }
    return appendClipVertex(vertices, offset, point.x() / point.w(), point.y() / point.w());
  }

  private static void drawDirectClipTriangles(float[] vertices, int floatCount, int red, int green, int blue, int alpha) {
    if (floatCount <= 0) {
      return;
    }

    ensureDirectDrawResources();
    int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
    int previousVertexArray = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
    int previousArrayBuffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);

    FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(floatCount);
    vertexBuffer.put(vertices, 0, floatCount);
    vertexBuffer.flip();

    GL20.glUseProgram(directProgram);
    GL20.glUniform4f(directColorUniform, red / 255.0F, green / 255.0F, blue / 255.0F, alpha / 255.0F);
    GL30.glBindVertexArray(directVertexArray);
    GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, directVertexBuffer);
    GL15.glBufferData(GL15.GL_ARRAY_BUFFER, vertexBuffer, GL15.GL_STREAM_DRAW);
    GL20.glEnableVertexAttribArray(0);
    GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 3 * Float.BYTES, 0L);
    GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, floatCount / 3);
    GL20.glDisableVertexAttribArray(0);
    GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, previousArrayBuffer);
    GL30.glBindVertexArray(previousVertexArray);
    GL20.glUseProgram(previousProgram);
  }

  private static void ensureDirectDrawResources() {
    if (directProgram != 0) {
      return;
    }

    int vertexShader = compileDirectShader(GL20.GL_VERTEX_SHADER,
        "#version 150\n"
            + "in vec3 Position;\n"
            + "void main() {\n"
            + "    gl_Position = vec4(Position, 1.0);\n"
            + "}\n");
    int fragmentShader = compileDirectShader(GL20.GL_FRAGMENT_SHADER,
        "#version 150\n"
            + "uniform vec4 Color;\n"
            + "out vec4 FragColor;\n"
            + "void main() {\n"
            + "    FragColor = Color;\n"
            + "}\n");

    directProgram = GL20.glCreateProgram();
    GL20.glAttachShader(directProgram, vertexShader);
    GL20.glAttachShader(directProgram, fragmentShader);
    GL20.glBindAttribLocation(directProgram, 0, "Position");
    GL20.glLinkProgram(directProgram);
    if (GL20.glGetProgrami(directProgram, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
      String message = GL20.glGetProgramInfoLog(directProgram, 2048);
      throw new IllegalStateException("Failed to link portal stencil direct shader: " + message);
    }

    GL20.glDetachShader(directProgram, vertexShader);
    GL20.glDetachShader(directProgram, fragmentShader);
    GL20.glDeleteShader(vertexShader);
    GL20.glDeleteShader(fragmentShader);
    directColorUniform = GL20.glGetUniformLocation(directProgram, "Color");
    directVertexArray = GL30.glGenVertexArrays();
    directVertexBuffer = GL15.glGenBuffers();
  }

  private static int compileDirectShader(int type, String source) {
    int shader = GL20.glCreateShader(type);
    GL20.glShaderSource(shader, source);
    GL20.glCompileShader(shader);
    if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
      String message = GL20.glGetShaderInfoLog(shader, 2048);
      GL20.glDeleteShader(shader);
      throw new IllegalStateException("Failed to compile portal stencil direct shader: " + message);
    }
    return shader;
  }

  private static Vec3 planePoint(Vec3 planeCenter, PortalBasis basis, double right, double up) {
    return planeCenter
        .add(basis.right().scale(right))
        .add(basis.up().scale(up))
        .add(basis.normal().scale(SURFACE_EPSILON));
  }

  private static Matrix4f inversePortalRotation(PortalEndpoint source, PortalEndpoint destination) {
    PortalBasis sourceBasis = PortalBasis.from(source);
    PortalBasis destinationBasis = PortalBasis.from(destination);
    Matrix4f rotation = new Matrix4f().identity();
    setColumn(rotation, 0, transformVector(new Vec3(1.0D, 0.0D, 0.0D), sourceBasis, destinationBasis));
    setColumn(rotation, 1, transformVector(new Vec3(0.0D, 1.0D, 0.0D), sourceBasis, destinationBasis));
    setColumn(rotation, 2, transformVector(new Vec3(0.0D, 0.0D, 1.0D), sourceBasis, destinationBasis));
    return rotation.invert();
  }

  private static Vec3 transformVector(Vec3 vector, PortalBasis sourceBasis, PortalBasis destinationBasis) {
    double right = vector.dot(sourceBasis.right());
    double up = vector.dot(sourceBasis.up());
    double normal = vector.dot(sourceBasis.normal());
    return destinationBasis.right().scale(-right)
        .add(destinationBasis.up().scale(up))
        .add(destinationBasis.normal().scale(-normal));
  }

  private static void setColumn(Matrix4f matrix, int column, Vec3 vector) {
    switch (column) {
      case 0 -> {
        matrix.m00((float)vector.x);
        matrix.m01((float)vector.y);
        matrix.m02((float)vector.z);
      }
      case 1 -> {
        matrix.m10((float)vector.x);
        matrix.m11((float)vector.y);
        matrix.m12((float)vector.z);
      }
      case 2 -> {
        matrix.m20((float)vector.x);
        matrix.m21((float)vector.y);
        matrix.m22((float)vector.z);
      }
      default -> throw new IllegalArgumentException("Unsupported matrix column: " + column);
    }
  }

  private static Vector4f projectToNdc(Vec3 worldPosition, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
    Vector4f projected = projectToClip(worldPosition, cameraPosition, modelViewMatrix, projectionMatrix);
    if (projected.w() == 0.0F) {
      return new Vector4f(Float.NaN);
    }
    projected.div(projected.w());
    return projected;
  }

  private static Vector4f projectToClip(Vec3 worldPosition, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
    Vec3 relative = worldPosition.subtract(cameraPosition);
    Vector4f projected = new Vector4f((float)relative.x, (float)relative.y, (float)relative.z, 1.0F);
    projected.mul(modelViewMatrix);
    projected.mul(projectionMatrix);
    return projected;
  }

  private static int clipAgainstNearPlane(Vector4f[] input, int inputCount, Vector4f[] output) {
    int outputCount = 0;
    for (int i = 0; i < inputCount; i++) {
      Vector4f current = input[i];
      Vector4f previous = input[(i + inputCount - 1) % inputCount];
      float currentDistance = nearPlaneDistance(current);
      float previousDistance = nearPlaneDistance(previous);
      boolean currentInside = currentDistance >= 1.0E-5F;
      boolean previousInside = previousDistance >= 1.0E-5F;

      if (currentInside != previousInside) {
        output[outputCount++] = interpolateClip(previous, current, previousDistance / (previousDistance - currentDistance));
      }
      if (currentInside) {
        output[outputCount++] = new Vector4f(current);
      }
    }
    return outputCount;
  }

  private static float nearPlaneDistance(Vector4f point) {
    return point.z() + point.w();
  }

  private static Vector4f interpolateClip(Vector4f from, Vector4f to, float progress) {
    return new Vector4f(
        Mth.lerp(progress, from.x(), to.x()),
        Mth.lerp(progress, from.y(), to.y()),
        Mth.lerp(progress, from.z(), to.z()),
        Mth.lerp(progress, from.w(), to.w()));
  }

  private static boolean isProjectedPointUsable(Vector4f point) {
    return Float.isFinite(point.x()) && Float.isFinite(point.y());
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

  private static int stencilAttachmentSize() {
    int objectType = GL30.glGetFramebufferAttachmentParameteri(GL30.GL_FRAMEBUFFER, GL30.GL_STENCIL_ATTACHMENT,
        GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE);
    if (objectType == GL11.GL_NONE) {
      return 0;
    }
    return GL30.glGetFramebufferAttachmentParameteri(GL30.GL_FRAMEBUFFER, GL30.GL_STENCIL_ATTACHMENT,
        GL30.GL_FRAMEBUFFER_ATTACHMENT_STENCIL_SIZE);
  }

  private static void debugStencilCenter(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
    if (!PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get()) {
      return;
    }

    Vec3 relativeCenter = planeCenter(source).subtract(cameraPosition);
    Vector4f projected = new Vector4f((float)relativeCenter.x, (float)relativeCenter.y, (float)relativeCenter.z, 1.0F);
    projected.mul(modelViewMatrix);
    projected.mul(projectionMatrix);
    if (projected.w() == 0.0F) {
      debug("Stencil center sample skipped: projected center has zero W");
      return;
    }

    float ndcX = projected.x() / projected.w();
    float ndcY = projected.y() / projected.w();
    if (ndcX < -1.0F || ndcX > 1.0F || ndcY < -1.0F || ndcY > 1.0F) {
      debug("Stencil center sample outside screen: ndc=({}, {})", ndcX, ndcY);
      return;
    }

    int pixelX = ndcToPixelX(ndcX);
    int pixelY = ndcToPixelY(ndcY);
    int stencilValue = readStencilPixel(pixelX, pixelY);
    debug("Stencil center sample sourceFacing={} screen=({}, {}) ndc=({}, {}) value={}", source.facing(), pixelX, pixelY, ndcX, ndcY,
        stencilValue);
  }

  private static void debugStencilWriteProbe(RenderTarget target) {
    if (!PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get()) {
      return;
    }

    int pixelX = ndcToPixelX(-0.9F);
    int pixelY = ndcToPixelY(-0.9F);

    GL11.glStencilMask(STENCIL_MASK);
    GL11.glClearStencil(7);
    GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
    int clearValue = readStencilPixel(pixelX, pixelY);
    GL11.glClearStencil(0);
    GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);

    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
    GL11.glEnable(GL11.GL_STENCIL_TEST);
    GL11.glStencilFunc(GL11.GL_ALWAYS, 7, STENCIL_MASK);
    GL11.glStencilOp(GL11.GL_REPLACE, GL11.GL_REPLACE, GL11.GL_REPLACE);
    RenderSystem.disableDepthTest();
    RenderSystem.depthMask(false);
    RenderSystem.disableCull();
    GL11.glDisable(GL11.GL_SCISSOR_TEST);
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.colorMask(true, true, true, true);
    drawScreenQuad(-0.95D, -0.95D, -0.85D, -0.85D, 255, 255, 255, 0);
    RenderSystem.colorMask(true, true, true, true);
    if (!blendWasEnabled) {
      RenderSystem.disableBlend();
    }
    if (cullWasEnabled) {
      RenderSystem.enableCull();
    }
    if (scissorWasEnabled) {
      GL11.glEnable(GL11.GL_SCISSOR_TEST);
    }
    RenderSystem.depthMask(true);
    RenderSystem.enableDepthTest();

    debug("Stencil write probe target={} screen=({}, {}) clearValue={} drawValue={}", target.frameBufferId, pixelX, pixelY, clearValue,
        readStencilPixel(pixelX, pixelY));
  }

  private static int ndcToPixelX(float ndcX) {
    RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
    return Mth.clamp((int)((ndcX * 0.5F + 0.5F) * target.viewWidth), 0, target.viewWidth - 1);
  }

  private static int ndcToPixelY(float ndcY) {
    RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
    return Mth.clamp((int)((ndcY * 0.5F + 0.5F) * target.viewHeight), 0, target.viewHeight - 1);
  }

  private static int readStencilPixel(int pixelX, int pixelY) {
    ByteBuffer stencilValue = BufferUtils.createByteBuffer(1);
    GL11.glReadPixels(pixelX, pixelY, 1, 1, GL11.GL_STENCIL_INDEX, GL11.GL_UNSIGNED_BYTE, stencilValue);
    return stencilValue.get(0) & 0xFF;
  }

  private static void debug(String message, Object... args) {
    if (!PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get() || debugReports >= 120) {
      return;
    }
    debugReports++;
    PortalGunMod.LOGGER.info("[PortalStencilDebug] " + message, args);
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

    float u(double right) {
      return (float)((right - minRight) / Math.max(1.0E-6D, maxRight - minRight));
    }

    float v(double up) {
      return 1.0F - (float)((up - minUp) / Math.max(1.0E-6D, maxUp - minUp));
    }
  }

  private static final class PortalCameraEntity extends Marker {
    private PortalCameraEntity(Level level) {
      super(EntityType.MARKER, level);
      noPhysics = true;
    }
  }
}
