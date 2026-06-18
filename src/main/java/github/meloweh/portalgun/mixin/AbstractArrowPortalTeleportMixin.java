package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalLinkManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowPortalTeleportMixin extends Projectile {
  protected AbstractArrowPortalTeleportMixin(EntityType<? extends Projectile> entityType, Level level) {
    super(entityType, level);
  }

  @Inject(
      method = "tick",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/entity/projectile/Projectile;tick()V",
          shift = At.Shift.AFTER),
      cancellable = true)
  private void portalgun$passThroughPortalBeforeImpact(CallbackInfo callback) {
    AbstractArrow arrow = (AbstractArrow)(Object)this;
    HitResult vanillaHit = arrow.isNoPhysics() ? null : ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
    if (PortalLinkManager.tryTeleportMovingProjectileThroughLinkedPortal(arrow, vanillaHit)) {
      callback.cancel();
    }
  }
}
