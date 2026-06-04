package net.minecraft.item.crafting;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class FurnaceRecipes {
  private static final FurnaceRecipes INSTANCE = new FurnaceRecipes();

  private FurnaceRecipes() {}

  public static FurnaceRecipes instance() {
    return INSTANCE;
  }

  public void addSmelting(Item input, ItemStack output, float experience) {}
}
