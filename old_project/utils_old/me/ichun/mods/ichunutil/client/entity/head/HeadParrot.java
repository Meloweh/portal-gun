/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.EntityParrot;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadParrot
/*    */   extends HeadBase<EntityParrot>
/*    */ {
/*    */   public float getEyeRotation(EntityParrot living, float partialTick, int eye) {
/* 18 */     return (eye == 0) ? 90.0F : -90.0F;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float getPupilScale(EntityParrot living, float partialTick, int eye) {
/* 24 */     return super.getPupilScale((EntityLivingBase)living, partialTick, eye) * (living.func_192004_dr() ? 1.6F : 1.0F);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadParrot.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */