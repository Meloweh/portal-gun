/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.WindowTabs;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ 
/*     */ public class ElementWindow
/*     */   extends Element
/*     */ {
/*     */   public Window mountedWindow;
/*     */   public int oriWidth;
/*     */   public int oriHeight;
/*     */   
/*     */   public ElementWindow(Window window, int x, int y, int w, int h, int ID, Window mount) {
/*  17 */     super(window, x, y, w, h, ID, true);
/*  18 */     this.mountedWindow = mount;
/*  19 */     this.oriWidth = this.mountedWindow.width;
/*  20 */     this.oriHeight = this.mountedWindow.height;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  26 */     this.mountedWindow.update();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  32 */     String titleToRender = I18n.func_74838_a(this.mountedWindow.titleLocale);
/*  33 */     while (titleToRender.length() > 1 && this.parent.workspace.getFontRenderer().func_78256_a(titleToRender) > this.width) {
/*     */       
/*  35 */       if (titleToRender.startsWith("... ")) {
/*     */         break;
/*     */       }
/*     */       
/*  39 */       if (titleToRender.endsWith("... ")) {
/*     */         
/*  41 */         titleToRender = titleToRender.substring(0, titleToRender.length() - 5) + "... ";
/*     */         
/*     */         continue;
/*     */       } 
/*  45 */       titleToRender = titleToRender.substring(0, titleToRender.length() - 1) + "... ";
/*     */     } 
/*     */     
/*  48 */     this.parent.workspace.getFontRenderer().func_175065_a(titleToRender, (this.parent.posX + this.posX + 4), (this.parent.posY + this.posY + 3), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*     */     
/*  50 */     this.mountedWindow.docked = this.parent.docked;
/*  51 */     this.mountedWindow.posX = this.parent.posX;
/*  52 */     this.mountedWindow.posY = this.parent.posY;
/*  53 */     this.mountedWindow.width = this.parent.width;
/*  54 */     this.mountedWindow.height = this.parent.height;
/*     */     
/*  56 */     if (this.parent instanceof WindowTabs) {
/*     */       
/*  58 */       WindowTabs tab = (WindowTabs)this.parent;
/*  59 */       if (tab.minimized && this.id != tab.tabs.size() - 1)
/*     */       {
/*  61 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.tabSideInactive[0], this.parent.workspace.currentTheme.tabSideInactive[1], this.parent.workspace.currentTheme.tabSideInactive[2], 255, (getPosX() + this.width + 1), (getPosY() + 1), 1.0D, this.height, 0.0D);
/*     */       }
/*  63 */       if (tab.selectedTab == this.id && !tab.minimized) {
/*     */         
/*  65 */         this.mountedWindow.isTab = true;
/*  66 */         this.mountedWindow.draw(mouseX, mouseY);
/*  67 */         this.mountedWindow.isTab = false;
/*  68 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.windowBorder[0], this.parent.workspace.currentTheme.windowBorder[1], this.parent.workspace.currentTheme.windowBorder[2], 255, getPosX(), (getPosY() + 1 + this.height), (this.width + 3), 2.0D, 0.0D);
/*     */       }
/*  70 */       else if (hover) {
/*     */         
/*  72 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.tabBorder[0], this.parent.workspace.currentTheme.tabBorder[1], this.parent.workspace.currentTheme.tabBorder[2], 255, (getPosX() + 2), (getPosY() + 1), this.width, 1.0D, 0.0D);
/*  73 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.tabBorder[0], this.parent.workspace.currentTheme.tabBorder[1], this.parent.workspace.currentTheme.tabBorder[2], 255, (getPosX() + 2), (getPosY() + 1), 1.0D, this.height, 0.0D);
/*  74 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.tabBorder[0], this.parent.workspace.currentTheme.tabBorder[1], this.parent.workspace.currentTheme.tabBorder[2], 255, (getPosX() + 2), (getPosY() + 1 + this.height - 1), this.width, 1.0D, 0.0D);
/*  75 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.tabBorder[0], this.parent.workspace.currentTheme.tabBorder[1], this.parent.workspace.currentTheme.tabBorder[2], 255, (getPosX() + this.width + 1), (getPosY() + 1), 1.0D, this.height, 0.0D);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void resized() {
/*  83 */     if (this.parent instanceof WindowTabs) {
/*     */       
/*  85 */       WindowTabs tab = (WindowTabs)this.parent;
/*  86 */       int space = tab.getWidth() - 3 * 2 - tab.workspace.getFontRenderer().func_78256_a("  _");
/*  87 */       int totalSpace = 0;
/*  88 */       for (ElementWindow tab1 : tab.tabs)
/*     */       {
/*  90 */         totalSpace += tab.workspace.getFontRenderer().func_78256_a(I18n.func_74838_a(tab1.mountedWindow.titleLocale) + " ");
/*     */       }
/*  92 */       if (totalSpace > space) {
/*     */         
/*  94 */         this.posX = 3 + this.id * space / tab.tabs.size();
/*  95 */         this.posY = 0;
/*  96 */         this.width = space / tab.tabs.size();
/*  97 */         this.height = 12;
/*     */       }
/*     */       else {
/*     */         
/* 101 */         this.posX = 3;
/* 102 */         for (int i = 0; i < this.id; i++)
/*     */         {
/* 104 */           this.posX += tab.workspace.getFontRenderer().func_78256_a(I18n.func_74838_a(((ElementWindow)tab.tabs.get(i)).mountedWindow.titleLocale) + " ");
/*     */         }
/* 106 */         this.posY = 0;
/* 107 */         this.width = tab.workspace.getFontRenderer().func_78256_a(I18n.func_74838_a(this.mountedWindow.titleLocale) + " ");
/* 108 */         this.height = 12;
/*     */       } 
/* 110 */       this.mountedWindow.docked = this.parent.docked;
/* 111 */       this.mountedWindow.posX = this.parent.posX;
/* 112 */       this.mountedWindow.posY = this.parent.posY;
/* 113 */       this.mountedWindow.width = this.parent.width;
/* 114 */       this.mountedWindow.height = this.parent.height;
/*     */     } 
/*     */     
/* 117 */     this.mountedWindow.resized();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String tooltip() {
/* 123 */     String titleToRender = I18n.func_74838_a(this.mountedWindow.titleLocale);
/* 124 */     if (this.parent.workspace.getFontRenderer().func_78256_a(titleToRender) > this.width)
/*     */     {
/* 126 */       return this.mountedWindow.titleLocale;
/*     */     }
/* 128 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onClick(int mouseX, int mouseY, int id) {
/* 134 */     if (id == 0)
/*     */     {
/* 136 */       if (this.parent instanceof WindowTabs) {
/*     */         
/* 138 */         ((WindowTabs)this.parent).selectedTab = this.id;
/* 139 */         if (this.parent.minimized)
/*     */         {
/* 141 */           this.parent.toggleMinimize();
/*     */         }
/*     */       } 
/*     */     }
/* 145 */     return true;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementWindow.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */