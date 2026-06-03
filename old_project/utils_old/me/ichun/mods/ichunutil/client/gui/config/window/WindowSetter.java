/*    */ package me.ichun.mods.ichunutil.client.gui.config.window;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*    */ import me.ichun.mods.ichunutil.client.gui.config.window.element.ElementPropSetter;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementListTree;
/*    */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*    */ 
/*    */ public class WindowSetter
/*    */   extends Window {
/*    */   public ElementPropSetter props;
/*    */   public GuiConfigs parent;
/*    */   public ConfigBase.CategoryInfo selectedCat;
/*    */   
/*    */   public WindowSetter(GuiConfigs parent, int x, int y, int w, int h, int minW, int minH) {
/* 18 */     super((IWorkspace)parent, x, y, w, h, minW, minH, "", true);
/* 19 */     this.parent = parent;
/*    */     
/* 21 */     this.props = new ElementPropSetter(this, 4, 14, this.width - 8, this.height - 8 - 11, 0);
/* 22 */     this.elements.add(this.props);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void resized() {
/* 28 */     this.posX = 219;
/* 29 */     this.posY = 1;
/* 30 */     this.width = this.workspace.field_146294_l - 1 - this.posX;
/* 31 */     this.height = this.workspace.field_146295_m - 2;
/*    */     
/* 33 */     super.resized();
/*    */     
/* 35 */     for (ElementPropSetter.Tree tree : this.props.trees) {
/*    */       
/* 37 */       if (tree.element != null)
/*    */       {
/* 39 */         tree.element.resized();
/*    */       }
/*    */     } 
/*    */   }
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY) {
/* 46 */     if (this.parent.windowCats.configs.selectedIdentifier.isEmpty()) {
/*    */       return;
/*    */     }
/*    */ 
/*    */ 
/*    */     
/* 52 */     for (ElementListTree.Tree tree : this.parent.windowCats.configs.trees) {
/*    */       
/* 54 */       if (tree.selected) {
/*    */         
/* 56 */         ConfigBase.CategoryInfo cat = (ConfigBase.CategoryInfo)tree.attachedObject;
/* 57 */         if (!cat.equals(this.selectedCat) && this.parent.windowCats.selectedConfig != null) {
/*    */           
/* 59 */           this.props.saveTimeout = 0;
/* 60 */           this.props.save();
/*    */           
/* 62 */           this.selectedCat = cat;
/* 63 */           this.titleLocale = cat.name;
/*    */           
/* 65 */           this.props.trees.clear();
/* 66 */           this.props.sliderProg = 0.0D;
/* 67 */           for (ConfigBase.PropInfo prop : this.parent.windowCats.selectedConfig.categories.get(this.selectedCat))
/*    */           {
/* 69 */             this.props.createTree(this.parent.windowCats.selectedConfig, prop, 17);
/*    */           }
/*    */         } 
/*    */       } 
/*    */     } 
/*    */     
/* 75 */     super.draw(mouseX, mouseY);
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
/* 86 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean isStatic() {
/* 92 */     return true;
/*    */   }
/*    */   
/*    */   public boolean canMinimize() {
/* 96 */     return false;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/WindowSetter.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */