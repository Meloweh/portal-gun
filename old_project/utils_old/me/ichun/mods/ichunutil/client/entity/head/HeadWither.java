/*     */ package me.ichun.mods.ichunutil.client.entity.head;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.boss.EntityWither;
/*     */ 
/*     */ public class HeadWither extends HeadBase<EntityWither> {
/*   8 */   public float[] headJointSideHeadLeft = new float[] { -0.625F, -0.25F, 0.0F };
/*   9 */   public float[] headJointSideHeadRight = new float[] { 0.5F, -0.25F, 0.0F };
/*  10 */   public float[] eyeOffsetSideHead = new float[] { 0.0625F, 0.125F, 0.25F };
/*  11 */   public float halfInterpupillaryDistanceSideHead = 0.15625F;
/*  12 */   public float eyeScaleSideHead = 0.75F;
/*     */ 
/*     */   
/*     */   public HeadWither() {
/*  16 */     this.headJoint = new float[] { 0.0F, 0.0F, 0.0F };
/*  17 */     this.eyeOffset = new float[] { 0.0F, 0.0F, 0.25F };
/*  18 */     this.halfInterpupillaryDistance = 0.125F;
/*  19 */     this.eyeScale = 1.0F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int getEyeCount(EntityWither living) {
/*  25 */     return 6;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float getEyeScale(EntityWither living, float partialTick, int eye) {
/*  31 */     if (eye > 1)
/*     */     {
/*  33 */       return this.eyeScaleSideHead;
/*     */     }
/*  35 */     return this.eyeScale;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float getHeadYaw(EntityWither living, float partialTick, int eye) {
/*  41 */     if (eye <= 1)
/*     */     {
/*  43 */       return super.getHeadYaw((EntityLivingBase)living, partialTick, eye);
/*     */     }
/*     */ 
/*     */     
/*  47 */     return living.func_82207_a((eye <= 3) ? 1 : 0) - living.field_70760_ar + (living.field_70761_aq - living.field_70760_ar) * partialTick;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public float getHeadPitch(EntityWither living, float partialTick, int eye) {
/*  54 */     if (eye <= 1)
/*     */     {
/*  56 */       return super.getHeadPitch((EntityLivingBase)living, partialTick, eye);
/*     */     }
/*     */ 
/*     */     
/*  60 */     return living.func_82210_r((eye <= 3) ? 1 : 0);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public float getEyeSideOffset(EntityWither living, float partialTick, int eye) {
/*  67 */     if (eye <= 1)
/*     */     {
/*  69 */       return (eye % 2 == 0) ? this.halfInterpupillaryDistance : -this.halfInterpupillaryDistance;
/*     */     }
/*     */ 
/*     */     
/*  73 */     return (eye % 2 == 0) ? this.halfInterpupillaryDistanceSideHead : -this.halfInterpupillaryDistanceSideHead;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public float[] getEyeOffsetFromJoint(EntityWither living, float partialTick, int eye) {
/*  80 */     if (eye <= 1)
/*     */     {
/*  82 */       return this.eyeOffset;
/*     */     }
/*     */ 
/*     */     
/*  86 */     return this.eyeOffsetSideHead;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public float[] getHeadJointOffset(EntityWither living, float partialTick, int eye) {
/*  93 */     if (eye <= 1)
/*     */     {
/*  95 */       return super.getHeadJointOffset((EntityLivingBase)living, partialTick, eye);
/*     */     }
/*  97 */     if (eye <= 3)
/*     */     {
/*  99 */       return this.headJointSideHeadLeft;
/*     */     }
/*     */ 
/*     */     
/* 103 */     return this.headJointSideHeadRight;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadWither.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */