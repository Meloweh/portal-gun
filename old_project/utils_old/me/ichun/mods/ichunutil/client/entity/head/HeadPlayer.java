/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ 
/*    */ public class HeadPlayer
/*    */   extends HeadBase<EntityPlayer>
/*    */ {
/*    */   public float[] getHeadJointOffset(EntityPlayer living, float partialTick, int eye) {
/* 12 */     if (living.func_70093_af())
/*    */     {
/* 14 */       GlStateManager.func_179109_b(0.0F, 0.2F, 0.0F);
/*    */     }
/* 16 */     return super.getHeadJointOffset((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getHeadPitch(EntityPlayer living, float partialTick, int eye) {
/* 22 */     if (living.func_184613_cA())
/*    */     {
/* 24 */       return -45.0F;
/*    */     }
/* 26 */     return super.getHeadPitch((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadPlayer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */