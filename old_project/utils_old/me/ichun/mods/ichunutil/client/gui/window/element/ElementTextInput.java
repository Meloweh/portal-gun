/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.client.gui.GuiTextField;
/*     */ 
/*     */ public class ElementTextInput
/*     */   extends Element
/*     */   implements ITextInput
/*     */ {
/*     */   public GuiTextField textField;
/*     */   public String tooltip;
/*     */   public int spacing;
/*     */   
/*     */   public ElementTextInput(Window window, int x, int y, int w, int h, int ID, String tip, int maxLength, String currentText) {
/*  17 */     super(window, x, y, w, 12, ID, false);
/*  18 */     this.textField = new GuiTextField(0, this.parent.workspace.getFontRenderer(), this.parent.posX + this.posX + 2, this.parent.posY + this.posY + 2, this.width - 9, (this.parent.workspace.getFontRenderer()).field_78288_b);
/*  19 */     this.textField.func_146203_f(maxLength);
/*  20 */     this.textField.func_146185_a(false);
/*  21 */     this.textField.func_146193_g(Theme.getAsHex(this.parent.workspace.currentTheme.font));
/*  22 */     this.textField.func_146205_d(false);
/*  23 */     this.textField.func_146180_a(currentText);
/*  24 */     this.tooltip = tip;
/*  25 */     this.spacing = this.parent.width - this.width - x;
/*     */   }
/*     */ 
/*     */   
/*     */   public ElementTextInput(Window window, int x, int y, int w, int h, int ID, String tip, int maxLength) {
/*  30 */     this(window, x, y, w, h, ID, tip, maxLength, "");
/*     */   }
/*     */ 
/*     */   
/*     */   public ElementTextInput(Window window, int x, int y, int w, int h, int ID, String tip) {
/*  35 */     this(window, x, y, w, h, ID, tip, 80, "");
/*     */   }
/*     */ 
/*     */   
/*     */   public ElementTextInput(Window window, int x, int y, int w, int h, int ID, String tip, String currentText) {
/*  40 */     this(window, x, y, w, h, ID, tip, 80, currentText);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  46 */     this.textField.func_146178_a();
/*  47 */     this.textField.func_146193_g(Theme.getAsHex(this.parent.workspace.currentTheme.font));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onClick(int mouseX, int mouseY, int id) {
/*  53 */     if (id == 1)
/*     */     {
/*  55 */       this.textField.func_146180_a("");
/*     */     }
/*  57 */     if (this.textField.func_146206_l())
/*     */     {
/*  59 */       this.textField.func_146192_a(this.parent.posX + mouseX + 2, this.parent.posY + mouseY + 2, id);
/*     */     }
/*  61 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  67 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, getPosX(), getPosY(), this.width, this.height, 0.0D);
/*  68 */     if (hover) {
/*     */       
/*  70 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBackgroundHover[0], this.parent.workspace.currentTheme.elementInputBackgroundHover[1], this.parent.workspace.currentTheme.elementInputBackgroundHover[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */     }
/*     */     else {
/*     */       
/*  74 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBackgroundInactive[0], this.parent.workspace.currentTheme.elementInputBackgroundInactive[1], this.parent.workspace.currentTheme.elementInputBackgroundInactive[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2), (this.height - 2), 0.0D);
/*     */     } 
/*     */     
/*  77 */     if (this.textField.func_146176_q())
/*     */     {
/*  79 */       this.textField.func_146194_f();
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void keyInput(char c, int key) {
/*  86 */     if (key == 15) {
/*     */       
/*  88 */       tabHit();
/*     */       return;
/*     */     } 
/*  91 */     if (key == 28)
/*     */     {
/*  93 */       this.parent.elementTriggered(this);
/*     */     }
/*  95 */     String prevText = this.textField.func_146179_b();
/*  96 */     this.textField.func_146201_a(c, key);
/*  97 */     checkAndCorrectText(prevText);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void checkAndCorrectText(String oldText) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public void selected() {
/* 107 */     this.textField.func_146195_b(true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void deselected() {
/* 113 */     this.textField.func_146195_b(false);
/* 114 */     resized();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void resized() {
/* 120 */     this.textField.field_146209_f = this.parent.posX + this.posX + 2;
/* 121 */     this.textField.field_146210_g = this.parent.posY + this.posY + 2;
/* 122 */     this.textField.field_146218_h = this.width - 9;
/* 123 */     this.textField.func_146196_d();
/* 124 */     this.width = this.parent.width - this.posX - this.spacing;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String tooltip() {
/* 130 */     return this.tooltip;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void tabHit() {
/* 136 */     deselected();
/* 137 */     boolean found = false;
/* 138 */     boolean foundSelf = false; int i;
/* 139 */     for (i = 0; i < this.parent.elements.size(); i++) {
/*     */       
/* 141 */       Element e = this.parent.elements.get(i);
/* 142 */       if (e == this) {
/*     */         
/* 144 */         foundSelf = true;
/*     */       
/*     */       }
/* 147 */       else if (e instanceof ITextInput && foundSelf) {
/*     */         
/* 149 */         found = true;
/* 150 */         ((ITextInput)e).cycledTo();
/*     */         break;
/*     */       } 
/*     */     } 
/* 154 */     if (!found)
/*     */     {
/* 156 */       for (i = 0; i < this.parent.elements.size(); i++) {
/*     */         
/* 158 */         Element e = this.parent.elements.get(i);
/* 159 */         if (e instanceof ITextInput) {
/*     */           
/* 161 */           ((ITextInput)e).cycledTo();
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void cycledTo() {
/* 171 */     this.parent.workspace.elementSelected = this;
/* 172 */     selected();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementTextInput.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */