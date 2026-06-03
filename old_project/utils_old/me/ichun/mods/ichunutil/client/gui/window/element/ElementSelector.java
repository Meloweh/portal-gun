/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import com.google.common.collect.Ordering;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collections;
/*     */ import java.util.Comparator;
/*     */ import java.util.Map;
/*     */ import java.util.TreeMap;
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ public class ElementSelector
/*     */   extends Element {
/*     */   public String tooltip;
/*  17 */   public TreeMap<String, Object> choices = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*     */   
/*     */   public String selected;
/*     */ 
/*     */   
/*     */   public ElementSelector(Window window, int x, int y, int w, int h, int ID, String tip, String selected) {
/*  23 */     super(window, x, y, w, h, ID, false);
/*  24 */     this.tooltip = tip;
/*  25 */     this.selected = selected;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  31 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, getPosX(), getPosY(), this.width, this.height, 0.0D);
/*  32 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBackgroundInactive[0], this.parent.workspace.currentTheme.elementInputBackgroundInactive[1], this.parent.workspace.currentTheme.elementInputBackgroundInactive[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*  33 */     boolean hoverLeft = (mouseX >= this.posX && mouseX <= this.posX + this.height && mouseY >= this.posY && mouseY <= this.posY + this.height);
/*  34 */     if (hoverLeft) {
/*     */       
/*  36 */       if (Mouse.isButtonDown(0))
/*     */       {
/*  38 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownClick[0], this.parent.workspace.currentTheme.elementInputUpDownClick[1], this.parent.workspace.currentTheme.elementInputUpDownClick[2], 255, getPosX(), getPosY(), this.height, this.height, 0.0D);
/*     */       }
/*     */       else
/*     */       {
/*  42 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownHover[0], this.parent.workspace.currentTheme.elementInputUpDownHover[1], this.parent.workspace.currentTheme.elementInputUpDownHover[2], 255, getPosX(), getPosY(), this.height, this.height, 0.0D);
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/*  47 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, getPosX(), getPosY(), this.height, this.height, 0.0D);
/*     */     } 
/*     */     
/*  50 */     this.parent.workspace.getFontRenderer().func_175065_a("◀", (getPosX() + this.height - (this.height + this.parent.workspace.getFontRenderer().func_78256_a("◀")) / 2), (getPosY() + this.height - (this.height + (this.parent.workspace.getFontRenderer()).field_78288_b) / 2), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*     */     
/*  52 */     boolean hoverRight = (mouseX >= this.posX + this.width - this.height && mouseX <= this.posX + this.width && mouseY >= this.posY && mouseY <= this.posY + this.height);
/*  53 */     if (hoverRight) {
/*     */       
/*  55 */       if (Mouse.isButtonDown(0))
/*     */       {
/*  57 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownClick[0], this.parent.workspace.currentTheme.elementInputUpDownClick[1], this.parent.workspace.currentTheme.elementInputUpDownClick[2], 255, (getPosX() + this.width - this.height), getPosY(), this.height, this.height, 0.0D);
/*     */       }
/*     */       else
/*     */       {
/*  61 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownHover[0], this.parent.workspace.currentTheme.elementInputUpDownHover[1], this.parent.workspace.currentTheme.elementInputUpDownHover[2], 255, (getPosX() + this.width - this.height), getPosY(), this.height, this.height, 0.0D);
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/*  66 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, (getPosX() + this.width - this.height), getPosY(), this.height, this.height, 0.0D);
/*     */     } 
/*     */     
/*  69 */     this.parent.workspace.getFontRenderer().func_175065_a("▶", (getPosX() + this.width - (this.height + this.parent.workspace.getFontRenderer().func_78256_a("▶")) / 2), (getPosY() + this.height - (this.height + (this.parent.workspace.getFontRenderer()).field_78288_b) / 2), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*     */     
/*  71 */     if (!this.choices.containsKey(this.selected))
/*     */     {
/*  73 */       if (this.choices.isEmpty()) {
/*     */         
/*  75 */         this.selected = "";
/*     */       }
/*     */       else {
/*     */         
/*  79 */         this.selected = (String)((Map.Entry)this.choices.entrySet().iterator().next()).getKey();
/*     */       } 
/*     */     }
/*     */     
/*  83 */     this.parent.workspace.getFontRenderer().func_175065_a(this.parent.workspace.reString(this.selected, this.width - this.height - this.height), (getPosX() + this.height + 2), (getPosY() + 2), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onClick(int mouseX, int mouseY, int id) {
/*  89 */     if (id == 0) {
/*     */       
/*  91 */       String before = "";
/*  92 */       String after = "";
/*  93 */       ArrayList<String> names = new ArrayList<>(this.choices.keySet());
/*  94 */       Collections.sort(names);
/*  95 */       for (int i = 0; i < names.size(); i++) {
/*     */         
/*  97 */         if (((String)names.get(i)).equals(this.selected)) {
/*     */           
/*  99 */           int beforeI = i - 1;
/* 100 */           int afterI = i + 1;
/* 101 */           if (i == 0)
/*     */           {
/* 103 */             beforeI = names.size() - 1;
/*     */           }
/* 105 */           if (i == names.size() - 1)
/*     */           {
/* 107 */             afterI = 0;
/*     */           }
/* 109 */           before = names.get(beforeI);
/* 110 */           after = names.get(afterI);
/*     */         } 
/*     */       } 
/* 113 */       if (mouseX >= this.posX && mouseX <= this.posX + this.height && mouseY >= this.posY && mouseY <= this.posY + this.height) {
/*     */         
/* 115 */         this.selected = before;
/*     */       }
/* 117 */       else if (mouseX >= this.posX + this.width - this.height && mouseX <= this.posX + this.width && mouseY >= this.posY && mouseY <= this.posY + this.height) {
/*     */         
/* 119 */         this.selected = after;
/*     */       } 
/*     */     } 
/* 122 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean mouseScroll(int mouseX, int mouseY, int k) {
/* 128 */     String before = "";
/* 129 */     String after = "";
/* 130 */     ArrayList<String> names = new ArrayList<>(this.choices.keySet());
/* 131 */     Collections.sort(names);
/* 132 */     for (int i = 0; i < names.size(); i++) {
/*     */       
/* 134 */       if (((String)names.get(i)).equals(this.selected)) {
/*     */         
/* 136 */         int beforeI = i - 1;
/* 137 */         int afterI = i + 1;
/* 138 */         if (i == 0)
/*     */         {
/* 140 */           beforeI = names.size() - 1;
/*     */         }
/* 142 */         if (i == names.size() - 1)
/*     */         {
/* 144 */           afterI = 0;
/*     */         }
/* 146 */         before = names.get(beforeI);
/* 147 */         after = names.get(afterI);
/*     */       } 
/*     */     } 
/* 150 */     if (k > 0) {
/*     */       
/* 152 */       this.selected = before;
/*     */     }
/*     */     else {
/*     */       
/* 156 */       this.selected = after;
/*     */     } 
/* 158 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String tooltip() {
/* 164 */     return this.tooltip;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementSelector.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */