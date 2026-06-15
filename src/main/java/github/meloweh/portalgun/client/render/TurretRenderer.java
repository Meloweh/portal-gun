package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.model.TurretModel;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.entity.TurretVariant;
import github.meloweh.portalgun.server.PortalRayTrace;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class TurretRenderer extends MobRenderer<TurretEntity, TurretModel> {
  private static final double LASER_FORWARD_OFFSET = 5.1D / 16.0D;
  private static final double MODEL_EYE_HEIGHT = 13.5D / 16.0D;
  private static final double LASER_HALF_WIDTH = 0.006D;
  private static final double MUZZLE_FLASH_START_OFFSET = 0.055D;
  private static final double MUZZLE_FLASH_LENGTH = 0.168D;
  private static final double MUZZLE_FLASH_HALF_WIDTH = 0.054D;
  private static final ResourceLocation STANDARD_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      PortalGunMod.MOD_ID, "textures/entity/turret.png");
  private static final ResourceLocation DEFECTIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      PortalGunMod.MOD_ID, "textures/entity/turret_defective.png");

  public TurretRenderer(EntityRendererProvider.Context context) {
    super(context, new TurretModel(context.bakeLayer(TurretModel.LAYER)), 0.25F);
    addLayer(new TurretEyeLayer(this));
  }

  @Override
  public void render(TurretEntity turret, float entityYaw, float partialTick, PoseStack poseStack,
      MultiBufferSource buffer, int packedLight) {
    super.render(turret, entityYaw, partialTick, poseStack, buffer, packedLight);
    Vec3 renderPosition = turret.getPosition(partialTick);
    renderMuzzleFlash(turret, partialTick, poseStack, buffer, renderPosition);
    if (!PortalGunConfig.RENDER_TURRET_LASER.get() || !turret.isLaserActive()) {
      return;
    }

    Vec3 bodyForward = Vec3.directionFromRotation(0.0F, turret.getBaseYaw());
    Vec3 start = renderPosition.add(0.0D, MODEL_EYE_HEIGHT, 0.0D)
        .add(bodyForward.scale(LASER_FORWARD_OFFSET));
    Vec3 direction = turret.getViewVector(partialTick);
    PortalRayTrace.Result trace = PortalRayTrace.trace(turret, start, direction,
        PortalGunConfig.TURRET_RANGE.get(), true, null);
    if (trace.segments().isEmpty()) {
      return;
    }
    PortalRayTrace.Segment first = trace.segments().getFirst();
    Vec3 localStart = start.subtract(renderPosition);
    Vec3 localEnd = first.end().subtract(renderPosition);
    renderFadingBeam(buffer.getBuffer(RenderType.lightning()), poseStack.last(),
        localStart, localEnd, LASER_HALF_WIDTH, 1.0F, 0.04F, 0.04F, 0.82F,
        0.0D, PortalGunConfig.TURRET_RANGE.get());
  }

  private static void renderMuzzleFlash(TurretEntity turret, float partialTick, PoseStack poseStack,
      MultiBufferSource buffer, Vec3 renderPosition) {
    if (!turret.hasMuzzleFlash()) {
      return;
    }
    float intensity = turret.getMuzzleFlashIntensity(partialTick);
    if (intensity <= 0.0F) {
      return;
    }
    int barrel = turret.getFiringBarrel();
    if (barrel < 0 || barrel > 3) {
      return;
    }

    Vec3 direction = turret.getViewVector(partialTick).normalize();
    Vec3 muzzle = turret.getMuzzlePosition(barrel, partialTick).subtract(renderPosition);
    Vec3 start = muzzle.add(direction.scale(MUZZLE_FLASH_START_OFFSET));
    Vec3 end = muzzle.add(direction.scale(MUZZLE_FLASH_LENGTH));
    int seed = turret.getMuzzleFlashSeed();
    float roll = ((seed & 0xFFFF) / 65535.0F) * Mth.PI * 2.0F;
    double width = MUZZLE_FLASH_HALF_WIDTH * (0.8D + ((seed >>> 16) & 3) * 0.12D);
    VertexConsumer vertices = buffer.getBuffer(RenderType.lightning());
    renderTaperedCross(vertices, poseStack.last(), start, end, width, width * 0.2D,
        1.0F, 0.86F, 0.12F, intensity, 0.0F, roll);
    renderTaperedCross(vertices, poseStack.last(), start, end, width * 0.45D, width * 0.08D,
        1.0F, 1.0F, 0.82F, intensity, 0.0F, roll + Mth.PI / 4.0F);
    renderTaperedCross(vertices, poseStack.last(), start, end, width * 0.22D, width * 0.04D,
        1.0F, 1.0F, 1.0F, 0.92F * intensity, 0.0F, roll + Mth.PI / 2.0F);
  }

  static void renderFadingBeam(VertexConsumer vertices, PoseStack.Pose pose, Vec3 start, Vec3 end,
      double halfWidth, float red, float green, float blue, float baseAlpha,
      double startDistance, double fadeDistance) {
    double length = start.distanceTo(end);
    if (length < 1.0E-5D) {
      return;
    }

    int segments = Mth.clamp((int) Math.ceil(length * 3.0D), 4, 18);
    for (int i = 0; i < segments; i++) {
      double fromScale = i / (double) segments;
      double toScale = (i + 1) / (double) segments;
      Vec3 segmentStart = start.lerp(end, fromScale);
      Vec3 segmentEnd = start.lerp(end, toScale);
      float startAlpha = baseAlpha * laserFade((startDistance + length * fromScale) / fadeDistance);
      float endAlpha = baseAlpha * laserFade((startDistance + length * toScale) / fadeDistance);
      double startWidth = halfWidth * (0.25D + 0.75D * startAlpha / baseAlpha);
      double endWidth = halfWidth * (0.25D + 0.75D * endAlpha / baseAlpha);
      renderTaperedCross(vertices, pose, segmentStart, segmentEnd, startWidth, endWidth,
          red, green, blue, startAlpha, endAlpha, 0.0F);
    }
  }

  private static float laserFade(double distanceRatio) {
    float remaining = 1.0F - Mth.clamp((float) distanceRatio, 0.0F, 1.0F);
    return remaining * remaining;
  }

  private static void renderTaperedCross(VertexConsumer vertices, PoseStack.Pose pose, Vec3 start, Vec3 end,
      double startHalfWidth, double endHalfWidth, float red, float green, float blue,
      float startAlpha, float endAlpha, float roll) {
    Vec3 direction = end.subtract(start).normalize();
    BeamBasis basis = createBasis(direction, roll);
    renderBeamQuad(vertices, pose, start, end, basis.side(), startHalfWidth, endHalfWidth,
        red, green, blue, startAlpha, endAlpha);
    renderBeamQuad(vertices, pose, start, end, basis.up(), startHalfWidth, endHalfWidth,
        red, green, blue, startAlpha, endAlpha);
  }

  private static BeamBasis createBasis(Vec3 direction, float roll) {
    Vec3 side = direction.cross(new Vec3(0.0D, 1.0D, 0.0D));
    if (side.lengthSqr() < 1.0E-7D) {
      side = direction.cross(new Vec3(1.0D, 0.0D, 0.0D));
    }
    side = side.normalize();
    Vec3 up = direction.cross(side).normalize();
    if (roll != 0.0F) {
      double cos = Mth.cos(roll);
      double sin = Mth.sin(roll);
      Vec3 rolledSide = side.scale(cos).add(up.scale(sin));
      Vec3 rolledUp = up.scale(cos).subtract(side.scale(sin));
      side = rolledSide;
      up = rolledUp;
    }
    return new BeamBasis(side, up);
  }

  private static void renderBeamQuad(VertexConsumer vertices, PoseStack.Pose pose, Vec3 start, Vec3 end,
      Vec3 offset, double startHalfWidth, double endHalfWidth, float red, float green, float blue,
      float startAlpha, float endAlpha) {
    Vec3 startOffset = offset.scale(startHalfWidth);
    Vec3 endOffset = offset.scale(endHalfWidth);
    glowVertex(vertices, pose, start.add(startOffset), red, green, blue, startAlpha);
    glowVertex(vertices, pose, end.add(endOffset), red, green, blue, endAlpha);
    glowVertex(vertices, pose, end.subtract(endOffset), red, green, blue, endAlpha);
    glowVertex(vertices, pose, start.subtract(startOffset), red, green, blue, startAlpha);
  }

  private static void glowVertex(VertexConsumer vertices, PoseStack.Pose pose, Vec3 point,
      float red, float green, float blue, float alpha) {
    vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z)
        .setColor(red, green, blue, alpha);
  }

  private record BeamBasis(Vec3 side, Vec3 up) {
  }

  @Override
  public ResourceLocation getTextureLocation(TurretEntity turret) {
    return turret.getVariant() == TurretVariant.DEFECTIVE ? DEFECTIVE_TEXTURE : STANDARD_TEXTURE;
  }
}
