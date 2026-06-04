package me.ichun.mods.ichunutil.client.keybind;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;


public class KeyBind
{
  public int keyIndex;
  public boolean holdShift;
  public boolean holdCtrl;
  public boolean holdAlt;
  public boolean ignoreHold;
  private boolean pressed;
  private boolean isMinecraftBind;
  public int usages;

  public KeyBind(int index, boolean shift, boolean ctrl, boolean alt, boolean ignoreHolding) {
    this.keyIndex = index;
    this.holdShift = shift;
    this.holdCtrl = ctrl;
    this.holdAlt = alt;
    this.ignoreHold = ignoreHolding;
  }


  public KeyBind(int index) {
    this(index, false, false, false, false);
  }


  public void tick() {
    boolean flag = this.pressed;

    this.pressed = checkPressed();
    if (this.pressed != flag)
    {
      triggerEvent();
    }
  }


  @SideOnly(Side.CLIENT)
  private boolean checkPressed() {
    boolean stateShift = ((this.holdShift && GuiScreen.isShiftKeyDown()) || (!this.holdShift && (this.ignoreHold || !GuiScreen.isShiftKeyDown() || this.keyIndex == 42 || this.keyIndex == 54)));
    boolean stateCtrl = ((this.holdCtrl && GuiScreen.isCtrlKeyDown()) || (!this.holdCtrl && (this.ignoreHold || !GuiScreen.isCtrlKeyDown() || this.keyIndex == (Minecraft.IS_RUNNING_ON_MAC ? 219 : 29) || this.keyIndex == (Minecraft.IS_RUNNING_ON_MAC ? 220 : 157))));
    boolean stateAlt = ((this.holdAlt && (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184))) || (!this.holdAlt && (this.ignoreHold || (!Keyboard.isKeyDown(56) && !Keyboard.isKeyDown(184)) || this.keyIndex == 56 || this.keyIndex == 184)));
    if (!stateShift || !stateCtrl || !stateAlt)
    {
      return false;
    }
    return isPressed(this.keyIndex);
  }


  public void triggerEvent() {
    MinecraftForge.EVENT_BUS.post(new KeyEvent(this));
  }


  public KeyBind setIsMinecraftBind() {
    this.isMinecraftBind = true;
    return this;
  }


  public boolean isMinecraftBind() {
    return this.isMinecraftBind;
  }


  public boolean equals(Object obj) {
    if (obj instanceof KeyBind) {

      KeyBind bind = (KeyBind)obj;
      return (bind.keyIndex == this.keyIndex && bind.holdShift == this.holdShift && bind.holdCtrl == this.holdCtrl && bind.holdAlt == this.holdAlt && bind.ignoreHold == this.ignoreHold);
    } 
    return false;
  }


  @SideOnly(Side.CLIENT)
  public static boolean isPressed(int key) {
    if (key < 0)
    {
      return Mouse.isButtonDown(key + 100);
    }
    return Keyboard.isKeyDown(key);
  }


  @SideOnly(Side.CLIENT)
  public static KeyBind fromMinecraftKeyBinding(KeyBinding bind) {
    return new KeyBind(toLegacyKeyIndex(bind.getKey()), false, false, false, true).setIsMinecraftBind();
  }


  @SideOnly(Side.CLIENT)
  public static int toLegacyKeyIndex(InputMappings.Input input) {
    if (input.getType() == InputMappings.Type.MOUSE)
    {
      return input.getKeyCode() - 100;
    }
    return glfwToLegacyKey(input.getKeyCode());
  }


  @SideOnly(Side.CLIENT)
  public static int glfwToLegacyKey(int key) {
    switch (key) {
      case GLFW.GLFW_KEY_ESCAPE: return 1;
      case GLFW.GLFW_KEY_1: return 2;
      case GLFW.GLFW_KEY_2: return 3;
      case GLFW.GLFW_KEY_3: return 4;
      case GLFW.GLFW_KEY_4: return 5;
      case GLFW.GLFW_KEY_5: return 6;
      case GLFW.GLFW_KEY_6: return 7;
      case GLFW.GLFW_KEY_7: return 8;
      case GLFW.GLFW_KEY_8: return 9;
      case GLFW.GLFW_KEY_9: return 10;
      case GLFW.GLFW_KEY_0: return 11;
      case GLFW.GLFW_KEY_MINUS: return 12;
      case GLFW.GLFW_KEY_EQUAL: return 13;
      case GLFW.GLFW_KEY_BACKSPACE: return 14;
      case GLFW.GLFW_KEY_TAB: return 15;
      case GLFW.GLFW_KEY_Q: return 16;
      case GLFW.GLFW_KEY_W: return 17;
      case GLFW.GLFW_KEY_E: return 18;
      case GLFW.GLFW_KEY_R: return 19;
      case GLFW.GLFW_KEY_T: return 20;
      case GLFW.GLFW_KEY_Y: return 21;
      case GLFW.GLFW_KEY_U: return 22;
      case GLFW.GLFW_KEY_I: return 23;
      case GLFW.GLFW_KEY_O: return 24;
      case GLFW.GLFW_KEY_P: return 25;
      case GLFW.GLFW_KEY_LEFT_BRACKET: return 26;
      case GLFW.GLFW_KEY_RIGHT_BRACKET: return 27;
      case GLFW.GLFW_KEY_ENTER: return 28;
      case GLFW.GLFW_KEY_LEFT_CONTROL: return 29;
      case GLFW.GLFW_KEY_A: return 30;
      case GLFW.GLFW_KEY_S: return 31;
      case GLFW.GLFW_KEY_D: return 32;
      case GLFW.GLFW_KEY_F: return 33;
      case GLFW.GLFW_KEY_G: return 34;
      case GLFW.GLFW_KEY_H: return 35;
      case GLFW.GLFW_KEY_J: return 36;
      case GLFW.GLFW_KEY_K: return 37;
      case GLFW.GLFW_KEY_L: return 38;
      case GLFW.GLFW_KEY_SEMICOLON: return 39;
      case GLFW.GLFW_KEY_APOSTROPHE: return 40;
      case GLFW.GLFW_KEY_GRAVE_ACCENT: return 41;
      case GLFW.GLFW_KEY_LEFT_SHIFT: return 42;
      case GLFW.GLFW_KEY_BACKSLASH: return 43;
      case GLFW.GLFW_KEY_Z: return 44;
      case GLFW.GLFW_KEY_X: return 45;
      case GLFW.GLFW_KEY_C: return 46;
      case GLFW.GLFW_KEY_V: return 47;
      case GLFW.GLFW_KEY_B: return 48;
      case GLFW.GLFW_KEY_N: return 49;
      case GLFW.GLFW_KEY_M: return 50;
      case GLFW.GLFW_KEY_COMMA: return 51;
      case GLFW.GLFW_KEY_PERIOD: return 52;
      case GLFW.GLFW_KEY_SLASH: return 53;
      case GLFW.GLFW_KEY_RIGHT_SHIFT: return 54;
      case GLFW.GLFW_KEY_KP_MULTIPLY: return 55;
      case GLFW.GLFW_KEY_LEFT_ALT: return 56;
      case GLFW.GLFW_KEY_SPACE: return 57;
      case GLFW.GLFW_KEY_CAPS_LOCK: return 58;
      case GLFW.GLFW_KEY_F1: return 59;
      case GLFW.GLFW_KEY_F2: return 60;
      case GLFW.GLFW_KEY_F3: return 61;
      case GLFW.GLFW_KEY_F4: return 62;
      case GLFW.GLFW_KEY_F5: return 63;
      case GLFW.GLFW_KEY_F6: return 64;
      case GLFW.GLFW_KEY_F7: return 65;
      case GLFW.GLFW_KEY_F8: return 66;
      case GLFW.GLFW_KEY_F9: return 67;
      case GLFW.GLFW_KEY_F10: return 68;
      case GLFW.GLFW_KEY_F11: return 87;
      case GLFW.GLFW_KEY_F12: return 88;
      case GLFW.GLFW_KEY_RIGHT_CONTROL: return 157;
      case GLFW.GLFW_KEY_RIGHT_ALT: return 184;
      case GLFW.GLFW_KEY_UP: return 200;
      case GLFW.GLFW_KEY_LEFT: return 203;
      case GLFW.GLFW_KEY_RIGHT: return 205;
      case GLFW.GLFW_KEY_DOWN: return 208;
      case GLFW.GLFW_KEY_DELETE: return 211;
      case GLFW.GLFW_KEY_LEFT_SUPER: return 219;
      case GLFW.GLFW_KEY_RIGHT_SUPER: return 220;
      default: return key;
    }
  }


  public boolean isPressed() {
    return this.pressed;
  }


  public String serialize() {
    StringBuilder sb = new StringBuilder();

    sb.append(this.keyIndex);

    if (this.holdShift)
    {
      sb.append(":SHIFT");
    }
    if (this.holdCtrl)
    {
      sb.append(":CTRL");
    }
    if (this.holdAlt)
    {
      sb.append(":ALT");
    }
    return sb.toString();
  }


  public void deserialize(String s) {
    String[] strings = s.split(":");

    try {
      this.keyIndex = Integer.parseInt(strings[0].trim());
      this.holdShift = s.contains("SHIFT");
      this.holdCtrl = s.contains("CTRL");
      this.holdAlt = s.contains("ALT");
    }
    catch (NumberFormatException numberFormatException) {}
  }
}
