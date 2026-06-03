/*    */ package me.ichun.mods.ichunutil.common.grab.handlers;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.projectile.EntityFireball;
/*    */ 
/*    */ 
/*    */ public class GrabbedFireballHandler
/*    */   implements GrabHandler.GrabbedEntityHandler
/*    */ {
/*    */   public boolean eligible(Entity grabbed) {
/* 12 */     return grabbed instanceof EntityFireball;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void handle(GrabHandler grabHandler) {
/* 18 */     EntityFireball fireball = (EntityFireball)grabHandler.grabbed;
/* 19 */     fireball.field_70232_b = fireball.field_70233_c = fireball.field_70230_d = 0.0D;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/grab/handlers/GrabbedFireballHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */