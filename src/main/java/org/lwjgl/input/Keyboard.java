package org.lwjgl.input;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class Keyboard {
  private Keyboard() {}

  public static boolean isKeyDown(int key) {
    long window = getWindowHandle();
    if (window == 0L) {
      return false;
    }
    int glfwKey = toGlfwKey(key);
    if (glfwKey == -1) {
      return false;
    }
    return GLFW.glfwGetKey(window, glfwKey) == GLFW.GLFW_PRESS;
  }

  private static long getWindowHandle() {
    try {
      return Minecraft.getInstance().mainWindow.getHandle();
    }
    catch (Throwable ignored) {
      return 0L;
    }
  }

  private static int toGlfwKey(int key) {
    switch (key) {
      case 1: return GLFW.GLFW_KEY_ESCAPE;
      case 2: return GLFW.GLFW_KEY_1;
      case 3: return GLFW.GLFW_KEY_2;
      case 4: return GLFW.GLFW_KEY_3;
      case 5: return GLFW.GLFW_KEY_4;
      case 6: return GLFW.GLFW_KEY_5;
      case 7: return GLFW.GLFW_KEY_6;
      case 8: return GLFW.GLFW_KEY_7;
      case 9: return GLFW.GLFW_KEY_8;
      case 10: return GLFW.GLFW_KEY_9;
      case 11: return GLFW.GLFW_KEY_0;
      case 12: return GLFW.GLFW_KEY_MINUS;
      case 13: return GLFW.GLFW_KEY_EQUAL;
      case 14: return GLFW.GLFW_KEY_BACKSPACE;
      case 15: return GLFW.GLFW_KEY_TAB;
      case 16: return GLFW.GLFW_KEY_Q;
      case 17: return GLFW.GLFW_KEY_W;
      case 18: return GLFW.GLFW_KEY_E;
      case 19: return GLFW.GLFW_KEY_R;
      case 20: return GLFW.GLFW_KEY_T;
      case 21: return GLFW.GLFW_KEY_Y;
      case 22: return GLFW.GLFW_KEY_U;
      case 23: return GLFW.GLFW_KEY_I;
      case 24: return GLFW.GLFW_KEY_O;
      case 25: return GLFW.GLFW_KEY_P;
      case 26: return GLFW.GLFW_KEY_LEFT_BRACKET;
      case 27: return GLFW.GLFW_KEY_RIGHT_BRACKET;
      case 28: return GLFW.GLFW_KEY_ENTER;
      case 29: return GLFW.GLFW_KEY_LEFT_CONTROL;
      case 30: return GLFW.GLFW_KEY_A;
      case 31: return GLFW.GLFW_KEY_S;
      case 32: return GLFW.GLFW_KEY_D;
      case 33: return GLFW.GLFW_KEY_F;
      case 34: return GLFW.GLFW_KEY_G;
      case 35: return GLFW.GLFW_KEY_H;
      case 36: return GLFW.GLFW_KEY_J;
      case 37: return GLFW.GLFW_KEY_K;
      case 38: return GLFW.GLFW_KEY_L;
      case 39: return GLFW.GLFW_KEY_SEMICOLON;
      case 40: return GLFW.GLFW_KEY_APOSTROPHE;
      case 41: return GLFW.GLFW_KEY_GRAVE_ACCENT;
      case 42: return GLFW.GLFW_KEY_LEFT_SHIFT;
      case 43: return GLFW.GLFW_KEY_BACKSLASH;
      case 44: return GLFW.GLFW_KEY_Z;
      case 45: return GLFW.GLFW_KEY_X;
      case 46: return GLFW.GLFW_KEY_C;
      case 47: return GLFW.GLFW_KEY_V;
      case 48: return GLFW.GLFW_KEY_B;
      case 49: return GLFW.GLFW_KEY_N;
      case 50: return GLFW.GLFW_KEY_M;
      case 51: return GLFW.GLFW_KEY_COMMA;
      case 52: return GLFW.GLFW_KEY_PERIOD;
      case 53: return GLFW.GLFW_KEY_SLASH;
      case 54: return GLFW.GLFW_KEY_RIGHT_SHIFT;
      case 55: return GLFW.GLFW_KEY_KP_MULTIPLY;
      case 56: return GLFW.GLFW_KEY_LEFT_ALT;
      case 57: return GLFW.GLFW_KEY_SPACE;
      case 58: return GLFW.GLFW_KEY_CAPS_LOCK;
      case 59: return GLFW.GLFW_KEY_F1;
      case 60: return GLFW.GLFW_KEY_F2;
      case 61: return GLFW.GLFW_KEY_F3;
      case 62: return GLFW.GLFW_KEY_F4;
      case 63: return GLFW.GLFW_KEY_F5;
      case 64: return GLFW.GLFW_KEY_F6;
      case 65: return GLFW.GLFW_KEY_F7;
      case 66: return GLFW.GLFW_KEY_F8;
      case 67: return GLFW.GLFW_KEY_F9;
      case 68: return GLFW.GLFW_KEY_F10;
      case 87: return GLFW.GLFW_KEY_F11;
      case 88: return GLFW.GLFW_KEY_F12;
      case 157: return GLFW.GLFW_KEY_RIGHT_CONTROL;
      case 184: return GLFW.GLFW_KEY_RIGHT_ALT;
      case 200: return GLFW.GLFW_KEY_UP;
      case 203: return GLFW.GLFW_KEY_LEFT;
      case 205: return GLFW.GLFW_KEY_RIGHT;
      case 208: return GLFW.GLFW_KEY_DOWN;
      case 211: return GLFW.GLFW_KEY_DELETE;
      case 219: return GLFW.GLFW_KEY_LEFT_SUPER;
      case 220: return GLFW.GLFW_KEY_RIGHT_SUPER;
      default: return -1;
    }
  }
}
