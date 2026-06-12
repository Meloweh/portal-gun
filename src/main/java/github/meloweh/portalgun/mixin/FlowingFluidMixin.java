package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalFluidTransfer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
public abstract class FlowingFluidMixin {
  @Shadow
  protected abstract void spread(Level level, BlockPos pos, FluidState state);

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void portalgun$maintainPortalWaterOutlet(Level level, BlockPos pos, FluidState state, CallbackInfo callback) {
    if (!state.isSource() && state.is(FluidTags.WATER) && PortalFluidTransfer.isMaintainedPortalWaterOutlet(level, pos)) {
      spread(level, pos, state);
      level.scheduleTick(pos, state.getType(), state.getType().getTickDelay(level));
      callback.cancel();
    }
  }
}
