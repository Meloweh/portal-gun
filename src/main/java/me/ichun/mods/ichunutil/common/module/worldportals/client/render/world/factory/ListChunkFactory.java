package me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.factory;

import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.chunk.ListedRenderChunkWorldPortal;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.world.World;

public class ListChunkFactory
  implements IRenderChunkFactory
{
  public RenderChunk create(World worldIn, WorldRenderer globalRenderer) {
    return (RenderChunk)new ListedRenderChunkWorldPortal(worldIn, globalRenderer, 0);
  }
}
