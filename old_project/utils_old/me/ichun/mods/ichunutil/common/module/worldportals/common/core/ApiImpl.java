/*    */ package me.ichun.mods.ichunutil.common.module.worldportals.common.core;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.worldportals.IApi;
/*    */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ 
/*    */ public class ApiImpl
/*    */   implements IApi
/*    */ {
/*    */   @SideOnly(Side.CLIENT)
/*    */   public int getRenderLevel() {
/* 14 */     return WorldPortalRenderer.renderLevel;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public float getCameraRoll(int renderLevel, float partialTick) {
/* 21 */     return WorldPortalRenderer.getRollFactor(renderLevel, partialTick);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/core/ApiImpl.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */