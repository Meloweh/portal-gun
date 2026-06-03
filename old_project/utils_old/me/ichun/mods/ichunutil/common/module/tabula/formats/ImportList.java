/*    */ package me.ichun.mods.ichunutil.common.module.tabula.formats;
/*    */ 
/*    */ import java.io.File;
/*    */ import java.util.HashMap;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.module.tabula.formats.types.ImportTabula;
/*    */ import me.ichun.mods.ichunutil.common.module.tabula.formats.types.Importer;
/*    */ import me.ichun.mods.ichunutil.common.module.tabula.project.ProjectInfo;
/*    */ import org.apache.commons.io.FilenameUtils;
/*    */ 
/*    */ 
/*    */ public class ImportList
/*    */ {
/* 14 */   public static final ImportTabula tabulaImporterInstance = new ImportTabula();
/* 15 */   public static final HashMap<String, Importer> compatibleFormats = new HashMap<String, Importer>()
/*    */     {
/*    */     
/*    */     };
/*    */ 
/*    */ 
/*    */   
/*    */   public static boolean isFileSupported(File file) {
/* 23 */     return (!file.isDirectory() && compatibleFormats.containsKey(FilenameUtils.getExtension(file.getName())));
/*    */   }
/*    */ 
/*    */   
/*    */   public static ProjectInfo createProjectFromFile(File file) {
/* 28 */     if (compatibleFormats.containsKey(FilenameUtils.getExtension(file.getName()))) {
/*    */       
/* 30 */       Importer importer = compatibleFormats.get(FilenameUtils.getExtension(file.getName()));
/*    */       
/*    */       try {
/* 33 */         ProjectInfo projectInfo = importer.createProjectInfo(file);
/* 34 */         projectInfo.projVersion = importer.getProjectVersion();
/* 35 */         projectInfo.repair();
/* 36 */         return projectInfo;
/*    */       }
/* 38 */       catch (Exception e) {
/*    */         
/* 40 */         iChunUtil.LOGGER.warn("Error creating Project for format " + FilenameUtils.getExtension(file.getName()) + " for file " + file.getAbsolutePath() + " by importer " + importer);
/* 41 */         return null;
/*    */       } 
/*    */     } 
/* 44 */     return null;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public static boolean registerImporter(String format, Importer importer) {
/* 55 */     if (compatibleFormats.containsKey(format))
/*    */     {
/* 57 */       return false;
/*    */     }
/* 59 */     compatibleFormats.put(format, importer);
/* 60 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/formats/ImportList.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */