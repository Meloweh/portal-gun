package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.block.SpringPlatformBlock;
import github.meloweh.portalgun.blockentity.SpringPlatformBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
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
  private static final int BLACK = 0x151515;
  private static final int DARK_GREY = 0x282828;
  private static final int MID_GREY = 0x414141;
  private static final int WHITE = 0xF4F4F4;
  private static final int CYAN = 0x00F4F4;
  private static final float LAUNCH_ANIMATION_TICKS = 12.0F;
  private static final float LAUNCH_LIFT = 0.34F;

  public SpringPlatformBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(SpringPlatformBlockEntity springPlatform, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
      int packedOverlay) {
    BlockState state = springPlatform.getBlockState();
    if (!(state.getBlock() instanceof SpringPlatformBlock)) {
      return;
    }

    OrientedFrame frame = OrientedFrame.forState(state);
    VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEXTURE));
    PoseStack.Pose pose = poseStack.last();
    float lift = launchLift(springPlatform, partialTick);

    renderBox(vertices, pose, frame, 0.03F, 0.00F, 0.10F, 0.97F, 0.08F, 1.00F, BLACK, packedLight);
    renderBox(vertices, pose, frame, 0.00F, 0.00F, 0.00F, 1.00F, 0.10F, 0.18F, WHITE, packedLight);
    renderBox(vertices, pose, frame, 0.05F, 0.08F, 0.18F, 0.95F, 0.11F, 0.98F, DARK_GREY, packedLight);
    renderBox(vertices, pose, frame, 0.10F, 0.00F, 0.93F, 0.90F, 0.08F, 1.00F, MID_GREY, packedLight);

    float liftedBottom = 0.11F + lift;
    float liftedTop = 0.23F + lift;
    renderBox(vertices, pose, frame, 0.27F, liftedBottom, 0.26F, 0.39F, liftedTop, 0.78F, MID_GREY, packedLight);
    renderBox(vertices, pose, frame, 0.61F, liftedBottom, 0.26F, 0.73F, liftedTop, 0.78F, MID_GREY, packedLight);
    renderBox(vertices, pose, frame, 0.39F, 0.12F + lift, 0.80F, 0.61F, 0.145F + lift, 0.98F, CYAN, LightTexture.FULL_BRIGHT);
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

  private static void renderBox(VertexConsumer vertices, PoseStack.Pose pose, OrientedFrame frame, float minX, float minY, float minZ, float maxX,
      float maxY, float maxZ, int colour, int packedLight) {
    Vec3 p000 = frame.point(minX, minY, minZ);
    Vec3 p001 = frame.point(minX, minY, maxZ);
    Vec3 p010 = frame.point(minX, maxY, minZ);
    Vec3 p011 = frame.point(minX, maxY, maxZ);
    Vec3 p100 = frame.point(maxX, minY, minZ);
    Vec3 p101 = frame.point(maxX, minY, maxZ);
    Vec3 p110 = frame.point(maxX, maxY, minZ);
    Vec3 p111 = frame.point(maxX, maxY, maxZ);

    quad(vertices, pose, p000, p100, p110, p010, frame.zAxis().scale(-1.0D), colour, packedLight);
    quad(vertices, pose, p001, p011, p111, p101, frame.zAxis(), colour, packedLight);
    quad(vertices, pose, p000, p010, p011, p001, frame.xAxis().scale(-1.0D), colour, packedLight);
    quad(vertices, pose, p100, p101, p111, p110, frame.xAxis(), colour, packedLight);
    quad(vertices, pose, p000, p001, p101, p100, frame.normal().scale(-1.0D), colour, packedLight);
    quad(vertices, pose, p010, p110, p111, p011, frame.normal(), colour, packedLight);
  }

  private static void quad(VertexConsumer vertices, PoseStack.Pose pose, Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4, Vec3 normal, int colour,
      int packedLight) {
    vertex(vertices, pose, p1, 0.0F, 1.0F, normal, colour, packedLight);
    vertex(vertices, pose, p2, 1.0F, 1.0F, normal, colour, packedLight);
    vertex(vertices, pose, p3, 1.0F, 0.0F, normal, colour, packedLight);
    vertex(vertices, pose, p4, 0.0F, 0.0F, normal, colour, packedLight);
  }

  private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, Vec3 point, float u, float v, Vec3 normal, int colour, int packedLight) {
    Matrix4f matrix = pose.pose();
    vertices.addVertex(matrix, (float)point.x, (float)point.y, (float)point.z)
        .setColor((colour >> 16) & 0xFF, (colour >> 8) & 0xFF, colour & 0xFF, 0xFF)
        .setUv(u, v)
        .setOverlay(0)
        .setLight(packedLight)
        .setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
  }

  private record OrientedFrame(Vec3 xAxis, Vec3 normal, Vec3 zAxis) {
    private static OrientedFrame forState(BlockState state) {
      Direction normalDirection = state.getValue(SpringPlatformBlock.FACING);
      Direction pairDirection = state.getValue(SpringPlatformBlock.SECONDARY)
          ? state.getValue(SpringPlatformBlock.PAIR_DIRECTION).getOpposite()
          : state.getValue(SpringPlatformBlock.PAIR_DIRECTION);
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
