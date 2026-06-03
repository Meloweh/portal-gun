/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntitySpider;
/*    */ 
/*    */ public class HeadSpider extends HeadBase<EntitySpider> {
/*  8 */   public float halfInterpupillaryDistance2 = 0.125F;
/*  9 */   public float halfInterpupillaryDistance3 = 0.25F;
/* 10 */   public float[] eyeOffset2 = new float[] { 0.0F, 0.1875F, 0.5F };
/* 11 */   public float[] eyeOffset3 = new float[] { 0.0F, 0.0625F, 0.46875F };
/*    */ 
/*    */   
/*    */   public HeadSpider() {
/* 15 */     this.eyeOffset = new float[] { 0.0F, 0.0F, 0.5F };
/* 16 */     this.irisColour = new float[] { 0.8F, 0.0F, 0.0F };
/* 17 */     this.halfInterpupillaryDistance = 0.0625F;
/* 18 */     this.eyeScale = 0.8F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public int getEyeCount(EntitySpider living) {
/* 24 */     return 6;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeSideOffset(EntitySpider living, float partialTick, int eye) {
/* 30 */     if (eye <= 1)
/*    */     {
/* 32 */       return (eye % 2 == 0) ? this.halfInterpupillaryDistance : -this.halfInterpupillaryDistance;
/*    */     }
/* 34 */     if (eye <= 3)
/*    */     {
/* 36 */       return (eye % 2 == 0) ? this.halfInterpupillaryDistance2 : -this.halfInterpupillaryDistance2;
/*    */     }
/*    */ 
/*    */     
/* 40 */     return (eye % 2 == 0) ? this.halfInterpupillaryDistance3 : -this.halfInterpupillaryDistance3;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeRotation(EntitySpider living, float partialTick, int eye) {
/* 47 */     if (eye >= 4)
/*    */     {
/* 49 */       return (eye % 2 == 0) ? 45.0F : -45.0F;
/*    */     }
/* 51 */     return 0.0F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getEyeOffsetFromJoint(EntitySpider living, float partialTick, int eye) {
/* 57 */     if (eye <= 1)
/*    */     {
/* 59 */       return this.eyeOffset;
/*    */     }
/* 61 */     if (eye <= 3)
/*    */     {
/* 63 */       return this.eyeOffset2;
/*    */     }
/*    */ 
/*    */     
/* 67 */     return this.eyeOffset3;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean affectedByInvisibility(EntitySpider living, int eye) {
/* 74 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean doesEyeGlow(EntitySpider living, int eye) {
/* 80 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadSpider.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */