package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Random;
import github.meloweh.portalgun.PortalGunMod;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class MoonDimensionEffects extends DimensionSpecialEffects {
  private static final ResourceLocation EARTH_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/environment/earth.png");
  private static final Star[] STARS = createStars();

  public MoonDimensionEffects() {
    super(Float.NaN, true, SkyType.NORMAL, false, false);
  }

  @Override
  public Vec3 getBrightnessDependentFogColor(Vec3 colour, float brightness) {
    return colour.scale(0.08D);
  }

  @Override
  public boolean isFoggyAt(int x, int z) {
    return false;
  }

  @Override
  public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelViewMatrix, Camera camera, Matrix4f projectionMatrix,
      boolean isFoggy, Runnable setupFog) {
    setupFog.run();
    if (isFoggy) {
      return true;
    }

    PoseStack poseStack = new PoseStack();
    poseStack.mulPose(modelViewMatrix);
    RenderSystem.depthMask(false);
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.disableCull();

    renderSkybox(poseStack, projectionMatrix);
    renderStars(poseStack, projectionMatrix);
    renderEarth(poseStack, projectionMatrix);

    RenderSystem.enableCull();
    RenderSystem.disableBlend();
    RenderSystem.depthMask(true);
    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    return true;
  }

  private static void renderSkybox(PoseStack poseStack, Matrix4f projectionMatrix) {
    RenderSystem.setShader(GameRenderer::getPositionColorShader);
    Matrix4f matrix = poseStack.last().pose();
    BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    addFace(buffer, matrix, -100.0F, -100.0F, -100.0F, -100.0F, -100.0F, 100.0F, 100.0F, -100.0F, 100.0F, 100.0F, -100.0F, -100.0F, 0.0F);
    addFace(buffer, matrix, -100.0F, 100.0F, -100.0F, 100.0F, 100.0F, -100.0F, 100.0F, 100.0F, 100.0F, -100.0F, 100.0F, 100.0F, 1.0F);
    addFace(buffer, matrix, -100.0F, -100.0F, -100.0F, 100.0F, -100.0F, -100.0F, 100.0F, 100.0F, -100.0F, -100.0F, 100.0F, -100.0F, 0.55F);
    addFace(buffer, matrix, -100.0F, -100.0F, 100.0F, -100.0F, 100.0F, 100.0F, 100.0F, 100.0F, 100.0F, 100.0F, -100.0F, 100.0F, 0.55F);
    addFace(buffer, matrix, -100.0F, -100.0F, -100.0F, -100.0F, 100.0F, -100.0F, -100.0F, 100.0F, 100.0F, -100.0F, -100.0F, 100.0F, 0.45F);
    addFace(buffer, matrix, 100.0F, -100.0F, -100.0F, 100.0F, -100.0F, 100.0F, 100.0F, 100.0F, 100.0F, 100.0F, 100.0F, -100.0F, 0.45F);
    BufferUploader.drawWithShader(buffer.buildOrThrow());
  }

  private static void addFace(BufferBuilder buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2,
      float x3, float y3, float z3, float x4, float y4, float z4, float brightness) {
    float r = 0.003F + brightness * 0.006F;
    float g = 0.004F + brightness * 0.007F;
    float b = 0.010F + brightness * 0.020F;
    buffer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, 1.0F);
    buffer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, 1.0F);
    buffer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, 1.0F);
    buffer.addVertex(matrix, x4, y4, z4).setColor(r, g, b, 1.0F);
  }

  private static void renderStars(PoseStack poseStack, Matrix4f projectionMatrix) {
    RenderSystem.setShader(GameRenderer::getPositionColorShader);
    Matrix4f matrix = poseStack.last().pose();
    BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    for (Star star : STARS) {
      addStar(buffer, matrix, star);
    }
    BufferUploader.drawWithShader(buffer.buildOrThrow());
  }

  private static void addStar(BufferBuilder buffer, Matrix4f matrix, Star star) {
    float x1 = star.x - star.rightX * star.size - star.upX * star.size;
    float y1 = star.y - star.rightY * star.size - star.upY * star.size;
    float z1 = star.z - star.rightZ * star.size - star.upZ * star.size;
    float x2 = star.x + star.rightX * star.size - star.upX * star.size;
    float y2 = star.y + star.rightY * star.size - star.upY * star.size;
    float z2 = star.z + star.rightZ * star.size - star.upZ * star.size;
    float x3 = star.x + star.rightX * star.size + star.upX * star.size;
    float y3 = star.y + star.rightY * star.size + star.upY * star.size;
    float z3 = star.z + star.rightZ * star.size + star.upZ * star.size;
    float x4 = star.x - star.rightX * star.size + star.upX * star.size;
    float y4 = star.y - star.rightY * star.size + star.upY * star.size;
    float z4 = star.z - star.rightZ * star.size + star.upZ * star.size;
    buffer.addVertex(matrix, x1, y1, z1).setColor(star.brightness, star.brightness, star.brightness, star.brightness);
    buffer.addVertex(matrix, x2, y2, z2).setColor(star.brightness, star.brightness, star.brightness, star.brightness);
    buffer.addVertex(matrix, x3, y3, z3).setColor(star.brightness, star.brightness, star.brightness, star.brightness);
    buffer.addVertex(matrix, x4, y4, z4).setColor(star.brightness, star.brightness, star.brightness, star.brightness);
  }

  private static void renderEarth(PoseStack poseStack, Matrix4f projectionMatrix) {
    RenderSystem.setShader(GameRenderer::getPositionTexShader);
    RenderSystem.setShaderTexture(0, EARTH_TEXTURE);
    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    Matrix4f matrix = poseStack.last().pose();
    float size = 12.0F;
    float y = 96.0F;
    BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
    buffer.addVertex(matrix, -size, y, -size).setUv(0.0F, 0.0F);
    buffer.addVertex(matrix, size, y, -size).setUv(1.0F, 0.0F);
    buffer.addVertex(matrix, size, y, size).setUv(1.0F, 1.0F);
    buffer.addVertex(matrix, -size, y, size).setUv(0.0F, 1.0F);
    BufferUploader.drawWithShader(buffer.buildOrThrow());
  }

  private static Star[] createStars() {
    Random random = new Random(19840121L);
    Star[] stars = new Star[520];
    int index = 0;
    while (index < stars.length) {
      double x = random.nextDouble() * 2.0D - 1.0D;
      double y = random.nextDouble() * 2.0D - 1.0D;
      double z = random.nextDouble() * 2.0D - 1.0D;
      double length = Math.sqrt(x * x + y * y + z * z);
      if (length < 0.01D) {
        continue;
      }
      x /= length;
      y /= length;
      z /= length;

      double rightX = -z;
      double rightY = 0.0D;
      double rightZ = x;
      double rightLength = Math.sqrt(rightX * rightX + rightZ * rightZ);
      if (rightLength < 0.01D) {
        rightX = 1.0D;
        rightY = 0.0D;
        rightZ = 0.0D;
        rightLength = 1.0D;
      }
      rightX /= rightLength;
      rightY /= rightLength;
      rightZ /= rightLength;

      double upX = y * rightZ - z * rightY;
      double upY = z * rightX - x * rightZ;
      double upZ = x * rightY - y * rightX;
      double upLength = Math.sqrt(upX * upX + upY * upY + upZ * upZ);
      upX /= upLength;
      upY /= upLength;
      upZ /= upLength;

      float distance = 92.0F + random.nextFloat() * 7.0F;
      float size = 0.07F + random.nextFloat() * 0.16F;
      float brightness = 0.42F + random.nextFloat() * 0.58F;
      stars[index++] = new Star((float)x * distance, (float)y * distance, (float)z * distance, (float)rightX, (float)rightY,
          (float)rightZ, (float)upX, (float)upY, (float)upZ, size, brightness);
    }
    return stars;
  }

  private record Star(float x, float y, float z, float rightX, float rightY, float rightZ, float upX, float upY, float upZ,
                      float size, float brightness) {}
}
