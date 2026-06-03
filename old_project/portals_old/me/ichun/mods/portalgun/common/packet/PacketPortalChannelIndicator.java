/*    */ package me.ichun.mods.portalgun.common.packet;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import me.ichun.mods.portalgun.common.PortalGun;
/*    */ import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ public class PacketPortalChannelIndicator
/*    */   extends AbstractPacket
/*    */ {
/*    */   public String uuid;
/*    */   public String channelName;
/*    */   public int dimension;
/*    */   public int portalAColour;
/*    */   public boolean portalAAvailable;
/*    */   public int portalBColour;
/*    */   public boolean portalBAvailable;
/*    */   
/*    */   public PacketPortalChannelIndicator() {}
/*    */   
/*    */   public PacketPortalChannelIndicator(String uuid, String channelName, int dimension, int portalAColour, boolean portalAAvailable, int portalBColour, boolean portalBAvailable) {
/* 25 */     this.uuid = uuid;
/* 26 */     this.channelName = channelName;
/* 27 */     this.dimension = dimension;
/* 28 */     this.portalAColour = portalAColour;
/* 29 */     this.portalAAvailable = portalAAvailable;
/* 30 */     this.portalBColour = portalBColour;
/* 31 */     this.portalBAvailable = portalBAvailable;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buf) {
/* 37 */     ByteBufUtils.writeUTF8String(buf, this.uuid);
/* 38 */     ByteBufUtils.writeUTF8String(buf, this.channelName);
/* 39 */     buf.writeInt(this.dimension);
/* 40 */     buf.writeInt(this.portalAColour);
/* 41 */     buf.writeBoolean(this.portalAAvailable);
/* 42 */     buf.writeInt(this.portalBColour);
/* 43 */     buf.writeBoolean(this.portalBAvailable);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buf) {
/* 49 */     this.uuid = ByteBufUtils.readUTF8String(buf);
/* 50 */     this.channelName = ByteBufUtils.readUTF8String(buf);
/* 51 */     this.dimension = buf.readInt();
/* 52 */     this.portalAColour = buf.readInt();
/* 53 */     this.portalAAvailable = buf.readBoolean();
/* 54 */     this.portalBColour = buf.readInt();
/* 55 */     this.portalBAvailable = buf.readBoolean();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 61 */     ChannelIndicator indicator = PortalGun.eventHandlerClient.getPortalChannelIndicator(this.uuid, this.channelName, this.dimension);
/* 62 */     indicator.info.setColour(this.portalAColour, this.portalBColour);
/* 63 */     indicator.setPortalAStatus(this.portalAAvailable).setPortalBStatus(this.portalBAvailable);
/* 64 */     PortalGun.eventHandlerClient.requestedChannels.remove(indicator);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public Side receivingSide() {
/* 70 */     return Side.CLIENT;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/packet/PacketPortalChannelIndicator.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */