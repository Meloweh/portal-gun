package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalLinkManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHurtingProjectile.class)
public abstract class AbstractHurtingProjectilePortalTeleportMixin extends Projectile {
  protected AbstractHurtingProjectilePortalTeleportMixin(EntityType<? extends Projectile> entityType, Level level) {
    super(entityType, level);
  }

  @Shadow
  protected abstract ClipContext.Block getClipType();

  @Inject(
      method = "tick",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/entity/projectile/Projectile;tick()V",
          shift = At.Shift.AFTER),
      cancellable = true)
  private void portalgun$passThroughPortalBeforeImpact(CallbackInfo callback) {
    HitResult vanillaHit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity, getClipType());
    if (PortalLinkManager.tryTeleportMovingProjectileThroughLinkedPortal(this, vanillaHit)) {
      callback.cancel();
    }
  }
}
