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
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
import net.minecraft.entity.EntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.relauncher.Side;

public class iChunUtil {
  public static final String MOD_ID = "ichunutil";
  public static final Logger LOGGER = Logger.createLogger("iChunUtil");

  public static iChunUtil instance;
  public static ProxyCommon proxy;
  public static Config config;
  public static PacketChannel channel;
  public static EventHandlerClient eventHandlerClient;
  public static EntityType<EntityBlock> entityBlockType;

  private static boolean bootstrapped;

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

  public iChunUtil() {
    if (bootstrapped) {
      return;
    }
    bootstrapped = true;
    instance = this;
    proxy = DistExecutor.runForDist(() -> me.ichun.mods.ichunutil.client.core.ProxyClient::new, () -> ProxyCommon::new);
    ConfigHandler.configKeybind = new Configuration(FMLPaths.CONFIGDIR.get().resolve("ichunutil_keybinds.cfg").toFile());
    ConfigHandler.configKeybind.load();
    config = ConfigHandler.registerConfig(new Config(FMLPaths.CONFIGDIR.get().resolve("ichunutil.cfg").toFile()));
    proxy.preInit();
    FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onCommonSetup);
    MinecraftForge.EVENT_BUS.register(this);
  }

  public static void bootstrap() {
    if (!bootstrapped) {
      new iChunUtil();
    }
  }

  private void onCommonSetup(FMLCommonSetupEvent event) {
    proxy.init();
    proxy.postInit();
  }

  @SubscribeEvent
  public void onServerStopping(FMLServerStoppingEvent event) {
    WorldPortals.onServerStopping();
  }
}
