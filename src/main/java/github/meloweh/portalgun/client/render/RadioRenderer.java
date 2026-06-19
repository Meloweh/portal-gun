package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.model.RadioModel;
import github.meloweh.portalgun.entity.RadioEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class RadioRenderer extends EntityRenderer<RadioEntity> {
  private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      PortalGunMod.MOD_ID, "textures/entity/radio.png");

  private final RadioModel model;

  public RadioRenderer(EntityRendererProvider.Context context) {
    super(context);
    model = new RadioModel(context.bakeLayer(RadioModel.LAYER));
    shadowRadius = 0.2F;
  }

  @Override
  public void render(RadioEntity radio, float entityYaw, float partialTick, PoseStack poseStack,
      MultiBufferSource buffer, int packedLight) {
    poseStack.pushPose();
    poseStack.translate(0.0D, 1.5D, 0.0D);
    poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
    poseStack.scale(-1.0F, -1.0F, 1.0F);
    VertexConsumer vertices = buffer.getBuffer(model.renderType(TEXTURE));
    model.setupAnim(radio, 0.0F, 0.0F, radio.tickCount + partialTick, 0.0F, 0.0F);
    model.renderToBuffer(poseStack, vertices, packedLight, OverlayTexture.NO_OVERLAY);
    poseStack.popPose();
    super.render(radio, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  @Override
  public ResourceLocation getTextureLocation(RadioEntity radio) {
    return TEXTURE;
  }
}
