package me.ichun.mods.portalgun.common;

import java.util.List;
import me.ichun.mods.ichunutil.common.core.Logger;
import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
import me.ichun.mods.ichunutil.common.iChunUtil;
import me.ichun.mods.ichunutil.common.module.update.UpdateChecker;
import me.ichun.mods.portalgun.client.core.EventHandlerClient;
import me.ichun.mods.portalgun.common.core.Config;
import me.ichun.mods.portalgun.common.core.EventHandlerServer;
import me.ichun.mods.portalgun.common.core.ProxyCommon;
import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod("portalgun")
public class PortalGun
{
  public static final String VERSION = "7.1.0";
  public static final String MOD_NAME = "PortalGun";
  public static final String MOD_ID = "portalgun";
  public static final Logger LOGGER = Logger.createLogger("PortalGun");

  public static PortalGun instance;
  public static ProxyCommon proxy;
  public static Config config;
  public static PacketChannel channel;
  public static EventHandlerServer eventHandlerServer;
  public static EventHandlerClient eventHandlerClient;
  public static Item itemEnderPearlDust;
  public static List<ItemStack> oreDictDustEnderPearl;
  public static Item itemMiniatureBlackHole;
  public static Item itemPortalGun;
  public static Block blockPortal;
  public static ItemStack itemPortalGunISInstance;
  public static EntityType<EntityPortalProjectile> entityPortalProjectileType;
  public static TileEntityType<TilePortalMaster> tilePortalMasterType;
  public static TileEntityType<TilePortalBase> tilePortalBaseType;

  public PortalGun()
  {
    instance = this;
    iChunUtil.bootstrap();
    proxy = DistExecutor.runForDist(() -> me.ichun.mods.portalgun.client.core.ProxyClient::new, () -> ProxyCommon::new);
    config = (Config)ConfigHandler.registerConfig((ConfigBase)new Config(FMLPaths.CONFIGDIR.get().resolve("portalgun.cfg").toFile()));

    proxy.preInit();

    FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onCommonSetup);
    MinecraftForge.EVENT_BUS.register(this);

    UpdateChecker.registerMod(new UpdateChecker.ModVersionInfo("PortalGun", "1.13.2", "7.1.0", false));
  }

  private void onCommonSetup(FMLCommonSetupEvent event)
  {
    proxy.postInit();
  }

  @SubscribeEvent
  public void onServerStopping(FMLServerStoppingEvent event)
  {
    eventHandlerServer.onServerStopping();
  }
}
