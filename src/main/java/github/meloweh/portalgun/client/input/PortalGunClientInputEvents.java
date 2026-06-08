package github.meloweh.portalgun.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.PortalGunClientState;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.network.PortalGunActionPacket;
import github.meloweh.portalgun.network.PortalGunNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PortalGunClientInputEvents {
  private static boolean holdingResetKey;
  private static boolean resetUsedForSpecificPortal;
  private static boolean attackActionConsumed;
  private static boolean useActionConsumed;
  private static ItemStack lastPortalGunStack = ItemStack.EMPTY;

  private PortalGunClientInputEvents() {}

  @SubscribeEvent
  public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (!canHandleInput(minecraft) || !isHoldingPortalGun(minecraft.player)) {
      return;
    }

    if (event.isAttack()) {
      if (attackActionConsumed) {
        event.setSwingHand(false);
        event.setCanceled(true);
        return;
      }
      attackActionConsumed = true;
      send(holdingResetKey ? PortalGunActionPacket.Action.RESET_BLUE : PortalGunActionPacket.Action.SHOOT_BLUE);
      resetUsedForSpecificPortal |= holdingResetKey;
      event.setSwingHand(false);
      event.setCanceled(true);
    }
    else if (event.isUseItem()) {
      if (useActionConsumed) {
        event.setSwingHand(false);
        event.setCanceled(true);
        return;
      }
      useActionConsumed = true;
      send(holdingResetKey ? PortalGunActionPacket.Action.RESET_ORANGE : PortalGunActionPacket.Action.SHOOT_ORANGE);
      resetUsedForSpecificPortal |= holdingResetKey;
      event.setSwingHand(false);
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onKey(InputEvent.Key event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (event.getAction() == InputConstants.RELEASE && minecraft.options != null) {
      releaseShotActionKeys(minecraft, event.getKey(), event.getScanCode());
    }
    if (!canHandleInput(minecraft)) {
      clearResetState();
      return;
    }

    LocalPlayer player = minecraft.player;
    boolean holdingPortalGun = isHoldingPortalGun(player);
    if (event.getAction() == InputConstants.PRESS && PortalGunKeyMappings.RESET.matches(event.getKey(), event.getScanCode())) {
      holdingResetKey = holdingPortalGun;
      resetUsedForSpecificPortal = false;
    }
    else if (event.getAction() == InputConstants.RELEASE && PortalGunKeyMappings.RESET.matches(event.getKey(), event.getScanCode())) {
      if (holdingResetKey && holdingPortalGun && !resetUsedForSpecificPortal) {
        send(PortalGunActionPacket.Action.RESET_BOTH);
      }
      clearResetState();
    }

    if (event.getAction() == InputConstants.PRESS && PortalGunKeyMappings.GRAB.matches(event.getKey(), event.getScanCode())) {
      send(PortalGunActionPacket.Action.GRAB);
    }
  }

  @SubscribeEvent
  public static void onMouseButton(InputEvent.MouseButton.Pre event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (event.getAction() == InputConstants.RELEASE && minecraft.options != null) {
      releaseShotActionMouseButtons(minecraft, event.getButton());
    }
    if (!canHandleInput(minecraft) || !isHoldingPortalGun(minecraft.player)) {
      return;
    }

    if (event.getAction() == InputConstants.PRESS && PortalGunKeyMappings.ZOOM.matchesMouse(event.getButton())) {
      // The original zoom visuals are not ported yet; consuming the configured key here reserves the binding path.
    }
  }

  private static boolean canHandleInput(Minecraft minecraft) {
    return minecraft.player != null && minecraft.screen == null && minecraft.level != null;
  }

  private static boolean isHoldingPortalGun(LocalPlayer player) {
    lastPortalGunStack = ItemStack.EMPTY;
    if (player == null) {
      return false;
    }

    ItemStack mainHand = player.getMainHandItem();
    if (PortalGunItem.isPortalGun(mainHand)) {
      lastPortalGunStack = mainHand;
      return true;
    }

    ItemStack offHand = player.getOffhandItem();
    if (PortalGunItem.isPortalGun(offHand)) {
      lastPortalGunStack = offHand;
      return true;
    }

    return false;
  }

  private static void send(PortalGunActionPacket.Action action) {
    if (isShootAction(action) && PortalGunClientState.isGrabLoopActive()) {
      return;
    }
    PortalGunClientState.applyLocalAction(lastPortalGunStack, action);
    PortalGunNetwork.sendToServer(createActionPacket(action));
  }

  private static boolean isShootAction(PortalGunActionPacket.Action action) {
    return action == PortalGunActionPacket.Action.SHOOT_BLUE || action == PortalGunActionPacket.Action.SHOOT_ORANGE;
  }

  private static PortalGunActionPacket createActionPacket(PortalGunActionPacket.Action action) {
    if (action != PortalGunActionPacket.Action.SHOOT_BLUE && action != PortalGunActionPacket.Action.SHOOT_ORANGE) {
      return new PortalGunActionPacket(action);
    }

    Minecraft minecraft = Minecraft.getInstance();
    LocalPlayer player = minecraft.player;
    if (player == null) {
      return new PortalGunActionPacket(action);
    }

    Vec3 aimOrigin = player.getEyePosition(1.0F);
    Vec3 aimDirection = player.getViewVector(1.0F);
    return new PortalGunActionPacket(action, aimOrigin, aimDirection);
  }

  private static void releaseShotActionKeys(Minecraft minecraft, int key, int scanCode) {
    if (minecraft.options.keyAttack.matches(key, scanCode)) {
      attackActionConsumed = false;
    }
    if (minecraft.options.keyUse.matches(key, scanCode)) {
      useActionConsumed = false;
    }
  }

  private static void releaseShotActionMouseButtons(Minecraft minecraft, int button) {
    if (minecraft.options.keyAttack.matchesMouse(button)) {
      attackActionConsumed = false;
    }
    if (minecraft.options.keyUse.matchesMouse(button)) {
      useActionConsumed = false;
    }
  }

  private static void clearResetState() {
    holdingResetKey = false;
    resetUsedForSpecificPortal = false;
  }
}
