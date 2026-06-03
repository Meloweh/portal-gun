/*     */ package me.ichun.mods.ichunutil.client.gui.config.window.element;
/*     */ 
/*     */ import java.lang.reflect.Field;
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowSetIntArray;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowSetKeyBind;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowSetNestedIntArray;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowSetStringArray;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementButton;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementNumberInput;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementTextInput;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementToggle;
/*     */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntBool;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntMinMax;
/*     */ import me.ichun.mods.ichunutil.common.core.config.types.Colour;
/*     */ import me.ichun.mods.ichunutil.common.core.config.types.NestedIntArray;
/*     */ import net.minecraft.client.gui.GuiTextField;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.settings.GameSettings;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ public class ElementPropSetter extends Element {
/*     */   public int spacerL;
/*     */   public int spacerR;
/*  35 */   public double sliderProg = 0.0D;
/*     */   public int spacerU;
/*  37 */   public ArrayList<Tree> trees = new ArrayList<>();
/*     */   
/*     */   public int spacerD;
/*     */   
/*     */   public Tree treeClicked;
/*     */   
/*     */   public int clickTimeout;
/*     */   
/*     */   public int saveTimeout;
/*     */   
/*     */   public boolean lmbDown;
/*     */   public boolean rmbDown;
/*     */   public int space;
/*     */   public int mX;
/*     */   public int mY;
/*     */   public String selectedIdentifier;
/*     */   
/*     */   public ElementPropSetter(Window window, int x, int y, int w, int h, int ID) {
/*  55 */     super(window, x, y, w, h, ID, false);
/*  56 */     this.spacerL = x;
/*  57 */     this.spacerR = this.parent.width - x - this.width;
/*  58 */     this.spacerU = y;
/*  59 */     this.spacerD = this.parent.height - y - this.height;
/*  60 */     this.selectedIdentifier = "";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  66 */     if (this.clickTimeout > 0)
/*     */     {
/*  68 */       this.clickTimeout--;
/*     */     }
/*  70 */     if (this.saveTimeout > 0) {
/*     */       
/*  72 */       this.saveTimeout--;
/*  73 */       if (this.saveTimeout == 0)
/*     */       {
/*  75 */         save();
/*     */       }
/*     */     } 
/*  78 */     for (Tree tree : this.trees) {
/*     */       
/*  80 */       if (tree.element != null)
/*     */       {
/*  82 */         tree.element.update();
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY, boolean hover) {
/*  90 */     this.mX = mouseX;
/*  91 */     this.mY = mouseY;
/*  92 */     int x1 = getPosX();
/*  93 */     int x2 = getPosX() + this.width;
/*  94 */     int y1 = getPosY();
/*  95 */     int y2 = getPosY() + this.height;
/*     */     
/*  97 */     int longestName = 0;
/*  98 */     int treeHeight1 = 0;
/*  99 */     for (int i = 0; i < this.trees.size(); i++) {
/*     */       
/* 101 */       Tree tree = this.trees.get(i);
/* 102 */       treeHeight1 += tree.getHeight();
/* 103 */       if (this.parent.workspace.getFontRenderer().func_78256_a(tree.propInfo.name) > longestName)
/*     */       {
/* 105 */         longestName = this.parent.workspace.getFontRenderer().func_78256_a(tree.propInfo.name);
/*     */       }
/*     */     } 
/* 108 */     this.space = Math.min(200, Math.max(this.width - 40 - longestName, 50));
/*     */     
/* 110 */     RendererHelper.endGlScissor();
/*     */     
/* 112 */     RendererHelper.startGlScissor(getPosX(), getPosY() - 1, this.width + 2, this.height + 3);
/*     */     
/* 114 */     if (treeHeight1 > this.height) {
/*     */       
/* 116 */       x2 -= 10;
/*     */       
/* 118 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeScrollBarBorder[0], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[1], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[2], 255, (x2 + 5), (getPosY() + this.height / 40), 2.0D, (this.height - this.height / 40 * 2), 0.0D);
/*     */       
/* 120 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeScrollBarBorder[0], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[1], this.parent.workspace.currentTheme.elementTreeScrollBarBorder[2], 255, (x2 + 1), (getPosY() - 1) + (this.height - this.height / 11) * this.sliderProg, 10.0D, (this.height / 10), 0.0D);
/* 121 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeScrollBar[0], this.parent.workspace.currentTheme.elementTreeScrollBar[1], this.parent.workspace.currentTheme.elementTreeScrollBar[2], 255, (x2 + 2), getPosY() + (this.height - this.height / 11) * this.sliderProg, 8.0D, (this.height / 10 - 2), 0.0D);
/*     */       
/* 123 */       int sbx1 = x2 + 1 - this.parent.posX;
/* 124 */       int sbx2 = sbx1 + 10;
/* 125 */       int sby1 = getPosY() - 1 - this.parent.posY;
/* 126 */       int sby2 = getPosY() + this.height - this.parent.posY;
/*     */       
/* 128 */       if (Mouse.isButtonDown(0) && mouseX >= sbx1 && mouseX <= sbx2 && mouseY >= sby1 && mouseY <= sby2) {
/*     */         
/* 130 */         sby1 += 10;
/* 131 */         sby2 -= 10;
/* 132 */         this.sliderProg = 1.0D - MathHelper.func_151237_a((sby2 - mouseY) / (sby2 - sby1), 0.0D, 1.0D);
/*     */       } 
/*     */     } 
/*     */     
/* 136 */     RendererHelper.startGlScissor(getPosX(), getPosY(), this.width + 2, this.height + 2);
/*     */     
/* 138 */     GlStateManager.func_179094_E();
/* 139 */     GlStateManager.func_179137_b(0.0D, -((treeHeight1 - this.height) * this.sliderProg), 0.0D);
/* 140 */     int treeHeight = 0;
/* 141 */     for (int j = 0; j < this.trees.size(); j++) {
/*     */       
/* 143 */       Tree tree = this.trees.get(j);
/*     */       
/* 145 */       tree.draw(mouseX, mouseY, hover, x2 - x1, treeHeight, (treeHeight1 > this.height), treeHeight1, (Mouse.isButtonDown(0) && !this.lmbDown), (Mouse.isButtonDown(1) && !this.rmbDown));
/*     */       
/* 147 */       treeHeight += tree.getHeight();
/*     */     } 
/* 149 */     GlStateManager.func_179121_F();
/*     */     
/* 151 */     RendererHelper.endGlScissor();
/*     */     
/* 153 */     if (this.parent.isTab) {
/*     */       
/* 155 */       RendererHelper.startGlScissor(this.parent.posX + 1, this.parent.posY + 1 + 12, this.parent.getWidth() - 2, this.parent.getHeight() - 2 - 12);
/*     */     }
/*     */     else {
/*     */       
/* 159 */       RendererHelper.startGlScissor(this.parent.posX + 1, this.parent.posY + 1, this.parent.getWidth() - 2, this.parent.getHeight() - 2);
/*     */     } 
/*     */     
/* 162 */     if (this.parent.docked < 0) {
/*     */       
/* 164 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, (x1 - 1), (y1 - 1), (x2 - x1 + 1), 1.0D, 0.0D);
/* 165 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, (x1 - 1), (y1 - 1), 1.0D, (this.height + 2), 0.0D);
/* 166 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, (x1 - 1), (y2 + 1), (x2 - x1 + 2), 1.0D, 0.0D);
/* 167 */       RendererHelper.drawColourOnScreen(this.parent.workspace.currentTheme.elementTreeBorder[0], this.parent.workspace.currentTheme.elementTreeBorder[1], this.parent.workspace.currentTheme.elementTreeBorder[2], 255, x2, (y1 - 1), 1.0D, (this.height + 2), 0.0D);
/*     */     } 
/*     */     
/* 170 */     this.lmbDown = Mouse.isButtonDown(0);
/* 171 */     this.rmbDown = Mouse.isButtonDown(1);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void resized() {
/* 177 */     this.posX = this.spacerL;
/* 178 */     this.width = this.parent.width - this.posX - this.spacerR;
/* 179 */     this.posY = this.spacerU;
/* 180 */     this.height = this.parent.height - this.posY - this.spacerD;
/* 181 */     this.sliderProg = 0.0D;
/* 182 */     for (Tree tree : this.trees)
/*     */     {
/* 184 */       tree.resized();
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean mouseScroll(int mouseX, int mouseY, int k) {
/* 191 */     int treeHeight = 0;
/* 192 */     int treeHeight1 = 0;
/* 193 */     for (int i = 0; i < this.trees.size(); i++) {
/*     */       
/* 195 */       Tree tree = this.trees.get(i);
/* 196 */       treeHeight1 += tree.getHeight();
/*     */     } 
/* 198 */     int scrollHeight = 0;
/* 199 */     if (treeHeight1 > this.height)
/*     */     {
/* 201 */       scrollHeight = (int)((this.height - treeHeight1) * this.sliderProg);
/*     */     }
/*     */     
/* 204 */     boolean reacted = false;
/* 205 */     for (int j = 0; j < this.trees.size(); j++) {
/*     */       
/* 207 */       Tree tree = this.trees.get(j);
/*     */       
/* 209 */       if (this.mX >= this.posX && this.mX < this.posX + this.width + ((treeHeight1 > this.height) ? 10 : 0) && this.mY >= this.posY + treeHeight + scrollHeight && this.mY < this.posY + treeHeight + scrollHeight + tree.getHeight() && tree.selected) {
/*     */         
/* 211 */         if (tree.element != null) {
/*     */           
/* 213 */           tree.element.mouseScroll(mouseX, mouseY - scrollHeight, k);
/* 214 */           this.saveTimeout = 10;
/*     */         } 
/* 216 */         reacted = true;
/*     */         
/*     */         break;
/*     */       } 
/* 220 */       treeHeight += tree.getHeight();
/*     */     } 
/*     */     
/* 223 */     if (!reacted && treeHeight1 > this.height) {
/*     */       
/* 225 */       this.sliderProg += 0.05D * -k;
/* 226 */       this.sliderProg = MathHelper.func_151237_a(this.sliderProg, 0.0D, 1.0D);
/*     */     } 
/* 228 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String tooltip() {
/* 234 */     int treeHeight = 0;
/* 235 */     int treeHeight1 = 0;
/* 236 */     for (int i = 0; i < this.trees.size(); i++) {
/*     */       
/* 238 */       Tree tree = this.trees.get(i);
/* 239 */       treeHeight1 += tree.getHeight();
/*     */     } 
/*     */     
/* 242 */     int scrollHeight = 0;
/* 243 */     if (treeHeight1 > this.height)
/*     */     {
/* 245 */       scrollHeight = (int)((this.height - treeHeight1) * this.sliderProg);
/*     */     }
/*     */     
/* 248 */     for (int j = 0; j < this.trees.size(); j++) {
/*     */       
/* 250 */       Tree tree = this.trees.get(j);
/*     */       
/* 252 */       if (this.mX >= this.posX && this.mX < this.posX + this.width + ((treeHeight1 > this.height) ? 10 : 0) && this.mY >= this.posY + treeHeight + scrollHeight && this.mY < this.posY + treeHeight + scrollHeight + tree.getHeight())
/*     */       {
/* 254 */         return tree.propInfo.comment;
/*     */       }
/*     */       
/* 257 */       treeHeight += tree.getHeight();
/*     */     } 
/* 259 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public void createTree(ConfigBase conf, ConfigBase.PropInfo obj, int h) {
/* 264 */     this.trees.add(new Tree(conf, obj, h));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void clickElement(Object obj) {}
/*     */ 
/*     */   
/*     */   public void triggerParent() {
/* 273 */     this.parent.elementTriggered(this);
/*     */   }
/*     */ 
/*     */   
/*     */   public void save() {
/* 278 */     ConfigBase config = null;
/* 279 */     for (Tree tree : this.trees) {
/*     */       
/* 281 */       if (tree.element != null) {
/*     */         
/* 283 */         tree.config.save();
/*     */         break;
/*     */       } 
/*     */     } 
/* 287 */     if (ConfigHandler.configKeybind.hasChanged())
/*     */     {
/* 289 */       ConfigHandler.configKeybind.save();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public class Tree
/*     */   {
/*     */     public ConfigBase config;
/*     */     
/*     */     public ConfigBase.PropInfo propInfo;
/*     */     
/*     */     public Element element;
/*     */     
/*     */     private int theHeight;
/*     */     public boolean selected;
/*     */     
/*     */     public Tree(ConfigBase conf, ConfigBase.PropInfo obj, int h) {
/* 306 */       this.config = conf;
/* 307 */       this.propInfo = obj;
/* 308 */       this.theHeight = h;
/*     */       
/*     */       try {
/* 311 */         obj.field.setAccessible(true);
/* 312 */         Class<?> clz = obj.field.getType();
/* 313 */         if (clz.equals(int.class) || clz.equals(Integer.class)) {
/*     */           
/* 315 */           int[] minmax = { Integer.MIN_VALUE, Integer.MAX_VALUE };
/* 316 */           if (obj.field.isAnnotationPresent((Class)IntMinMax.class))
/*     */           {
/* 318 */             IntMinMax minMax = obj.field.<IntMinMax>getAnnotation(IntMinMax.class);
/* 319 */             minmax[0] = minMax.min();
/* 320 */             minmax[1] = minMax.max();
/*     */             
/* 322 */             this.element = (Element)new ElementNumberInput(ElementPropSetter.this.parent, 0, 0, 200, 12, 0, "", 1, false, minmax[0], minmax[1], new double[] { obj.field.getInt(conf) });
/*     */           }
/* 324 */           else if (obj.field.isAnnotationPresent((Class)IntBool.class))
/*     */           {
/* 326 */             this.element = (Element)new ElementToggle(ElementPropSetter.this.parent, 0, 0, 0, 12, 0, false, 0, 0, "gui.yes", null, (obj.field.getInt(conf) == 1));
/*     */           }
/*     */           else
/*     */           {
/* 330 */             this.element = (Element)new ElementNumberInput(ElementPropSetter.this.parent, 0, 0, 200, 12, 0, "", 1, false, minmax[0], minmax[1], new double[] { obj.field.getInt(conf) });
/*     */           }
/*     */         
/* 333 */         } else if (clz.equals(Colour.class)) {
/*     */           
/* 335 */           this.element = (Element)new ElementTextInput(ElementPropSetter.this.parent, 0, 0, 40, 12, 0, "", Integer.toHexString(((Colour)obj.field.get(conf)).getColour()));
/* 336 */           ((ElementTextInput)this.element).textField.func_146203_f(6);
/*     */         }
/* 338 */         else if (clz.equals(String.class)) {
/*     */           
/* 340 */           this.element = (Element)new ElementTextInput(ElementPropSetter.this.parent, 0, 0, 40, 12, 0, "", (String)obj.field.get(conf));
/*     */         }
/* 342 */         else if (clz.equals(KeyBind.class)) {
/*     */           
/* 344 */           this.element = (Element)new ElementButton(ElementPropSetter.this.parent, 0, 0, 0, 12, 0, false, 0, 0, "");
/*     */         }
/* 346 */         else if (clz.equals(String[].class) || clz.equals(int[].class) || clz.equals(NestedIntArray.class)) {
/*     */           
/* 348 */           this.element = (Element)new ElementButton(ElementPropSetter.this.parent, 0, 0, 0, 12, 0, false, 0, 0, "Set");
/*     */         }
/*     */       
/* 351 */       } catch (Exception exception) {}
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public void resized() {}
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public int getHeight() {
/* 363 */       return this.theHeight;
/*     */     }
/*     */ 
/*     */     
/*     */     public Tree draw(int mouseX, int mouseY, boolean hover, int width, int treeHeight, boolean hasScroll, int totalHeight, boolean clicking, boolean rClicking) {
/* 368 */       double scrollHeight = 0.0D;
/* 369 */       if (hasScroll)
/*     */       {
/* 371 */         scrollHeight = (ElementPropSetter.this.height - totalHeight) * ElementPropSetter.this.sliderProg;
/*     */       }
/* 373 */       boolean realBorder = (mouseX >= ElementPropSetter.this.posX && mouseX < ElementPropSetter.this.posX + width && mouseY >= (ElementPropSetter.this.posY + treeHeight) + scrollHeight && mouseY < (ElementPropSetter.this.posY + treeHeight) + scrollHeight + this.theHeight);
/* 374 */       int offX = 0;
/* 375 */       int offY = 0;
/* 376 */       if (this.selected) {
/*     */         
/* 378 */         RendererHelper.drawColourOnScreen(ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBgSelect[0], ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBgSelect[1], ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBgSelect[2], 255, (ElementPropSetter.this.getPosX() + offX), (ElementPropSetter.this.getPosY() + offY + treeHeight), width, this.theHeight, 0.0D);
/*     */       }
/* 380 */       else if (realBorder) {
/*     */         
/* 382 */         RendererHelper.drawColourOnScreen(ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBgHover[0], ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBgHover[1], ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBgHover[2], 255, (ElementPropSetter.this.getPosX() + offX), (ElementPropSetter.this.getPosY() + offY + treeHeight), width, this.theHeight, 0.0D);
/*     */       }
/*     */       else {
/*     */         
/* 386 */         RendererHelper.drawColourOnScreen(ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBorder[0], ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBorder[1], ElementPropSetter.this.parent.workspace.currentTheme.elementTreeItemBorder[2], 255, (ElementPropSetter.this.getPosX() + offX), (ElementPropSetter.this.getPosY() + offY + treeHeight), width, this.theHeight, 0.0D);
/*     */       } 
/*     */       
/* 389 */       if (realBorder && hasScroll)
/*     */       {
/* 391 */         if (mouseY > ElementPropSetter.this.height + ElementPropSetter.this.posY || mouseY <= ElementPropSetter.this.posY)
/*     */         {
/* 393 */           clicking = false;
/*     */         }
/*     */       }
/*     */       
/* 397 */       ElementPropSetter.this.parent.workspace.getFontRenderer().func_175065_a(ElementPropSetter.this.parent.workspace.reString(this.propInfo.name, width - 60), (ElementPropSetter.this.getPosX() + offX + 4), (ElementPropSetter.this.getPosY() + offY + (this.theHeight - (ElementPropSetter.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight), Theme.getAsHex(ElementPropSetter.this.parent.workspace.currentTheme.font), false);
/*     */       
/* 399 */       this.propInfo.field.setAccessible(true);
/* 400 */       Class<?> clz = this.propInfo.field.getType();
/*     */       
/* 402 */       boolean found = false;
/* 403 */       boolean obstructed = false;
/*     */       
/* 405 */       for (int i = ElementPropSetter.this.parent.workspace.levels.size() - 1; i >= 0; i--) {
/*     */         
/* 407 */         if (found) {
/*     */           break;
/*     */         }
/*     */         
/* 411 */         for (int j = 0; j < ((ArrayList)ElementPropSetter.this.parent.workspace.levels.get(i)).size(); j++) {
/*     */           
/* 413 */           Window window = ((ArrayList<Window>)ElementPropSetter.this.parent.workspace.levels.get(i)).get(j);
/* 414 */           if (window == ElementPropSetter.this.parent) {
/*     */             
/* 416 */             found = true;
/*     */             break;
/*     */           } 
/* 419 */           if (mouseX >= window.posX && mouseX <= window.posX + window.getWidth() && mouseY >= window.posY && mouseY <= window.posY + window.getHeight()) {
/*     */             
/* 421 */             obstructed = true;
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       } 
/* 427 */       if (realBorder && clicking && !obstructed) {
/*     */         
/* 429 */         this.selected = true;
/* 430 */         deselectOthers(ElementPropSetter.this.trees);
/* 431 */         ElementPropSetter.this.clickElement(this.propInfo);
/*     */         
/* 433 */         ElementPropSetter.this.parent.workspace.elementSelected = this.element;
/* 434 */         ElementPropSetter.this.parent.workspace.elementSelected.selected();
/* 435 */         ElementPropSetter.this.parent.workspace.elementSelected.onClick(mouseX, mouseY - (int)scrollHeight, 0);
/*     */         
/* 437 */         if (clz.equals(KeyBind.class)) {
/*     */           
/* 439 */           if (((GuiConfigs)ElementPropSetter.this.parent.workspace).keyBindTimeout == 0)
/*     */           {
/* 441 */             ElementPropSetter.this.parent.workspace.addWindowOnTop((new WindowSetKeyBind((GuiConfigs)ElementPropSetter.this.parent.workspace, 300, 200, 180, 80, "ichunutil.config.gui.hitKeys", this.config, this.propInfo)).putInMiddleOfScreen());
/*     */           }
/*     */         }
/* 444 */         else if (clz.equals(String[].class)) {
/*     */           
/* 446 */           ElementPropSetter.this.parent.workspace.addWindowOnTop((new WindowSetStringArray((GuiConfigs)ElementPropSetter.this.parent.workspace, 300, 200, 180, 80, this.config, this.propInfo)).putInMiddleOfScreen());
/*     */         }
/* 448 */         else if (clz.equals(int[].class)) {
/*     */           
/* 450 */           ElementPropSetter.this.parent.workspace.addWindowOnTop((new WindowSetIntArray((GuiConfigs)ElementPropSetter.this.parent.workspace, 300, 200, 180, 80, this.config, this.propInfo)).putInMiddleOfScreen());
/*     */         }
/* 452 */         else if (clz.equals(NestedIntArray.class)) {
/*     */           
/* 454 */           ElementPropSetter.this.parent.workspace.addWindowOnTop((new WindowSetNestedIntArray((GuiConfigs)ElementPropSetter.this.parent.workspace, 300, 200, 180, 80, this.config, this.propInfo)).putInMiddleOfScreen());
/*     */         } 
/*     */         
/* 457 */         if (ElementPropSetter.this.clickTimeout > 0 && ElementPropSetter.this.treeClicked == this)
/*     */         {
/* 459 */           ElementPropSetter.this.triggerParent();
/*     */         }
/*     */         
/* 462 */         ElementPropSetter.this.treeClicked = this;
/* 463 */         ElementPropSetter.this.clickTimeout = 10;
/*     */       } 
/*     */       
/* 466 */       if (this.element != null) {
/*     */         
/* 468 */         int x = ElementPropSetter.this.posX + width - ElementPropSetter.this.space - 3 - 0;
/* 469 */         int y = ElementPropSetter.this.posY + offY + (this.theHeight - (ElementPropSetter.this.parent.workspace.getFontRenderer()).field_78288_b) / 2 + treeHeight - 2;
/* 470 */         int w = ElementPropSetter.this.space;
/*     */         
/* 472 */         if (this.element instanceof ElementToggle) {
/*     */           
/* 474 */           ElementToggle toggle = (ElementToggle)this.element;
/* 475 */           toggle.text = toggle.toggledState ? "gui.yes" : "gui.no";
/*     */         }
/* 477 */         else if (this.element instanceof ElementButton) {
/*     */           
/* 479 */           ElementButton button = (ElementButton)this.element;
/* 480 */           if (this.propInfo.field.getType().equals(KeyBind.class))
/*     */           {
/* 482 */             w -= 10;
/* 483 */             x += 10;
/*     */             
/* 485 */             String keyString = "";
/*     */             
/*     */             try {
/* 488 */               keyString = ((KeyBind)this.propInfo.field.get(this.config)).serialize();
/* 489 */               String[] strings = keyString.split(":");
/*     */               
/* 491 */               int key = 0;
/* 492 */               if (strings.length > 0)
/*     */               {
/* 494 */                 key = Integer.parseInt(strings[0].trim());
/*     */               }
/*     */               
/* 497 */               button.text = GameSettings.func_74298_c(key);
/*     */             }
/* 499 */             catch (Exception exception) {}
/*     */ 
/*     */ 
/*     */             
/* 503 */             GlStateManager.func_179094_E();
/*     */             
/* 505 */             float scale = 0.5F;
/* 506 */             GlStateManager.func_179152_a(scale, scale, scale);
/* 507 */             GlStateManager.func_179109_b(0.0F, -1.0F, 0.0F);
/*     */             
/* 509 */             if (keyString.contains("SHIFT")) {
/*     */               
/* 511 */               ElementPropSetter.this.parent.workspace.func_73731_b(ElementPropSetter.this.parent.workspace.getFontRenderer(), "Shift", (int)((button.getPosX() - 1) / scale) - ElementPropSetter.this.parent.workspace.getFontRenderer().func_78256_a("Shift"), (int)(button.getPosY() / scale), Theme.getAsHex(ElementPropSetter.this.parent.workspace.currentTheme.font));
/* 512 */               GlStateManager.func_179109_b(0.0F, 10.0F, 0.0F);
/*     */             } 
/*     */             
/* 515 */             if (keyString.contains("CTRL")) {
/*     */               
/* 517 */               ElementPropSetter.this.parent.workspace.func_73731_b(ElementPropSetter.this.parent.workspace.getFontRenderer(), "Ctrl", (int)((button.getPosX() - 1) / scale) - ElementPropSetter.this.parent.workspace.getFontRenderer().func_78256_a("Ctrl"), (int)(button.getPosY() / scale), Theme.getAsHex(ElementPropSetter.this.parent.workspace.currentTheme.font));
/* 518 */               GlStateManager.func_179109_b(0.0F, 10.0F, 0.0F);
/*     */             } 
/*     */             
/* 521 */             if (keyString.contains("ALT"))
/*     */             {
/* 523 */               ElementPropSetter.this.parent.workspace.func_73731_b(ElementPropSetter.this.parent.workspace.getFontRenderer(), "Alt", (int)((button.getPosX() - 1) / scale) - ElementPropSetter.this.parent.workspace.getFontRenderer().func_78256_a("Alt"), (int)(button.getPosY() / scale), Theme.getAsHex(ElementPropSetter.this.parent.workspace.currentTheme.font));
/*     */             }
/*     */             
/* 526 */             GlStateManager.func_179121_F();
/*     */           }
/*     */         
/* 529 */         } else if (this.element instanceof ElementTextInput && this.propInfo.field.getType().equals(Colour.class)) {
/*     */           
/* 531 */           int clr = 16711680;
/*     */           
/*     */           try {
/* 534 */             clr = Integer.decode("#" + ((ElementTextInput)this.element).textField.func_146179_b()).intValue();
/*     */           }
/* 536 */           catch (NumberFormatException numberFormatException) {}
/*     */ 
/*     */ 
/*     */           
/* 540 */           ElementPropSetter.this.parent.workspace.func_73731_b(ElementPropSetter.this.parent.workspace.getFontRenderer(), "#", x - ElementPropSetter.this.posX + ElementPropSetter.this.getPosX(), y - ElementPropSetter.this.posY + ElementPropSetter.this.getPosY() + 2, clr);
/*     */           
/* 542 */           w -= 6;
/* 543 */           x += 6;
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/*     */         try {
/* 549 */           if (clz.equals(int.class)) {
/*     */             
/* 551 */             int min = Integer.MIN_VALUE;
/* 552 */             int max = Integer.MAX_VALUE;
/* 553 */             if (this.propInfo.field.isAnnotationPresent((Class)IntMinMax.class)) {
/*     */               
/* 555 */               IntMinMax minMax = this.propInfo.field.<IntMinMax>getAnnotation(IntMinMax.class);
/* 556 */               min = minMax.min();
/* 557 */               max = minMax.max();
/*     */             }
/* 559 */             else if (this.propInfo.field.isAnnotationPresent((Class)IntBool.class)) {
/*     */               
/* 561 */               min = 0;
/* 562 */               max = 1;
/*     */             } 
/*     */             
/* 565 */             int val = this.propInfo.field.getInt(this.config);
/* 566 */             if (this.element instanceof ElementNumberInput) {
/*     */               
/* 568 */               val = Integer.parseInt(((GuiTextField)((ElementNumberInput)this.element).textFields.get(0)).func_146179_b());
/*     */             }
/* 570 */             else if (this.element instanceof ElementToggle) {
/*     */               
/* 572 */               val = ((ElementToggle)this.element).toggledState ? 1 : 0;
/*     */             } 
/*     */             
/* 575 */             if (val > max) {
/*     */               
/* 577 */               val = max;
/*     */             }
/* 579 */             else if (val < min) {
/*     */               
/* 581 */               val = min;
/*     */             } 
/*     */             
/* 584 */             int oldVal = this.propInfo.field.getInt(this.config);
/* 585 */             if (oldVal != val)
/*     */             {
/* 587 */               ConfigProp propInfo1 = this.propInfo.field.<ConfigProp>getAnnotation(ConfigProp.class);
/* 588 */               if (!propInfo1.changeable() || propInfo1.useSession())
/*     */               {
/* 590 */                 ((GuiConfigs)ElementPropSetter.this.parent.workspace).needsRestart();
/*     */               }
/* 592 */               this.propInfo.field.set(this.config, Integer.valueOf(val));
/* 593 */               updateField(this.propInfo.field, Integer.valueOf(oldVal));
/*     */             }
/*     */           
/* 596 */           } else if (clz.equals(String.class)) {
/*     */             
/* 598 */             String newText = ((ElementTextInput)this.element).textField.func_146179_b();
/* 599 */             String oldText = (String)this.propInfo.field.get(this.config);
/* 600 */             if (!newText.equals(oldText))
/*     */             {
/* 602 */               ConfigProp propInfo1 = this.propInfo.field.<ConfigProp>getAnnotation(ConfigProp.class);
/* 603 */               if (!propInfo1.changeable() || propInfo1.useSession())
/*     */               {
/* 605 */                 ((GuiConfigs)ElementPropSetter.this.parent.workspace).needsRestart();
/*     */               }
/* 607 */               this.propInfo.field.set(this.config, newText);
/* 608 */               updateField(this.propInfo.field, oldText);
/*     */             }
/*     */           
/* 611 */           } else if (clz.equals(Colour.class)) {
/*     */ 
/*     */             
/*     */             try {
/* 615 */               int val = Integer.decode("#" + ((ElementTextInput)this.element).textField.func_146179_b()).intValue();
/*     */               
/* 617 */               Colour clr = (Colour)this.propInfo.field.get(this.config);
/* 618 */               if (val != clr.getColour())
/*     */               {
/* 620 */                 ConfigProp propInfo1 = this.propInfo.field.<ConfigProp>getAnnotation(ConfigProp.class);
/* 621 */                 if (!propInfo1.changeable() || propInfo1.useSession())
/*     */                 {
/* 623 */                   ((GuiConfigs)ElementPropSetter.this.parent.workspace).needsRestart();
/*     */                 }
/* 625 */                 int oriClr = clr.getColour();
/* 626 */                 clr.deserialize("#" + ((ElementTextInput)this.element).textField.func_146179_b());
/* 627 */                 updateField(this.propInfo.field, new Colour(oriClr));
/*     */               }
/*     */             
/* 630 */             } catch (NumberFormatException numberFormatException) {}
/*     */           
/*     */           }
/*     */         
/*     */         }
/* 635 */         catch (Exception exception) {}
/*     */ 
/*     */ 
/*     */         
/* 639 */         boolean flag = (x != this.element.posX || y != this.element.posY || w != this.element.width);
/*     */         
/* 641 */         this.element.posX = x;
/* 642 */         this.element.posY = y;
/* 643 */         this.element.width = w;
/*     */         
/* 645 */         if (flag)
/*     */         {
/* 647 */           this.element.resized();
/*     */         }
/*     */         
/* 650 */         this.element.posX = x;
/* 651 */         this.element.posY = y;
/* 652 */         this.element.width = w;
/* 653 */         this.element.draw(mouseX, mouseY - (int)scrollHeight, (realBorder || this.selected));
/*     */       } 
/* 655 */       return null;
/*     */     }
/*     */ 
/*     */     
/*     */     public void deselectOthers(ArrayList<Tree> trees) {
/* 660 */       for (Tree tree : trees) {
/*     */         
/* 662 */         if (tree != this && tree.selected)
/*     */         {
/* 664 */           tree.selected = false;
/*     */         }
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/*     */     public void updateField(Field field, Object ori) {
/* 671 */       this.config.onConfigChange(field, ori);
/* 672 */       ElementPropSetter.this.saveTimeout = 10;
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/element/ElementPropSetter.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */