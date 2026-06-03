/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collections;
/*     */ import java.util.List;
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ 
/*     */ public class ElementTextWrapper
/*     */   extends Element
/*     */ {
/*  15 */   public ArrayList<String> text = new ArrayList<>();
/*     */   
/*     */   public double sliderProg;
/*     */   
/*     */   public boolean showBorder;
/*     */   
/*     */   public int spacerL;
/*     */   
/*     */   public int spacerR;
/*     */   public int spacerU;
/*     */   public int spacerD;
/*     */   
/*     */   public ElementTextWrapper(Window window, int x, int y, int w, int h, int ID, boolean igMin, boolean border, String... lines) {
/*  28 */     super(window, x, y, w, h, ID, igMin);
/*     */     
/*  30 */     this.showBorder = border;
/*     */     
/*  32 */     this.spacerL = x;
/*  33 */     this.spacerR = this.parent.width - x - this.width;
/*  34 */     this.spacerU = y;
/*  35 */     this.spacerD = this.parent.height - y - this.height;
/*     */     
/*  37 */     Collections.addAll(this.text, lines);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  43 */     RendererHelper.endGlScissor();
/*  44 */     RendererHelper.startGlScissor(getPosX(), getPosY(), this.width, this.height);
/*     */     
/*  46 */     GlStateManager.func_179094_E();
/*  47 */     int lineHeight = 0;
/*     */     
/*  49 */     for (int i = 0; i < this.text.size(); i++) {
/*     */       
/*  51 */       String msg = this.text.get(i);
/*     */       
/*  53 */       List list = this.parent.workspace.getFontRenderer().func_78271_c(msg, this.width - 12);
/*     */       
/*  55 */       for (int j = 0; j < list.size(); j++)
/*     */       {
/*  57 */         lineHeight += (this.parent.workspace.getFontRenderer()).field_78288_b + 2;
/*     */       }
/*     */     } 
/*  60 */     lineHeight += 4;
/*     */     
/*  62 */     if (lineHeight > this.height)
/*     */     {
/*  64 */       GlStateManager.func_179109_b(0.0F, (float)((this.height - lineHeight) * this.sliderProg), 0.0F);
/*     */     }
/*     */     
/*  67 */     drawText(mouseX, mouseY, hover);
/*     */     
/*  69 */     GlStateManager.func_179121_F();
/*     */     
/*  71 */     RendererHelper.endGlScissor();
/*  72 */     if (this.parent.isTab) {
/*     */       
/*  74 */       RendererHelper.startGlScissor(this.parent.posX + 1, this.parent.posY + 1 + 12, this.parent.getWidth() - 2, this.parent.getHeight() - 2 - 12);
/*     */     }
/*     */     else {
/*     */       
/*  78 */       RendererHelper.startGlScissor(this.parent.posX + 1, this.parent.posY + 1, this.parent.getWidth() - 2, this.parent.getHeight() - 2);
/*     */     } 
/*     */     
/*  81 */     if (this.showBorder) {
/*     */       
/*  83 */       int x1 = getPosX();
/*  84 */       int x2 = getPosX() + this.width;
/*  85 */       int y1 = getPosY();
/*  86 */       int y2 = getPosY() + this.height;
/*     */       
/*  88 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, x1, y1, this.width, 1.0D, 0.0D);
/*  89 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, x1, y1, 1.0D, this.height, 0.0D);
/*  90 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, x1, (y2 - 1), this.width, 1.0D, 0.0D);
/*  91 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, (x2 - 1), y1, 1.0D, this.height, 0.0D);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void drawText(int mouseX, int mouseY, boolean hover) {
/*  97 */     for (int i = 0; i < this.text.size(); i++) {
/*     */       
/*  99 */       String msg = this.text.get(i);
/*     */       
/* 101 */       List<String> list = this.parent.workspace.getFontRenderer().func_78271_c(msg, this.width - 12);
/*     */       
/* 103 */       for (int j = 0; j < list.size(); j++) {
/*     */         
/* 105 */         if (j == 0) {
/*     */           
/* 107 */           this.parent.workspace.getFontRenderer().func_175065_a(list.get(j), (getPosX() + 4), (getPosY() + 4), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*     */         }
/*     */         else {
/*     */           
/* 111 */           this.parent.workspace.getFontRenderer().func_175065_a(list.get(j), (getPosX() + 12), (getPosY() + 4), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*     */         } 
/* 113 */         GlStateManager.func_179109_b(0.0F, ((this.parent.workspace.getFontRenderer()).field_78288_b + 2), 0.0F);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public int getLineCount() {
/* 120 */     int lines = 0;
/* 121 */     for (int i = 0; i < this.text.size(); i++) {
/*     */       
/* 123 */       String msg = this.text.get(i);
/*     */       
/* 125 */       List list = this.parent.workspace.getFontRenderer().func_78271_c(msg, this.width - 12);
/*     */       
/* 127 */       lines += list.size();
/*     */     } 
/* 129 */     return lines;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void resized() {
/* 135 */     this.posX = this.spacerL;
/* 136 */     this.width = this.parent.width - this.posX - this.spacerR;
/* 137 */     this.posY = this.spacerU;
/* 138 */     this.height = this.parent.height - this.posY - this.spacerD;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean mouseScroll(int mouseX, int mouseY, int k) {
/* 144 */     if (!this.text.isEmpty()) {
/*     */       
/* 146 */       this.sliderProg += 0.1D * MathHelper.func_151237_a((this.height / ((this.parent.workspace.getFontRenderer()).field_78288_b + 2) / getLineCount()), 1.0D, 0.0D) * -k;
/* 147 */       this.sliderProg = MathHelper.func_151237_a(this.sliderProg, 0.0D, 1.0D);
/*     */     } 
/* 149 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementTextWrapper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */