package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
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
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import qouteall.imm_ptl.core.render.SecondaryFrameBuffer;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

public final class PortalFrameOverlayRenderer {
  private static final double SURFACE_EPSILON = 0.006D;
  private static final double SHADER_FRAME_PLANE_SCALE = 2.45D;
  private static final SecondaryFrameBuffer IRIS_COMPOSITE_DEPTH_SNAPSHOT = new SecondaryFrameBuffer();
  private static final SecondaryFrameBuffer OVERLAY_FINAL_DEPTH_SNAPSHOT = new SecondaryFrameBuffer();
  private static final List<SecondaryFrameBuffer> PRE_TRANSLUCENT_DEPTH_SNAPSHOTS = new ArrayList<>();
  private static final Deque<RenderPassFrames> RENDER_PASSES = new ArrayDeque<>();
  private static RenderPassFrames activeIrisCompositePass;
  private static int nextPreTranslucentDepthSnapshot;

  private PortalFrameOverlayRenderer() {}

  public static void beginFrame() {
    RENDER_PASSES.clear();
    nextPreTranslucentDepthSnapshot = 0;
  }

  public static void beginRenderPass() {
    RENDER_PASSES.push(new RenderPassFrames(acquirePreTranslucentDepthBuffer()));
  }

  public static boolean hasPendingRenderPass() {
    return !RENDER_PASSES.isEmpty();
  }

  public static void captureFrameMatrices(Matrix4f modelViewMatrix, Matrix4f projectionMatrix, Vec3 cameraPosition) {
    RenderPassFrames pass = currentRenderPass();
    pass.modelViewMatrix = new Matrix4f(modelViewMatrix);
    pass.projectionMatrix = new Matrix4f(projectionMatrix);
    pass.cameraPosition = cameraPosition;
  }

  public static void queueVisibleFrame(PortalGunPortal portal, float partialTick) {
    queuePortalShader(portal, partialTick, 0.0F);
  }

  public static void queueStandalonePortal(PortalGunPortal portal, float partialTick) {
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

  public static void capturePreTranslucentDepth() {
    RenderPassFrames pass = RENDER_PASSES.peek();
    if (pass == null) {
      return;
    }
    pass.preTranslucentDepthSnapshot = captureDepthSnapshot(pass.preTranslucentDepthBuffer, preTranslucentDepthSourceFramebuffer());
  }

  public static boolean renderQueuedOverlaysAfterIrisPortalComposite(Runnable irisPortalComposite) {
    RenderPassFrames pass = RENDER_PASSES.poll();
    if (pass == null) {
      irisPortalComposite.run();
      return false;
    }

    boolean hasRenderableOverlay = !pass.queuedFrames.isEmpty() && PortalRenderTypes.hasPortalShader();
    DepthSnapshot depthSnapshot = !hasRenderableOverlay
        ? null
        : captureDepthSnapshot(IRIS_COMPOSITE_DEPTH_SNAPSHOT);
    try {
      activeIrisCompositePass = pass;
      irisPortalComposite.run();
      activeIrisCompositePass = null;
      if (!hasRenderableOverlay) {
        pass.queuedFrames.clear();
        return false;
      }
      if (depthSnapshot != null) {
        restoreDepthSnapshot(depthSnapshot, IRIS_COMPOSITE_DEPTH_SNAPSHOT);
      }
      renderQueuedOverlays(pass, false);
      return true;
    }
    catch (Throwable throwable) {
      activeIrisCompositePass = null;
      pass.queuedFrames.clear();
      throw throwable;
    }
  }

  public static boolean restoreActivePreTranslucentDepth(int targetFramebuffer) {
    RenderPassFrames pass = activeIrisCompositePass;
    if (pass == null || pass.preTranslucentDepthSnapshot == null) {
      return false;
    }

    restoreDepthSnapshot(pass.preTranslucentDepthSnapshot, pass.preTranslucentDepthBuffer, targetFramebuffer);
    return true;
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
    boolean depthMaskWasEnabled = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
    boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
    boolean polygonOffsetWasEnabled = GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    var previousSorting = RenderSystem.getVertexSorting();
    Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
    int overlayFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    DepthSnapshot finalDepthSnapshot = null;
    if (pass.preTranslucentDepthSnapshot != null) {
      finalDepthSnapshot = captureDepthSnapshot(OVERLAY_FINAL_DEPTH_SNAPSHOT);
      if (finalDepthSnapshot != null) {
        restoreDepthSnapshot(pass.preTranslucentDepthSnapshot, pass.preTranslucentDepthBuffer, overlayFramebuffer);
      }
    }

    try {
      if (!keepPortalStencil) {
        GL11.glDisable(GL11.GL_STENCIL_TEST);
      }
      RenderSystem.enableDepthTest();
      GL11.glEnable(GL11.GL_DEPTH_TEST);
      GL11.glDepthFunc(GL11.GL_LEQUAL);
      RenderSystem.depthMask(false);
      GL11.glDepthMask(false);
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
      if (finalDepthSnapshot != null) {
        restoreDepthSnapshot(finalDepthSnapshot, OVERLAY_FINAL_DEPTH_SNAPSHOT, overlayFramebuffer);
      }
      modelViewStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
      GL11.glDepthFunc(previousDepthFunc);
      if (depthWasEnabled) {
        RenderSystem.enableDepthTest();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
      }
      else {
        RenderSystem.disableDepthTest();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
      }
      RenderSystem.depthMask(depthMaskWasEnabled);
      GL11.glDepthMask(depthMaskWasEnabled);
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

  private static DepthSnapshot captureDepthSnapshot(SecondaryFrameBuffer snapshotBuffer) {
    return captureDepthSnapshot(snapshotBuffer, GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING));
  }

  private static DepthSnapshot captureDepthSnapshot(SecondaryFrameBuffer snapshotBuffer, int sourceFramebuffer) {
    IntBuffer viewport = BufferUtils.createIntBuffer(4);
    GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
    int viewportX = viewport.get(0);
    int viewportY = viewport.get(1);
    int viewportWidth = viewport.get(2);
    int viewportHeight = viewport.get(3);
    if (viewportWidth <= 0 || viewportHeight <= 0) {
      return null;
    }

    int previousDrawFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    int previousReadFramebuffer = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    snapshotBuffer.prepare(viewportWidth, viewportHeight);
    int snapshotFramebuffer = snapshotBuffer.fb.frameBufferId;

    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, sourceFramebuffer);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, snapshotFramebuffer);
    GL30.glBlitFramebuffer(
        viewportX, viewportY, viewportX + viewportWidth, viewportY + viewportHeight,
        0, 0, viewportWidth, viewportHeight,
        GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
    int error = GL11.glGetError();

    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousReadFramebuffer);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDrawFramebuffer);

    if (error != GL11.GL_NO_ERROR) {
      return null;
    }
    return new DepthSnapshot(sourceFramebuffer, viewportX, viewportY, viewportWidth, viewportHeight);
  }

  private static void restoreDepthSnapshot(DepthSnapshot snapshot, SecondaryFrameBuffer snapshotBuffer) {
    restoreDepthSnapshot(snapshot, snapshotBuffer, snapshot.targetFramebuffer());
  }

  private static void restoreDepthSnapshot(DepthSnapshot snapshot, SecondaryFrameBuffer snapshotBuffer, int targetFramebuffer) {
    if (snapshotBuffer.fb == null) {
      return;
    }

    int previousReadFramebuffer = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    int previousDrawFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, snapshotBuffer.fb.frameBufferId);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, targetFramebuffer);
    GL30.glBlitFramebuffer(
        0, 0, snapshot.width(), snapshot.height(),
        snapshot.viewportX(), snapshot.viewportY(), snapshot.viewportX() + snapshot.width(), snapshot.viewportY() + snapshot.height(),
        GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
    int error = GL11.glGetError();

    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousReadFramebuffer);
    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDrawFramebuffer);

  }

  private static int preTranslucentDepthSourceFramebuffer() {
    RenderTarget sourceTarget = preTranslucentDepthSourceTarget();
    if (sourceTarget != null) {
      return sourceTarget.frameBufferId;
    }

    int drawFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    if (drawFramebuffer != 0) {
      return drawFramebuffer;
    }

    Minecraft minecraft = Minecraft.getInstance();
    return minecraft.getMainRenderTarget() != null ? minecraft.getMainRenderTarget().frameBufferId : drawFramebuffer;
  }

  private static RenderTarget preTranslucentDepthSourceTarget() {
    if (PortalRendering.isRendering()) {
      return null;
    }

    Minecraft minecraft = Minecraft.getInstance();
    if (Minecraft.useShaderTransparency() && minecraft.levelRenderer != null) {
      RenderTarget itemEntityTarget = minecraft.levelRenderer.getItemEntityTarget();
      if (itemEntityTarget != null) {
        return itemEntityTarget;
      }
    }
    return null;
  }

  private static SecondaryFrameBuffer acquirePreTranslucentDepthBuffer() {
    int index = nextPreTranslucentDepthSnapshot++;
    while (PRE_TRANSLUCENT_DEPTH_SNAPSHOTS.size() <= index) {
      PRE_TRANSLUCENT_DEPTH_SNAPSHOTS.add(new SecondaryFrameBuffer());
    }
    return PRE_TRANSLUCENT_DEPTH_SNAPSHOTS.get(index);
  }

  private static RenderPassFrames currentRenderPass() {
    RenderPassFrames pass = RENDER_PASSES.peek();
    if (pass == null) {
      pass = new RenderPassFrames(acquirePreTranslucentDepthBuffer());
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

  private record QueuedFrame(QueuedVertex p1, QueuedVertex p2, QueuedVertex p3, QueuedVertex p4, Vector3f normal, float red,
      float green, float blue, float innerAlpha) {}

  private record QueuedVertex(Vec3 point, float u, float v) {}

  private record DepthSnapshot(int targetFramebuffer, int viewportX, int viewportY, int width, int height) {}

  private static final class RenderPassFrames {
    private final SecondaryFrameBuffer preTranslucentDepthBuffer;
    private final List<QueuedFrame> queuedFrames = new ArrayList<>();
    private DepthSnapshot preTranslucentDepthSnapshot;
    private Matrix4f modelViewMatrix;
    private Matrix4f projectionMatrix;
    private Vec3 cameraPosition = Vec3.ZERO;

    private RenderPassFrames(SecondaryFrameBuffer preTranslucentDepthBuffer) {
      this.preTranslucentDepthBuffer = preTranslucentDepthBuffer;
    }
  }
}
