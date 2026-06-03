/*    */ package me.ichun.mods.ichunutil.common.grab.handlers;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.item.EntityFallingBlock;
/*    */ 
/*    */ 
/*    */ public class GrabbedFallingBlockHandler
/*    */   implements GrabHandler.GrabbedEntityHandler
/*    */ {
/*    */   public boolean eligible(Entity grabbed) {
/* 12 */     return grabbed instanceof EntityFallingBlock;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void handle(GrabHandler grabHandler) {
/* 18 */     ((EntityFallingBlock)grabHandler.grabbed).field_145812_b = 2;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/grab/handlers/GrabbedFallingBlockHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */