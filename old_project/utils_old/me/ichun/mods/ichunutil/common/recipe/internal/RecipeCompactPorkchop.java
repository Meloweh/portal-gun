/*    */ package me.ichun.mods.ichunutil.common.recipe.internal;
/*    */ 
/*    */ import com.google.gson.JsonObject;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.recipe.ConditionalRecipe;
/*    */ import net.minecraft.item.crafting.IRecipe;
/*    */ import net.minecraftforge.common.crafting.IRecipeFactory;
/*    */ import net.minecraftforge.common.crafting.JsonContext;
/*    */ 
/*    */ 
/*    */ public class RecipeCompactPorkchop
/*    */   implements IRecipeFactory
/*    */ {
/*    */   public IRecipe parse(JsonContext context, JsonObject json) {
/* 15 */     return (IRecipe)ConditionalRecipe.defaultParserWithCondition(() -> (iChunUtil.config.enableCompactPorkchop == 1), context, json);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/recipe/internal/RecipeCompactPorkchop.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */