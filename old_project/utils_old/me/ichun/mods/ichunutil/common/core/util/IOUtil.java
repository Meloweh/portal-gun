/*     */ package me.ichun.mods.ichunutil.common.core.util;
/*     */ import java.awt.image.BufferedImage;
/*     */ import java.io.ByteArrayInputStream;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.File;
/*     */ import java.io.FileInputStream;
/*     */ import java.io.IOException;
/*     */ import java.io.InputStream;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import java.security.MessageDigest;
/*     */ import java.text.DecimalFormat;
/*     */ import java.util.Locale;
/*     */ import java.util.zip.GZIPInputStream;
/*     */ import java.util.zip.GZIPOutputStream;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ 
/*     */ public class IOUtil {
/*     */   public static boolean areBufferedImagesEqual(BufferedImage img1, BufferedImage img2) {
/*  19 */     if (img1 == null && img2 == null)
/*     */     {
/*  21 */       return true;
/*     */     }
/*  23 */     if (img1 == null || img2 == null)
/*     */     {
/*  25 */       return false;
/*     */     }
/*  27 */     if (img1.getWidth() == img2.getWidth() && img1.getHeight() == img2.getHeight()) {
/*     */       
/*  29 */       for (int x = 0; x < img1.getWidth(); x++) {
/*     */         
/*  31 */         for (int y = 0; y < img1.getHeight(); y++)
/*     */         {
/*  33 */           if (img1.getRGB(x, y) != img2.getRGB(x, y))
/*     */           {
/*  35 */             return false;
/*     */           }
/*     */         }
/*     */       
/*     */       } 
/*     */     } else {
/*     */       
/*  42 */       return false;
/*     */     } 
/*  44 */     return true;
/*     */   }
/*     */   public static final int IDENTIFIER_LENGTH = 20;
/*     */   
/*     */   public static void renameFilesToLowerCaseInDir(File dir) {
/*  49 */     File[] files = dir.listFiles();
/*  50 */     for (File file : files) {
/*     */       
/*  52 */       if (file.isDirectory()) {
/*     */         
/*  54 */         renameFilesToLowerCaseInDir(file);
/*     */       }
/*  56 */       else if (!file.getName().equals(file.getName().toLowerCase(Locale.ROOT))) {
/*     */         
/*  58 */         String name = file.getName().toLowerCase();
/*  59 */         File newFile = new File(dir, name);
/*  60 */         if (file.renameTo(newFile)) {
/*     */           
/*  62 */           System.out.println("Renaming " + file.getAbsolutePath() + " to " + newFile.getAbsolutePath());
/*     */         }
/*     */         else {
/*     */           
/*  66 */           System.out.println("Failed to rename " + file.getAbsolutePath() + " to " + newFile.getAbsolutePath());
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*  77 */   static final byte[] HEX_CHAR_TABLE = new byte[] { 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 97, 98, 99, 100, 101, 102 };
/*     */ 
/*     */   
/*     */   private static byte[] createChecksum(File filename) throws Exception {
/*  81 */     InputStream fis = new FileInputStream(filename);
/*     */     
/*  83 */     byte[] buffer = new byte[1024];
/*  84 */     MessageDigest complete = MessageDigest.getInstance("MD5");
/*     */ 
/*     */     
/*     */     while (true) {
/*  88 */       int numRead = fis.read(buffer);
/*  89 */       if (numRead > 0)
/*     */       {
/*  91 */         complete.update(buffer, 0, numRead);
/*     */       }
/*     */       
/*  94 */       if (numRead == -1) {
/*  95 */         fis.close();
/*  96 */         return complete.digest();
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   public static String getMD5Checksum(File file) {
/*     */     try {
/* 103 */       byte[] b = createChecksum(file);
/* 104 */       String hex = getHexString(b);
/* 105 */       return hex;
/*     */     }
/* 107 */     catch (Exception e) {
/*     */       
/* 109 */       iChunUtil.LOGGER.warn("Failed to generate MD5 checksum for " + file.getName());
/* 110 */       return null;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private static String getHexString(byte[] raw) throws UnsupportedEncodingException {
/* 116 */     byte[] hex = new byte[2 * raw.length];
/* 117 */     int index = 0;
/*     */     
/* 119 */     for (byte b : raw) {
/*     */       
/* 121 */       int v = b & 0xFF;
/* 122 */       hex[index++] = HEX_CHAR_TABLE[v >>> 4];
/* 123 */       hex[index++] = HEX_CHAR_TABLE[v & 0xF];
/*     */     } 
/* 125 */     return new String(hex, "ASCII");
/*     */   }
/*     */ 
/*     */   
/*     */   public static String readableFileSize(long size) {
/* 130 */     if (size <= 0L)
/*     */     {
/* 132 */       return "0";
/*     */     }
/* 134 */     String[] units = { "B", "kB", "MB", "GB", "TB" };
/* 135 */     int digitGroups = (int)(Math.log10(size) / Math.log10(1024.0D));
/* 136 */     return (new DecimalFormat("#,##0.#")).format(size / Math.pow(1024.0D, digitGroups)) + " " + units[digitGroups];
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static byte[] compress(String string) throws IOException {
/* 142 */     ByteArrayOutputStream os = new ByteArrayOutputStream(string.length());
/* 143 */     GZIPOutputStream gos = new GZIPOutputStream(os);
/* 144 */     gos.write(string.getBytes());
/* 145 */     gos.close();
/* 146 */     byte[] compressed = os.toByteArray();
/* 147 */     os.close();
/* 148 */     return compressed;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static String decompress(byte[] compressed) throws IOException {
/* 154 */     int BUFFER_SIZE = 32;
/* 155 */     ByteArrayInputStream is = new ByteArrayInputStream(compressed);
/* 156 */     GZIPInputStream gis = new GZIPInputStream(is, 32);
/* 157 */     StringBuilder string = new StringBuilder();
/* 158 */     byte[] data = new byte[32];
/*     */     int bytesRead;
/* 160 */     while ((bytesRead = gis.read(data)) != -1)
/*     */     {
/* 162 */       string.append(new String(data, 0, bytesRead));
/*     */     }
/* 164 */     gis.close();
/* 165 */     is.close();
/* 166 */     return string.toString();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/util/IOUtil.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */