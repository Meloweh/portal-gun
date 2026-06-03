package me.ichun.mods.ichunutil.common.core.config;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import me.ichun.mods.ichunutil.client.keybind.KeyBind;
import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
import me.ichun.mods.ichunutil.common.core.config.annotations.IntBool;
import me.ichun.mods.ichunutil.common.core.config.annotations.IntMinMax;
import me.ichun.mods.ichunutil.common.iChunUtil;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.FMLCommonHandler;

public abstract class ConfigBase implements Comparable<ConfigBase> {
  private final Configuration config;
  private boolean setup;
  public final HashSet<String> propsToReveal = new HashSet<>();

  public ConfigBase(File file) {
    this.config = new Configuration(file);
    this.config.load();
  }

  public int compareTo(ConfigBase cfg) {
    return getModName().compareTo(cfg.getModName());
  }

  public boolean equals(Object o) {
    return o != null && o.getClass() == getClass();
  }

  public void read() {
    readFields(false);
  }

  public void readFields(boolean write) {
    for (Field field : getClass().getDeclaredFields()) {
      field.setAccessible(true);
      if (!Modifier.isTransient(field.getModifiers()) && field.isAnnotationPresent(ConfigProp.class)) {
        readProperty(field, write);
      }
    }
  }

  public void readProperty(Field field, boolean write) {
    ConfigProp propInfo = field.getAnnotation(ConfigProp.class);
    if ((propInfo.hidden() && !this.propsToReveal.contains(field.getName())) || (propInfo.side().isClient() && FMLCommonHandler.instance().getSide().isServer())) {
      return;
    }
    String category = !propInfo.module().isEmpty() ? "module." + propInfo.module() + "." + propInfo.category() : propInfo.category();
    String comment = propInfo.comment().equals("undefined") ? "" : propInfo.comment();
    try {
      Class<?> clz = field.getType();
      if (clz.equals(int.class)) {
        int min = Integer.MIN_VALUE;
        int max = Integer.MAX_VALUE;
        if (field.isAnnotationPresent(IntMinMax.class)) {
          IntMinMax minMax = field.getAnnotation(IntMinMax.class);
          min = minMax.min();
          max = minMax.max();
        } else if (field.isAnnotationPresent(IntBool.class)) {
          min = 0;
          max = 1;
        }
        if (write) {
          this.config.get(category, field.getName(), field.getInt(this)).set(field.getInt(this));
        } else {
          field.set(this, this.config.getInt(field.getName(), category, field.getInt(this), min, max, comment));
        }
      } else if (clz.equals(String.class)) {
        if (write) {
          this.config.get(category, field.getName(), (String)field.get(this)).set((String)field.get(this));
        } else {
          field.set(this, this.config.getString(field.getName(), category, (String)field.get(this), comment));
        }
      } else if (clz.equals(KeyBind.class) && ConfigHandler.configKeybind != null) {
        KeyBind bind = (KeyBind)field.get(this);
        if (write) {
          ConfigHandler.configKeybind.get("keybinds", getModId().toLowerCase() + "." + field.getName(), bind.serialize()).set(bind.serialize());
        } else {
          bind.deserialize(ConfigHandler.configKeybind.getString(getModId().toLowerCase() + "." + field.getName(), "keybinds", bind.serialize(), comment));
          field.set(this, iChunUtil.proxy.registerKeyBind(bind, null));
        }
      }
    } catch (Exception e) {
      iChunUtil.LOGGER.warn("Failed reading config field " + field.getName() + " for " + getModName());
    }
  }

  public void storeSession() {
  }

  public void resetSession() {
  }

  public void onReceiveSession() {
  }

  public void onSessionChange(Field field, Object original) {
  }

  public void enterConfigScreen() {
  }

  public void exitConfigScreen() {
  }

  public void reveal(String... toReveal) {
    boolean add = false;
    for (String s : toReveal) {
      add = this.propsToReveal.add(s) || add;
    }
    if (add) {
      read();
      save();
    }
  }

  public void onConfigChange(Field field, Object original) {
  }

  public void setup() {
    this.setup = true;
    save(false);
  }

  public void save(boolean readFields) {
    if (readFields) {
      readFields(true);
    }
    if (this.config.hasChanged()) {
      this.config.save();
    }
    if (ConfigHandler.configKeybind != null && ConfigHandler.configKeybind.hasChanged()) {
      ConfigHandler.configKeybind.save();
    }
  }

  public void save() {
    save(true);
  }

  public boolean hasSetup() {
    return this.setup;
  }

  public abstract String getModId();

  public abstract String getModName();
}
