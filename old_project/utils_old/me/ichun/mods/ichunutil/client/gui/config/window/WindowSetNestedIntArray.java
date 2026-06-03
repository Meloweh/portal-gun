/*     */ package me.ichun.mods.ichunutil.client.gui.config.window;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.Map;
/*     */ import java.util.TreeMap;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementButton;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementTextInputNumber;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*     */ import me.ichun.mods.ichunutil.common.core.config.types.NestedIntArray;
/*     */ 
/*     */ public class WindowSetNestedIntArray
/*     */   extends Window
/*     */ {
/*     */   public GuiConfigs parent;
/*     */   public ConfigBase config;
/*     */   public ConfigBase.PropInfo prop;
/*     */   
/*     */   public WindowSetNestedIntArray(GuiConfigs parent, int w, int h, int minW, int minH, ConfigBase conf, ConfigBase.PropInfo info) {
/*  24 */     super((IWorkspace)parent, 0, 0, w, h, minW, minH, "ichunutil.config.gui.setIntArray", true);
/*  25 */     this.parent = parent;
/*  26 */     this.config = conf;
/*  27 */     this.prop = info;
/*     */     
/*  29 */     this.elements.add(new ElementButton(this, this.width / 2 - 30, this.height - 25, 60, 16, 3, false, 2, 1, "gui.done"));
/*     */ 
/*     */     
/*     */     try {
/*  33 */       NestedIntArray vals = (NestedIntArray)info.field.get(this.config);
/*  34 */       int i = 0;
/*  35 */       for (Map.Entry<Integer, ArrayList<Integer>> e : (Iterable<Map.Entry<Integer, ArrayList<Integer>>>)vals.values.entrySet())
/*     */       {
/*  37 */         this.elements.add(new ElementTextInputNumber(this, 10, i * 18 + 20, 40, 12, i * 100, this.prop.comment, Integer.toString(((Integer)e.getKey()).intValue()), false));
/*  38 */         ArrayList<Integer> nest = e.getValue();
/*  39 */         for (int j = 0; j < nest.size(); j++)
/*     */         {
/*  41 */           this.elements.add(new ElementTextInputNumber(this, 52 + j * 39, i * 18 + 20, 40, 12, i * 100 + j + 1, this.prop.comment, Integer.toString(((Integer)nest.get(j)).intValue()), false));
/*     */         }
/*  43 */         i++;
/*     */       }
/*     */     
/*  46 */     } catch (Exception exception) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY) {
/*  55 */     super.draw(mouseX, mouseY);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  61 */     int i = -1;
/*  62 */     ElementTextInputNumber parentNum = null;
/*  63 */     boolean lastIsEmpty = false;
/*     */     
/*  65 */     ArrayList<Element> elementsToAdd = new ArrayList<>();
/*  66 */     ArrayList<Element> elementsToRemove = new ArrayList<>();
/*  67 */     for (Element e : this.elements) {
/*     */       
/*  69 */       if (e instanceof ElementTextInputNumber && e.id % 100 == 0) {
/*     */         
/*  71 */         if (e.id > i) {
/*     */           
/*  73 */           if (parentNum != null) {
/*     */             
/*  75 */             lastIsEmpty = parentNum.textField.func_146179_b().isEmpty();
/*  76 */             if (lastIsEmpty) {
/*     */               
/*  78 */               boolean remove = true;
/*  79 */               for (Element e1 : this.elements) {
/*     */                 
/*  81 */                 if (e1 instanceof ElementTextInputNumber && e1.id - parentNum.id > 0 && e1.id - parentNum.id < 100 && !((ElementTextInputNumber)e1).textField.func_146179_b().isEmpty()) {
/*     */                   
/*  83 */                   remove = false;
/*  84 */                   lastIsEmpty = false;
/*     */                 } 
/*     */               } 
/*     */               
/*  88 */               if (remove)
/*     */               {
/*  90 */                 for (Element e1 : this.elements) {
/*     */                   
/*  92 */                   if (e1 instanceof ElementTextInputNumber && e1.id - parentNum.id > 0 && e1.id - parentNum.id < 100)
/*     */                   {
/*  94 */                     elementsToRemove.add(e1);
/*     */                   }
/*     */                 } 
/*     */               }
/*     */             } 
/*     */           } 
/* 100 */           i = e.id;
/* 101 */           parentNum = (ElementTextInputNumber)e;
/*     */         } 
/*     */         
/* 104 */         int j = -1;
/* 105 */         ElementTextInputNumber childNum = (ElementTextInputNumber)e;
/* 106 */         boolean lastChildIsEmpty = false;
/* 107 */         for (Element e1 : this.elements) {
/*     */           
/* 109 */           if (e1 instanceof ElementTextInputNumber && e1.id - e.id > 0 && e1.id - e.id < 100 && e1.id > j) {
/*     */             
/* 111 */             if (childNum != (ElementTextInputNumber)e)
/*     */             {
/* 113 */               lastChildIsEmpty = childNum.textField.func_146179_b().isEmpty();
/*     */             }
/*     */             
/* 116 */             j = e1.id - e.id - 1;
/* 117 */             childNum = (ElementTextInputNumber)e1;
/*     */           } 
/*     */         } 
/*     */         
/* 121 */         if (!((ElementTextInputNumber)e).textField.func_146179_b().isEmpty() && (j == -1 || !childNum.textField.func_146179_b().isEmpty())) {
/*     */           
/* 123 */           elementsToAdd.add(new ElementTextInputNumber(this, 52 + (j + 1) * 39, i / 100 * 18 + 20, 40, 12, i / 100 * 100 + j + 2, this.prop.comment, "", false)); continue;
/*     */         } 
/* 125 */         if (j > 0 && lastChildIsEmpty)
/*     */         {
/* 127 */           elementsToRemove.add(childNum);
/*     */         }
/*     */       } 
/*     */     } 
/* 131 */     if (i == -1 || !parentNum.textField.func_146179_b().isEmpty()) {
/*     */       
/* 133 */       this.elements.add(new ElementTextInputNumber(this, 10, (i / 100 + 1) * 18 + 20, 40, 12, (i / 100 + 1) * 100, this.prop.comment, "", false));
/*     */     }
/* 135 */     else if (i > 0 && lastIsEmpty) {
/*     */       
/* 137 */       this.elements.remove(parentNum);
/*     */     } 
/*     */     
/* 140 */     this.elements.removeAll(elementsToRemove);
/* 141 */     this.elements.addAll(elementsToAdd);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void elementTriggered(Element element) {
/*     */     try {
/* 149 */       if (!(element instanceof ElementTextInputNumber))
/*     */       {
/* 151 */         TreeMap<Integer, ArrayList<ElementTextInputNumber>> elementMap = new TreeMap<>();
/*     */         
/* 153 */         for (Element e : this.elements) {
/*     */           
/* 155 */           if (e instanceof ElementTextInputNumber) {
/*     */             
/* 157 */             ArrayList<ElementTextInputNumber> nums = elementMap.get(Integer.valueOf(e.id - e.id % 100));
/* 158 */             if (nums == null) {
/*     */               
/* 160 */               nums = new ArrayList<>();
/* 161 */               elementMap.put(Integer.valueOf(e.id - e.id % 100), nums);
/*     */             } 
/*     */             
/* 164 */             String text = ((ElementTextInputNumber)e).textField.func_146179_b();
/* 165 */             if (!text.isEmpty() && !text.equals("-") && !text.equals("."))
/*     */             {
/* 167 */               nums.add((ElementTextInputNumber)e);
/*     */             }
/*     */           } 
/*     */         } 
/*     */ 
/*     */         
/*     */         try {
/* 174 */           NestedIntArray vals = (NestedIntArray)this.prop.field.get(this.config);
/*     */           
/* 176 */           vals.values = new TreeMap<>();
/*     */           
/* 178 */           for (Map.Entry<Integer, ArrayList<ElementTextInputNumber>> e : elementMap.entrySet()) {
/*     */             
/* 180 */             ArrayList<Integer> list = new ArrayList<>();
/* 181 */             int parent = -32736;
/*     */             
/* 183 */             for (ElementTextInputNumber e1 : e.getValue()) {
/*     */               
/* 185 */               String text = e1.textField.func_146179_b();
/* 186 */               int val = 0;
/* 187 */               if (!text.isEmpty()) {
/*     */                 
/* 189 */                 if (!text.equals("-") && !text.equals("."))
/*     */                 {
/* 191 */                   val = Integer.parseInt(text);
/*     */                 }
/* 193 */                 if (e1.id % 100 == 0) {
/*     */                   
/* 195 */                   parent = val;
/*     */                   
/*     */                   continue;
/*     */                 } 
/* 199 */                 list.add(Integer.valueOf(val));
/*     */               } 
/*     */             } 
/*     */ 
/*     */             
/* 204 */             if (parent != -32736)
/*     */             {
/* 206 */               vals.values.put(Integer.valueOf(parent), list);
/*     */             }
/*     */           } 
/*     */           
/* 210 */           ConfigProp propInfo = this.prop.field.<ConfigProp>getAnnotation(ConfigProp.class);
/* 211 */           if (!propInfo.changeable() || propInfo.useSession())
/*     */           {
/* 213 */             this.parent.needsRestart();
/*     */           }
/* 215 */           this.config.onConfigChange(this.prop.field, vals);
/*     */           
/* 217 */           this.parent.windowSetter.props.saveTimeout = 10;
/* 218 */           this.parent.keyBindTimeout = 5;
/* 219 */           this.parent.removeWindow(this, true);
/* 220 */           this.parent.elementSelected = null;
/*     */         }
/* 222 */         catch (Exception exception) {}
/*     */       
/*     */       }
/*     */     
/*     */     }
/* 227 */     catch (Exception exception) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean allowMultipleInstances() {
/* 235 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canBeDragged() {
/* 241 */     return false;
/*     */   }
/*     */   
/*     */   public boolean canMinimize() {
/* 245 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/WindowSetNestedIntArray.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */