/*    */ package me.ichun.mods.ichunutil.common.item;
/*    */ 
/*    */ import java.util.HashMap;
/*    */ import java.util.Map;
/*    */ import javax.annotation.Nonnull;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.item.Item;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraft.util.EnumHand;
/*    */ import net.minecraft.util.EnumHandSide;
/*    */ 
/*    */ 
/*    */ public class ItemHandler
/*    */ {
/* 15 */   public static HashMap<Class<? extends Item>, DualHandedItemCallback> dualHandedItems = new HashMap<>();
/*    */ 
/*    */ 
/*    */   
/*    */   public static void registerDualHandedItem(@Nonnull Class<? extends Item> clz, DualHandedItemCallback itemCallback) {
/* 20 */     dualHandedItems.put(clz, (itemCallback != null) ? itemCallback : DualHandedItemCallback.DEFAULT);
/*    */   }
/*    */ 
/*    */   
/*    */   public static void registerDualHandedItem(@Nonnull Class<? extends Item> clz) {
/* 25 */     registerDualHandedItem(clz, null);
/*    */   }
/*    */ 
/*    */   
/*    */   public static DualHandedItemCallback getDualHandedItemCallback(ItemStack is) {
/* 30 */     for (Map.Entry<Class<? extends Item>, DualHandedItemCallback> e : dualHandedItems.entrySet()) {
/*    */       
/* 32 */       if (((Class)e.getKey()).isInstance(is.func_77973_b()))
/*    */       {
/* 34 */         return e.getValue();
/*    */       }
/*    */     } 
/* 37 */     return DualHandedItemCallback.DEFAULT;
/*    */   }
/*    */ 
/*    */   
/*    */   public static boolean isItemDualHanded(ItemStack is) {
/* 42 */     if (is.func_190926_b())
/*    */     {
/* 44 */       return false;
/*    */     }
/* 46 */     for (Map.Entry<Class<? extends Item>, DualHandedItemCallback> e : dualHandedItems.entrySet()) {
/*    */       
/* 48 */       if (((Class)e.getKey()).isInstance(is.func_77973_b()))
/*    */       {
/* 50 */         return ((DualHandedItemCallback)e.getValue()).isItemDualHanded(is);
/*    */       }
/*    */     } 
/* 53 */     return false;
/*    */   }
/*    */ 
/*    */   
/*    */   public static boolean canItemBeUsed(EntityLivingBase living, ItemStack is) {
/* 58 */     return (is != null && (!isItemDualHanded(is) || (getDualHandedItemCallback(is).canItemBeUsed(is, living) && ((living.func_184586_b(EnumHand.MAIN_HAND) == is && living.func_184586_b(EnumHand.OFF_HAND).func_190926_b()) || (living.func_184586_b(EnumHand.OFF_HAND) == is && living.func_184586_b(EnumHand.MAIN_HAND).func_190926_b())))));
/*    */   }
/*    */   
/*    */   @Nonnull
/*    */   public static ItemStack getUsableDualHandedItem(EntityLivingBase living) {
/* 63 */     ItemStack is = living.func_184586_b(EnumHand.MAIN_HAND);
/* 64 */     if (isItemDualHanded(is) && canItemBeUsed(living, is))
/*    */     {
/* 66 */       return is;
/*    */     }
/* 68 */     is = living.func_184586_b(EnumHand.OFF_HAND);
/* 69 */     if (isItemDualHanded(is) && canItemBeUsed(living, is))
/*    */     {
/* 71 */       return is;
/*    */     }
/* 73 */     return ItemStack.field_190927_a;
/*    */   }
/*    */ 
/*    */   
/*    */   public static EnumHandSide getHandSide(EntityLivingBase living, ItemStack is) {
/* 78 */     return (living.func_184586_b(EnumHand.OFF_HAND) == is) ? living.func_184591_cq().func_188468_a() : living.func_184591_cq();
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/item/ItemHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */