package github.meloweh.portalgun.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import github.meloweh.portalgun.client.PortalGunClientState;
import github.meloweh.portalgun.entity.PortalGunCarriedBlockData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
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

  @Inject(method = "render", at = @At("TAIL"))
  private void portalgun$renderCarriedBlockEntity(FallingBlockEntity entity, float entityYaw, float partialTick,
      PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo callback) {
    BlockEntity blockEntity = createCarriedBlockEntity(entity);
    if (blockEntity == null) {
      return;
    }

    poseStack.pushPose();
    if (PortalGunClientState.isClientPredictedGrabbedBlock(entity)) {
      poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())));
    }
    poseStack.translate(-0.5D, 0.0D, -0.5D);
    Minecraft.getInstance().getBlockEntityRenderDispatcher().render(blockEntity, partialTick, poseStack, bufferSource);
    poseStack.popPose();
  }

  private static BlockEntity createCarriedBlockEntity(FallingBlockEntity entity) {
    BlockState state = entity.getBlockState();
    if (!state.hasBlockEntity() || !(state.getBlock() instanceof EntityBlock entityBlock)
        || !(entity instanceof PortalGunCarriedBlockData carriedBlockData)) {
      return null;
    }

    BlockPos renderPos = BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
    BlockEntity blockEntity = entityBlock.newBlockEntity(renderPos, state);
    if (blockEntity == null) {
      return null;
    }

    blockEntity.setLevel(entity.level());
    CompoundTag carriedData = carriedBlockData.portalgun$getCarriedBlockEntityData();
    CompoundTag loadData = blockEntity.saveWithoutMetadata(entity.level().registryAccess());
    for (String key : carriedData.getAllKeys()) {
      loadData.put(key, carriedData.get(key).copy());
    }
    blockEntity.loadWithComponents(loadData, entity.level().registryAccess());
    return blockEntity;
  }
}
