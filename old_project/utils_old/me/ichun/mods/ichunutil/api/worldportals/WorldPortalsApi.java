/*    */ package me.ichun.mods.ichunutil.api.worldportals;
/*    */ 
/*    */ public class WorldPortalsApi
/*    */ {
/*  5 */   private static IApi apiImpl = new ApiDummy();
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public static IApi getApiImpl() {
/* 14 */     return apiImpl;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public static void setApiImpl(IApi apiImpl) {
/* 25 */     WorldPortalsApi.apiImpl = apiImpl;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/api/worldportals/WorldPortalsApi.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */