package me.ichun.mods.ichunutil.api.worldportals;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IApi {
  @SideOnly(Side.CLIENT)
  int getRenderLevel();
  
  @SideOnly(Side.CLIENT)
  float getCameraRoll(int paramInt, float paramFloat);
}


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/api/worldportals/IApi.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */