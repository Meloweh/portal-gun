package org.lwjgl.input;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class Mouse {
  private Mouse() {}

  public static boolean isButtonDown(int button) {
    try {
      long window = Minecraft.getInstance().mainWindow.getHandle();
      return GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;
    }
    catch (Throwable ignored) {
      return false;
    }
  }
}
