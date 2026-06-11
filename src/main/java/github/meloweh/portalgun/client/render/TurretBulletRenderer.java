package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.entity.TurretBulletEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class TurretBulletRenderer extends EntityRenderer<TurretBulletEntity> {
  private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      PortalGunMod.MOD_ID, "textures/entity/turret_bullet.png");
  private static final float TAIL_X = -1.35F;
  private static final float CORE_X = -0.12F;
  private static final float NOSE_X = 0.34F;
  private static final float OUTER_WIDTH = 0.085F;
  private static final float INNER_WIDTH = 0.032F;

  public TurretBulletRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  protected int getBlockLightLevel(TurretBulletEntity bullet, BlockPos pos) {
    return 15;
  }

  @Override
  public void render(TurretBulletEntity bullet, float entityYaw, float partialTick, PoseStack poseStack,
      MultiBufferSource buffer, int packedLight) {
    poseStack.pushPose();
    float yaw = Mth.rotLerp(partialTick, bullet.yRotO, bullet.getYRot());
    float pitch = Mth.lerp(partialTick, bullet.xRotO, bullet.getXRot());
    poseStack.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
    poseStack.mulPose(Axis.ZP.rotationDegrees(pitch));
    poseStack.mulPose(Axis.XP.rotationDegrees((bullet.getId() * 37) % 180));

    VertexConsumer vertices = buffer.getBuffer(RenderType.lightning());
    renderTracerPlane(poseStack.last(), vertices, OUTER_WIDTH, 1.0F, 0.64F, 0.02F, 0.72F);
    renderTracerPlane(poseStack.last(), vertices, INNER_WIDTH, 1.0F, 0.98F, 0.72F, 0.92F);
    poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
    renderTracerPlane(poseStack.last(), vertices, OUTER_WIDTH, 1.0F, 0.64F, 0.02F, 0.72F);
    renderTracerPlane(poseStack.last(), vertices, INNER_WIDTH, 1.0F, 0.98F, 0.72F, 0.92F);
    poseStack.popPose();
    super.render(bullet, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  private static void renderTracerPlane(PoseStack.Pose pose, VertexConsumer vertices,
      float width, float red, float green, float blue, float alpha) {
    renderTaperedQuad(pose, vertices, TAIL_X, width * 0.08F, 0.0F,
        CORE_X, width, alpha, red, green, blue);
    renderTaperedQuad(pose, vertices, CORE_X, width, alpha,
        NOSE_X, width * 0.28F, alpha * 0.55F, red, green, blue);
  }

  private static void renderTaperedQuad(PoseStack.Pose pose, VertexConsumer vertices,
      float fromX, float fromHalfWidth, float fromAlpha, float toX, float toHalfWidth, float toAlpha,
      float red, float green, float blue) {
    vertex(vertices, pose, fromX, -fromHalfWidth, 0.0F, red, green, blue, fromAlpha);
    vertex(vertices, pose, toX, -toHalfWidth, 0.0F, red, green, blue, toAlpha);
    vertex(vertices, pose, toX, toHalfWidth, 0.0F, red, green, blue, toAlpha);
    vertex(vertices, pose, fromX, fromHalfWidth, 0.0F, red, green, blue, fromAlpha);
  }

  private static void vertex(VertexConsumer vertices, PoseStack.Pose pose,
      float x, float y, float z, float red, float green, float blue, float alpha) {
    vertices.addVertex(pose, x, y, z)
        .setColor(red, green, blue, alpha);
  }

  @Override
  public ResourceLocation getTextureLocation(TurretBulletEntity bullet) {
    return TEXTURE;
  }
}
