/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.boss.EntityDragon;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadDragon
/*    */   extends HeadBase<EntityDragon>
/*    */ {
/*    */   public float yaw;
/*    */   public float pitch;
/*    */   public float roll;
/*    */   
/*    */   public float getHeadYaw(EntityDragon living, float partialTick, int eye) {
/* 22 */     return this.yaw;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getHeadPitch(EntityDragon living, float partialTick, int eye) {
/* 28 */     return this.pitch;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getHeadJointOffset(EntityDragon living, float partialTick, int eye) {
/* 34 */     float f = living.field_70991_bC + (living.field_70988_bD - living.field_70991_bC) * partialTick;
/* 35 */     float f1 = (float)(Math.sin((f * 6.2831855F - 1.0F)) + 1.0D);
/* 36 */     f1 = (f1 * f1 + f1 * 2.0F) * 0.05F;
/* 37 */     GlStateManager.func_179109_b(0.0F, f1 - 2.0F, -3.0F);
/* 38 */     GlStateManager.func_179114_b(f1 * 2.0F, 1.0F, 0.0F, 0.0F);
/*    */     
/* 40 */     float f2 = 20.0F;
/* 41 */     float f4 = 0.0F;
/* 42 */     double[] adouble = living.func_70974_a(6, partialTick);
/* 43 */     float f6 = updateRotations(living.func_70974_a(5, partialTick)[0] - living.func_70974_a(10, partialTick)[0]);
/* 44 */     float f7 = updateRotations(living.func_70974_a(5, partialTick)[0] + (f6 / 2.0F));
/* 45 */     float f8 = f * 6.2831855F;
/* 46 */     float f3 = -12.0F;
/*    */ 
/*    */     
/* 49 */     for (int i = 0; i < 5; i++) {
/*    */       
/* 51 */       double[] adouble1 = living.func_70974_a(5 - i, partialTick);
/* 52 */       float f9 = (float)Math.cos((i * 0.45F + f8)) * 0.15F;
/* 53 */       double rotateAngleY = (updateRotations(adouble1[0] - adouble[0]) * 0.017453292F * 1.5F);
/* 54 */       double rotateAngleX = (f9 + living.func_184667_a(i, adouble, adouble1) * 0.017453292F * 1.5F * 5.0F);
/* 55 */       f2 = (float)(f2 + Math.sin(rotateAngleX) * 10.0D);
/* 56 */       f3 = (float)(f3 - Math.cos(rotateAngleY) * Math.cos(rotateAngleX) * 10.0D);
/* 57 */       f4 = (float)(f4 - Math.sin(rotateAngleY) * Math.cos(rotateAngleX) * 10.0D);
/*    */     } 
/*    */     
/* 60 */     this.headJoint[1] = -(f2 / 16.0F);
/* 61 */     this.headJoint[2] = -(f3 / 16.0F);
/* 62 */     this.headJoint[0] = -(f4 / 16.0F);
/*    */     
/* 64 */     double[] adouble2 = living.func_70974_a(0, partialTick);
/* 65 */     this.yaw = (float)Math.toDegrees((updateRotations(adouble2[0] - adouble[0]) * 0.017453292F));
/* 66 */     this.pitch = (float)Math.toDegrees((updateRotations(living.func_184667_a(6, adouble, adouble2)) * 0.017453292F * 1.5F * 5.0F));
/* 67 */     this.roll = (float)Math.toDegrees((-updateRotations(adouble2[0] - f7) * 0.017453292F));
/*    */     
/* 69 */     return this.headJoint;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean affectedByInvisibility(EntityDragon living, int eye) {
/* 75 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean doesEyeGlow(EntityDragon living, int eye) {
/* 81 */     return true;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   private float updateRotations(double p_78214_1_) {
/* 87 */     while (p_78214_1_ >= 180.0D)
/*    */     {
/* 89 */       p_78214_1_ -= 360.0D;
/*    */     }
/*    */     
/* 92 */     while (p_78214_1_ < -180.0D)
/*    */     {
/* 94 */       p_78214_1_ += 360.0D;
/*    */     }
/*    */     
/* 97 */     return (float)p_78214_1_;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadDragon.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */