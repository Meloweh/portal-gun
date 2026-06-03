/*    */ package me.ichun.mods.ichunutil.common.packet.mod;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.module.patron.PatronInfo;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ public class PacketPatronInfo
/*    */   extends AbstractPacket
/*    */ {
/*    */   public String playerId;
/*    */   public int patronRewardType;
/*    */   public boolean showPatronReward;
/*    */   
/*    */   public PacketPatronInfo() {}
/*    */   
/*    */   public PacketPatronInfo(String playerId, int patronRewardType, boolean showPatronReward) {
/* 21 */     this.playerId = playerId;
/* 22 */     this.patronRewardType = patronRewardType;
/* 23 */     this.showPatronReward = showPatronReward;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buf) {
/* 29 */     ByteBufUtils.writeUTF8String(buf, this.playerId);
/* 30 */     buf.writeInt(this.patronRewardType);
/* 31 */     buf.writeBoolean(this.showPatronReward);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buf) {
/* 37 */     this.playerId = ByteBufUtils.readUTF8String(buf);
/* 38 */     this.patronRewardType = buf.readInt();
/* 39 */     this.showPatronReward = buf.readBoolean();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 45 */     PatronInfo info = new PatronInfo(this.playerId, this.patronRewardType, this.showPatronReward);
/* 46 */     iChunUtil.eventHandlerServer.patrons.remove(info);
/* 47 */     iChunUtil.eventHandlerServer.patrons.add(info);
/* 48 */     iChunUtil.channel.sendToAll(new PacketPatrons(info));
/*    */   }
/*    */   
/*    */   public Side receivingSide() {
/* 52 */     return Side.SERVER;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/mod/PacketPatronInfo.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */