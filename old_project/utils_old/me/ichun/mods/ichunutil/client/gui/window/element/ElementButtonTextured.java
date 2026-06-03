/*    */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ 
/*    */ public class ElementButtonTextured
/*    */   extends ElementButton
/*    */ {
/*    */   public ResourceLocation txLocation;
/*    */   
/*    */   public ElementButtonTextured(Window window, int x, int y, int w, int h, int ID, boolean igMin, int sideH, int sideV, String title, ResourceLocation loc) {
/* 14 */     super(window, x, y, w, h, ID, igMin, sideH, sideV, title);
/* 15 */     this.txLocation = loc;
/*    */   }
/*    */ 
/*    */   
/*    */   public ElementButtonTextured(Window window, int x, int y, int ID, boolean igMin, int sideH, int sideV, String title, ResourceLocation loc) {
/* 20 */     super(window, x, y, 20, 20, ID, igMin, sideH, sideV, title);
/* 21 */     this.txLocation = loc;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY, boolean hover) {
/* 27 */     super.draw(mouseX, mouseY, hover);
/* 28 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 29 */     RendererHelper.drawTextureOnScreen(this.txLocation, (getPosX() + 2), (getPosY() + 2), (this.width - 4), (this.height - 4), 0.0D);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String tooltip() {
/* 35 */     return this.text;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementButtonTextured.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */