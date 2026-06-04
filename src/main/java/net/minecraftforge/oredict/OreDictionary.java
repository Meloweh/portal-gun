package net.minecraftforge.oredict;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class OreDictionary {
  private static final Map<String, List<ItemStack>> ORES = new HashMap<>();

  private OreDictionary() {}

  public static List<ItemStack> getOres(String name) {
    List<ItemStack> ores = ORES.get(name);
    return ores == null ? new ArrayList<>() : new ArrayList<>(ores);
  }

  public static void registerOre(String name, Item item) {
    registerOre(name, new ItemStack(item));
  }

  public static void registerOre(String name, ItemStack stack) {
    ORES.computeIfAbsent(name, ignored -> new ArrayList<>()).add(stack.copy());
  }
}
