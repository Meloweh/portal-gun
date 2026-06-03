/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ 
/*    */ 
/*    */ public abstract class Element
/*    */ {
/*    */   public final Window parent;
/*    */   public int posX;
/*    */   public int posY;
/*    */   public int width;
/*    */   public int height;
/*    */   public int id;
/*    */   public boolean ignoreMinimized;
/*    */   
/*    */   public Element(Window window, int x, int y, int w, int h, int ID, boolean igMin) {
/* 17 */     this.parent = window;
/* 18 */     this.posX = x;
/* 19 */     this.posY = y;
/* 20 */     this.width = w;
/* 21 */     this.height = h;
/* 22 */     this.id = ID;
/* 23 */     this.ignoreMinimized = igMin;
/*    */   }
/*    */ 
/*    */   
/*    */   public void update() {}
/*    */   
/*    */   public abstract void draw(int paramInt1, int paramInt2, boolean paramBoolean);
/*    */   
/*    */   public boolean mouseInBoundary(int mouseX, int mouseY) {
/* 32 */     return (mouseX >= this.posX && mouseX <= this.posX + this.width && mouseY >= this.posY && mouseY <= this.posY + this.height);
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean onClick(int mouseX, int mouseY, int id) {
/* 37 */     return false;
/*    */   }
/*    */ 
/*    */   
/*    */   public void selected() {}
/*    */   
/*    */   public void deselected() {}
/*    */   
/*    */   public void resized() {}
/*    */   
/*    */   public void triggerInput() {
/* 48 */     this.parent.elementTriggered(this);
/*    */   }
/*    */ 
/*    */   
/*    */   public void keyInput(char c, int key) {}
/*    */   
/*    */   public boolean mouseScroll(int mouseX, int mouseY, int k) {
/* 55 */     return false;
/*    */   }
/*    */ 
/*    */   
/*    */   public String tooltip() {
/* 60 */     return null;
/*    */   }
/*    */ 
/*    */   
/*    */   public final int getPosX() {
/* 65 */     return this.parent.posX + this.posX;
/*    */   }
/*    */ 
/*    */   
/*    */   public final int getPosY() {
/* 70 */     return this.parent.posY + this.posY;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/Element.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */