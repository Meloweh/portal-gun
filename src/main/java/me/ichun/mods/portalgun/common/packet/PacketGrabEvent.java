package me.ichun.mods.portalgun.common.packet;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import me.ichun.mods.ichunutil.common.iChunUtil;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PacketGrabEvent
  extends AbstractPacket
{
  public String ident;
  public int grabberId;
  public int grabbedId;
  public float dist;
  public boolean grabbed;

  public PacketGrabEvent() {}

  public PacketGrabEvent(String identifier, int grabberId, int grabbedId, float grabDistance, boolean grabbing) {
    this.ident = identifier;
    this.grabberId = grabberId;
    this.grabbedId = grabbedId;
    this.dist = grabDistance;
    this.grabbed = grabbing;
  }


  public void writeTo(ByteBuf buffer) {
    ByteBufUtils.writeUTF8String(buffer, this.ident);
    buffer.writeInt(this.grabberId);
    buffer.writeInt(this.grabbedId);
    buffer.writeFloat(this.dist);
    buffer.writeBoolean(this.grabbed);
  }


  public void readFrom(ByteBuf buffer) {
    this.ident = ByteBufUtils.readUTF8String(buffer);
    this.grabberId = buffer.readInt();
    this.grabbedId = buffer.readInt();
    this.dist = buffer.readFloat();
    this.grabbed = buffer.readBoolean();
  }


  public void execute(Side side, EntityPlayer player) {
    handleClient();
  }


  public Side receivingSide() {
    return Side.CLIENT;
  }


  @SideOnly(Side.CLIENT)
  public void handleClient() {
    ArrayList<GrabHandler> grabbedEntities = (ArrayList<GrabHandler>)GrabHandler.grabbedEntities.get(Side.CLIENT);
    ArrayList<PortalGunGrabHandler> handlers = new ArrayList<>();
    for (GrabHandler handler : GrabHandler.grabbedEntities.get(Side.CLIENT)) {

      if (handler instanceof PortalGunGrabHandler)
      {
        handlers.add((PortalGunGrabHandler)handler);
      }
    } 

    if (this.grabbed) {

      boolean has = false;
      for (PortalGunGrabHandler handler : handlers) {

        if (handler.identifier.equals(this.ident)) {

          has = true;
          if (handler.grabberId != this.grabberId || handler.grabbedId != this.grabbedId) {

            handler.grabber = null;
            handler.grabbed = null;
            handler.grabberId = this.grabberId;
            handler.grabbedId = this.grabbedId;
            handler.getIDs();
          } 
          handler.grabDistance = this.dist;
          break;
        } 
      } 
      if (!has)
      {
        PortalGunGrabHandler handler = new PortalGunGrabHandler(this.ident, this.grabberId, this.grabbedId, this.dist);
        grabbedEntities.add(handler);
        handler.getIDs();
        ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)(Minecraft.getMinecraft()).player);
        if (this.grabberId == (Minecraft.getMinecraft()).player.getEntityId() && is.getItem() == PortalGun.itemPortalGun)
        {
          iChunUtil.proxy.nudgeHand(15.0F);
        }
      }

    } else {

      for (PortalGunGrabHandler handler : handlers) {

        if (handler.identifier.equals(this.ident)) {

          grabbedEntities.remove(handler);
          handler.terminate();
          ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)(Minecraft.getMinecraft()).player);
          if (this.grabberId == (Minecraft.getMinecraft()).player.getEntityId() && is.getItem() == PortalGun.itemPortalGun)
          {
            iChunUtil.proxy.nudgeHand(15.0F);
          }
          break;
        } 
      } 
    } 
  }
}
