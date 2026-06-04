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
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class PortalProjectileRenderer extends EntityRenderer<PortalProjectile> {
  private static final float SIZE_SCALE = 0.62F;

  public PortalProjectileRenderer(EntityRendererProvider.Context context) {
    super(context);
    shadowRadius = 0.0F;
  }

  @Override
  public void render(PortalProjectile projectile, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    poseStack.pushPose();
    Vec3 renderOffset = projectile.getRenderOffset(partialTick);
    poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);

    int colour = projectile.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;
    float age = (projectile.tickCount + partialTick) / 2.0F;
    float pulse = 1.0F + Mth.sin((projectile.tickCount + partialTick) * 0.7F) * 0.08F;

    VertexConsumer vertices = buffer.getBuffer(RenderType.lightning());
    drawShell(poseStack, vertices, age * 1.2F, age * 1.4F, age * 1.1F, 0.12F * SIZE_SCALE * pulse, red, green, blue, 0.48F);
    drawShell(poseStack, vertices, age * 0.8F, 0.7853982F + age * 0.4F, 0.7853982F + age * 0.6F, 0.10F * SIZE_SCALE * pulse, red, green, blue, 0.38F);
    drawShell(poseStack, vertices, 0.7853982F + age * 1.5F, age * 1.2F, 0.7853982F + age * 1.3F, 0.10F * SIZE_SCALE * pulse, red, green, blue, 0.38F);

    drawShell(poseStack, vertices, age * 0.7F, age * 0.5F, age * 0.6F, 0.24F * SIZE_SCALE * pulse, red, green, blue, 0.22F);
    drawShell(poseStack, vertices, 0.7853982F + age * 0.9F, age * 1.0F, 0.7853982F + age * 0.4F, 0.21F * SIZE_SCALE * pulse, red, green, blue, 0.18F);
    drawShell(poseStack, vertices, age * 0.3F, 0.7853982F + age * 0.1F, 0.7853982F + age * 0.4F, 0.21F * SIZE_SCALE * pulse, red, green, blue, 0.18F);

    poseStack.popPose();
    super.render(projectile, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  @Override
  public ResourceLocation getTextureLocation(PortalProjectile projectile) {
    return TextureAtlas.LOCATION_BLOCKS;
  }

  private static void drawShell(PoseStack poseStack, VertexConsumer vertices, float xRot, float yRot, float zRot, float size,
      float red, float green, float blue, float alpha) {
    poseStack.pushPose();
    poseStack.mulPose(Axis.XP.rotation(xRot));
    poseStack.mulPose(Axis.YP.rotation(yRot));
    poseStack.mulPose(Axis.ZP.rotation(zRot));
    drawCube(vertices, poseStack.last().pose(), size, red, green, blue, alpha);
    poseStack.popPose();
  }

  private static void drawCube(VertexConsumer vertices, Matrix4f matrix, float size, float red, float green, float blue, float alpha) {
    drawQuad(vertices, matrix, -size, -size, size, size, -size, size, size, size, size, -size, size, size, red, green, blue, alpha);
    drawQuad(vertices, matrix, size, -size, -size, -size, -size, -size, -size, size, -size, size, size, -size, red, green, blue, alpha);

    drawQuad(vertices, matrix, -size, size, size, size, size, size, size, size, -size, -size, size, -size, red, green, blue, alpha);
    drawQuad(vertices, matrix, -size, -size, -size, size, -size, -size, size, -size, size, -size, -size, size, red, green, blue, alpha);

    drawQuad(vertices, matrix, size, -size, size, size, -size, -size, size, size, -size, size, size, size, red, green, blue, alpha);
    drawQuad(vertices, matrix, -size, -size, -size, -size, -size, size, -size, size, size, -size, size, -size, red, green, blue, alpha);
  }

  private static void drawQuad(VertexConsumer vertices, Matrix4f matrix,
      float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4,
      float red, float green, float blue, float alpha) {
    vertex(vertices, matrix, x1, y1, z1, red, green, blue, alpha);
    vertex(vertices, matrix, x2, y2, z2, red, green, blue, alpha);
    vertex(vertices, matrix, x3, y3, z3, red, green, blue, alpha);
    vertex(vertices, matrix, x4, y4, z4, red, green, blue, alpha);
  }

  private static void vertex(VertexConsumer vertices, Matrix4f matrix, float x, float y, float z, float red, float green, float blue, float alpha) {
    vertices.vertex(matrix, x, y, z).color(red, green, blue, alpha).endVertex();
  }
}
