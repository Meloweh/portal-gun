package me.ichun.mods.ichunutil.common.core.config;

import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;

public class GenericModGuiFactory implements IModGuiFactory {
  public void initialize(Minecraft minecraftInstance) {
  }

  public boolean hasConfigGui() {
    return false;
  }

  public GuiScreen createConfigGui(GuiScreen parentScreen) {
    return parentScreen;
  }

  public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
    return null;
  }
}
