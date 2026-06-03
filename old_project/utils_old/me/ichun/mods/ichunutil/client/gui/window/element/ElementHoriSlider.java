/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*    */ import net.minecraft.client.gui.GuiScreen;
/*    */ import net.minecraft.util.math.MathHelper;
/*    */ import net.minecraft.util.text.translation.I18n;
/*    */ import org.lwjgl.input.Mouse;
/*    */ 
/*    */ public class ElementHoriSlider
/*    */   extends Element
/*    */ {
/*    */   public double prevSliderProg;
/*    */   public double sliderProg;
/*    */   public int spacerL;
/*    */   public int spacerR;
/*    */   public String tooltip;
/*    */   public String label;
/*    */   
/*    */   public ElementHoriSlider(Window window, int x, int y, int w, int ID, boolean igMin, String title) {
/* 22 */     this(window, x, y, w, ID, igMin, title, "");
/*    */   }
/*    */ 
/*    */   
/*    */   public ElementHoriSlider(Window window, int x, int y, int w, int ID, boolean igMin, String title, String lab) {
/* 27 */     super(window, x, y, w, 12, ID, igMin);
/*    */     
/* 29 */     this.sliderProg = 1.0D;
/* 30 */     this.spacerL = x;
/* 31 */     this.spacerR = this.parent.width - x - this.width;
/* 32 */     this.tooltip = title;
/* 33 */     this.label = lab;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY, boolean hover) {
/* 39 */     double x1 = (getPosX() + 4);
/* 40 */     double x2 = x1 + this.width - 8.0D;
/* 41 */     double y1 = (getPosY() + 5);
/* 42 */     double y2 = y1 + this.height - 10.0D;
/* 43 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, x1, y1, x2 - x1, y2 - y1, 0.0D);
/*    */     
/* 45 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, getPosX() + (x2 - this.parent.workspace.getFontRenderer().func_78256_a(this.label) - x1) * this.sliderProg, getPosY(), (8 + this.parent.workspace.getFontRenderer().func_78256_a(this.label)), this.height, 0.0D);
/* 46 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeScrollBar[0], this.parent.workspace.currentTheme.elementTreeScrollBar[1], this.parent.workspace.currentTheme.elementTreeScrollBar[2], 255, getPosX() + (x2 - this.parent.workspace.getFontRenderer().func_78256_a(this.label) - x1) * this.sliderProg + 1.0D, (getPosY() + 1), (6 + this.parent.workspace.getFontRenderer().func_78256_a(this.label)), (this.height - 2), 0.0D);
/*    */     
/* 48 */     if (!this.label.isEmpty())
/*    */     {
/* 50 */       this.parent.workspace.getFontRenderer().func_175065_a(I18n.func_74838_a(this.label), (float)(getPosX() + (x2 - this.parent.workspace.getFontRenderer().func_78256_a(this.label) - x1) * this.sliderProg) + 4.0F, (getPosY() + this.height - this.height / 2 - (this.parent.workspace.getFontRenderer()).field_78288_b / 2), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*    */     }
/*    */     
/* 53 */     if (this.parent.workspace.elementDragged == this && Mouse.isButtonDown(0) && mouseX >= this.posX && mouseX <= this.posX + this.width && mouseY >= this.posY && mouseY <= this.posY + this.height) {
/*    */       
/* 55 */       if (this.parent.workspace.elementSelected != null && this.parent.workspace.elementSelected != this)
/*    */       {
/* 57 */         this.parent.workspace.elementSelected.deselected();
/*    */       }
/*    */       
/* 60 */       double sx1 = (this.posX + 4);
/* 61 */       double sx2 = (this.posX + this.width - 8);
/* 62 */       this.sliderProg = MathHelper.func_151237_a((mouseX - sx1) / (sx2 - sx1), 0.0D, 1.0D);
/*    */       
/* 64 */       if (this.sliderProg != this.prevSliderProg)
/*    */       {
/* 66 */         this.parent.elementTriggered(this);
/*    */       }
/*    */     } 
/* 69 */     this.prevSliderProg = this.sliderProg;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean mouseScroll(int mouseX, int mouseY, int k) {
/* 75 */     this.sliderProg = MathHelper.func_151237_a(this.sliderProg + (GuiScreen.func_146272_n() ? (k * 10) : k) * 0.001D, 0.0D, 1.0D);
/* 76 */     if (this.sliderProg != this.prevSliderProg)
/*    */     {
/* 78 */       this.parent.elementTriggered(this);
/*    */     }
/* 80 */     return true;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean onClick(int mouseX, int mouseY, int id) {
/* 86 */     return (id == 0);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void resized() {
/* 92 */     this.posX = this.spacerL;
/* 93 */     this.width = this.parent.width - this.posX - this.spacerR;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String tooltip() {
/* 99 */     return this.tooltip;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementHoriSlider.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */