/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.AbstractHorse;
/*    */ 
/*    */ public class HeadHorse extends HeadBase<AbstractHorse> {
/* 11 */   public float[] eyeOffsetNormal = new float[] { 0.0F, 0.53125F, -0.09375F };
/* 12 */   public float halfInterpupillaryDistanceNormal = 0.15625F;
/* 13 */   public float eyeScaleNormal = 0.6F;
/*    */ 
/*    */   
/*    */   public HeadHorse() {
/* 17 */     this.eyeOffset = new float[] { 0.0F, 0.375F, 0.3125F };
/* 18 */     this.halfInterpupillaryDistance = 0.1875F;
/* 19 */     this.eyeScale = 0.9F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getEyeOffsetFromJoint(AbstractHorse living, float partialTick, int eye) {
/* 25 */     return (iChunUtil.config.horseEasterEgg == 1) ? this.eyeOffset : this.eyeOffsetNormal;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeSideOffset(AbstractHorse living, float partialTick, int eye) {
/* 31 */     return (iChunUtil.config.horseEasterEgg == 1) ? ((eye == 0) ? this.halfInterpupillaryDistance : -this.halfInterpupillaryDistance) : ((eye == 0) ? this.halfInterpupillaryDistanceNormal : -this.halfInterpupillaryDistanceNormal);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeScale(AbstractHorse living, float partialTick, int eye) {
/* 37 */     return (iChunUtil.config.horseEasterEgg == 1) ? this.eyeScale : this.eyeScaleNormal;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeRotation(AbstractHorse living, float partialTick, int eye) {
/* 43 */     return (iChunUtil.config.horseEasterEgg == 1) ? 0.0F : ((eye == 0) ? 90.0F : -90.0F);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getHeadYaw(AbstractHorse living, float partialTick, int eye) {
/* 49 */     return (iChunUtil.config.horseEasterEgg == 1) ? 180.0F : super.getHeadYaw((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getHeadPitch(AbstractHorse living, float partialTick, int eye) {
/* 55 */     return (iChunUtil.config.horseEasterEgg == 1) ? (float)Math.toDegrees((living.func_110223_p(partialTick) * 0.7853982F)) : super.getHeadPitch((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void preChildEntHeadRenderCalls(AbstractHorse living, RenderLivingBase render) {
/* 61 */     if (living.func_70631_g_()) {
/*    */       
/* 63 */       float f1 = living.func_110254_bY();
/*    */       
/* 65 */       if (iChunUtil.config.horseEasterEgg == 1) {
/*    */         
/* 67 */         GlStateManager.func_179152_a(f1, f1, f1);
/* 68 */         GlStateManager.func_179109_b(0.0F, 1.35F * (1.0F - f1), 0.0F);
/*    */       }
/*    */       else {
/*    */         
/* 72 */         float f = living.func_110258_o(0.0F);
/* 73 */         float f2 = 0.5F + f1 * f1 * 0.5F;
/* 74 */         GlStateManager.func_179152_a(f2, f2, f2);
/*    */         
/* 76 */         if (f <= 0.0F) {
/*    */           
/* 78 */           GlStateManager.func_179109_b(0.0F, 1.35F * (1.0F - f1), 0.0F);
/*    */         }
/*    */         else {
/*    */           
/* 82 */           GlStateManager.func_179109_b(0.0F, 0.9F * (1.0F - f1) * f + 1.35F * (1.0F - f1) * (1.0F - f), 0.15F * (1.0F - f1) * f);
/*    */         } 
/*    */       } 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadHorse.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */