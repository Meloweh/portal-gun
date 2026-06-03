/*     */ package me.ichun.mods.ichunutil.client.render.item;
/*     */ 
/*     */ import java.util.HashSet;
/*     */ import javax.annotation.Nullable;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.entity.EntityPlayerSP;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.EnumHandSide;
/*     */ import net.minecraftforge.client.event.RenderSpecificHandEvent;
/*     */ 
/*     */ 
/*     */ public class ItemRenderingHelper
/*     */ {
/*     */   public static int lastThirdPersonView;
/*  20 */   public static HashSet<SwingProofHandler> swingProofItems = new HashSet<>();
/*     */   
/*     */   private static int prevCurItem;
/*     */   
/*     */   private static boolean currentItemIsSwingProof;
/*     */   
/*     */   private static boolean hasShownItemName;
/*     */   public static int dualHandedAnimationRight;
/*     */   public static int dualHandedAnimationLeft;
/*     */   public static int prevDualHandedAnimationRight;
/*     */   public static int prevDualHandedAnimationLeft;
/*  31 */   public static int dualHandedAnimationTime = 5;
/*     */ 
/*     */   
/*     */   public static class SwingProofHandler
/*     */   {
/*     */     public final Class<? extends Item> clz;
/*     */     
/*     */     @Nullable
/*     */     public final IItemEquippedHandler hnd;
/*     */     
/*     */     public SwingProofHandler(Class<? extends Item> clz, IItemEquippedHandler hnd) {
/*  42 */       this.clz = clz;
/*  43 */       this.hnd = hnd;
/*     */     }
/*     */ 
/*     */     
/*     */     public static interface IItemEquippedHandler
/*     */     {
/*     */       void handleEquip(EntityPlayerSP param2EntityPlayerSP, ItemStack param2ItemStack);
/*     */ 
/*     */       
/*     */       boolean hideName();
/*     */     }
/*     */     
/*     */     public boolean equals(Object o) {
/*  56 */       if (o instanceof SwingProofHandler) {
/*     */         
/*  58 */         SwingProofHandler swing = (SwingProofHandler)o;
/*  59 */         return (swing.clz == this.clz && swing.hnd.getClass() == this.hnd.getClass());
/*     */       } 
/*  61 */       return false;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static void handlePreRender(Minecraft mc) {
/*  67 */     if (mc.field_71439_g != null) {
/*     */       
/*  69 */       ItemStack currentInv = mc.field_71439_g.func_184614_ca();
/*  70 */       if (!currentInv.func_190926_b())
/*     */       {
/*  72 */         if (isItemSwingProof(currentInv.func_77973_b())) {
/*     */           
/*  74 */           mc.field_71442_b.func_78767_c();
/*  75 */           if (prevCurItem == mc.field_71439_g.field_71071_by.field_70461_c) {
/*     */             
/*  77 */             if (!currentItemIsSwingProof)
/*     */             {
/*  79 */               handleSwingProofItemEquip(mc.field_71439_g, currentInv);
/*     */             }
/*     */             
/*  82 */             if (currentInv.func_77973_b().shouldCauseReequipAnimation(currentInv, (mc.func_175597_ag()).field_187467_d, false))
/*     */             {
/*  84 */               (mc.func_175597_ag()).field_187467_d = currentInv;
/*     */             }
/*  86 */             if (mc.field_71456_v.field_92017_k == 0)
/*     */             {
/*  88 */               hasShownItemName = true;
/*     */             }
/*  90 */             if (hasShownItemName)
/*     */             {
/*  92 */               mc.field_71456_v.field_92017_k = 0;
/*     */             }
/*     */           } 
/*  95 */           if (mc.field_71439_g.field_184617_aD < 2)
/*     */           {
/*  97 */             mc.field_71460_t.field_78516_c.field_187469_f = 1.0F;
/*     */           }
/*  99 */           mc.field_71439_g.field_184617_aD = 10000;
/* 100 */           mc.field_71439_g.field_82175_bq = false;
/* 101 */           mc.field_71439_g.field_110158_av = 0;
/* 102 */           mc.field_71439_g.field_70733_aJ = 0.0F;
/*     */         } 
/*     */       }
/* 105 */       currentItemIsSwingProof = (!currentInv.func_190926_b() && isItemSwingProof(currentInv.func_77973_b()));
/* 106 */       if (prevCurItem != mc.field_71439_g.field_71071_by.field_70461_c) {
/*     */         
/* 108 */         if (mc.field_71439_g.field_71071_by.field_70461_c >= 0 && mc.field_71439_g.field_71071_by.field_70461_c <= 9 && mc.field_71460_t.field_78516_c.field_187469_f >= 1.0F)
/*     */         {
/* 110 */           prevCurItem = mc.field_71439_g.field_71071_by.field_70461_c;
/*     */         }
/* 112 */         currentItemIsSwingProof = false;
/* 113 */         hasShownItemName = false;
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onRenderSpecificHand(RenderSpecificHandEvent event) {
/* 120 */     if (event.getHand() == EnumHand.MAIN_HAND && event.getItemStack().func_190926_b()) {
/*     */       
/* 122 */       ItemStack is = (Minecraft.func_71410_x()).field_71439_g.func_184586_b(EnumHand.OFF_HAND);
/* 123 */       if (!is.func_190926_b() && ItemHandler.isItemDualHanded(is))
/*     */       {
/* 125 */         event.setCanceled(true);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void handlePlayerTick(Minecraft mc, EntityPlayer player) {
/* 132 */     boolean isRenderViewEntity = (mc.func_175606_aa() == player);
/* 133 */     if (isRenderViewEntity) {
/*     */       
/* 135 */       prevDualHandedAnimationLeft = dualHandedAnimationLeft;
/* 136 */       prevDualHandedAnimationRight = dualHandedAnimationRight;
/*     */       
/* 138 */       dualHandedAnimationRight++;
/* 139 */       dualHandedAnimationLeft++;
/* 140 */       dualHandedAnimationTime = 4;
/* 141 */       if (dualHandedAnimationRight > dualHandedAnimationTime)
/*     */       {
/* 143 */         dualHandedAnimationRight = dualHandedAnimationTime;
/*     */       }
/* 145 */       if (dualHandedAnimationLeft > dualHandedAnimationTime)
/*     */       {
/* 147 */         dualHandedAnimationLeft = dualHandedAnimationTime;
/*     */       }
/*     */     } 
/* 150 */     ItemStack is = player.func_184586_b(EnumHand.MAIN_HAND);
/* 151 */     if (!is.func_190926_b() && ItemHandler.isItemDualHanded(is) && ItemHandler.canItemBeUsed((EntityLivingBase)player, is)) {
/*     */       
/* 153 */       if (isRenderViewEntity)
/*     */       {
/* 155 */         if (player.func_184591_cq() == EnumHandSide.RIGHT) {
/*     */           
/* 157 */           dualHandedAnimationRight -= 2;
/* 158 */           if (dualHandedAnimationRight < 0)
/*     */           {
/* 160 */             dualHandedAnimationRight = 0;
/*     */           }
/*     */         }
/*     */         else {
/*     */           
/* 165 */           dualHandedAnimationLeft -= 2;
/* 166 */           if (dualHandedAnimationLeft < 0)
/*     */           {
/* 168 */             dualHandedAnimationLeft = 0;
/*     */           }
/*     */         } 
/*     */       }
/* 172 */       if (ItemHandler.getDualHandedItemCallback(is).shouldItemBeHeldLikeBow(is, (EntityLivingBase)player) && (player != mc.func_175606_aa() || mc.field_71474_y.field_74320_O != 0)) {
/*     */         
/* 174 */         if (player.func_184605_cv() <= 0)
/*     */         {
/* 176 */           player.func_184602_cy();
/* 177 */           player.func_184598_c(EnumHand.MAIN_HAND);
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 182 */         player.func_184602_cy();
/*     */       } 
/*     */     } 
/* 185 */     is = player.func_184586_b(EnumHand.OFF_HAND);
/* 186 */     if (!is.func_190926_b() && ItemHandler.isItemDualHanded(is) && ItemHandler.canItemBeUsed((EntityLivingBase)player, is)) {
/*     */       
/* 188 */       if (isRenderViewEntity)
/*     */       {
/* 190 */         if (player.func_184591_cq() == EnumHandSide.RIGHT) {
/*     */           
/* 192 */           dualHandedAnimationLeft -= 2;
/* 193 */           if (dualHandedAnimationLeft < 0)
/*     */           {
/* 195 */             dualHandedAnimationLeft = 0;
/*     */           }
/*     */         }
/*     */         else {
/*     */           
/* 200 */           dualHandedAnimationRight -= 2;
/* 201 */           if (dualHandedAnimationRight < 0)
/*     */           {
/* 203 */             dualHandedAnimationRight = 0;
/*     */           }
/*     */         } 
/*     */       }
/* 207 */       if (ItemHandler.getDualHandedItemCallback(is).shouldItemBeHeldLikeBow(is, (EntityLivingBase)player) && (player != mc.func_175606_aa() || mc.field_71474_y.field_74320_O != 0)) {
/*     */         
/* 209 */         if (player.func_184605_cv() <= 0)
/*     */         {
/* 211 */           player.func_184602_cy();
/* 212 */           player.func_184598_c(EnumHand.OFF_HAND);
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 217 */         player.func_184602_cy();
/*     */       } 
/*     */     } 
/*     */     
/* 221 */     if (player == mc.func_175606_aa() && mc.field_71474_y.field_74320_O == 0 && (is.func_190926_b() || !ItemHandler.getDualHandedItemCallback(is).shouldItemBeHeldLikeBow(is, (EntityLivingBase)player)) && lastThirdPersonView != 0)
/*     */     {
/* 223 */       player.func_184602_cy();
/*     */     }
/*     */     
/* 226 */     if (player == mc.func_175606_aa())
/*     */     {
/* 228 */       lastThirdPersonView = mc.field_71474_y.field_74320_O;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static void registerSwingProofItem(SwingProofHandler handler) {
/* 234 */     for (SwingProofHandler handler1 : swingProofItems) {
/*     */       
/* 236 */       if (handler1.clz.equals(handler.clz)) {
/*     */         return;
/*     */       }
/*     */     } 
/*     */     
/* 241 */     swingProofItems.add(handler);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isItemSwingProof(Item item) {
/* 246 */     for (SwingProofHandler handler1 : swingProofItems) {
/*     */       
/* 248 */       if (handler1.clz.isInstance(item))
/*     */       {
/* 250 */         return true;
/*     */       }
/*     */     } 
/* 253 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void handleSwingProofItemEquip(EntityPlayerSP player, ItemStack stack) {
/* 258 */     for (SwingProofHandler handler1 : swingProofItems) {
/*     */       
/* 260 */       if (handler1.clz.isInstance(stack.func_77973_b())) {
/*     */         
/* 262 */         if (handler1.hnd != null)
/*     */         {
/* 264 */           handler1.hnd.handleEquip(player, stack);
/*     */         }
/*     */         break;
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   public static interface IItemEquippedHandler {
/*     */     void handleEquip(EntityPlayerSP param1EntityPlayerSP, ItemStack param1ItemStack);
/*     */     
/*     */     boolean hideName();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/render/item/ItemRenderingHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */