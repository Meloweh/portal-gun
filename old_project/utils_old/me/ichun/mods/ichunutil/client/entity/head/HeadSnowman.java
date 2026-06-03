/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntitySnowman;
/*    */ 
/*    */ public class HeadSnowman extends HeadBase<EntitySnowman> {
/*  8 */   public float[] eyeOffsetNoPumpkinLeft = new float[] { 0.0F, 0.34375F, 0.21875F };
/*  9 */   public float[] eyeOffsetNoPumpkinRight = new float[] { 0.0F, 0.375F, 0.21875F };
/*    */   
/*    */   public HeadSnowman() {
/* 12 */     this.eyeOffset = new float[] { 0.0F, 0.46875F, 0.3125F };
/* 13 */     this.halfInterpupillaryDistance = 0.09375F;
/* 14 */     this.eyeScale = 1.0F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getEyeOffsetFromJoint(EntitySnowman living, float partialTick, int eye) {
/* 20 */     if (living.func_184748_o())
/*    */     {
/* 22 */       return this.eyeOffset;
/*    */     }
/*    */ 
/*    */     
/* 26 */     if (eye == 0)
/*    */     {
/* 28 */       return this.eyeOffsetNoPumpkinRight;
/*    */     }
/* 30 */     return this.eyeOffsetNoPumpkinLeft;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeScale(EntitySnowman living, float partialTick, int eye) {
/* 37 */     if (living.func_184748_o())
/*    */     {
/* 39 */       return this.eyeScale;
/*    */     }
/*    */ 
/*    */     
/* 43 */     return (eye == 0) ? 0.65F : 0.75F;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadSnowman.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */