/*     */ package me.ichun.mods.ichunutil.client.keybind;
/*     */ 
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraftforge.common.MinecraftForge;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import org.lwjgl.input.Keyboard;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class KeyBind
/*     */ {
/*     */   public int keyIndex;
/*     */   public boolean holdShift;
/*     */   public boolean holdCtrl;
/*     */   public boolean holdAlt;
/*     */   public boolean ignoreHold;
/*     */   private boolean pressed;
/*     */   private boolean isMinecraftBind;
/*     */   public int usages;
/*     */   
/*     */   public KeyBind(int index, boolean shift, boolean ctrl, boolean alt, boolean ignoreHolding) {
/*  28 */     this.keyIndex = index;
/*  29 */     this.holdShift = shift;
/*  30 */     this.holdCtrl = ctrl;
/*  31 */     this.holdAlt = alt;
/*  32 */     this.ignoreHold = ignoreHolding;
/*     */   }
/*     */ 
/*     */   
/*     */   public KeyBind(int index) {
/*  37 */     this(index, false, false, false, false);
/*     */   }
/*     */ 
/*     */   
/*     */   public void tick() {
/*  42 */     boolean flag = this.pressed;
/*     */     
/*  44 */     this.pressed = checkPressed();
/*  45 */     if (this.pressed != flag)
/*     */     {
/*  47 */       triggerEvent();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   private boolean checkPressed() {
/*  54 */     boolean stateShift = ((this.holdShift && GuiScreen.func_146272_n()) || (!this.holdShift && (this.ignoreHold || !GuiScreen.func_146272_n() || this.keyIndex == 42 || this.keyIndex == 54)));
/*  55 */     boolean stateCtrl = ((this.holdCtrl && GuiScreen.func_146271_m()) || (!this.holdCtrl && (this.ignoreHold || !GuiScreen.func_146271_m() || this.keyIndex == (Minecraft.field_142025_a ? 219 : 29) || this.keyIndex == (Minecraft.field_142025_a ? 220 : 157))));
/*  56 */     boolean stateAlt = ((this.holdAlt && (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184))) || (!this.holdAlt && (this.ignoreHold || (!Keyboard.isKeyDown(56) && !Keyboard.isKeyDown(184)) || this.keyIndex == 56 || this.keyIndex == 184)));
/*  57 */     if (!stateShift || !stateCtrl || !stateAlt)
/*     */     {
/*  59 */       return false;
/*     */     }
/*  61 */     return isPressed(this.keyIndex);
/*     */   }
/*     */ 
/*     */   
/*     */   public void triggerEvent() {
/*  66 */     MinecraftForge.EVENT_BUS.post(new KeyEvent(this));
/*     */   }
/*     */ 
/*     */   
/*     */   public KeyBind setIsMinecraftBind() {
/*  71 */     this.isMinecraftBind = true;
/*  72 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isMinecraftBind() {
/*  77 */     return this.isMinecraftBind;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean equals(Object obj) {
/*  83 */     if (obj instanceof KeyBind) {
/*     */       
/*  85 */       KeyBind bind = (KeyBind)obj;
/*  86 */       return (bind.keyIndex == this.keyIndex && bind.holdShift == this.holdShift && bind.holdCtrl == this.holdCtrl && bind.holdAlt == this.holdAlt && bind.ignoreHold == this.ignoreHold);
/*     */     } 
/*  88 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public static boolean isPressed(int key) {
/*  94 */     if (key < 0)
/*     */     {
/*  96 */       return Mouse.isButtonDown(key + 100);
/*     */     }
/*  98 */     return Keyboard.isKeyDown(key);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isPressed() {
/* 103 */     return this.pressed;
/*     */   }
/*     */ 
/*     */   
/*     */   public String serialize() {
/* 108 */     StringBuilder sb = new StringBuilder();
/*     */     
/* 110 */     sb.append(this.keyIndex);
/*     */     
/* 112 */     if (this.holdShift)
/*     */     {
/* 114 */       sb.append(":SHIFT");
/*     */     }
/* 116 */     if (this.holdCtrl)
/*     */     {
/* 118 */       sb.append(":CTRL");
/*     */     }
/* 120 */     if (this.holdAlt)
/*     */     {
/* 122 */       sb.append(":ALT");
/*     */     }
/* 124 */     return sb.toString();
/*     */   }
/*     */ 
/*     */   
/*     */   public void deserialize(String s) {
/* 129 */     String[] strings = s.split(":");
/*     */     
/*     */     try {
/* 132 */       this.keyIndex = Integer.parseInt(strings[0].trim());
/* 133 */       this.holdShift = s.contains("SHIFT");
/* 134 */       this.holdCtrl = s.contains("CTRL");
/* 135 */       this.holdAlt = s.contains("ALT");
/*     */     }
/* 137 */     catch (NumberFormatException numberFormatException) {}
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/keybind/KeyBind.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */