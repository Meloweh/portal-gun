/*    */ package me.ichun.mods.ichunutil.client.gui.window;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*    */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*    */ 
/*    */ public class WindowTopDockBase
/*    */   extends Window
/*    */ {
/*    */   public WindowTopDockBase(IWorkspace parent, int w, int h) {
/* 10 */     super(parent, 0, 0, w, h, 20, 20, "", false);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public int clickedOnBorder(int mouseX, int mouseY, int id) {
/* 16 */     return 0;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean clickedOnTitle(int mouseX, int mouseY, int id) {
/* 22 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void resized() {
/* 28 */     this.posX = 0;
/* 29 */     this.posY = 0;
/* 30 */     this.width = this.workspace.field_146294_l;
/* 31 */     this.height = 20;
/* 32 */     for (Element element : this.elements)
/*    */     {
/* 34 */       element.resized();
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean canBeDragged() {
/* 41 */     return false;
/*    */   }
/*    */   
/*    */   public boolean canMinimize() {
/* 45 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void toggleMinimize() {}
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean isStatic() {
/* 55 */     return true;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void setScissor() {
/* 61 */     RendererHelper.startGlScissor(this.posX, this.posY, getWidth(), getHeight());
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void drawBackground() {
/* 67 */     RendererHelper.drawColourOnScreen(this.workspace.currentTheme.windowBackground[0], this.workspace.currentTheme.windowBackground[1], this.workspace.currentTheme.windowBackground[2], 255, this.posX, this.posY, getWidth(), getHeight(), 0.0D);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public int getHeight() {
/* 73 */     return 20;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/WindowTopDockBase.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */