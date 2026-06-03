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
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = "ichunutil", name = "iChunUtil PortalGun Compatibility", version = "7.2.2", dependencies = "required-after:forge@[14.23.5.2781,99999.24.0.0)", acceptableRemoteVersions = "[7.2.0,7.3.0)", acceptedMinecraftVersions = "[1.12,1.13)")
public class iChunUtil {
  public static final String MOD_ID = "ichunutil";
  public static final Logger LOGGER = Logger.createLogger("iChunUtil");

  @Mod.Instance("ichunutil")
  public static iChunUtil instance;

  @SidedProxy(clientSide = "me.ichun.mods.ichunutil.client.core.ProxyClient", serverSide = "me.ichun.mods.ichunutil.common.core.ProxyCommon")
  public static ProxyCommon proxy;

  public static Config config;
  public static PacketChannel channel;
  public static EventHandlerClient eventHandlerClient;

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

  @Mod.EventHandler
  public void onPreInit(FMLPreInitializationEvent event) {
    ConfigHandler.configKeybind = new Configuration(new File(event.getModConfigurationDirectory(), "ichunutil_keybinds.cfg"));
    ConfigHandler.configKeybind.load();
    config = ConfigHandler.registerConfig(new Config(event.getSuggestedConfigurationFile()));
    proxy.preInit();
  }

  @Mod.EventHandler
  public void onInit(FMLInitializationEvent event) {
    proxy.init();
  }

  @Mod.EventHandler
  public void onPostInit(FMLPostInitializationEvent event) {
    proxy.postInit();
  }

  @Mod.EventHandler
  public void onServerStopping(FMLServerStoppingEvent event) {
    WorldPortals.onServerStopping();
  }
}
