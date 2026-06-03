/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntityEnderman;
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
/*    */ public class HeadEnderman
/*    */   extends HeadBase<EntityEnderman>
/*    */ {
/*    */   public float getPupilScale(EntityEnderman living, float partialTick, int eye) {
/* 20 */     if (living.func_70823_r())
/*    */     {
/* 22 */       return 0.4F;
/*    */     }
/* 24 */     return super.getPupilScale((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean affectedByInvisibility(EntityEnderman living, int eye) {
/* 30 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean doesEyeGlow(EntityEnderman living, int eye) {
/* 36 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadEnderman.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */