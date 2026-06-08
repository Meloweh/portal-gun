package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalLinkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockCollisions.class)
public abstract class BlockCollisionsMixin {
  @Shadow
  @Final
  private AABB box;

  @Shadow
  @Final
  private CollisionContext context;

  @Shadow
  @Final
  private BlockPos.MutableBlockPos pos;

  @Redirect(method = "computeNext", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
  private VoxelShape portalgun$getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    if (this.context instanceof EntityCollisionContext entityCollisionContext) {
      Entity entity = entityCollisionContext.getEntity();
      if (entity != null && PortalLinkManager.shouldSuppressBlockCollision(entity, this.pos, state, this.box)) {
        return Shapes.empty();
      }
    }
    return state.getCollisionShape(level, pos, context);
  }
}
