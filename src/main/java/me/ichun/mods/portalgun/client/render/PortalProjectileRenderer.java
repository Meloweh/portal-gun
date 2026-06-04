package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import me.ichun.mods.portalgun.entity.PortalProjectile;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class PortalProjectileRenderer extends EntityRenderer<PortalProjectile> {
  public PortalProjectileRenderer(EntityRendererProvider.Context context) {
    super(context);
    shadowRadius = 0.0F;
  }

  @Override
  public void render(PortalProjectile projectile, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    poseStack.pushPose();
    poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
    poseStack.mulPose(Axis.ZP.rotationDegrees((projectile.tickCount + partialTick) * 16.0F));

    int colour = projectile.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;

    Matrix4f matrix = poseStack.last().pose();
    VertexConsumer vertices = buffer.getBuffer(RenderType.lightning());
    drawDiamond(vertices, matrix, red, green, blue, 0.65F, 0.32F);
    drawDiamond(vertices, matrix, red, green, blue, 0.35F, 0.18F);

    poseStack.popPose();
    super.render(projectile, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  @Override
  public ResourceLocation getTextureLocation(PortalProjectile projectile) {
    return TextureAtlas.LOCATION_BLOCKS;
  }

  private static void drawDiamond(VertexConsumer vertices, Matrix4f matrix, float red, float green, float blue, float alpha, float size) {
    vertex(vertices, matrix, 0.0F, size, 0.0F, red, green, blue, alpha);
    vertex(vertices, matrix, size, 0.0F, 0.0F, red, green, blue, alpha);
    vertex(vertices, matrix, 0.0F, -size, 0.0F, red, green, blue, alpha);
    vertex(vertices, matrix, -size, 0.0F, 0.0F, red, green, blue, alpha);

    vertex(vertices, matrix, -size, 0.0F, 0.0F, red, green, blue, alpha);
    vertex(vertices, matrix, 0.0F, -size, 0.0F, red, green, blue, alpha);
    vertex(vertices, matrix, size, 0.0F, 0.0F, red, green, blue, alpha);
    vertex(vertices, matrix, 0.0F, size, 0.0F, red, green, blue, alpha);
  }

  private static void vertex(VertexConsumer vertices, Matrix4f matrix, float x, float y, float z, float red, float green, float blue, float alpha) {
    vertices.vertex(matrix, x, y, z).color(red, green, blue, alpha).endVertex();
  }
}
