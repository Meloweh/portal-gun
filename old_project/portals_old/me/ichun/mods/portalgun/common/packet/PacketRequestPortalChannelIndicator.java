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
/*    */ public class PacketRequestPortalChannelIndicator
/*    */   extends AbstractPacket
/*    */ {
/*    */   public String uuid;
/*    */   public String channel;
/*    */   public int dimension;
/*    */   
/*    */   public PacketRequestPortalChannelIndicator() {}
/*    */   
/*    */   public PacketRequestPortalChannelIndicator(String user, String chan, int dim) {
/* 21 */     this.uuid = user;
/* 22 */     this.channel = chan;
/* 23 */     this.dimension = dim;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buf) {
/* 29 */     ByteBufUtils.writeUTF8String(buf, this.uuid);
/* 30 */     ByteBufUtils.writeUTF8String(buf, this.channel);
/* 31 */     buf.writeInt(this.dimension);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buf) {
/* 37 */     this.uuid = ByteBufUtils.readUTF8String(buf);
/* 38 */     this.channel = ByteBufUtils.readUTF8String(buf);
/* 39 */     this.dimension = buf.readInt();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 45 */     ChannelIndicator indicator = PortalGun.eventHandlerServer.getPortalChannelIndicator(player, this.uuid, this.channel, this.dimension);
/* 46 */     PortalGun.channel.sendTo(new PacketPortalChannelIndicator(indicator.info.uuid, indicator.info.channelName, indicator.dimension, indicator.info.colourA, indicator.portalAAvailable, indicator.info.colourB, indicator.portalBAvailable), player);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public Side receivingSide() {
/* 52 */     return Side.SERVER;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/packet/PacketRequestPortalChannelIndicator.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */