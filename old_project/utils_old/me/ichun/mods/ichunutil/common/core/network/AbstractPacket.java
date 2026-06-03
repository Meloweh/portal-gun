/*    */ package me.ichun.mods.ichunutil.common.core.network;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public abstract class AbstractPacket
/*    */ {
/*    */   public abstract void writeTo(ByteBuf paramByteBuf);
/*    */   
/*    */   public abstract void readFrom(ByteBuf paramByteBuf);
/*    */   
/*    */   public abstract void execute(Side paramSide, EntityPlayer paramEntityPlayer);
/*    */   
/*    */   public abstract Side receivingSide();
/*    */   
/*    */   public boolean requiresMainThread() {
/* 35 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/network/AbstractPacket.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */