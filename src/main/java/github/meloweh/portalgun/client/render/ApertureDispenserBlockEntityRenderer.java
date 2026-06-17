package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.math.Axis;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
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
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

public class ApertureDispenserBlockEntityRenderer implements BlockEntityRenderer<ApertureDispenserBlockEntity> {
  private static final ResourceLocation POWERED_BODY_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/side_powered_body.png");
  private static final ResourceLocation UNPOWERED_BODY_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/side_unpowered_body.png");
  private static final ResourceLocation POWERED_GLASS_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/side_powered_glass.png");
  private static final ResourceLocation UNPOWERED_GLASS_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/side_unpowered_glass.png");
  private static final ResourceLocation HATCH_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/hatch_teeth.png");
  private static final ResourceLocation FLOOR_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/dispenser/floor_frame.png");
  private static final float BLOCK_PREVIEW_SCALE = 0.99F;
  private static final double BLOCK_PREVIEW_FLOOR_CLEARANCE = 0.01D;
  private static final double BLOCK_PREVIEW_FLOOR_CENTER_Y = BLOCK_PREVIEW_SCALE * 0.5D + BLOCK_PREVIEW_FLOOR_CLEARANCE;
  private static final double BLOCK_PREVIEW_RELOAD_START_CENTER_Y = 1.0D + BLOCK_PREVIEW_SCALE * 0.5D;
  private static final double BLOCK_PREVIEW_RELEASE_CENTER_Y = -0.5D;
  private static final double TURRET_PREVIEW_FLOOR_Y = 0.08D;
  private static final float PIXEL = 1.0F / 16.0F;
  private static final float GLASS_SURFACE_INSET = 0.0005F;
  private static final float INNER_BODY_PLANE = GLASS_SURFACE_INSET;
  private static final float SIDE_BODY_V_MAX = 15.0F * PIXEL;
  private static final float GLASS_Y_MIN = 3.0F * PIXEL;
  private static final float GLASS_Y_MAX = 12.0F * PIXEL;
  private static final float GLASS_V_TOP = 4.0F * PIXEL;
  private static final float GLASS_V_BOTTOM = 13.0F * PIXEL;
  private static final float HATCH_THICKNESS = PIXEL;
  private static final float HATCH_MIN = PIXEL;
  private static final float HATCH_MAX = 1.0F - PIXEL;
  private static final float FLOOR_FRAME_MIN = PIXEL;
  private static final float FLOOR_FRAME_MAX = 1.0F - PIXEL;
  private static final float FLOOR_FRAME_SIDE_V_MIN = 15.0F * PIXEL;
  private static final float FLOOR_FRAME_SIDE_V_MAX = 1.0F;
  private static final float HATCH_CENTER = 0.5F;
  private static final float HATCH_TOOTH_TRAVEL = 7.0F * PIXEL;
  private static final float HATCH_MIN_OPEN_PROGRESS = 0.03F;
  private static final int HATCH_CLIP_BUFFER_SIZE = 12;
  private static final float HATCH_CLIP_MIN = PIXEL;
  private static final float HATCH_CLIP_MAX = 1.0F - PIXEL;
  private static final float HATCH_CLIP_EPSILON = 0.00001F;
  private static final float BLOCK_PREVIEW_TOP_CLIP_Y = 1.0F - HATCH_CLIP_EPSILON;
  private static final float HATCH_TOP_V_MAX = 12.0F * PIXEL;
  private static final float HATCH_SIDE_V_MIN = HATCH_TOP_V_MAX;
  private static final float HATCH_SIDE_V_MAX = 1.0F;
  private static final float[][] HATCH_WEDGE_POINTS = {
      {HATCH_CENTER, HATCH_MIN},
      {HATCH_MAX, HATCH_MIN},
      {HATCH_MAX, HATCH_CENTER},
      {HATCH_MAX, HATCH_MAX},
      {HATCH_CENTER, HATCH_MAX},
      {HATCH_MIN, HATCH_MAX},
      {HATCH_MIN, HATCH_CENTER},
      {HATCH_MIN, HATCH_MIN}
  };
  private TurretEntity turretPreview;
  private Level turretPreviewLevel;
  private TurretVariant turretPreviewVariant;

  public ApertureDispenserBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(ApertureDispenserBlockEntity dispenser, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
      int packedOverlay) {
    ItemStack displayStack = dispenser.getDisplayStack();
    renderFloor(dispenser, poseStack, buffer, packedLight);
    renderHatch(dispenser, partialTick, poseStack, buffer, packedLight);
    renderInnerBody(dispenser, poseStack, buffer, packedLight);
    if (!displayStack.isEmpty()) {
      float progress = dispenser.getReloadProgress(partialTick);
      float releaseProgress = dispenser.getReleaseProgress(partialTick);
      if (displayStack.getItem() instanceof TurretItem turretItem) {
        renderTurretPayload(dispenser, turretItem, progress, releaseProgress, partialTick, poseStack, packedLight);
      }
      else if (displayStack.getItem() instanceof BlockItem blockItem) {
        BlockState payloadState = ApertureDispenserBlockEntity.orientPayloadBlockState(blockItem.getBlock().defaultBlockState(),
            dispenser.getReleaseFacing());
        renderBlockPayload(dispenser, payloadState, progress, releaseProgress, poseStack, packedLight, packedOverlay);
      }
    }
    renderGlass(dispenser, poseStack, buffer, packedLight);
  }

  private void renderBlockPayload(ApertureDispenserBlockEntity dispenser, BlockState payloadState, float reloadProgress, float releaseProgress,
      PoseStack poseStack, int packedLight, int packedOverlay) {
    double y = dispenser.isReleasing()
        ? lerp(BLOCK_PREVIEW_FLOOR_CENTER_Y, BLOCK_PREVIEW_RELEASE_CENTER_Y, releaseProgress)
        : lerp(BLOCK_PREVIEW_RELOAD_START_CENTER_Y, BLOCK_PREVIEW_FLOOR_CENTER_Y, reloadProgress);
    Matrix4f renderToDispenserLocal = new Matrix4f(poseStack.last().pose()).invert();
    poseStack.pushPose();
    poseStack.translate(0.5D, y, 0.5D);
    poseStack.scale(BLOCK_PREVIEW_SCALE, BLOCK_PREVIEW_SCALE, BLOCK_PREVIEW_SCALE);
    poseStack.translate(-0.5D, -0.5D, -0.5D);
    try (ByteBufferBuilder previewBuffer = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE)) {
      MultiBufferSource.BufferSource immediate = MultiBufferSource.immediate(previewBuffer);
      Minecraft.getInstance().getBlockRenderer()
          .renderSingleBlock(payloadState, poseStack,
              new TopClippedMultiBufferSource(immediate, BLOCK_PREVIEW_TOP_CLIP_Y, renderToDispenserLocal), packedLight, packedOverlay);
      immediate.endBatch();
    }
    poseStack.popPose();
  }

  private void renderTurretPayload(ApertureDispenserBlockEntity dispenser, TurretItem turretItem, float reloadProgress, float releaseProgress,
      float partialTick, PoseStack poseStack, int packedLight) {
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

    Matrix4f renderToDispenserLocal = new Matrix4f(poseStack.last().pose()).invert();
    poseStack.pushPose();
    poseStack.translate(0.5D, y, 0.5D);
    try (ByteBufferBuilder previewBuffer = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE)) {
      MultiBufferSource.BufferSource immediate = MultiBufferSource.immediate(previewBuffer);
      Minecraft.getInstance().getEntityRenderDispatcher()
          .render(turret, 0.0D, 0.0D, 0.0D, yaw, partialTick, poseStack,
              new TopClippedMultiBufferSource(immediate, BLOCK_PREVIEW_TOP_CLIP_Y, renderToDispenserLocal), packedLight);
      immediate.endBatch();
    }
    poseStack.popPose();
  }

  private void renderHatch(ApertureDispenserBlockEntity dispenser, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
      int packedLight) {
    float progress = Math.max(HATCH_MIN_OPEN_PROGRESS, smoothStep(dispenser.getHatchOpenProgress(partialTick)));
    float travel = HATCH_TOOTH_TRAVEL * progress;
    VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(HATCH_TEXTURE));
    boolean renderCutSides = progress > 0.0F;

    poseStack.pushPose();
    applyModelRotation(dispenser, poseStack);
    PoseStack.Pose pose = poseStack.last();
    for (int wedge = 0; wedge < HATCH_WEDGE_POINTS.length; wedge++) {
      float[] p0 = HATCH_WEDGE_POINTS[wedge];
      float[] p1 = HATCH_WEDGE_POINTS[(wedge + 1) % HATCH_WEDGE_POINTS.length];
      float midX = (p0[0] + p1[0]) * 0.5F;
      float midZ = (p0[1] + p1[1]) * 0.5F;
      float dx = midX - HATCH_CENTER;
      float dz = midZ - HATCH_CENTER;
      float length = (float)Math.sqrt(dx * dx + dz * dz);
      float offsetX = length > 0.0F ? dx / length * travel : 0.0F;
      float offsetZ = length > 0.0F ? dz / length * travel : 0.0F;
      renderHatchWedge(pose, consumer,
          HATCH_CENTER + offsetX, HATCH_CENTER + offsetZ, HATCH_CENTER, HATCH_CENTER,
          p0[0] + offsetX, p0[1] + offsetZ, p0[0], p0[1],
          p1[0] + offsetX, p1[1] + offsetZ, p1[0], p1[1],
          renderCutSides, packedLight);
    }
    poseStack.popPose();
  }

  private static void renderHatchWedge(PoseStack.Pose pose, VertexConsumer consumer, float centerX, float centerZ,
      float centerU, float centerV, float x0, float z0, float u0, float v0, float x1, float z1, float u1, float v1,
      boolean renderCutSides, int packedLight) {
    float y0 = 0.0F;
    float y1 = HATCH_THICKNESS;
    float[] polygonX = new float[HATCH_CLIP_BUFFER_SIZE];
    float[] polygonZ = new float[HATCH_CLIP_BUFFER_SIZE];
    float[] polygonU = new float[HATCH_CLIP_BUFFER_SIZE];
    float[] polygonV = new float[HATCH_CLIP_BUFFER_SIZE];
    float[] clippedX = new float[HATCH_CLIP_BUFFER_SIZE];
    float[] clippedZ = new float[HATCH_CLIP_BUFFER_SIZE];
    float[] clippedU = new float[HATCH_CLIP_BUFFER_SIZE];
    float[] clippedV = new float[HATCH_CLIP_BUFFER_SIZE];
    polygonX[0] = centerX;
    polygonZ[0] = centerZ;
    polygonU[0] = centerU;
    polygonV[0] = centerV;
    polygonX[1] = x0;
    polygonZ[1] = z0;
    polygonU[1] = u0;
    polygonV[1] = v0;
    polygonX[2] = x1;
    polygonZ[2] = z1;
    polygonU[2] = u1;
    polygonV[2] = v1;
    int pointCount = 3;

    pointCount = clipHatchPolygon(polygonX, polygonZ, polygonU, polygonV, pointCount, clippedX, clippedZ, clippedU, clippedV,
        true, HATCH_CLIP_MIN);
    float[] swap = polygonX;
    polygonX = clippedX;
    clippedX = swap;
    swap = polygonZ;
    polygonZ = clippedZ;
    clippedZ = swap;
    swap = polygonU;
    polygonU = clippedU;
    clippedU = swap;
    swap = polygonV;
    polygonV = clippedV;
    clippedV = swap;
    pointCount = clipHatchPolygon(polygonX, polygonZ, polygonU, polygonV, pointCount, clippedX, clippedZ, clippedU, clippedV,
        false, HATCH_CLIP_MAX);
    swap = polygonX;
    polygonX = clippedX;
    clippedX = swap;
    swap = polygonZ;
    polygonZ = clippedZ;
    clippedZ = swap;
    swap = polygonU;
    polygonU = clippedU;
    clippedU = swap;
    swap = polygonV;
    polygonV = clippedV;
    clippedV = swap;
    pointCount = clipHatchPolygonZ(polygonX, polygonZ, polygonU, polygonV, pointCount, clippedX, clippedZ, clippedU, clippedV,
        true, HATCH_CLIP_MIN);
    swap = polygonX;
    polygonX = clippedX;
    clippedX = swap;
    swap = polygonZ;
    polygonZ = clippedZ;
    clippedZ = swap;
    swap = polygonU;
    polygonU = clippedU;
    clippedU = swap;
    swap = polygonV;
    polygonV = clippedV;
    clippedV = swap;
    pointCount = clipHatchPolygonZ(polygonX, polygonZ, polygonU, polygonV, pointCount, clippedX, clippedZ, clippedU, clippedV,
        false, HATCH_CLIP_MAX);
    swap = polygonX;
    polygonX = clippedX;
    swap = polygonZ;
    polygonZ = clippedZ;
    swap = polygonU;
    polygonU = clippedU;
    swap = polygonV;
    polygonV = clippedV;

    if (pointCount < 3) {
      return;
    }

    for (int point = 1; point < pointCount - 1; point++) {
      quad(pose, consumer,
          polygonX[0], y1, polygonZ[0], hatchTopU(polygonU[0]), hatchTopV(polygonV[0]),
          polygonX[point], y1, polygonZ[point], hatchTopU(polygonU[point]), hatchTopV(polygonV[point]),
          polygonX[point + 1], y1, polygonZ[point + 1], hatchTopU(polygonU[point + 1]), hatchTopV(polygonV[point + 1]),
          polygonX[point + 1], y1, polygonZ[point + 1], hatchTopU(polygonU[point + 1]), hatchTopV(polygonV[point + 1]),
          0.0F, 1.0F, 0.0F, packedLight);
      quad(pose, consumer,
          polygonX[0], y0, polygonZ[0], hatchTopU(polygonU[0]), hatchTopV(polygonV[0]),
          polygonX[point + 1], y0, polygonZ[point + 1], hatchTopU(polygonU[point + 1]), hatchTopV(polygonV[point + 1]),
          polygonX[point], y0, polygonZ[point], hatchTopU(polygonU[point]), hatchTopV(polygonV[point]),
          polygonX[point], y0, polygonZ[point], hatchTopU(polygonU[point]), hatchTopV(polygonV[point]),
          0.0F, -1.0F, 0.0F, packedLight);
    }

    if (renderCutSides) {
      for (int point = 0; point < pointCount; point++) {
        int next = (point + 1) % pointCount;
        if (!isHatchClipBoundaryEdge(polygonX[point], polygonZ[point], polygonX[next], polygonZ[next])) {
          renderHatchEdge(pose, consumer, polygonX[point], polygonZ[point], polygonX[next], polygonZ[next], packedLight);
        }
      }
    }
  }

  private static float hatchTopU(float u) {
    return u;
  }

  private static float hatchTopV(float v) {
    return v * HATCH_TOP_V_MAX;
  }

  private static int clipHatchPolygon(float[] inputX, float[] inputZ, float[] inputU, float[] inputV, int inputCount,
      float[] outputX, float[] outputZ, float[] outputU, float[] outputV, boolean keepGreater, float limit) {
    if (inputCount <= 0) {
      return 0;
    }
    int outputCount = 0;
    float previousX = inputX[inputCount - 1];
    float previousZ = inputZ[inputCount - 1];
    boolean previousInside = keepGreater ? previousX >= limit : previousX <= limit;
    for (int point = 0; point < inputCount; point++) {
      float currentX = inputX[point];
      float currentZ = inputZ[point];
      boolean currentInside = keepGreater ? currentX >= limit : currentX <= limit;
      if (currentInside != previousInside) {
        float delta = currentX - previousX;
        float t = Math.abs(delta) > HATCH_CLIP_EPSILON ? (limit - previousX) / delta : 0.0F;
        outputX[outputCount] = limit;
        outputZ[outputCount] = previousZ + (currentZ - previousZ) * t;
        outputU[outputCount] = inputU[previousIndex(point, inputCount)] + (inputU[point] - inputU[previousIndex(point, inputCount)]) * t;
        outputV[outputCount] = inputV[previousIndex(point, inputCount)] + (inputV[point] - inputV[previousIndex(point, inputCount)]) * t;
        outputCount++;
      }
      if (currentInside) {
        outputX[outputCount] = currentX;
        outputZ[outputCount] = currentZ;
        outputU[outputCount] = inputU[point];
        outputV[outputCount] = inputV[point];
        outputCount++;
      }
      previousX = currentX;
      previousZ = currentZ;
      previousInside = currentInside;
    }
    return outputCount;
  }

  private static int clipHatchPolygonZ(float[] inputX, float[] inputZ, float[] inputU, float[] inputV, int inputCount,
      float[] outputX, float[] outputZ, float[] outputU, float[] outputV, boolean keepGreater, float limit) {
    if (inputCount <= 0) {
      return 0;
    }
    int outputCount = 0;
    float previousX = inputX[inputCount - 1];
    float previousZ = inputZ[inputCount - 1];
    boolean previousInside = keepGreater ? previousZ >= limit : previousZ <= limit;
    for (int point = 0; point < inputCount; point++) {
      float currentX = inputX[point];
      float currentZ = inputZ[point];
      boolean currentInside = keepGreater ? currentZ >= limit : currentZ <= limit;
      if (currentInside != previousInside) {
        float delta = currentZ - previousZ;
        float t = Math.abs(delta) > HATCH_CLIP_EPSILON ? (limit - previousZ) / delta : 0.0F;
        outputX[outputCount] = previousX + (currentX - previousX) * t;
        outputZ[outputCount] = limit;
        outputU[outputCount] = inputU[previousIndex(point, inputCount)] + (inputU[point] - inputU[previousIndex(point, inputCount)]) * t;
        outputV[outputCount] = inputV[previousIndex(point, inputCount)] + (inputV[point] - inputV[previousIndex(point, inputCount)]) * t;
        outputCount++;
      }
      if (currentInside) {
        outputX[outputCount] = currentX;
        outputZ[outputCount] = currentZ;
        outputU[outputCount] = inputU[point];
        outputV[outputCount] = inputV[point];
        outputCount++;
      }
      previousX = currentX;
      previousZ = currentZ;
      previousInside = currentInside;
    }
    return outputCount;
  }

  private static int previousIndex(int point, int inputCount) {
    return point == 0 ? inputCount - 1 : point - 1;
  }

  private static boolean isHatchClipBoundaryEdge(float x0, float z0, float x1, float z1) {
    return sameBoundary(x0, x1, HATCH_CLIP_MIN)
        || sameBoundary(x0, x1, HATCH_CLIP_MAX)
        || sameBoundary(z0, z1, HATCH_CLIP_MIN)
        || sameBoundary(z0, z1, HATCH_CLIP_MAX);
  }

  private static boolean sameBoundary(float first, float second, float boundary) {
    return Math.abs(first - boundary) <= HATCH_CLIP_EPSILON && Math.abs(second - boundary) <= HATCH_CLIP_EPSILON;
  }

  private static void renderHatchEdge(PoseStack.Pose pose, VertexConsumer consumer, float x0, float z0, float x1, float z1,
      int packedLight) {
    float midX = (x0 + x1) * 0.5F - HATCH_CENTER;
    float midZ = (z0 + z1) * 0.5F - HATCH_CENTER;
    float length = (float)Math.sqrt(midX * midX + midZ * midZ);
    float normalX = length > 0.0F ? midX / length : 0.0F;
    float normalZ = length > 0.0F ? midZ / length : 0.0F;
    float sideU1 = Math.min(1.0F, (float)Math.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0)) * 2.0F);
    quad(pose, consumer,
        x0, 0.0F, z0, 0.0F, HATCH_SIDE_V_MAX,
        x0, HATCH_THICKNESS, z0, 0.0F, HATCH_SIDE_V_MIN,
        x1, HATCH_THICKNESS, z1, sideU1, HATCH_SIDE_V_MIN,
        x1, 0.0F, z1, sideU1, HATCH_SIDE_V_MAX,
        normalX, 0.0F, normalZ, packedLight);
  }

  private void renderFloor(ApertureDispenserBlockEntity dispenser, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(FLOOR_TEXTURE));
    poseStack.pushPose();
    applyModelRotation(dispenser, poseStack);
    PoseStack.Pose pose = poseStack.last();
    renderFloorFrameSegment(pose, consumer, 0.0F, 1.0F, 0.0F, FLOOR_FRAME_MIN, 0.0F, 1.0F, 0.0F, FLOOR_FRAME_MIN, packedLight);
    renderFloorFrameSegment(pose, consumer, 0.0F, 1.0F, FLOOR_FRAME_MAX, 1.0F, 0.0F, 1.0F, FLOOR_FRAME_MAX, 1.0F, packedLight);
    renderFloorFrameSegment(pose, consumer, 0.0F, FLOOR_FRAME_MIN, FLOOR_FRAME_MIN, FLOOR_FRAME_MAX,
        0.0F, FLOOR_FRAME_MIN, FLOOR_FRAME_MIN, FLOOR_FRAME_MAX, packedLight);
    renderFloorFrameSegment(pose, consumer, FLOOR_FRAME_MAX, 1.0F, FLOOR_FRAME_MIN, FLOOR_FRAME_MAX,
        FLOOR_FRAME_MAX, 1.0F, FLOOR_FRAME_MIN, FLOOR_FRAME_MAX, packedLight);
    poseStack.popPose();
  }

  private static void renderFloorFrameSegment(PoseStack.Pose pose, VertexConsumer consumer, float x0, float x1, float z0, float z1,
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

    if (x0 <= 0.0F) {
      quad(pose, consumer,
          x0, y0, z1, v1, FLOOR_FRAME_SIDE_V_MAX,
          x0, y1, z1, v1, FLOOR_FRAME_SIDE_V_MIN,
          x0, y1, z0, v0, FLOOR_FRAME_SIDE_V_MIN,
          x0, y0, z0, v0, FLOOR_FRAME_SIDE_V_MAX,
          -1.0F, 0.0F, 0.0F, packedLight);
    }
    if (x1 >= 1.0F) {
      quad(pose, consumer,
          x1, y0, z0, v0, FLOOR_FRAME_SIDE_V_MAX,
          x1, y1, z0, v0, FLOOR_FRAME_SIDE_V_MIN,
          x1, y1, z1, v1, FLOOR_FRAME_SIDE_V_MIN,
          x1, y0, z1, v1, FLOOR_FRAME_SIDE_V_MAX,
          1.0F, 0.0F, 0.0F, packedLight);
    }
    if (z0 <= 0.0F) {
      quad(pose, consumer,
          x0, y0, z0, u0, FLOOR_FRAME_SIDE_V_MAX,
          x0, y1, z0, u0, FLOOR_FRAME_SIDE_V_MIN,
          x1, y1, z0, u1, FLOOR_FRAME_SIDE_V_MIN,
          x1, y0, z0, u1, FLOOR_FRAME_SIDE_V_MAX,
          0.0F, 0.0F, -1.0F, packedLight);
    }
    if (z1 >= 1.0F) {
      quad(pose, consumer,
          x1, y0, z1, u1, FLOOR_FRAME_SIDE_V_MAX,
          x1, y1, z1, u1, FLOOR_FRAME_SIDE_V_MIN,
          x0, y1, z1, u0, FLOOR_FRAME_SIDE_V_MIN,
          x0, y0, z1, u0, FLOOR_FRAME_SIDE_V_MAX,
          0.0F, 0.0F, 1.0F, packedLight);
    }
    if (x1 <= FLOOR_FRAME_MIN || x0 >= FLOOR_FRAME_MAX) {
      float normalX = x1 <= FLOOR_FRAME_MIN ? 1.0F : -1.0F;
      float x = x1 <= FLOOR_FRAME_MIN ? x1 : x0;
      quad(pose, consumer,
          x, y0, z0, v0, FLOOR_FRAME_SIDE_V_MAX,
          x, y1, z0, v0, FLOOR_FRAME_SIDE_V_MIN,
          x, y1, z1, v1, FLOOR_FRAME_SIDE_V_MIN,
          x, y0, z1, v1, FLOOR_FRAME_SIDE_V_MAX,
          normalX, 0.0F, 0.0F, packedLight);
    }
    if (z1 <= FLOOR_FRAME_MIN || z0 >= FLOOR_FRAME_MAX) {
      float normalZ = z1 <= FLOOR_FRAME_MIN ? 1.0F : -1.0F;
      float z = z1 <= FLOOR_FRAME_MIN ? z1 : z0;
      quad(pose, consumer,
          x1, y0, z, u1, FLOOR_FRAME_SIDE_V_MAX,
          x1, y1, z, u1, FLOOR_FRAME_SIDE_V_MIN,
          x0, y1, z, u0, FLOOR_FRAME_SIDE_V_MIN,
          x0, y0, z, u0, FLOOR_FRAME_SIDE_V_MAX,
          0.0F, 0.0F, normalZ, packedLight);
    }
  }

  private void renderInnerBody(ApertureDispenserBlockEntity dispenser, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    ResourceLocation texture = dispenser.getBlockState().hasProperty(ApertureDispenserBlock.POWERED)
        && dispenser.getBlockState().getValue(ApertureDispenserBlock.POWERED)
            ? POWERED_BODY_TEXTURE
            : UNPOWERED_BODY_TEXTURE;
    VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(texture));
    poseStack.pushPose();
    applyModelRotation(dispenser, poseStack);
    PoseStack.Pose pose = poseStack.last();
    renderNorthBodyFace(pose, consumer, INNER_BODY_PLANE, packedLight);
    renderSouthBodyFace(pose, consumer, 1.0F - INNER_BODY_PLANE, packedLight);
    renderWestBodyFace(pose, consumer, INNER_BODY_PLANE, packedLight);
    renderEastBodyFace(pose, consumer, 1.0F - INNER_BODY_PLANE, packedLight);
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

    renderNorthGlassFace(pose, consumer, mirrored0, mirrored1, GLASS_SURFACE_INSET, u0, u1, packedLight);
    renderSouthGlassFace(pose, consumer, mirrored0, mirrored1, GLASS_SURFACE_INSET + HATCH_CLIP_EPSILON, u1, u0, packedLight);
    renderSouthGlassFace(pose, consumer, u0, u1, 1.0F - GLASS_SURFACE_INSET, u0, u1, packedLight);
    renderNorthGlassFace(pose, consumer, u0, u1, 1.0F - GLASS_SURFACE_INSET - HATCH_CLIP_EPSILON, u1, u0, packedLight);
    renderWestGlassFace(pose, consumer, GLASS_SURFACE_INSET, u0, u1, u0, u1, packedLight);
    renderEastGlassFace(pose, consumer, GLASS_SURFACE_INSET + HATCH_CLIP_EPSILON, u0, u1, u1, u0, packedLight);
    renderEastGlassFace(pose, consumer, 1.0F - GLASS_SURFACE_INSET, mirrored0, mirrored1, u0, u1, packedLight);
    renderWestGlassFace(pose, consumer, 1.0F - GLASS_SURFACE_INSET - HATCH_CLIP_EPSILON, mirrored0, mirrored1, u1, u0, packedLight);
  }

  private static void renderNorthBodyFace(PoseStack.Pose pose, VertexConsumer consumer, float z, int packedLight) {
    quad(pose, consumer,
        0.0F, PIXEL, z, 1.0F, SIDE_BODY_V_MAX,
        1.0F, PIXEL, z, 0.0F, SIDE_BODY_V_MAX,
        1.0F, 1.0F, z, 0.0F, 0.0F,
        0.0F, 1.0F, z, 1.0F, 0.0F,
        0.0F, 0.0F, 1.0F, packedLight);
  }

  private static void renderSouthBodyFace(PoseStack.Pose pose, VertexConsumer consumer, float z, int packedLight) {
    quad(pose, consumer,
        0.0F, PIXEL, z, 0.0F, SIDE_BODY_V_MAX,
        0.0F, 1.0F, z, 0.0F, 0.0F,
        1.0F, 1.0F, z, 1.0F, 0.0F,
        1.0F, PIXEL, z, 1.0F, SIDE_BODY_V_MAX,
        0.0F, 0.0F, -1.0F, packedLight);
  }

  private static void renderWestBodyFace(PoseStack.Pose pose, VertexConsumer consumer, float x, int packedLight) {
    quad(pose, consumer,
        x, PIXEL, 0.0F, 0.0F, SIDE_BODY_V_MAX,
        x, 1.0F, 0.0F, 0.0F, 0.0F,
        x, 1.0F, 1.0F, 1.0F, 0.0F,
        x, PIXEL, 1.0F, 1.0F, SIDE_BODY_V_MAX,
        1.0F, 0.0F, 0.0F, packedLight);
  }

  private static void renderEastBodyFace(PoseStack.Pose pose, VertexConsumer consumer, float x, int packedLight) {
    quad(pose, consumer,
        x, PIXEL, 0.0F, 1.0F, SIDE_BODY_V_MAX,
        x, PIXEL, 1.0F, 0.0F, SIDE_BODY_V_MAX,
        x, 1.0F, 1.0F, 0.0F, 0.0F,
        x, 1.0F, 0.0F, 1.0F, 0.0F,
        -1.0F, 0.0F, 0.0F, packedLight);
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

  private record TopClippedMultiBufferSource(MultiBufferSource delegate, float maxY, Matrix4f renderToClipLocal) implements MultiBufferSource {
    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
      VertexConsumer consumer = delegate.getBuffer(renderType);
      return renderType.mode() == VertexFormat.Mode.QUADS
          ? new TopClippedVertexConsumer(consumer, maxY, renderToClipLocal)
          : consumer;
    }
  }

  private static final class TopClippedVertexConsumer implements VertexConsumer {
    private static final int QUAD_VERTEX_DATA_SIZE = 8;
    private static final int CLIPPED_VERTEX_BUFFER_SIZE = 6;

    private final VertexConsumer delegate;
    private final float maxY;
    private final Matrix4f renderToClipLocal;
    private final PreviewVertex[] input = createVertexBuffer(4);
    private final PreviewVertex[] clipped = createVertexBuffer(CLIPPED_VERTEX_BUFFER_SIZE);
    private final PreviewVertex[] streamed = createVertexBuffer(4);
    private final PreviewVertex current = new PreviewVertex();
    private int streamedCount;
    private boolean buildingVertex;

    private TopClippedVertexConsumer(VertexConsumer delegate, float maxY, Matrix4f renderToClipLocal) {
      this.delegate = delegate;
      this.maxY = maxY;
      this.renderToClipLocal = new Matrix4f(renderToClipLocal);
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
      if (buildingVertex) {
        completeCurrentVertex();
      }
      current.set(x, y, z, clipY(x, y, z), -1, 0.0F, 0.0F, OverlayTexture.NO_OVERLAY, 0, 0.0F, 1.0F, 0.0F);
      buildingVertex = true;
      return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
      if (buildingVertex) {
        current.color = FastColor.ARGB32.color(alpha, red, green, blue);
      }
      else {
        delegate.setColor(red, green, blue, alpha);
      }
      return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
      if (buildingVertex) {
        current.u = u;
        current.v = v;
      }
      else {
        delegate.setUv(u, v);
      }
      return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
      if (buildingVertex) {
        current.overlay = u | v << 16;
      }
      else {
        delegate.setUv1(u, v);
      }
      return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
      if (buildingVertex) {
        current.light = u | v << 16;
      }
      else {
        delegate.setUv2(u, v);
      }
      return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
      if (buildingVertex) {
        current.normalX = x;
        current.normalY = y;
        current.normalZ = z;
        completeCurrentVertex();
      }
      else {
        delegate.setNormal(x, y, z);
      }
      return this;
    }

    @Override
    public VertexConsumer misc(VertexFormatElement element, int... rawData) {
      delegate.misc(element, rawData);
      return this;
    }

    @Override
    public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness, float red, float green, float blue, float alpha,
        int[] lightmap, int packedOverlay, boolean readExistingColor) {
      int[] vertices = quad.getVertices();
      Vec3i faceNormal = quad.getDirection().getNormal();
      Matrix4f matrix = pose.pose();
      Vector3f normal = pose.transformNormal((float)faceNormal.getX(), (float)faceNormal.getY(), (float)faceNormal.getZ(), new Vector3f());
      int alphaByte = (int)(alpha * 255.0F);

      try (MemoryStack memoryStack = MemoryStack.stackPush()) {
        ByteBuffer byteBuffer = memoryStack.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
        IntBuffer intBuffer = byteBuffer.asIntBuffer();

        for (int vertex = 0; vertex < 4; vertex++) {
          intBuffer.clear();
          intBuffer.put(vertices, vertex * QUAD_VERTEX_DATA_SIZE, QUAD_VERTEX_DATA_SIZE);

          float x = byteBuffer.getFloat(0);
          float y = byteBuffer.getFloat(4);
          float z = byteBuffer.getFloat(8);
          int color = readExistingColor
              ? existingVertexColor(byteBuffer, brightness[vertex], red, green, blue, alpha)
              : FastColor.ARGB32.color(alphaByte,
                  (int)(brightness[vertex] * red * 255.0F),
                  (int)(brightness[vertex] * green * 255.0F),
                  (int)(brightness[vertex] * blue * 255.0F));
          int packedLight = applyBakedLighting(lightmap[vertex], byteBuffer);
          float u = byteBuffer.getFloat(16);
          float v = byteBuffer.getFloat(20);
          Vector3f transformed = matrix.transformPosition(x, y, z, new Vector3f());
          applyBakedNormals(normal, byteBuffer, pose.normal());
          input[vertex].set(transformed.x(), transformed.y(), transformed.z(), clipY(transformed.x(), transformed.y(), transformed.z()),
              color, u, v, packedOverlay, packedLight,
              normal.x(), normal.y(), normal.z());
        }
      }

      emitClipped(input, 4);
    }

    private float clipY(float x, float y, float z) {
      return renderToClipLocal.transformPosition(x, y, z, new Vector3f()).y();
    }

    private void completeCurrentVertex() {
      streamed[streamedCount++].set(current);
      buildingVertex = false;
      if (streamedCount == 4) {
        emitClipped(streamed, streamedCount);
        streamedCount = 0;
      }
    }

    private void emitClipped(PreviewVertex[] vertices, int vertexCount) {
      int clippedCount = clipAgainstTop(vertices, vertexCount, clipped, maxY);
      if (clippedCount < 3) {
        return;
      }
      if (clippedCount == 4) {
        emitQuad(clipped[0], clipped[1], clipped[2], clipped[3]);
        return;
      }
      for (int vertex = 1; vertex < clippedCount - 1; vertex++) {
        emitDegenerateTriangle(clipped[0], clipped[vertex], clipped[vertex + 1]);
      }
    }

    private static int existingVertexColor(ByteBuffer byteBuffer, float brightness, float red, float green, float blue, float alpha) {
      float existingRed = (float)(byteBuffer.get(12) & 255);
      float existingGreen = (float)(byteBuffer.get(13) & 255);
      float existingBlue = (float)(byteBuffer.get(14) & 255);
      int vertexAlpha = (int)((alpha * (float)(byteBuffer.get(15) & 255) / 255.0F) * 255.0F);
      return FastColor.ARGB32.color(vertexAlpha, (int)(existingRed * brightness * red),
          (int)(existingGreen * brightness * green), (int)(existingBlue * brightness * blue));
    }

    private static int clipAgainstTop(PreviewVertex[] input, int inputCount, PreviewVertex[] output, float maxY) {
      int outputCount = 0;
      PreviewVertex previous = input[inputCount - 1];
      boolean previousInside = previous.clipY <= maxY;
      for (int vertex = 0; vertex < inputCount; vertex++) {
        PreviewVertex current = input[vertex];
        boolean currentInside = current.clipY <= maxY;
        if (currentInside != previousInside) {
          float delta = current.clipY - previous.clipY;
          float t = Math.abs(delta) > HATCH_CLIP_EPSILON ? (maxY - previous.clipY) / delta : 0.0F;
          output[outputCount++].setLerp(previous, current, t);
        }
        if (currentInside) {
          output[outputCount++].set(current);
        }
        previous = current;
        previousInside = currentInside;
      }
      return outputCount;
    }

    private void emitDegenerateTriangle(PreviewVertex first, PreviewVertex second, PreviewVertex third) {
      emitVertex(first);
      emitVertex(second);
      emitVertex(third);
      emitVertex(third);
    }

    private void emitQuad(PreviewVertex first, PreviewVertex second, PreviewVertex third, PreviewVertex fourth) {
      emitVertex(first);
      emitVertex(second);
      emitVertex(third);
      emitVertex(fourth);
    }

    private void emitVertex(PreviewVertex vertex) {
      delegate.addVertex(vertex.x, vertex.y, vertex.z, vertex.color, vertex.u, vertex.v, vertex.overlay, vertex.light,
          vertex.normalX, vertex.normalY, vertex.normalZ);
    }

    private static PreviewVertex[] createVertexBuffer(int size) {
      PreviewVertex[] vertices = new PreviewVertex[size];
      for (int index = 0; index < size; index++) {
        vertices[index] = new PreviewVertex();
      }
      return vertices;
    }
  }

  private static final class PreviewVertex {
    private float x;
    private float y;
    private float z;
    private float clipY;
    private int color;
    private float u;
    private float v;
    private int overlay;
    private int light;
    private float normalX;
    private float normalY;
    private float normalZ;

    private void set(float x, float y, float z, float clipY, int color, float u, float v, int overlay, int light, float normalX,
        float normalY, float normalZ) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.clipY = clipY;
      this.color = color;
      this.u = u;
      this.v = v;
      this.overlay = overlay;
      this.light = light;
      this.normalX = normalX;
      this.normalY = normalY;
      this.normalZ = normalZ;
    }

    private void set(PreviewVertex other) {
      set(other.x, other.y, other.z, other.clipY, other.color, other.u, other.v, other.overlay, other.light, other.normalX,
          other.normalY, other.normalZ);
    }

    private void setLerp(PreviewVertex from, PreviewVertex to, float progress) {
      set(lerpFloat(from.x, to.x, progress),
          lerpFloat(from.y, to.y, progress),
          lerpFloat(from.z, to.z, progress),
          lerpFloat(from.clipY, to.clipY, progress),
          lerpColor(from.color, to.color, progress),
          lerpFloat(from.u, to.u, progress),
          lerpFloat(from.v, to.v, progress),
          lerpPackedLight(from.overlay, to.overlay, progress),
          lerpPackedLight(from.light, to.light, progress),
          lerpFloat(from.normalX, to.normalX, progress),
          lerpFloat(from.normalY, to.normalY, progress),
          lerpFloat(from.normalZ, to.normalZ, progress));
    }

    private static float lerpFloat(float from, float to, float progress) {
      return from + (to - from) * progress;
    }

    private static int lerpColor(int from, int to, float progress) {
      return FastColor.ARGB32.color(
          lerpInt(FastColor.ARGB32.alpha(from), FastColor.ARGB32.alpha(to), progress),
          lerpInt(FastColor.ARGB32.red(from), FastColor.ARGB32.red(to), progress),
          lerpInt(FastColor.ARGB32.green(from), FastColor.ARGB32.green(to), progress),
          lerpInt(FastColor.ARGB32.blue(from), FastColor.ARGB32.blue(to), progress));
    }

    private static int lerpPackedLight(int from, int to, float progress) {
      int block = lerpInt(from & 65535, to & 65535, progress);
      int sky = lerpInt(from >> 16 & 65535, to >> 16 & 65535, progress);
      return block | sky << 16;
    }

    private static int lerpInt(int from, int to, float progress) {
      return Math.round(lerpFloat((float)from, (float)to, progress));
    }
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
