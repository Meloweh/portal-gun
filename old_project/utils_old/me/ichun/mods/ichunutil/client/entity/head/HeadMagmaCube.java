/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntityMagmaCube;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadMagmaCube
/*    */   extends HeadBase<EntityMagmaCube>
/*    */ {
/*    */   public float getEyeScale(EntityMagmaCube living, float partialTick, int eye) {
/* 16 */     float squishFactor = living.field_70812_c + (living.field_70811_b - living.field_70812_c) * partialTick;
/* 17 */     if (squishFactor <= 0.0F)
/*    */     {
/* 19 */       return this.eyeScale;
/*    */     }
/*    */ 
/*    */     
/* 23 */     return this.eyeScale + squishFactor * 1.5F;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getHeadJointOffset(EntityMagmaCube living, float partialTick, int eye) {
/* 30 */     float squishFactor = living.field_70812_c + (living.field_70811_b - living.field_70812_c) * partialTick;
/* 31 */     if (squishFactor <= 0.0F)
/*    */     {
/* 33 */       return super.getHeadJointOffset((EntityLivingBase)living, partialTick, eye);
/*    */     }
/*    */ 
/*    */     
/* 37 */     return new float[] { 0.0F, -(0.0F - squishFactor * 2.5F) / 16.0F, 0.0F };
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadMagmaCube.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */