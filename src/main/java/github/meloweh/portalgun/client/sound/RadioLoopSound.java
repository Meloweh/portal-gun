package github.meloweh.portalgun.client.sound;

import github.meloweh.portalgun.entity.RadioEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class RadioLoopSound extends AbstractTickableSoundInstance {
  private static final double MAX_AUDIBLE_DISTANCE = 24.0D;
  private static final double MAX_AUDIBLE_DISTANCE_SQR = MAX_AUDIBLE_DISTANCE * MAX_AUDIBLE_DISTANCE;

  private final RadioEntity radio;

  public RadioLoopSound(RadioEntity radio) {
    super(PortalGunRegistries.RADIO_LOOP.get(), SoundSource.RECORDS, RandomSource.create());
    this.radio = radio;
    volume = 0.25F;
    pitch = 1.0F;
    looping = true;
    delay = 0;
    attenuation = SoundInstance.Attenuation.LINEAR;
    updatePosition();
  }

  @Override
  public void tick() {
    if (!shouldPlayFor(radio)) {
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
    x = radio.getX();
    y = radio.getY() + radio.getBbHeight() * 0.5D;
    z = radio.getZ();
  }

  public static boolean shouldPlayFor(RadioEntity radio) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || radio.level() != minecraft.level || !radio.isAlive() || radio.isRemoved() || !radio.isOn()) {
      return false;
    }

    Vec3 listenerPosition = minecraft.gameRenderer.getMainCamera().getPosition();
    return listenerPosition.distanceToSqr(radio.position()) <= MAX_AUDIBLE_DISTANCE_SQR;
  }
}
