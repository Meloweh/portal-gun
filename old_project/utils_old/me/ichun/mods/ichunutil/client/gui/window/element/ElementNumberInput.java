/*     */ package me.ichun.mods.ichunutil.client.gui.window.element;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.Locale;
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.client.gui.GuiTextField;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ public class ElementNumberInput
/*     */   extends Element
/*     */   implements ITextInput
/*     */ {
/*  17 */   public ArrayList<GuiTextField> textFields = new ArrayList<>();
/*  18 */   public int selectedTextField = -1;
/*     */   
/*     */   public boolean allowDecimal;
/*     */   
/*     */   public String tooltip;
/*     */   
/*     */   public int spaceL;
/*     */   public int spaceR;
/*     */   public double min;
/*     */   public double max;
/*     */   
/*     */   public ElementNumberInput(Window window, int x, int y, int w, int h, int ID, String tip, int fieldCount, boolean allowDec, double minn, double maxx, double... args) {
/*  30 */     super(window, x, y, w, h, ID, false);
/*     */     
/*  32 */     for (int i = 0; i < fieldCount; i++) {
/*     */       
/*  34 */       GuiTextField textField = new GuiTextField(0, this.parent.workspace.getFontRenderer(), this.parent.posX + this.posX + 2 + this.width / fieldCount * i, this.parent.posY + this.posY + 2, this.width / fieldCount - 18, (this.parent.workspace.getFontRenderer()).field_78288_b);
/*  35 */       textField.func_146203_f(20);
/*  36 */       textField.func_146185_a(false);
/*  37 */       textField.func_146193_g(Theme.getAsHex(this.parent.workspace.currentTheme.font));
/*  38 */       textField.func_146205_d(false);
/*  39 */       if (i < args.length)
/*     */       {
/*  41 */         textField.func_146180_a(allowDec ? Double.toString(args[i]) : Integer.toString((int)args[i]));
/*     */       }
/*     */       
/*  44 */       this.textFields.add(textField);
/*     */     } 
/*  46 */     this.allowDecimal = allowDec;
/*  47 */     this.tooltip = tip;
/*  48 */     this.spaceL = this.posX;
/*  49 */     this.spaceR = this.parent.width - this.posX - this.width;
/*     */     
/*  51 */     this.min = minn;
/*  52 */     this.max = maxx;
/*     */   }
/*     */ 
/*     */   
/*     */   public ElementNumberInput(Window window, int x, int y, int w, int h, int ID, String tip, int fieldCount, boolean allowDec, double minn, double maxx) {
/*  57 */     this(window, x, y, w, h, ID, tip, fieldCount, allowDec, minn, maxx, new double[0]);
/*     */   }
/*     */ 
/*     */   
/*     */   public ElementNumberInput(Window window, int x, int y, int w, int h, int ID, String tip, int fieldCount, boolean allowDec) {
/*  62 */     this(window, x, y, w, h, ID, tip, fieldCount, allowDec, -2.147483648E9D, 2.147483647E9D);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  68 */     if (this.selectedTextField != -1)
/*     */     {
/*  70 */       ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146178_a();
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean mouseScroll(int mouseX, int mouseY, int k) {
/*  77 */     for (int i = 0; i < this.textFields.size(); i++) {
/*     */       
/*  79 */       int x1 = this.posX + this.width / this.textFields.size() * i;
/*  80 */       int x2 = this.posX + this.width / this.textFields.size() * (i + 1);
/*  81 */       int y1 = this.posY;
/*  82 */       int y2 = this.posY + this.height;
/*     */       
/*  84 */       if (mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2) {
/*     */         
/*  86 */         if (this.selectedTextField != -1)
/*     */         {
/*  88 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */         }
/*  90 */         this.selectedTextField = i;
/*  91 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(true);
/*     */         
/*  93 */         changeValue((k > 0));
/*     */         break;
/*     */       } 
/*     */     } 
/*  97 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onClick(int mouseX, int mouseY, int id) {
/* 103 */     if (this.selectedTextField != -1)
/*     */     {
/* 105 */       if (((GuiTextField)this.textFields.get(this.selectedTextField)).func_146206_l())
/*     */       {
/* 107 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146192_a(this.parent.posX + mouseX + 2, this.parent.posY + mouseY + 2, id);
/*     */       }
/*     */     }
/*     */     
/* 111 */     for (int i = 0; i < this.textFields.size(); i++) {
/*     */       
/* 113 */       int x1 = this.posX + this.width / this.textFields.size() * i;
/* 114 */       int x2 = this.posX + this.width / this.textFields.size() * (i + 1) - 11;
/* 115 */       int y1 = this.posY;
/* 116 */       int y2 = this.posY + this.height;
/*     */       
/* 118 */       if (mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2) {
/*     */         
/* 120 */         if (this.selectedTextField != -1)
/*     */         {
/* 122 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */         }
/* 124 */         this.selectedTextField = i;
/* 125 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(true);
/*     */         
/* 127 */         if (id == 1)
/*     */         {
/* 129 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a("");
/*     */         }
/*     */         
/*     */         break;
/*     */       } 
/* 134 */       x1 = this.posX + this.width / this.textFields.size() * (i + 1) - 12;
/* 135 */       x2 = this.posX + this.width / this.textFields.size() * (i + 1);
/*     */       
/* 137 */       if (mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY <= y1 + 6 && id == 0) {
/*     */         
/* 139 */         if (this.selectedTextField != -1)
/*     */         {
/* 141 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */         }
/* 143 */         this.selectedTextField = i;
/* 144 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(true);
/*     */         
/* 146 */         String text = ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b();
/* 147 */         if (!text.isEmpty())
/*     */         {
/* 149 */           if (this.allowDecimal) {
/*     */             
/* 151 */             String val = String.format(Locale.ENGLISH, "%.2f", new Object[] { Double.valueOf(Double.parseDouble(text) + (GuiScreen.func_146272_n() ? 1.0D : (GuiScreen.func_146271_m() ? 0.01D : 0.1D))) });
/* 152 */             if (val.contains(".") && val.length() > val.indexOf(".") + 4)
/*     */             {
/* 154 */               val = val.substring(0, val.indexOf(".") + 4);
/*     */             }
/* 156 */             ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(val);
/*     */             
/* 158 */             if (Double.parseDouble(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) < this.min)
/*     */             {
/* 160 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Double.toString(this.min));
/*     */             }
/* 162 */             if (Double.parseDouble(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) > this.max)
/*     */             {
/* 164 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Double.toString(this.max));
/*     */             }
/*     */           }
/*     */           else {
/*     */             
/* 169 */             ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString(Integer.parseInt(text) + 1));
/* 170 */             if (Integer.parseInt(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) < this.min)
/*     */             {
/* 172 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString((int)this.min));
/*     */             }
/* 174 */             if (Integer.parseInt(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) > this.max)
/*     */             {
/* 176 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString((int)this.max));
/*     */             }
/*     */           } 
/*     */         }
/* 180 */         this.parent.elementTriggered(this);
/*     */         break;
/*     */       } 
/* 183 */       if (mouseX >= x1 && mouseX < x2 && mouseY >= y1 + 7 && mouseY <= y1 + 12 && id == 0) {
/*     */         
/* 185 */         if (this.selectedTextField != -1)
/*     */         {
/* 187 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */         }
/* 189 */         this.selectedTextField = i;
/* 190 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(true);
/*     */         
/* 192 */         String text = ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b();
/* 193 */         if (!text.isEmpty())
/*     */         {
/* 195 */           if (this.allowDecimal) {
/*     */             
/* 197 */             String val = String.format(Locale.ENGLISH, "%.2f", new Object[] { Double.valueOf(Double.parseDouble(text) - (GuiScreen.func_146272_n() ? 1.0D : (GuiScreen.func_146271_m() ? 0.01D : 0.1D))) });
/* 198 */             if (val.contains(".") && val.length() > val.indexOf(".") + 4)
/*     */             {
/* 200 */               val = val.substring(0, val.indexOf(".") + 4);
/*     */             }
/* 202 */             ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(val);
/*     */             
/* 204 */             if (Double.parseDouble(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) < this.min)
/*     */             {
/* 206 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Double.toString(this.min));
/*     */             }
/* 208 */             if (Double.parseDouble(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) > this.max)
/*     */             {
/* 210 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Double.toString(this.max));
/*     */             }
/*     */           }
/*     */           else {
/*     */             
/* 215 */             ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString(Integer.parseInt(text) - 1));
/* 216 */             if (Integer.parseInt(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) < this.min)
/*     */             {
/* 218 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString((int)this.min));
/*     */             }
/* 220 */             if (Integer.parseInt(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) > this.max)
/*     */             {
/* 222 */               ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString((int)this.max));
/*     */             }
/*     */           } 
/*     */         }
/* 226 */         for (GuiTextField text1 : this.textFields) {
/*     */           
/* 228 */           if (text1.func_146179_b().isEmpty() || text1.func_146179_b().equals("-"))
/*     */           {
/* 230 */             text1.func_146180_a("0");
/*     */           }
/*     */         } 
/* 233 */         this.parent.elementTriggered(this);
/*     */         break;
/*     */       } 
/*     */     } 
/* 237 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/* 243 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, getPosX(), getPosY(), (this.width - 2), this.height, 0.0D);
/* 244 */     RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBackgroundInactive[0], this.parent.workspace.currentTheme.elementInputBackgroundInactive[1], this.parent.workspace.currentTheme.elementInputBackgroundInactive[2], 255, (getPosX() + 1), (getPosY() + 1), (this.width - 2 - 2), (this.height - 2), 0.0D);
/*     */     
/* 246 */     for (int i = 0; i < this.textFields.size(); i++) {
/*     */       
/* 248 */       int x1 = this.posX + this.width / this.textFields.size() * i;
/* 249 */       int x2 = this.posX + this.width / this.textFields.size() * (i + 1) - 11;
/* 250 */       int y1 = this.posY;
/* 251 */       int y2 = this.posY + this.height;
/*     */       
/* 253 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, (getPosX() + this.width / this.textFields.size() * i), (getPosY() + 1), 1.0D, (this.height - 2), 0.0D);
/*     */       
/* 255 */       if (mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2)
/*     */       {
/* 257 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBackgroundHover[0], this.parent.workspace.currentTheme.elementInputBackgroundHover[1], this.parent.workspace.currentTheme.elementInputBackgroundHover[2], 255, (getPosX() + this.width / this.textFields.size() * i + 1), (getPosY() + 1), (x2 - x1 - 2), (this.height - 2), 0.0D);
/*     */       }
/*     */       
/* 260 */       if (((GuiTextField)this.textFields.get(i)).func_146176_q())
/*     */       {
/* 262 */         ((GuiTextField)this.textFields.get(i)).func_146194_f();
/*     */       }
/*     */       
/* 265 */       x1 = this.posX + this.width / this.textFields.size() * (i + 1) - 12;
/* 266 */       x2 = this.posX + this.width / this.textFields.size() * (i + 1);
/*     */       
/* 268 */       if (mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY <= y1 + 6) {
/*     */         
/* 270 */         if (Mouse.isButtonDown(0))
/*     */         {
/* 272 */           RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownClick[0], this.parent.workspace.currentTheme.elementInputUpDownClick[1], this.parent.workspace.currentTheme.elementInputUpDownClick[2], 255, (getPosX() + this.width / this.textFields.size() * (i + 1) - 12), getPosY(), 12.0D, 6.0D, 0.0D);
/*     */         }
/*     */         else
/*     */         {
/* 276 */           RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownHover[0], this.parent.workspace.currentTheme.elementInputUpDownHover[1], this.parent.workspace.currentTheme.elementInputUpDownHover[2], 255, (getPosX() + this.width / this.textFields.size() * (i + 1) - 12), getPosY(), 12.0D, 6.0D, 0.0D);
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 281 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, (getPosX() + this.width / this.textFields.size() * (i + 1) - 12), getPosY(), 12.0D, 6.0D, 0.0D);
/*     */       } 
/*     */       
/* 284 */       if (mouseX >= x1 && mouseX < x2 && mouseY >= y1 + 7 && mouseY <= y1 + 12) {
/*     */         
/* 286 */         if (Mouse.isButtonDown(0))
/*     */         {
/* 288 */           RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownClick[0], this.parent.workspace.currentTheme.elementInputUpDownClick[1], this.parent.workspace.currentTheme.elementInputUpDownClick[2], 255, (getPosX() + this.width / this.textFields.size() * (i + 1) - 12), (getPosY() + 6), 12.0D, 6.0D, 0.0D);
/*     */         }
/*     */         else
/*     */         {
/* 292 */           RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputUpDownHover[0], this.parent.workspace.currentTheme.elementInputUpDownHover[1], this.parent.workspace.currentTheme.elementInputUpDownHover[2], 255, (getPosX() + this.width / this.textFields.size() * (i + 1) - 12), (getPosY() + 6), 12.0D, 6.0D, 0.0D);
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 297 */         RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementInputBorder[0], this.parent.workspace.currentTheme.elementInputBorder[1], this.parent.workspace.currentTheme.elementInputBorder[2], 255, (getPosX() + this.width / this.textFields.size() * (i + 1) - 12), (getPosY() + 6), 12.0D, 6.0D, 0.0D);
/*     */       } 
/*     */       
/* 300 */       GlStateManager.func_179094_E();
/* 301 */       float scale = 1.0F;
/* 302 */       GlStateManager.func_179152_a(scale, scale, scale);
/* 303 */       this.parent.workspace.getFontRenderer().func_175065_a("▲", (int)((getPosX() + this.width / this.textFields.size() * (i + 1) - 8) / scale), (int)((getPosY() - 1) / scale), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/* 304 */       this.parent.workspace.getFontRenderer().func_175065_a("▼", (int)((getPosX() + this.width / this.textFields.size() * (i + 1) - 8) / scale), (int)((getPosY() + 5) / scale), Theme.getAsHex(this.parent.workspace.currentTheme.font), false);
/* 305 */       GlStateManager.func_179121_F();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void keyInput(char c, int key) {
/* 312 */     if (key == 15) {
/*     */       
/* 314 */       tabHit();
/*     */       return;
/*     */     } 
/* 317 */     if (this.selectedTextField != -1) {
/*     */       
/* 319 */       if (32 == key) {
/*     */         return;
/*     */       }
/*     */       
/* 323 */       if (key == 28) {
/*     */         
/* 325 */         for (GuiTextField text : this.textFields) {
/*     */           
/* 327 */           if (text.func_146179_b().isEmpty() || text.func_146179_b().equals("-"))
/*     */           {
/* 329 */             text.func_146180_a("0");
/*     */           }
/*     */         } 
/* 332 */         this.parent.elementTriggered(this);
/*     */       }
/* 334 */       else if (key == 200 || key == 208) {
/*     */         
/* 336 */         changeValue((key == 200));
/*     */       } 
/* 338 */       String oldText = ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b();
/* 339 */       ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146201_a(c, key);
/* 340 */       if (!((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b().isEmpty() && (((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b().startsWith("-") & ((((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b().length() == 1) ? 1 : 0)) == 0) {
/*     */         
/*     */         try {
/*     */           
/* 344 */           if (this.allowDecimal)
/*     */           {
/* 346 */             Double.parseDouble(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b());
/*     */           }
/*     */           else
/*     */           {
/* 350 */             Integer.parseInt(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b());
/*     */           }
/*     */         
/* 353 */         } catch (NumberFormatException e) {
/*     */           
/* 355 */           int pos = ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146198_h();
/* 356 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(oldText);
/* 357 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146190_e(pos - 1);
/*     */           return;
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void changeValue(boolean increment) {
/* 366 */     String text = ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b();
/* 367 */     if (!text.isEmpty()) {
/*     */       
/* 369 */       if (this.allowDecimal)
/*     */       {
/* 371 */         String val = String.format(Locale.ENGLISH, "%.2f", new Object[] { Double.valueOf(Double.parseDouble(text) + (increment ? (GuiScreen.func_146272_n() ? 1.0D : (GuiScreen.func_146271_m() ? 0.01D : 0.1D)) : -(GuiScreen.func_146272_n() ? 1.0D : (GuiScreen.func_146271_m() ? 0.01D : 0.1D)))) });
/* 372 */         if (val.contains(".") && val.length() > val.indexOf(".") + 4)
/*     */         {
/* 374 */           val = val.substring(0, val.indexOf(".") + 4);
/*     */         }
/* 376 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(val);
/*     */         
/* 378 */         if (Double.parseDouble(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) < this.min)
/*     */         {
/* 380 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Double.toString(this.min));
/*     */         }
/* 382 */         if (Double.parseDouble(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) > this.max)
/*     */         {
/* 384 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Double.toString(this.max));
/*     */         }
/*     */       }
/*     */       else
/*     */       {
/* 389 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString(Integer.parseInt(text) + (increment ? 1 : -1)));
/* 390 */         if (Integer.parseInt(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) < this.min)
/*     */         {
/* 392 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString((int)this.min));
/*     */         }
/* 394 */         if (Integer.parseInt(((GuiTextField)this.textFields.get(this.selectedTextField)).func_146179_b()) > this.max)
/*     */         {
/* 396 */           ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a(Integer.toString((int)this.max));
/*     */         }
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 402 */       ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146180_a("0");
/*     */     } 
/* 404 */     this.parent.elementTriggered(this);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void selected() {}
/*     */ 
/*     */ 
/*     */   
/*     */   public void deselected() {
/* 415 */     if (this.selectedTextField != -1)
/*     */     {
/* 417 */       ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */     }
/* 419 */     this.selectedTextField = -1;
/*     */     
/* 421 */     for (int i = 0; i < this.textFields.size(); i++) {
/*     */       
/* 423 */       if (((GuiTextField)this.textFields.get(i)).func_146179_b().isEmpty() || ((GuiTextField)this.textFields.get(i)).func_146179_b().equals("-"))
/*     */       {
/* 425 */         ((GuiTextField)this.textFields.get(i)).func_146180_a("0");
/*     */       }
/*     */     } 
/*     */     
/* 429 */     resized();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void resized() {
/* 435 */     this.width = this.parent.width - this.spaceL - this.spaceR;
/* 436 */     for (int i = 0; i < this.textFields.size(); i++) {
/*     */       
/* 438 */       ((GuiTextField)this.textFields.get(i)).field_146209_f = this.parent.posX + this.posX + 2 + this.width / this.textFields.size() * i;
/* 439 */       ((GuiTextField)this.textFields.get(i)).field_146210_g = this.parent.posY + this.posY + 2;
/* 440 */       ((GuiTextField)this.textFields.get(i)).field_146218_h = this.width / this.textFields.size() - 18;
/* 441 */       ((GuiTextField)this.textFields.get(i)).func_146196_d();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String tooltip() {
/* 448 */     return this.tooltip;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void tabHit() {
/* 454 */     if (this.selectedTextField < this.textFields.size() - 1) {
/*     */       
/* 456 */       if (this.selectedTextField != -1)
/*     */       {
/* 458 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */       }
/* 460 */       this.selectedTextField++;
/* 461 */       ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(true);
/*     */     }
/*     */     else {
/*     */       
/* 465 */       if (this.selectedTextField != -1)
/*     */       {
/* 467 */         ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */       }
/* 469 */       this.selectedTextField = -1;
/* 470 */       boolean found = false;
/* 471 */       boolean foundSelf = false; int i;
/* 472 */       for (i = 0; i < this.parent.elements.size(); i++) {
/*     */         
/* 474 */         Element e = this.parent.elements.get(i);
/* 475 */         if (e == this) {
/*     */           
/* 477 */           foundSelf = true;
/*     */         
/*     */         }
/* 480 */         else if (e instanceof ITextInput && foundSelf) {
/*     */           
/* 482 */           found = true;
/* 483 */           ((ITextInput)e).cycledTo();
/*     */           break;
/*     */         } 
/*     */       } 
/* 487 */       if (!found)
/*     */       {
/* 489 */         for (i = 0; i < this.parent.elements.size(); i++) {
/*     */           
/* 491 */           Element e = this.parent.elements.get(i);
/* 492 */           if (e instanceof ITextInput) {
/*     */             
/* 494 */             ((ITextInput)e).cycledTo();
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void cycledTo() {
/* 505 */     this.parent.workspace.elementSelected = this;
/* 506 */     if (this.selectedTextField != -1)
/*     */     {
/* 508 */       ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(false);
/*     */     }
/* 510 */     this.selectedTextField = 0;
/* 511 */     ((GuiTextField)this.textFields.get(this.selectedTextField)).func_146195_b(true);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/window/element/ElementNumberInput.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */