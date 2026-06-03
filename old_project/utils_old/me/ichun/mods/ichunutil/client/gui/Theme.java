/*     */ package me.ichun.mods.ichunutil.client.gui;
/*     */ 
/*     */ import java.lang.reflect.Field;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.IListable;
/*     */ 
/*     */ public class Theme
/*     */   implements IListable
/*     */ {
/*   9 */   private static transient Theme instance = new Theme();
/*     */   
/*     */   public transient String filename;
/*     */   
/*  13 */   public String name = "Default";
/*  14 */   public String author = "iChun";
/*     */   
/*  16 */   public int[] workspaceBackground = new int[] { 204, 204, 204 };
/*  17 */   public int[] windowBorder = new int[] { 150, 150, 150 };
/*  18 */   public int[] windowBackground = new int[] { 34, 34, 34 };
/*  19 */   public int[] tabBorder = new int[] { 255, 255, 255 };
/*  20 */   public int[] tabSideInactive = new int[] { 100, 100, 100 };
/*     */   
/*  22 */   public int[] elementInputBackgroundInactive = new int[] { 60, 60, 60 };
/*  23 */   public int[] elementInputBackgroundHover = new int[] { 70, 70, 70 };
/*  24 */   public int[] elementInputBorder = new int[] { 140, 140, 140 };
/*  25 */   public int[] elementInputUpDownHover = new int[] { 170, 170, 170 };
/*  26 */   public int[] elementInputUpDownClick = new int[] { 100, 100, 100 };
/*     */   
/*  28 */   public int[] elementButtonBackgroundInactive = new int[] { 60, 60, 60 };
/*  29 */   public int[] elementButtonBackgroundHover = new int[] { 70, 70, 70 };
/*  30 */   public int[] elementButtonBorder = new int[] { 140, 140, 140 };
/*  31 */   public int[] elementButtonClick = new int[] { 100, 100, 100 };
/*  32 */   public int[] elementButtonToggle = new int[] { 120, 120, 120 };
/*  33 */   public int[] elementButtonToggleHover = new int[] { 170, 170, 170 };
/*     */   
/*  35 */   public int[] elementProjectTabActive = new int[] { 60, 60, 60 };
/*  36 */   public int[] elementProjectTabHover = new int[] { 100, 100, 100 };
/*  37 */   public int[] elementProjectTabFont = new int[] { 140, 140, 140 };
/*  38 */   public int[] elementProjectTabFontChanges = new int[] { 255, 255, 255 };
/*     */   
/*  40 */   public int[] elementTreeBorder = new int[] { 100, 100, 100 };
/*  41 */   public int[] elementTreeScrollBar = new int[] { 34, 34, 34 };
/*  42 */   public int[] elementTreeScrollBarBorder = new int[] { 60, 60, 60 };
/*     */   
/*  44 */   public int[] elementTreeItemBorder = new int[] { 40, 40, 40 };
/*  45 */   public int[] elementTreeItemBg = new int[] { 60, 60, 60 };
/*  46 */   public int[] elementTreeItemBgSelect = new int[] { 100, 100, 100 };
/*  47 */   public int[] elementTreeItemBgHover = new int[] { 120, 120, 120 };
/*     */   
/*  49 */   public int[] fontChat = new int[] { 220, 220, 220 };
/*  50 */   public int[] font = new int[] { 255, 255, 255 };
/*  51 */   public int[] fontDim = new int[] { 150, 150, 150 };
/*     */ 
/*     */   
/*     */   public static Theme getInstance() {
/*  55 */     return instance;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void loadTheme(Theme themeToLoad) {
/*  60 */     loadTheme(instance, themeToLoad);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void loadTheme(Theme theme, Theme themeToLoad) {
/*  65 */     if (theme == null || themeToLoad == null || theme.getClass() != themeToLoad.getClass()) {
/*     */       return;
/*     */     }
/*     */ 
/*     */     
/*  70 */     Class<?> clz = themeToLoad.getClass();
/*  71 */     while (clz != Object.class) {
/*     */       
/*  73 */       Field[] fields = clz.getDeclaredFields();
/*     */       
/*     */       try {
/*  76 */         for (Field f : fields)
/*     */         {
/*  78 */           Object obj = f.get(themeToLoad);
/*  79 */           if (obj != null)
/*     */           {
/*  81 */             f.set(theme, obj);
/*     */           }
/*     */         }
/*     */       
/*  85 */       } catch (Exception exception) {}
/*     */ 
/*     */       
/*  88 */       clz = clz.getSuperclass();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static Theme copyInstance() {
/*  94 */     return copyTheme(instance);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static Theme copyTheme(Theme newTheme) {
/*     */     try {
/* 101 */       Theme theme = (Theme)newTheme.getClass().newInstance();
/* 102 */       loadTheme(theme, newTheme);
/* 103 */       return theme;
/*     */     }
/* 105 */     catch (Exception e) {
/*     */       
/* 107 */       return null;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void changeColour(int[] set, int r, int g, int b) {
/* 113 */     set[0] = r;
/* 114 */     set[1] = g;
/* 115 */     set[2] = b;
/*     */   }
/*     */ 
/*     */   
/*     */   public static int getAsHex(int[] set) {
/* 120 */     return (set[0] << 16) + (set[1] << 8) + set[2];
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getName() {
/* 126 */     return this.name + " - " + this.author;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean localizable() {
/* 132 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/Theme.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */