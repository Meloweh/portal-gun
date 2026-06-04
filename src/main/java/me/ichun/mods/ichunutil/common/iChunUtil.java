package me.ichun.mods.ichunutil.common;

import java.io.File;
import me.ichun.mods.ichunutil.client.core.event.EventHandlerClient;
import me.ichun.mods.ichunutil.common.core.Logger;
import me.ichun.mods.ichunutil.common.core.ProxyCommon;
import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
import me.ichun.mods.ichunutil.common.core.config.annotations.IntBool;
import me.ichun.mods.ichunutil.common.core.config.annotations.IntMinMax;
import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

public class iChunUtil {
  public static final String MOD_ID = "ichunutil";
  public static final Logger LOGGER = Logger.createLogger("iChunUtil");

  public static iChunUtil instance;

  public static ProxyCommon proxy;

  public static Config config;
  public static PacketChannel channel;
  public static EventHandlerClient eventHandlerClient;
  private static boolean bootstrapped;
  private static boolean initialized;
  private static boolean postInitialized;

  public static class Config extends ConfigBase {
    @ConfigProp(category = "clientOnly", side = Side.CLIENT, changeable = false)
    @IntBool
    public int enableStencils = 1;

    @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
    @IntMinMax(min = 0, max = 10)
    public int maxRecursion = 2;

    @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
    @IntMinMax(min = 1, max = 255)
    public int stencilValue = 47;

    @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
    @IntMinMax(min = 0, max = 16)
    public int renderDistanceChunks = 0;

    @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
    @IntMinMax(min = 1, max = 100)
    public int maxRendersPerTick = 10;

    public Config(File file) {
      super(file);
    }

    public String getModId() {
      return MOD_ID;
    }

    public String getModName() {
      return "iChunUtil";
    }
  }

  public static void bootstrap(FMLPreInitializationEvent event) {
    if (bootstrapped)
    {
      return;
    }
    bootstrapped = true;
    instance = new iChunUtil();
    proxy = createProxy();
    ConfigHandler.configKeybind = new Configuration(new File(event.getModConfigurationDirectory(), "ichunutil_keybinds.cfg"));
    ConfigHandler.configKeybind.load();
    config = ConfigHandler.registerConfig(new Config(new File(event.getModConfigurationDirectory(), "ichunutil.cfg")));
    proxy.preInit();
  }


  public static void init() {
    if (initialized)
    {
      return;
    }
    initialized = true;
    proxy.init();
  }


  public static void postInit() {
    if (postInitialized)
    {
      return;
    }
    postInitialized = true;
    proxy.postInit();
  }


  public static void onServerStopping() {
    WorldPortals.onServerStopping();
  }


  private static ProxyCommon createProxy() {
    String className = FMLCommonHandler.instance().getSide().isClient() ? "me.ichun.mods.ichunutil.client.core.ProxyClient" : "me.ichun.mods.ichunutil.common.core.ProxyCommon";
    try
    {
      return (ProxyCommon)Class.forName(className).newInstance();
    }
    catch (ReflectiveOperationException e)
    {
      throw new RuntimeException("Failed to create iChunUtil proxy " + className, e);
    }
  }
}
