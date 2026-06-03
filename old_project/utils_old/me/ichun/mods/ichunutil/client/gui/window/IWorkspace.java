/*     */ package me.ichun.mods.ichunutil.client.gui.window;
/*     */ 
/*     */ import com.google.common.base.Splitter;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementWindow;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.client.gui.FontRenderer;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import org.lwjgl.input.Keyboard;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public abstract class IWorkspace
/*     */   extends GuiScreen
/*     */ {
/*     */   public int oldWidth;
/*     */   public int oldHeight;
/*     */   public int liveTime;
/*     */   public boolean resize;
/*     */   public Element elementHovered;
/*     */   public int hoverTime;
/*     */   public boolean hovering;
/*  30 */   public int tooltipTime = 20;
/*     */   
/*     */   public Element elementDragged;
/*     */   
/*     */   public int elementDragX;
/*     */   
/*     */   public int elementDragY;
/*     */   
/*     */   public Element elementSelected;
/*     */   
/*     */   public int selectedMouseX;
/*     */   public int selectedMouseY;
/*     */   public Window windowDragged;
/*     */   public int dragType;
/*     */   public boolean mouseLeftDown;
/*     */   public boolean mouseRightDown;
/*     */   public boolean mouseMiddleDown;
/*  47 */   public int VARIABLE_LEVEL = 4;
/*     */   
/*  49 */   public int TOP_DOCK_HEIGHT = 19;
/*     */   
/*  51 */   public Theme currentTheme = Theme.copyInstance();
/*     */   
/*  53 */   public ArrayList<ArrayList<Window>> levels = new ArrayList<>();
/*     */ 
/*     */   
/*     */   public abstract boolean canClickOnElement(Window paramWindow, Element paramElement);
/*     */   
/*     */   public FontRenderer getFontRenderer() {
/*  59 */     return this.field_146289_q;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73866_w_() {
/*  65 */     super.func_73866_w_();
/*  66 */     this.resize = true;
/*  67 */     screenResize();
/*     */     
/*  69 */     Keyboard.enableRepeatEvents(true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73876_c() {
/*  75 */     if (this.resize) {
/*     */       
/*  77 */       this.resize = false;
/*  78 */       screenResize();
/*     */     } 
/*  80 */     if (this.elementHovered != null)
/*     */     {
/*  82 */       this.hoverTime++;
/*     */     }
/*  84 */     for (int i = this.levels.size() - 1; i >= 0; i--) {
/*     */       
/*  86 */       if (((ArrayList)this.levels.get(i)).isEmpty() && i >= this.VARIABLE_LEVEL) {
/*     */         
/*  88 */         this.levels.remove(i);
/*     */       }
/*     */       else {
/*     */         
/*  92 */         for (int j = ((ArrayList)this.levels.get(i)).size() - 1; j >= 0; j--)
/*     */         {
/*  94 */           ((Window)((ArrayList<Window>)this.levels.get(i)).get(j)).update();
/*     */         }
/*     */       } 
/*     */     } 
/*  98 */     this.liveTime++;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean drawWindows(int mouseX, int mouseY) {
/* 103 */     this.hovering = false;
/* 104 */     boolean hasClicked = false;
/* 105 */     boolean onWindow = false;
/* 106 */     Element prevElementSelected = this.elementSelected;
/* 107 */     this.elementSelected = null;
/*     */     
/* 109 */     GlStateManager.func_179126_j();
/* 110 */     GlStateManager.func_179132_a(true);
/* 111 */     GlStateManager.func_179109_b(0.0F, 0.0F, 100.0F);
/* 112 */     for (int i = this.levels.size() - 1; i >= 0; i--) {
/*     */       
/* 114 */       for (int j = ((ArrayList)this.levels.get(i)).size() - 1; j >= 0; j--) {
/*     */         
/* 116 */         Window window = ((ArrayList<Window>)this.levels.get(i)).get(j);
/* 117 */         if (mouseX >= window.posX && mouseX <= window.posX + window.getWidth() && mouseY >= window.posY && mouseY <= window.posY + window.getHeight()) {
/*     */           
/* 119 */           onWindow = true;
/* 120 */           if (!hasClicked && this.liveTime > 5) {
/*     */             
/* 122 */             if (Mouse.isButtonDown(0) && !this.mouseLeftDown) {
/*     */               
/* 124 */               this.windowDragged = window;
/* 125 */               this.dragType = window.onClick(mouseX - window.posX, mouseY - window.posY, 0);
/* 126 */               hasClicked = true;
/*     */             } 
/* 128 */             if (Mouse.isButtonDown(1) && !this.mouseRightDown) {
/*     */               
/* 130 */               this.windowDragged = window;
/* 131 */               this.dragType = window.onClick(mouseX - window.posX, mouseY - window.posY, 1);
/* 132 */               hasClicked = true;
/*     */             } 
/* 134 */             if (Mouse.isButtonDown(2) && !this.mouseMiddleDown) {
/*     */               
/* 136 */               this.windowDragged = window;
/* 137 */               this.dragType = window.onClick(mouseX - window.posX, mouseY - window.posY, 2);
/* 138 */               hasClicked = true;
/*     */             } 
/*     */           } 
/*     */         } 
/* 142 */         window.draw(mouseX - window.posX, mouseY - window.posY);
/*     */       } 
/* 144 */       GlStateManager.func_179109_b(0.0F, 0.0F, -10.0F);
/*     */     } 
/* 146 */     RendererHelper.endGlScissor();
/*     */     
/* 148 */     if (!hasClicked) {
/*     */       
/* 150 */       if (((Mouse.isButtonDown(0) && !this.mouseLeftDown) || (Mouse.isButtonDown(1) && !this.mouseRightDown) || (Mouse.isButtonDown(2) && !this.mouseMiddleDown)) && prevElementSelected != null && (mouseX < prevElementSelected.getPosX() || mouseX > prevElementSelected.getPosX() + prevElementSelected.width || mouseY < prevElementSelected.getPosY() || mouseY > prevElementSelected.getPosY() + prevElementSelected.height))
/*     */       {
/* 152 */         prevElementSelected.deselected();
/*     */       }
/*     */       else
/*     */       {
/* 156 */         this.elementSelected = prevElementSelected;
/*     */       }
/*     */     
/* 159 */     } else if (this.elementSelected != prevElementSelected) {
/*     */       
/* 161 */       if (this.elementSelected != null) {
/*     */         
/* 163 */         this.elementSelected.selected();
/* 164 */         if (this.elementSelected instanceof me.ichun.mods.ichunutil.client.gui.window.element.ITextInput)
/*     */         {
/* 166 */           this.elementSelected.onClick(this.selectedMouseX, this.selectedMouseY, 0);
/*     */         }
/*     */       } 
/* 169 */       if (prevElementSelected != null)
/*     */       {
/* 171 */         prevElementSelected.deselected();
/*     */       }
/*     */     }
/*     */     else {
/*     */       
/* 176 */       this.elementSelected = prevElementSelected;
/*     */     } 
/* 178 */     return onWindow;
/*     */   }
/*     */ 
/*     */   
/*     */   public void updateElementHovered(int mouseX, int mouseY, int scroll) {
/* 183 */     if (!this.hovering) {
/*     */       
/* 185 */       this.elementHovered = null;
/* 186 */       this.hoverTime = 0;
/*     */     }
/* 188 */     else if (this.elementHovered != null) {
/*     */       
/* 190 */       boolean activated = false;
/* 191 */       if (scroll != 0)
/*     */       {
/* 193 */         activated = this.elementHovered.mouseScroll(mouseX - this.elementHovered.parent.posX, mouseY - this.elementHovered.parent.posY, Math.round((scroll / 120)));
/*     */       }
/* 195 */       if (activated) {
/*     */         
/* 197 */         if (this.elementSelected != null)
/*     */         {
/* 199 */           this.elementSelected.deselected();
/*     */         }
/* 201 */         this.elementHovered.onClick(mouseX - this.elementHovered.parent.posX, mouseY - this.elementHovered.parent.posY, 2);
/* 202 */         this.elementSelected = this.elementHovered;
/*     */       } 
/* 204 */       String tooltip = this.elementHovered.tooltip();
/* 205 */       if (this.hoverTime > this.tooltipTime && tooltip != null) {
/*     */         
/* 207 */         GlStateManager.func_179109_b(0.0F, 0.0F, 20.0F * this.levels.size());
/* 208 */         List<String> tips = Splitter.on("\n").splitToList(tooltip);
/* 209 */         List<String> tipss = Splitter.on("\\n").splitToList(tooltip);
/* 210 */         tips = new ArrayList<>((tipss.size() > tips.size()) ? tipss : tips);
/* 211 */         if (tips.size() == 1) {
/*     */           
/* 213 */           tips.add(I18n.func_74838_a(tips.get(0)));
/* 214 */           tips.remove(0);
/*     */         } 
/* 216 */         int xOffset = 5;
/* 217 */         int yOffset = 20;
/* 218 */         int longest = 0;
/* 219 */         for (String tip : tips) {
/*     */           
/* 221 */           int length = this.field_146289_q.func_78256_a(tip);
/* 222 */           if (length > longest)
/*     */           {
/* 224 */             longest = length;
/*     */           }
/*     */         } 
/* 227 */         int size = longest + 4;
/* 228 */         int ySize = 1 + tips.size() * (this.field_146289_q.field_78288_b + 1);
/* 229 */         if (this.field_146294_l - mouseX < size)
/*     */         {
/* 231 */           xOffset -= size - this.field_146294_l - mouseX + 20;
/*     */         }
/* 233 */         if (this.field_146295_m - mouseY + ySize + yOffset < 0)
/*     */         {
/* 235 */           yOffset = -20;
/*     */         }
/* 237 */         RendererHelper.drawColourOnScreen(this.currentTheme.windowBorder[0], this.currentTheme.windowBorder[1], this.currentTheme.windowBorder[2], 255, (mouseX + xOffset), (mouseY + yOffset), (longest + 4), ySize, 0.0D);
/* 238 */         RendererHelper.drawColourOnScreen(this.currentTheme.windowBackground[0], this.currentTheme.windowBackground[1], this.currentTheme.windowBackground[2], 255, (mouseX + xOffset + 1), (mouseY + yOffset + 1), (longest + 4 - 2), (ySize - 2), 0.0D);
/* 239 */         for (int i = 0; i < tips.size(); i++)
/*     */         {
/* 241 */           this.field_146289_q.func_175065_a(tips.get(i), (mouseX + xOffset + 2), (mouseY + yOffset + 2 + i * (this.field_146289_q.field_78288_b + 1)), Theme.getAsHex(this.currentTheme.font), false);
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void updateWindowDragged(int mouseX, int mouseY) {
/* 250 */     if (this.windowDragged != null)
/*     */     {
/* 252 */       if ((this.windowDragged.clickId == 0 && !this.mouseLeftDown) || (this.windowDragged.clickId == 1 && !this.mouseRightDown) || (this.windowDragged.clickId == 2 && !this.mouseMiddleDown)) {
/*     */         
/* 254 */         this.windowDragged = null;
/*     */       }
/*     */       else {
/*     */         
/* 258 */         bringWindowToFront(this.windowDragged);
/* 259 */         if (this.dragType == 1) {
/*     */           
/* 261 */           if (this.windowDragged.canBeDragged()) {
/*     */             
/* 263 */             int moveX = this.windowDragged.clickX - mouseX - this.windowDragged.posX;
/* 264 */             int moveY = this.windowDragged.clickY - mouseY - this.windowDragged.posY;
/* 265 */             if (this.windowDragged.docked < 0) {
/*     */               
/* 267 */               this.windowDragged.posX -= moveX;
/* 268 */               this.windowDragged.posY -= moveY;
/*     */ 
/*     */             
/*     */             }
/* 272 */             else if (Math.sqrt((moveX * moveX + moveY + moveY)) > 5.0D) {
/*     */               
/* 274 */               removeFromDock(this.windowDragged);
/* 275 */               this.windowDragged.posX -= moveX;
/* 276 */               this.windowDragged.posY -= moveY;
/*     */             } 
/*     */ 
/*     */ 
/*     */             
/* 281 */             boolean tabbed = false;
/* 282 */             for (int i = this.levels.size() - 1; i >= 0; i--) {
/*     */               
/* 284 */               for (int j = ((ArrayList)this.levels.get(i)).size() - 1; j >= 0; j--) {
/*     */                 
/* 286 */                 Window window = ((ArrayList<Window>)this.levels.get(i)).get(j);
/* 287 */                 if (!tabbed && window.canBeDragged() && window != this.windowDragged)
/*     */                 {
/*     */ 
/*     */                   
/* 291 */                   if (mouseX - window.posX >= 0 && mouseX - window.posX <= window.getWidth() && mouseY - window.posY >= 0 && mouseY - window.posY <= 12) {
/*     */                     WindowTabs tabs;
/*     */                     
/* 294 */                     if (window instanceof WindowTabs) {
/*     */                       
/* 296 */                       tabs = (WindowTabs)window;
/*     */                     }
/*     */                     else {
/*     */                       
/* 300 */                       tabs = new WindowTabs(this, window);
/*     */                     } 
/* 302 */                     if (this.windowDragged.minimized)
/*     */                     {
/* 304 */                       this.windowDragged.toggleMinimize();
/*     */                     }
/* 306 */                     tabs.addWindow(this.windowDragged, true);
/* 307 */                     ((ArrayList)this.levels.get(i)).remove(j);
/* 308 */                     ((ArrayList<WindowTabs>)this.levels.get(i)).add(j, tabs);
/* 309 */                     if (i < this.VARIABLE_LEVEL)
/*     */                     {
/* 311 */                       redock(i, (Window)null);
/*     */                     }
/* 313 */                     removeWindow(this.windowDragged);
/* 314 */                     this.windowDragged = null;
/* 315 */                     tabbed = true;
/*     */                   } 
/*     */                 }
/*     */               } 
/*     */             } 
/* 320 */             if (mouseX <= 10) {
/*     */               
/* 322 */               addToDock(0, this.windowDragged);
/* 323 */               this.windowDragged = null;
/*     */             } 
/* 325 */             if (mouseX >= this.field_146294_l - 10) {
/*     */               
/* 327 */               addToDock(1, this.windowDragged);
/* 328 */               this.windowDragged = null;
/*     */             } 
/*     */           } 
/*     */           
/* 332 */           if (this.windowDragged != null)
/*     */           {
/* 334 */             this.windowDragged.resized();
/*     */           }
/*     */         } 
/* 337 */         if (this.dragType >= 2) {
/*     */           
/* 339 */           int bordersClicked = this.dragType - 3;
/* 340 */           if ((bordersClicked & 0x1) == 1 && ((this.windowDragged.docked != 0 && this.windowDragged.docked != 1) || ((ArrayList)this.levels.get(this.windowDragged.docked)).isEmpty() || ((ArrayList<Window>)this.levels.get(this.windowDragged.docked)).get(0) != this.windowDragged)) {
/*     */             
/* 342 */             this.windowDragged.height += this.windowDragged.clickY - mouseY - this.windowDragged.posY;
/* 343 */             this.windowDragged.posY -= this.windowDragged.clickY - mouseY - this.windowDragged.posY;
/* 344 */             if (this.windowDragged.getHeight() < this.windowDragged.minHeight) {
/*     */               
/* 346 */               int resize = this.windowDragged.getHeight() - this.windowDragged.minHeight;
/* 347 */               this.windowDragged.posY += resize;
/* 348 */               this.windowDragged.height -= resize;
/*     */             }
/*     */             else {
/*     */               
/* 352 */               this.windowDragged.clickY = mouseY - this.windowDragged.posY;
/*     */             } 
/*     */           } 
/* 355 */           if ((bordersClicked >> 1 & 0x1) == 1 && this.windowDragged.docked != 0) {
/*     */             
/* 357 */             this.windowDragged.width += this.windowDragged.clickX - mouseX - this.windowDragged.posX;
/* 358 */             this.windowDragged.posX -= this.windowDragged.clickX - mouseX - this.windowDragged.posX;
/* 359 */             if (this.windowDragged.getWidth() < this.windowDragged.minWidth) {
/*     */               
/* 361 */               int resize = this.windowDragged.getWidth() - this.windowDragged.minWidth;
/* 362 */               this.windowDragged.posX += resize;
/* 363 */               this.windowDragged.width -= resize;
/*     */             }
/*     */             else {
/*     */               
/* 367 */               this.windowDragged.clickX = mouseX - this.windowDragged.posX;
/*     */             } 
/*     */           } 
/* 370 */           if ((bordersClicked >> 2 & 0x1) == 1) {
/*     */             
/* 372 */             this.windowDragged.height -= this.windowDragged.clickY - mouseY - this.windowDragged.posY;
/* 373 */             if (this.windowDragged.getHeight() < this.windowDragged.minHeight) {
/*     */               
/* 375 */               this.windowDragged.height = this.windowDragged.minHeight;
/*     */             }
/*     */             else {
/*     */               
/* 379 */               this.windowDragged.clickY = mouseY - this.windowDragged.posY;
/*     */             } 
/*     */           } 
/* 382 */           if ((bordersClicked >> 3 & 0x1) == 1 && this.windowDragged.docked != 1) {
/*     */             
/* 384 */             this.windowDragged.width -= this.windowDragged.clickX - mouseX - this.windowDragged.posX;
/* 385 */             if (this.windowDragged.getWidth() < this.windowDragged.minWidth) {
/*     */               
/* 387 */               this.windowDragged.width = this.windowDragged.minWidth;
/*     */             }
/*     */             else {
/*     */               
/* 391 */               this.windowDragged.clickX = mouseX - this.windowDragged.posX;
/*     */             } 
/*     */           } 
/* 394 */           this.windowDragged.resized();
/*     */           
/* 396 */           if (this.windowDragged.docked >= 0)
/*     */           {
/* 398 */             redock(this.windowDragged.docked, this.windowDragged);
/*     */           }
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void updateElementDragged(int mouseX, int mouseY) {
/* 407 */     if (this.elementDragged != null)
/*     */     {
/* 409 */       if (!this.mouseLeftDown) {
/*     */         
/* 411 */         this.elementDragged = null;
/*     */       }
/* 413 */       else if (mouseX - this.elementDragged.parent.posX < 0 || mouseX - this.elementDragged.parent.posX > this.elementDragged.parent.getWidth() || mouseY - this.elementDragged.parent.posY < 0 || mouseY - this.elementDragged.parent.posY > 12) {
/*     */         
/* 415 */         if (this.elementDragged instanceof ElementWindow) {
/*     */           
/* 417 */           (WindowTabs)((ElementWindow)this.elementDragged).parent; WindowTabs.detach((ElementWindow)this.elementDragged);
/*     */           
/* 419 */           ElementWindow element = (ElementWindow)this.elementDragged;
/*     */           
/* 421 */           this.windowDragged = element.mountedWindow;
/* 422 */           this.windowDragged.docked = -1;
/* 423 */           this.dragType = 1;
/*     */           
/* 425 */           this.windowDragged.width = element.oriWidth;
/* 426 */           this.windowDragged.height = element.oriHeight;
/*     */           
/* 428 */           this.windowDragged.posX = mouseX - this.windowDragged.getWidth() / 2;
/* 429 */           this.windowDragged.posY = mouseY - 6;
/*     */           
/* 431 */           this.windowDragged.resized();
/*     */           
/* 433 */           this.elementDragged = null;
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void updateKeyStates() {
/* 441 */     this.mouseLeftDown = Mouse.isButtonDown(0);
/* 442 */     this.mouseRightDown = Mouse.isButtonDown(1);
/* 443 */     this.mouseMiddleDown = Mouse.isButtonDown(2);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canUseDocks() {
/* 448 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void addToDock(int dock, Window window) {
/* 453 */     if (canUseDocks() && window != null && window.docked < 0) {
/*     */       
/* 455 */       if (window.minimized)
/*     */       {
/* 457 */         window.toggleMinimize();
/*     */       }
/* 459 */       ArrayList<Window> docked = this.levels.get(dock);
/* 460 */       window.docked = dock;
/* 461 */       window.oriHeight = window.height;
/* 462 */       window.oriWidth = window.width;
/* 463 */       docked.add(window);
/* 464 */       for (int i = this.VARIABLE_LEVEL; i < this.levels.size(); i++)
/*     */       {
/* 466 */         ((ArrayList)this.levels.get(i)).remove(window);
/*     */       }
/*     */       
/* 469 */       redock(dock, (Window)null);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void redock(int dock, Window pref) {
/* 475 */     ArrayList<Window> docked = this.levels.get(dock);
/* 476 */     int prefInt = -2;
/* 477 */     if (pref != null)
/*     */     {
/* 479 */       for (int i = 0; i < docked.size(); i++) {
/*     */         
/* 481 */         if (docked.get(i) == pref)
/*     */         {
/* 483 */           prefInt = i;
/*     */         }
/*     */       } 
/*     */     }
/* 487 */     for (int j = 0; j < docked.size(); j++) {
/*     */       
/* 489 */       Window window = docked.get(j);
/* 490 */       if (dock == 0) {
/*     */         
/* 492 */         window.posX = -1;
/*     */       }
/* 494 */       else if (dock == 1) {
/*     */         
/* 496 */         window.posX = this.field_146294_l - window.getWidth() + 1;
/*     */       } 
/* 498 */       if (dock <= 1) {
/*     */         
/* 500 */         if (prefInt != -2) {
/*     */           
/* 502 */           ((Window)docked.get(0)).width = ((Window)docked.get(prefInt)).width;
/*     */ 
/*     */         
/*     */         }
/* 506 */         else if (j == 0) {
/*     */           
/* 508 */           window.posY = this.TOP_DOCK_HEIGHT;
/*     */         }
/*     */         else {
/*     */           
/* 512 */           window.width = ((Window)docked.get(0)).width;
/* 513 */           ((Window)docked.get(j - 1)).posY += ((Window)docked.get(j - 1)).minimized ? 12 : ((((Window)docked.get(j - 1)).height + ((Window)docked.get(j - 1)).posY + 2 >= this.field_146295_m) ? ((Window)docked.get(j - 1)).oriHeight : ((Window)docked.get(j - 1)).height);
/* 514 */           ((Window)docked.get(j - 1)).height = window.posY - ((Window)docked.get(j - 1)).posY + 2;
/*     */         } 
/*     */         
/* 517 */         if (j - 1 == prefInt) {
/*     */           
/* 519 */           window.height += window.posY - ((Window)docked.get(j - 1)).posY + ((Window)docked.get(j - 1)).height + 2;
/* 520 */           window.posY -= window.posY - ((Window)docked.get(j - 1)).posY + ((Window)docked.get(j - 1)).height + 2;
/*     */         } 
/* 522 */         if (j + 1 == prefInt) {
/*     */           
/* 524 */           window.height = ((Window)docked.get(j + 1)).posY - window.posY + 2;
/* 525 */           if (window.height < window.minHeight + 2) {
/*     */             
/* 527 */             window.height = window.minHeight + 2;
/* 528 */             ((Window)docked.get(prefInt)).posY = window.posY + window.height - 2;
/* 529 */             this.windowDragged = null;
/* 530 */             this.dragType = 0;
/*     */           } 
/*     */         } 
/* 533 */         window.width = ((Window)docked.get(0)).width;
/*     */         
/* 535 */         redock(2, (Window)null);
/*     */       }
/* 537 */       else if (dock == 2) {
/*     */         
/* 539 */         int pX1 = -1;
/* 540 */         int pX2 = this.field_146294_l + 1;
/* 541 */         if (!((ArrayList)this.levels.get(0)).isEmpty())
/*     */         {
/* 543 */           pX1 = ((Window)((ArrayList)this.levels.get(0)).get(0)).width - 2;
/*     */         }
/* 545 */         if (!((ArrayList)this.levels.get(1)).isEmpty())
/*     */         {
/* 547 */           pX2 = ((Window)((ArrayList)this.levels.get(1)).get(0)).posX + 1;
/*     */         }
/* 549 */         window.posX = pX1;
/* 550 */         window.width = pX2 - pX1;
/* 551 */         window.posY = this.field_146295_m - window.getHeight() + 1;
/*     */       } 
/* 553 */       window.resized();
/*     */     } 
/* 555 */     screenResize();
/*     */   }
/*     */ 
/*     */   
/*     */   public void removeFromDock(Window window) {
/* 560 */     for (int i = 2; i >= 0; i--) {
/*     */       
/* 562 */       ArrayList<Window> docked = this.levels.get(i);
/* 563 */       for (int j = docked.size() - 1; j >= 0; j--) {
/*     */         
/* 565 */         Window window1 = docked.get(j);
/* 566 */         if (window1 == window) {
/*     */           
/* 568 */           docked.remove(j);
/*     */           
/* 570 */           redock(i, (Window)null);
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/* 576 */     window.docked = -1;
/* 577 */     window.height = window.oriHeight;
/* 578 */     window.width = window.oriWidth;
/*     */     
/* 580 */     addWindowOnTop(window);
/*     */     
/* 582 */     window.resized();
/*     */     
/* 584 */     redock(2, (Window)null);
/*     */   }
/*     */ 
/*     */   
/*     */   public void removeWindow(Window window) {
/* 589 */     removeWindow(window, false);
/*     */   }
/*     */ 
/*     */   
/*     */   public void removeWindow(Window window, boolean checkTab) {
/* 594 */     for (int i = this.levels.size() - 1; i >= 0; i--) {
/*     */       
/* 596 */       for (int j = ((ArrayList)this.levels.get(i)).size() - 1; j >= 0; j--) {
/*     */         
/* 598 */         Window window1 = ((ArrayList<Window>)this.levels.get(i)).get(j);
/* 599 */         if (window1 instanceof WindowTabs && !(window instanceof WindowTabs) && checkTab) {
/*     */           
/* 601 */           WindowTabs tabs = (WindowTabs)window1;
/* 602 */           for (ElementWindow tab : tabs.tabs) {
/*     */             
/* 604 */             if (tab.mountedWindow == window) {
/*     */               
/* 606 */               Window win = WindowTabs.detach(tab);
/* 607 */               win.docked = -1;
/*     */               
/* 609 */               win.width = tab.oriWidth;
/* 610 */               win.height = tab.oriHeight;
/*     */               
/* 612 */               win.posX = this.field_146294_l / 2 - win.width / 2;
/* 613 */               win.posY = this.field_146295_m / 2 - win.height / 2;
/*     */               
/* 615 */               win.resized();
/*     */               
/* 617 */               removeWindow(win);
/*     */               
/*     */               return;
/*     */             } 
/*     */           } 
/*     */         } 
/* 623 */         if (window1 == window) {
/*     */           
/* 625 */           if (i < this.VARIABLE_LEVEL) {
/*     */             
/* 627 */             removeFromDock(window1);
/* 628 */             removeWindow(window1, checkTab);
/*     */             
/*     */             break;
/*     */           } 
/* 632 */           ((ArrayList)this.levels.get(i)).remove(j);
/* 633 */           if (((ArrayList)this.levels.get(i)).isEmpty())
/*     */           {
/* 635 */             this.levels.remove(i);
/*     */           }
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void addWindowOnTop(Window window) {
/* 646 */     if (!window.allowMultipleInstances() && window.getClass() != Window.class)
/*     */     {
/* 648 */       for (int i = this.levels.size() - 1; i >= 0; i--) {
/*     */         
/* 650 */         for (int j = ((ArrayList)this.levels.get(i)).size() - 1; j >= 0; j--) {
/*     */           
/* 652 */           Window window1 = ((ArrayList<Window>)this.levels.get(i)).get(j);
/* 653 */           if (window != window1)
/*     */           {
/*     */ 
/*     */             
/* 657 */             if (window1 instanceof WindowTabs) {
/*     */               
/* 659 */               WindowTabs tabs = (WindowTabs)window1;
/* 660 */               for (ElementWindow tab : tabs.tabs) {
/*     */                 
/* 662 */                 if (tab.mountedWindow.getClass() == window.getClass()) {
/*     */                   
/* 664 */                   Window win = WindowTabs.detach(tab);
/* 665 */                   win.docked = -1;
/*     */                   
/* 667 */                   win.width = tab.oriWidth;
/* 668 */                   win.height = tab.oriHeight;
/*     */                   
/* 670 */                   win.posX = this.field_146294_l / 2 - win.width / 2;
/* 671 */                   win.posY = this.field_146295_m / 2 - win.height / 2;
/*     */                   
/* 673 */                   win.resized();
/*     */                   
/* 675 */                   bringWindowToFront(win);
/*     */ 
/*     */ 
/*     */                   
/*     */                   return;
/*     */                 } 
/*     */               } 
/* 682 */             } else if (window1.getClass() == window.getClass()) {
/*     */               
/* 684 */               if (window1.docked >= 0)
/*     */               {
/* 686 */                 removeFromDock(window1);
/*     */               }
/* 688 */               window1.docked = -1;
/*     */               
/* 690 */               if (window1.height > this.field_146295_m)
/*     */               {
/* 692 */                 window1.height = window1.minHeight;
/*     */               }
/* 694 */               if (window1.width > this.field_146294_l)
/*     */               {
/* 696 */                 window1.width = window1.minWidth;
/*     */               }
/*     */               
/* 699 */               window1.posX = this.field_146294_l / 2 - window1.width / 2;
/* 700 */               window1.posY = this.field_146295_m / 2 - window1.height / 2;
/*     */               
/* 702 */               window1.resized();
/* 703 */               bringWindowToFront(window1);
/*     */               return;
/*     */             } 
/*     */           }
/*     */         } 
/*     */       } 
/*     */     }
/* 710 */     ArrayList<Window> topLevel = new ArrayList<>();
/* 711 */     topLevel.add(window);
/* 712 */     this.levels.add(topLevel);
/*     */   }
/*     */   
/*     */   public void screenResize() {
/*     */     int i;
/* 717 */     for (i = 0; i < this.VARIABLE_LEVEL; i++) {
/*     */       
/* 719 */       ArrayList<Window> docked = this.levels.get(i);
/* 720 */       for (int j = 0; j < docked.size(); j++) {
/*     */         
/* 722 */         Window window = docked.get(j);
/*     */         
/* 724 */         if (i == 0) {
/*     */           
/* 726 */           window.posX = -1;
/*     */         }
/* 728 */         else if (i == 1) {
/*     */           
/* 730 */           window.posX = this.field_146294_l - window.getWidth() + 1;
/*     */         }
/* 732 */         else if (i == 2) {
/*     */           
/* 734 */           int pX1 = -1;
/* 735 */           int pX2 = this.field_146294_l + 1;
/* 736 */           if (!((ArrayList)this.levels.get(0)).isEmpty())
/*     */           {
/* 738 */             pX1 = ((Window)((ArrayList)this.levels.get(0)).get(0)).width - 2;
/*     */           }
/* 740 */           if (!((ArrayList)this.levels.get(1)).isEmpty())
/*     */           {
/* 742 */             pX2 = ((Window)((ArrayList)this.levels.get(1)).get(0)).posX + 1;
/*     */           }
/* 744 */           window.posX = pX1;
/* 745 */           window.width = pX2 - pX1;
/* 746 */           window.posY = this.field_146295_m - window.getHeight() + 1;
/*     */         } 
/* 748 */         if (j == docked.size() - 1 && i != 2)
/*     */         {
/* 750 */           window.height = this.field_146295_m - window.posY + 1;
/*     */         }
/*     */         
/* 753 */         if (window.posX == (this.oldWidth - window.width) / 2 && window.posY == (this.oldHeight - window.height) / 2) {
/*     */           
/* 755 */           window.posX = (this.field_146294_l - window.width) / 2;
/* 756 */           window.posY = (this.field_146295_m - window.height) / 2;
/*     */         } 
/*     */         
/* 759 */         window.resized();
/*     */       } 
/*     */     } 
/*     */     
/* 763 */     for (i = this.VARIABLE_LEVEL; i < this.levels.size(); i++) {
/*     */       
/* 765 */       ArrayList<Window> docked = this.levels.get(i);
/* 766 */       for (int j = 0; j < docked.size(); j++) {
/*     */         
/* 768 */         Window window = docked.get(j);
/*     */         
/* 770 */         if (window.posX == (this.oldWidth - window.width) / 2 && window.posY == (this.oldHeight - window.height) / 2)
/*     */         {
/* 772 */           window.putInMiddleOfScreen();
/*     */         }
/*     */         
/* 775 */         window.resized();
/*     */       } 
/*     */     } 
/*     */     
/* 779 */     this.oldWidth = this.field_146294_l;
/* 780 */     this.oldHeight = this.field_146295_m;
/*     */   }
/*     */ 
/*     */   
/*     */   public void bringWindowToFront(Window window) {
/* 785 */     if (window.isStatic()) {
/*     */       return;
/*     */     }
/*     */     
/* 789 */     for (int i = this.levels.size() - 1; i >= 0; i--) {
/*     */       
/* 791 */       for (int j = ((ArrayList)this.levels.get(i)).size() - 1; j >= 0; j--) {
/*     */         
/* 793 */         Window window1 = ((ArrayList<Window>)this.levels.get(i)).get(j);
/* 794 */         if (window1 == window && window.docked < 0 && (i != this.levels.size() - 1 || ((ArrayList)this.levels.get(i)).size() != 1)) {
/*     */           
/* 796 */           ArrayList<Window> topLevel = new ArrayList<>();
/* 797 */           topLevel.add(window1);
/* 798 */           ((ArrayList)this.levels.get(i)).remove(j);
/* 799 */           if (((ArrayList)this.levels.get(i)).isEmpty() && i >= this.VARIABLE_LEVEL)
/*     */           {
/* 801 */             this.levels.remove(i);
/*     */           }
/* 803 */           this.levels.add(topLevel);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public String reString(String s, int width) {
/* 811 */     while (s.length() > 1 && getFontRenderer().func_78256_a(s) > width - 3) {
/*     */       
/* 813 */       if (s.startsWith("...")) {
/*     */         break;
/*     */       }
/*     */       
/* 817 */       if (s.endsWith("...")) {
/*     */         
/* 819 */         s = s.substring(0, s.length() - 4) + "...";
/*     */         
/*     */         continue;
/*     */       } 
/* 823 */       s = s.substring(0, s.length() - 1) + "...";
/*     */     } 
/*     */     
/* 826 */     return s;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/IWorkspace.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */