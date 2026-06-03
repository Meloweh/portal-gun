package me.ichun.mods.ichunutil.api.worldportals;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


public class ApiDummy
  implements IApi
{
  @SideOnly(Side.CLIENT)
  public int getRenderLevel() {
    return 0;
  }


  @SideOnly(Side.CLIENT)
  public float getCameraRoll(int renderLevel, float partialTick) {
    return 0.0F;
  }
}
