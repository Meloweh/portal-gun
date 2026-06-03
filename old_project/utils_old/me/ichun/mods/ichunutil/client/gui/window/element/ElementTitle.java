/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import net.minecraft.util.text.translation.I18n;
/*    */ 
/*    */ public class ElementTitle
/*    */   extends Element
/*    */ {
/*    */   public ElementTitle(Window window, int x, int y, int w, int h, int ID) {
/* 10 */     super(window, x, y, w, h, ID, true);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY, boolean hover) {}
/*    */ 
/*    */ 
/*    */   
/*    */   public void resized() {
/* 21 */     this.posX = 0;
/* 22 */     this.posY = 0;
/* 23 */     this.width = this.parent.width - 13;
/* 24 */     this.height = 13;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String tooltip() {
/* 30 */     String titleToRender = I18n.func_74838_a(this.parent.titleLocale);
/* 31 */     if (this.parent.workspace.getFontRenderer().func_78256_a(titleToRender) > this.parent.getWidth() - 3 * 2 - this.parent.workspace.getFontRenderer().func_78256_a("  _"))
/*    */     {
/* 33 */       return this.parent.titleLocale;
/*    */     }
/* 35 */     return null;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementTitle.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */