package me.ichun.mods.portalgun.client.sound;

import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

public class PortalGunGrabSound
  extends MovingSound
{
  public final PortalGunGrabHandler handler;

  public PortalGunGrabSound(SoundEvent soundIn, SoundCategory categoryIn, float volume, float pitch, PortalGunGrabHandler handler) {
    super(soundIn, categoryIn);
    this.volume = volume;
    this.pitch = pitch;
    this.handler = handler;
    this.attenuationType = ISound.AttenuationType.NONE;
    this.repeat = true;
    this.repeatDelay = 0;
  }


  public void update() {
    this.donePlaying = this.handler.terminated;
  }
}
