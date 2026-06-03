/*    */ package me.ichun.mods.ichunutil.api.worldportals;
/*    */ 
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ 
/*    */ public class ApiDummy
/*    */   implements IApi
/*    */ {
/*    */   @SideOnly(Side.CLIENT)
/*    */   public int getRenderLevel() {
/* 12 */     return 0;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public float getCameraRoll(int renderLevel, float partialTick) {
/* 19 */     return 0.0F;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/api/worldportals/ApiDummy.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */