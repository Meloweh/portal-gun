package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalGeometry.PortalBasis;
import github.meloweh.portalgun.server.PortalGeometry.PortalSpan;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import qouteall.imm_ptl.core.compat.iris_compatibility.IrisInterface;
import qouteall.imm_ptl.core.render.SecondaryFrameBuffer;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;
import qouteall.imm_ptl.core.render.context_management.RenderStates;

public final class PortalFrameOverlayRenderer {
  private static final double SURFACE_EPSILON = 0.006D;
  private static final double SHADER_FRAME_PLANE_SCALE = 2.45D;
  private static final int DEBUG_DEPTH_REPORT_LIMIT = 360;
  private static final int DEBUG_DEPTH_SAMPLE_LIMIT = 6;
  private static final DebugSamplePoint[] DEBUG_DEPTH_SAMPLE_POINTS = {
      new DebugSamplePoint("center", 0.50F, 0.50F),
      new DebugSamplePoint("ringUp", 0.50F, 0.30F),
      new DebugSamplePoint("ringDown", 0.50F, 0.70F),
      new DebugSamplePoint("ringLeft", 0.30F, 0.50F),
      new DebugSamplePoint("ringRight", 0.70F, 0.50F)
  };
  private static final SecondaryFrameBuffer IRIS_DEPTH_SNAPSHOT = new SecondaryFrameBuffer();
  private static final Deque<RenderPassFrames> RENDER_PASSES = new ArrayDeque<>();
  private static int debugDepthReports = 0;

  private PortalFrameOverlayRenderer() {}

  public static void beginFrame() {
    RENDER_PASSES.clear();
  }

  public static void beginRenderPass() {
    RENDER_PASSES.push(new RenderPassFrames());
  }

  public static void captureFrameMatrices(Matrix4f modelViewMatrix, Matrix4f projectionMatrix, Vec3 cameraPosition) {
    RenderPassFrames pass = currentRenderPass();
    pass.modelViewMatrix = new Matrix4f(modelViewMatrix);
    pass.projectionMatrix = new Matrix4f(projectionMatrix);
    pass.cameraPosition = cameraPosition;
  }

  public static void queueVisibleFrame(PortalGunPortal portal, float partialTick) {
    if (!PortalFrameVisibility.canRenderFrame(portal.getPortalKey())) {
      return;
    }
    queuePortalShader(portal, partialTick, 0.0F);
  }

  public static void queueStandalonePortal(PortalGunPortal portal, float partialTick) {
    if (!PortalFrameVisibility.canRenderFrame(portal.getPortalKey())) {
      return;
    }
    queuePortalShader(portal, partialTick, 1.0F);
  }

  private static void queuePortalShader(PortalGunPortal portal, float partialTick, float innerAlpha) {
    if (!PortalRenderTypes.hasPortalShader()) {
      return;
    }

    PortalEndpoint endpoint = portal.asEndpoint();
    PortalBasis basis = PortalGeometry.basis(endpoint);
    PortalSpan span = scaledSpan(PortalGeometry.visualSpan(endpoint, basis), SHADER_FRAME_PLANE_SCALE * portal.getOpenScale(partialTick));
    Vec3 planeCenter = PortalGeometry.planeCenter(endpoint);
    int colour = portal.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;
    Vector3f normal = new Vector3f((float)basis.normal().x, (float)basis.normal().y, (float)basis.normal().z);

    currentRenderPass().queuedFrames.add(new QueuedFrame(
        new QueuedVertex(planePoint(planeCenter, basis, span.minRight(), span.minUp()), span.u(span.minRight()), span.v(span.minUp())),
        new QueuedVertex(planePoint(planeCenter, basis, span.maxRight(), span.minUp()), span.u(span.maxRight()), span.v(span.minUp())),
        new QueuedVertex(planePoint(planeCenter, basis, span.maxRight(), span.maxUp()), span.u(span.maxRight()), span.v(span.maxUp())),
        new QueuedVertex(planePoint(planeCenter, basis, span.minRight(), span.maxUp()), span.u(span.minRight()), span.v(span.maxUp())),
        normal,
        red,
        green,
        blue,
        innerAlpha));
  }

  public static void renderQueuedOverlays() {
    renderQueuedOverlays(PortalRendering.isRendering());
  }

  public static void renderQueuedOverlaysWithoutPortalStencil() {
    renderQueuedOverlays(false);
  }

  public static void renderQueuedOverlaysAfterIrisPortalComposite(Runnable irisPortalComposite) {
    RenderPassFrames pass = RENDER_PASSES.poll();
    if (pass == null) {
      irisPortalComposite.run();
      return;
    }

    if (pass.queuedFrames.isEmpty() || !PortalRenderTypes.hasPortalShader()) {
      pass.queuedFrames.clear();
      irisPortalComposite.run();
      return;
    }

    DepthSnapshot depthSnapshot = captureDepthSnapshot();
    try {
      irisPortalComposite.run();
      if (depthSnapshot != null) {
        restoreDepthSnapshot(depthSnapshot);
      }
      renderQueuedOverlays(pass, false);
    }
    catch (Throwable throwable) {
      pass.queuedFrames.clear();
      throw throwable;
    }
  }

  private static void renderQueuedOverlays(boolean keepPortalStencil) {
    RenderPassFrames pass = RENDER_PASSES.poll();
    if (pass == null) {
      return;
    }

    renderQueuedOverlays(pass, keepPortalStencil);
  }

  private static void renderQueuedOverlays(RenderPassFrames pass, boolean keepPortalStencil) {
    if (pass.queuedFrames.isEmpty() || !PortalRenderTypes.hasPortalShader()) {
      pass.queuedFrames.clear();
      return;
    }
    if (pass.modelViewMatrix == null || pass.projectionMatrix == null) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.gameRenderer == null || !minecraft.gameRenderer.getMainCamera().isInitialized()) {
        pass.queuedFrames.clear();
        return;
      }
      pass.modelViewMatrix = new Matrix4f(RenderSystem.getModelViewMatrix());
      pass.projectionMatrix = new Matrix4f(RenderSystem.getProjectionMatrix());
      pass.cameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();
    }

    boolean stencilWasEnabled = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
    boolean polygonOffsetWasEnabled = GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    var previousSorting = RenderSystem.getVertexSorting();
    Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();

    try {
      if (!keepPortalStencil) {
        GL11.glDisable(GL11.GL_STENCIL_TEST);
      }
      RenderSystem.enableDepthTest();
      GL11.glDepthFunc(GL11.GL_LEQUAL);
      RenderSystem.depthMask(false);
      RenderSystem.colorMask(true, true, true, true);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      GL11.glDisable(GL11.GL_SCISSOR_TEST);
      GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
      RenderSystem.setShader(PortalRenderTypes::portalShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

      modelViewStack.pushMatrix();
      modelViewStack.identity();
      modelViewStack.mul(pass.modelViewMatrix);
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(pass.projectionMatrix, previousSorting);

      debugDepthState(pass, keepPortalStencil);

      for (QueuedFrame frame : pass.queuedFrames) {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        shaderVertex(buffer, frame.p1(), frame.normal(), frame.red(), frame.green(), frame.blue(), frame.innerAlpha(), pass.cameraPosition);
        shaderVertex(buffer, frame.p2(), frame.normal(), frame.red(), frame.green(), frame.blue(), frame.innerAlpha(), pass.cameraPosition);
        shaderVertex(buffer, frame.p3(), frame.normal(), frame.red(), frame.green(), frame.blue(), frame.innerAlpha(), pass.cameraPosition);
        shaderVertex(buffer, frame.p4(), frame.normal(), frame.red(), frame.green(), frame.blue(), frame.innerAlpha(), pass.cameraPosition);
        MeshData mesh = buffer.build();
        if (mesh != null) {
          BufferUploader.drawWithShader(mesh);
        }
      }
    }
    finally {
      pass.queuedFrames.clear();
      modelViewStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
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
      if (scissorWasEnabled) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
      }
      else {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
      }
      if (polygonOffsetWasEnabled) {
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
      }
      else {
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
      }
      if (stencilWasEnabled) {
        GL11.glEnable(GL11.GL_STENCIL_TEST);
      }
      else {
        GL11.glDisable(GL11.GL_STENCIL_TEST);
      }
    }
  }

  private static DepthSnapshot captureDepthSnapshot() {
    IntBuffer viewport = BufferUtils.createIntBuffer(4);
    GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
    int viewportX = viewport.get(0);
    int viewportY = viewport.get(1);
    int viewportWidth = viewport.get(2);
    int viewportHeight = viewport.get(3);
    if (viewportWidth <= 0 || viewportHeight <= 0) {
      return null;
    }

    int sourceDrawFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    int previousReadFramebuffer = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    IRIS_DEPTH_SNAPSHOT.prepare(viewportWidth, viewportHeight);
    int snapshotFramebuffer = IRIS_DEPTH_SNAPSHOT.fb.frameBufferId;

    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, sourceDrawFramebuffer);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, snapshotFramebuffer);
    GL30.glBlitFramebuffer(
        viewportX, viewportY, viewportX + viewportWidth, viewportY + viewportHeight,
        0, 0, viewportWidth, viewportHeight,
        GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
    int error = GL11.glGetError();

    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousReadFramebuffer);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, sourceDrawFramebuffer);

    if (error != GL11.GL_NO_ERROR) {
      if (debugShaderDepthEnabled()) {
        PortalGunMod.LOGGER.warn("[PortalShaderDepth] depth snapshot blit failed error={}", glEnumName(error));
      }
      return null;
    }
    return new DepthSnapshot(sourceDrawFramebuffer, viewportX, viewportY, viewportWidth, viewportHeight);
  }

  private static void restoreDepthSnapshot(DepthSnapshot snapshot) {
    if (IRIS_DEPTH_SNAPSHOT.fb == null) {
      return;
    }

    int previousReadFramebuffer = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, IRIS_DEPTH_SNAPSHOT.fb.frameBufferId);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, snapshot.targetFramebuffer());
    GL30.glBlitFramebuffer(
        0, 0, snapshot.width(), snapshot.height(),
        snapshot.viewportX(), snapshot.viewportY(), snapshot.viewportX() + snapshot.width(), snapshot.viewportY() + snapshot.height(),
        GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
    int error = GL11.glGetError();

    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousReadFramebuffer);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, snapshot.targetFramebuffer());

    if (error != GL11.GL_NO_ERROR && debugShaderDepthEnabled()) {
      PortalGunMod.LOGGER.warn("[PortalShaderDepth] depth restore blit failed error={}", glEnumName(error));
    }
  }

  private static RenderPassFrames currentRenderPass() {
    RenderPassFrames pass = RENDER_PASSES.peek();
    if (pass == null) {
      pass = new RenderPassFrames();
      RENDER_PASSES.push(pass);
    }
    return pass;
  }

  private static void shaderVertex(BufferBuilder vertices, QueuedVertex vertex, Vector3f normal, float red, float green, float blue,
      float alpha, Vec3 cameraPosition) {
    Vec3 point = vertex.point().subtract(cameraPosition);
    vertices.addVertex((float)point.x, (float)point.y, (float)point.z)
        .setColor(red, green, blue, alpha)
        .setUv(vertex.u(), vertex.v())
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(LightTexture.FULL_BRIGHT)
        .setNormal(normal.x(), normal.y(), normal.z());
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

  private static void debugDepthState(RenderPassFrames pass, boolean keepPortalStencil) {
    if (!debugShaderDepthEnabled() || debugDepthReports >= DEBUG_DEPTH_REPORT_LIMIT) {
      return;
    }

    int drawFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    int readFramebuffer = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    int framebufferStatus = GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER);
    IntBuffer viewport = BufferUtils.createIntBuffer(4);
    GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
    int viewportX = viewport.get(0);
    int viewportY = viewport.get(1);
    int viewportWidth = viewport.get(2);
    int viewportHeight = viewport.get(3);

    PortalGunMod.LOGGER.info(
        "[PortalShaderDepth] pass frame={} queued={} irisShaders={} shaderpack={} portalLayer={} keepStencil={} drawFb={} readFb={} fbStatus={} depthAttachment={} viewport={},{},{},{} depthTest={} depthFunc={} depthMask={} stencilTest={} blend={} cull={} scissor={} polygonOffset={}",
        RenderStates.frameIndex,
        pass.queuedFrames.size(),
        IrisInterface.invoker.isShaders(),
        IrisInterface.invoker.getShaderpackName(),
        PortalRendering.getPortalLayer(),
        keepPortalStencil,
        drawFramebuffer,
        readFramebuffer,
        glEnumName(framebufferStatus),
        framebufferAttachment(GL30.GL_DEPTH_ATTACHMENT),
        viewportX,
        viewportY,
        viewportWidth,
        viewportHeight,
        GL11.glIsEnabled(GL11.GL_DEPTH_TEST),
        glEnumName(GL11.glGetInteger(GL11.GL_DEPTH_FUNC)),
        GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK),
        GL11.glIsEnabled(GL11.GL_STENCIL_TEST),
        GL11.glIsEnabled(GL11.GL_BLEND),
        GL11.glIsEnabled(GL11.GL_CULL_FACE),
        GL11.glIsEnabled(GL11.GL_SCISSOR_TEST),
        GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL));
    debugDepthReports++;

    if (viewportWidth <= 0 || viewportHeight <= 0 || debugDepthReports >= DEBUG_DEPTH_REPORT_LIMIT) {
      return;
    }

    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, drawFramebuffer);
    try {
      int sampleCount = Math.min(DEBUG_DEPTH_SAMPLE_LIMIT, pass.queuedFrames.size());
      for (int i = 0; i < sampleCount && debugDepthReports < DEBUG_DEPTH_REPORT_LIMIT; i++) {
        QueuedFrame frame = pass.queuedFrames.get(i);
        for (DebugSamplePoint point : DEBUG_DEPTH_SAMPLE_POINTS) {
          if (debugDepthReports >= DEBUG_DEPTH_REPORT_LIMIT) {
            break;
          }
          DebugDepthSample sample = sampleFrameDepth(frame, pass, point, viewportX, viewportY, viewportWidth, viewportHeight);
          PortalGunMod.LOGGER.info(
              "[PortalShaderDepth] sample frame={} index={} kind={} label={} uv={},{} normal={} world={} projected={} pixel={},{} expectedDepth={} sampledDepth={} wouldPassLEqual={}",
              RenderStates.frameIndex,
              i,
              frame.innerAlpha() >= 0.5F ? "single" : "frame",
              point.label(),
              formatUnit(point.u()),
              formatUnit(point.v()),
              formatVector(frame.normal()),
              formatVec(sample.worldPosition()),
              sample.projected(),
              sample.pixelX(),
              sample.pixelY(),
              formatDepth(sample.expectedDepth()),
              formatDepth(sample.sampledDepth()),
              sample.projected() && sample.sampledDepth() + 1.0E-5F >= sample.expectedDepth());
          debugDepthReports++;
        }
      }
    }
    finally {
      GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readFramebuffer);
    }
  }

  private static DebugDepthSample sampleFrameDepth(QueuedFrame frame, RenderPassFrames pass, DebugSamplePoint samplePoint,
      int viewportX, int viewportY, int viewportWidth, int viewportHeight) {
    Vec3 bottom = lerp(frame.p1().point(), frame.p2().point(), samplePoint.u());
    Vec3 top = lerp(frame.p4().point(), frame.p3().point(), samplePoint.u());
    Vec3 worldPosition = lerp(bottom, top, samplePoint.v());
    Vector4f clip = new Vector4f(
        (float)(worldPosition.x - pass.cameraPosition.x),
        (float)(worldPosition.y - pass.cameraPosition.y),
        (float)(worldPosition.z - pass.cameraPosition.z),
        1.0F);
    pass.modelViewMatrix.transform(clip);
    pass.projectionMatrix.transform(clip);
    if (Math.abs(clip.w()) < 1.0E-6F) {
      return new DebugDepthSample(worldPosition, false, -1, -1, Float.NaN, Float.NaN);
    }

    float ndcX = clip.x() / clip.w();
    float ndcY = clip.y() / clip.w();
    float ndcZ = clip.z() / clip.w();
    if (ndcX < -1.0F || ndcX > 1.0F || ndcY < -1.0F || ndcY > 1.0F || ndcZ < -1.0F || ndcZ > 1.0F) {
      return new DebugDepthSample(worldPosition, false, -1, -1, ndcZ * 0.5F + 0.5F, Float.NaN);
    }

    int pixelX = clamp(viewportX + Math.round((ndcX * 0.5F + 0.5F) * (viewportWidth - 1)), viewportX, viewportX + viewportWidth - 1);
    int pixelY = clamp(viewportY + Math.round((ndcY * 0.5F + 0.5F) * (viewportHeight - 1)), viewportY, viewportY + viewportHeight - 1);
    float expectedDepth = ndcZ * 0.5F + 0.5F;
    return new DebugDepthSample(worldPosition, true, pixelX, pixelY, expectedDepth, readDepth(pixelX, pixelY));
  }

  private static Vec3 lerp(Vec3 from, Vec3 to, float amount) {
    return from.add(to.subtract(from).scale(amount));
  }

  private static float readDepth(int pixelX, int pixelY) {
    FloatBuffer depth = BufferUtils.createFloatBuffer(1);
    GL11.glReadPixels(pixelX, pixelY, 1, 1, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, depth);
    return depth.get(0);
  }

  private static String framebufferAttachment(int attachment) {
    int drawFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    if (drawFramebuffer == 0) {
      return "default";
    }
    int type = GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER, attachment,
        GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE);
    if (type == GL11.GL_NONE) {
      return "none";
    }
    int name = GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER, attachment,
        GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_NAME);
    return glEnumName(type) + "#" + name;
  }

  private static boolean debugShaderDepthEnabled() {
    try {
      return PortalGunConfig.DEBUG_PORTAL_SHADER_DEPTH.get();
    }
    catch (IllegalStateException ignored) {
      return false;
    }
  }

  private static String glEnumName(int value) {
    return switch (value) {
      case GL11.GL_NEVER -> "GL_NEVER";
      case GL11.GL_LESS -> "GL_LESS";
      case GL11.GL_EQUAL -> "GL_EQUAL";
      case GL11.GL_LEQUAL -> "GL_LEQUAL";
      case GL11.GL_GREATER -> "GL_GREATER";
      case GL11.GL_NOTEQUAL -> "GL_NOTEQUAL";
      case GL11.GL_GEQUAL -> "GL_GEQUAL";
      case GL11.GL_ALWAYS -> "GL_ALWAYS";
      case GL11.GL_NONE -> "GL_NONE";
      case GL11.GL_TEXTURE -> "GL_TEXTURE";
      case GL11.GL_INVALID_ENUM -> "GL_INVALID_ENUM";
      case GL11.GL_INVALID_VALUE -> "GL_INVALID_VALUE";
      case GL11.GL_INVALID_OPERATION -> "GL_INVALID_OPERATION";
      case GL11.GL_OUT_OF_MEMORY -> "GL_OUT_OF_MEMORY";
      case GL30.GL_RENDERBUFFER -> "GL_RENDERBUFFER";
      case GL30.GL_FRAMEBUFFER_COMPLETE -> "GL_FRAMEBUFFER_COMPLETE";
      case GL30.GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT -> "GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT";
      case GL30.GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT -> "GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT";
      case GL30.GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER -> "GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER";
      case GL30.GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER -> "GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER";
      case GL30.GL_FRAMEBUFFER_UNSUPPORTED -> "GL_FRAMEBUFFER_UNSUPPORTED";
      default -> "0x" + Integer.toHexString(value);
    };
  }

  private static String formatVec(Vec3 vec) {
    return String.format(java.util.Locale.ROOT, "%.3f,%.3f,%.3f", vec.x, vec.y, vec.z);
  }

  private static String formatVector(Vector3f vector) {
    return String.format(java.util.Locale.ROOT, "%.3f,%.3f,%.3f", vector.x(), vector.y(), vector.z());
  }

  private static String formatDepth(float depth) {
    return Float.isNaN(depth) ? "NaN" : String.format(java.util.Locale.ROOT, "%.6f", depth);
  }

  private static String formatUnit(float value) {
    return String.format(java.util.Locale.ROOT, "%.2f", value);
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }

  private record QueuedFrame(QueuedVertex p1, QueuedVertex p2, QueuedVertex p3, QueuedVertex p4, Vector3f normal, float red,
      float green, float blue, float innerAlpha) {}

  private record QueuedVertex(Vec3 point, float u, float v) {}

  private record DebugSamplePoint(String label, float u, float v) {}

  private record DebugDepthSample(Vec3 worldPosition, boolean projected, int pixelX, int pixelY, float expectedDepth,
      float sampledDepth) {}

  private record DepthSnapshot(int targetFramebuffer, int viewportX, int viewportY, int width, int height) {}

  private static final class RenderPassFrames {
    private final List<QueuedFrame> queuedFrames = new ArrayList<>();
    private Matrix4f modelViewMatrix;
    private Matrix4f projectionMatrix;
    private Vec3 cameraPosition = Vec3.ZERO;
  }
}
