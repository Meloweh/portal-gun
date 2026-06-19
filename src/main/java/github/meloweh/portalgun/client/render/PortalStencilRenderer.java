package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.List;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.mixin.CameraAccessor;
import github.meloweh.portalgun.mixin.GameRendererAccessor;
import github.meloweh.portalgun.mixin.LevelRendererAccessor;
import github.meloweh.portalgun.mixin.MinecraftAccessor;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalGeometry.PortalBasis;
import github.meloweh.portalgun.server.PortalGeometry.PortalSpan;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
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
  private static final double SURFACE_EPSILON = 0.001D;
  private static final double SHADER_FRAME_PLANE_SCALE = 2.45D;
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

  static void applyPortalViewStencil(int stencilValue) {
    GL11.glEnable(GL11.GL_STENCIL_TEST);
    setStencilLimitation(stencilValue);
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

    int activeDepth = PortalRenderHooks.portalRenderDepth();
    for (PortalViewRequest request : requests) {
      if (request.recursionDepth() != activeDepth) {
        continue;
      }
      renderPortal(request, event);
    }

    setStencilLimitation(activeDepth);
  }

  private static void ensureStencilTarget(RenderTarget target) {
    if (!target.isStencilEnabled()) {
      target.enableStencil();
    }
  }

  private static void renderPortal(PortalViewRequest request, RenderLevelStageEvent event) {
    int outerStencilValue = request.recursionDepth();
    int portalStencilValue = request.recursionDepth() + 1;

    int stencilQuads = renderPortalAreaToStencil(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix(),
        outerStencilValue, request.sourceOpenScale());
    debug("Rendered portal stencil area key={} sourceFacing={} blocks={} quads={} camera={}", request.portalKey(), request.source().facing(),
        request.source().positions().size(), stencilQuads, event.getCamera().getPosition());
    debugStencilCenter(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix());
    if (stencilQuads <= 0) {
      return;
    }
    clearDepthInsidePortal(portalStencilValue);
    setStencilLimitation(portalStencilValue);
    if (PortalGunConfig.DEBUG_PORTAL_STENCIL_MASK.get()) {
      drawStencilDebugFill();
    }
    else {
      renderPortalWorld(request, event, portalStencilValue);
    }
    restorePortalAreaDepth(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix(),
        portalStencilValue, request.sourceOpenScale());
    clampStencilValue(outerStencilValue);
    renderPortalFrameOverlay(request.source(), event.getCamera().getPosition(), event.getModelViewMatrix(), event.getProjectionMatrix(),
        outerStencilValue, request.sourceOpenScale());
  }

  private static int renderPortalAreaToStencil(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, int outerStencilValue, double openScale) {
    GL11.glEnable(GL11.GL_STENCIL_TEST);
    GL11.glStencilMask(STENCIL_MASK);
    GL11.glStencilFunc(GL11.GL_EQUAL, outerStencilValue, STENCIL_MASK);
    GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_INCR);
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    RenderSystem.colorMask(false, false, false, false);
    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
    int previousCullFaceMode = GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);
    RenderSystem.disableCull();
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    GL11.glDisable(GL11.GL_SCISSOR_TEST);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    GL11.glDepthFunc(GL11.GL_LEQUAL);

    try {
      return drawProjectedPortalArea(source, cameraPosition, modelViewMatrix, projectionMatrix, 0, 0, 0, 0, openScale);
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

  private static void renderPortalWorld(PortalViewRequest request, RenderLevelStageEvent event, int stencilValue) {
    Minecraft minecraft = Minecraft.getInstance();
    Vec3 destinationNormal = PortalGeometry.directionVector(request.destination().facing()).normalize();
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
    boolean originalRenderHand = gameRendererAccessor.portalgun$getRenderHandRaw();
    Float originalPortalAspect = PortalRenderState.projectionAspect();
    String originalSuppressedPortalKey = PortalRenderState.suppressedPortalKey();
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
    boolean stencilWasEnabled = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
    int previousCullFaceMode = GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    LevelRenderSnapshot levelRenderSnapshot = LevelRenderSnapshot.capture(minecraft.levelRenderer);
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
      PortalRenderState.setClipPlane(PortalGeometry.planeCenter(request.destination()).add(destinationNormal.scale(SURFACE_EPSILON)), destinationNormal);
      PortalRenderState.suppressPortalKey(request.destination().portalKey());
      Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
      setStencilLimitation(stencilValue);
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
      minecraft.gameRenderer.setRenderHand(originalRenderHand);
      minecraft.options.hideGui = originalHideGui;
      minecraft.options.setCameraType(originalCameraType);
      minecraft.hitResult = originalHitResult;
      minecraft.crosshairPickEntity = originalCrosshairPickEntity;
      gameRendererAccessor.portalgun$setMainCameraRaw(originalCamera);
      minecraft.gameRenderer.resetProjectionMatrix(originalProjection);
      RenderSystem.setProjectionMatrix(originalProjection, originalSorting);
      minecraft.getMainRenderTarget().bindWrite(false);
      levelRenderSnapshot.restore(minecraft.levelRenderer);
      restorePortalWorldGlState(cullWasEnabled, previousCullFaceMode, depthWasEnabled, previousDepthFunc, blendWasEnabled, scissorWasEnabled,
          stencilWasEnabled, stencilValue);
      restoreMainCamera(minecraft, originalCameraEntity, originalCameraType, event.getPartialTick().getGameTimeDeltaPartialTick(true));
      if (minecraft.level != null) {
        minecraft.getEntityRenderDispatcher().prepare(minecraft.level, originalCamera, originalCrosshairPickEntity);
      }
    }
  }

  private static void restorePortalAreaDepth(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int stencilValue, double openScale) {
    setStencilLimitation(stencilValue);
    RenderSystem.colorMask(false, false, false, false);
    RenderSystem.depthMask(true);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    GL11.glDepthFunc(GL11.GL_ALWAYS);

    drawPortalArea(source, cameraPosition, modelViewMatrix, projectionMatrix, 0, 0, 0, 0, openScale);

    GL11.glDepthFunc(previousDepthFunc);
    RenderSystem.colorMask(true, true, true, true);
  }

  private static void renderPortalFrameOverlay(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int stencilValue, double openScale) {
    if (!PortalFrameVisibility.canRenderFrame(source.portalKey())) {
      return;
    }
    if (PortalRenderTypes.hasPortalShader()) {
      renderPortalShaderFrameOverlay(source, cameraPosition, modelViewMatrix, projectionMatrix, stencilValue, openScale);
      return;
    }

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
      GL11.glEnable(GL11.GL_STENCIL_TEST);
      setStencilLimitation(stencilValue);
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
      drawPortalFrameGeometry(buffer, source, cameraPosition, openScale);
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
        setStencilLimitation(stencilValue);
      }
      else {
        GL11.glDisable(GL11.GL_STENCIL_TEST);
      }
      modelViewStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
    }
  }

  private static void renderPortalShaderFrameOverlay(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, int stencilValue, double openScale) {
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
      GL11.glEnable(GL11.GL_STENCIL_TEST);
      setStencilLimitation(stencilValue);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShader(PortalRenderTypes::portalShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
      drawPortalShaderFrameGeometry(buffer, source, cameraPosition, openScale);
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
        setStencilLimitation(stencilValue);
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
    GL11.glStencilFunc(GL11.GL_GREATER, maximumValue, STENCIL_MASK);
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
      boolean blendWasEnabled, boolean scissorWasEnabled, boolean stencilWasEnabled, int stencilValue) {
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
      setStencilLimitation(stencilValue);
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
    drawPortalArea(source, cameraPosition, modelViewMatrix, projectionMatrix, red, green, blue, alpha, 1.0D);
  }

  private static void drawPortalArea(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int red, int green, int blue, int alpha, double openScale) {
    withWorldMatrices(modelViewMatrix, projectionMatrix, () -> {
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
      drawPortalGeometry(buffer, source, cameraPosition, red, green, blue, alpha, openScale);
      MeshData mesh = buffer.build();
      if (mesh != null) {
        BufferUploader.drawWithShader(mesh);
      }
    });
  }

  private static int drawProjectedPortalArea(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int red, int green, int blue, int alpha) {
    return drawProjectedPortalArea(source, cameraPosition, modelViewMatrix, projectionMatrix, red, green, blue, alpha, 1.0D);
  }

  private static int drawProjectedPortalArea(PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix,
      int red, int green, int blue, int alpha, double openScale) {
    float[] vertices = new float[Math.max(1, source.positions().size()) * 54];
    int floatCount = drawProjectedPortalGeometry(vertices, source, cameraPosition, modelViewMatrix, projectionMatrix, openScale);
    if (floatCount > 0) {
      drawDirectClipTriangles(vertices, floatCount, red, green, blue, alpha);
    }
    return floatCount / 18;
  }

  private static void drawPortalGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, int red, int green, int blue,
      int alpha) {
    drawPortalGeometry(vertices, source, cameraPosition, red, green, blue, alpha, 1.0D);
  }

  private static void drawPortalGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, int red, int green, int blue,
      int alpha, double openScale) {
    PortalBasis basis = PortalGeometry.basis(source);
    PortalSpan span = scaledSpan(PortalGeometry.visualSpan(source, basis), openScale);
    Vec3 planeCenter = PortalGeometry.planeCenter(source);
    quad(vertices, planePoint(planeCenter, basis, span.minRight(), span.minUp()).subtract(cameraPosition),
        planePoint(planeCenter, basis, span.maxRight(), span.minUp()).subtract(cameraPosition),
        planePoint(planeCenter, basis, span.maxRight(), span.maxUp()).subtract(cameraPosition),
        planePoint(planeCenter, basis, span.minRight(), span.maxUp()).subtract(cameraPosition), red, green, blue, alpha);
  }

  private static void drawPortalFrameGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition) {
    drawPortalFrameGeometry(vertices, source, cameraPosition, 1.0D, 255);
  }

  private static void drawPortalFrameGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, double openScale) {
    drawPortalFrameGeometry(vertices, source, cameraPosition, openScale, 255);
  }

  private static void drawPortalFrameGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, double openScale, int alpha) {
    PortalBasis basis = PortalGeometry.basis(source);
    PortalSpan span = scaledSpan(PortalGeometry.visualSpan(source, basis), openScale);
    Vec3 planeCenter = PortalGeometry.planeCenter(source);
    int colour = source.colour();
    int red = (colour >> 16) & 0xFF;
    int green = (colour >> 8) & 0xFF;
    int blue = colour & 0xFF;
    vertex(vertices, planePoint(planeCenter, basis, span.minRight(), span.minUp()).subtract(cameraPosition), span.u(span.minRight()), span.v(span.minUp()), red, green, blue, alpha);
    vertex(vertices, planePoint(planeCenter, basis, span.maxRight(), span.minUp()).subtract(cameraPosition), span.u(span.maxRight()), span.v(span.minUp()), red, green, blue, alpha);
    vertex(vertices, planePoint(planeCenter, basis, span.maxRight(), span.maxUp()).subtract(cameraPosition), span.u(span.maxRight()), span.v(span.maxUp()), red, green, blue, alpha);
    vertex(vertices, planePoint(planeCenter, basis, span.minRight(), span.maxUp()).subtract(cameraPosition), span.u(span.minRight()), span.v(span.maxUp()), red, green, blue, alpha);
  }

  private static void drawPortalShaderFrameGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition) {
    drawPortalShaderFrameGeometry(vertices, source, cameraPosition, 1.0D);
  }

  private static void drawPortalShaderFrameGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, double openScale) {
    PortalBasis basis = PortalGeometry.basis(source);
    PortalSpan span = scaledSpan(PortalGeometry.visualSpan(source, basis), SHADER_FRAME_PLANE_SCALE * openScale);
    Vec3 planeCenter = PortalGeometry.planeCenter(source);
    int colour = source.colour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;
    shaderVertex(vertices, planePoint(planeCenter, basis, span.minRight(), span.minUp()).subtract(cameraPosition), span.u(span.minRight()), span.v(span.minUp()), basis.normal(), red, green, blue);
    shaderVertex(vertices, planePoint(planeCenter, basis, span.maxRight(), span.minUp()).subtract(cameraPosition), span.u(span.maxRight()), span.v(span.minUp()), basis.normal(), red, green, blue);
    shaderVertex(vertices, planePoint(planeCenter, basis, span.maxRight(), span.maxUp()).subtract(cameraPosition), span.u(span.maxRight()), span.v(span.maxUp()), basis.normal(), red, green, blue);
    shaderVertex(vertices, planePoint(planeCenter, basis, span.minRight(), span.maxUp()).subtract(cameraPosition), span.u(span.minRight()), span.v(span.maxUp()), basis.normal(), red, green, blue);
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

  private static int drawProjectedPortalGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, int red, int green, int blue, int alpha) {
    return drawProjectedPortalGeometry(vertices, source, cameraPosition, modelViewMatrix, projectionMatrix, red, green, blue, alpha, 1.0D);
  }

  private static int drawProjectedPortalGeometry(BufferBuilder vertices, PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, int red, int green, int blue, int alpha, double openScale) {
    PortalBasis basis = PortalGeometry.basis(source);
    PortalSpan span = scaledSpan(PortalGeometry.visualSpan(source, basis), openScale);
    Vec3 planeCenter = PortalGeometry.planeCenter(source);
    Vector4f p1 = projectToNdc(planePoint(planeCenter, basis, span.minRight(), span.minUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    Vector4f p2 = projectToNdc(planePoint(planeCenter, basis, span.maxRight(), span.minUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    Vector4f p3 = projectToNdc(planePoint(planeCenter, basis, span.maxRight(), span.maxUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    Vector4f p4 = projectToNdc(planePoint(planeCenter, basis, span.minRight(), span.maxUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    if (!isProjectedPointUsable(p1) || !isProjectedPointUsable(p2) || !isProjectedPointUsable(p3) || !isProjectedPointUsable(p4)) {
      return 0;
    }

    quad(vertices, new Vec3(p1.x(), p1.y(), 0.0D), new Vec3(p2.x(), p2.y(), 0.0D), new Vec3(p3.x(), p3.y(), 0.0D),
        new Vec3(p4.x(), p4.y(), 0.0D), red, green, blue, alpha);
    return 1;
  }

  private static int drawProjectedPortalGeometry(float[] vertices, PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix) {
    return drawProjectedPortalGeometry(vertices, source, cameraPosition, modelViewMatrix, projectionMatrix, 1.0D);
  }

  private static int drawProjectedPortalGeometry(float[] vertices, PortalEndpoint source, Vec3 cameraPosition, Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix, double openScale) {
    PortalBasis basis = PortalGeometry.basis(source);
    PortalSpan span = scaledSpan(PortalGeometry.visualSpan(source, basis), openScale);
    Vec3 planeCenter = PortalGeometry.planeCenter(source);
    Vector4f[] input = new Vector4f[4];
    Vector4f[] clipped = new Vector4f[32];
    input[0] = projectToClip(planePoint(planeCenter, basis, span.minRight(), span.minUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    input[1] = projectToClip(planePoint(planeCenter, basis, span.maxRight(), span.minUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    input[2] = projectToClip(planePoint(planeCenter, basis, span.maxRight(), span.maxUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    input[3] = projectToClip(planePoint(planeCenter, basis, span.minRight(), span.maxUp()), cameraPosition, modelViewMatrix, projectionMatrix);
    int clippedCount = clipAgainstClipVolume(input, 4, clipped);
    if (clippedCount < 3) {
      return 0;
    }

    int floatCount = 0;
    for (int i = 1; i < clippedCount - 1; i++) {
      floatCount = appendProjectedClipTriangle(vertices, floatCount, clipped[0], clipped[i], clipped[i + 1]);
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
    vertex(vertices, point, u, v, red, green, blue, 255);
  }

  private static void vertex(BufferBuilder vertices, Vec3 point, float u, float v, int red, int green, int blue, int alpha) {
    vertices.addVertex((float)point.x, (float)point.y, (float)point.z)
        .setUv(u, v)
        .setColor(red, green, blue, alpha);
  }

  private static void shaderVertex(BufferBuilder vertices, Vec3 point, float u, float v, Vec3 normal, float red, float green, float blue) {
    vertices.addVertex((float)point.x, (float)point.y, (float)point.z)
        .setColor(red, green, blue, 0.0F)
        .setUv(u, v)
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(LightTexture.FULL_BRIGHT)
        .setNormal((float)normal.x, (float)normal.y, (float)normal.z);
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
    float x = Mth.clamp(point.x() / point.w(), -1.0F, 1.0F);
    float y = Mth.clamp(point.y() / point.w(), -1.0F, 1.0F);
    return appendClipVertex(vertices, offset, x, y);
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
    PortalBasis sourceBasis = PortalGeometry.basis(source);
    PortalBasis destinationBasis = PortalGeometry.basis(destination);
    Matrix4f rotation = new Matrix4f().identity();
    setColumn(rotation, 0, PortalGeometry.transformVector(new Vec3(1.0D, 0.0D, 0.0D), sourceBasis, destinationBasis));
    setColumn(rotation, 1, PortalGeometry.transformVector(new Vec3(0.0D, 1.0D, 0.0D), sourceBasis, destinationBasis));
    setColumn(rotation, 2, PortalGeometry.transformVector(new Vec3(0.0D, 0.0D, 1.0D), sourceBasis, destinationBasis));
    return rotation.invert();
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

  private static Vector4f interpolateClip(Vector4f from, Vector4f to, float progress) {
    return new Vector4f(
        Mth.lerp(progress, from.x(), to.x()),
        Mth.lerp(progress, from.y(), to.y()),
        Mth.lerp(progress, from.z(), to.z()),
        Mth.lerp(progress, from.w(), to.w()));
  }

  private static int clipAgainstClipVolume(Vector4f[] input, int inputCount, Vector4f[] output) {
    Vector4f[] source = new Vector4f[32];
    Vector4f[] target = new Vector4f[32];
    for (int i = 0; i < inputCount; i++) {
      source[i] = input[i];
    }

    int count = inputCount;
    for (int plane = 0; plane < 6 && count >= 3; plane++) {
      count = clipAgainstPlane(source, count, target, plane);
      Vector4f[] swap = source;
      source = target;
      target = swap;
    }
    if (count < 3) {
      return 0;
    }

    System.arraycopy(source, 0, output, 0, count);
    return count;
  }

  private static int clipAgainstPlane(Vector4f[] input, int inputCount, Vector4f[] output, int plane) {
    int outputCount = 0;
    for (int i = 0; i < inputCount; i++) {
      Vector4f current = input[i];
      Vector4f previous = input[(i + inputCount - 1) % inputCount];
      float currentDistance = clipDistance(current, plane);
      float previousDistance = clipDistance(previous, plane);
      boolean currentInside = currentDistance >= -1.0E-5F;
      boolean previousInside = previousDistance >= -1.0E-5F;

      if (currentInside != previousInside) {
        float denominator = previousDistance - currentDistance;
        if (Math.abs(denominator) > 1.0E-6F && outputCount < output.length) {
          output[outputCount++] = interpolateClip(previous, current, previousDistance / denominator);
        }
      }
      if (currentInside && outputCount < output.length) {
        output[outputCount++] = new Vector4f(current);
      }
    }
    return outputCount;
  }

  private static float clipDistance(Vector4f point, int plane) {
    return switch (plane) {
      case 0 -> point.x() + point.w();
      case 1 -> point.w() - point.x();
      case 2 -> point.y() + point.w();
      case 3 -> point.w() - point.y();
      case 4 -> point.z() + point.w();
      case 5 -> point.w() - point.z();
      default -> 1.0F;
    };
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

    Vec3 relativeCenter = PortalGeometry.planeCenter(source).subtract(cameraPosition);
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

  private static final class LevelRenderSnapshot {
    private final ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;
    private final int lastCameraSectionX;
    private final int lastCameraSectionY;
    private final int lastCameraSectionZ;
    private final double prevCamX;
    private final double prevCamY;
    private final double prevCamZ;
    private final double prevCamRotX;
    private final double prevCamRotY;
    private final Frustum cullingFrustum;
    private final Frustum capturedFrustum;
    private final boolean captureFrustum;
    private final double xTransparentOld;
    private final double yTransparentOld;
    private final double zTransparentOld;

    private LevelRenderSnapshot(LevelRendererAccessor renderer) {
      visibleSections = new ObjectArrayList<>(renderer.portalgun$getVisibleSections());
      lastCameraSectionX = renderer.portalgun$getLastCameraSectionX();
      lastCameraSectionY = renderer.portalgun$getLastCameraSectionY();
      lastCameraSectionZ = renderer.portalgun$getLastCameraSectionZ();
      prevCamX = renderer.portalgun$getPrevCamX();
      prevCamY = renderer.portalgun$getPrevCamY();
      prevCamZ = renderer.portalgun$getPrevCamZ();
      prevCamRotX = renderer.portalgun$getPrevCamRotX();
      prevCamRotY = renderer.portalgun$getPrevCamRotY();
      cullingFrustum = renderer.portalgun$getCullingFrustum();
      capturedFrustum = renderer.portalgun$getCapturedFrustum();
      captureFrustum = renderer.portalgun$getCaptureFrustum();
      xTransparentOld = renderer.portalgun$getXTransparentOld();
      yTransparentOld = renderer.portalgun$getYTransparentOld();
      zTransparentOld = renderer.portalgun$getZTransparentOld();
    }

    private static LevelRenderSnapshot capture(LevelRenderer levelRenderer) {
      return new LevelRenderSnapshot((LevelRendererAccessor)levelRenderer);
    }

    private void restore(LevelRenderer levelRenderer) {
      LevelRendererAccessor renderer = (LevelRendererAccessor)levelRenderer;
      ObjectArrayList<SectionRenderDispatcher.RenderSection> targetSections = renderer.portalgun$getVisibleSections();
      targetSections.clear();
      targetSections.addAll(visibleSections);
      renderer.portalgun$setLastCameraSectionX(lastCameraSectionX);
      renderer.portalgun$setLastCameraSectionY(lastCameraSectionY);
      renderer.portalgun$setLastCameraSectionZ(lastCameraSectionZ);
      renderer.portalgun$setPrevCamX(prevCamX);
      renderer.portalgun$setPrevCamY(prevCamY);
      renderer.portalgun$setPrevCamZ(prevCamZ);
      renderer.portalgun$setPrevCamRotX(prevCamRotX);
      renderer.portalgun$setPrevCamRotY(prevCamRotY);
      renderer.portalgun$setCullingFrustum(cullingFrustum);
      renderer.portalgun$setCapturedFrustum(capturedFrustum);
      renderer.portalgun$setCaptureFrustum(captureFrustum);
      renderer.portalgun$setXTransparentOld(xTransparentOld);
      renderer.portalgun$setYTransparentOld(yTransparentOld);
      renderer.portalgun$setZTransparentOld(zTransparentOld);
    }
  }

  private static final class PortalCameraEntity extends Marker {
    private PortalCameraEntity(Level level) {
      super(EntityType.MARKER, level);
      noPhysics = true;
    }
  }
}
