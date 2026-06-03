/*    */ package me.ichun.mods.ichunutil.client.gui.config.window;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementButton;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementListTree;
/*    */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*    */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*    */ 
/*    */ public class WindowConfigs
/*    */   extends Window
/*    */ {
/*    */   public ElementListTree configs;
/*    */   
/*    */   public WindowConfigs(IWorkspace parent, int x, int y, int w, int h, int minW, int minH) {
/* 18 */     super(parent, x, y, w, h, minW, minH, "ichunutil.config.gui.options", true);
/*    */     
/* 20 */     this.elements.add(new ElementButton(this, 10, this.height - 22, 60, 16, -1, false, 0, 1, "gui.done"));
/*    */     
/* 22 */     this.configs = new ElementListTree(this, 4, 14, this.width - 8, this.height - 3 - 22 - 16, 3, false, false);
/* 23 */     this.elements.add(this.configs);
/*    */     
/* 25 */     for (ConfigBase config : ConfigHandler.configs)
/*    */     {
/* 27 */       this.configs.createTree(null, config, 13, 0, false, false);
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void resized() {
/* 34 */     this.posX = 1;
/* 35 */     this.posY = 1;
/* 36 */     this.width = 100;
/* 37 */     this.height = this.workspace.field_146295_m - 2;
/*    */     
/* 39 */     super.resized();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void elementTriggered(Element element) {
/* 45 */     if (element.id == -1) {
/*    */       
/* 47 */       this.workspace.field_146297_k.func_147108_a(((GuiConfigs)this.workspace).oriScreen);
/*    */       
/* 49 */       if (this.workspace.field_146297_k.field_71462_r == null)
/*    */       {
/* 51 */         this.workspace.field_146297_k.func_71381_h();
/*    */       }
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean canBeDragged() {
/* 59 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean isStatic() {
/* 65 */     return true;
/*    */   }
/*    */   
/*    */   public boolean canMinimize() {
/* 69 */     return false;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/WindowConfigs.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */