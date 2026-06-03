/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*    */ import org.lwjgl.input.Mouse;
/*    */ 
/*    */ public class ElementCheckBox
/*    */   extends ElementToggle
/*    */ {
/*    */   public ElementCheckBox(Window window, int x, int y, int ID, boolean igMin, int sideH, int sideV, String Tooltip, boolean state) {
/* 12 */     super(window, x, y, 9, 9, ID, igMin, sideH, sideV, "", Tooltip, state);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY, boolean hover) {
/* 19 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBorder[0], this.parent.workspace.currentTheme.elementButtonBorder[1], this.parent.workspace.currentTheme.elementButtonBorder[2], 255, getPosX(), getPosY(), this.width, this.height, 0.0D);
/* 20 */     if (hover) {
/*    */       
/* 22 */       if (Mouse.isButtonDown(0))
/*    */       {
/* 24 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonClick[0], this.parent.workspace.currentTheme.elementButtonClick[1], this.parent.workspace.currentTheme.elementButtonClick[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*    */       }
/*    */       else
/*    */       {
/* 28 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBackgroundHover[0], this.parent.workspace.currentTheme.elementButtonBackgroundHover[1], this.parent.workspace.currentTheme.elementButtonBackgroundHover[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*    */       
/*    */       }
/*    */     
/*    */     }
/* 33 */     else if (this.toggledState) {
/*    */       
/* 35 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonToggle[0], this.parent.workspace.currentTheme.elementButtonToggle[1], this.parent.workspace.currentTheme.elementButtonToggle[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*    */     }
/*    */     else {
/*    */       
/* 39 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementButtonBackgroundInactive[0], this.parent.workspace.currentTheme.elementButtonBackgroundInactive[1], this.parent.workspace.currentTheme.elementButtonBackgroundInactive[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*    */     } 
/*    */     
/* 42 */     if (this.toggledState)
/*    */     {
/* 44 */       this.parent.workspace.getFontRenderer().func_175065_a("X", (getPosX() + 2), (getPosY() + this.height - this.height / 2 - (this.parent.workspace.getFontRenderer()).field_78288_b / 2), Theme.getAsHex(!this.toggledState ? this.parent.workspace.currentTheme.elementButtonToggleHover : this.parent.workspace.currentTheme.font), false);
/*    */     }
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementCheckBox.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */