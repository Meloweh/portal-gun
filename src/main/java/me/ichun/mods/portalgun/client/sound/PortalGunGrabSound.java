package me.ichun.mods.portalgun.client.sound;

import me.ichun.mods.portalgun.client.PortalGunClientState;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class PortalGunGrabSound extends AbstractTickableSoundInstance {
  public PortalGunGrabSound() {
    super(PortalGunRegistries.OBJECT_USE_LOOP.get(), SoundSource.PLAYERS, RandomSource.create());
    volume = 0.2F;
    pitch = 1.0F;
    looping = true;
    delay = 0;
    attenuation = SoundInstance.Attenuation.NONE;
    relative = true;
  }

  @Override
  public void tick() {
    Minecraft minecraft = Minecraft.getInstance();
    if (!PortalGunClientState.isGrabLoopActive() || minecraft.player == null || !minecraft.player.isAlive()) {
      stop();
      return;
    }

    x = minecraft.player.getX();
    y = minecraft.player.getY();
    z = minecraft.player.getZ();
  }
}
