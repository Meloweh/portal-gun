package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.entity.TurretLaserSegmentEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class TurretLaserSegmentRenderer extends EntityRenderer<TurretLaserSegmentEntity> {
  private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      PortalGunMod.MOD_ID, "textures/entity/turret.png");
  private static final double LASER_HALF_WIDTH = 0.006D;

  public TurretLaserSegmentRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  protected int getBlockLightLevel(TurretLaserSegmentEntity segment, BlockPos pos) {
    return 15;
  }

  @Override
  public void render(TurretLaserSegmentEntity segment, float entityYaw, float partialTick, PoseStack poseStack,
      MultiBufferSource buffer, int packedLight) {
    Vec3 end = segment.getEndOffset();
    if (end.lengthSqr() > 1.0E-7D) {
      VertexConsumer vertices = buffer.getBuffer(RenderType.lightning());
      TurretRenderer.renderFadingBeam(vertices, poseStack.last(), Vec3.ZERO, end,
          LASER_HALF_WIDTH, 1.0F, 0.04F, 0.04F, 0.82F,
          segment.getStartDistance(), segment.getMaxDistance());
    }
    super.render(segment, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  @Override
  public ResourceLocation getTextureLocation(TurretLaserSegmentEntity segment) {
    return TEXTURE;
  }
}
