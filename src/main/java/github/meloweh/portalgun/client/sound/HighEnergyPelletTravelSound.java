package github.meloweh.portalgun.client.sound;

import github.meloweh.portalgun.entity.HighEnergyPelletEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class HighEnergyPelletTravelSound extends AbstractTickableSoundInstance {
  private static final double MAX_AUDIBLE_DISTANCE = 16.0D;
  private static final double MAX_AUDIBLE_DISTANCE_SQR = MAX_AUDIBLE_DISTANCE * MAX_AUDIBLE_DISTANCE;

  private final HighEnergyPelletEntity pellet;

  public HighEnergyPelletTravelSound(HighEnergyPelletEntity pellet) {
    super(PortalGunRegistries.HEP_PELLET_TRAVEL.get(), SoundSource.BLOCKS, RandomSource.create());
    this.pellet = pellet;
    volume = 0.16F;
    pitch = 1.0F;
    looping = true;
    delay = 0;
    attenuation = SoundInstance.Attenuation.LINEAR;
    updatePosition();
  }

  @Override
  public void tick() {
    if (!shouldPlayFor(pellet)) {
      stop();
      return;
    }

    updatePosition();
  }

  @Override
  public boolean canStartSilent() {
    return true;
  }

  public void stopSound() {
    stop();
  }

  private void updatePosition() {
    x = pellet.getX();
    y = pellet.getY();
    z = pellet.getZ();
  }

  public static boolean shouldPlayFor(HighEnergyPelletEntity pellet) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || pellet.level() != minecraft.level || !pellet.isAlive() || pellet.isRemoved()) {
      return false;
    }

    Vec3 listenerPosition = minecraft.gameRenderer.getMainCamera().getPosition();
    return listenerPosition.distanceToSqr(pellet.position()) <= MAX_AUDIBLE_DISTANCE_SQR;
  }
}
