/*     */ package me.ichun.mods.ichunutil.client.gui.window;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementWindow;
/*     */ 
/*     */ public class WindowTabs
/*     */   extends Window
/*     */ {
/*  10 */   public ArrayList<ElementWindow> tabs = new ArrayList<>();
/*     */   
/*     */   public int selectedTab;
/*     */   
/*     */   public WindowTabs(IWorkspace parent, Window original) {
/*  15 */     super(parent, original.posX, original.posY, original.width, original.height, original.minWidth, original.minHeight, "", true);
/*  16 */     this.docked = original.docked;
/*  17 */     for (int i = 0; i < this.elements.size(); i++) {
/*     */       
/*  19 */       if (this.elements.get(i) instanceof me.ichun.mods.ichunutil.client.gui.window.element.ElementTitle)
/*     */       {
/*  21 */         this.elements.remove(i);
/*     */       }
/*     */     } 
/*  24 */     addWindow(original, false);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int onClick(int mouseX, int mouseY, int id) {
/*  30 */     ((ElementWindow)this.tabs.get(this.selectedTab)).mountedWindow.onClick(mouseX, mouseY, id);
/*  31 */     return super.onClick(mouseX, mouseY, id);
/*     */   }
/*     */ 
/*     */   
/*     */   public void addWindow(Window window, boolean select) {
/*  36 */     if (window instanceof WindowTabs) {
/*     */       
/*  38 */       WindowTabs windowTabs = (WindowTabs)window;
/*  39 */       for (int i = 0; i < windowTabs.tabs.size(); i++)
/*     */       {
/*  41 */         addWindow(((ElementWindow)windowTabs.tabs.get(i)).mountedWindow, (i == windowTabs.selectedTab && select));
/*     */       }
/*     */     }
/*     */     else {
/*     */       
/*  46 */       this.tabs.add(new ElementWindow(this, 0, 0, 10, 10, this.tabs.size(), window));
/*  47 */       this.elements.add((Element)this.tabs.get(this.tabs.size() - 1));
/*  48 */       if (select)
/*     */       {
/*  50 */         this.selectedTab = this.tabs.size() - 1;
/*     */       }
/*  52 */       window.docked = this.docked;
/*     */       
/*  54 */       if (window.minWidth > this.minWidth) {
/*     */         
/*  56 */         this.minWidth = window.minWidth;
/*  57 */         if (this.width < this.minWidth)
/*     */         {
/*  59 */           this.oriWidth = this.width = this.minWidth;
/*     */         }
/*     */       } 
/*  62 */       if (window.minHeight > this.minHeight) {
/*     */         
/*  64 */         this.minHeight = window.minHeight;
/*  65 */         if (this.height < this.minHeight)
/*     */         {
/*  67 */           this.oriHeight = this.height = this.minHeight;
/*     */         }
/*     */       } 
/*  70 */       window.width = this.width;
/*  71 */       window.height = this.height;
/*     */     } 
/*  73 */     resized();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static Window detach(ElementWindow element) {
/*  79 */     WindowTabs tab = (WindowTabs)element.parent;
/*  80 */     tab.tabs.remove(element);
/*  81 */     tab.elements.remove(element);
/*  82 */     if (tab.tabs.size() <= 1) {
/*     */       
/*  84 */       if (tab.docked >= 0) {
/*     */         
/*  86 */         for (int i = ((ArrayList)element.parent.workspace.levels.get(tab.docked)).size() - 1; i >= 0; i--) {
/*     */           
/*  88 */           Window w = ((ArrayList<Window>)element.parent.workspace.levels.get(tab.docked)).get(i);
/*  89 */           if (w == tab) {
/*     */             
/*  91 */             ((ArrayList)element.parent.workspace.levels.get(tab.docked)).remove(i);
/*  92 */             if (tab.tabs.size() == 1)
/*     */             {
/*  94 */               ((ArrayList<Window>)element.parent.workspace.levels.get(tab.docked)).add(i, ((ElementWindow)tab.tabs.get(0)).mountedWindow);
/*     */             }
/*     */ 
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       } else {
/* 102 */         element.parent.workspace.removeWindow(tab);
/* 103 */         if (tab.tabs.size() == 1)
/*     */         {
/* 105 */           Window window = ((ElementWindow)tab.tabs.get(0)).mountedWindow;
/* 106 */           element.parent.workspace.addWindowOnTop(window);
/* 107 */           window.resized();
/*     */         }
/*     */       
/*     */       } 
/*     */     } else {
/*     */       
/* 113 */       for (int i = 0; i < tab.tabs.size(); i++)
/*     */       {
/* 115 */         ((ElementWindow)tab.tabs.get(i)).id = i;
/*     */       }
/*     */       
/* 118 */       while (tab.selectedTab >= tab.tabs.size() && tab.selectedTab > 0)
/*     */       {
/* 120 */         tab.selectedTab--;
/*     */       }
/* 122 */       tab.resized();
/*     */     } 
/*     */     
/* 125 */     element.parent.workspace.addWindowOnTop(element.mountedWindow);
/* 126 */     return element.mountedWindow;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean allowMultipleInstances() {
/* 131 */     return true;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/WindowTabs.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */