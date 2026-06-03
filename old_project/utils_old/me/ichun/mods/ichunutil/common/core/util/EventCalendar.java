/*     */ package me.ichun.mods.ichunutil.common.core.util;
/*     */ 
/*     */ import java.util.Calendar;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class EventCalendar
/*     */ {
/*     */   private static boolean isNewYear;
/*     */   private static boolean isValentinesDay;
/*     */   private static boolean isPgBirthday;
/*     */   private static boolean isAFDay;
/*     */   private static boolean isHalloween;
/*     */   private static boolean isChristmas;
/*     */   public static int day;
/*     */   
/*     */   public static void checkDate() {
/*  20 */     Calendar calendar = Calendar.getInstance();
/*  21 */     calendar.setTimeInMillis(System.currentTimeMillis());
/*     */     
/*  23 */     day = calendar.get(5);
/*     */     
/*  25 */     switch (calendar.get(2)) {
/*     */ 
/*     */       
/*     */       case 0:
/*  29 */         if (day == 1)
/*     */         {
/*  31 */           isNewYear = true;
/*     */         }
/*     */         break;
/*     */ 
/*     */       
/*     */       case 1:
/*  37 */         if (day == 14)
/*     */         {
/*  39 */           isValentinesDay = true;
/*     */         }
/*     */ 
/*     */       
/*     */       case 2:
/*  44 */         if (day == 9)
/*     */         {
/*  46 */           isPgBirthday = true;
/*     */         }
/*     */         break;
/*     */ 
/*     */       
/*     */       case 3:
/*  52 */         if (day == 1)
/*     */         {
/*  54 */           isAFDay = true;
/*     */         }
/*     */         break;
/*     */ 
/*     */       
/*     */       case 9:
/*  60 */         if (day == 31)
/*     */         {
/*  62 */           isHalloween = true;
/*     */         }
/*     */         break;
/*     */ 
/*     */       
/*     */       case 11:
/*  68 */         if (day == 25)
/*     */         {
/*  70 */           isChristmas = true;
/*     */         }
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean isNewYear() {
/*  79 */     return isNewYear;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isValentinesDay() {
/*  84 */     return isValentinesDay;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isPgBirthday() {
/*  89 */     return isPgBirthday;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isAFDay() {
/*  94 */     return isAFDay;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isHalloween() {
/*  99 */     return isHalloween;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isChristmas() {
/* 104 */     return isChristmas;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/util/EventCalendar.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */