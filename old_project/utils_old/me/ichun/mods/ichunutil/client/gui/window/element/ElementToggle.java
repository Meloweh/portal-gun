/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ public class ElementToggle
/*     */   extends Element
/*     */ {
/*     */   public int anchorH;
/*     */   public int spaceH;
/*     */   public int anchorV;
/*     */   public int spaceV;
/*     */   public String text;
/*     */   public String tooltip;
/*     */   public boolean toggledState;
/*     */   
/*     */   public ElementToggle(Window window, int x, int y, int w, int h, int ID, boolean igMin, int sideH, int sideV, String Text, String Tooltip, boolean state) {
/*  21 */     super(window, x, y, w, h, ID, igMin);
/*  22 */     this.anchorH = sideH;
/*  23 */     switch (this.anchorH) {
/*     */       
/*     */       case 0:
/*  26 */         this.spaceH = this.posX;
/*     */         break;
/*     */       case 1:
/*  29 */         this.spaceH = this.parent.width - this.posX - this.width;
/*     */         break;
/*     */     } 
/*     */     
/*  33 */     this.anchorV = sideV;
/*  34 */     switch (this.anchorV) {
/*     */       
/*     */       case 0:
/*  37 */         this.spaceV = this.posY;
/*     */         break;
/*     */       case 1:
/*  40 */         this.spaceV = this.parent.height - this.posY - this.height;
/*     */         break;
/*     */     } 
/*  43 */     this.text = Text;
/*  44 */     this.tooltip = Tooltip;
/*  45 */     this.toggledState = state;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  51 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBorder[0], this.parent.workspace.currentTheme.elementButtonBorder[1], this.parent.workspace.currentTheme.elementButtonBorder[2], 255, getPosX(), getPosY(), this.width, this.height, 0.0D);
/*  52 */     if (hover) {
/*     */       
/*  54 */       if (Mouse.isButtonDown(0))
/*     */       {
/*  56 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonClick[0], this.parent.workspace.currentTheme.elementButtonClick[1], this.parent.workspace.currentTheme.elementButtonClick[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */       }
/*     */       else
/*     */       {
/*  60 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBackgroundHover[0], this.parent.workspace.currentTheme.elementButtonBackgroundHover[1], this.parent.workspace.currentTheme.elementButtonBackgroundHover[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */       
/*     */       }
/*     */     
/*     */     }
/*  65 */     else if (this.toggledState) {
/*     */       
/*  67 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonToggle[0], this.parent.workspace.currentTheme.elementButtonToggle[1], this.parent.workspace.currentTheme.elementButtonToggle[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */     }
/*     */     else {
/*     */       
/*  71 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBackgroundInactive[0], this.parent.workspace.currentTheme.elementButtonBackgroundInactive[1], this.parent.workspace.currentTheme.elementButtonBackgroundInactive[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */     } 
/*     */     
/*  74 */     this.parent.workspace.getFontRenderer().func_175065_a(I18n.func_74838_a(this.text), (getPosX() + this.width / 2 - this.parent.workspace.getFontRenderer().func_78256_a(I18n.func_74838_a(this.text)) / 2), (getPosY() + this.height - this.height / 2 - (this.parent.workspace.getFontRenderer()).field_78288_b / 2), Theme.getAsHex(!this.toggledState ? this.parent.workspace.currentTheme.elementButtonToggleHover : this.parent.workspace.currentTheme.font), false);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onClick(int mouseX, int mouseY, int id) {
/*  80 */     this.toggledState = !this.toggledState;
/*  81 */     this.parent.elementTriggered(this);
/*  82 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void resized() {
/*  88 */     switch (this.anchorH) {
/*     */       
/*     */       case 0:
/*  91 */         this.posX = this.spaceH;
/*     */         break;
/*     */       case 1:
/*  94 */         this.posX = this.parent.width - this.spaceH - this.width;
/*     */         break;
/*     */       case 2:
/*  97 */         this.posX = this.parent.width / 2 - this.width / 2;
/*     */         break;
/*     */     } 
/* 100 */     switch (this.anchorV) {
/*     */       
/*     */       case 0:
/* 103 */         this.posY = this.spaceV;
/*     */         break;
/*     */       case 1:
/* 106 */         this.posY = this.parent.height - this.spaceV - this.height;
/*     */         break;
/*     */       case 2:
/* 109 */         this.posY = this.parent.height / 2 - this.height / 2;
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public String tooltip() {
/* 116 */     return this.tooltip;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementToggle.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */