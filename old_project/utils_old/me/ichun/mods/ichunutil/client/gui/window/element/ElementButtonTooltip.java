/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ 
/*    */ public class ElementButtonTooltip
/*    */   extends ElementButton
/*    */ {
/*    */   public String tooltip;
/*    */   
/*    */   public ElementButtonTooltip(Window window, int x, int y, int w, int h, int ID, boolean igMin, int sideH, int sideV, String Text, String tip) {
/* 11 */     super(window, x, y, w, h, ID, igMin, sideH, sideV, Text);
/* 12 */     this.tooltip = tip;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String tooltip() {
/* 18 */     return this.tooltip;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementButtonTooltip.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */