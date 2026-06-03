/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.EntityRabbit;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadRabbit
/*    */   extends HeadBase<EntityRabbit>
/*    */ {
/*    */   public float[] getHeadJointOffset(EntityRabbit living, float partialTick, int eye) {
/* 19 */     float scale = 0.0625F;
/* 20 */     if (living.func_70631_g_()) {
/*    */       
/* 22 */       GlStateManager.func_179152_a(0.56666666F, 0.56666666F, 0.56666666F);
/* 23 */       GlStateManager.func_179109_b(0.0F, 22.0F * scale, 2.0F * scale);
/*    */     }
/*    */     else {
/*    */       
/* 27 */       GlStateManager.func_179152_a(0.6F, 0.6F, 0.6F);
/* 28 */       GlStateManager.func_179109_b(0.0F, 16.0F * scale, 0.0F);
/*    */     } 
/* 30 */     return super.getHeadJointOffset((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadRabbit.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */