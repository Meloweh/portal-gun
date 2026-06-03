/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import java.util.List;
/*    */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ 
/*    */ 
/*    */ public class ElementTextWrapperChat
/*    */   extends ElementTextWrapper
/*    */ {
/*    */   public ElementTextWrapperChat(Window window, int x, int y, int w, int h, int ID, boolean igMin) {
/* 13 */     super(window, x, y, w, h, ID, igMin, true, new String[0]);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void drawText(int mouseX, int mouseY, boolean hover) {
/* 19 */     GlStateManager.func_179094_E();
/* 20 */     for (int i = 0; i < this.text.size(); i++) {
/*    */       
/* 22 */       String msg = this.text.get(i);
/*    */       
/* 24 */       List<String> list = this.parent.workspace.getFontRenderer().func_78271_c(msg, this.width - 12);
/*    */       
/* 26 */       boolean onName = true;
/* 27 */       for (int j = 0; j < list.size(); j++) {
/*    */         
/* 29 */         String[] strings = ((String)list.get(j)).split(": ");
/* 30 */         this.parent.workspace.getFontRenderer().func_175065_a(strings[0], (getPosX() + ((j == 0) ? 4 : 12)), (getPosY() + 4), onName ? getRandomColourForName(strings[0]) : Theme.getAsHex(this.parent.workspace.currentTheme.fontChat), false);
/* 31 */         if (strings.length > 1) {
/*    */           
/* 33 */           onName = false;
/* 34 */           this.parent.workspace.getFontRenderer().func_175065_a(": " + strings[1], (getPosX() + this.parent.workspace.getFontRenderer().func_78256_a(strings[0]) + 4), (getPosY() + 4), Theme.getAsHex(this.parent.workspace.currentTheme.fontChat), false);
/*    */         } 
/* 36 */         GlStateManager.func_179109_b(0.0F, ((this.parent.workspace.getFontRenderer()).field_78288_b + 2), 0.0F);
/*    */       } 
/*    */     } 
/* 39 */     GlStateManager.func_179121_F();
/*    */   }
/*    */ 
/*    */   
/*    */   public int getRandomColourForName(String s) {
/* 44 */     if (s.equalsIgnoreCase("System"))
/*    */     {
/* 46 */       return 16763904;
/*    */     }
/*    */ 
/*    */     
/* 50 */     return Math.abs(s.hashCode()) & 0xFFFFFF;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementTextWrapperChat.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */