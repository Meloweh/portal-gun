/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ 
/*    */ public class ElementTextInputNumber
/*    */   extends ElementTextInput
/*    */ {
/*    */   public boolean allowDecimal;
/*    */   
/*    */   public ElementTextInputNumber(Window window, int x, int y, int w, int h, int ID, String tip, boolean allowDec) {
/* 11 */     super(window, x, y, w, h, ID, tip, 60);
/* 12 */     this.allowDecimal = allowDec;
/*    */   }
/*    */ 
/*    */   
/*    */   public ElementTextInputNumber(Window window, int x, int y, int w, int h, int ID, String tip, String curText, boolean allowDec) {
/* 17 */     super(window, x, y, w, h, ID, tip, 60, curText);
/* 18 */     this.allowDecimal = allowDec;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void checkAndCorrectText(String oldText) {
/* 24 */     String newString = this.textField.func_146179_b();
/* 25 */     if (newString.isEmpty() || newString.equals("-") || (this.allowDecimal && newString.equals("."))) {
/*    */       return;
/*    */     }
/*    */     
/* 29 */     boolean reject = true;
/*    */     
/*    */     try {
/* 32 */       if (this.allowDecimal) {
/*    */         
/* 34 */         Double.parseDouble(newString);
/*    */       }
/*    */       else {
/*    */         
/* 38 */         Integer.parseInt(newString);
/*    */       } 
/* 40 */       reject = false;
/*    */     }
/* 42 */     catch (NumberFormatException numberFormatException) {}
/*    */ 
/*    */     
/* 45 */     if (reject) {
/*    */       
/* 47 */       int pos = this.textField.func_146198_h();
/* 48 */       this.textField.func_146180_a(oldText);
/* 49 */       this.textField.func_146190_e(pos - 1);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementTextInputNumber.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */