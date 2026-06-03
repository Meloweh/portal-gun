/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.EntityOcelot;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadOcelot
/*    */   extends HeadBase<EntityOcelot>
/*    */ {
/* 17 */   public float[][] pupilColourAssortment = new float[][] { { 0.050980393F, 0.49803922F, 0.78431374F }, { 0.3019608F, 0.5372549F, 0.050980393F }, { 0.12156863F, 0.43529412F, 0.19607843F } };
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getPupilColours(EntityOcelot living, float partialTick, int eye) {
/* 27 */     this.livingRand.setSeed((Math.abs(living.hashCode()) * 1231));
/* 28 */     return this.pupilColourAssortment[this.livingRand.nextInt(3)];
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void preChildEntHeadRenderCalls(EntityOcelot living, RenderLivingBase render) {
/* 34 */     if (living.func_70631_g_()) {
/*    */       
/* 36 */       float modelScale = 0.0625F;
/* 37 */       GlStateManager.func_179152_a(0.75F, 0.75F, 0.75F);
/* 38 */       GlStateManager.func_179109_b(0.0F, 10.0F * modelScale, 4.0F * modelScale);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadOcelot.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */