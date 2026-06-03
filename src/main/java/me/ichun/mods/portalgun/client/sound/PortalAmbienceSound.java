package me.ichun.mods.portalgun.client.sound;

import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

public class PortalAmbienceSound
  extends PositionedSound
  implements ITickableSound {
  public final PortalPlacement portal;

  public PortalAmbienceSound(SoundEvent soundIn, SoundCategory categoryIn, float volume, float pitch, PortalPlacement portal) {
    super(soundIn, categoryIn);
    this.volume = volume;
    this.pitch = pitch;
    this.portal = portal;
    this.repeat = true;
    this.repeatDelay = 0;
    this.xPosF = (float)(portal.getPosition()).x;
    this.yPosF = (float)(portal.getPosition()).y;
    this.zPosF = (float)(portal.getPosition()).z;
  }


  public void update() {}


  public boolean isDonePlaying() {
    return !this.portal.isValid();
  }
}
