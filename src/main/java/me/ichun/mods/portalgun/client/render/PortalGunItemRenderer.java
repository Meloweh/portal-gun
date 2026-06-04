package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.client.model.PortalGunModel;
import me.ichun.mods.portalgun.item.PortalGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class PortalGunItemRenderer extends BlockEntityWithoutLevelRenderer {
  private static final ResourceLocation PORTAL_GUN_TEXTURE = new ResourceLocation(PortalGunMod.MOD_ID, "textures/model/pg.png");
  private static final ResourceLocation PORTAL_GUN_GLOW_TEXTURE = new ResourceLocation(PortalGunMod.MOD_ID, "textures/model/pg_glow.png");

  private final PortalGunModel model = new PortalGunModel();

  public PortalGunItemRenderer() {
    super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
  }

  @Override
  public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
    poseStack.pushPose();
    applyDisplayTransform(displayContext, poseStack);

    VertexConsumer base = bufferSource.getBuffer(RenderType.entityCutoutNoCull(PORTAL_GUN_TEXTURE));
    int overlay = packedOverlay == 0 ? OverlayTexture.NO_OVERLAY : packedOverlay;
    this.model.renderBase(poseStack, base, packedLight, overlay);
    this.model.renderBarrel(poseStack, base, packedLight, overlay);
    this.model.renderClaw(0.0F, true, poseStack, base, packedLight, overlay);

    float[] color = getCoreColor(stack);
    VertexConsumer glow = bufferSource.getBuffer(RenderType.eyes(PORTAL_GUN_GLOW_TEXTURE));
    this.model.renderCore(poseStack, glow, LightTexture.FULL_BRIGHT, overlay, color[0], color[1], color[2], 1.0F);
    this.model.renderIndicator(poseStack, glow, LightTexture.FULL_BRIGHT, overlay, color[0], color[1], color[2], 1.0F);

    VertexConsumer tube = bufferSource.getBuffer(RenderType.itemEntityTranslucentCull(PORTAL_GUN_GLOW_TEXTURE));
    this.model.renderTube(poseStack, tube, packedLight, overlay);

    poseStack.popPose();
  }

  private static void applyDisplayTransform(ItemDisplayContext displayContext, PoseStack poseStack) {
    poseStack.translate(0.5F, 0.5F, 0.5F);

    switch (displayContext) {
      case GUI -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(37.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-56.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(1.0F));
        poseStack.translate(0.0F, 0.2F, -0.25F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
      case FIRST_PERSON_LEFT_HAND -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(17.6F));
        poseStack.mulPose(Axis.YP.rotationDegrees(92.9F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-8.0F));
        poseStack.translate(-0.07F, 0.48F, 0.06F);
        poseStack.scale(0.32F, 0.5F, 0.5F);
      }
      case FIRST_PERSON_RIGHT_HAND -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(3.8F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-95.9F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-7.0F));
        poseStack.translate(-0.03F, 0.46F, 0.06F);
        poseStack.scale(0.32F, 0.5F, 0.5F);
      }
      case THIRD_PERSON_LEFT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.translate(0.0F, 0.23F, -0.25F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
      case THIRD_PERSON_RIGHT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.translate(0.0F, 0.23F, -0.25F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
      case GROUND -> {
        poseStack.mulPose(Axis.ZP.rotationDegrees(-30.0F));
        poseStack.translate(0.08F, 0.28F, 0.0F);
        poseStack.scale(0.13F, 0.13F, 0.13F);
      }
      case FIXED, HEAD, NONE -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(37.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-56.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(1.0F));
        poseStack.translate(0.0F, 0.2F, -0.25F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
    }

    poseStack.scale(-1.0F, -1.0F, 1.0F);
  }

  private static float[] getCoreColor(ItemStack stack) {
    CompoundTag tag = stack.getTag();
    boolean lastFiredBlue = tag == null || tag.getBoolean("lastFired");
    int color = PortalGunItem.getPortalColour(stack, lastFiredBlue);
    return new float[] {
        ((color >> 16) & 0xFF) / 255.0F,
        ((color >> 8) & 0xFF) / 255.0F,
        (color & 0xFF) / 255.0F
    };
  }
}
