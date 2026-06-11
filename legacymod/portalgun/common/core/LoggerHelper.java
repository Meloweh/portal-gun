/*    */ package portalgun.common.core;
/*    */ 
/*    */ import cpw.mods.fml.common.FMLLog;
/*    */ import java.util.logging.Level;
/*    */ import java.util.logging.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class LoggerHelper
/*    */ {
/* 11 */   private static Logger logger = Logger.getLogger("PortalGun");
/*    */ 
/*    */   
/*    */   public static void init() {
/* 15 */     logger.setParent(FMLLog.getLogger());
/*    */   }
/*    */ 
/*    */   
/*    */   public static void log(Level logLevel, String message) {
/* 20 */     logger.log(logLevel, message);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/LoggerHelper.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */