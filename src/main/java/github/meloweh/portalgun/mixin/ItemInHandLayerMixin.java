package github.meloweh.portalgun.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import github.meloweh.portalgun.client.PortalGunClientState;
import github.meloweh.portalgun.client.render.PortalGunArmRenderState;
import github.meloweh.portalgun.item.PortalGunItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
  @Inject(method = "renderArmWithItem", at = @At("HEAD"))
  private void portalgun$beginPortalGunHolderContext(LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext, HumanoidArm arm,
      PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo callback) {
    if (PortalGunItem.isPortalGun(stack)) {
      PortalGunArmRenderState.renderTaperedHeldArm(entity, stack, displayContext, arm, portalgun$getParentModel(), poseStack, bufferSource, packedLight);
      PortalGunClientState.beginRenderingEntity(entity);
    }
  }

  @Inject(method = "renderArmWithItem", at = @At("RETURN"))
  private void portalgun$endPortalGunHolderContext(LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext, HumanoidArm arm,
      PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo callback) {
    if (PortalGunItem.isPortalGun(stack)) {
      PortalGunClientState.endRenderingEntity();
    }
  }

  private EntityModel<?> portalgun$getParentModel() {
    return ((RenderLayer<?, ?>)(Object)this).getParentModel();
  }
}
