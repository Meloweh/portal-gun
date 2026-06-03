/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ public class ElementButton
/*     */   extends Element
/*     */ {
/*     */   public int anchorH;
/*     */   public int spaceH;
/*     */   public int anchorV;
/*     */   public int spaceV;
/*     */   public String text;
/*     */   
/*     */   public ElementButton(Window window, int x, int y, int w, int h, int ID, boolean igMin, int sideH, int sideV, String Text) {
/*  19 */     super(window, x, y, w, h, ID, igMin);
/*  20 */     this.anchorH = sideH;
/*  21 */     switch (this.anchorH) {
/*     */       
/*     */       case 0:
/*  24 */         this.spaceH = this.posX;
/*     */         break;
/*     */       case 1:
/*  27 */         this.spaceH = this.parent.width - this.posX - this.width;
/*     */         break;
/*     */     } 
/*     */     
/*  31 */     this.anchorV = sideV;
/*  32 */     switch (this.anchorV) {
/*     */       
/*     */       case 0:
/*  35 */         this.spaceV = this.posY;
/*     */         break;
/*     */       case 1:
/*  38 */         this.spaceV = this.parent.height - this.posY - this.height;
/*     */         break;
/*     */     } 
/*  41 */     this.text = Text;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  47 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBorder[0], this.parent.workspace.currentTheme.elementButtonBorder[1], this.parent.workspace.currentTheme.elementButtonBorder[2], 255, getPosX(), getPosY(), this.width, this.height, 0.0D);
/*  48 */     if (hover) {
/*     */       
/*  50 */       if (Mouse.isButtonDown(0))
/*     */       {
/*  52 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonClick[0], this.parent.workspace.currentTheme.elementButtonClick[1], this.parent.workspace.currentTheme.elementButtonClick[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */       }
/*     */       else
/*     */       {
/*  56 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBackgroundHover[0], this.parent.workspace.currentTheme.elementButtonBackgroundHover[1], this.parent.workspace.currentTheme.elementButtonBackgroundHover[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/*  61 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBackgroundInactive[0], this.parent.workspace.currentTheme.elementButtonBackgroundInactive[1], this.parent.workspace.currentTheme.elementButtonBackgroundInactive[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */     } 
/*  63 */     if (!(this instanceof ElementButtonTextured))
/*     */     {
/*  65 */       this.parent.workspace.getFontRenderer().func_175065_a(I18n.func_74838_a(this.text), (getPosX() + this.width / 2 - this.parent.workspace.getFontRenderer().func_78256_a(I18n.func_74838_a(this.text)) / 2), (getPosY() + this.height - this.height / 2 - (this.parent.workspace.getFontRenderer()).field_78288_b / 2), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onClick(int mouseX, int mouseY, int id) {
/*  72 */     this.parent.elementTriggered(this);
/*  73 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void resized() {
/*  79 */     switch (this.anchorH) {
/*     */       
/*     */       case 0:
/*  82 */         this.posX = this.spaceH;
/*     */         break;
/*     */       case 1:
/*  85 */         this.posX = this.parent.width - this.spaceH - this.width;
/*     */         break;
/*     */       case 2:
/*  88 */         this.posX = this.parent.width / 2 - this.width / 2;
/*     */         break;
/*     */     } 
/*  91 */     switch (this.anchorV) {
/*     */       
/*     */       case 0:
/*  94 */         this.posY = this.spaceV;
/*     */         break;
/*     */       case 1:
/*  97 */         this.posY = this.parent.height - this.spaceV - this.height;
/*     */         break;
/*     */       case 2:
/* 100 */         this.posY = this.parent.height / 2 - this.height / 2;
/*     */         break;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementButton.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */