package github.meloweh.portalgun.client.sound;

import github.meloweh.portalgun.client.PortalGunClientState;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

public final class PortalGunGrabStartSound extends AbstractTickableSoundInstance {
  private final LivingEntity grabber;

  public PortalGunGrabStartSound(LivingEntity grabber, boolean localPlayer) {
    super(PortalGunRegistries.OBJECT_USE_START.get(), SoundSource.PLAYERS, RandomSource.create());
    this.grabber = grabber;
    volume = 0.14F;
    pitch = 1.0F;
    looping = false;
    delay = 0;
    attenuation = localPlayer ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
    relative = localPlayer;
    updatePosition();
  }

  @Override
  public void tick() {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || grabber.level() != minecraft.level || !grabber.isAlive()
        || !PortalGunClientState.isGrabLoopActive(grabber)) {
      stop();
      return;
    }

    updatePosition();
  }

  public void stopSound() {
    stop();
  }

  private void updatePosition() {
    x = grabber.getX();
    y = grabber.getY();
    z = grabber.getZ();
  }
}
