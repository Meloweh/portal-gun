package github.meloweh.portalgun.client.sound;

import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.world.PortalGunDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class MoonPortalWindSound extends AbstractTickableSoundInstance {
  private final PortalGunPortal portal;

  public MoonPortalWindSound(PortalGunPortal portal) {
    super(PortalGunRegistries.MOON_PORTAL_WIND.get(), SoundSource.BLOCKS, RandomSource.create());
    this.portal = portal;
    volume = 0.65F;
    pitch = 1.5F;
    looping = true;
    delay = 0;
    attenuation = SoundInstance.Attenuation.LINEAR;
    updatePosition();
  }

  @Override
  public void tick() {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || portal.level() != minecraft.level || !shouldPlayFor(portal)) {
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
    x = portal.getX();
    y = portal.getY();
    z = portal.getZ();
  }

  public static boolean shouldPlayFor(PortalGunPortal portal) {
    return !portal.isRemoved()
        && portal.isPortalVisible()
        && (portal.level().dimension().equals(PortalGunDimensions.MOON) || PortalGunDimensions.MOON.equals(portal.getDestDim()));
  }
}
