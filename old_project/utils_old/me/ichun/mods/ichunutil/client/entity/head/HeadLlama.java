/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.AbstractHorse;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadLlama
/*    */   extends HeadHorse
/*    */ {
/*    */   public float getEyeRotation(AbstractHorse living, float partialTick, int eye) {
/* 20 */     return 0.0F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getHeadPitch(AbstractHorse living, float partialTick, int eye) {
/* 26 */     this.eyeOffsetNormal = new float[] { 0.0F, 0.8875F, 0.375F };
/* 27 */     this.halfInterpupillaryDistanceNormal = 0.14375F;
/* 28 */     this.eyeScaleNormal = 0.8F;
/* 29 */     return (iChunUtil.config.horseEasterEgg == 1) ? 0.0F : super.getHeadPitch(living, partialTick, eye);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void preChildEntHeadRenderCalls(AbstractHorse living, RenderLivingBase render) {
/* 35 */     if (living.func_70631_g_()) {
/*    */       
/* 37 */       float modelScale = 0.0625F;
/* 38 */       if (iChunUtil.config.horseEasterEgg == 1) {
/*    */         
/* 40 */         GlStateManager.func_179152_a(0.625F, 0.45454544F, 0.45454544F);
/* 41 */         GlStateManager.func_179109_b(0.0F, 33.0F * modelScale, 0.0F);
/*    */       }
/*    */       else {
/*    */         
/* 45 */         GlStateManager.func_179152_a(0.71428573F, 0.64935064F, 0.7936508F);
/* 46 */         GlStateManager.func_179109_b(0.0F, 21.0F * modelScale, 0.22F);
/*    */       } 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadLlama.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */