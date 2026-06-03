/*    */ package me.ichun.mods.ichunutil.common.packet.mod;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import java.util.HashSet;
/*    */ import me.ichun.mods.ichunutil.client.module.patron.PatronEffectRenderer;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.module.patron.PatronInfo;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ 
/*    */ public class PacketPatrons
/*    */   extends AbstractPacket
/*    */ {
/*    */   public PatronInfo info;
/*    */   public HashSet<PatronInfo> patrons;
/*    */   
/*    */   public PacketPatrons() {}
/*    */   
/*    */   public PacketPatrons(PatronInfo info) {
/* 23 */     this.info = info;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buf) {
/* 29 */     HashSet<PatronInfo> patrons = (this.info != null) ? new HashSet<PatronInfo>() {  } : iChunUtil.eventHandlerServer.patrons;
/*    */ 
/*    */ 
/*    */     
/* 33 */     for (PatronInfo info : patrons) {
/*    */       
/* 35 */       ByteBufUtils.writeUTF8String(buf, info.id);
/* 36 */       buf.writeInt(info.effectType);
/* 37 */       buf.writeBoolean(info.showEffect);
/*    */     } 
/* 39 */     ByteBufUtils.writeUTF8String(buf, "##endPacket");
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buf) {
/* 45 */     this.patrons = new HashSet<>();
/* 46 */     String s = ByteBufUtils.readUTF8String(buf);
/* 47 */     while (!s.equals("##endPacket")) {
/*    */       
/* 49 */       int type = buf.readInt();
/* 50 */       boolean show = buf.readBoolean();
/* 51 */       this.patrons.add(new PatronInfo(s, type, show));
/* 52 */       s = ByteBufUtils.readUTF8String(buf);
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 59 */     for (PatronInfo info : this.patrons) {
/*    */       
/* 61 */       PatronEffectRenderer.patrons.remove(info);
/* 62 */       PatronEffectRenderer.patrons.add(info);
/*    */     } 
/*    */   }
/*    */   
/*    */   public Side receivingSide() {
/* 67 */     return Side.CLIENT;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/mod/PacketPatrons.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */