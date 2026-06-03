/*    */ package me.ichun.mods.ichunutil.common.core;
/*    */ 
/*    */ import org.apache.logging.log4j.Level;
/*    */ import org.apache.logging.log4j.LogManager;
/*    */ 
/*    */ 
/*    */ public class Logger
/*    */ {
/*    */   public final String modName;
/*    */   public final org.apache.logging.log4j.Logger logger;
/*    */   
/*    */   private Logger(String id) {
/* 13 */     this.modName = id;
/* 14 */     this.logger = LogManager.getLogger(this.modName);
/*    */   }
/*    */ 
/*    */   
/*    */   public void log(Level logLevel, String format, Object... msg) {
/* 19 */     this.logger.log(logLevel, String.format(format, msg));
/*    */   }
/*    */ 
/*    */   
/*    */   public void log(Level logLevel, Object msg) {
/* 24 */     log(logLevel, "%s", new Object[] { msg });
/*    */   }
/*    */ 
/*    */   
/*    */   public void warn(Object msg) {
/* 29 */     log(Level.WARN, msg);
/*    */   }
/*    */ 
/*    */   
/*    */   public void info(Object msg) {
/* 34 */     log(Level.INFO, msg);
/*    */   }
/*    */ 
/*    */   
/*    */   public void error(Object msg) {
/* 39 */     log(Level.ERROR, msg);
/*    */   }
/*    */ 
/*    */   
/*    */   public static Logger createLogger(String modId) {
/* 44 */     return new Logger(modId);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/Logger.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */