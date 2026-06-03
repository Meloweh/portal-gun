/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ 
/*    */ public class ElementTextInputSaveAs
/*    */   extends ElementTextInput {
/*  7 */   private static final String[] invalidChars = new String[] { "\\", "/", ":", "*", "?", "\"", "<", ">", "|" };
/*    */ 
/*    */   
/*    */   public ElementTextInputSaveAs(Window window, int x, int y, int w, int h, int ID, String tip) {
/* 11 */     super(window, x, y, w, h, ID, tip, 60);
/*    */   }
/*    */ 
/*    */   
/*    */   public ElementTextInputSaveAs(Window window, int x, int y, int w, int h, int ID, String tip, String curText) {
/* 16 */     super(window, x, y, w, h, ID, tip, 60, curText);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void checkAndCorrectText(String oldText) {
/* 22 */     String newString = this.textField.func_146179_b();
/* 23 */     if (newString.isEmpty()) {
/*    */       return;
/*    */     }
/*    */     
/* 27 */     boolean reject = false;
/* 28 */     for (String c : invalidChars) {
/*    */       
/* 30 */       if (newString.contains(c)) {
/*    */         
/* 32 */         reject = true;
/*    */         break;
/*    */       } 
/*    */     } 
/* 36 */     if (reject) {
/*    */       
/* 38 */       int pos = this.textField.func_146198_h();
/* 39 */       this.textField.func_146180_a(oldText);
/* 40 */       this.textField.func_146190_e(pos - 1);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementTextInputSaveAs.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */