/*    */ package me.ichun.mods.ichunutil.common.packet.mod;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ public class PacketNewGrabbedEntityId
/*    */   extends AbstractPacket
/*    */ {
/*    */   public boolean grabbed;
/*    */   public int oldId;
/*    */   public int newId;
/*    */   
/*    */   public PacketNewGrabbedEntityId() {}
/*    */   
/*    */   public PacketNewGrabbedEntityId(boolean grabbedd, int oldd, int neww) {
/* 19 */     this.grabbed = grabbedd;
/* 20 */     this.oldId = oldd;
/* 21 */     this.newId = neww;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buffer) {
/* 27 */     buffer.writeBoolean(this.grabbed);
/* 28 */     buffer.writeInt(this.oldId);
/* 29 */     buffer.writeInt(this.newId);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buffer) {
/* 35 */     this.grabbed = buffer.readBoolean();
/* 36 */     this.oldId = buffer.readInt();
/* 37 */     this.newId = buffer.readInt();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 43 */     for (GrabHandler handler : GrabHandler.grabbedEntities.get(Side.CLIENT)) {
/*    */       
/* 45 */       if (this.grabbed) {
/*    */         
/* 47 */         if (handler.grabbedId == this.oldId)
/*    */         {
/* 49 */           handler.grabbedId = this.newId;
/*    */         }
/*    */         
/*    */         continue;
/*    */       } 
/* 54 */       if (handler.grabberId == this.oldId)
/*    */       {
/* 56 */         handler.grabberId = this.newId;
/*    */       }
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public Side receivingSide() {
/* 65 */     return Side.CLIENT;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/mod/PacketNewGrabbedEntityId.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */