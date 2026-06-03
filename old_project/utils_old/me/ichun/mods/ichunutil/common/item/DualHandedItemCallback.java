/*    */ package me.ichun.mods.ichunutil.common.item;
/*    */ 
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.item.ItemStack;
/*    */ 
/*    */ public class DualHandedItemCallback
/*    */ {
/*  8 */   public static final DualHandedItemCallback DEFAULT = new DualHandedItemCallback();
/*    */   
/* 10 */   public boolean isItemDualHanded(ItemStack is) { return true; }
/* 11 */   public boolean canItemBeUsed(ItemStack is, EntityLivingBase ent) { return true; } public boolean shouldItemBeHeldLikeBow(ItemStack is, EntityLivingBase ent) {
/* 12 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/item/DualHandedItemCallback.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */