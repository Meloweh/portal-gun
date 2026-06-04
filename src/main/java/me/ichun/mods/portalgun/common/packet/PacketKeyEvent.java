package me.ichun.mods.portalgun.common.packet;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashSet;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.core.SoundIndex;
import me.ichun.mods.portalgun.common.item.ItemPortalGun;
import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;


public class PacketKeyEvent
  extends AbstractPacket
{
  public int event;

  public PacketKeyEvent() {}

  public PacketKeyEvent(int event) {
    this.event = event;
  }


  public void writeTo(ByteBuf buf) {
    buf.writeInt(this.event);
  }


  public void readFrom(ByteBuf buf) {
    this.event = buf.readInt();
  }


  public void execute(Side side, EntityPlayer player) {
    ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)player);
    boolean isHoldingPortalGun = (is.getItem() == PortalGun.itemPortalGun);
    switch (this.event) {


      case 0:
      case 1:
      case 2:
        if (isHoldingPortalGun) {

          NBTTagCompound tag = is.getTagCompound();
          if (tag == null) {

            ItemPortalGun.setRandomNBTTags(is, player);
            tag = is.getTagCompound();
          } 
          if (tag != null) {

            HashSet<PortalInfo> infos = (PortalGun.eventHandlerServer.getWorldSaveData(player.world.provider.getDimension())).portalList;
            ArrayList<PortalInfo> infoToRemove = new ArrayList<>();
            for (PortalInfo info : infos) {

              if (info.uuid.equals(tag.getString("uuid")) && info.channelName.equals(tag.getString("channelName")) && (this.event == 0 || (this.event == 1 && info.isTypeA) || (this.event == 2 && !info.isTypeA)))
              {
                infoToRemove.add(info);
              }
            } 
            for (PortalInfo info : infoToRemove) {

              PortalPlacement placement = info.getPortalPlacement(player.world);
              if (placement != null)
              {
                placement.remove(BlockPos.ORIGIN);
              }
              else if (info.isMoonPortal())
              {
                PortalGun.eventHandlerServer.updatePortalInfo(player.world, info, true);
              }
            } 
            EntityHelper.playSoundAtEntity((Entity)player, SoundIndex.pg_wpn_portal_fizzler_shimmy, player.getSoundCategory(), 0.2F, 1.0F);
          } 
        } 
        break;


      case 3:
      case 4:
        if (isHoldingPortalGun) {

          if (GrabHandler.hasHandlerType((EntityLivingBase)player, Side.SERVER, PortalGunGrabHandler.class)) {

            PortalGunHelper.tryGrab((EntityLivingBase)player);

            break;
          } 
          PortalGunHelper.shootPortal((EntityLivingBase)player, is, (this.event == 3));
        } 
        break;


      case 5:
        if (!PortalGunHelper.tryGrab((EntityLivingBase)player) && isHoldingPortalGun)
        {
          EntityHelper.playSoundAtEntity((Entity)player, SoundIndex.pg_object_use_failure, player.getSoundCategory(), 0.2F, 1.0F);
        }
        break;
    } 
  }


  public Side receivingSide() {
    return Side.SERVER;
  }
}
