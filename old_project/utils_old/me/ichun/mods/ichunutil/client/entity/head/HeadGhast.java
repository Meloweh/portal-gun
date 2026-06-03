/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntityGhast;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadGhast
/*    */   extends HeadBase<EntityGhast>
/*    */ {
/*    */   public float getEyeScale(EntityGhast living, float partialTick, int eye) {
/* 18 */     if (living.func_110182_bF())
/*    */     {
/* 20 */       return this.eyeScale;
/*    */     }
/* 22 */     return 0.0F;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadGhast.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */