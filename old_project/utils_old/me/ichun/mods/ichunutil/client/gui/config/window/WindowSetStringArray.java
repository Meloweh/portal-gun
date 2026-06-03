/*     */ package me.ichun.mods.ichunutil.client.gui.config.window;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementButton;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementTextInput;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*     */ 
/*     */ public class WindowSetStringArray
/*     */   extends Window
/*     */ {
/*     */   public GuiConfigs parent;
/*     */   public ConfigBase config;
/*     */   public ConfigBase.PropInfo prop;
/*     */   
/*     */   public WindowSetStringArray(GuiConfigs parent, int w, int h, int minW, int minH, ConfigBase conf, ConfigBase.PropInfo info) {
/*  21 */     super((IWorkspace)parent, 0, 0, w, h, minW, minH, "ichunutil.config.gui.setStringArray", true);
/*  22 */     this.parent = parent;
/*  23 */     this.config = conf;
/*  24 */     this.prop = info;
/*     */     
/*  26 */     this.elements.add(new ElementButton(this, this.width / 2 - 30, this.height - 25, 60, 16, 3, false, 2, 1, "gui.done"));
/*     */ 
/*     */     
/*     */     try {
/*  30 */       String[] vals = (String[])info.field.get(this.config);
/*  31 */       for (int i = 0; i < vals.length; i++)
/*     */       {
/*  33 */         this.elements.add(new ElementTextInput(this, 10, i * 18 + 20, this.width - 20, 12, i, this.prop.comment, vals[i]));
/*     */       }
/*     */     }
/*  36 */     catch (Exception exception) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY) {
/*  45 */     super.draw(mouseX, mouseY);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  51 */     int i = -1;
/*  52 */     ElementTextInput text = null;
/*  53 */     boolean lastIsEmpty = false;
/*  54 */     for (Element e : this.elements) {
/*     */       
/*  56 */       if (e instanceof ElementTextInput && e.id > i) {
/*     */         
/*  58 */         if (text != null)
/*     */         {
/*  60 */           lastIsEmpty = text.textField.func_146179_b().isEmpty();
/*     */         }
/*  62 */         i = e.id;
/*  63 */         text = (ElementTextInput)e;
/*     */       } 
/*     */     } 
/*  66 */     if (i == -1 || !text.textField.func_146179_b().isEmpty()) {
/*     */       
/*  68 */       this.elements.add(new ElementTextInput(this, 10, (i + 1) * 18 + 20, this.width - 20, 12, i + 1, this.prop.comment, ""));
/*     */     }
/*  70 */     else if (i > 0 && lastIsEmpty) {
/*     */       
/*  72 */       this.elements.remove(text);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void elementTriggered(Element element) {
/*     */     try {
/*  81 */       if (!(element instanceof ElementTextInput))
/*     */       {
/*  83 */         ArrayList<String> strings = new ArrayList<>();
/*     */         
/*  85 */         for (Element e : this.elements) {
/*     */           
/*  87 */           if (e instanceof ElementTextInput && !((ElementTextInput)e).textField.func_146179_b().isEmpty())
/*     */           {
/*  89 */             strings.add(((ElementTextInput)e).textField.func_146179_b());
/*     */           }
/*     */         } 
/*     */         
/*  93 */         String[] array = new String[strings.size()];
/*  94 */         for (int i = 0; i < array.length; i++)
/*     */         {
/*  96 */           array[i] = strings.get(i);
/*     */         }
/*     */         
/*  99 */         ConfigProp propInfo = this.prop.field.<ConfigProp>getAnnotation(ConfigProp.class);
/* 100 */         if (!propInfo.changeable() || propInfo.useSession())
/*     */         {
/* 102 */           this.parent.needsRestart();
/*     */         }
/* 104 */         String[] ori = (String[])this.prop.field.get(this.config);
/* 105 */         this.prop.field.set(this.config, array);
/* 106 */         this.config.onConfigChange(this.prop.field, ori);
/*     */         
/* 108 */         this.parent.windowSetter.props.saveTimeout = 10;
/* 109 */         this.parent.keyBindTimeout = 5;
/* 110 */         this.parent.removeWindow(this, true);
/* 111 */         this.parent.elementSelected = null;
/*     */       }
/*     */     
/* 114 */     } catch (Exception exception) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean allowMultipleInstances() {
/* 122 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canBeDragged() {
/* 128 */     return false;
/*     */   }
/*     */   
/*     */   public boolean canMinimize() {
/* 132 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/WindowSetStringArray.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */