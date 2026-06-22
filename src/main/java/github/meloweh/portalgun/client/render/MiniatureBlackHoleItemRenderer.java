package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class MiniatureBlackHoleItemRenderer extends BlockEntityWithoutLevelRenderer {
  private static final int SEGMENTS = 48;

  public MiniatureBlackHoleItemRenderer() {
    super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
  }

  @Override
  public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
    Minecraft minecraft = Minecraft.getInstance();
    float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(true);
    float age = (minecraft.level == null ? 0.0F : minecraft.level.getGameTime()) + partialTick;

    poseStack.pushPose();
    applyDisplayTransform(displayContext, poseStack, age);

    VertexConsumer disc = bufferSource.getBuffer(PortalRenderTypes.blackHoleItem());
    drawShaderDisc(poseStack, disc, 0.58F, 0.0F);

    VertexConsumer glow = bufferSource.getBuffer(RenderType.lightning());
    drawAccretionRing(poseStack, glow, age * 0.045F, 0.44F, 0.026F, 1.0F, 0.58F, 0.18F, 0.30F);
    drawAccretionRing(poseStack, glow, age * -0.033F + 1.4F, 0.51F, 0.014F, 0.30F, 0.72F, 1.0F, 0.18F);
    drawPolarHalo(poseStack, glow, age);

    poseStack.popPose();
  }

  private static void applyDisplayTransform(ItemDisplayContext displayContext, PoseStack poseStack, float age) {
    poseStack.translate(0.5F, 0.5F, 0.5F);

    switch (displayContext) {
      case GUI -> {
        poseStack.mulPose(Axis.ZP.rotationDegrees(age * 0.7F));
        poseStack.scale(0.95F, 0.95F, 0.95F);
      }
      case FIRST_PERSON_LEFT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(86.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-9.0F));
        poseStack.translate(-0.08F, 0.13F, 0.04F);
        poseStack.scale(0.64F, 0.64F, 0.64F);
      }
      case FIRST_PERSON_RIGHT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(-86.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(9.0F));
        poseStack.translate(0.08F, 0.13F, 0.04F);
        poseStack.scale(0.64F, 0.64F, 0.64F);
      }
      case THIRD_PERSON_LEFT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.translate(-0.05F, 0.08F, 0.0F);
        poseStack.scale(0.44F, 0.44F, 0.44F);
      }
      case THIRD_PERSON_RIGHT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.translate(0.05F, 0.08F, 0.0F);
        poseStack.scale(0.44F, 0.44F, 0.44F);
      }
      case GROUND -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(0.50F, 0.50F, 0.50F);
      }
      case FIXED, HEAD, NONE -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(0.76F, 0.76F, 0.76F);
      }
    }
  }

  private static void drawShaderDisc(PoseStack poseStack, VertexConsumer vertices, float radius, float z) {
    PoseStack.Pose pose = poseStack.last();
    Matrix4f matrix = pose.pose();
    shaderVertex(vertices, pose, matrix, -radius, -radius, z, 0.0F, 1.0F);
    shaderVertex(vertices, pose, matrix, radius, -radius, z, 1.0F, 1.0F);
    shaderVertex(vertices, pose, matrix, radius, radius, z, 1.0F, 0.0F);
    shaderVertex(vertices, pose, matrix, -radius, radius, z, 0.0F, 0.0F);
  }

  private static void shaderVertex(VertexConsumer vertices, PoseStack.Pose pose, Matrix4f matrix, float x, float y, float z, float u, float v) {
    vertices.addVertex(matrix, x, y, z)
        .setColor(1.0F, 0.68F, 0.22F, 1.0F)
        .setUv(u, v)
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(LightTexture.FULL_BRIGHT)
        .setNormal(pose, 0.0F, 0.0F, 1.0F);
  }

  private static void drawAccretionRing(PoseStack poseStack, VertexConsumer vertices, float rotation, float radius, float halfWidth,
      float red, float green, float blue, float alpha) {
    poseStack.pushPose();
    poseStack.mulPose(Axis.ZP.rotation(rotation));
    poseStack.mulPose(Axis.XP.rotationDegrees(68.0F));
    PoseStack.Pose pose = poseStack.last();
    Matrix4f matrix = pose.pose();
    for (int i = 0; i < SEGMENTS; i++) {
      float t0 = (float)(Math.PI * 2.0D * i / SEGMENTS);
      float t1 = (float)(Math.PI * 2.0D * (i + 1) / SEGMENTS);
      float jitter0 = 1.0F + Mth.sin(t0 * 5.0F + rotation * 7.0F) * 0.045F;
      float jitter1 = 1.0F + Mth.sin(t1 * 5.0F + rotation * 7.0F) * 0.045F;
      ringVertex(vertices, matrix, t0, (radius - halfWidth) * jitter0, red, green, blue, alpha * 0.35F);
      ringVertex(vertices, matrix, t1, (radius - halfWidth) * jitter1, red, green, blue, alpha * 0.35F);
      ringVertex(vertices, matrix, t1, (radius + halfWidth) * jitter1, red, green, blue, alpha);
      ringVertex(vertices, matrix, t0, (radius + halfWidth) * jitter0, red, green, blue, alpha);
    }
    poseStack.popPose();
  }

  private static void drawPolarHalo(PoseStack poseStack, VertexConsumer vertices, float age) {
    poseStack.pushPose();
    poseStack.mulPose(Axis.YP.rotation(age * 0.025F));
    poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
    drawAccretionRing(poseStack, vertices, age * 0.018F, 0.34F, 0.008F, 0.56F, 0.80F, 1.0F, 0.13F);
    poseStack.popPose();
  }

  private static void ringVertex(VertexConsumer vertices, Matrix4f matrix, float angle, float radius,
      float red, float green, float blue, float alpha) {
    vertices.addVertex(matrix, Mth.cos(angle) * radius, Mth.sin(angle) * radius, 0.012F)
        .setColor(red, green, blue, alpha);
  }
}
