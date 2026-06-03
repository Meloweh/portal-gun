/*     */ package me.ichun.mods.ichunutil.common.recipe;
/*     */ 
/*     */ import com.google.common.collect.Maps;
/*     */ import com.google.common.collect.Sets;
/*     */ import com.google.gson.JsonArray;
/*     */ import com.google.gson.JsonElement;
/*     */ import com.google.gson.JsonObject;
/*     */ import com.google.gson.JsonSyntaxException;
/*     */ import java.util.Map;
/*     */ import java.util.Set;
/*     */ import java.util.function.BooleanSupplier;
/*     */ import net.minecraft.inventory.InventoryCrafting;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.item.crafting.Ingredient;
/*     */ import net.minecraft.item.crafting.ShapedRecipes;
/*     */ import net.minecraft.util.JsonUtils;
/*     */ import net.minecraft.util.NonNullList;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.common.crafting.CraftingHelper;
/*     */ import net.minecraftforge.common.crafting.JsonContext;
/*     */ 
/*     */ 
/*     */ public class ConditionalRecipe
/*     */   extends ShapedRecipes
/*     */ {
/*     */   private final BooleanSupplier isConditionMet;
/*     */   
/*     */   public ConditionalRecipe(BooleanSupplier isConditionMet, String group, int width, int height, NonNullList<Ingredient> ingredients, ItemStack result) {
/*  29 */     super(group, width, height, ingredients, result);
/*  30 */     this.isConditionMet = isConditionMet;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_77569_a(InventoryCrafting inv, World worldIn) {
/*  36 */     return (this.isConditionMet.getAsBoolean() && super.func_77569_a(inv, worldIn));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_194133_a(int width, int height) {
/*  42 */     return (this.isConditionMet.getAsBoolean() && super.func_194133_a(width, height));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static ConditionalRecipe defaultParserWithCondition(BooleanSupplier condition, JsonContext context, JsonObject json) {
/*  53 */     String group = JsonUtils.func_151219_a(json, "group", "");
/*     */ 
/*     */ 
/*     */     
/*  57 */     Map<Character, Ingredient> ingMap = Maps.newHashMap();
/*  58 */     for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)JsonUtils.func_152754_s(json, "key").entrySet()) {
/*     */       
/*  60 */       if (((String)entry.getKey()).length() != 1)
/*  61 */         throw new JsonSyntaxException("Invalid key entry: '" + (String)entry.getKey() + "' is an invalid symbol (must be 1 character only)."); 
/*  62 */       if (" ".equals(entry.getKey())) {
/*  63 */         throw new JsonSyntaxException("Invalid key entry: ' ' is a reserved symbol.");
/*     */       }
/*  65 */       ingMap.put(Character.valueOf(((String)entry.getKey()).toCharArray()[0]), CraftingHelper.getIngredient(entry.getValue(), context));
/*     */     } 
/*  67 */     ingMap.put(Character.valueOf(' '), Ingredient.field_193370_a);
/*     */     
/*  69 */     JsonArray patternJ = JsonUtils.func_151214_t(json, "pattern");
/*     */     
/*  71 */     if (patternJ.size() == 0)
/*  72 */       throw new JsonSyntaxException("Invalid pattern: empty pattern not allowed"); 
/*  73 */     if (patternJ.size() > 3) {
/*  74 */       throw new JsonSyntaxException("Invalid pattern: too many rows, 3 is maximum");
/*     */     }
/*  76 */     String[] pattern = new String[patternJ.size()];
/*  77 */     for (int x = 0; x < pattern.length; x++) {
/*     */       
/*  79 */       String line = JsonUtils.func_151206_a(patternJ.get(x), "pattern[" + x + "]");
/*  80 */       if (line.length() > 3)
/*  81 */         throw new JsonSyntaxException("Invalid pattern: too many columns, 3 is maximum"); 
/*  82 */       if (x > 0 && pattern[0].length() != line.length())
/*  83 */         throw new JsonSyntaxException("Invalid pattern: each row must be the same width"); 
/*  84 */       pattern[x] = line;
/*     */     } 
/*     */     
/*  87 */     NonNullList<Ingredient> input = NonNullList.func_191197_a(pattern[0].length() * pattern.length, Ingredient.field_193370_a);
/*  88 */     Set<Character> keys = Sets.newHashSet(ingMap.keySet());
/*  89 */     keys.remove(Character.valueOf(' '));
/*     */     
/*  91 */     int i = 0;
/*  92 */     for (String line : pattern) {
/*     */       
/*  94 */       for (char chr : line.toCharArray()) {
/*     */         
/*  96 */         Ingredient ing = ingMap.get(Character.valueOf(chr));
/*  97 */         if (ing == null)
/*  98 */           throw new JsonSyntaxException("Pattern references symbol '" + chr + "' but it's not defined in the key"); 
/*  99 */         input.set(i++, ing);
/* 100 */         keys.remove(Character.valueOf(chr));
/*     */       } 
/*     */     } 
/*     */     
/* 104 */     if (!keys.isEmpty()) {
/* 105 */       throw new JsonSyntaxException("Key defines symbols that aren't used in pattern: " + keys);
/*     */     }
/* 107 */     ItemStack result = CraftingHelper.getItemStack(JsonUtils.func_152754_s(json, "result"), context);
/* 108 */     return new ConditionalRecipe(condition, group, pattern[0].length(), pattern.length, input, result);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/recipe/ConditionalRecipe.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */