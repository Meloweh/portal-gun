/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntityPigZombie;
/*    */ 
/*    */ public class HeadPigZombie extends HeadBase<EntityPigZombie> {
/*  9 */   public float[] eyeOffsetSkin = new float[] { -0.021875F, 0.28125F, 0.28125F };
/* 10 */   public float eyeScaleSkin = 0.65F;
/*    */ 
/*    */   
/*    */   public HeadPigZombie() {
/* 14 */     this.headJoint = new float[] { 0.0F, 0.0F, 0.0F };
/* 15 */     this.eyeOffset = new float[] { 0.0F, 0.28125F, 0.25F };
/* 16 */     this.halfInterpupillaryDistance = 0.1875F;
/* 17 */     this.eyeScale = 0.8F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeScale(EntityPigZombie living, float partialTick, int eye) {
/* 23 */     if (eye == 1 && !living.func_70631_g_())
/*    */     {
/* 25 */       return this.eyeScaleSkin;
/*    */     }
/* 27 */     return this.eyeScale;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getEyeOffsetFromJoint(EntityPigZombie living, float partialTick, int eye) {
/* 33 */     if (eye == 1 && !living.func_70631_g_())
/*    */     {
/* 35 */       return this.eyeOffsetSkin;
/*    */     }
/* 37 */     return this.eyeOffset;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getHeadJointOffset(EntityPigZombie living, float partialTick, int eye) {
/* 43 */     if (living.func_70093_af())
/*    */     {
/* 45 */       GlStateManager.func_179109_b(0.0F, 0.2F, 0.0F);
/*    */     }
/* 47 */     return super.getHeadJointOffset((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadPigZombie.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */