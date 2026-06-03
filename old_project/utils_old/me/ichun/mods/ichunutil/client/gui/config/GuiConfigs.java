/*     */ package me.ichun.mods.ichunutil.client.gui.config;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowCats;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowConfigs;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowSetter;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementToggle;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.client.gui.ScaledResolution;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import org.lwjgl.input.Keyboard;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GuiConfigs
/*     */   extends IWorkspace
/*     */ {
/*     */   public int oriScale;
/*     */   public GuiScreen oriScreen;
/*     */   public WindowConfigs windowConfigs;
/*     */   public WindowCats windowCats;
/*     */   public WindowSetter windowSetter;
/*     */   public boolean needsRestart;
/*     */   public int keyBindTimeout;
/*     */   
/*     */   public GuiConfigs(GuiScreen screen) {
/*  37 */     Minecraft mc = Minecraft.func_71410_x();
/*     */     
/*  39 */     this.oriScale = mc.field_71474_y.field_74335_Z;
/*  40 */     mc.field_71474_y.field_74335_Z = 2;
/*     */     
/*  42 */     this.oriScreen = screen;
/*     */     
/*  44 */     this.windowConfigs = new WindowConfigs(this, 0, 0, 0, 0, 0, 0);
/*  45 */     this.windowCats = new WindowCats(this, 0, 0, 0, 0, 0, 0);
/*  46 */     this.windowSetter = new WindowSetter(this, 0, 0, 0, 0, 0, 0);
/*  47 */     addWindowOnTop((Window)this.windowConfigs);
/*  48 */     addWindowOnTop((Window)this.windowCats);
/*  49 */     addWindowOnTop((Window)this.windowSetter);
/*     */     
/*  51 */     for (ConfigBase config : ConfigHandler.configs)
/*     */     {
/*  53 */       config.enterConfigScreen();
/*     */     }
/*     */     
/*  56 */     this.tooltipTime = 0;
/*     */   }
/*     */ 
/*     */   
/*     */   public GuiConfigs(int scale, GuiScreen screen) {
/*  61 */     this(screen);
/*  62 */     this.oriScale = scale;
/*  63 */     this.oriScreen = screen;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73866_w_() {
/*  69 */     super.func_73866_w_();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_146281_b() {
/*  75 */     for (ConfigBase config : ConfigHandler.configs)
/*     */     {
/*  77 */       config.exitConfigScreen();
/*     */     }
/*     */     
/*  80 */     Keyboard.enableRepeatEvents(false);
/*     */     
/*  82 */     (Minecraft.func_71410_x()).field_71474_y.field_74335_Z = this.oriScale;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73876_c() {
/*  88 */     super.func_73876_c();
/*  89 */     if (this.keyBindTimeout > 0)
/*     */     {
/*  91 */       this.keyBindTimeout--;
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void addToDock(int i, Window w) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canClickOnElement(Window window, Element element) {
/* 103 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void needsRestart() {
/* 108 */     if (!this.needsRestart) {
/*     */       
/* 110 */       this.windowConfigs.elements.add(new ElementToggle((Window)this.windowConfigs, this.windowConfigs.width - 16 - 10, this.windowConfigs.height - 22, 16, 16, -100, true, 1, 1, "!", "ichunutil.config.gui.needsRestart", true));
/* 111 */       this.windowConfigs.resized();
/*     */     } 
/* 113 */     this.needsRestart = true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73863_a(int mouseX, int mouseY, float renderTick) {
/* 119 */     Minecraft mc = Minecraft.func_71410_x();
/*     */     
/* 121 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */     
/* 123 */     ScaledResolution resolution = new ScaledResolution(mc);
/* 124 */     GlStateManager.func_179128_n(5889);
/* 125 */     GlStateManager.func_179096_D();
/* 126 */     GlStateManager.func_179130_a(0.0D, resolution.func_78327_c(), resolution.func_78324_d(), 0.0D, -5000.0D, 5000.0D);
/* 127 */     GlStateManager.func_179128_n(5888);
/* 128 */     GlStateManager.func_179096_D();
/*     */     
/* 130 */     GlStateManager.func_179094_E();
/*     */     
/* 132 */     GlStateManager.func_179082_a(this.currentTheme.workspaceBackground[0] / 255.0F, this.currentTheme.workspaceBackground[1] / 255.0F, this.currentTheme.workspaceBackground[2] / 255.0F, 255.0F);
/* 133 */     GlStateManager.func_179086_m(16640);
/*     */     
/* 135 */     boolean onWindow = drawWindows(mouseX, mouseY);
/*     */     
/* 137 */     int scroll = Mouse.getDWheel();
/*     */     
/* 139 */     updateElementHovered(mouseX, mouseY, scroll);
/*     */     
/* 141 */     GlStateManager.func_179121_F();
/*     */     
/* 143 */     updateKeyStates();
/*     */     
/* 145 */     updateWindowDragged(mouseX, mouseY);
/*     */     
/* 147 */     updateElementDragged(mouseX, mouseY);
/*     */     
/* 149 */     GlStateManager.func_179128_n(5889);
/* 150 */     GlStateManager.func_179096_D();
/* 151 */     GlStateManager.func_179130_a(0.0D, resolution.func_78327_c(), resolution.func_78324_d(), 0.0D, 1000.0D, 3000.0D);
/* 152 */     GlStateManager.func_179128_n(5888);
/* 153 */     GlStateManager.func_179096_D();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73869_a(char c, int key) {
/* 159 */     if (key == 1) {
/*     */       
/* 161 */       this.field_146297_k.func_147108_a(this.oriScreen);
/*     */       
/* 163 */       if (this.field_146297_k.field_71462_r == null)
/*     */       {
/* 165 */         this.field_146297_k.func_71381_h();
/*     */       }
/*     */     }
/* 168 */     else if (this.elementSelected != null) {
/*     */       
/* 170 */       this.elementSelected.keyInput(c, key);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/GuiConfigs.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */