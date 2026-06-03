/*    */ package me.ichun.mods.ichunutil.common.recipe;
/*    */ 
/*    */ import com.google.gson.JsonObject;
/*    */ import it.unimi.dsi.fastutil.ints.IntList;
/*    */ import it.unimi.dsi.fastutil.ints.IntLists;
/*    */ import java.util.Objects;
/*    */ import java.util.function.BooleanSupplier;
/*    */ import javax.annotation.Nonnull;
/*    */ import javax.annotation.Nullable;
/*    */ import net.minecraft.client.util.RecipeItemHelper;
/*    */ import net.minecraft.item.Item;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraft.item.crafting.Ingredient;
/*    */ import net.minecraft.util.JsonUtils;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraftforge.common.crafting.JsonContext;
/*    */ import net.minecraftforge.fml.common.registry.ForgeRegistries;
/*    */ 
/*    */ public class ConditionalIngredient
/*    */   extends Ingredient
/*    */ {
/*    */   private final BooleanSupplier isConditionMet;
/*    */   private final ItemStack stackConditionMet;
/*    */   private final ItemStack stackConditionNotMet;
/*    */   private IntList packedConditionMet;
/*    */   private IntList packedConditionNotMet;
/*    */   
/*    */   public ConditionalIngredient(BooleanSupplier isConditionMet, ItemStack stackConditionMet, ItemStack stackConditionNotMet) {
/* 29 */     super(new ItemStack[0]);
/* 30 */     this.isConditionMet = isConditionMet;
/* 31 */     this.stackConditionMet = stackConditionMet;
/* 32 */     this.stackConditionNotMet = stackConditionNotMet;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean apply(@Nullable ItemStack input) {
/* 37 */     if (input == null)
/* 38 */       return false; 
/* 39 */     ItemStack itemStack = this.isConditionMet.getAsBoolean() ? this.stackConditionMet : this.stackConditionNotMet;
/* 40 */     if (itemStack.func_77973_b() == input.func_77973_b()) {
/*    */       
/* 42 */       int i = itemStack.func_77960_j();
/*    */       
/* 44 */       if (i == 32767 || i == input.func_77960_j())
/*    */       {
/* 46 */         return true;
/*    */       }
/*    */     } 
/* 49 */     return false;
/*    */   }
/*    */ 
/*    */   
/*    */   @Nonnull
/*    */   public ItemStack[] func_193365_a() {
/* 55 */     return new ItemStack[] { this.isConditionMet.getAsBoolean() ? this.stackConditionMet : this.stackConditionNotMet };
/*    */   }
/*    */ 
/*    */   
/*    */   @Nonnull
/*    */   public IntList func_194139_b() {
/* 61 */     boolean normal = this.isConditionMet.getAsBoolean();
/* 62 */     IntList validStacks = normal ? this.packedConditionMet : this.packedConditionNotMet;
/* 63 */     if (validStacks == null) {
/*    */       
/* 65 */       validStacks = IntLists.singleton(RecipeItemHelper.func_194113_b(normal ? this.stackConditionMet : this.stackConditionNotMet));
/* 66 */       if (normal) {
/* 67 */         this.packedConditionMet = validStacks;
/*    */       } else {
/* 69 */         this.packedConditionNotMet = validStacks;
/*    */       } 
/* 71 */     }  return validStacks;
/*    */   }
/*    */ 
/*    */   
/*    */   protected void invalidate() {
/* 76 */     super.invalidate();
/* 77 */     this.packedConditionMet = null;
/* 78 */     this.packedConditionNotMet = null;
/*    */   }
/*    */   
/*    */   public static ItemStack parseItemStack(JsonObject json, String identifier) {
/* 82 */     ResourceLocation normal = new ResourceLocation(JsonUtils.func_151200_h(json, identifier));
/* 83 */     return new ItemStack((Item)Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(normal)), JsonUtils.func_151208_a(json, identifier + "Count", 1), JsonUtils.func_151208_a(json, identifier + "Data", 0));
/*    */   }
/*    */ 
/*    */   
/*    */   public static ConditionalIngredient parseWithCondition(BooleanSupplier condition, JsonContext context, JsonObject json) {
/* 88 */     ItemStack stackMet = parseItemStack(json, "met");
/* 89 */     ItemStack stackNotMet = parseItemStack(json, "notmet");
/* 90 */     return new ConditionalIngredient(condition, stackMet, stackNotMet);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/recipe/ConditionalIngredient.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */