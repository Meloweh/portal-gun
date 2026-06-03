/*     */ package me.ichun.mods.ichunutil.client.gui.config.window;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.client.gui.Theme;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.window.element.ElementKeyBindHook;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import org.lwjgl.input.Keyboard;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class WindowSetKeyBind
/*     */   extends Window
/*     */ {
/*     */   public GuiConfigs parent;
/*     */   public ConfigBase config;
/*     */   public ConfigBase.PropInfo prop;
/*     */   public boolean releasedMouse;
/*     */   public int lastKeyHeld;
/*     */   public int keyHeldTime;
/*     */   public String message;
/*     */   public ElementKeyBindHook hook;
/*     */   
/*     */   public WindowSetKeyBind(GuiConfigs parent, int w, int h, int minW, int minH, String msg, ConfigBase conf, ConfigBase.PropInfo info) {
/*  34 */     super((IWorkspace)parent, 0, 0, w, h, minW, minH, "ichunutil.config.gui.setKeyBind", true);
/*  35 */     this.parent = parent;
/*  36 */     this.config = conf;
/*  37 */     this.prop = info;
/*  38 */     this.message = msg;
/*  39 */     this.hook = new ElementKeyBindHook(this, 0, 0, 0, 0, 0, true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void draw(int mouseX, int mouseY) {
/*  45 */     super.draw(mouseX, mouseY);
/*     */     
/*  47 */     this.workspace.getFontRenderer().func_175065_a(I18n.func_74838_a(this.message), (this.posX + (this.width - this.workspace.getFontRenderer().func_78256_a(I18n.func_74838_a(this.message))) / 2), (this.posY + (this.height - 12 - 9) / 2), Theme.getAsHex(this.workspace.currentTheme.font), false);
/*     */     
/*  49 */     if (!this.releasedMouse) {
/*     */       
/*  51 */       this.releasedMouse = !Mouse.isButtonDown(0);
/*     */     }
/*     */     else {
/*     */       
/*  55 */       for (int i = 0; i < 16; i++) {
/*     */         
/*  57 */         if (Mouse.isButtonDown(i)) {
/*     */           
/*  59 */           if (Minecraft.field_142025_a && i == 0 && (Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157)))
/*     */           {
/*  61 */             i = 1;
/*     */           }
/*     */           
/*  64 */           StringBuilder sb = new StringBuilder();
/*     */           
/*  66 */           sb.append(i - 100);
/*     */           
/*  68 */           if (GuiScreen.func_146272_n())
/*     */           {
/*  70 */             sb.append(":SHIFT");
/*     */           }
/*  72 */           if (GuiScreen.func_146271_m())
/*     */           {
/*  74 */             sb.append(":CTRL");
/*     */           }
/*  76 */           if (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184))
/*     */           {
/*  78 */             sb.append(":ALT");
/*     */           }
/*     */ 
/*     */           
/*     */           try {
/*  83 */             KeyBind bind = (KeyBind)this.prop.field.get(this.config);
/*     */             
/*  85 */             ConfigProp propInfo = this.prop.field.<ConfigProp>getAnnotation(ConfigProp.class);
/*  86 */             if (!propInfo.changeable() || propInfo.useSession())
/*     */             {
/*  88 */               this.parent.needsRestart();
/*     */             }
/*  90 */             KeyBind newKey = iChunUtil.proxy.registerKeyBind(new KeyBind(i - 100, GuiScreen.func_146272_n(), GuiScreen.func_146271_m(), (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184)), bind.ignoreHold), bind);
/*  91 */             this.prop.field.set(this.config, newKey);
/*  92 */             this.config.onConfigChange(this.prop.field, newKey);
/*     */             
/*  94 */             this.parent.windowSetter.props.saveTimeout = 10;
/*  95 */             this.parent.keyBindTimeout = 5;
/*  96 */             this.parent.removeWindow(this, true);
/*  97 */             this.parent.elementSelected = null;
/*     */           }
/*  99 */           catch (Exception exception) {}
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/* 112 */     this.workspace.elementSelected = (Element)this.hook;
/* 113 */     if (GuiScreen.func_146272_n() || GuiScreen.func_146271_m() || Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184)) {
/*     */       
/* 115 */       this.keyHeldTime++;
/* 116 */       if (this.keyHeldTime >= 60) {
/*     */         
/* 118 */         this.keyHeldTime = 0;
/* 119 */         StringBuilder sb = new StringBuilder();
/*     */         
/* 121 */         sb.append(this.lastKeyHeld);
/*     */         
/* 123 */         if (GuiScreen.func_146272_n() && this.lastKeyHeld != 42 && this.lastKeyHeld != 54)
/*     */         {
/* 125 */           sb.append(":SHIFT");
/*     */         }
/* 127 */         if (GuiScreen.func_146271_m() && (Minecraft.field_142025_a ? (this.lastKeyHeld == 219 || this.lastKeyHeld == 220) : (this.lastKeyHeld == 29 || this.lastKeyHeld == 157)))
/*     */         {
/* 129 */           sb.append(":CTRL");
/*     */         }
/* 131 */         if ((Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184)) && this.lastKeyHeld != 56 && this.lastKeyHeld != 184)
/*     */         {
/* 133 */           sb.append(":ALT");
/*     */         }
/*     */ 
/*     */         
/*     */         try {
/* 138 */           KeyBind bind = (KeyBind)this.prop.field.get(this.config);
/*     */           
/* 140 */           if (!GuiScreen.func_146271_m() || (Minecraft.field_142025_a ? (this.lastKeyHeld == 219 || this.lastKeyHeld == 220) : (this.lastKeyHeld == 29 || this.lastKeyHeld == 157))) {  } else {  }  KeyBind newKey = iChunUtil.proxy.registerKeyBind(new KeyBind(this.lastKeyHeld, (GuiScreen.func_146272_n() && this.lastKeyHeld != 42 && this.lastKeyHeld != 54), true, (Keyboard.isKeyDown(56) || (Keyboard.isKeyDown(184) && this.lastKeyHeld != 56 && this.lastKeyHeld != 184)), bind.ignoreHold), bind);
/* 141 */           this.prop.field.set(this.config, newKey);
/* 142 */           this.config.onConfigChange(this.prop.field, newKey);
/*     */           
/* 144 */           this.parent.windowSetter.props.saveTimeout = 10;
/* 145 */           this.parent.keyBindTimeout = 5;
/* 146 */           this.parent.removeWindow(this, true);
/* 147 */           this.parent.elementSelected = null;
/*     */         }
/* 149 */         catch (Exception exception) {}
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void elementTriggered(Element element) {
/* 159 */     this.parent.windowSetter.props.saveTimeout = 10;
/* 160 */     this.parent.keyBindTimeout = 5;
/* 161 */     this.parent.removeWindow(this, true);
/* 162 */     this.parent.elementSelected = null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean allowMultipleInstances() {
/* 168 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canBeDragged() {
/* 174 */     return false;
/*     */   }
/*     */   
/*     */   public boolean canMinimize() {
/* 178 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/WindowSetKeyBind.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */