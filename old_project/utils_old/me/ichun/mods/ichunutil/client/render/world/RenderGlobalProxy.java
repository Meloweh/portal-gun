/*     */ package me.ichun.mods.ichunutil.client.render.world;
/*     */ 
/*     */ import java.util.Random;
/*     */ import javax.annotation.Nullable;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.particle.Particle;
/*     */ import net.minecraft.client.renderer.RenderGlobal;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.init.Items;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemDye;
/*     */ import net.minecraft.util.EnumParticleTypes;
/*     */ import net.minecraft.util.SoundCategory;
/*     */ import net.minecraft.util.SoundEvent;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.world.World;
/*     */ 
/*     */ public class RenderGlobalProxy
/*     */   extends RenderGlobal
/*     */ {
/*     */   public boolean renderSky;
/*     */   public boolean released;
/*     */   
/*     */   public RenderGlobalProxy(Minecraft mcIn) {
/*  27 */     super(mcIn);
/*  28 */     this.renderSky = true;
/*  29 */     this.released = false;
/*     */   }
/*     */ 
/*     */   
/*     */   public RenderGlobalProxy setRenderSky(boolean flag) {
/*  34 */     this.renderSky = flag;
/*  35 */     return this;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_72734_e() {
/*  41 */     if (this.renderSky)
/*     */     {
/*  43 */       super.func_72734_e();
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_174976_a(float partialTicks, int pass) {
/*  50 */     if (this.renderSky)
/*     */     {
/*  52 */       super.func_174976_a(partialTicks, pass);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_180447_b(float partialTicks, int pass, double p_180447_3_, double p_180447_5_, double p_180447_7_) {
/*  59 */     if (this.renderSky)
/*     */     {
/*  61 */       super.func_180447_b(partialTicks, pass, p_180447_3_, p_180447_5_, p_180447_7_);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_72721_a(double x, double y, double z, float partialTicks) {
/*  68 */     return (this.renderSky && super.func_72721_a(x, y, z, partialTicks));
/*     */   } public void func_180439_a(EntityPlayer player, int type, BlockPos blockPosIn, int data) {
/*     */     int i1, i;
/*     */     double d8, d10, d12;
/*     */     int k1;
/*     */     Block block;
/*     */     double d6, d7, d9;
/*     */     int j1;
/*     */     float f, f1, f2;
/*     */     EnumParticleTypes enumparticletypes;
/*     */     int i2;
/*     */     double d0, d1, d2;
/*     */     int j;
/*     */     double d11;
/*     */     int l1, l;
/*  83 */     Random random = this.field_72769_h.field_73012_v;
/*     */     
/*  85 */     switch (type) {
/*     */       
/*     */       case 2000:
/*  88 */         i1 = data % 3 - 1;
/*  89 */         i = data / 3 % 3 - 1;
/*  90 */         d8 = blockPosIn.func_177958_n() + i1 * 0.6D + 0.5D;
/*  91 */         d10 = blockPosIn.func_177956_o() + 0.5D;
/*  92 */         d12 = blockPosIn.func_177952_p() + i * 0.6D + 0.5D;
/*     */         
/*  94 */         for (k1 = 0; k1 < 10; k1++) {
/*     */           
/*  96 */           double d13 = random.nextDouble() * 0.2D + 0.01D;
/*  97 */           double d14 = d8 + i1 * 0.01D + (random.nextDouble() - 0.5D) * i * 0.5D;
/*  98 */           double d17 = d10 + (random.nextDouble() - 0.5D) * 0.5D;
/*  99 */           double d20 = d12 + i * 0.01D + (random.nextDouble() - 0.5D) * i1 * 0.5D;
/* 100 */           double d23 = i1 * d13 + random.nextGaussian() * 0.01D;
/* 101 */           double d25 = -0.03D + random.nextGaussian() * 0.01D;
/* 102 */           double d27 = i * d13 + random.nextGaussian() * 0.01D;
/* 103 */           func_174972_a(EnumParticleTypes.SMOKE_NORMAL, d14, d17, d20, d23, d25, d27, new int[0]);
/*     */         } 
/*     */         return;
/*     */       
/*     */       case 2001:
/* 108 */         block = Block.func_149729_e(data & 0xFFF);
/* 109 */         this.field_72777_q.field_71452_i.func_180533_a(blockPosIn, block.func_176203_a(data >> 12 & 0xFF));
/*     */         break;
/*     */       case 2002:
/*     */       case 2007:
/* 113 */         d6 = blockPosIn.func_177958_n();
/* 114 */         d7 = blockPosIn.func_177956_o();
/* 115 */         d9 = blockPosIn.func_177952_p();
/*     */         
/* 117 */         for (j1 = 0; j1 < 8; j1++) {
/*     */           
/* 119 */           func_174972_a(EnumParticleTypes.ITEM_CRACK, d6, d7, d9, random.nextGaussian() * 0.15D, random.nextDouble() * 0.2D, random.nextGaussian() * 0.15D, new int[] { Item.func_150891_b((Item)Items.field_185155_bH) });
/*     */         } 
/*     */         
/* 122 */         f = (data >> 16 & 0xFF) / 255.0F;
/* 123 */         f1 = (data >> 8 & 0xFF) / 255.0F;
/* 124 */         f2 = (data >> 0 & 0xFF) / 255.0F;
/* 125 */         enumparticletypes = (type == 2007) ? EnumParticleTypes.SPELL_INSTANT : EnumParticleTypes.SPELL;
/*     */         
/* 127 */         for (i2 = 0; i2 < 100; i2++) {
/*     */           
/* 129 */           double d16 = random.nextDouble() * 4.0D;
/* 130 */           double d19 = random.nextDouble() * Math.PI * 2.0D;
/* 131 */           double d22 = Math.cos(d19) * d16;
/* 132 */           double d24 = 0.01D + random.nextDouble() * 0.5D;
/* 133 */           double d26 = Math.sin(d19) * d16;
/* 134 */           Particle particle1 = func_174974_b(enumparticletypes.func_179348_c(), enumparticletypes.func_179344_e(), d6 + d22 * 0.1D, d7 + 0.3D, d9 + d26 * 0.1D, d22, d24, d26, new int[0]);
/*     */           
/* 136 */           if (particle1 != null) {
/*     */             
/* 138 */             float f5 = 0.75F + random.nextFloat() * 0.25F;
/* 139 */             particle1.func_70538_b(f * f5, f1 * f5, f2 * f5);
/* 140 */             particle1.func_70543_e((float)d16);
/*     */           } 
/*     */         } 
/*     */         break;
/*     */       case 2003:
/* 145 */         d0 = blockPosIn.func_177958_n() + 0.5D;
/* 146 */         d1 = blockPosIn.func_177956_o();
/* 147 */         d2 = blockPosIn.func_177952_p() + 0.5D;
/*     */         
/* 149 */         for (j = 0; j < 8; j++) {
/*     */           
/* 151 */           func_174972_a(EnumParticleTypes.ITEM_CRACK, d0, d1, d2, random.nextGaussian() * 0.15D, random.nextDouble() * 0.2D, random.nextGaussian() * 0.15D, new int[] { Item.func_150891_b(Items.field_151061_bv) });
/*     */         } 
/*     */         
/* 154 */         for (d11 = 0.0D; d11 < 6.283185307179586D; d11 += 0.15707963267948966D) {
/*     */           
/* 156 */           func_174972_a(EnumParticleTypes.PORTAL, d0 + Math.cos(d11) * 5.0D, d1 - 0.4D, d2 + Math.sin(d11) * 5.0D, Math.cos(d11) * -5.0D, 0.0D, Math.sin(d11) * -5.0D, new int[0]);
/* 157 */           func_174972_a(EnumParticleTypes.PORTAL, d0 + Math.cos(d11) * 5.0D, d1 - 0.4D, d2 + Math.sin(d11) * 5.0D, Math.cos(d11) * -7.0D, 0.0D, Math.sin(d11) * -7.0D, new int[0]);
/*     */         } 
/*     */         return;
/*     */ 
/*     */       
/*     */       case 2004:
/* 163 */         for (l1 = 0; l1 < 20; l1++) {
/*     */           
/* 165 */           double d15 = blockPosIn.func_177958_n() + 0.5D + (this.field_72769_h.field_73012_v.nextFloat() - 0.5D) * 2.0D;
/* 166 */           double d18 = blockPosIn.func_177956_o() + 0.5D + (this.field_72769_h.field_73012_v.nextFloat() - 0.5D) * 2.0D;
/* 167 */           double d21 = blockPosIn.func_177952_p() + 0.5D + (this.field_72769_h.field_73012_v.nextFloat() - 0.5D) * 2.0D;
/* 168 */           this.field_72769_h.func_175688_a(EnumParticleTypes.SMOKE_NORMAL, d15, d18, d21, 0.0D, 0.0D, 0.0D, new int[0]);
/* 169 */           this.field_72769_h.func_175688_a(EnumParticleTypes.FLAME, d15, d18, d21, 0.0D, 0.0D, 0.0D, new int[0]);
/*     */         } 
/*     */         return;
/*     */       
/*     */       case 2005:
/* 174 */         ItemDye.func_180617_a((World)this.field_72769_h, blockPosIn, data);
/*     */         break;
/*     */       
/*     */       case 2006:
/* 178 */         for (l = 0; l < 200; l++) {
/*     */           
/* 180 */           float f3 = random.nextFloat() * 4.0F;
/* 181 */           float f4 = random.nextFloat() * 6.2831855F;
/* 182 */           double d3 = (MathHelper.func_76134_b(f4) * f3);
/* 183 */           double d4 = 0.01D + random.nextDouble() * 0.5D;
/* 184 */           double d5 = (MathHelper.func_76126_a(f4) * f3);
/* 185 */           Particle particle = func_174974_b(EnumParticleTypes.DRAGON_BREATH.func_179348_c(), false, blockPosIn.func_177958_n() + d3 * 0.1D, blockPosIn.func_177956_o() + 0.3D, blockPosIn.func_177952_p() + d5 * 0.1D, d3, d4, d5, new int[0]);
/*     */           
/* 187 */           if (particle != null)
/*     */           {
/* 189 */             particle.func_70543_e(f3);
/*     */           }
/*     */         } 
/*     */         break;
/*     */       case 3000:
/* 194 */         this.field_72769_h.func_175682_a(EnumParticleTypes.EXPLOSION_HUGE, true, blockPosIn.func_177958_n() + 0.5D, blockPosIn.func_177956_o() + 0.5D, blockPosIn.func_177952_p() + 0.5D, 0.0D, 0.0D, 0.0D, new int[0]);
/*     */         break;
/*     */     } 
/*     */   }
/*     */   
/*     */   public void func_184377_a(@Nullable SoundEvent soundIn, BlockPos pos) {}
/*     */   
/*     */   public void func_184375_a(@Nullable EntityPlayer player, SoundEvent soundIn, SoundCategory category, double x, double y, double z, float volume, float pitch) {}
/*     */   
/*     */   public void func_180440_a(int soundID, BlockPos pos, int data) {}
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/render/world/RenderGlobalProxy.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */