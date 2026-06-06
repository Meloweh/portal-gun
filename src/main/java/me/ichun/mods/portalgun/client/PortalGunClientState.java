package me.ichun.mods.portalgun.client;

import java.util.HashSet;
import java.util.Set;
import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.item.PortalGunItem;
import me.ichun.mods.portalgun.network.PortalGunActionPacket;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PortalGunClientState {
  public static final int SHOOT_ANIMATION_DURATION = 8;
  public static final int GRAB_FAIL_SHAKE_DURATION = 8;
  public static final int GRAB_TRANSITION_DURATION = 2;

  private static final Set<String> AVAILABLE_PORTALS = new HashSet<>();
  private static boolean grabLoopActive;
  private static int firingTime = SHOOT_ANIMATION_DURATION;
  private static int grabPoseTime;
  private static int prevGrabPoseTime;
  private static int grabFailShakeTime;
  private static int prevGrabFailShakeTime;

  private PortalGunClientState() {}

  @SubscribeEvent
  public static void onClientTick(ClientTickEvent.Post event) {
    Minecraft minecraft = Minecraft.getInstance();
    prevGrabPoseTime = grabPoseTime;
    prevGrabFailShakeTime = grabFailShakeTime;
    if (minecraft.player == null) {
      firingTime = SHOOT_ANIMATION_DURATION;
      grabPoseTime = 0;
      prevGrabPoseTime = 0;
      grabFailShakeTime = 0;
      prevGrabFailShakeTime = 0;
      grabLoopActive = false;
      return;
    }
    if (minecraft.isPaused()) {
      return;
    }

    if (firingTime < SHOOT_ANIMATION_DURATION) {
      firingTime++;
    }
    if (grabLoopActive && grabPoseTime < GRAB_TRANSITION_DURATION) {
      grabPoseTime++;
    }
    else if (!grabLoopActive && grabPoseTime > 0) {
      grabPoseTime--;
    }
    if (grabFailShakeTime > 0) {
      grabFailShakeTime--;
    }
  }

  public static void setPortalAvailable(String portalKey, boolean available) {
    if (available) {
      AVAILABLE_PORTALS.add(portalKey);
    }
    else {
      AVAILABLE_PORTALS.remove(portalKey);
      PortalLinkManager.forgetClientEndpoint(Minecraft.getInstance().level, portalKey);
    }
  }

  public static void clearPortalAvailability() {
    AVAILABLE_PORTALS.clear();
    grabLoopActive = false;
    firingTime = SHOOT_ANIMATION_DURATION;
    grabPoseTime = 0;
    prevGrabPoseTime = 0;
    grabFailShakeTime = 0;
    prevGrabFailShakeTime = 0;
  }

  public static void setGrabLoopActive(boolean active) {
    grabLoopActive = active;
  }

  public static boolean isGrabLoopActive() {
    return grabLoopActive;
  }

  public static void applyLocalAction(ItemStack stack, PortalGunActionPacket.Action action) {
    if (!PortalGunItem.isPortalGun(stack)) {
      return;
    }

    switch (action) {
      case SHOOT_BLUE -> {
        PortalGunItem.setLastFired(stack, true);
        startFiringAnimation();
      }
      case SHOOT_ORANGE -> {
        PortalGunItem.setLastFired(stack, false);
        startFiringAnimation();
      }
      case RESET_BOTH, RESET_BLUE, RESET_ORANGE, GRAB, UNKNOWN -> {
      }
    }
  }

  public static void startFiringAnimation() {
    firingTime = 0;
  }

  public static void startGrabFailShake() {
    grabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
    prevGrabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
  }

  public static float getFiringOffset(float partialTick) {
    float progress = (float) Math.pow((firingTime + partialTick) / (float) SHOOT_ANIMATION_DURATION, 0.8D);
    progress = Mth.clamp(progress, 0.0F, 1.0F);
    return Mth.sin(progress * Mth.PI);
  }

  public static float getGrabPoseProgress(float partialTick) {
    if (grabPoseTime <= 0 && prevGrabPoseTime <= 0) {
      return 0.0F;
    }
    float progress = Mth.lerp(partialTick, prevGrabPoseTime, grabPoseTime) / (float) GRAB_TRANSITION_DURATION;
    progress = Mth.clamp(progress, 0.0F, 1.0F);
    if (grabLoopActive) {
      return easeOutSine(progress);
    }
    return 1.0F - easeOutSine(1.0F - progress);
  }

  private static float easeOutSine(float progress) {
    return Mth.sin(progress * Mth.HALF_PI);
  }

  public static float getGrabFailShakeProgress(float partialTick) {
    if (grabFailShakeTime <= 0 && prevGrabFailShakeTime <= 0) {
      return 0.0F;
    }
    float shakeTime = Mth.lerp(partialTick, prevGrabFailShakeTime, grabFailShakeTime);
    return Mth.clamp(shakeTime / (float) GRAB_FAIL_SHAKE_DURATION, 0.0F, 1.0F);
  }

  public static boolean isPortalAvailable(ItemStack stack, boolean typeA) {
    return PortalGunItem.isPortalGun(stack) && AVAILABLE_PORTALS.contains(PortalGunItem.getPortalKey(stack, typeA));
  }

  public static boolean lastFiredBlue(ItemStack stack) {
    return PortalGunItem.lastFiredBlue(stack);
  }
}
