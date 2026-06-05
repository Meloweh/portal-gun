package me.ichun.mods.portalgun;

import com.mojang.logging.LogUtils;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.network.PortalGunNetwork;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(PortalGunMod.MOD_ID)
public class PortalGunMod {
  public static final String MOD_ID = "portalgun";
  public static final Logger LOGGER = LogUtils.getLogger();

  public PortalGunMod(IEventBus modEventBus, ModContainer modContainer) {
    PortalGunRegistries.register(modEventBus);
    modEventBus.addListener(PortalGunNetwork::register);
    modContainer.registerConfig(ModConfig.Type.COMMON, PortalGunConfig.COMMON_SPEC);

    LOGGER.info("PortalGun 1.21.1 migration bootstrap loaded");
  }
}
