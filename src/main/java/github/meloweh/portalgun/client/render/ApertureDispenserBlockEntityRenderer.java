package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.block.ApertureDispenserBlock;
import github.meloweh.portalgun.blockentity.ApertureDispenserBlockEntity;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.entity.TurretVariant;
import github.meloweh.portalgun.item.TurretItem;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ApertureDispenserBlockEntityRenderer implements BlockEntityRenderer<ApertureDispenserBlockEntity> {
  private static final ResourceLocation POWERED_GLASS_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/side_powered_glass.png");
  private static final ResourceLocation UNPOWERED_GLASS_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/side_unpowered_glass.png");
  private static final float BLOCK_PREVIEW_SCALE = 0.99F;
  private static final double BLOCK_PREVIEW_FLOOR_CLEARANCE = 0.01D;
  private static final double BLOCK_PREVIEW_FLOOR_CENTER_Y = BLOCK_PREVIEW_SCALE * 0.5D + BLOCK_PREVIEW_FLOOR_CLEARANCE;
  private static final double BLOCK_PREVIEW_RELEASE_CENTER_Y = -0.5D;
  private static final double TURRET_PREVIEW_FLOOR_Y = 0.08D;
  private static final float GLASS_MIN = 0.002F;
  private static final float GLASS_MAX = 0.998F;
  private TurretEntity turretPreview;
  private Level turretPreviewLevel;
  private TurretVariant turretPreviewVariant;

  public ApertureDispenserBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(ApertureDispenserBlockEntity dispenser, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
      int packedOverlay) {
    ItemStack displayStack = dispenser.getDisplayStack();
    if (!displayStack.isEmpty()) {
      float progress = dispenser.getReloadProgress(partialTick);
      float releaseProgress = dispenser.getReleaseProgress(partialTick);
      if (displayStack.getItem() instanceof TurretItem turretItem) {
        renderTurretPayload(dispenser, turretItem, progress, releaseProgress, partialTick, poseStack, buffer, packedLight);
      }
      else if (displayStack.getItem() instanceof BlockItem blockItem) {
        renderBlockPayload(dispenser, blockItem.getBlock().defaultBlockState(), progress, releaseProgress, poseStack, buffer, packedLight,
            packedOverlay);
      }
    }
    renderGlass(dispenser, poseStack, buffer, packedLight);
  }

  private void renderBlockPayload(ApertureDispenserBlockEntity dispenser, BlockState payloadState, float reloadProgress, float releaseProgress,
      PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
    double y = dispenser.isReleasing()
        ? lerp(BLOCK_PREVIEW_FLOOR_CENTER_Y, BLOCK_PREVIEW_RELEASE_CENTER_Y, releaseProgress)
        : lerp(0.99D, BLOCK_PREVIEW_FLOOR_CENTER_Y, reloadProgress);
    poseStack.pushPose();
    poseStack.translate(0.5D, y, 0.5D);
    poseStack.scale(BLOCK_PREVIEW_SCALE, BLOCK_PREVIEW_SCALE, BLOCK_PREVIEW_SCALE);
    poseStack.translate(-0.5D, -0.5D, -0.5D);
    Minecraft.getInstance().getBlockRenderer().renderSingleBlock(payloadState, poseStack, buffer, packedLight, packedOverlay);
    poseStack.popPose();
  }

  private void renderTurretPayload(ApertureDispenserBlockEntity dispenser, TurretItem turretItem, float reloadProgress, float releaseProgress,
      float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    Level level = dispenser.getLevel();
    if (level == null) {
      return;
    }

    TurretVariant variant = turretItem.getVariant();
    TurretEntity turret = turretPreview(level, variant);
    float yaw = facingYaw(dispenser.getBlockState());
    turret.initializePlacedYaw(yaw);
    double y = dispenser.isReleasing()
        ? lerp(TURRET_PREVIEW_FLOOR_Y, -turret.getBbHeight(), releaseProgress)
        : lerp(1.0D, TURRET_PREVIEW_FLOOR_Y, reloadProgress);

    poseStack.pushPose();
    poseStack.translate(0.5D, y, 0.5D);
    Minecraft.getInstance().getEntityRenderDispatcher().render(turret, 0.0D, 0.0D, 0.0D, yaw, partialTick, poseStack, buffer, packedLight);
    poseStack.popPose();
  }

  private void renderGlass(ApertureDispenserBlockEntity dispenser, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    ResourceLocation texture = dispenser.getBlockState().hasProperty(ApertureDispenserBlock.POWERED)
        && dispenser.getBlockState().getValue(ApertureDispenserBlock.POWERED)
            ? POWERED_GLASS_TEXTURE
            : UNPOWERED_GLASS_TEXTURE;
    VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
    PoseStack.Pose pose = poseStack.last();

    quad(pose, consumer,
        GLASS_MAX, 0.0F, GLASS_MIN, 1.0F, 1.0F,
        GLASS_MAX, 1.0F, GLASS_MIN, 1.0F, 0.0F,
        GLASS_MIN, 1.0F, GLASS_MIN, 0.0F, 0.0F,
        GLASS_MIN, 0.0F, GLASS_MIN, 0.0F, 1.0F,
        0.0F, 0.0F, -1.0F, packedLight);
    quad(pose, consumer,
        GLASS_MIN, 0.0F, GLASS_MAX, 0.0F, 1.0F,
        GLASS_MIN, 1.0F, GLASS_MAX, 0.0F, 0.0F,
        GLASS_MAX, 1.0F, GLASS_MAX, 1.0F, 0.0F,
        GLASS_MAX, 0.0F, GLASS_MAX, 1.0F, 1.0F,
        0.0F, 0.0F, 1.0F, packedLight);
    quad(pose, consumer,
        GLASS_MIN, 0.0F, GLASS_MIN, 1.0F, 1.0F,
        GLASS_MIN, 1.0F, GLASS_MIN, 1.0F, 0.0F,
        GLASS_MIN, 1.0F, GLASS_MAX, 0.0F, 0.0F,
        GLASS_MIN, 0.0F, GLASS_MAX, 0.0F, 1.0F,
        -1.0F, 0.0F, 0.0F, packedLight);
    quad(pose, consumer,
        GLASS_MAX, 0.0F, GLASS_MAX, 1.0F, 1.0F,
        GLASS_MAX, 1.0F, GLASS_MAX, 1.0F, 0.0F,
        GLASS_MAX, 1.0F, GLASS_MIN, 0.0F, 0.0F,
        GLASS_MAX, 0.0F, GLASS_MIN, 0.0F, 1.0F,
        1.0F, 0.0F, 0.0F, packedLight);
  }

  private static void quad(PoseStack.Pose pose, VertexConsumer consumer,
      float x1, float y1, float z1, float u1, float v1,
      float x2, float y2, float z2, float u2, float v2,
      float x3, float y3, float z3, float u3, float v3,
      float x4, float y4, float z4, float u4, float v4,
      float normalX, float normalY, float normalZ, int packedLight) {
    vertex(pose, consumer, x1, y1, z1, u1, v1, normalX, normalY, normalZ, packedLight);
    vertex(pose, consumer, x2, y2, z2, u2, v2, normalX, normalY, normalZ, packedLight);
    vertex(pose, consumer, x3, y3, z3, u3, v3, normalX, normalY, normalZ, packedLight);
    vertex(pose, consumer, x4, y4, z4, u4, v4, normalX, normalY, normalZ, packedLight);
  }

  private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v,
      float normalX, float normalY, float normalZ, int packedLight) {
    consumer.addVertex(pose, x, y, z)
        .setColor(255, 255, 255, 255)
        .setUv(u, v)
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(packedLight)
        .setNormal(pose, normalX, normalY, normalZ);
  }

  private TurretEntity turretPreview(Level level, TurretVariant variant) {
    if (turretPreview == null || turretPreviewLevel != level || turretPreviewVariant != variant) {
      turretPreview = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), level);
      turretPreview.setVariant(variant);
      turretPreviewLevel = level;
      turretPreviewVariant = variant;
    }
    return turretPreview;
  }

  private static float facingYaw(BlockState state) {
    Direction facing = state.hasProperty(ApertureDispenserBlock.FACING) ? state.getValue(ApertureDispenserBlock.FACING) : Direction.NORTH;
    return facing.toYRot();
  }

  private static double lerp(double from, double to, float progress) {
    return from + (to - from) * progress;
  }
}
