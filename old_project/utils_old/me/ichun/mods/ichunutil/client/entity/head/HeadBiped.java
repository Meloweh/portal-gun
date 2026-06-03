/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ 
/*    */ 
/*    */ public class HeadBiped
/*    */   extends HeadBase<EntityLivingBase>
/*    */ {
/*    */   public float[] getHeadJointOffset(EntityLivingBase living, float partialTick, int eye) {
/* 12 */     if (living.func_70093_af())
/*    */     {
/* 14 */       GlStateManager.func_179109_b(0.0F, 0.2F, 0.0F);
/*    */     }
/* 16 */     return super.getHeadJointOffset(living, partialTick, eye);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadBiped.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */