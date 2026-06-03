/*     */ package me.ichun.mods.ichunutil.common.module.update;
/*     */ 
/*     */ import com.google.common.collect.Ordering;
/*     */ import java.util.Comparator;
/*     */ import java.util.Map;
/*     */ import java.util.TreeSet;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
/*     */ 
/*     */ 
/*     */ public class UpdateChecker
/*     */ {
/*  13 */   private static TreeSet<ModVersionInfo> registeredMods = new TreeSet<>((Comparator<? super ModVersionInfo>)Ordering.natural());
/*  14 */   private static TreeSet<ModVersionInfo> modsWithUpdates = new TreeSet<>((Comparator<? super ModVersionInfo>)Ordering.natural());
/*     */   
/*     */   private static boolean updatesChecked;
/*     */   
/*     */   private static boolean requireLogging;
/*     */   
/*     */   public static TreeSet<ModVersionInfo> getModsWithUpdates() {
/*  21 */     return modsWithUpdates;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void registerMod(ModVersionInfo info) {
/*  26 */     registeredMods.add(info);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void processModsList(Map<String, Object> json) {
/*  31 */     for (ModVersionInfo info : registeredMods) {
/*     */       
/*  33 */       Map<String, String> versionInfo = (Map<String, String>)json.get(info.modName);
/*  34 */       if (versionInfo != null && versionInfo.containsKey(info.mcVersion)) {
/*     */         
/*  36 */         DefaultArtifactVersion defaultArtifactVersion1 = new DefaultArtifactVersion(info.modVersion);
/*     */         
/*  38 */         String lat = versionInfo.get(info.mcVersion);
/*  39 */         DefaultArtifactVersion defaultArtifactVersion2 = new DefaultArtifactVersion(lat);
/*     */         
/*  41 */         int diff = defaultArtifactVersion2.compareTo(defaultArtifactVersion1);
/*     */         
/*  43 */         if (diff > 0) {
/*     */           
/*  45 */           info.modVersionNew = lat.trim();
/*  46 */           modsWithUpdates.add(info);
/*  47 */           if (requireLogging && !info.isModClientOnly)
/*     */           {
/*  49 */             iChunUtil.LOGGER.info("[NEW UPDATE AVAILABLE] " + info.modName + " - " + info.modVersionNew);
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/*  55 */     requireLogging = false;
/*  56 */     updatesChecked = true;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean hasCheckedForUpdates() {
/*  61 */     return updatesChecked;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void serverStarted() {
/*  66 */     if (hasCheckedForUpdates()) {
/*     */       
/*  68 */       getModsWithUpdates().stream().filter(info -> !info.isModClientOnly).forEach(info -> iChunUtil.LOGGER.info("[NEW UPDATE AVAILABLE] " + info.modName + " - " + info.modVersionNew));
/*     */     }
/*     */     else {
/*     */       
/*  72 */       requireLogging = true;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static class ModVersionInfo
/*     */     implements Comparable<ModVersionInfo>
/*     */   {
/*     */     public final String modName;
/*     */     public final String mcVersion;
/*     */     public final String modVersion;
/*     */     public final boolean isModClientOnly;
/*     */     public String modVersionNew;
/*     */     
/*     */     public ModVersionInfo(String modName, String mcVersion, String modVersion, boolean isModClientOnly) {
/*  87 */       this.modName = modName;
/*  88 */       this.mcVersion = mcVersion;
/*  89 */       this.modVersion = modVersion;
/*  90 */       this.isModClientOnly = isModClientOnly;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public boolean equals(Object o) {
/*  96 */       return (o instanceof ModVersionInfo && ((ModVersionInfo)o).modName.equals(this.modName));
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public int compareTo(ModVersionInfo o) {
/* 102 */       return this.modName.compareTo(o.modName);
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/update/UpdateChecker.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */