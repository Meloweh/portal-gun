/*     */ package me.ichun.mods.ichunutil.client.render.entity;
/*     */ import java.util.HashSet;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.renderer.BlockRendererDispatcher;
/*     */ import net.minecraft.client.renderer.BufferBuilder;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.Tessellator;
/*     */ import net.minecraft.client.renderer.entity.Render;
/*     */ import net.minecraft.client.renderer.entity.RenderManager;
/*     */ import net.minecraft.client.renderer.texture.TextureMap;
/*     */ import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
/*     */ import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.EnumBlockRenderType;
/*     */ import net.minecraft.util.ReportedException;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.math.Vec3i;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.client.registry.IRenderFactory;
/*     */ 
/*     */ public class RenderBlock extends Render<EntityBlock> {
/*  30 */   public HashSet<Class<? extends TileEntity>> classesNotToRender = new HashSet<>();
/*     */ 
/*     */   
/*     */   public RenderBlock(RenderManager renderManager) {
/*  34 */     super(renderManager);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected ResourceLocation getEntityTexture(EntityBlock entity) {
/*  40 */     return TextureMap.field_110575_b;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void doRender(EntityBlock entBlock, double x, double y, double z, float entityYaw, float partialTicks) {
/*  46 */     if (!entBlock.setup) {
/*     */       return;
/*     */     }
/*     */     
/*  50 */     GlStateManager.func_179094_E();
/*  51 */     GlStateManager.func_179137_b(x, y, z);
/*     */     
/*  53 */     if (entBlock.getCanRotate()) {
/*     */       
/*  55 */       GlStateManager.func_179137_b(0.0D, entBlock.field_70131_O / 2.0D, 0.0D);
/*     */       
/*  57 */       GlStateManager.func_179114_b(EntityHelper.interpolateRotation(entBlock.prevRotYaw, entBlock.rotYaw, partialTicks), 0.0F, 1.0F, 0.0F);
/*  58 */       GlStateManager.func_179114_b(EntityHelper.interpolateRotation(entBlock.prevRotPitch, entBlock.rotPitch, partialTicks), 0.0F, 0.0F, 1.0F);
/*     */       
/*  60 */       GlStateManager.func_179137_b(0.0D, -(entBlock.field_70131_O / 2.0D), 0.0D);
/*     */     } 
/*     */     
/*  63 */     GlStateManager.func_179137_b(0.5D * (entBlock.blocks.length - 1), 1.0D * ((entBlock.blocks[0]).length - 1), 0.5D * ((entBlock.blocks[0][0]).length - 1));
/*  64 */     GlStateManager.func_179140_f();
/*     */     
/*  66 */     BlockPos blockpos = new BlockPos((Entity)entBlock);
/*  67 */     BlockPos blockposMaxY = new BlockPos(entBlock.field_70165_t, (entBlock.func_174813_aQ()).field_72337_e, entBlock.field_70161_v);
/*  68 */     World world = entBlock.field_70170_p;
/*     */     
/*  70 */     for (int ii = 0; ii < entBlock.blocks.length; ii++) {
/*     */       
/*  72 */       for (int jj = 0; jj < (entBlock.blocks[ii]).length; jj++) {
/*     */         
/*  74 */         for (int kk = 0; kk < (entBlock.blocks[ii][jj]).length; kk++) {
/*     */           
/*  76 */           if (entBlock.blocks[ii][jj][kk] != null) {
/*     */             
/*  78 */             IBlockState iblockstate = entBlock.blocks[ii][jj][kk];
/*  79 */             Block block = iblockstate.func_177230_c();
/*     */             
/*  81 */             GlStateManager.func_179094_E();
/*  82 */             GlStateManager.func_179109_b(-ii, -jj, -kk);
/*     */             
/*  84 */             if (iblockstate.func_185901_i() == EnumBlockRenderType.MODEL)
/*     */             {
/*  86 */               if (iblockstate != world.func_180495_p(blockpos) && iblockstate.func_185901_i() != EnumBlockRenderType.INVISIBLE) {
/*     */                 
/*  88 */                 func_110776_a(TextureMap.field_110575_b);
/*  89 */                 GlStateManager.func_179094_E();
/*  90 */                 GlStateManager.func_179140_f();
/*  91 */                 Tessellator tessellator = Tessellator.func_178181_a();
/*  92 */                 BufferBuilder bufferbuilder = tessellator.func_178180_c();
/*     */                 
/*  94 */                 if (this.field_188301_f) {
/*     */                   
/*  96 */                   GlStateManager.func_179142_g();
/*  97 */                   GlStateManager.func_187431_e(func_188298_c((Entity)entBlock));
/*     */                 } 
/*     */                 
/* 100 */                 bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_176600_a);
/* 101 */                 GlStateManager.func_179109_b((float)(-(blockposMaxY.func_177958_n()) - 0.5D), (float)-(blockposMaxY.func_177956_o()), (float)(-(blockposMaxY.func_177952_p()) - 0.5D));
/* 102 */                 BlockRendererDispatcher blockrendererdispatcher = Minecraft.func_71410_x().func_175602_ab();
/* 103 */                 blockrendererdispatcher.func_175019_b().func_187493_a((IBlockAccess)world, blockrendererdispatcher.func_184389_a(iblockstate), iblockstate, blockposMaxY, bufferbuilder, false, MathHelper.func_180186_a((Vec3i)entBlock.getOrigin().func_177982_a(ii, jj, kk)));
/* 104 */                 tessellator.func_78381_a();
/*     */                 
/* 106 */                 if (this.field_188301_f) {
/*     */                   
/* 108 */                   GlStateManager.func_187417_n();
/* 109 */                   GlStateManager.func_179119_h();
/*     */                 } 
/*     */                 
/* 112 */                 GlStateManager.func_179145_e();
/* 113 */                 GlStateManager.func_179121_F();
/*     */               } 
/*     */             }
/* 116 */             if (entBlock.tileEntityNBTs[ii][jj][kk] != null && block.hasTileEntity(iblockstate)) {
/*     */               
/* 118 */               if (entBlock.renderingTileEntities == null)
/*     */               {
/* 120 */                 entBlock.renderingTileEntities = new TileEntity[entBlock.blocks.length][(entBlock.blocks[ii]).length][(entBlock.blocks[ii][jj]).length];
/*     */               }
/* 122 */               if (entBlock.renderingTileEntities[ii][jj][kk] == null) {
/*     */                 
/* 124 */                 TileEntity te = block.createTileEntity(entBlock.field_70170_p, iblockstate);
/* 125 */                 if (te != null) {
/*     */                   
/* 127 */                   te.func_145834_a(entBlock.field_70170_p);
/* 128 */                   te.func_145839_a(entBlock.tileEntityNBTs[ii][jj][kk].func_74737_b());
/* 129 */                   entBlock.renderingTileEntities[ii][jj][kk] = te;
/*     */                 } 
/*     */               } 
/* 132 */               if (!this.classesNotToRender.contains(entBlock.renderingTileEntities[ii][jj][kk].getClass())) {
/*     */                 
/*     */                 try {
/*     */                   
/* 136 */                   TileEntityRendererDispatcher.field_147556_a.func_147549_a(entBlock.renderingTileEntities[ii][jj][kk], -0.5D, 0.0D, -0.5D, partialTicks);
/*     */                 }
/* 138 */                 catch (ReportedException e) {
/*     */                   
/* 140 */                   this.classesNotToRender.add(entBlock.renderingTileEntities[ii][jj][kk].getClass());
/*     */                 } 
/*     */               }
/*     */             } 
/*     */             
/* 145 */             GlStateManager.func_179121_F();
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 150 */     GlStateManager.func_179145_e();
/* 151 */     GlStateManager.func_179121_F();
/*     */   }
/*     */ 
/*     */   
/*     */   public static class RenderFactory
/*     */     implements IRenderFactory<EntityBlock>
/*     */   {
/*     */     public Render<EntityBlock> createRenderFor(RenderManager manager) {
/* 159 */       return new RenderBlock(manager);
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/render/entity/RenderBlock.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */