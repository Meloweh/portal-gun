package me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.chunk;

import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockModelRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.chunk.ChunkRenderTask;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.ListedRenderChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.fluid.IFluidState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.renderer.chunk.RenderChunkCache;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.fml.client.FMLClientHandler;

public class ListedRenderChunkWorldPortal
  extends ListedRenderChunk implements IRenderChunkWorldPortal {
  public BlockPos pos;

  public ListedRenderChunkWorldPortal(World worldIn, WorldRenderer renderGlobalIn, int indexIn) {
    super(worldIn, renderGlobalIn);
    this.pos = BlockPos.ORIGIN;
    this.face = EnumFacing.UP;
  }
  public EnumFacing face; public boolean noCull;
  public boolean wasCulled;

  public void setCurrentPositionsAndFaces(BlockPos pos, EnumFacing face) {
    this.pos = pos;
    this.face = face;
  }
  private ChunkRenderTask optiCompileTask;
  public RenderChunkCache optiWorldView;

  public void setNoCull(boolean flag) {
    if (flag && this.noCull != flag && this.wasCulled == flag)
    {
      setNeedsUpdate(false);
    }
    this.noCull = flag;
  }


  public void rebuildChunk(float x, float y, float z, ChunkRenderTask generator) {
    this.wasCulled = false;
    CompiledChunk compiledchunk = new CompiledChunk();
    int i = 1;
    BlockPos blockpos = this.position.toImmutable();
    BlockPos blockpos1 = blockpos.add(15, 15, 15);
    generator.getLock().lock();


    try {
      if (generator.getStatus() != ChunkRenderTask.Status.COMPILING) {
        return;
      }


      generator.setCompiledChunk(compiledchunk);
    }
    finally {

      generator.getLock().unlock();
    } 

    VisGraph lvt_9_1_ = new VisGraph();
    HashSet<TileEntity> lvt_10_1_ = Sets.newHashSet();

    RenderChunkCache worldView = FMLClientHandler.instance().hasOptifine() ? getWorldView() : RenderChunkCache.func_212397_a(this.world, blockpos.add(-1, -1, -1), blockpos.add(16, 16, 16), 1);
    MinecraftForgeClient.onRebuildChunk(this.world, this.position, worldView);
    if (worldView != null) {

      renderChunksUpdated++;
      boolean[] aboolean = new boolean[(BlockRenderLayer.values()).length];
      BlockModelRenderer.enableCache();
      Random random = new Random();
      BlockRendererDispatcher blockrendererdispatcher = Minecraft.getInstance().getBlockRendererDispatcher();

      for (BlockPos.MutableBlockPos blockpos$mutableblockpos : BlockPos.getAllInBoxMutable(blockpos, blockpos1)) {

        boolean noRender = (!this.noCull && ((this.face.getXOffset() < 0 && blockpos$mutableblockpos.getX() > this.pos.getX()) || (this.face.getXOffset() > 0 && blockpos$mutableblockpos.getX() < this.pos.getX()) || (this.face.getYOffset() < 0 && blockpos$mutableblockpos.getY() > this.pos.getY()) || (this.face.getYOffset() > 0 && blockpos$mutableblockpos.getY() < this.pos.getY()) || (this.face.getZOffset() < 0 && blockpos$mutableblockpos.getZ() > this.pos.getZ()) || (this.face.getZOffset() > 0 && blockpos$mutableblockpos.getZ() < this.pos.getZ())));
        if (noRender)
        {
          this.wasCulled = true;
        }
        IBlockState iblockstate = worldView.getBlockState((BlockPos)blockpos$mutableblockpos);
        Block block = iblockstate.getBlock();

        if (iblockstate.isOpaqueCube(worldView, blockpos$mutableblockpos))
        {
          lvt_9_1_.setOpaqueCube((BlockPos)blockpos$mutableblockpos);
        }

        if (!noRender && iblockstate.hasTileEntity()) {

          TileEntity tileentity = worldView.func_212399_a((BlockPos)blockpos$mutableblockpos, Chunk.EnumCreateEntityType.CHECK);

          if (tileentity != null) {

            TileEntityRenderer<TileEntity> tileentityspecialrenderer = TileEntityRendererDispatcher.instance.getRenderer(tileentity);

            if (tileentityspecialrenderer != null) {

              if (tileentityspecialrenderer.isGlobalRenderer(tileentity))
              {
                lvt_10_1_.add(tileentity);
              }
              else
              {
                compiledchunk.addTileEntity(tileentity);
              }
            } 
          } 
        } 

        IFluidState ifluidstate = worldView.getFluidState((BlockPos)blockpos$mutableblockpos);
        net.minecraftforge.client.model.data.IModelData modelData = generator.getModelData((BlockPos)blockpos$mutableblockpos);
        for (BlockRenderLayer blockrenderlayer1 : BlockRenderLayer.values()) {

          ForgeHooksClient.setRenderLayer(blockrenderlayer1);
          int j = blockrenderlayer1.ordinal();

          if (!noRender && !ifluidstate.isEmpty() && ifluidstate.canRenderInLayer(blockrenderlayer1)) {
            BufferBuilder bufferbuilder = generator.getRegionRenderCacheBuilder().getBuilder(j);

            if (!compiledchunk.isLayerStarted(blockrenderlayer1)) {

              compiledchunk.setLayerStarted(blockrenderlayer1);
              preRenderBlocks(bufferbuilder, blockpos);
            }

            aboolean[j] |= blockrendererdispatcher.renderFluid((BlockPos)blockpos$mutableblockpos, worldView, bufferbuilder, ifluidstate);
          }

          if (!noRender && iblockstate.getRenderType() != EnumBlockRenderType.INVISIBLE && iblockstate.canRenderInLayer(blockrenderlayer1)) {
            BufferBuilder bufferbuilder = generator.getRegionRenderCacheBuilder().getBuilder(j);

            if (!compiledchunk.isLayerStarted(blockrenderlayer1)) {

              compiledchunk.setLayerStarted(blockrenderlayer1);
              preRenderBlocks(bufferbuilder, blockpos);
            }

            aboolean[j] |= blockrendererdispatcher.renderBlock(iblockstate, (BlockPos)blockpos$mutableblockpos, worldView, bufferbuilder, random, modelData);
          }
        } 
        ForgeHooksClient.setRenderLayer(null);
      } 

      for (BlockRenderLayer blockrenderlayer : BlockRenderLayer.values()) {

        if (aboolean[blockrenderlayer.ordinal()])
        {
          compiledchunk.setLayerUsed(blockrenderlayer);
        }

        if (compiledchunk.isLayerStarted(blockrenderlayer))
        {
          postRenderBlocks(blockrenderlayer, x, y, z, generator.getRegionRenderCacheBuilder().getBuilder(blockrenderlayer), compiledchunk);
        }
      } 
      BlockModelRenderer.disableCache();
    } 

    compiledchunk.setVisibility(lvt_9_1_.computeVisibility());
    this.lockCompileTask.lock();


    try {
      Set<TileEntity> set = Sets.newHashSet(lvt_10_1_);
      Set<TileEntity> set1 = Sets.newHashSet(this.setTileEntities);
      set.removeAll(this.setTileEntities);
      set1.removeAll(lvt_10_1_);
      this.setTileEntities.clear();
      this.setTileEntities.addAll(lvt_10_1_);
      this.renderGlobal.updateTileEntities(set1, set);
    }
    finally {

      this.lockCompileTask.unlock();
    } 
  }


  public RenderChunkCache getWorldView() {
    if (FMLClientHandler.instance().hasOptifine())
    {
      return this.optiWorldView;
    }


    return this.optiWorldView;
  }


  protected void finishCompileTask() {
    if (!FMLClientHandler.instance().hasOptifine()) { super.finishCompileTask(); return; }

    this.lockCompileTask.lock();


    try {
      if (this.optiCompileTask != null && this.optiCompileTask.getStatus() != ChunkRenderTask.Status.DONE)
      {
        this.optiCompileTask.finish();
        this.optiCompileTask = null;
      }

    } finally {

      this.lockCompileTask.unlock();
    } 
  }


  public ChunkRenderTask makeCompileTaskChunk() {
    ChunkRenderTask chunkcompiletaskgenerator;
    if (!FMLClientHandler.instance().hasOptifine()) return super.makeCompileTaskChunk();

    this.lockCompileTask.lock();


    try {
      finishCompileTask();
      this.optiCompileTask = new ChunkRenderTask((RenderChunk)this, ChunkRenderTask.Type.REBUILD_CHUNK, getDistanceSq());
      rebuildWorldView();
      chunkcompiletaskgenerator = this.optiCompileTask;
    }
    finally {

      this.lockCompileTask.unlock();
    } 

    return chunkcompiletaskgenerator;
  }


  private void rebuildWorldView() {
    int i = 1;
    RenderChunkCache cache = RenderChunkCache.func_212397_a(this.world, this.position.add(-1, -1, -1), this.position.add(16, 16, 16), 1);
    MinecraftForgeClient.onRebuildChunk(this.world, (BlockPos)this.position, cache);
    this.optiWorldView = cache;
  }


  @Nullable
  public ChunkRenderTask makeCompileTaskTransparency() {
    ChunkRenderTask chunkcompiletaskgenerator;
    if (!FMLClientHandler.instance().hasOptifine()) return super.makeCompileTaskTransparency();

    this.lockCompileTask.lock();


    try {
      if (this.optiCompileTask == null || this.optiCompileTask.getStatus() != ChunkRenderTask.Status.PENDING) {

        if (this.optiCompileTask != null && this.optiCompileTask.getStatus() != ChunkRenderTask.Status.DONE) {

          this.optiCompileTask.finish();
          this.optiCompileTask = null;
        } 

        this.optiCompileTask = new ChunkRenderTask((RenderChunk)this, ChunkRenderTask.Type.RESORT_TRANSPARENCY, getDistanceSq());
        this.optiCompileTask.setCompiledChunk(this.compiledChunk);
        ChunkRenderTask chunkCompileTaskGenerator = this.optiCompileTask;
        return chunkCompileTaskGenerator;
      } 

      chunkcompiletaskgenerator = null;
    }
    finally {

      this.lockCompileTask.unlock();
    } 

    return chunkcompiletaskgenerator;
  }
}
