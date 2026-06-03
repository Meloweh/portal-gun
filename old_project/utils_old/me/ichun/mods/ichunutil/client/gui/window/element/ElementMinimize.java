/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ 
/*    */ public class ElementMinimize
/*    */   extends Element
/*    */ {
/*    */   public ElementMinimize(Window window, int x, int y, int w, int h, int id) {
/* 12 */     super(window, x, y, w, h, id, true);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY, boolean hover) {
/* 18 */     if (this.parent.docked >= 0 && this.parent.docked != 2) {
/*    */       return;
/*    */     }
/*    */     
/* 22 */     if (hover) {
/*    */       
/* 24 */       RendererHelper.drawColourOnScreen(Theme.getAsHex(this.parent.workspace.currentTheme.font), 255, getPosX() - 0.5D, getPosY(), this.width, 1.0D, 0.0D);
/* 25 */       RendererHelper.drawColourOnScreen(Theme.getAsHex(this.parent.workspace.currentTheme.font), 255, getPosX() - 0.5D, getPosY(), 1.0D, this.height, 0.0D);
/* 26 */       RendererHelper.drawColourOnScreen(Theme.getAsHex(this.parent.workspace.currentTheme.font), 255, getPosX() - 0.5D, (getPosY() + this.height - 1), this.width, 1.0D, 0.0D);
/* 27 */       RendererHelper.drawColourOnScreen(Theme.getAsHex(this.parent.workspace.currentTheme.font), 255, (getPosX() + this.width - 1) - 0.5D, getPosY(), 1.0D, this.height, 0.0D);
/*    */     } 
/* 29 */     GlStateManager.func_179094_E();
/* 30 */     float scale = 2.0F;
/* 31 */     GlStateManager.func_179152_a(scale, scale, scale);
/* 32 */     if ((this.parent.minimized && !this.parent.invertMinimizeSymbol()) || (!this.parent.minimized && this.parent.invertMinimizeSymbol())) {
/*    */       
/* 34 */       this.parent.workspace.getFontRenderer().func_175065_a("▼", (int)((getPosX() + 2) / scale), (int)((getPosY() - 2) / scale), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*    */     }
/*    */     else {
/*    */       
/* 38 */       this.parent.workspace.getFontRenderer().func_175065_a("▲", (int)((getPosX() + 2) / scale), (int)((getPosY() - 2) / scale), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*    */     } 
/* 40 */     GlStateManager.func_179121_F();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void resized() {
/* 46 */     this.posX = this.parent.width - 13;
/* 47 */     this.posY = 2;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String tooltip() {
/* 53 */     if (this.parent.docked < 0 || this.parent.docked == 2) {
/*    */       
/* 55 */       if (!this.parent.minimized)
/*    */       {
/* 57 */         return "element.minimize";
/*    */       }
/*    */ 
/*    */       
/* 61 */       return "element.expand";
/*    */     } 
/*    */     
/* 64 */     return null;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean onClick(int mouseX, int mouseY, int id) {
/* 70 */     if (id == 0 && (this.parent.docked < 0 || this.parent.docked == 2))
/*    */     {
/* 72 */       this.parent.toggleMinimize();
/*    */     }
/* 74 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementMinimize.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */