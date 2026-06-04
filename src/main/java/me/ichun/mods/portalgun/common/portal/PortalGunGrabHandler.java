package me.ichun.mods.portalgun.common.portal;

import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.client.sound.PortalGunGrabSound;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.core.SoundIndex;
import me.ichun.mods.portalgun.common.packet.PacketGrabEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PortalGunGrabHandler extends GrabHandler {
  public ItemStack currentItem = ItemStack.EMPTY;

  @SideOnly(Side.CLIENT)
  public PositionedSoundRecord soundLoc;


  public PortalGunGrabHandler(EntityLivingBase grabber, Entity grabbed, float distance) {
    super(grabber, grabbed, distance);
  }


  public PortalGunGrabHandler(String identifier, int grabberId, int grabbedId, float dist) {
    super(identifier, grabberId, grabbedId, dist);
  }


  public void update() {
    setup();
    if (this.grabber.world.isRemote && this.currentItem.getItem() == PortalGun.itemPortalGun)
    {
      handleClient();
    }
    super.update();
  }


  public float grabToleranceTillTeleport() {
    setup();
    return 5.0F;
  }


  protected double immediateGrabMoveFactor() {
    return 0.75D;
  }


  public boolean shouldTerminate() {
    setup();

    ItemStack is = ItemHandler.getUsableDualHandedItem(this.grabber);
    return (is.isEmpty() || is.getItem() != PortalGun.itemPortalGun || super.shouldTerminate());
  }


  public void terminate() {
    setup();
    super.terminate();
    applyReleaseThrow();
    if (this.currentItem.getItem() == PortalGun.itemPortalGun) {

      if (this.grabber.world.isRemote)
      {
        terminateClient();
      }
      EntityHelper.playSoundAtEntity((Entity)this.grabber, SoundIndex.pg_object_use_stop, SoundCategory.PLAYERS, 0.2F, 1.0F);
    } 

    if (this.grabbed instanceof EntityBlock) {

      EntityBlock block = (EntityBlock)this.grabbed;
      block.setRotFacYaw(0.0F);
      block.setRotFacPitch(0.0F);
      block.setCanRotate(false);
    } 
    if (!this.grabber.world.isRemote)
    {
      PortalGun.channel.sendToAll((AbstractPacket)new PacketGrabEvent(this.identifier, this.grabberId, this.grabbedId, this.grabDistance, false));
    }
  }


  private void applyReleaseThrow() {
    if (this.grabber == null || this.grabbed == null || this.grabber.world.isRemote || this.grabbed.isDead || !this.grabber.isEntityAlive())
    {
      return;
    }
    ItemStack is = ItemHandler.getUsableDualHandedItem(this.grabber);
    if (is.isEmpty() || is.getItem() != PortalGun.itemPortalGun || this.grabbed.getDistance((Entity)this.grabber) > this.grabDistance + grabToleranceTillTeleport() * 1.25D)
    {
      return;
    }

    Vec3d currentMotion = getMotionToGrabPosition(getGrabPosition());
    if (this.grabbed instanceof EntityBlock)
    {
      Vec3d blockReleaseMotion = this.lastGrabFocusMotion.lengthVector() > 0.075D ? currentMotion : new Vec3d(0.0D, 0.0D, 0.0D);
      EntityHelper.setVelocity(this.grabbed, blockReleaseMotion.x, blockReleaseMotion.y, blockReleaseMotion.z);
      this.grabbed.velocityChanged = true;
      this.grabbed.onGround = false;
      this.grabbed.isAirBorne = blockReleaseMotion.lengthVector() > 0.01D;
      return;
    }
    Vec3d releaseMotion = currentMotion.lengthVector() > this.lastGrabMotion.lengthVector() ? currentMotion : this.lastGrabMotion;
    if (releaseMotion.lengthVector() < 0.01D)
    {
      return;
    }
    EntityHelper.setVelocity(this.grabbed, releaseMotion.x, releaseMotion.y, releaseMotion.z);
    this.grabbed.velocityChanged = true;
    this.grabbed.onGround = false;
    this.grabbed.isAirBorne = true;
  }


  public void setup() {
    if (this.time == 0)
    {
      this.currentItem = ItemHandler.getUsableDualHandedItem(this.grabber);
    }
  }


  @SideOnly(Side.CLIENT)
  public void handleClient() {
    if (this.grabber == (Minecraft.getMinecraft()).player) {

      if (this.time == 0) {

        this.soundLoc = new PositionedSoundRecord(SoundIndex.pg_object_use_lp_start, this.grabber.getSoundCategory(), 0.2F, 1.0F, false, 0, ISound.AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
        Minecraft.getMinecraft().getSoundHandler().playSound((ISound)this.soundLoc);
        PortalGun.eventHandlerClient.firingTime = 0;
      }
      else if (this.time == 23) {

        Minecraft.getMinecraft().getSoundHandler().playSound((ISound)new PortalGunGrabSound(SoundIndex.pg_object_use_lp_loop, this.grabber.getSoundCategory(), 0.2F, 1.0F, this));
      } 
      if (PortalGun.eventHandlerClient.firingTime > 4)
      {
        PortalGun.eventHandlerClient.firingTime = 4;
      }
    } 
  }


  @SideOnly(Side.CLIENT)
  public void terminateClient() {
    if (this.soundLoc != null)
    {
      Minecraft.getMinecraft().getSoundHandler().stopSound((ISound)this.soundLoc);
    }
  }
}
