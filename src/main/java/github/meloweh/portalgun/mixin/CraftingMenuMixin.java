package github.meloweh.portalgun.mixin;

import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
  @Inject(method = "slotChangedCraftingGrid", at = @At("TAIL"))
  private static void portalgun$clearUnauthorizedModRecipeResult(AbstractContainerMenu menu, Level level, Player player,
      CraftingContainer craftSlots, ResultContainer resultSlots, RecipeHolder<CraftingRecipe> recipe, CallbackInfo callback) {
    if (level.isClientSide() || PortalGunWhitelistMode.canUseModRecipes(player)) {
      return;
    }

    ItemStack result = resultSlots.getItem(0);
    if (!PortalGunWhitelistMode.isPortalGunModItem(result)) {
      return;
    }

    resultSlots.setItem(0, ItemStack.EMPTY);
    menu.setRemoteSlot(0, ItemStack.EMPTY);
    if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId, menu.incrementStateId(), 0, ItemStack.EMPTY));
    }
  }
}
