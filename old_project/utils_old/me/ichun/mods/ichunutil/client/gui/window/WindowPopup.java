/*    */ package me.ichun.mods.ichunutil.client.gui.window;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementButton;
/*    */ import net.minecraft.util.text.translation.I18n;
/*    */ 
/*    */ public class WindowPopup
/*    */   extends Window
/*    */ {
/*    */   public String message;
/*    */   
/*    */   public WindowPopup(IWorkspace parent, int x, int y, int w, int h, int minW, int minH, String msg) {
/* 14 */     super(parent, 0, 0, w, h, minW, minH, "window.popup.title", true);
/* 15 */     this.message = msg;
/*    */     
/* 17 */     this.elements.add(new ElementButton(this, this.width / 2 - 30, this.height - 25, 60, 16, 3, false, 2, 1, "element.button.ok"));
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY) {
/* 23 */     super.draw(mouseX, mouseY);
/* 24 */     if (!this.minimized)
/*    */     {
/* 26 */       this.workspace.getFontRenderer().func_175065_a(I18n.func_74838_a(this.message), (this.posX + 11), (this.posY + 20), Theme.getAsHex(this.workspace.currentTheme.font), false);
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void elementTriggered(Element element) {
/* 33 */     this.workspace.removeWindow(this, true);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean allowMultipleInstances() {
/* 39 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/WindowPopup.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */