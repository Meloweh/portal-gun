package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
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
import org.lwjgl.opengl.GL11;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

public final class PortalFrameOverlayRenderer {
  private static final double SURFACE_EPSILON = 0.006D;
  private static final double SHADER_FRAME_PLANE_SCALE = 2.45D;
  private static final List<QueuedFrame> QUEUED_FRAMES = new ArrayList<>();
  private static Matrix4f frameModelViewMatrix;
  private static Matrix4f frameProjectionMatrix;
  private static Vec3 frameCameraPosition = Vec3.ZERO;

  private PortalFrameOverlayRenderer() {}

  public static void beginFrame() {
    QUEUED_FRAMES.clear();
    frameModelViewMatrix = null;
    frameProjectionMatrix = null;
    frameCameraPosition = Vec3.ZERO;
  }

  public static void captureFrameMatrices(Matrix4f modelViewMatrix, Matrix4f projectionMatrix, Vec3 cameraPosition) {
    if (!PortalRendering.isRendering()) {
      frameModelViewMatrix = new Matrix4f(modelViewMatrix);
      frameProjectionMatrix = new Matrix4f(projectionMatrix);
      frameCameraPosition = cameraPosition;
    }
  }

  public static void queueVisibleFrame(PortalGunPortal portal, float partialTick) {
    if (!PortalRenderTypes.hasPortalShader() || PortalRendering.isRendering()) {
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

    QUEUED_FRAMES.add(new QueuedFrame(
        new QueuedVertex(planePoint(planeCenter, basis, span.minRight(), span.minUp()), span.u(span.minRight()), span.v(span.minUp())),
        new QueuedVertex(planePoint(planeCenter, basis, span.maxRight(), span.minUp()), span.u(span.maxRight()), span.v(span.minUp())),
        new QueuedVertex(planePoint(planeCenter, basis, span.maxRight(), span.maxUp()), span.u(span.maxRight()), span.v(span.maxUp())),
        new QueuedVertex(planePoint(planeCenter, basis, span.minRight(), span.maxUp()), span.u(span.minRight()), span.v(span.maxUp())),
        normal,
        red,
        green,
        blue));
  }

  public static void renderQueuedOverlays() {
    if (QUEUED_FRAMES.isEmpty() || !PortalRenderTypes.hasPortalShader()) {
      QUEUED_FRAMES.clear();
      return;
    }
    if (frameModelViewMatrix == null || frameProjectionMatrix == null) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.gameRenderer == null || !minecraft.gameRenderer.getMainCamera().isInitialized()) {
        QUEUED_FRAMES.clear();
        return;
      }
      frameModelViewMatrix = new Matrix4f(RenderSystem.getModelViewMatrix());
      frameProjectionMatrix = new Matrix4f(RenderSystem.getProjectionMatrix());
      frameCameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();
    }

    boolean stencilWasEnabled = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
    boolean blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    boolean cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    int previousDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    var previousSorting = RenderSystem.getVertexSorting();
    Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();

    try {
      GL11.glDisable(GL11.GL_STENCIL_TEST);
      RenderSystem.enableDepthTest();
      GL11.glDepthFunc(GL11.GL_LEQUAL);
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShader(PortalRenderTypes::portalShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

      modelViewStack.pushMatrix();
      modelViewStack.identity();
      modelViewStack.mul(frameModelViewMatrix);
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(frameProjectionMatrix, previousSorting);

      for (QueuedFrame frame : QUEUED_FRAMES) {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        shaderVertex(buffer, frame.p1(), frame.normal(), frame.red(), frame.green(), frame.blue());
        shaderVertex(buffer, frame.p2(), frame.normal(), frame.red(), frame.green(), frame.blue());
        shaderVertex(buffer, frame.p3(), frame.normal(), frame.red(), frame.green(), frame.blue());
        shaderVertex(buffer, frame.p4(), frame.normal(), frame.red(), frame.green(), frame.blue());
        MeshData mesh = buffer.build();
        if (mesh != null) {
          BufferUploader.drawWithShader(mesh);
        }
      }
    }
    finally {
      QUEUED_FRAMES.clear();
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
      if (stencilWasEnabled) {
        GL11.glEnable(GL11.GL_STENCIL_TEST);
      }
      else {
        GL11.glDisable(GL11.GL_STENCIL_TEST);
      }
    }
  }

  private static void shaderVertex(BufferBuilder vertices, QueuedVertex vertex, Vector3f normal, float red, float green, float blue) {
    Vec3 point = vertex.point().subtract(frameCameraPosition);
    vertices.addVertex((float)point.x, (float)point.y, (float)point.z)
        .setColor(red, green, blue, 0.0F)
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
      float green, float blue) {}

  private record QueuedVertex(Vec3 point, float u, float v) {}
}
