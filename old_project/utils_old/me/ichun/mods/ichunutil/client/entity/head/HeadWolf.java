/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.EntityWolf;
/*    */ 
/*    */ public class HeadWolf extends HeadBase<EntityWolf> {
/* 10 */   public float[] eyeOffsetTame = new float[] { -0.0625F, 0.0625F, 0.125F };
/* 11 */   public float[] irisColourAngry = new float[] { 0.7137255F, 0.05882353F, 0.05882353F };
/* 12 */   public float[] pupilColourAngry = new float[] { 0.89411765F, 0.18039216F, 0.18039216F };
/*    */ 
/*    */   
/*    */   public HeadWolf() {
/* 16 */     this.eyeOffset = new float[] { -0.0625F, 0.03125F, 0.125F };
/* 17 */     this.eyeScale = 0.65F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeScale(EntityWolf living, float partialTick, int eye) {
/* 23 */     if (living.func_70909_n())
/*    */     {
/* 25 */       return 0.75F;
/*    */     }
/* 27 */     return this.eyeScale;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getEyeOffsetFromJoint(EntityWolf living, float partialTick, int eye) {
/* 33 */     if (living.func_70909_n())
/*    */     {
/* 35 */       return this.eyeOffsetTame;
/*    */     }
/* 37 */     return this.eyeOffset;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getIrisColours(EntityWolf living, float partialTick, int eye) {
/* 43 */     if (living.func_70919_bu())
/*    */     {
/* 45 */       return this.irisColourAngry;
/*    */     }
/* 47 */     return this.irisColour;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getPupilColours(EntityWolf living, float partialTick, int eye) {
/* 53 */     if (living.func_70919_bu())
/*    */     {
/* 55 */       return this.pupilColourAngry;
/*    */     }
/* 57 */     return this.pupilColour;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void preChildEntHeadRenderCalls(EntityWolf living, RenderLivingBase render) {
/* 63 */     if (living.func_70631_g_()) {
/*    */       
/* 65 */       float modelScale = 0.0625F;
/* 66 */       GlStateManager.func_179109_b(0.0F, 5.0F * modelScale, 2.0F * modelScale);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadWolf.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */