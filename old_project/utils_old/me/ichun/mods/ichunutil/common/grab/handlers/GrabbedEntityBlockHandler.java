/*    */ package me.ichun.mods.ichunutil.common.grab.handlers;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*    */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*    */ import net.minecraft.entity.Entity;
/*    */ 
/*    */ 
/*    */ public class GrabbedEntityBlockHandler
/*    */   implements GrabHandler.GrabbedEntityHandler
/*    */ {
/*    */   public boolean eligible(Entity grabbed) {
/* 12 */     return grabbed instanceof EntityBlock;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void handle(GrabHandler grabHandler) {
/* 18 */     ((EntityBlock)grabHandler.grabbed).timeExisting = 2;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/grab/handlers/GrabbedEntityBlockHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */