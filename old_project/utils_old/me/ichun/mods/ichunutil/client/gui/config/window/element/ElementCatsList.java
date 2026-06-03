/*    */ package me.ichun.mods.ichunutil.client.gui.config.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementListTree;
/*    */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*    */ 
/*    */ public class ElementCatsList
/*    */   extends ElementListTree
/*    */ {
/*    */   public int mX;
/*    */   public int mY;
/*    */   
/*    */   public ElementCatsList(Window window, int x, int y, int w, int h, int ID, boolean igMin, boolean drag) {
/* 14 */     super(window, x, y, w, h, ID, igMin, drag);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY, boolean hover) {
/* 20 */     this.mX = mouseX;
/* 21 */     this.mY = mouseY;
/* 22 */     super.draw(mouseX, mouseY, hover);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String tooltip() {
/* 28 */     int treeHeight = 0;
/* 29 */     int treeHeight1 = 0;
/* 30 */     for (int i = 0; i < this.trees.size(); i++) {
/*    */       
/* 32 */       ElementListTree.Tree tree = this.trees.get(i);
/* 33 */       treeHeight1 += tree.getHeight();
/*    */     } 
/*    */     
/* 36 */     int scrollHeight = 0;
/* 37 */     if (treeHeight1 > this.height)
/*    */     {
/* 39 */       scrollHeight = (int)((this.height - treeHeight1) * this.sliderProg);
/*    */     }
/*    */     
/* 42 */     for (int j = 0; j < this.trees.size(); j++) {
/*    */       
/* 44 */       ElementListTree.Tree tree = this.trees.get(j);
/*    */       
/* 46 */       if (this.mX >= this.posX && this.mX < this.posX + this.width + ((treeHeight1 > this.height) ? 10 : 0) && this.mY >= this.posY + treeHeight + scrollHeight && this.mY < this.posY + treeHeight + scrollHeight + tree.getHeight())
/*    */       {
/* 48 */         return ((ConfigBase.CategoryInfo)tree.attachedObject).comment;
/*    */       }
/*    */       
/* 51 */       treeHeight += tree.getHeight();
/*    */     } 
/* 53 */     return null;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/element/ElementCatsList.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */