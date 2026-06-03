/*     */ package me.ichun.mods.ichunutil.client.gui.window;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementMinimize;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementTitle;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class Window
/*     */ {
/*     */   public final IWorkspace workspace;
/*     */   public int posX;
/*     */   public int posY;
/*     */   public int width;
/*     */   public int height;
/*     */   public int docked;
/*     */   public boolean minimized;
/*     */   public int clickX;
/*     */   public int clickY;
/*     */   public int clickId;
/*     */   public int oriWidth;
/*     */   public int oriHeight;
/*     */   public int minWidth;
/*     */   public int minHeight;
/*     */   public String titleLocale;
/*     */   public boolean hasTitle;
/*     */   public boolean isTab;
/*  40 */   public ArrayList<Element> elements = new ArrayList<>();
/*     */   
/*     */   public static final int BORDER_SIZE = 3;
/*     */ 
/*     */   
/*     */   public Window(IWorkspace parent, int x, int y, int w, int h, int minW, int minH, String title, boolean hasTit) {
/*  46 */     this.workspace = parent;
/*     */     
/*  48 */     this.posX = x;
/*  49 */     this.posY = y;
/*  50 */     this.oriWidth = this.width = w;
/*  51 */     this.oriHeight = this.height = h;
/*  52 */     this.minWidth = minW;
/*  53 */     this.minHeight = minH;
/*     */     
/*  55 */     this.titleLocale = title;
/*  56 */     this.hasTitle = hasTit;
/*     */     
/*  58 */     if (this.hasTitle)
/*     */     {
/*  60 */       this.elements.add(new ElementTitle(this, 0, 0, parent.field_146294_l - 13, 13, -100));
/*     */     }
/*  62 */     if (canMinimize())
/*     */     {
/*  64 */       this.elements.add(new ElementMinimize(this, this.width - 13, 2, 10, 10, -100));
/*     */     }
/*     */     
/*  67 */     this.docked = -1;
/*     */   }
/*     */ 
/*     */   
/*     */   public Window putInMiddleOfScreen() {
/*  72 */     this.posX = (this.workspace.field_146294_l - this.width) / 2;
/*  73 */     this.posY = (this.workspace.field_146295_m - this.height) / 2;
/*  74 */     resized();
/*  75 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public void update() {
/*  80 */     for (Element element : this.elements)
/*     */     {
/*  82 */       element.update();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY) {
/*  88 */     setScissor();
/*  89 */     drawBackground();
/*  90 */     drawTitle();
/*     */     
/*  92 */     for (Element element : this.elements) {
/*     */       
/*  94 */       if ((element.ignoreMinimized && this.minimized) || !this.minimized) {
/*     */         
/*  96 */         boolean boundary = element.mouseInBoundary(mouseX, mouseY);
/*  97 */         boolean obstructed = false;
/*  98 */         if (boundary) {
/*     */           
/* 100 */           boolean found = false;
/* 101 */           for (int i = 0; i < this.workspace.levels.size(); i++) {
/*     */             
/* 103 */             for (int j = 0; j < ((ArrayList)this.workspace.levels.get(i)).size(); j++) {
/*     */               
/* 105 */               Window window = ((ArrayList<Window>)this.workspace.levels.get(i)).get(j);
/* 106 */               if (!found) {
/*     */                 
/* 108 */                 if (window == this)
/*     */                 {
/* 110 */                   found = true;
/*     */                 }
/*     */               }
/* 113 */               else if (this.posX + mouseX >= window.posX && this.posX + mouseX <= window.posX + window.getWidth() && this.posY + mouseY >= window.posY && this.posY + mouseY <= window.posY + window.getHeight()) {
/*     */                 
/* 115 */                 obstructed = true;
/*     */                 break;
/*     */               } 
/*     */             } 
/*     */           } 
/*     */         } 
/* 121 */         if (boundary && !obstructed) {
/*     */           
/* 123 */           this.workspace.hovering = true;
/* 124 */           if (this.workspace.elementHovered != element) {
/*     */             
/* 126 */             this.workspace.elementHovered = element;
/* 127 */             this.workspace.hoverTime = 0;
/*     */           } 
/*     */         } 
/* 130 */         GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 131 */         element.draw(mouseX, mouseY, (boundary && !obstructed));
/*     */       } 
/*     */     } 
/* 134 */     RendererHelper.endGlScissor();
/*     */   }
/*     */ 
/*     */   
/*     */   public void setScissor() {
/* 139 */     if (this.isTab) {
/*     */       
/* 141 */       RendererHelper.startGlScissor(this.posX + 1, this.posY + 1 + 12, getWidth() - 2, getHeight() - 2 - 12);
/*     */     }
/*     */     else {
/*     */       
/* 145 */       RendererHelper.startGlScissor(this.posX + 1, this.posY + 1, getWidth() - 2, getHeight() - 2);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void drawBackground() {
/* 151 */     if (!this.minimized)
/*     */     {
/* 153 */       if (this.docked >= 0) {
/*     */         
/* 155 */         RendererHelper.drawColourOnScreen(this.workspace.currentTheme.windowBackground[0], this.workspace.currentTheme.windowBackground[1], this.workspace.currentTheme.windowBackground[2], 255, (this.posX + 1), (this.posY + 1), (getWidth() - 2), (getHeight() - 2), 0.0D);
/*     */       }
/*     */       else {
/*     */         
/* 159 */         RendererHelper.drawColourOnScreen(this.workspace.currentTheme.windowBorder[0], this.workspace.currentTheme.windowBorder[1], this.workspace.currentTheme.windowBorder[2], 255, (this.posX + 1), (this.posY + 1), (getWidth() - 2), (getHeight() - 2), 0.0D);
/* 160 */         RendererHelper.drawColourOnScreen(this.workspace.currentTheme.windowBackground[0], this.workspace.currentTheme.windowBackground[1], this.workspace.currentTheme.windowBackground[2], 255, (this.posX + 3), (this.posY + 3), (getWidth() - 6), (getHeight() - 6), 0.0D);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void drawTitle() {
/* 167 */     if (this.hasTitle) {
/*     */       
/* 169 */       RendererHelper.drawColourOnScreen(this.workspace.currentTheme.windowBorder[0], this.workspace.currentTheme.windowBorder[1], this.workspace.currentTheme.windowBorder[2], 255, (this.posX + 1), (this.posY + 1), (getWidth() - 2), 12.0D, 0.0D);
/* 170 */       String titleToRender = I18n.func_74838_a(this.titleLocale);
/* 171 */       while (titleToRender.length() > 1 && this.workspace.getFontRenderer().func_78256_a(titleToRender) > getWidth() - 6 - this.workspace.getFontRenderer().func_78256_a("  _")) {
/*     */         
/* 173 */         if (titleToRender.startsWith("...")) {
/*     */           break;
/*     */         }
/*     */         
/* 177 */         if (titleToRender.endsWith("...")) {
/*     */           
/* 179 */           titleToRender = titleToRender.substring(0, titleToRender.length() - 4) + "...";
/*     */           
/*     */           continue;
/*     */         } 
/* 183 */         titleToRender = titleToRender.substring(0, titleToRender.length() - 1) + "...";
/*     */       } 
/*     */       
/* 186 */       this.workspace.getFontRenderer().func_175065_a(titleToRender, (this.posX + 4), (this.posY + 3), Theme.getAsHex(this.workspace.currentTheme.font), false);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public int onClick(int mouseX, int mouseY, int id) {
/* 192 */     this.clickX = mouseX;
/* 193 */     this.clickY = mouseY;
/* 194 */     this.clickId = id;
/*     */     
/* 196 */     boolean clickedElement = false;
/* 197 */     ArrayList<Element> els = new ArrayList<>(this.elements);
/* 198 */     for (int k = els.size() - 1; k >= 0; k--) {
/*     */       
/* 200 */       Element element = els.get(k);
/* 201 */       if (element.mouseInBoundary(mouseX, mouseY) && ((this.minimized && element.ignoreMinimized) || !this.minimized) && this.workspace.canClickOnElement(this, element) && element.onClick(mouseX, mouseY, id)) {
/*     */         
/* 203 */         if (id == 0) {
/*     */           
/* 205 */           this.workspace.elementDragged = element;
/* 206 */           this.workspace.elementDragX = this.posX + mouseX;
/* 207 */           this.workspace.elementDragY = this.posY + mouseY;
/*     */         } 
/* 209 */         this.workspace.elementSelected = element;
/* 210 */         this.workspace.selectedMouseX = mouseX;
/* 211 */         this.workspace.selectedMouseY = mouseY;
/* 212 */         clickedElement = true;
/*     */       } 
/*     */     } 
/* 215 */     if (!clickedElement) {
/*     */       
/* 217 */       int borderClick = clickedOnBorder(mouseX, mouseY, id);
/* 218 */       if (borderClick > 1)
/*     */       {
/* 220 */         return borderClick + 2;
/*     */       }
/* 222 */       if (clickedOnTitle(mouseX, mouseY, id))
/*     */       {
/* 224 */         return 1;
/*     */       }
/*     */     } 
/* 227 */     return 0;
/*     */   }
/*     */ 
/*     */   
/*     */   public int clickedOnBorder(int mouseX, int mouseY, int id) {
/* 232 */     if (id == 0 && !this.minimized)
/*     */     {
/* 234 */       return ((mouseY <= 4) ? 1 : 0) + (((mouseX <= 4) ? 1 : 0) << 1) + (((mouseY >= getHeight() - 3 - 1) ? 1 : 0) << 2) + (((mouseX >= getWidth() - 3 - 1) ? 1 : 0) << 3) + 1;
/*     */     }
/* 236 */     return 0;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean clickedOnTitle(int mouseX, int mouseY, int id) {
/* 241 */     return (mouseX >= 0 && mouseX <= getWidth() && mouseY >= 0 && mouseY <= 12);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean allowMultipleInstances() {
/* 246 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean interactableWhileNoProjects() {
/* 251 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void elementTriggered(Element element) {}
/*     */ 
/*     */   
/*     */   public void resized() {
/* 260 */     for (Element element : this.elements)
/*     */     {
/* 262 */       element.resized();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canBeDragged() {
/* 268 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void shutdown() {}
/*     */   
/*     */   public void toggleMinimize() {
/* 275 */     this.minimized = !this.minimized;
/* 276 */     if (this.docked >= 0)
/*     */     {
/* 278 */       this.workspace.redock(this.docked, (Window)null);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isStatic() {
/* 284 */     return false;
/*     */   }
/*     */   public boolean canMinimize() {
/* 287 */     return true;
/*     */   }
/*     */   
/*     */   public boolean invertMinimizeSymbol() {
/* 291 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public int getHeight() {
/* 296 */     return this.minimized ? 13 : this.height;
/*     */   }
/*     */ 
/*     */   
/*     */   public int getWidth() {
/* 301 */     return this.width;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/Window.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */