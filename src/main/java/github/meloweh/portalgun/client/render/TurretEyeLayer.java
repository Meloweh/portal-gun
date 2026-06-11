package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.client.model.TurretModel;
import github.meloweh.portalgun.entity.TurretEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class TurretEyeLayer extends RenderLayer<TurretEntity, TurretModel> {
  public TurretEyeLayer(RenderLayerParent<TurretEntity, TurretModel> renderer) {
    super(renderer);
  }

  @Override
  public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, TurretEntity turret,
      float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
    if (turret.isInvisible()) {
      return;
    }
    VertexConsumer glow = buffer.getBuffer(RenderType.eyes(getTextureLocation(turret)));
    getParentModel().renderEye(poseStack, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
  }
}
