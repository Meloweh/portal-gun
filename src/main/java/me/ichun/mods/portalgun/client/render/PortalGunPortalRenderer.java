package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.ichun.mods.portalgun.entity.PortalGunPortal;
import me.ichun.mods.portalgun.server.PortalGeometry;
import me.ichun.mods.portalgun.server.PortalGeometry.PortalBasis;
import me.ichun.mods.portalgun.server.PortalGeometry.PortalSpan;
import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class PortalGunPortalRenderer extends EntityRenderer<PortalGunPortal> {
  private static final double SURFACE_EPSILON = 0.006D;

  public PortalGunPortalRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public void render(PortalGunPortal portal, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    if (!PortalPeekRenderer.renderPortalView(portal, partialTick)) {
      renderFallbackPortal(portal, poseStack, buffer);
    }
    super.render(portal, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  @Override
  public @NotNull ResourceLocation getTextureLocation(PortalGunPortal portal) {
    return PortalBlockEntityRenderer.OUTLINE_TEXTURE;
  }

  private static void renderFallbackPortal(PortalGunPortal portal, PoseStack poseStack, MultiBufferSource buffer) {
    int colour = portal.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;
    VertexConsumer open = buffer.getBuffer(RenderType.entityTranslucentEmissive(PortalBlockEntityRenderer.OPEN_TEXTURE));
    drawPortalQuad(open, poseStack.last(), portal, red, green, blue, 0.82F);
    VertexConsumer outline = buffer.getBuffer(RenderType.entityTranslucentEmissive(PortalBlockEntityRenderer.OUTLINE_TEXTURE));
    drawPortalQuad(outline, poseStack.last(), portal, red, green, blue, 1.0F);
  }

  private static void drawPortalQuad(VertexConsumer vertices, PoseStack.Pose pose, PortalGunPortal portal, float red, float green,
      float blue, float alpha) {
    PortalEndpoint endpoint = portal.asEndpoint();
    PortalBasis basis = PortalGeometry.basis(endpoint);
    PortalSpan span = PortalGeometry.visualSpan(endpoint, basis);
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

    Vec3 reverseNormal = basis.normal().scale(-1.0D);
    vertex(vertices, pose, p4, span.u(span.minRight()), span.v(span.maxUp()), reverseNormal, red, green, blue, alpha);
    vertex(vertices, pose, p3, span.u(span.maxRight()), span.v(span.maxUp()), reverseNormal, red, green, blue, alpha);
    vertex(vertices, pose, p2, span.u(span.maxRight()), span.v(span.minUp()), reverseNormal, red, green, blue, alpha);
    vertex(vertices, pose, p1, span.u(span.minRight()), span.v(span.minUp()), reverseNormal, red, green, blue, alpha);
  }

  private static Vec3 planePoint(Vec3 planeCenter, PortalBasis basis, double right, double up) {
    return planeCenter
        .add(basis.right().scale(right))
        .add(basis.up().scale(up))
        .add(basis.normal().scale(SURFACE_EPSILON));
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
