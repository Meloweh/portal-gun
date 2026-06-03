/*    */ package me.ichun.mods.ichunutil.common.block;
/*    */ 
/*    */ import java.util.Random;
/*    */ import net.minecraft.block.Block;
/*    */ import net.minecraft.block.SoundType;
/*    */ import net.minecraft.block.material.Material;
/*    */ import net.minecraft.creativetab.CreativeTabs;
/*    */ import net.minecraft.init.SoundEvents;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraft.util.SoundEvent;
/*    */ 
/*    */ public class BlockCompactPorkchop
/*    */   extends Block
/*    */ {
/*    */   public BlockCompactPorkchop() {
/* 16 */     super(Material.field_151568_F);
/* 17 */     this.field_149762_H = new SoundType(0.8F, 1.0F, SoundEvents.field_187697_dL, SoundEvents.field_187697_dL, SoundEvents.field_187697_dL, SoundEvents.field_187697_dL, SoundEvents.field_187697_dL)
/*    */       {
/* 19 */         public Random rand = new Random();
/*    */ 
/*    */ 
/*    */         
/*    */         public float func_185847_b() {
/* 24 */           return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F;
/*    */         }
/*    */       };
/* 27 */     func_149647_a(CreativeTabs.field_78030_b);
/* 28 */     func_149711_c(0.8F);
/*    */     
/* 30 */     setRegistryName(new ResourceLocation("ichunutil", "compact_porkchop"));
/* 31 */     func_149663_c("ichunutil.block.compactporkchop");
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public Block func_149722_s() {
/* 38 */     return super.func_149722_s();
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/block/BlockCompactPorkchop.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */