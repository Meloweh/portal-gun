package me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.chunk;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public interface IRenderChunkWorldPortal {
  void setCurrentPositionsAndFaces(BlockPos paramBlockPos, EnumFacing paramEnumFacing);
  
  void setNoCull(boolean paramBoolean);
}


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/render/world/chunk/IRenderChunkWorldPortal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */