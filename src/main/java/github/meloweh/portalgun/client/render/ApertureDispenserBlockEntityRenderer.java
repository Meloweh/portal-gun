package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
  private static final ResourceLocation HATCH_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/hatch_closed.png");
  private static final ResourceLocation FLOOR_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/floor_frame.png");
  private static final float BLOCK_PREVIEW_SCALE = 0.99F;
  private static final double BLOCK_PREVIEW_FLOOR_CLEARANCE = 0.01D;
  private static final double BLOCK_PREVIEW_FLOOR_CENTER_Y = BLOCK_PREVIEW_SCALE * 0.5D + BLOCK_PREVIEW_FLOOR_CLEARANCE;
  private static final double BLOCK_PREVIEW_RELEASE_CENTER_Y = -0.5D;
  private static final double TURRET_PREVIEW_FLOOR_Y = 0.08D;
  private static final float PIXEL = 1.0F / 16.0F;
  private static final float GLASS_Y_MIN = 3.0F * PIXEL;
  private static final float GLASS_Y_MAX = 12.0F * PIXEL;
  private static final float GLASS_V_TOP = 4.0F * PIXEL;
  private static final float GLASS_V_BOTTOM = 13.0F * PIXEL;
  private static final float HATCH_THICKNESS = PIXEL;
  private static final float HATCH_MIN = PIXEL;
  private static final float HATCH_MAX = 1.0F - PIXEL;
  private static final float HATCH_CENTER = 0.5F;
  private static final float HATCH_TOOTH_TRAVEL = 7.0F * PIXEL;
  private TurretEntity turretPreview;
  private Level turretPreviewLevel;
  private TurretVariant turretPreviewVariant;

  public ApertureDispenserBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(ApertureDispenserBlockEntity dispenser, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
      int packedOverlay) {
    ItemStack displayStack = dispenser.getDisplayStack();
    renderFloor(dispenser, poseStack, buffer, packedLight);
    if (!displayStack.isEmpty()) {
      float progress = dispenser.getReloadProgress(partialTick);
      float releaseProgress = dispenser.getReleaseProgress(partialTick);
      if (displayStack.getItem() instanceof TurretItem turretItem) {
        renderTurretPayload(dispenser, turretItem, progress, releaseProgress, partialTick, poseStack, buffer, packedLight);
      }
      else if (displayStack.getItem() instanceof BlockItem blockItem) {
        BlockState payloadState = ApertureDispenserBlockEntity.orientPayloadBlockState(blockItem.getBlock().defaultBlockState(),
            dispenser.getReleaseFacing());
        renderBlockPayload(dispenser, payloadState, progress, releaseProgress, poseStack, buffer, packedLight, packedOverlay);
      }
    }
    renderHatch(dispenser, partialTick, poseStack, buffer, packedLight);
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

  private void renderHatch(ApertureDispenserBlockEntity dispenser, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
      int packedLight) {
    float progress = smoothStep(dispenser.getHatchOpenProgress(partialTick));
    float travel = HATCH_TOOTH_TRAVEL * progress;
    VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(HATCH_TEXTURE));

    poseStack.pushPose();
    applyModelRotation(dispenser, poseStack);
    PoseStack.Pose pose = poseStack.last();
    renderHatchTooth(pose, consumer, HATCH_MIN - travel, HATCH_CENTER - travel, HATCH_MIN - travel, HATCH_CENTER - travel,
        HATCH_MIN, HATCH_CENTER, HATCH_MIN, HATCH_CENTER, packedLight);
    renderHatchTooth(pose, consumer, HATCH_CENTER + travel, HATCH_MAX + travel, HATCH_MIN - travel, HATCH_CENTER - travel,
        HATCH_CENTER, HATCH_MAX, HATCH_MIN, HATCH_CENTER, packedLight);
    renderHatchTooth(pose, consumer, HATCH_MIN - travel, HATCH_CENTER - travel, HATCH_CENTER + travel, HATCH_MAX + travel,
        HATCH_MIN, HATCH_CENTER, HATCH_CENTER, HATCH_MAX, packedLight);
    renderHatchTooth(pose, consumer, HATCH_CENTER + travel, HATCH_MAX + travel, HATCH_CENTER + travel, HATCH_MAX + travel,
        HATCH_CENTER, HATCH_MAX, HATCH_CENTER, HATCH_MAX, packedLight);
    poseStack.popPose();
  }

  private static void renderHatchTooth(PoseStack.Pose pose, VertexConsumer consumer, float x0, float x1, float z0, float z1,
      float u0, float u1, float v0, float v1, int packedLight) {
    float y0 = 0.0F;
    float y1 = HATCH_THICKNESS;

    quad(pose, consumer,
        x0, y1, z0, u0, v0,
        x0, y1, z1, u0, v1,
        x1, y1, z1, u1, v1,
        x1, y1, z0, u1, v0,
        0.0F, 1.0F, 0.0F, packedLight);
    quad(pose, consumer,
        x0, y0, z1, u0, v1,
        x0, y0, z0, u0, v0,
        x1, y0, z0, u1, v0,
        x1, y0, z1, u1, v1,
        0.0F, -1.0F, 0.0F, packedLight);
    quad(pose, consumer,
        x0, y0, z0, u0, v1,
        x0, y1, z0, u0, v0,
        x1, y1, z0, u1, v0,
        x1, y0, z0, u1, v1,
        0.0F, 0.0F, -1.0F, packedLight);
    quad(pose, consumer,
        x1, y0, z1, u1, v1,
        x1, y1, z1, u1, v0,
        x0, y1, z1, u0, v0,
        x0, y0, z1, u0, v1,
        0.0F, 0.0F, 1.0F, packedLight);
    quad(pose, consumer,
        x0, y0, z1, u1, v1,
        x0, y1, z1, u1, v0,
        x0, y1, z0, u0, v0,
        x0, y0, z0, u0, v1,
        -1.0F, 0.0F, 0.0F, packedLight);
    quad(pose, consumer,
        x1, y0, z0, u0, v1,
        x1, y1, z0, u0, v0,
        x1, y1, z1, u1, v0,
        x1, y0, z1, u1, v1,
        1.0F, 0.0F, 0.0F, packedLight);
  }

  private void renderFloor(ApertureDispenserBlockEntity dispenser, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(FLOOR_TEXTURE));
    poseStack.pushPose();
    applyModelRotation(dispenser, poseStack);
    float y = HATCH_THICKNESS + 0.001F;
    quad(poseStack.last(), consumer,
        0.0F, y, 0.0F, 0.0F, 0.0F,
        0.0F, y, 1.0F, 0.0F, 1.0F,
        1.0F, y, 1.0F, 1.0F, 1.0F,
        1.0F, y, 0.0F, 1.0F, 0.0F,
        0.0F, 1.0F, 0.0F, packedLight);
    poseStack.popPose();
  }

  private void renderGlass(ApertureDispenserBlockEntity dispenser, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    ResourceLocation texture = dispenser.getBlockState().hasProperty(ApertureDispenserBlock.POWERED)
        && dispenser.getBlockState().getValue(ApertureDispenserBlock.POWERED)
            ? POWERED_GLASS_TEXTURE
            : UNPOWERED_GLASS_TEXTURE;
    VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(texture));
    poseStack.pushPose();
    applyModelRotation(dispenser, poseStack);
    PoseStack.Pose pose = poseStack.last();
    renderGlassPaneSet(pose, consumer, packedLight);
    poseStack.popPose();
  }

  private static void renderGlassPaneSet(PoseStack.Pose pose, VertexConsumer consumer, int packedLight) {
    renderGlassPane(pose, consumer, 0.0F, 2.0F * PIXEL, packedLight);
    renderGlassPane(pose, consumer, 3.0F * PIXEL, 7.0F * PIXEL, packedLight);
    renderGlassPane(pose, consumer, 8.0F * PIXEL, 12.0F * PIXEL, packedLight);
    renderGlassPane(pose, consumer, 13.0F * PIXEL, 1.0F, packedLight);
  }

  private static void renderGlassPane(PoseStack.Pose pose, VertexConsumer consumer, float u0, float u1, int packedLight) {
    float mirrored0 = 1.0F - u1;
    float mirrored1 = 1.0F - u0;

    renderNorthGlassFace(pose, consumer, mirrored0, mirrored1, 0.0F, u0, u1, packedLight);
    renderSouthGlassFace(pose, consumer, u0, u1, PIXEL, u0, u1, packedLight);
    renderNorthGlassFace(pose, consumer, mirrored0, mirrored1, 1.0F - PIXEL, u0, u1, packedLight);
    renderSouthGlassFace(pose, consumer, u0, u1, 1.0F, u0, u1, packedLight);
    renderWestGlassFace(pose, consumer, 0.0F, u0, u1, u0, u1, packedLight);
    renderEastGlassFace(pose, consumer, PIXEL, mirrored0, mirrored1, u0, u1, packedLight);
    renderWestGlassFace(pose, consumer, 1.0F - PIXEL, u0, u1, u0, u1, packedLight);
    renderEastGlassFace(pose, consumer, 1.0F, mirrored0, mirrored1, u0, u1, packedLight);
  }

  private static void renderNorthGlassFace(PoseStack.Pose pose, VertexConsumer consumer, float x0, float x1, float z, float u0, float u1,
      int packedLight) {
    quad(pose, consumer,
        x0, GLASS_Y_MIN, z, u1, GLASS_V_BOTTOM,
        x0, GLASS_Y_MAX, z, u1, GLASS_V_TOP,
        x1, GLASS_Y_MAX, z, u0, GLASS_V_TOP,
        x1, GLASS_Y_MIN, z, u0, GLASS_V_BOTTOM,
        0.0F, 0.0F, -1.0F, packedLight);
  }

  private static void renderSouthGlassFace(PoseStack.Pose pose, VertexConsumer consumer, float x0, float x1, float z, float u0, float u1,
      int packedLight) {
    quad(pose, consumer,
        x0, GLASS_Y_MIN, z, u0, GLASS_V_BOTTOM,
        x1, GLASS_Y_MIN, z, u1, GLASS_V_BOTTOM,
        x1, GLASS_Y_MAX, z, u1, GLASS_V_TOP,
        x0, GLASS_Y_MAX, z, u0, GLASS_V_TOP,
        0.0F, 0.0F, 1.0F, packedLight);
  }

  private static void renderWestGlassFace(PoseStack.Pose pose, VertexConsumer consumer, float x, float z0, float z1,
      float u0, float u1, int packedLight) {
    quad(pose, consumer,
        x, GLASS_Y_MIN, z0, u0, GLASS_V_BOTTOM,
        x, GLASS_Y_MIN, z1, u1, GLASS_V_BOTTOM,
        x, GLASS_Y_MAX, z1, u1, GLASS_V_TOP,
        x, GLASS_Y_MAX, z0, u0, GLASS_V_TOP,
        -1.0F, 0.0F, 0.0F, packedLight);
  }

  private static void renderEastGlassFace(PoseStack.Pose pose, VertexConsumer consumer, float x, float z0, float z1,
      float u0, float u1, int packedLight) {
    quad(pose, consumer,
        x, GLASS_Y_MIN, z0, u1, GLASS_V_BOTTOM,
        x, GLASS_Y_MAX, z0, u1, GLASS_V_TOP,
        x, GLASS_Y_MAX, z1, u0, GLASS_V_TOP,
        x, GLASS_Y_MIN, z1, u0, GLASS_V_BOTTOM,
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

  private static float modelYaw(BlockState state) {
    Direction facing = state.hasProperty(ApertureDispenserBlock.FACING) ? state.getValue(ApertureDispenserBlock.FACING) : Direction.NORTH;
    return switch (facing) {
      case EAST -> 90.0F;
      case SOUTH -> 180.0F;
      case WEST -> 270.0F;
      default -> 0.0F;
    };
  }

  private static void applyModelRotation(ApertureDispenserBlockEntity dispenser, PoseStack poseStack) {
    poseStack.translate(0.5D, 0.5D, 0.5D);
    poseStack.mulPose(Axis.YP.rotationDegrees(modelYaw(dispenser.getBlockState())));
    poseStack.translate(-0.5D, -0.5D, -0.5D);
  }

  private static float smoothStep(float progress) {
    return progress * progress * (3.0F - 2.0F * progress);
  }

  private static double lerp(double from, double to, float progress) {
    return from + (to - from) * progress;
  }
}
