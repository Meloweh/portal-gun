package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.block.SpringPlatformBlock;
import github.meloweh.portalgun.blockentity.SpringPlatformBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class SpringPlatformBlockEntityRenderer implements BlockEntityRenderer<SpringPlatformBlockEntity> {
  private static final ResourceLocation WHITE_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/spring_platform_white.png");
  private static final ResourceLocation LOWER_POWERED_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/spring_platform/lower_powered.png");
  private static final ResourceLocation UPPER_POWERED_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/spring_platform/upper_powered.png");
  private static final ResourceLocation LOWER_UNPOWERED_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/spring_platform/lower_unpowered.png");
  private static final ResourceLocation UPPER_UNPOWERED_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/spring_platform/upper_unpowered.png");
  private static final ResourceLocation POLE_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID,
      "textures/block/spring_platform/pole.png");
  private static final float PIXEL = 1.0F / 16.0F;
  private static final float PLATE_THICKNESS = PIXEL;
  private static final float LAUNCH_ANIMATION_TICKS = 6.0F;
  private static final float LAUNCH_LIFT = 6.0F * PIXEL;
  private static final float POLE_MIN = 7.0F * PIXEL;
  private static final float POLE_MAX = 9.0F * PIXEL;
  private static final float POLE_U_MIN = 4.0F * PIXEL;
  private static final float POLE_U_MAX = 12.0F * PIXEL;
  private static final int WHITE = 0xFFFFFFFF;
  private static final int PLATE_SIDE = 0xFF4E5557;
  private static final String[] LOWER_MASK = {
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "...##########...",
      "....########....",
      ".....######.....",
      "......####......"
  };
  private static final String[] UPPER_MASK = {
      "......####......",
      "......####......",
      "......####......",
      ".....######.....",
      "....########....",
      "...##########...",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############..",
      "..############.."
  };

  public SpringPlatformBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(SpringPlatformBlockEntity springPlatform, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
      int packedOverlay) {
    BlockState state = springPlatform.getBlockState();
    if (!(state.getBlock() instanceof SpringPlatformBlock)) {
      return;
    }

    OrientedFrame frame = OrientedFrame.forState(state);
    PoseStack.Pose pose = poseStack.last();
    float lift = launchLift(springPlatform, partialTick);
    boolean powered = state.hasProperty(SpringPlatformBlock.POWERED) && state.getValue(SpringPlatformBlock.POWERED);
    boolean secondary = state.getValue(SpringPlatformBlock.SECONDARY);
    ResourceLocation plateTexture = plateTexture(powered, secondary);
    String[] plateMask = secondary ? UPPER_MASK : LOWER_MASK;

    VertexConsumer plateVertices = buffer.getBuffer(RenderType.entityCutoutNoCull(plateTexture));
    renderPlateFaces(plateVertices, pose, frame, lift, lift + PLATE_THICKNESS, packedLight);

    VertexConsumer sideVertices = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEXTURE));
    renderPlateSides(sideVertices, pose, frame, plateMask, secondary, lift, lift + PLATE_THICKNESS, packedLight);

    VertexConsumer poleVertices = buffer.getBuffer(RenderType.entityCutoutNoCull(POLE_TEXTURE));
    renderPoleSides(poleVertices, pose, frame, POLE_MIN, 0.0F, POLE_MIN, POLE_MAX, lift + PLATE_THICKNESS, POLE_MAX,
        packedLight);
  }

  private static ResourceLocation plateTexture(boolean powered, boolean secondary) {
    if (powered) {
      return secondary ? UPPER_POWERED_TEXTURE : LOWER_POWERED_TEXTURE;
    }
    return secondary ? UPPER_UNPOWERED_TEXTURE : LOWER_UNPOWERED_TEXTURE;
  }

  private static float launchLift(SpringPlatformBlockEntity springPlatform, float partialTick) {
    Level level = springPlatform.getLevel();
    if (level == null || springPlatform.getLaunchGameTime() == Long.MIN_VALUE) {
      return 0.0F;
    }

    float age = (level.getGameTime() - springPlatform.getLaunchGameTime()) + partialTick;
    if (age < 0.0F || age > LAUNCH_ANIMATION_TICKS) {
      return 0.0F;
    }
    return Mth.sin((age / LAUNCH_ANIMATION_TICKS) * Mth.PI) * LAUNCH_LIFT;
  }

  private static void renderPlateFaces(VertexConsumer vertices, PoseStack.Pose pose, OrientedFrame frame, float minY, float maxY,
      int packedLight) {
    Vec3 p000 = frame.point(0.0F, minY, 0.0F);
    Vec3 p001 = frame.point(0.0F, minY, 1.0F);
    Vec3 p010 = frame.point(0.0F, maxY, 0.0F);
    Vec3 p011 = frame.point(0.0F, maxY, 1.0F);
    Vec3 p100 = frame.point(1.0F, minY, 0.0F);
    Vec3 p101 = frame.point(1.0F, minY, 1.0F);
    Vec3 p110 = frame.point(1.0F, maxY, 0.0F);
    Vec3 p111 = frame.point(1.0F, maxY, 1.0F);

    quad(vertices, pose, p010, p110, p111, p011, frame.normal(), packedLight, WHITE);
  }

  private static void renderPlateSides(VertexConsumer vertices, PoseStack.Pose pose, OrientedFrame frame, String[] mask, boolean secondary,
      float minY, float maxY, int packedLight) {
    for (int row = 0; row < 16; row++) {
      for (int column = 0; column < 16; column++) {
        if (!isOpaque(mask, row, column)) {
          continue;
        }

        float minX = column * PIXEL;
        float maxX = (column + 1) * PIXEL;
        float minZ = 1.0F - ((row + 1) * PIXEL);
        float maxZ = 1.0F - (row * PIXEL);

        if (!isOpaque(mask, row, column - 1)) {
          renderXSide(vertices, pose, frame, minX, minY, minZ, maxY, maxZ, frame.xAxis().scale(-1.0D), packedLight);
        }
        if (!isOpaque(mask, row, column + 1)) {
          renderXSide(vertices, pose, frame, maxX, minY, minZ, maxY, maxZ, frame.xAxis(), packedLight);
        }
        if (!isOpaque(mask, row - 1, column) && secondary) {
          renderZSide(vertices, pose, frame, minX, minY, maxZ, maxX, maxY, frame.zAxis(), packedLight);
        }
        if (!isOpaque(mask, row + 1, column) && !secondary) {
          renderZSide(vertices, pose, frame, minX, minY, minZ, maxX, maxY, frame.zAxis().scale(-1.0D), packedLight);
        }
      }
    }
  }

  private static boolean isOpaque(String[] mask, int row, int column) {
    return row >= 0 && row < 16 && column >= 0 && column < 16 && mask[row].charAt(column) == '#';
  }

  private static void renderXSide(VertexConsumer vertices, PoseStack.Pose pose, OrientedFrame frame, float x, float minY, float minZ, float maxY,
      float maxZ, Vec3 normal, int packedLight) {
    Vec3 p00 = frame.point(x, minY, minZ);
    Vec3 p01 = frame.point(x, minY, maxZ);
    Vec3 p10 = frame.point(x, maxY, minZ);
    Vec3 p11 = frame.point(x, maxY, maxZ);
    quad(vertices, pose, p00, p01, p11, p10, normal, packedLight, PLATE_SIDE);
  }

  private static void renderZSide(VertexConsumer vertices, PoseStack.Pose pose, OrientedFrame frame, float minX, float minY, float z, float maxX,
      float maxY, Vec3 normal, int packedLight) {
    Vec3 p00 = frame.point(minX, minY, z);
    Vec3 p01 = frame.point(maxX, minY, z);
    Vec3 p10 = frame.point(minX, maxY, z);
    Vec3 p11 = frame.point(maxX, maxY, z);
    quad(vertices, pose, p00, p01, p11, p10, normal, packedLight, PLATE_SIDE);
  }

  private static void renderPoleSides(VertexConsumer vertices, PoseStack.Pose pose, OrientedFrame frame, float minX, float minY, float minZ,
      float maxX, float maxY, float maxZ, int packedLight) {
    Vec3 p000 = frame.point(minX, minY, minZ);
    Vec3 p001 = frame.point(minX, minY, maxZ);
    Vec3 p010 = frame.point(minX, maxY, minZ);
    Vec3 p011 = frame.point(minX, maxY, maxZ);
    Vec3 p100 = frame.point(maxX, minY, minZ);
    Vec3 p101 = frame.point(maxX, minY, maxZ);
    Vec3 p110 = frame.point(maxX, maxY, minZ);
    Vec3 p111 = frame.point(maxX, maxY, maxZ);

    quad(vertices, pose, p000, p100, p110, p010, frame.zAxis().scale(-1.0D), packedLight, WHITE, POLE_U_MIN, 1.0F, POLE_U_MAX,
        1.0F, POLE_U_MAX, 0.0F, POLE_U_MIN, 0.0F);
    quad(vertices, pose, p001, p011, p111, p101, frame.zAxis(), packedLight, WHITE, POLE_U_MIN, 1.0F, POLE_U_MIN, 0.0F,
        POLE_U_MAX, 0.0F, POLE_U_MAX, 1.0F);
    quad(vertices, pose, p000, p010, p011, p001, frame.xAxis().scale(-1.0D), packedLight, WHITE, POLE_U_MIN, 1.0F, POLE_U_MIN,
        0.0F, POLE_U_MAX, 0.0F, POLE_U_MAX, 1.0F);
    quad(vertices, pose, p100, p101, p111, p110, frame.xAxis(), packedLight, WHITE, POLE_U_MIN, 1.0F, POLE_U_MAX, 1.0F,
        POLE_U_MAX, 0.0F, POLE_U_MIN, 0.0F);
  }

  private static void quad(VertexConsumer vertices, PoseStack.Pose pose, Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4, Vec3 normal, int packedLight,
      int colour) {
    quad(vertices, pose, p1, p2, p3, p4, normal, packedLight, colour, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F);
  }

  private static void quad(VertexConsumer vertices, PoseStack.Pose pose, Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4, Vec3 normal, int packedLight,
      int colour, float u1, float v1, float u2, float v2, float u3, float v3, float u4, float v4) {
    vertex(vertices, pose, p1, u1, v1, normal, packedLight, colour);
    vertex(vertices, pose, p2, u2, v2, normal, packedLight, colour);
    vertex(vertices, pose, p3, u3, v3, normal, packedLight, colour);
    vertex(vertices, pose, p4, u4, v4, normal, packedLight, colour);
  }

  private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, Vec3 point, float u, float v, Vec3 normal, int packedLight,
      int colour) {
    Matrix4f matrix = pose.pose();
    vertices.addVertex(matrix, (float)point.x, (float)point.y, (float)point.z)
        .setColor((colour >> 16) & 0xFF, (colour >> 8) & 0xFF, colour & 0xFF, (colour >> 24) & 0xFF)
        .setUv(u, v)
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(packedLight)
        .setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
  }

  private record OrientedFrame(Vec3 xAxis, Vec3 normal, Vec3 zAxis) {
    private static OrientedFrame forState(BlockState state) {
      Direction normalDirection = state.getValue(SpringPlatformBlock.FACING);
      Direction pairDirection = state.getValue(SpringPlatformBlock.PAIR_DIRECTION);
      Vec3 normal = axis(normalDirection);
      Vec3 zAxis = axis(pairDirection);
      Vec3 xAxis = zAxis.cross(normal);
      return new OrientedFrame(xAxis, normal, zAxis);
    }

    private Vec3 point(float x, float y, float z) {
      return new Vec3(0.5D, 0.5D, 0.5D)
          .add(xAxis.scale(x - 0.5D))
          .add(normal.scale(y - 0.5D))
          .add(zAxis.scale(z - 0.5D));
    }

    private static Vec3 axis(Direction direction) {
      return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }
  }
}
