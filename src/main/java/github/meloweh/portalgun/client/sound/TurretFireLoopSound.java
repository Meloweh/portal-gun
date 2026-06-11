package github.meloweh.portalgun.client.sound;

import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class TurretFireLoopSound extends AbstractTickableSoundInstance {
  private final TurretEntity turret;

  public TurretFireLoopSound(TurretEntity turret) {
    super(PortalGunRegistries.TURRET_LOOP.get(), SoundSource.HOSTILE, RandomSource.create());
    this.turret = turret;
    volume = 1.25F;
    pitch = 1.0F;
    looping = true;
    delay = 0;
    attenuation = SoundInstance.Attenuation.LINEAR;
    updatePosition();
  }

  @Override
  public void tick() {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || turret.level() != minecraft.level || !turret.isAlive() || !turret.isFiring()) {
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
    x = turret.getX();
    y = turret.getY();
    z = turret.getZ();
  }
}
