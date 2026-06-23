package github.meloweh.portalgun;

import com.mojang.logging.LogUtils;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.network.PortalGunNetwork;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalChunkLoader;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.slf4j.Logger;
import qouteall.imm_ptl.core.platform_specific.IPConfig;
import qouteall.imm_ptl.core.platform_specific.IPModEntry;
import qouteall.imm_ptl.peripheral.platform_specific.PeripheralModEntry;
import qouteall.q_misc_util.MiscUtilModEntry;

@Mod(PortalGunMod.MOD_ID)
public class PortalGunMod {
  public static final String MOD_ID = "portalgun";
  public static final Logger LOGGER = LogUtils.getLogger();

  public PortalGunMod(IEventBus modEventBus, ModContainer modContainer) {
    new MiscUtilModEntry(modEventBus);
    new IPModEntry(modEventBus);
    new PeripheralModEntry(modEventBus);

    PortalGunRegistries.register(modEventBus);
    modEventBus.addListener(PortalGunNetwork::register);
    modEventBus.addListener(PortalChunkLoader::registerTicketController);
    modContainer.registerConfig(ModConfig.Type.COMMON, PortalGunConfig.COMMON_SPEC);
    modEventBus.addListener(PortalGunMod::onConfigLoad);
    modEventBus.addListener(PortalGunMod::onConfigReload);
  }

  private static void onConfigLoad(ModConfigEvent.Loading event) {
    applyPortalGunConfig(event);
  }

  private static void onConfigReload(ModConfigEvent.Reloading event) {
    applyPortalGunConfig(event);
  }

  private static void applyPortalGunConfig(ModConfigEvent event) {
    if (event.getConfig().getSpec() == PortalGunConfig.COMMON_SPEC) {
      IPConfig.getConfig().onConfigChanged();
    }
  }
}
