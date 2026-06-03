/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.chunk;
/*     */ 
/*     */ import com.google.common.collect.Sets;
/*     */ import java.util.HashSet;
/*     */ import java.util.Set;
/*     */ import javax.annotation.Nullable;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.renderer.BlockRendererDispatcher;
/*     */ import net.minecraft.client.renderer.BufferBuilder;
/*     */ import net.minecraft.client.renderer.RenderGlobal;
/*     */ import net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator;
/*     */ import net.minecraft.client.renderer.chunk.CompiledChunk;
/*     */ import net.minecraft.client.renderer.chunk.ListedRenderChunk;
/*     */ import net.minecraft.client.renderer.chunk.RenderChunk;
/*     */ import net.minecraft.client.renderer.chunk.VisGraph;
/*     */ import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
/*     */ import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.BlockRenderLayer;
/*     */ import net.minecraft.util.EnumBlockRenderType;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.world.ChunkCache;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraft.world.chunk.Chunk;
/*     */ import net.minecraftforge.client.ForgeHooksClient;
/*     */ import net.minecraftforge.client.MinecraftForgeClient;
/*     */ import net.minecraftforge.fml.client.FMLClientHandler;
/*     */ 
/*     */ public class ListedRenderChunkWorldPortal
/*     */   extends ListedRenderChunk implements IRenderChunkWorldPortal {
/*     */   public BlockPos pos;
/*     */   
/*     */   public ListedRenderChunkWorldPortal(World worldIn, RenderGlobal renderGlobalIn, int indexIn) {
/*  38 */     super(worldIn, renderGlobalIn, indexIn);
/*  39 */     this.pos = BlockPos.field_177992_a;
/*  40 */     this.face = EnumFacing.UP;
/*     */   }
/*     */   public EnumFacing face; public boolean noCull;
/*     */   public boolean wasCulled;
/*     */   
/*     */   public void setCurrentPositionsAndFaces(BlockPos pos, EnumFacing face) {
/*  46 */     this.pos = pos;
/*  47 */     this.face = face;
/*     */   }
/*     */   private ChunkCompileTaskGenerator optiCompileTask;
/*     */   public ChunkCache optiWorldView;
/*     */   
/*     */   public void setNoCull(boolean flag) {
/*  53 */     if (flag && this.noCull != flag && this.wasCulled == flag)
/*     */     {
/*  55 */       func_178575_a(false);
/*     */     }
/*  57 */     this.noCull = flag;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_178581_b(float x, float y, float z, ChunkCompileTaskGenerator generator) {
/*  63 */     this.wasCulled = false;
/*  64 */     CompiledChunk compiledchunk = new CompiledChunk();
/*  65 */     int i = 1;
/*  66 */     BlockPos.MutableBlockPos mutableBlockPos = this.field_178586_f;
/*  67 */     BlockPos blockpos1 = mutableBlockPos.func_177982_a(15, 15, 15);
/*  68 */     generator.func_178540_f().lock();
/*     */ 
/*     */     
/*     */     try {
/*  72 */       if (generator.func_178546_a() != ChunkCompileTaskGenerator.Status.COMPILING) {
/*     */         return;
/*     */       }
/*     */ 
/*     */       
/*  77 */       generator.func_178543_a(compiledchunk);
/*     */     }
/*     */     finally {
/*     */       
/*  81 */       generator.func_178540_f().unlock();
/*     */     } 
/*     */     
/*  84 */     VisGraph lvt_9_1_ = new VisGraph();
/*  85 */     HashSet<TileEntity> lvt_10_1_ = Sets.newHashSet();
/*     */     
/*  87 */     ChunkCache worldView = getWorldView();
/*  88 */     if (!worldView.func_72806_N()) {
/*     */       
/*  90 */       field_178592_a++;
/*  91 */       boolean[] aboolean = new boolean[(BlockRenderLayer.values()).length];
/*  92 */       BlockRendererDispatcher blockrendererdispatcher = Minecraft.func_71410_x().func_175602_ab();
/*     */       
/*  94 */       for (BlockPos.MutableBlockPos blockpos$mutableblockpos : BlockPos.func_177975_b((BlockPos)mutableBlockPos, blockpos1)) {
/*     */         
/*  96 */         boolean noRender = (!this.noCull && ((this.face.func_82601_c() < 0 && blockpos$mutableblockpos.func_177958_n() > this.pos.func_177958_n()) || (this.face.func_82601_c() > 0 && blockpos$mutableblockpos.func_177958_n() < this.pos.func_177958_n()) || (this.face.func_96559_d() < 0 && blockpos$mutableblockpos.func_177956_o() > this.pos.func_177956_o()) || (this.face.func_96559_d() > 0 && blockpos$mutableblockpos.func_177956_o() < this.pos.func_177956_o()) || (this.face.func_82599_e() < 0 && blockpos$mutableblockpos.func_177952_p() > this.pos.func_177952_p()) || (this.face.func_82599_e() > 0 && blockpos$mutableblockpos.func_177952_p() < this.pos.func_177952_p())));
/*  97 */         if (noRender)
/*     */         {
/*  99 */           this.wasCulled = true;
/*     */         }
/* 101 */         IBlockState iblockstate = worldView.func_180495_p((BlockPos)blockpos$mutableblockpos);
/* 102 */         Block block = iblockstate.func_177230_c();
/*     */         
/* 104 */         if (iblockstate.func_185914_p())
/*     */         {
/* 106 */           lvt_9_1_.func_178606_a((BlockPos)blockpos$mutableblockpos);
/*     */         }
/*     */         
/* 109 */         if (!noRender && block.hasTileEntity(iblockstate)) {
/*     */           
/* 111 */           TileEntity tileentity = worldView.func_190300_a((BlockPos)blockpos$mutableblockpos, Chunk.EnumCreateEntityType.CHECK);
/*     */           
/* 113 */           if (tileentity != null) {
/*     */             
/* 115 */             TileEntitySpecialRenderer<TileEntity> tileentityspecialrenderer = TileEntityRendererDispatcher.field_147556_a.func_147547_b(tileentity);
/*     */             
/* 117 */             if (tileentityspecialrenderer != null) {
/*     */               
/* 119 */               compiledchunk.func_178490_a(tileentity);
/*     */               
/* 121 */               if (tileentityspecialrenderer.func_188185_a(tileentity))
/*     */               {
/* 123 */                 lvt_10_1_.add(tileentity);
/*     */               }
/*     */             } 
/*     */           } 
/*     */         } 
/*     */         
/* 129 */         for (BlockRenderLayer blockrenderlayer1 : BlockRenderLayer.values()) {
/*     */           
/* 131 */           if (block.canRenderInLayer(iblockstate, blockrenderlayer1)) {
/*     */ 
/*     */ 
/*     */             
/* 135 */             ForgeHooksClient.setRenderLayer(blockrenderlayer1);
/* 136 */             int j = blockrenderlayer1.ordinal();
/*     */             
/* 138 */             if (block.func_176223_P().func_185901_i() != EnumBlockRenderType.INVISIBLE) {
/*     */               
/* 140 */               BufferBuilder bufferbuilder = generator.func_178545_d().func_179039_a(j);
/*     */               
/* 142 */               if (!compiledchunk.func_178492_d(blockrenderlayer1)) {
/*     */                 
/* 144 */                 compiledchunk.func_178493_c(blockrenderlayer1);
/* 145 */                 func_178573_a(bufferbuilder, (BlockPos)mutableBlockPos);
/*     */               } 
/*     */               
/* 148 */               if (!noRender && blockrendererdispatcher.func_175018_a(iblockstate, (BlockPos)blockpos$mutableblockpos, (IBlockAccess)worldView, bufferbuilder))
/*     */               {
/* 150 */                 aboolean[j] = aboolean[j] | true; } 
/*     */             } 
/*     */           } 
/*     */         } 
/* 154 */         ForgeHooksClient.setRenderLayer(null);
/*     */       } 
/*     */       
/* 157 */       for (BlockRenderLayer blockrenderlayer : BlockRenderLayer.values()) {
/*     */         
/* 159 */         if (aboolean[blockrenderlayer.ordinal()])
/*     */         {
/* 161 */           compiledchunk.func_178486_a(blockrenderlayer);
/*     */         }
/*     */         
/* 164 */         if (compiledchunk.func_178492_d(blockrenderlayer))
/*     */         {
/* 166 */           func_178584_a(blockrenderlayer, x, y, z, generator.func_178545_d().func_179038_a(blockrenderlayer), compiledchunk);
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 171 */     compiledchunk.func_178488_a(lvt_9_1_.func_178607_a());
/* 172 */     this.field_178587_g.lock();
/*     */ 
/*     */     
/*     */     try {
/* 176 */       Set<TileEntity> set = Sets.newHashSet(lvt_10_1_);
/* 177 */       Set<TileEntity> set1 = Sets.newHashSet(this.field_181056_j);
/* 178 */       set.removeAll(this.field_181056_j);
/* 179 */       set1.removeAll(lvt_10_1_);
/* 180 */       this.field_181056_j.clear();
/* 181 */       this.field_181056_j.addAll(lvt_10_1_);
/* 182 */       this.field_178589_e.func_181023_a(set1, set);
/*     */     }
/*     */     finally {
/*     */       
/* 186 */       this.field_178587_g.unlock();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public ChunkCache getWorldView() {
/* 196 */     if (FMLClientHandler.instance().hasOptifine())
/*     */     {
/* 198 */       return this.optiWorldView;
/*     */     }
/*     */ 
/*     */     
/* 202 */     return this.field_189564_r;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void func_178578_b() {
/* 209 */     if (!FMLClientHandler.instance().hasOptifine()) { super.func_178578_b(); return; }
/*     */     
/* 211 */     this.field_178587_g.lock();
/*     */ 
/*     */     
/*     */     try {
/* 215 */       if (this.optiCompileTask != null && this.optiCompileTask.func_178546_a() != ChunkCompileTaskGenerator.Status.DONE)
/*     */       {
/* 217 */         this.optiCompileTask.func_178542_e();
/* 218 */         this.optiCompileTask = null;
/*     */       }
/*     */     
/*     */     } finally {
/*     */       
/* 223 */       this.field_178587_g.unlock();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public ChunkCompileTaskGenerator func_178574_d() {
/*     */     ChunkCompileTaskGenerator chunkcompiletaskgenerator;
/* 230 */     if (!FMLClientHandler.instance().hasOptifine()) return super.func_178574_d();
/*     */     
/* 232 */     this.field_178587_g.lock();
/*     */ 
/*     */ 
/*     */     
/*     */     try {
/* 237 */       func_178578_b();
/* 238 */       this.optiCompileTask = new ChunkCompileTaskGenerator((RenderChunk)this, ChunkCompileTaskGenerator.Type.REBUILD_CHUNK, func_188280_f());
/* 239 */       rebuildWorldView();
/* 240 */       chunkcompiletaskgenerator = this.optiCompileTask;
/*     */     }
/*     */     finally {
/*     */       
/* 244 */       this.field_178587_g.unlock();
/*     */     } 
/*     */     
/* 247 */     return chunkcompiletaskgenerator;
/*     */   }
/*     */ 
/*     */   
/*     */   private void rebuildWorldView() {
/* 252 */     int i = 1;
/* 253 */     ChunkCache cache = createRegionRenderCache(this.field_178588_d, this.field_178586_f.func_177982_a(-1, -1, -1), this.field_178586_f.func_177982_a(16, 16, 16), 1);
/* 254 */     MinecraftForgeClient.onRebuildChunk(this.field_178588_d, (BlockPos)this.field_178586_f, cache);
/* 255 */     this.optiWorldView = cache;
/*     */   }
/*     */ 
/*     */   
/*     */   @Nullable
/*     */   public ChunkCompileTaskGenerator func_178582_e() {
/*     */     ChunkCompileTaskGenerator chunkcompiletaskgenerator;
/* 262 */     if (!FMLClientHandler.instance().hasOptifine()) return super.func_178582_e();
/*     */     
/* 264 */     this.field_178587_g.lock();
/*     */ 
/*     */ 
/*     */     
/*     */     try {
/* 269 */       if (this.optiCompileTask == null || this.optiCompileTask.func_178546_a() != ChunkCompileTaskGenerator.Status.PENDING) {
/*     */         
/* 271 */         if (this.optiCompileTask != null && this.optiCompileTask.func_178546_a() != ChunkCompileTaskGenerator.Status.DONE) {
/*     */           
/* 273 */           this.optiCompileTask.func_178542_e();
/* 274 */           this.optiCompileTask = null;
/*     */         } 
/*     */         
/* 277 */         this.optiCompileTask = new ChunkCompileTaskGenerator((RenderChunk)this, ChunkCompileTaskGenerator.Type.RESORT_TRANSPARENCY, func_188280_f());
/* 278 */         this.optiCompileTask.func_178543_a(this.field_178590_b);
/* 279 */         ChunkCompileTaskGenerator chunkCompileTaskGenerator = this.optiCompileTask;
/* 280 */         return chunkCompileTaskGenerator;
/*     */       } 
/*     */       
/* 283 */       chunkcompiletaskgenerator = null;
/*     */     }
/*     */     finally {
/*     */       
/* 287 */       this.field_178587_g.unlock();
/*     */     } 
/*     */     
/* 290 */     return chunkcompiletaskgenerator;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/render/world/chunk/ListedRenderChunkWorldPortal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */