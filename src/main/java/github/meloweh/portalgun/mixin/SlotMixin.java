package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
  @Shadow
  public abstract ItemStack getItem();

  @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
  private void portalgun$preventUnauthorizedModItemTake(Player player, CallbackInfoReturnable<Boolean> callback) {
    if (!PortalGunWhitelistMode.canTakeModItem(player, getItem())) {
      callback.setReturnValue(false);
    }
  }
}
