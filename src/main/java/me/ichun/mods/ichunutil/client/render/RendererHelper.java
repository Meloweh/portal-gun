package me.ichun.mods.ichunutil.client.render;

import java.util.Random;
import me.ichun.mods.ichunutil.common.iChunUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class RendererHelper {
  private static boolean canUseStencils;
  private static boolean initialized;
  private static boolean initScheduled;
  private static Random lightningRand = new Random();

  public static void init() {
    if (initialized) {
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    if (!mc.isCallingFromMinecraftThread()) {
      if (!initScheduled) {
        initScheduled = true;
        mc.addScheduledTask(RendererHelper::init);
      }
      return;
    }
    initScheduled = false;
    if (mc.getFramebuffer() == null) {
      return;
    }
    canUseStencils = mc.getFramebuffer().isStencilEnabled();
    if (iChunUtil.config.enableStencils == 1 && !canUseStencils) {
      canUseStencils = mc.getFramebuffer().enableStencil();
    }
    initialized = true;
  }

  public static boolean canUseStencils() {
    init();
    return canUseStencils;
  }

  public static Vec3d getCameraPosition(Entity viewer, float partialTicks) {
    return getCameraPosition(viewer, partialTicks, getThirdPersonCameraDistance(viewer, partialTicks));
  }

  public static Vec3d getCameraPosition(Entity viewer, float partialTicks, double thirdPersonDistance) {
    Minecraft mc = Minecraft.getInstance();
    Vec3d position = new Vec3d(viewer.prevPosX + (viewer.posX - viewer.prevPosX) * partialTicks, viewer.prevPosY + (viewer.posY - viewer.prevPosY) * partialTicks + viewer.getEyeHeight(), viewer.prevPosZ + (viewer.posZ - viewer.prevPosZ) * partialTicks);
    if (mc.gameSettings.thirdPersonView > 0) {
      float yaw = viewer.rotationYaw;
      float pitch = viewer.rotationPitch;
      if (mc.gameSettings.thirdPersonView == 2) {
        pitch += 180.0F;
      }
      double offX = (-MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F)) * thirdPersonDistance;
      double offZ = (MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F)) * thirdPersonDistance;
      double offY = -MathHelper.sin(pitch * 0.017453292F) * thirdPersonDistance;
      position = position.add(-offX, -offY, -offZ);
    }
    return position;
  }

  public static double getThirdPersonCameraDistance(Entity viewer, float partialTicks) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.gameSettings.thirdPersonView <= 0) {
      return 0.0D;
    }

    double distance = mc.entityRenderer.thirdPersonDistancePrev + (mc.entityRenderer.thirdPersonDistance - mc.entityRenderer.thirdPersonDistancePrev) * partialTicks;
    if (mc.gameSettings.debugCamEnable) {
      return distance;
    }

    double x = viewer.prevPosX + (viewer.posX - viewer.prevPosX) * partialTicks;
    double y = viewer.prevPosY + (viewer.posY - viewer.prevPosY) * partialTicks + viewer.getEyeHeight();
    double z = viewer.prevPosZ + (viewer.posZ - viewer.prevPosZ) * partialTicks;
    Vec3d eye = new Vec3d(x, y, z);
    float yaw = viewer.rotationYaw;
    float pitch = viewer.rotationPitch;
    if (mc.gameSettings.thirdPersonView == 2) {
      pitch += 180.0F;
    }
    double offX = (-MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F)) * distance;
    double offZ = (MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F)) * distance;
    double offY = -MathHelper.sin(pitch * 0.017453292F) * distance;
    for (int i = 0; i < 8; i++) {
      float sx = ((i & 1) * 2 - 1) * 0.1F;
      float sy = ((i >> 1 & 1) * 2 - 1) * 0.1F;
      float sz = ((i >> 2 & 1) * 2 - 1) * 0.1F;
      RayTraceResult trace = mc.world.rayTraceBlocks(new Vec3d(x + sx, y + sy, z + sz), new Vec3d(x - offX + sx + sz, y - offY + sy, z - offZ + sz));
      if (trace != null) {
        double hitDistance = trace.hitVec.distanceTo(eye);
        if (hitDistance < distance) {
          distance = hitDistance;
        }
      }
    }
    return distance;
  }

  public static void renderLighting(double x, double y, double z, int randSeed, int bends, int spread, double heightOfBend, int layerCount, double layerSize, float intensity, int clr) {
    float r = (clr >> 16 & 255) / 255.0F;
    float g = (clr >> 8 & 255) / 255.0F;
    float b = (clr & 255) / 255.0F;
    Tessellator tessellator = Tessellator.getInstance();
    BufferBuilder buffer = tessellator.getBuffer();
    GlStateManager.disableTexture2D();
    GlStateManager.disableLighting();
    GlStateManager.enableBlend();
    GlStateManager.blendFunc(770, 1);
    double[] offsetsX = new double[bends];
    double[] offsetsZ = new double[bends];
    double runningX = 0.0D;
    double runningZ = 0.0D;
    lightningRand.setSeed(randSeed);
    for (int i = bends - 1; i >= 0; i--) {
      offsetsX[i] = runningX;
      offsetsZ[i] = runningZ;
      runningX += lightningRand.nextInt(spread * 2 + 1) - spread;
      runningZ += lightningRand.nextInt(spread * 2 + 1) - spread;
    }
    for (int layer = 0; layer < layerCount; layer++) {
      Random random = new Random(randSeed);
      for (int i = bends - 1; i >= 0; i--) {
        double prevX = runningX;
        double prevZ = runningZ;
        runningX += random.nextInt(spread * 2 + 1) - spread;
        runningZ += random.nextInt(spread * 2 + 1) - spread;
        if (i == 0) {
          runningX = 0.0D;
          runningZ = 0.0D;
        }
        buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        double sizeA = (0.1D + layer * layerSize) * (i * 0.1D + 0.5D);
        double sizeB = (0.1D + layer * layerSize) * ((i - 1) * 0.1D + 0.5D);
        for (int j = 0; j < 5; j++) {
          double x1 = x + 0.5D - sizeA;
          double z1 = z + 0.5D - sizeA;
          if (j == 1 || j == 2) x1 += sizeA * 2.0D;
          if (j == 2 || j == 3) z1 += sizeA * 2.0D;
          double x2 = x + 0.5D - sizeB;
          double z2 = z + 0.5D - sizeB;
          if (j == 1 || j == 2) x2 += sizeB * 2.0D;
          if (j == 2 || j == 3) z2 += sizeB * 2.0D;
          buffer.pos(x2 + runningX, y + i * heightOfBend, z2 + runningZ).color(r * intensity, g * intensity, b * intensity, 0.3F).endVertex();
          buffer.pos(x1 + prevX, y + (i + 1) * heightOfBend, z1 + prevZ).color(r * intensity, g * intensity, b * intensity, 0.3F).endVertex();
        }
        tessellator.draw();
      }
    }
    GlStateManager.disableBlend();
    GlStateManager.enableLighting();
    GlStateManager.enableTexture2D();
  }

  public static void setColorFromInt(int color) {
    setColorFromInt(color, 1.0F);
  }

  public static void setColorFromInt(int color, float alpha) {
    GlStateManager.color4f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, alpha);
  }

  public static void drawTextureOnScreen(ResourceLocation resource, double posX, double posY, double width, double height, double zLevel) {
    Minecraft.getInstance().getTextureManager().bindTexture(resource);
    drawOnScreen(posX, posY, width, height, zLevel);
  }

  public static void drawOnScreen(double posX, double posY, double width, double height, double zLevel) {
    Tessellator tessellator = Tessellator.getInstance();
    BufferBuilder buffer = tessellator.getBuffer();
    buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
    buffer.pos(posX, posY + height, zLevel).tex(0.0D, 1.0D).endVertex();
    buffer.pos(posX + width, posY + height, zLevel).tex(1.0D, 1.0D).endVertex();
    buffer.pos(posX + width, posY, zLevel).tex(1.0D, 0.0D).endVertex();
    buffer.pos(posX, posY, zLevel).tex(0.0D, 0.0D).endVertex();
    tessellator.draw();
  }
}
