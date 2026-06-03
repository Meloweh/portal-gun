package me.ichun.mods.ichunutil.common.module.update;

import java.util.TreeSet;

public class UpdateChecker {
  private static final TreeSet<ModVersionInfo> registeredMods = new TreeSet<>();

  public static TreeSet<ModVersionInfo> getModsWithUpdates() {
    return new TreeSet<>();
  }

  public static void registerMod(ModVersionInfo info) {
    registeredMods.add(info);
  }

  public static boolean hasCheckedForUpdates() {
    return true;
  }

  public static void serverStarted() {
  }

  public static class ModVersionInfo implements Comparable<ModVersionInfo> {
    public final String modName;
    public final String mcVersion;
    public final String modVersion;
    public final boolean isModClientOnly;
    public String modVersionNew;

    public ModVersionInfo(String modName, String mcVersion, String modVersion, boolean isModClientOnly) {
      this.modName = modName;
      this.mcVersion = mcVersion;
      this.modVersion = modVersion;
      this.isModClientOnly = isModClientOnly;
    }

    public boolean equals(Object o) {
      return o instanceof ModVersionInfo && ((ModVersionInfo)o).modName.equals(this.modName);
    }

    public int compareTo(ModVersionInfo o) {
      return this.modName.compareTo(o.modName);
    }
  }
}
