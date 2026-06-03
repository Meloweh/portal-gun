/*    */ package me.ichun.mods.ichunutil.common.thread;
/*    */ 
/*    */ import com.google.gson.Gson;
/*    */ import java.io.InputStreamReader;
/*    */ import java.io.Reader;
/*    */ import java.net.URL;
/*    */ import java.net.UnknownHostException;
/*    */ import java.util.Map;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.module.update.UpdateChecker;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ThreadGetResources
/*    */   extends Thread
/*    */ {
/*    */   private static final String patronList = "https://raw.github.com/iChun/iChunUtil/master/src/main/resources/assets/ichunutil/mod/patrons.json";
/*    */   private static final String versionList = "https://raw.github.com/iChun/iChunUtil/master/src/main/resources/assets/ichunutil/mod/versions.json";
/*    */   private final Side side;
/*    */   
/*    */   public ThreadGetResources(Side side) {
/* 24 */     setName("iChunUtil Online Resource Thread");
/* 25 */     setDaemon(true);
/* 26 */     this.side = side;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void run() {
/* 33 */     if (this.side.isClient()) {
/*    */       
/*    */       try {
/*    */         
/* 37 */         Gson gson = new Gson();
/* 38 */         Reader fileIn = new InputStreamReader((new URL("https://raw.github.com/iChun/iChunUtil/master/src/main/resources/assets/ichunutil/mod/patrons.json")).openStream());
/* 39 */         String[] json = (String[])gson.fromJson(fileIn, String[].class);
/* 40 */         fileIn.close();
/*    */         
/* 42 */         if (json != null)
/*    */         {
/* 44 */           for (String s : json) {
/*    */             
/* 46 */             if (s.replaceAll("-", "").equalsIgnoreCase(iChunUtil.proxy.getPlayerId()))
/*    */             {
/* 48 */               iChunUtil.userIsPatron = true;
/* 49 */               iChunUtil.config.reveal(new String[] { "showPatronReward", "patronRewardType" });
/*    */             }
/*    */           
/*    */           } 
/*    */         }
/* 54 */       } catch (UnknownHostException e) {
/*    */         
/* 56 */         iChunUtil.LOGGER.warn("Error retrieving iChunUtil patron list: UnknownHostException. Is your internet connection working?");
/*    */       }
/* 58 */       catch (Exception e) {
/*    */         
/* 60 */         iChunUtil.LOGGER.warn("Error retrieving iChunUtil patron list.");
/* 61 */         e.printStackTrace();
/*    */       } 
/*    */     }
/*    */     
/*    */     try {
/* 66 */       Gson gson = new Gson();
/* 67 */       Reader fileIn = new InputStreamReader((new URL("https://raw.github.com/iChun/iChunUtil/master/src/main/resources/assets/ichunutil/mod/versions.json")).openStream());
/* 68 */       UpdateChecker.processModsList((Map)gson.fromJson(fileIn, Map.class));
/*    */     }
/* 70 */     catch (UnknownHostException e) {
/*    */       
/* 72 */       iChunUtil.LOGGER.warn("Error retrieving mods versions list: UnknownHostException. Is your internet connection working?");
/*    */     }
/* 74 */     catch (Exception e) {
/*    */       
/* 76 */       iChunUtil.LOGGER.warn("Error retrieving mods versions list.");
/* 77 */       e.printStackTrace();
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/thread/ThreadGetResources.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */