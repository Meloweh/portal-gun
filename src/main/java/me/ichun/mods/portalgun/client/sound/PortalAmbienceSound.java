package me.ichun.mods.portalgun.client.sound;

import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

public class PortalAmbienceSound
  extends MovingSound
  implements ITickableSound {
  public final PortalPlacement portal;

  public PortalAmbienceSound(SoundEvent soundIn, SoundCategory categoryIn, float volume, float pitch, PortalPlacement portal) {
    super(soundIn, categoryIn);
    this.volume = volume;
    this.pitch = pitch;
    this.portal = portal;
    this.repeat = true;
    this.repeatDelay = 0;
    this.x = (float)(portal.getPosition()).x;
    this.y = (float)(portal.getPosition()).y;
    this.z = (float)(portal.getPosition()).z;
  }


  public void tick() {}


  public boolean isDonePlaying() {
    return !this.portal.isValid();
  }
}
