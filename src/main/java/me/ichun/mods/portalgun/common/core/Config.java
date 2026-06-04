package me.ichun.mods.portalgun.common.core;

import java.io.File;
import me.ichun.mods.ichunutil.client.keybind.KeyBind;
import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
import me.ichun.mods.ichunutil.common.core.config.annotations.IntBool;
import me.ichun.mods.ichunutil.common.core.config.annotations.IntMinMax;
import net.minecraftforge.fml.relauncher.Side;

public class Config
  extends ConfigBase
{
  @ConfigProp(category = "portalgun")
  @IntMinMax(min = 0)
  public int entityGrabWeightBase = 100;

  @ConfigProp(category = "portalgun", useSession = true)
  @IntMinMax(min = 1)
  public int maxShootDistance = 10000;

  @ConfigProp(category = "portalgun", useSession = true)
  @IntBool
  public int canFireThroughGlass = 0;

  @ConfigProp(category = "portalgun", useSession = true)
  @IntBool
  public int canFireThroughLiquid = 0;

  @ConfigProp(category = "portalgun")
  @IntBool
  public int canPortalsResizeWhenCreated = 1;

  @ConfigProp(category = "portalgun", changeable = false)
  @IntBool
  public int canPortalProjectilesChunkload = 1;

  @ConfigProp(category = "portalgun", comment = "Can portal projectiles create a moon endpoint when fired upward into open night sky?")
  @IntBool
  public int moonPortals = 1;

  @ConfigProp(category = "portalgun", comment = "Range of moon portal vacuum effect in blocks. 0 disables suction while still allowing moon endpoints.")
  @IntMinMax(min = 0, max = 64)
  public int moonPortalRange = 8;

  @ConfigProp(category = "clientOnly", side = Side.CLIENT)
  @IntBool
  public int equipItemSound = 1;

  @ConfigProp(category = "clientOnly", side = Side.CLIENT)
  @IntMinMax(min = 0, max = 100)
  public int portalgunIndicatorSize = 30;

  @ConfigProp(category = "clientOnly", side = Side.CLIENT)
  @IntBool
  public int seeThroughPortals = 1;

  @ConfigProp(category = "clientOnly", side = Side.CLIENT, comment = "Maximum recursive see-through portal render levels. 1 renders only the first portal view; higher values render deeper portal-in-portal views at a higher performance cost.")
  @IntMinMax(min = 1, max = 10)
  public int portalRecursionLevels = 2;

  @ConfigProp(category = "clientOnly", side = Side.CLIENT)
  @IntBool
  public int fancyPortals = 1;


  @ConfigProp(category = "clientOnly", side = Side.CLIENT)
  public KeyBind keyGrab = new KeyBind(34);

  @ConfigProp(category = "clientOnly", side = Side.CLIENT)
  public KeyBind keyReset = new KeyBind(19);

  @ConfigProp(category = "clientOnly", side = Side.CLIENT)
  public KeyBind keyZoom = new KeyBind(-98);


  public Config(File file) {
    super(file);
  }


  public String getModId() {
    return "PortalGun".toLowerCase();
  }


  public String getModName() {
    return "PortalGun";
  }
}
