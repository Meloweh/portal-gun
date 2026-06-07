package me.ichun.mods.portalgun.client;

import java.util.HashSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.item.PortalGunItem;
import me.ichun.mods.portalgun.network.PortalGunActionPacket;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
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
  private static final Map<Integer, AnimationState> ENTITY_ANIMATIONS = new HashMap<>();
  private static final AnimationState FALLBACK_ANIMATION = new AnimationState();
  private static final ThreadLocal<LivingEntity> RENDERING_ENTITY = new ThreadLocal<>();

  private PortalGunClientState() {}

  @SubscribeEvent
  public static void onClientTick(ClientTickEvent.Post event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.player == null) {
      ENTITY_ANIMATIONS.clear();
      FALLBACK_ANIMATION.reset();
      return;
    }

    for (AnimationState state : ENTITY_ANIMATIONS.values()) {
      state.storePrevious();
    }
    FALLBACK_ANIMATION.storePrevious();
    if (minecraft.isPaused()) {
      return;
    }

    Iterator<Map.Entry<Integer, AnimationState>> iterator = ENTITY_ANIMATIONS.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<Integer, AnimationState> entry = iterator.next();
      if (minecraft.level != null && minecraft.level.getEntity(entry.getKey()) == null && entry.getKey() != minecraft.player.getId()) {
        iterator.remove();
        continue;
      }
      entry.getValue().tick();
    }
    FALLBACK_ANIMATION.tick();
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
    ENTITY_ANIMATIONS.clear();
    FALLBACK_ANIMATION.reset();
    RENDERING_ENTITY.remove();
  }

  public static void setGrabLoopActive(boolean active) {
    localState().grabLoopActive = active;
  }

  public static void setGrabLoopActive(int entityId, boolean active) {
    stateFor(entityId).grabLoopActive = active;
  }

  public static boolean isGrabLoopActive() {
    return localState().grabLoopActive;
  }

  public static boolean isGrabLoopActive(LivingEntity entity) {
    return stateFor(entity).grabLoopActive;
  }

  public static void beginRenderingEntity(LivingEntity entity) {
    RENDERING_ENTITY.set(entity);
  }

  public static void endRenderingEntity() {
    RENDERING_ENTITY.remove();
  }

  public static LivingEntity getRenderingEntity() {
    return RENDERING_ENTITY.get();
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
    localState().firingTime = 0;
  }

  public static void startFiringAnimation(int entityId) {
    stateFor(entityId).firingTime = 0;
  }

  public static void startGrabFailShake() {
    startGrabFailShake(localEntityId());
  }

  public static void startGrabFailShake(int entityId) {
    AnimationState state = stateFor(entityId);
    state.grabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
    state.prevGrabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
  }

  public static float getFiringOffset(float partialTick) {
    return getFiringOffset(localState(), partialTick);
  }

  public static float getFiringOffset(LivingEntity entity, float partialTick) {
    return getFiringOffset(stateFor(entity), partialTick);
  }

  private static float getFiringOffset(AnimationState state, float partialTick) {
    float progress = (float) Math.pow((state.firingTime + partialTick) / (float) SHOOT_ANIMATION_DURATION, 0.8D);
    progress = Mth.clamp(progress, 0.0F, 1.0F);
    return Mth.sin(progress * Mth.PI);
  }

  public static float getGrabPoseProgress(float partialTick) {
    return getGrabPoseProgress(localState(), partialTick);
  }

  public static float getGrabPoseProgress(LivingEntity entity, float partialTick) {
    return getGrabPoseProgress(stateFor(entity), partialTick);
  }

  private static float getGrabPoseProgress(AnimationState state, float partialTick) {
    if (state.grabPoseTime <= 0 && state.prevGrabPoseTime <= 0) {
      return 0.0F;
    }
    float progress = Mth.lerp(partialTick, state.prevGrabPoseTime, state.grabPoseTime) / (float) GRAB_TRANSITION_DURATION;
    progress = Mth.clamp(progress, 0.0F, 1.0F);
    if (state.grabLoopActive) {
      return easeOutSine(progress);
    }
    return 1.0F - easeOutSine(1.0F - progress);
  }

  private static float easeOutSine(float progress) {
    return Mth.sin(progress * Mth.HALF_PI);
  }

  public static float getGrabFailShakeProgress(float partialTick) {
    return getGrabFailShakeProgress(localState(), partialTick);
  }

  public static float getGrabFailShakeProgress(LivingEntity entity, float partialTick) {
    return getGrabFailShakeProgress(stateFor(entity), partialTick);
  }

  private static float getGrabFailShakeProgress(AnimationState state, float partialTick) {
    if (state.grabFailShakeTime <= 0 && state.prevGrabFailShakeTime <= 0) {
      return 0.0F;
    }
    float shakeTime = Mth.lerp(partialTick, state.prevGrabFailShakeTime, state.grabFailShakeTime);
    return Mth.clamp(shakeTime / (float) GRAB_FAIL_SHAKE_DURATION, 0.0F, 1.0F);
  }

  public static boolean isPortalAvailable(ItemStack stack, boolean typeA) {
    return PortalGunItem.isPortalGun(stack) && AVAILABLE_PORTALS.contains(PortalGunItem.getPortalKey(stack, typeA));
  }

  public static boolean lastFiredBlue(ItemStack stack) {
    return PortalGunItem.lastFiredBlue(stack);
  }

  private static AnimationState localState() {
    return stateFor(localEntityId());
  }

  private static int localEntityId() {
    Minecraft minecraft = Minecraft.getInstance();
    return minecraft.player == null ? -1 : minecraft.player.getId();
  }

  private static AnimationState stateFor(LivingEntity entity) {
    return entity == null ? localState() : stateFor(entity.getId());
  }

  private static AnimationState stateFor(int entityId) {
    if (entityId < 0) {
      return FALLBACK_ANIMATION;
    }
    return ENTITY_ANIMATIONS.computeIfAbsent(entityId, ignored -> new AnimationState());
  }

  private static final class AnimationState {
    private boolean grabLoopActive;
    private int firingTime = SHOOT_ANIMATION_DURATION;
    private int grabPoseTime;
    private int prevGrabPoseTime;
    private int grabFailShakeTime;
    private int prevGrabFailShakeTime;

    private void storePrevious() {
      prevGrabPoseTime = grabPoseTime;
      prevGrabFailShakeTime = grabFailShakeTime;
    }

    private void tick() {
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

    private void reset() {
      grabLoopActive = false;
      firingTime = SHOOT_ANIMATION_DURATION;
      grabPoseTime = 0;
      prevGrabPoseTime = 0;
      grabFailShakeTime = 0;
      prevGrabFailShakeTime = 0;
    }
  }
}
