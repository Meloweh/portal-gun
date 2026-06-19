package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import github.meloweh.portalgun.entity.HighEnergyPelletEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class HighEnergyPelletRenderer extends EntityRenderer<HighEnergyPelletEntity> {
  public HighEnergyPelletRenderer(EntityRendererProvider.Context context) {
    super(context);
    shadowRadius = 0.0F;
  }

  @Override
  protected int getBlockLightLevel(HighEnergyPelletEntity pellet, BlockPos pos) {
    return 15;
  }

  @Override
  public void render(HighEnergyPelletEntity pellet, float entityYaw, float partialTick, PoseStack poseStack,
      MultiBufferSource buffer, int packedLight) {
    float age = pellet.tickCount + partialTick;
    float pulse = 1.0F + Mth.sin(age * 0.35F) * 0.08F;
    VertexConsumer vertices = buffer.getBuffer(RenderType.lightning());

    poseStack.pushPose();
    drawCore(poseStack, vertices, age, 0.155F * pulse, 0.22F, 0.78F);
    drawCore(poseStack, vertices, age * 1.37F + 0.9F, 0.115F * pulse, 0.36F, 0.52F);
    drawOrbShell(poseStack, vertices, age * 0.11F, 0.245F * pulse, 0.20F);
    drawOrbShell(poseStack, vertices, age * -0.08F + 1.2F, 0.315F * pulse, 0.12F);
    poseStack.popPose();

    super.render(pellet, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  private static void drawCore(PoseStack poseStack, VertexConsumer vertices, float age, float size, float alphaInner, float alphaOuter) {
    poseStack.pushPose();
    poseStack.mulPose(Axis.XP.rotation(age * 0.09F));
    poseStack.mulPose(Axis.YP.rotation(age * 0.13F));
    poseStack.mulPose(Axis.ZP.rotation(age * 0.07F));
    drawCube(vertices, poseStack.last().pose(), size, 0.95F, 0.78F, 1.0F, alphaOuter);
    drawCube(vertices, poseStack.last().pose(), size * 0.55F, 1.0F, 0.98F, 1.0F, alphaInner);
    poseStack.popPose();
  }

  private static void drawOrbShell(PoseStack poseStack, VertexConsumer vertices, float rotation, float radius, float alpha) {
    poseStack.pushPose();
    poseStack.mulPose(Axis.XP.rotation(rotation));
    poseStack.mulPose(Axis.YP.rotation(rotation * 1.7F));
    drawRing(vertices, poseStack.last().pose(), radius, 0.018F, 1.0F, 0.62F, 1.0F, alpha);
    poseStack.mulPose(Axis.ZP.rotationDegrees(60.0F));
    drawRing(vertices, poseStack.last().pose(), radius * 0.92F, 0.014F, 0.66F, 0.88F, 1.0F, alpha * 0.8F);
    poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
    drawRing(vertices, poseStack.last().pose(), radius * 0.84F, 0.012F, 0.86F, 0.70F, 1.0F, alpha * 0.65F);
    poseStack.popPose();
  }

  private static void drawRing(VertexConsumer vertices, Matrix4f matrix, float radius, float halfWidth,
      float red, float green, float blue, float alpha) {
    int segments = 20;
    for (int i = 0; i < segments; i++) {
      double a0 = (Math.PI * 2.0D * i) / segments;
      double a1 = (Math.PI * 2.0D * (i + 1)) / segments;
      float x0 = (float)Math.cos(a0);
      float y0 = (float)Math.sin(a0);
      float x1 = (float)Math.cos(a1);
      float y1 = (float)Math.sin(a1);
      vertex(vertices, matrix, x0 * (radius - halfWidth), y0 * (radius - halfWidth), 0.0F, red, green, blue, alpha);
      vertex(vertices, matrix, x1 * (radius - halfWidth), y1 * (radius - halfWidth), 0.0F, red, green, blue, alpha);
      vertex(vertices, matrix, x1 * (radius + halfWidth), y1 * (radius + halfWidth), 0.0F, red, green, blue, alpha);
      vertex(vertices, matrix, x0 * (radius + halfWidth), y0 * (radius + halfWidth), 0.0F, red, green, blue, alpha);
    }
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

  private static void vertex(VertexConsumer vertices, Matrix4f matrix, float x, float y, float z,
      float red, float green, float blue, float alpha) {
    vertices.addVertex(matrix, x, y, z).setColor(red, green, blue, alpha);
  }

  @Override
  public ResourceLocation getTextureLocation(HighEnergyPelletEntity pellet) {
    return TextureAtlas.LOCATION_BLOCKS;
  }
}
