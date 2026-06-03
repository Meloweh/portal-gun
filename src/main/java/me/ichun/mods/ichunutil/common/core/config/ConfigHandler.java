package me.ichun.mods.ichunutil.common.core.config;

import java.util.TreeSet;
import net.minecraftforge.common.config.Configuration;

public class ConfigHandler {
  public static TreeSet<ConfigBase> configs = new TreeSet<>();
  public static Configuration configKeybind;

  public static <T extends ConfigBase> T registerConfig(T config) {
    configs.add(config);
    config.read();
    config.storeSession();
    return config;
  }
}
