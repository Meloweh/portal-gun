/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ 
/*    */ 
/*    */ public class HeadTesting
/*    */   extends HeadBase<EntityLivingBase>
/*    */ {
/*    */   public float getEyeSideOffset(EntityLivingBase living, float partialTick, int eye) {
/* 11 */     this.halfInterpupillaryDistance = 0.125F;
/* 12 */     return super.getEyeSideOffset(living, partialTick, eye);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getEyeScale(EntityLivingBase living, float partialTick, int eye) {
/* 18 */     return 0.4F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getHeadJointOffset(EntityLivingBase living, float partialTick, int eye) {
/* 24 */     return new float[] { 0.0F, -0.625F, 1.0F };
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getEyeOffsetFromJoint(EntityLivingBase living, float partialTick, int eye) {
/* 30 */     return new float[] { 0.0F, -0.03125F, 0.1875F };
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadTesting.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */