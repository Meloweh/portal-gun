package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;

public class ScaledResolution {
  private final Minecraft mc;

  public ScaledResolution(Minecraft mc) {
    this.mc = mc;
  }

  public int getScaledWidth() {
    try {
      return this.mc.mainWindow.getScaledWidth();
    }
    catch (Throwable ignored) {
      return this.mc.mainWindow.getFramebufferWidth();
    }
  }

  public int getScaledHeight() {
    try {
      return this.mc.mainWindow.getScaledHeight();
    }
    catch (Throwable ignored) {
      return this.mc.mainWindow.getFramebufferHeight();
    }
  }

  public double getScaledWidth_double() {
    return getScaledWidth();
  }

  public double getScaledHeight_double() {
    return getScaledHeight();
  }
}
