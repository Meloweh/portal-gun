package github.meloweh.portalgun.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.sound.HighEnergyPelletTravelSound;
import github.meloweh.portalgun.client.sound.MoonPortalWindSound;
import github.meloweh.portalgun.client.sound.PortalGunGrabStartSound;
import github.meloweh.portalgun.client.sound.PortalGunGrabSound;
import github.meloweh.portalgun.client.sound.RadioLoopSound;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.entity.HighEnergyPelletEntity;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.entity.RadioEntity;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalLinkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PortalGunClientNetworkEvents {
  private static final Map<Integer, PortalGunGrabStartSound> GRAB_START_SOUNDS = new HashMap<>();
  private static final Map<Integer, PortalGunGrabSound> GRAB_LOOP_SOUNDS = new HashMap<>();
  private static final Set<Integer> ACTIVE_GRAB_SOUND_PLAYERS = new HashSet<>();
  private static final Map<Integer, MoonPortalWindSound> MOON_PORTAL_WIND_LOOPS = new HashMap<>();
  private static final Map<Integer, HighEnergyPelletTravelSound> HIGH_ENERGY_PELLET_TRAVEL_LOOPS = new HashMap<>();
  private static final Map<Integer, RadioLoopSound> RADIO_LOOPS = new HashMap<>();
  private static boolean equipSoundStateInitialized;
  private static boolean wasHoldingPortalGun;

  private PortalGunClientNetworkEvents() {}

  @SubscribeEvent
  public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
    PortalGunClientState.clearPortalAvailability();
    PortalLinkManager.clearClient();
    stopGrabSounds();
    stopMoonPortalWindLoops();
    stopHighEnergyPelletTravelLoops();
    stopRadioLoops();
    resetEquipSoundState();
  }

  @SubscribeEvent
  public static void onClientTick(ClientTickEvent.Post event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level != null) {
      PortalLinkManager.tickPortalCollisionMonitoring(minecraft.level, minecraft.player);
      tickGrabSounds(minecraft);
      tickMoonPortalWindLoops(minecraft);
      tickHighEnergyPelletTravelLoops(minecraft);
      tickRadioLoops(minecraft);
      tickPortalGunEquipSound(minecraft);
    }
    else {
      stopGrabSounds();
      stopMoonPortalWindLoops();
      stopHighEnergyPelletTravelLoops();
      stopRadioLoops();
      resetEquipSoundState();
    }
  }

  private static void tickGrabSounds(Minecraft minecraft) {
    Iterator<Integer> activeIterator = ACTIVE_GRAB_SOUND_PLAYERS.iterator();
    while (activeIterator.hasNext()) {
      int entityId = activeIterator.next();
      Entity entity = minecraft.level.getEntity(entityId);
      if (!(entity instanceof Player player) || !PortalGunClientState.isGrabLoopActive(player)) {
        stopGrabSoundsFor(entityId);
        activeIterator.remove();
      }
    }

    for (Player player : minecraft.level.players()) {
      if (!PortalGunClientState.isGrabLoopActive(player)) {
        continue;
      }

      int entityId = player.getId();
      boolean localPlayer = player == minecraft.player;
      if (ACTIVE_GRAB_SOUND_PLAYERS.add(entityId)) {
        PortalGunGrabStartSound startSound = new PortalGunGrabStartSound(player, localPlayer);
        GRAB_START_SOUNDS.put(entityId, startSound);
        minecraft.getSoundManager().play(startSound);
      }

      PortalGunGrabSound loopSound = GRAB_LOOP_SOUNDS.get(entityId);
      if (loopSound == null || loopSound.isStopped()) {
        PortalGunGrabSound sound = new PortalGunGrabSound(player, player == minecraft.player);
        GRAB_LOOP_SOUNDS.put(entityId, sound);
        minecraft.getSoundManager().play(sound);
      }
    }
  }

  private static void stopGrabSoundsFor(int entityId) {
    PortalGunGrabStartSound startSound = GRAB_START_SOUNDS.remove(entityId);
    if (startSound != null) {
      startSound.stopSound();
    }

    PortalGunGrabSound loopSound = GRAB_LOOP_SOUNDS.remove(entityId);
    if (loopSound != null) {
      loopSound.stopSound();
    }
  }

  private static void stopGrabSounds() {
    for (PortalGunGrabStartSound sound : GRAB_START_SOUNDS.values()) {
      sound.stopSound();
    }
    GRAB_START_SOUNDS.clear();

    for (PortalGunGrabSound sound : GRAB_LOOP_SOUNDS.values()) {
      sound.stopSound();
    }
    GRAB_LOOP_SOUNDS.clear();
    ACTIVE_GRAB_SOUND_PLAYERS.clear();
  }

  private static void tickMoonPortalWindLoops(Minecraft minecraft) {
    Iterator<Map.Entry<Integer, MoonPortalWindSound>> iterator = MOON_PORTAL_WIND_LOOPS.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<Integer, MoonPortalWindSound> entry = iterator.next();
      Entity entity = minecraft.level.getEntity(entry.getKey());
      if (entry.getValue().isStopped() || !(entity instanceof PortalGunPortal portal) || !MoonPortalWindSound.shouldPlayFor(portal)) {
        entry.getValue().stopSound();
        iterator.remove();
      }
    }

    for (Entity entity : minecraft.level.entitiesForRendering()) {
      if (entity instanceof PortalGunPortal portal && MoonPortalWindSound.shouldPlayFor(portal) && !MOON_PORTAL_WIND_LOOPS.containsKey(portal.getId())) {
        MoonPortalWindSound sound = new MoonPortalWindSound(portal);
        MOON_PORTAL_WIND_LOOPS.put(portal.getId(), sound);
        minecraft.getSoundManager().play(sound);
      }
    }
  }

  private static void stopMoonPortalWindLoops() {
    for (MoonPortalWindSound sound : MOON_PORTAL_WIND_LOOPS.values()) {
      sound.stopSound();
    }
    MOON_PORTAL_WIND_LOOPS.clear();
  }

  private static void tickHighEnergyPelletTravelLoops(Minecraft minecraft) {
    Iterator<Map.Entry<Integer, HighEnergyPelletTravelSound>> iterator = HIGH_ENERGY_PELLET_TRAVEL_LOOPS.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<Integer, HighEnergyPelletTravelSound> entry = iterator.next();
      Entity entity = minecraft.level.getEntity(entry.getKey());
      if (entry.getValue().isStopped() || !(entity instanceof HighEnergyPelletEntity pellet)
          || !HighEnergyPelletTravelSound.shouldPlayFor(pellet)) {
        entry.getValue().stopSound();
        iterator.remove();
      }
    }

    for (Entity entity : minecraft.level.entitiesForRendering()) {
      if (entity instanceof HighEnergyPelletEntity pellet
          && HighEnergyPelletTravelSound.shouldPlayFor(pellet)
          && !HIGH_ENERGY_PELLET_TRAVEL_LOOPS.containsKey(pellet.getId())) {
        HighEnergyPelletTravelSound sound = new HighEnergyPelletTravelSound(pellet);
        HIGH_ENERGY_PELLET_TRAVEL_LOOPS.put(pellet.getId(), sound);
        minecraft.getSoundManager().play(sound);
      }
    }
  }

  private static void stopHighEnergyPelletTravelLoops() {
    for (HighEnergyPelletTravelSound sound : HIGH_ENERGY_PELLET_TRAVEL_LOOPS.values()) {
      sound.stopSound();
    }
    HIGH_ENERGY_PELLET_TRAVEL_LOOPS.clear();
  }

  private static void tickRadioLoops(Minecraft minecraft) {
    Iterator<Map.Entry<Integer, RadioLoopSound>> iterator = RADIO_LOOPS.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<Integer, RadioLoopSound> entry = iterator.next();
      Entity entity = minecraft.level.getEntity(entry.getKey());
      if (entry.getValue().isStopped() || !(entity instanceof RadioEntity radio) || !RadioLoopSound.shouldPlayFor(radio)) {
        entry.getValue().stopSound();
        iterator.remove();
      }
    }

    for (Entity entity : minecraft.level.entitiesForRendering()) {
      if (entity instanceof RadioEntity radio
          && RadioLoopSound.shouldPlayFor(radio)
          && !RADIO_LOOPS.containsKey(radio.getId())) {
        RadioLoopSound sound = new RadioLoopSound(radio);
        RADIO_LOOPS.put(radio.getId(), sound);
        minecraft.getSoundManager().play(sound);
      }
    }
  }

  private static void stopRadioLoops() {
    for (RadioLoopSound sound : RADIO_LOOPS.values()) {
      sound.stopSound();
    }
    RADIO_LOOPS.clear();
  }

  private static void tickPortalGunEquipSound(Minecraft minecraft) {
    LocalPlayer player = minecraft.player;
    if (player == null) {
      resetEquipSoundState();
      return;
    }

    boolean holdingPortalGun = PortalGunItem.isPortalGun(player.getMainHandItem()) || PortalGunItem.isPortalGun(player.getOffhandItem());
    if (!equipSoundStateInitialized) {
      equipSoundStateInitialized = true;
      wasHoldingPortalGun = holdingPortalGun;
      return;
    }

    if (holdingPortalGun && !wasHoldingPortalGun && PortalGunConfig.EQUIP_ITEM_SOUND.get()) {
      player.level().playLocalSound(player.getX(), player.getEyeY(), player.getZ(),
          PortalGunRegistries.PORTAL_GUN_ACTIVATION.get(), SoundSource.PLAYERS, 0.14F, 1.0F, false);
    }
    wasHoldingPortalGun = holdingPortalGun;
  }

  private static void resetEquipSoundState() {
    equipSoundStateInitialized = false;
    wasHoldingPortalGun = false;
  }
}
