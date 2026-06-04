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
  private static final ResourceLocation OPEN_TEXTURE = new ResourceLocation(PortalGunMod.MOD_ID, "textures/block/portalopen.png");
  private static final ResourceLocation OUTLINE_TEXTURE = new ResourceLocation(PortalGunMod.MOD_ID, "textures/block/portaloutlinefancy.png");
  private static final float EDGE_INSET = 0.02F;
  private static final float SURFACE_EPSILON = 0.004F;

  public PortalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(PortalBlockEntity portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
    int colour = portal.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;

    VertexConsumer open = buffer.getBuffer(RenderType.entityTranslucentEmissive(OPEN_TEXTURE));
    drawPlane(open, poseStack.last(), portal.getFacing(), EDGE_INSET, red, green, blue, 0.82F);

    VertexConsumer outline = buffer.getBuffer(RenderType.entityTranslucentEmissive(OUTLINE_TEXTURE));
    drawPlane(outline, poseStack.last(), portal.getFacing(), 0.0F, red, green, blue, 1.0F);
  }

  @Override
  public boolean shouldRenderOffScreen(PortalBlockEntity portal) {
    return true;
  }

  @Override
  public int getViewDistance() {
    return 96;
  }

  private static void drawPlane(VertexConsumer vertices, PoseStack.Pose pose, Direction facing, float inset, float red, float green, float blue, float alpha) {
    float min = inset;
    float max = 1.0F - inset;
    float low = SURFACE_EPSILON;
    float high = 1.0F - SURFACE_EPSILON;

    switch (facing) {
      case NORTH -> drawDoubleSidedQuad(vertices, pose, facing, max, min, high, min, min, high, min, max, high, max, max, high, red, green, blue, alpha);
      case SOUTH -> drawDoubleSidedQuad(vertices, pose, facing, min, min, low, max, min, low, max, max, low, min, max, low, red, green, blue, alpha);
      case WEST -> drawDoubleSidedQuad(vertices, pose, facing, high, min, min, high, min, max, high, max, max, high, max, min, red, green, blue, alpha);
      case EAST -> drawDoubleSidedQuad(vertices, pose, facing, low, min, max, low, min, min, low, max, min, low, max, max, red, green, blue, alpha);
      case UP -> drawDoubleSidedQuad(vertices, pose, facing, min, low, max, max, low, max, max, low, min, min, low, min, red, green, blue, alpha);
      case DOWN -> drawDoubleSidedQuad(vertices, pose, facing, min, high, min, max, high, min, max, high, max, min, high, max, red, green, blue, alpha);
    }
  }

  private static void drawDoubleSidedQuad(VertexConsumer vertices, PoseStack.Pose pose, Direction facing,
      float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4,
      float red, float green, float blue, float alpha) {
    Matrix4f matrix = pose.pose();
    Matrix3f normalMatrix = pose.normal();
    float nx = facing.getStepX();
    float ny = facing.getStepY();
    float nz = facing.getStepZ();

    vertex(vertices, matrix, normalMatrix, x1, y1, z1, 0.0F, 1.0F, nx, ny, nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x2, y2, z2, 1.0F, 1.0F, nx, ny, nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x3, y3, z3, 1.0F, 0.0F, nx, ny, nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x4, y4, z4, 0.0F, 0.0F, nx, ny, nz, red, green, blue, alpha);

    vertex(vertices, matrix, normalMatrix, x4, y4, z4, 0.0F, 0.0F, -nx, -ny, -nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x3, y3, z3, 1.0F, 0.0F, -nx, -ny, -nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x2, y2, z2, 1.0F, 1.0F, -nx, -ny, -nz, red, green, blue, alpha);
    vertex(vertices, matrix, normalMatrix, x1, y1, z1, 0.0F, 1.0F, -nx, -ny, -nz, red, green, blue, alpha);
  }

  private static void vertex(VertexConsumer vertices, Matrix4f matrix, Matrix3f normalMatrix, float x, float y, float z, float u, float v,
      float nx, float ny, float nz, float red, float green, float blue, float alpha) {
    vertices.vertex(matrix, x, y, z)
        .color(red, green, blue, alpha)
        .uv(u, v)
        .overlayCoords(OverlayTexture.NO_OVERLAY)
        .uv2(LightTexture.FULL_BRIGHT)
        .normal(normalMatrix, nx, ny, nz)
        .endVertex();
  }
}
