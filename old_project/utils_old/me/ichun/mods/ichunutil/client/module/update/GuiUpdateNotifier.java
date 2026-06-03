/*     */ package me.ichun.mods.ichunutil.client.module.update;
/*     */ 
/*     */ import java.util.TreeSet;
/*     */ import me.ichun.mods.ichunutil.common.module.update.UpdateChecker;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.Gui;
/*     */ import net.minecraft.client.gui.ScaledResolution;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.RenderHelper;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class GuiUpdateNotifier
/*     */   extends Gui
/*     */ {
/*  19 */   private static final ResourceLocation achievementBg = new ResourceLocation("textures/gui/toasts.png");
/*     */   
/*     */   private Minecraft mc;
/*     */   
/*     */   private static GuiUpdateNotifier instance;
/*     */   private static long notificationTime;
/*     */   public static boolean notifyAll;
/*     */   
/*     */   public static void update() {
/*  28 */     if (instance == null) {
/*     */       
/*  30 */       if (UpdateChecker.hasCheckedForUpdates() && !UpdateChecker.getModsWithUpdates().isEmpty())
/*     */       {
/*  32 */         instance = new GuiUpdateNotifier(Minecraft.func_71410_x());
/*     */       }
/*     */     }
/*     */     else {
/*     */       
/*  37 */       instance.updateWindow();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public GuiUpdateNotifier(Minecraft mc) {
/*  43 */     this.mc = mc;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void notifyUpdates() {
/*  48 */     notificationTime = Minecraft.func_71386_F() + 5000L;
/*     */   }
/*     */ 
/*     */   
/*     */   private void updateWindowScale() {
/*  53 */     GlStateManager.func_179083_b(0, 0, this.mc.field_71443_c, this.mc.field_71440_d);
/*  54 */     GlStateManager.func_179128_n(5889);
/*  55 */     GlStateManager.func_179096_D();
/*  56 */     GlStateManager.func_179128_n(5888);
/*  57 */     GlStateManager.func_179096_D();
/*  58 */     ScaledResolution scaledresolution = new ScaledResolution(this.mc);
/*  59 */     GlStateManager.func_179086_m(256);
/*  60 */     GlStateManager.func_179128_n(5889);
/*  61 */     GlStateManager.func_179096_D();
/*  62 */     GlStateManager.func_179130_a(0.0D, scaledresolution.func_78326_a(), scaledresolution.func_78328_b(), 0.0D, 1000.0D, 3000.0D);
/*  63 */     GlStateManager.func_179128_n(5888);
/*  64 */     GlStateManager.func_179096_D();
/*  65 */     GlStateManager.func_179109_b(0.0F, 0.0F, -2000.0F);
/*     */   }
/*     */ 
/*     */   
/*     */   public void updateWindow() {
/*  70 */     if (notificationTime != 0L && this.mc.field_71439_g != null) {
/*     */       
/*  72 */       double d0 = (Minecraft.func_71386_F() - notificationTime) / 3000.0D;
/*     */       
/*  74 */       if (d0 < -5.0D || d0 > 1.0D) {
/*     */         
/*  76 */         notificationTime = 0L;
/*     */         
/*     */         return;
/*     */       } 
/*  80 */       updateWindowScale();
/*  81 */       GlStateManager.func_179097_i();
/*  82 */       GlStateManager.func_179132_a(false);
/*     */       
/*  84 */       GlStateManager.func_179094_E();
/*     */       
/*  86 */       int count = 0;
/*  87 */       TreeSet<UpdateChecker.ModVersionInfo> updates = UpdateChecker.getModsWithUpdates();
/*  88 */       for (UpdateChecker.ModVersionInfo info : updates) {
/*     */         
/*  90 */         if (!notifyAll && !info.isModClientOnly) {
/*     */           continue;
/*     */         }
/*     */         
/*  94 */         double d1 = d0 * 2.0D;
/*     */         
/*  96 */         if (d1 > 1.0D)
/*     */         {
/*  98 */           d1 = 2.0D - d1;
/*     */         }
/*     */         
/* 101 */         d1 *= 4.0D;
/* 102 */         d1 = 1.0D - d1;
/*     */         
/* 104 */         if (d1 < 0.0D)
/*     */         {
/* 106 */           d1 = 0.0D;
/*     */         }
/*     */         
/* 109 */         d1 *= d1;
/* 110 */         d1 *= d1;
/* 111 */         int i = 0;
/* 112 */         int j = (int)(32.0D * count * (1.0D - d1)) - (int)(d1 * 36.0D);
/* 113 */         GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 114 */         GlStateManager.func_179098_w();
/* 115 */         this.mc.func_110434_K().func_110577_a(achievementBg);
/* 116 */         GlStateManager.func_179140_f();
/* 117 */         func_73729_b(i, j, 0, 0, 160, 32);
/*     */         
/* 119 */         this.mc.field_71466_p.func_78276_b(I18n.func_74838_a("ichunutil.gui.newUpdate"), i + 10, j + 7, -256);
/* 120 */         this.mc.field_71466_p.func_78276_b(info.modName + " - " + info.modVersionNew, i + 15, j + 18, -1);
/*     */         
/* 122 */         RenderHelper.func_74520_c();
/*     */         
/* 124 */         count++;
/*     */       } 
/*     */       
/* 127 */       GlStateManager.func_179121_F();
/*     */       
/* 129 */       GlStateManager.func_179140_f();
/* 130 */       GlStateManager.func_179132_a(true);
/* 131 */       GlStateManager.func_179126_j();
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/update/GuiUpdateNotifier.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */