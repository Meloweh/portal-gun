/*    */ package me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.factory;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.chunk.ListedRenderChunkWorldPortal;
/*    */ import net.minecraft.client.renderer.RenderGlobal;
/*    */ import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
/*    */ import net.minecraft.client.renderer.chunk.RenderChunk;
/*    */ import net.minecraft.world.World;
/*    */ 
/*    */ public class ListChunkFactory
/*    */   implements IRenderChunkFactory
/*    */ {
/*    */   public RenderChunk func_189565_a(World worldIn, RenderGlobal globalRenderer, int index) {
/* 13 */     return (RenderChunk)new ListedRenderChunkWorldPortal(worldIn, globalRenderer, index);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/render/world/factory/ListChunkFactory.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */