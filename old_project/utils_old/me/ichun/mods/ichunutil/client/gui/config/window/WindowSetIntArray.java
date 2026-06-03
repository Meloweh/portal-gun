/*     */ package me.ichun.mods.ichunutil.client.gui.config.window;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementButton;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementTextInputNumber;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*     */ 
/*     */ public class WindowSetIntArray
/*     */   extends Window
/*     */ {
/*     */   public GuiConfigs parent;
/*     */   public ConfigBase config;
/*     */   public ConfigBase.PropInfo prop;
/*     */   
/*     */   public WindowSetIntArray(GuiConfigs parent, int w, int h, int minW, int minH, ConfigBase conf, ConfigBase.PropInfo info) {
/*  21 */     super((IWorkspace)parent, 0, 0, w, h, minW, minH, "ichunutil.config.gui.setIntArray", true);
/*  22 */     this.parent = parent;
/*  23 */     this.config = conf;
/*  24 */     this.prop = info;
/*     */     
/*  26 */     this.elements.add(new ElementButton(this, this.width / 2 - 30, this.height - 25, 60, 16, 3, false, 2, 1, "gui.done"));
/*     */ 
/*     */     
/*     */     try {
/*  30 */       int[] vals = (int[])info.field.get(this.config);
/*  31 */       for (int i = 0; i < vals.length; i++)
/*     */       {
/*  33 */         this.elements.add(new ElementTextInputNumber(this, 10, i * 18 + 20, this.width - 20, 12, i, this.prop.comment, Integer.toString(vals[i]), false));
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
/*  52 */     ElementTextInputNumber text = null;
/*  53 */     boolean lastIsEmpty = false;
/*  54 */     for (Element e : this.elements) {
/*     */       
/*  56 */       if (e instanceof ElementTextInputNumber && e.id > i) {
/*     */         
/*  58 */         if (text != null)
/*     */         {
/*  60 */           lastIsEmpty = text.textField.func_146179_b().isEmpty();
/*     */         }
/*  62 */         i = e.id;
/*  63 */         text = (ElementTextInputNumber)e;
/*     */       } 
/*     */     } 
/*  66 */     if (i == -1 || !text.textField.func_146179_b().isEmpty()) {
/*     */       
/*  68 */       this.elements.add(new ElementTextInputNumber(this, 10, (i + 1) * 18 + 20, this.width - 20, 12, i + 1, this.prop.comment, "", false));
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
/*  81 */       if (!(element instanceof ElementTextInputNumber))
/*     */       {
/*  83 */         ArrayList<Integer> strings = new ArrayList<>();
/*     */         
/*  85 */         for (Element e : this.elements) {
/*     */           
/*  87 */           if (e instanceof ElementTextInputNumber) {
/*     */             
/*  89 */             String text = ((ElementTextInputNumber)e).textField.func_146179_b();
/*  90 */             int val = 0;
/*  91 */             if (!text.isEmpty()) {
/*     */               
/*  93 */               if (!text.equals("-") && !text.equals("."))
/*     */               {
/*  95 */                 val = Integer.parseInt(text);
/*     */               }
/*  97 */               strings.add(Integer.valueOf(val));
/*     */             } 
/*     */           } 
/*     */         } 
/*     */         
/* 102 */         int[] array = new int[strings.size()];
/* 103 */         for (int i = 0; i < array.length; i++)
/*     */         {
/* 105 */           array[i] = ((Integer)strings.get(i)).intValue();
/*     */         }
/*     */         
/* 108 */         ConfigProp propInfo = this.prop.field.<ConfigProp>getAnnotation(ConfigProp.class);
/* 109 */         if (!propInfo.changeable() || propInfo.useSession())
/*     */         {
/* 111 */           this.parent.needsRestart();
/*     */         }
/* 113 */         int[] ori = (int[])this.prop.field.get(this.config);
/* 114 */         this.prop.field.set(this.config, array);
/* 115 */         this.config.onConfigChange(this.prop.field, ori);
/*     */         
/* 117 */         this.parent.windowSetter.props.saveTimeout = 10;
/* 118 */         this.parent.keyBindTimeout = 5;
/* 119 */         this.parent.removeWindow(this, true);
/* 120 */         this.parent.elementSelected = null;
/*     */       }
/*     */     
/* 123 */     } catch (Exception exception) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean allowMultipleInstances() {
/* 131 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canBeDragged() {
/* 137 */     return false;
/*     */   }
/*     */   
/*     */   public boolean canMinimize() {
/* 141 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/WindowSetIntArray.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */