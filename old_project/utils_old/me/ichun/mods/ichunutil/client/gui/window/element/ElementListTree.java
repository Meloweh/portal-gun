/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import java.io.File;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Date;
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.module.tabula.model.ModelInfo;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.util.IOUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.Animation;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeGroup;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeInfo;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ElementListTree
/*     */   extends Element
/*     */ {
/*     */   public int spacerL;
/*     */   public int spacerR;
/*     */   public int spacerU;
/*     */   public int spacerD;
/*  30 */   public double sliderProg = 0.0D;
/*     */   
/*  32 */   public ArrayList<Tree> trees = new ArrayList<>();
/*     */   
/*     */   public boolean canDrag;
/*     */   
/*     */   public Tree treeDragged;
/*     */   
/*     */   public int dragX;
/*     */   
/*     */   public int dragY;
/*     */   
/*     */   public double dragScroll;
/*     */   
/*     */   public Tree treeClicked;
/*     */   public int clickTimeout;
/*     */   public boolean lmbDown;
/*     */   public boolean rmbDown;
/*     */   public String selectedIdentifier;
/*  49 */   public static final ResourceLocation txModel = new ResourceLocation("tabula", "textures/icon/model.png");
/*  50 */   public static final ResourceLocation txGroup = new ResourceLocation("tabula", "textures/icon/group.png");
/*     */ 
/*     */   
/*     */   public ElementListTree(Window window, int x, int y, int w, int h, int ID, boolean igMin, boolean drag) {
/*  54 */     super(window, x, y, w, h, ID, igMin);
/*  55 */     this.spacerL = x;
/*  56 */     this.spacerR = this.parent.width - x - this.width;
/*  57 */     this.spacerU = y;
/*  58 */     this.spacerD = this.parent.height - y - this.height;
/*  59 */     this.selectedIdentifier = "";
/*  60 */     this.canDrag = drag;
/*     */     
/*  62 */     this.lmbDown = true;
/*  63 */     this.rmbDown = true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  69 */     if (this.clickTimeout > 0)
/*     */     {
/*  71 */       this.clickTimeout--;
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  78 */     int x1 = getPosX();
/*  79 */     int x2 = getPosX() + this.width;
/*  80 */     int y1 = getPosY();
/*  81 */     int y2 = getPosY() + this.height;
/*     */     
/*  83 */     int treeHeight1 = 0;
/*  84 */     for (int i = 0; i < this.trees.size(); i++) {
/*     */       
/*  86 */       Tree tree = this.trees.get(i);
/*  87 */       treeHeight1 += tree.getHeight();
/*     */     } 
/*     */     
/*  90 */     RendererHelper.endGlScissor();
/*     */     
/*  92 */     RendererHelper.startGlScissor(getPosX(), getPosY() - 1, this.width + 2, this.height + 3);
/*     */     
/*  94 */     if (treeHeight1 > this.height) {
/*     */       
/*  96 */       x2 -= 10;
/*     */       
/*  98 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeScrollBarBorder[0], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[1], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[2], 255, (x2 + 5), (getPosY() + this.height / 40), 2.0D, (this.height - this.height / 40 * 2), 0.0D);
/*     */       
/* 100 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeScrollBarBorder[0], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[1], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[2], 255, (x2 + 1), (getPosY() - 1) + (this.height - this.height / 11) * this.sliderProg, 10.0D, (this.height / 10), 0.0D);
/* 101 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeScrollBar[0], this.parent.workspace.currentTheme.elementTreeScrollBar[1], this.parent.workspace.currentTheme.elementTreeScrollBar[2], 255, (x2 + 2), getPosY() + (this.height - this.height / 11) * this.sliderProg, 8.0D, (this.height / 10 - 2), 0.0D);
/*     */       
/* 103 */       int sbx1 = x2 + 1 - this.parent.posX;
/* 104 */       int sbx2 = sbx1 + 10;
/* 105 */       int sby1 = getPosY() - 1 - this.parent.posY;
/* 106 */       int sby2 = getPosY() + this.height - this.parent.posY;
/*     */       
/* 108 */       if (Mouse.isButtonDown(0) && mouseX >= sbx1 && mouseX <= sbx2 && mouseY >= sby1 && mouseY <= sby2) {
/*     */         
/* 110 */         sby1 += 10;
/* 111 */         sby2 -= 10;
/* 112 */         this.sliderProg = 1.0D - MathHelper.func_151237_a((sby2 - mouseY) / (sby2 - sby1), 0.0D, 1.0D);
/*     */       } 
/*     */     } 
/*     */     
/* 116 */     RendererHelper.startGlScissor(getPosX(), getPosY(), this.width + 2, this.height + 2);
/*     */     
/* 118 */     GlStateManager.func_179094_E();
/* 119 */     GlStateManager.func_179137_b(0.0D, -((treeHeight1 - this.height) * this.sliderProg), 0.0D);
/* 120 */     int treeHeight = 0; int j;
/* 121 */     for (j = 0; j < this.trees.size(); j++) {
/*     */       
/* 123 */       Tree tree = this.trees.get(j);
/*     */       
/* 125 */       tree.draw(mouseX, mouseY, hover, x2 - x1, treeHeight, (treeHeight1 > this.height), treeHeight1, (Mouse.isButtonDown(0) && !this.lmbDown), (Mouse.isButtonDown(1) && !this.rmbDown));
/*     */       
/* 127 */       treeHeight += tree.getHeight();
/*     */     } 
/* 129 */     GlStateManager.func_179121_F();
/*     */     
/* 131 */     RendererHelper.endGlScissor();
/*     */     
/* 133 */     if (this.treeDragged != null && (this.dragX != mouseX || this.dragY != mouseY)) {
/*     */       
/* 135 */       treeHeight = 0;
/* 136 */       for (j = 0; j < this.trees.size(); j++) {
/*     */         
/* 138 */         Tree tree = this.trees.get(j);
/*     */         
/* 140 */         if (tree == this.treeDragged) {
/*     */           break;
/*     */         }
/*     */ 
/*     */         
/* 145 */         treeHeight += tree.getHeight();
/*     */       } 
/* 147 */       this.treeDragged.dragDraw = true;
/* 148 */       this.treeDragged.draw(mouseX, mouseY, hover, x2 - x1, treeHeight, (treeHeight1 > this.height), treeHeight1, (Mouse.isButtonDown(0) && !this.lmbDown), (Mouse.isButtonDown(1) && !this.rmbDown));
/* 149 */       this.treeDragged.dragDraw = false;
/*     */     } 
/*     */     
/* 152 */     if (this.parent.isTab) {
/*     */       
/* 154 */       RendererHelper.startGlScissor(this.parent.posX + 1, this.parent.posY + 1 + 12, this.parent.getWidth() - 2, this.parent.getHeight() - 2 - 12);
/*     */     }
/*     */     else {
/*     */       
/* 158 */       RendererHelper.startGlScissor(this.parent.posX + 1, this.parent.posY + 1, this.parent.getWidth() - 2, this.parent.getHeight() - 2);
/*     */     } 
/*     */     
/* 161 */     if (this.parent.docked < 0) {
/*     */       
/* 163 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, (x1 - 1), (y1 - 1), (x2 - x1 + 1), 1.0D, 0.0D);
/* 164 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, (x1 - 1), (y1 - 1), 1.0D, (this.height + 2), 0.0D);
/* 165 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, (x1 - 1), (y2 + 1), (x2 - x1 + 2), 1.0D, 0.0D);
/* 166 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, x2, (y1 - 1), 1.0D, (this.height + 2), 0.0D);
/*     */     } 
/*     */     
/* 169 */     if (!Mouse.isButtonDown(0) && this.lmbDown) {
/*     */       
/* 171 */       if (this.treeDragged != null && (this.dragX != mouseX || this.dragY != mouseY)) {
/*     */         
/* 173 */         boolean unHook = true;
/* 174 */         treeHeight = 0;
/* 175 */         for (int k = 0; k < this.trees.size(); k++) {
/*     */           
/* 177 */           Tree tree = this.trees.get(k);
/*     */           
/* 179 */           double scrollHeight = 0.0D;
/* 180 */           if (treeHeight1 > this.height)
/*     */           {
/* 182 */             scrollHeight = (this.height - treeHeight1) * this.sliderProg;
/*     */           }
/* 184 */           boolean realBorder = (mouseX >= this.posX && mouseX < this.posX + this.width && mouseY >= (this.posY + treeHeight) + scrollHeight && mouseY < (this.posY + treeHeight) + scrollHeight + tree.theHeight);
/*     */           
/* 186 */           if (realBorder) {
/*     */             
/* 188 */             if (treeHeight1 > this.height)
/*     */             {
/* 190 */               if (mouseY > this.height + this.posY || mouseY <= this.posY) {
/*     */                 break;
/*     */               }
/*     */             }
/*     */ 
/*     */             
/* 196 */             unHook = false;
/* 197 */             if (tree == this.treeDragged) {
/*     */               
/* 199 */               treeHeight += tree.getHeight();
/*     */             }
/*     */             else {
/*     */               
/* 203 */               dragOnto(tree.attachedObject, this.treeDragged.attachedObject);
/*     */               break;
/*     */             } 
/*     */           } else {
/* 207 */             treeHeight += tree.getHeight();
/*     */           } 
/* 209 */         }  if (unHook)
/*     */         {
/* 211 */           dragOnto((Object)null, this.treeDragged.attachedObject);
/*     */         }
/*     */       } 
/*     */       
/* 215 */       this.treeDragged = null;
/*     */     } 
/*     */     
/* 218 */     this.lmbDown = Mouse.isButtonDown(0);
/* 219 */     this.rmbDown = Mouse.isButtonDown(1);
/*     */   }
/*     */ 
/*     */   
/*     */   public void dragOnto(Object draggedOn, Object dragged) {}
/*     */ 
/*     */   
/*     */   public void resized() {
/* 227 */     this.posX = this.spacerL;
/* 228 */     this.width = this.parent.width - this.posX - this.spacerR;
/* 229 */     this.posY = this.spacerU;
/* 230 */     this.height = this.parent.height - this.posY - this.spacerD;
/* 231 */     this.sliderProg = 0.0D;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean mouseScroll(int mouseX, int mouseY, int k) {
/* 237 */     int treeHeight1 = 0;
/* 238 */     for (int i = 0; i < this.trees.size(); i++) {
/*     */       
/* 240 */       Tree tree = this.trees.get(i);
/* 241 */       treeHeight1 += tree.getHeight();
/*     */     } 
/*     */     
/* 244 */     if (treeHeight1 > this.height) {
/*     */       
/* 246 */       this.sliderProg += 0.05D * -k;
/* 247 */       this.sliderProg = MathHelper.func_151237_a(this.sliderProg, 0.0D, 1.0D);
/*     */     } 
/* 249 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String tooltip() {
/* 255 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public void createTree(ResourceLocation loc, Object obj, int h, int attach, boolean expandable, boolean collapse) {
/* 260 */     this.trees.add(new Tree(loc, obj, h, attach, expandable, collapse));
/*     */   }
/*     */ 
/*     */   
/*     */   public void clickElement(Object obj) {
/* 265 */     if (obj instanceof Animation) {
/*     */       
/* 267 */       this.selectedIdentifier = ((Animation)obj).identifier;
/*     */     }
/* 269 */     else if (obj instanceof String) {
/*     */       
/* 271 */       this.selectedIdentifier = (String)obj;
/*     */     }
/* 273 */     else if (obj instanceof IIdentifiable) {
/*     */       
/* 275 */       this.selectedIdentifier = ((IIdentifiable)obj).getIdentifier();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void rightClickElement(Object obj) {}
/*     */ 
/*     */   
/*     */   public Object getObjectByIdentifier(String s) {
/* 285 */     for (Tree tree : this.trees) {
/*     */       
/* 287 */       if ((tree.attachedObject instanceof CubeInfo && ((CubeInfo)tree.attachedObject).identifier.equals(s)) || (tree.attachedObject instanceof CubeGroup && ((CubeGroup)tree.attachedObject).identifier.equals(s)) || (tree.attachedObject instanceof Animation && ((Animation)tree.attachedObject).identifier.equals(s)))
/*     */       {
/* 289 */         return tree.attachedObject;
/*     */       }
/*     */     } 
/* 292 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public void triggerParent() {
/* 297 */     this.parent.elementTriggered(this);
/*     */   }
/*     */ 
/*     */   
/*     */   public class Tree
/*     */   {
/*     */     public ResourceLocation txLoc;
/*     */     
/*     */     public Object attachedObject;
/*     */     
/*     */     private int theHeight;
/*     */     
/*     */     public boolean canExpand;
/*     */     
/*     */     public boolean collapsed;
/*     */     
/*     */     public int attached;
/*     */     
/*     */     public boolean selected;
/*     */     public boolean dragDraw;
/*     */     
/*     */     public Tree(ResourceLocation loc, Object obj, int h, int attach, boolean expandable, boolean collapse) {
/* 319 */       this.txLoc = loc;
/* 320 */       this.attachedObject = obj;
/* 321 */       this.theHeight = h;
/* 322 */       this.attached = attach;
/* 323 */       this.canExpand = expandable;
/* 324 */       this.collapsed = collapse;
/*     */     }
/*     */ 
/*     */     
/*     */     public int getHeight() {
/* 329 */       return this.theHeight;
/*     */     }
/*     */ 
/*     */     
/*     */     public Tree draw(int mouseX, int mouseY, boolean hover, int width, int treeHeight, boolean hasScroll, int totalHeight, boolean clicking, boolean rClicking) {
/* 334 */       if (ElementListTree.this.treeDragged != this || (ElementListTree.this.dragX == mouseX && ElementListTree.this.dragY == mouseY) || this.dragDraw) {
/*     */         
/* 336 */         double scrollHeight = 0.0D;
/* 337 */         if (hasScroll)
/*     */         {
/* 339 */           scrollHeight = (ElementListTree.this.height - totalHeight) * ElementListTree.this.sliderProg;
/*     */         }
/* 341 */         boolean realBorder = (mouseX >= ElementListTree.this.posX && mouseX < ElementListTree.this.posX + width && mouseY >= (ElementListTree.this.posY + treeHeight) + scrollHeight && mouseY < (ElementListTree.this.posY + treeHeight) + scrollHeight + this.theHeight);
/*     */         
/* 343 */         boolean found = false;
/* 344 */         boolean obstructed = false;
/*     */         
/* 346 */         for (int i = ElementListTree.this.parent.workspace.levels.size() - 1; i >= 0; i--) {
/*     */           
/* 348 */           if (found) {
/*     */             break;
/*     */           }
/*     */           
/* 352 */           for (int j = 0; j < ((ArrayList)ElementListTree.this.parent.workspace.levels.get(i)).size(); j++) {
/*     */             
/* 354 */             Window window = ((ArrayList<Window>)ElementListTree.this.parent.workspace.levels.get(i)).get(j);
/* 355 */             if (window == ElementListTree.this.parent) {
/*     */               
/* 357 */               found = true;
/*     */               break;
/*     */             } 
/* 360 */             if (ElementListTree.this.parent.posX + mouseX >= window.posX && ElementListTree.this.parent.posX + mouseX <= window.posX + window.getWidth() && ElementListTree.this.parent.posY + mouseY >= window.posY && ElementListTree.this.parent.posY + mouseY <= window.posY + window.getHeight() && !(window instanceof me.ichun.mods.ichunutil.client.gui.window.WindowTopDockBase)) {
/*     */               
/* 362 */               obstructed = true;
/*     */               
/*     */               break;
/*     */             } 
/*     */           } 
/*     */         } 
/* 368 */         int offX = 0;
/* 369 */         int offY = 0;
/* 370 */         if (this.dragDraw) {
/*     */           
/* 372 */           scrollHeight -= (ElementListTree.this.height - totalHeight) * (ElementListTree.this.sliderProg - ElementListTree.this.dragScroll);
/* 373 */           offX = mouseX - ElementListTree.this.dragX;
/* 374 */           offY = mouseY - ElementListTree.this.dragY + (int)scrollHeight;
/*     */         } 
/* 376 */         RendererHelper.drawColourOnScreen(ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBorder[0], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBorder[1], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBorder[2], 255, (ElementListTree.this.getPosX() + offX), (ElementListTree.this.getPosY() + offY + treeHeight), width, this.theHeight, 0.0D);
/* 377 */         if (this.selected) {
/*     */           
/* 379 */           RendererHelper.drawColourOnScreen(ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBgSelect[0], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBgSelect[1], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBgSelect[2], 255, (ElementListTree.this.getPosX() + offX + 1), (ElementListTree.this.getPosY() + offY + treeHeight + 1), (width - 2), (this.theHeight - 2), 0.0D);
/*     */         }
/* 381 */         else if (realBorder && !obstructed) {
/*     */           
/* 383 */           RendererHelper.drawColourOnScreen(ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBgHover[0], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBgHover[1], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBgHover[2], 255, (ElementListTree.this.getPosX() + offX + 1), (ElementListTree.this.getPosY() + offY + treeHeight + 1), (width - 2), (this.theHeight - 2), 0.0D);
/*     */         }
/*     */         else {
/*     */           
/* 387 */           RendererHelper.drawColourOnScreen(ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBg[0], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBg[1], ElementListTree.this.parent.workspace.currentTheme.elementTreeItemBg[2], 255, (ElementListTree.this.getPosX() + offX + 1), (ElementListTree.this.getPosY() + offY + treeHeight + 1), (width - 2), (this.theHeight - 2), 0.0D);
/*     */         } 
/*     */         
/* 390 */         if (realBorder && hasScroll)
/*     */         {
/* 392 */           if (mouseY > ElementListTree.this.height + ElementListTree.this.posY || mouseY <= ElementListTree.this.posY) {
/*     */             
/* 394 */             clicking = false;
/* 395 */             rClicking = false;
/*     */           } 
/*     */         }
/*     */         
/* 399 */         if (this.attachedObject instanceof CubeInfo) {
/*     */           
/* 401 */           CubeInfo info = (CubeInfo)this.attachedObject;
/* 402 */           boolean hide = info.hidden;
/* 403 */           int level = this.attached;
/* 404 */           int index = -1;
/* 405 */           for (int j = 0; j < ElementListTree.this.trees.size(); j++) {
/*     */             
/* 407 */             Tree tree = ElementListTree.this.trees.get(j);
/*     */             
/* 409 */             if (tree == this) {
/*     */               
/* 411 */               index = j;
/*     */               break;
/*     */             } 
/*     */           } 
/* 415 */           while (level > 0 && !hide && index != -1) {
/*     */             
/* 417 */             Tree tree = ElementListTree.this.trees.get(--index);
/* 418 */             if (tree.attached == level - 1) {
/*     */               
/* 420 */               level = tree.attached;
/* 421 */               if (tree.attachedObject instanceof CubeInfo) {
/*     */                 
/* 423 */                 hide = ((CubeInfo)tree.attachedObject).hidden; continue;
/*     */               } 
/* 425 */               if (tree.attachedObject instanceof CubeGroup)
/*     */               {
/* 427 */                 hide = ((CubeGroup)tree.attachedObject).hidden;
/*     */               }
/*     */             } 
/*     */           } 
/* 431 */           GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 432 */           RendererHelper.drawTextureOnScreen(ElementListTree.txModel, (ElementListTree.this.getPosX() + offX) + 1.5D + (this.attached * 5), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), (this.theHeight - 4), (this.theHeight - 4), 0.0D);
/* 433 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(ElementListTree.this.parent.workspace.reString(info.name, width - 8), (ElementListTree.this.getPosX() + offX + 4 + 8 + this.attached * 5), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), hide ? Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.fontDim) : Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/* 434 */           if (info.parentIdentifier == null && realBorder && rClicking)
/*     */           {
/* 436 */             ElementListTree.this.rightClickElement(this.attachedObject);
/*     */           }
/*     */         }
/* 439 */         else if (this.attachedObject instanceof CubeGroup) {
/*     */           
/* 441 */           CubeGroup info = (CubeGroup)this.attachedObject;
/* 442 */           boolean hide = info.hidden;
/* 443 */           int level = this.attached;
/* 444 */           int index = -1;
/* 445 */           for (int j = 0; j < ElementListTree.this.trees.size(); j++) {
/*     */             
/* 447 */             Tree tree = ElementListTree.this.trees.get(j);
/*     */             
/* 449 */             if (tree == this) {
/*     */               
/* 451 */               index = j;
/*     */               break;
/*     */             } 
/*     */           } 
/* 455 */           while (level > 0 && !hide && index != -1) {
/*     */             
/* 457 */             Tree tree = ElementListTree.this.trees.get(--index);
/* 458 */             if (tree.attached == level - 1) {
/*     */               
/* 460 */               level = tree.attached;
/* 461 */               if (tree.attachedObject instanceof CubeInfo) {
/*     */                 
/* 463 */                 hide = ((CubeInfo)tree.attachedObject).hidden; continue;
/*     */               } 
/* 465 */               if (tree.attachedObject instanceof CubeGroup)
/*     */               {
/* 467 */                 hide = ((CubeGroup)tree.attachedObject).hidden;
/*     */               }
/*     */             } 
/*     */           } 
/* 471 */           GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 472 */           RendererHelper.drawTextureOnScreen(ElementListTree.txGroup, (ElementListTree.this.getPosX() + offX) + 1.5D + (this.attached * 5), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), (this.theHeight - 4), (this.theHeight - 4), 0.0D);
/* 473 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(ElementListTree.this.parent.workspace.reString(info.name, width - 8), (ElementListTree.this.getPosX() + offX + 4 + 8 + this.attached * 5), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), hide ? Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.fontDim) : Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/* 474 */           if (realBorder && rClicking)
/*     */           {
/* 476 */             ElementListTree.this.rightClickElement(this.attachedObject);
/*     */           }
/*     */         }
/* 479 */         else if (this.attachedObject instanceof ModelInfo) {
/*     */           
/* 481 */           ModelInfo info = (ModelInfo)this.attachedObject;
/* 482 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(ElementListTree.this.parent.workspace.reString(info.modelParent.getClass().getSimpleName() + " - " + info.clz.getSimpleName(), width), (ElementListTree.this.getPosX() + offX + 4), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/*     */         }
/* 484 */         else if (this.attachedObject instanceof File) {
/*     */           
/* 486 */           File info = (File)this.attachedObject;
/* 487 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(info.getName(), (ElementListTree.this.getPosX() + offX + 4), (ElementListTree.this.getPosY() + offY + 3 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/* 488 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a((new SimpleDateFormat()).format(new Date(info.lastModified())), (ElementListTree.this.getPosX() + offX + 4), (ElementListTree.this.getPosY() + offY + 14 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/* 489 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(IOUtil.readableFileSize(info.length()), (ElementListTree.this.getPosX() + offX + width - 4 - ElementListTree.this.parent.workspace.getFontRenderer().func_78256_a(IOUtil.readableFileSize(info.length()))), (ElementListTree.this.getPosY() + offY + 3 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/*     */         }
/* 491 */         else if (this.attachedObject instanceof Theme) {
/*     */           
/* 493 */           Theme theme = (Theme)this.attachedObject;
/* 494 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(ElementListTree.this.parent.workspace.reString(theme.name + " - " + theme.author, width), (ElementListTree.this.getPosX() + offX + 4), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/*     */         }
/* 496 */         else if (this.attachedObject instanceof Animation) {
/*     */           
/* 498 */           Animation anim = (Animation)this.attachedObject;
/* 499 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(ElementListTree.this.parent.workspace.reString(anim.name, width), (ElementListTree.this.getPosX() + offX + 4), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/*     */         }
/* 501 */         else if (this.attachedObject instanceof String) {
/*     */           
/* 503 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(ElementListTree.this.parent.workspace.reString((String)this.attachedObject, width), (ElementListTree.this.getPosX() + offX + 4), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/*     */         }
/* 505 */         else if (this.attachedObject instanceof IListable) {
/*     */           
/* 507 */           IListable info = (IListable)this.attachedObject;
/* 508 */           ElementListTree.this.parent.workspace.getFontRenderer().func_175065_a(ElementListTree.this.parent.workspace.reString(info.localizable() ? I18n.func_74838_a(info.getName()) : info.getName(), width), (ElementListTree.this.getPosX() + offX + 4), (ElementListTree.this.getPosY() + offY + (this.theHeight - (ElementListTree.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), Theme.getAsHex(ElementListTree.this.parent.workspace.currentTheme.font), false);
/*     */         } 
/*     */         
/* 511 */         if (realBorder && clicking && !obstructed) {
/*     */           
/* 513 */           this.selected = true;
/* 514 */           deselectOthers(ElementListTree.this.trees);
/* 515 */           ElementListTree.this.clickElement(this.attachedObject);
/*     */           
/* 517 */           if (ElementListTree.this.clickTimeout > 0 && ElementListTree.this.treeClicked == this)
/*     */           {
/* 519 */             ElementListTree.this.triggerParent();
/*     */           }
/*     */           
/* 522 */           ElementListTree.this.treeClicked = this;
/* 523 */           ElementListTree.this.clickTimeout = 10;
/*     */           
/* 525 */           if (ElementListTree.this.canDrag) {
/*     */             
/* 527 */             ElementListTree.this.treeDragged = this;
/* 528 */             ElementListTree.this.dragX = mouseX;
/* 529 */             ElementListTree.this.dragY = mouseY;
/* 530 */             ElementListTree.this.dragScroll = ElementListTree.this.sliderProg;
/*     */           } 
/*     */         } 
/*     */       } 
/* 534 */       return null;
/*     */     }
/*     */ 
/*     */     
/*     */     public void deselectOthers(ArrayList<Tree> trees) {
/* 539 */       for (Tree tree : trees) {
/*     */         
/* 541 */         if (tree != this && tree.selected)
/*     */         {
/* 543 */           tree.selected = false;
/*     */         }
/*     */       } 
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementListTree.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */