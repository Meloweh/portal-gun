/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntityGuardian;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadGuardian
/*    */   extends HeadBase<EntityGuardian>
/*    */ {
/*    */   public int getEyeCount(EntityGuardian living) {
/* 20 */     return 1;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getIrisColours(EntityGuardian living, float partialTick, int eye) {
/* 26 */     return this.irisColour;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getPupilColours(EntityGuardian living, float partialTick, int eye) {
/* 32 */     return this.pupilColour;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadGuardian.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */