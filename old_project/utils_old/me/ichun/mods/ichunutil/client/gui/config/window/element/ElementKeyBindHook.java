/*    */ package me.ichun.mods.ichunutil.client.gui.config.window.element;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.config.window.WindowSetKeyBind;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*    */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.gui.GuiScreen;
/*    */ import org.lwjgl.input.Keyboard;
/*    */ 
/*    */ public class ElementKeyBindHook
/*    */   extends Element {
/*    */   public WindowSetKeyBind bind;
/*    */   
/*    */   public ElementKeyBindHook(WindowSetKeyBind window, int x, int y, int w, int h, int ID, boolean igMin) {
/* 17 */     super((Window)window, x, y, w, h, ID, igMin);
/* 18 */     this.bind = window;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void draw(int mouseX, int mouseY, boolean hover) {}
/*    */ 
/*    */ 
/*    */   
/*    */   public void keyInput(char c, int i) {
/* 29 */     if (i == 42 || i == 54 || (Minecraft.field_142025_a ? (i == 219 || i == 220) : (i == 29 || i == 157)) || i == 56 || i == 184) {
/*    */       
/* 31 */       if (this.bind.lastKeyHeld != i)
/*    */       {
/* 33 */         this.bind.keyHeldTime = 0;
/*    */       }
/* 35 */       this.bind.lastKeyHeld = i;
/*    */     }
/*    */     else {
/*    */       
/* 39 */       StringBuilder sb = new StringBuilder();
/*    */       
/* 41 */       sb.append(i);
/*    */       
/* 43 */       if (GuiScreen.func_146272_n())
/*    */       {
/* 45 */         sb.append(":SHIFT");
/*    */       }
/* 47 */       if (GuiScreen.func_146271_m())
/*    */       {
/* 49 */         sb.append(":CTRL");
/*    */       }
/* 51 */       if (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184))
/*    */       {
/* 53 */         sb.append(":ALT");
/*    */       }
/*    */ 
/*    */       
/*    */       try {
/* 58 */         KeyBind bind = (KeyBind)this.bind.prop.field.get(this.bind.config);
/*    */         
/* 60 */         KeyBind newKey = iChunUtil.proxy.registerKeyBind(new KeyBind(i, GuiScreen.func_146272_n(), GuiScreen.func_146271_m(), (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184)), bind.ignoreHold), bind);
/* 61 */         this.bind.prop.field.set(this.bind.config, newKey);
/* 62 */         this.bind.config.onConfigChange(this.bind.prop.field, newKey);
/* 63 */         this.bind.elementTriggered(this);
/*    */       }
/* 65 */       catch (Exception exception) {}
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/config/window/element/ElementKeyBindHook.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */