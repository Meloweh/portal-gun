package github.meloweh.portalgun.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import github.meloweh.portalgun.client.PortalGunClientState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.FallingBlockEntity;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockRenderer.class)
public abstract class FallingBlockRendererMixin {
  @Inject(
      method = "render",
      at = @At(
          value = "INVOKE",
          target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V",
          ordinal = 0))
  private void portalgun$rotateGrabbedFallingBlock(FallingBlockEntity entity, float entityYaw, float partialTick,
      PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo callback) {
    if (PortalGunClientState.isClientPredictedGrabbedBlock(entity)) {
      poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())));
    }
  }
}
