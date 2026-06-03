/*    */ package me.ichun.mods.ichunutil.client.gui.config.window;
/*    */ 
/*    */ import java.util.ArrayList;
/*    */ import java.util.Map;
/*    */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*    */ import me.ichun.mods.ichunutil.client.gui.config.window.element.ElementCatsList;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementListTree;
/*    */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*    */ 
/*    */ public class WindowCats
/*    */   extends Window
/*    */ {
/*    */   public ElementCatsList configs;
/*    */   public GuiConfigs parent;
/*    */   public ConfigBase selectedConfig;
/*    */   
/*    */   public WindowCats(GuiConfigs parent, int x, int y, int w, int h, int minW, int minH) {
/* 21 */     super((IWorkspace)parent, x, y, w, h, minW, minH, "", true);
/* 22 */     this.parent = parent;
/*    */     
/* 24 */     this.configs = new ElementCatsList(this, 4, 14, this.width - 8, this.height - 8 - 11, 3, false, false);
/* 25 */     this.elements.add(this.configs);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void resized() {
/* 31 */     this.posX = 100;
/* 32 */     this.posY = 1;
/* 33 */     this.width = 120;
/* 34 */     this.height = this.workspace.field_146295_m - 2;
/*    */     
/* 36 */     super.resized();
/*    */   }
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY) {
/* 41 */     if (this.parent.windowConfigs.configs.selectedIdentifier.isEmpty()) {
/*    */       return;
/*    */     }
/*    */ 
/*    */ 
/*    */     
/* 47 */     for (ElementListTree.Tree tree : this.parent.windowConfigs.configs.trees) {
/*    */       
/* 49 */       if (tree.selected) {
/*    */         
/* 51 */         ConfigBase conf = (ConfigBase)tree.attachedObject;
/* 52 */         if (conf != this.selectedConfig) {
/*    */ 
/*    */           
/* 55 */           this.selectedConfig = conf;
/* 56 */           this.titleLocale = this.selectedConfig.getModName();
/* 57 */           this.configs.selectedIdentifier = "";
/* 58 */           this.configs.trees.clear();
/*    */           
/* 60 */           for (Map.Entry<ConfigBase.CategoryInfo, ArrayList<ConfigBase.PropInfo>> e : (Iterable<Map.Entry<ConfigBase.CategoryInfo, ArrayList<ConfigBase.PropInfo>>>)this.selectedConfig.categories.entrySet())
/*    */           {
/* 62 */             this.configs.createTree(null, e.getKey(), 13, 0, false, false);
/*    */           }
/*    */         } 
/*    */       } 
/*    */     } 
/*    */     
/* 68 */     super.draw(mouseX, mouseY);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void elementTriggered(Element element) {}
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean canBeDragged() {
/* 79 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean isStatic() {
/* 85 */     return true;
/*    */   }
/*    */   
/*    */   public boolean canMinimize() {
/* 89 */     return false;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/WindowCats.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */