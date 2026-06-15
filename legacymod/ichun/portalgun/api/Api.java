/*    */ package portalgun.api;
/*    */ 
/*    */ import java.lang.reflect.Array;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public final class Api
/*    */ {
/*    */   public static void addBlockIDToGrabList(int blockID) {
/* 12 */     addBlockIDToGrabList(blockID, new int[] { -1 });
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public static void addBlockIDToGrabList(int blockID, int[] metadata) {
/*    */     try {
/* 22 */       Class.forName("portalgun.common.PortalGun").getMethod("addBlockIDToGrabList", new Class[] { Integer.class, Array.newInstance(Integer.class, 0).getClass() }).invoke(null, new Object[] { Integer.valueOf(blockID), metadata });
/* 23 */     } catch (Exception e) {
/* 24 */       throw new RuntimeException(e);
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public static void addEntityToTurretExceptions(Class entityClass) {
/*    */     try {
/* 34 */       Class.forName("portalgun.common.PortalGun").getMethod("addEntityToTurretExceptions", new Class[] { Class.class }).invoke(null, new Object[] { entityClass });
/* 35 */     } catch (Exception e) {
/* 36 */       throw new RuntimeException(e);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/api/Api.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */