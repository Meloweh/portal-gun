/*     */ package me.ichun.mods.ichunutil.client.module.eula;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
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
/*     */ public class GuiEulaNotifier
/*     */   extends Gui {
/*  17 */   private static final ResourceLocation achievementBg = new ResourceLocation("textures/gui/toasts.png");
/*     */   
/*     */   private Minecraft mc;
/*     */   
/*     */   private static GuiEulaNotifier instance;
/*     */   private static long notificationTime;
/*     */   public static boolean notifyAll;
/*     */   
/*     */   public static void update() {
/*  26 */     if (instance != null)
/*     */     {
/*  28 */       instance.updateWindow();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static void createIfRequired() {
/*  34 */     if (instance == null && !iChunUtil.config.eulaAcknowledged.equalsIgnoreCase("true") && !iChunUtil.config.eulaAcknowledged.equalsIgnoreCase(iChunUtil.proxy.getPlayerName())) {
/*     */       
/*  36 */       instance = new GuiEulaNotifier(Minecraft.func_71410_x());
/*  37 */       notifyUpdates();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public GuiEulaNotifier(Minecraft mc) {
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
/*  70 */     if (notificationTime != 0L) {
/*     */       
/*  72 */       double d0 = (Minecraft.func_71386_F() - notificationTime) / 5000.0D;
/*     */       
/*  74 */       if (d0 < -5.0D || d0 > 1.0D) {
/*     */         
/*  76 */         notificationTime = 0L;
/*  77 */         iChunUtil.config.eulaAcknowledged = iChunUtil.proxy.getPlayerName();
/*  78 */         iChunUtil.config.save();
/*     */         
/*     */         return;
/*     */       } 
/*  82 */       updateWindowScale();
/*  83 */       GlStateManager.func_179097_i();
/*  84 */       GlStateManager.func_179132_a(false);
/*     */       
/*  86 */       GlStateManager.func_179094_E();
/*     */       
/*  88 */       double d1 = d0 * 2.0D;
/*     */       
/*  90 */       if (d1 > 1.0D)
/*     */       {
/*  92 */         d1 = 2.0D - d1;
/*     */       }
/*     */       
/*  95 */       d1 *= 4.0D;
/*  96 */       d1 = 1.0D - d1;
/*     */       
/*  98 */       if (d1 < 0.0D)
/*     */       {
/* 100 */         d1 = 0.0D;
/*     */       }
/*     */       
/* 103 */       d1 *= d1;
/* 104 */       d1 *= d1;
/* 105 */       int i = 0;
/* 106 */       int j = -((int)(d1 * 36.0D));
/* 107 */       GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 108 */       GlStateManager.func_179098_w();
/* 109 */       this.mc.func_110434_K().func_110577_a(achievementBg);
/* 110 */       GlStateManager.func_179140_f();
/* 111 */       func_73729_b(i, j, 0, 0, 160, 32);
/*     */       
/* 113 */       this.mc.field_71466_p.func_78276_b(I18n.func_74838_a("ichunutil.eula.toast1"), i + 10, j + 7, -1);
/* 114 */       this.mc.field_71466_p.func_78276_b(I18n.func_74838_a("ichunutil.eula.toast2"), i + 15, j + 18, -1);
/*     */       
/* 116 */       RenderHelper.func_74520_c();
/*     */       
/* 118 */       GlStateManager.func_179121_F();
/*     */       
/* 120 */       GlStateManager.func_179140_f();
/* 121 */       GlStateManager.func_179132_a(true);
/* 122 */       GlStateManager.func_179126_j();
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/eula/GuiEulaNotifier.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */