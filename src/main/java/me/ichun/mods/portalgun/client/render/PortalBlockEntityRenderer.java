package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class PortalBlockEntityRenderer implements BlockEntityRenderer<PortalBlockEntity> {
  static final ResourceLocation OPEN_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/block/portalopen.png");
  static final ResourceLocation OUTLINE_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/block/portaloutlinefancy.png");
  private static final float EDGE_INSET = 0.02F;
  private static final float SURFACE_EPSILON = 0.001F;

  public PortalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(PortalBlockEntity portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
    if (PortalRenderHooks.isRenderingPortalView()) {
      return;
    }

    int colour = portal.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;
    int width = Math.max(1, portal.getPortalWidth());
    int height = Math.max(1, portal.getPortalHeight());
    int widthIndex = Math.max(0, Math.min(width - 1, portal.getWidthIndex()));
    int heightIndex = Math.max(0, Math.min(height - 1, portal.getHeightIndex()));
    Direction widthDirection = portalWidthDirection(portal.getFacing(), portal.getExtension());

    if (!PortalPeekRenderer.renderPortalView(portal, partialTick, poseStack, buffer)) {
      VertexConsumer open = buffer.getBuffer(RenderType.entityTranslucentEmissive(OPEN_TEXTURE));
      drawPlane(open, poseStack.last(), portal.getFacing(), portal.getExtension(), widthDirection, widthIndex, heightIndex, width, height, EDGE_INSET, red, green, blue, 0.82F);
    }

    VertexConsumer outline = buffer.getBuffer(RenderType.entityTranslucentEmissive(OUTLINE_TEXTURE));
    drawPlane(outline, poseStack.last(), portal.getFacing(), portal.getExtension(), widthDirection, widthIndex, heightIndex, width, height, 0.0F, red, green, blue, 1.0F);
  }

  @Override
  public boolean shouldRenderOffScreen(PortalBlockEntity portal) {
    return true;
  }

  @Override
  public int getViewDistance() {
    return 96;
  }

  static void drawPlane(VertexConsumer vertices, PoseStack.Pose pose, Direction facing, Direction extension, Direction widthDirection,
      int widthIndex, int heightIndex, int width, int height, float inset, float red, float green, float blue, float alpha) {
    float min = inset;
    float max = 1.0F - inset;
    float low = SURFACE_EPSILON;
    float high = 1.0F - SURFACE_EPSILON;

    switch (facing) {
      case NORTH -> drawDoubleSidedQuad(vertices, pose, facing, extension, widthDirection, widthIndex, heightIndex, width, height, inset, max, min, high, min, min, high, min, max, high, max, max, high, red, green, blue, alpha);
      case SOUTH -> drawDoubleSidedQuad(vertices, pose, facing, extension, widthDirection, widthIndex, heightIndex, width, height, inset, min, min, low, max, min, low, max, max, low, min, max, low, red, green, blue, alpha);
      case WEST -> drawDoubleSidedQuad(vertices, pose, facing, extension, widthDirection, widthIndex, heightIndex, width, height, inset, high, min, min, high, min, max, high, max, max, high, max, min, red, green, blue, alpha);
      case EAST -> drawDoubleSidedQuad(vertices, pose, facing, extension, widthDirection, widthIndex, heightIndex, width, height, inset, low, min, max, low, min, min, low, max, min, low, max, max, red, green, blue, alpha);
      case UP -> drawDoubleSidedQuad(vertices, pose, facing, extension, widthDirection, widthIndex, heightIndex, width, height, inset, min, low, max, max, low, max, max, low, min, min, low, min, red, green, blue, alpha);
      case DOWN -> drawDoubleSidedQuad(vertices, pose, facing, extension, widthDirection, widthIndex, heightIndex, width, height, inset, min, high, min, max, high, min, max, high, max, min, high, max, red, green, blue, alpha);
    }
  }

  private static void drawDoubleSidedQuad(VertexConsumer vertices, PoseStack.Pose pose, Direction facing, Direction extension, Direction widthDirection,
      int widthIndex, int heightIndex, int width, int height, float inset,
      float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4,
      float red, float green, float blue, float alpha) {
    Matrix4f matrix = pose.pose();
    Matrix3f normalMatrix = pose.normal();
    float nx = facing.getStepX();
    float ny = facing.getStepY();
    float nz = facing.getStepZ();

    vertex(vertices, matrix, normalMatrix, x1, y1, z1, widthDirection, extension, widthIndex, heightIndex, width, height, inset, nx, ny, nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x2, y2, z2, widthDirection, extension, widthIndex, heightIndex, width, height, inset, nx, ny, nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x3, y3, z3, widthDirection, extension, widthIndex, heightIndex, width, height, inset, nx, ny, nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x4, y4, z4, widthDirection, extension, widthIndex, heightIndex, width, height, inset, nx, ny, nz, red, green, blue, alpha);

    vertex(vertices, matrix, normalMatrix, x4, y4, z4, widthDirection, extension, widthIndex, heightIndex, width, height, inset, -nx, -ny, -nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x3, y3, z3, widthDirection, extension, widthIndex, heightIndex, width, height, inset, -nx, -ny, -nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x2, y2, z2, widthDirection, extension, widthIndex, heightIndex, width, height, inset, -nx, -ny, -nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x1, y1, z1, widthDirection, extension, widthIndex, heightIndex, width, height, inset, -nx, -ny, -nz, red, green, blue, alpha);
  }

  private static void vertex(VertexConsumer vertices, Matrix4f matrix, Matrix3f normalMatrix, float x, float y, float z,
      Direction widthDirection, Direction extension, int widthIndex, int heightIndex, int width, int height, float inset,
      float nx, float ny, float nz, float red, float green, float blue, float alpha) {
    float u = (widthIndex + projectedCoordinate(x, y, z, widthDirection, inset)) / width;
    float v = 1.0F - (heightIndex + projectedCoordinate(x, y, z, extension, inset)) / height;
    vertex(vertices, matrix, normalMatrix, x, y, z, u, v, nx, ny, nz, red, green, blue, alpha);
  }

  private static void vertex(VertexConsumer vertices, Matrix4f matrix, Matrix3f normalMatrix, float x, float y, float z, float u, float v,
      float nx, float ny, float nz, float red, float green, float blue, float alpha) {
    vertices.addVertex(matrix, x, y, z)
        .setColor(red, green, blue, alpha)
        .setUv(u, v)
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(LightTexture.FULL_BRIGHT)
        .setNormal(nx, ny, nz);
  }

  private static float projectedCoordinate(float x, float y, float z, Direction direction, float inset) {
    float value = switch (direction) {
      case EAST, WEST -> x;
      case UP, DOWN -> y;
      case SOUTH, NORTH -> z;
    };
    float normalized = inset >= 0.5F ? value : (value - inset) / (1.0F - inset * 2.0F);
    normalized = Math.max(0.0F, Math.min(1.0F, normalized));
    return switch (direction) {
      case EAST, UP, SOUTH -> normalized;
      case WEST, DOWN, NORTH -> 1.0F - normalized;
    };
  }

  static Direction portalWidthDirection(Direction facing, Direction extension) {
    if (facing == Direction.NORTH || facing == Direction.SOUTH) {
      return Direction.EAST;
    }
    if (facing == Direction.WEST || facing == Direction.EAST) {
      return Direction.SOUTH;
    }

    int x = facing.getStepY() * extension.getStepZ() - facing.getStepZ() * extension.getStepY();
    int y = facing.getStepZ() * extension.getStepX() - facing.getStepX() * extension.getStepZ();
    int z = facing.getStepX() * extension.getStepY() - facing.getStepY() * extension.getStepX();
    for (Direction direction : Direction.values()) {
      if (direction.getStepX() == x && direction.getStepY() == y && direction.getStepZ() == z) {
        return direction;
      }
    }
    return Direction.EAST;
  }
}
