/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.EntityBat;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadBat
/*    */   extends HeadBase<EntityBat>
/*    */ {
/*    */   public float getHeadYaw(EntityBat living, float partialTick, int eye) {
/* 16 */     if (living.func_82235_h())
/*    */     {
/* 18 */       return -super.getHeadYaw((EntityLivingBase)living, partialTick, eye);
/*    */     }
/*    */ 
/*    */     
/* 22 */     return super.getHeadYaw((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadBat.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */