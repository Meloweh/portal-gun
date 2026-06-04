package me.ichun.mods.portalgun;

import com.mojang.logging.LogUtils;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.network.PortalGunNetwork;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(PortalGunMod.MOD_ID)
public class PortalGunMod {
  public static final String MOD_ID = "portalgun";
  public static final Logger LOGGER = LogUtils.getLogger();

  public PortalGunMod() {
    IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
    PortalGunRegistries.register(modEventBus);
    PortalGunNetwork.register();
    ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, PortalGunConfig.COMMON_SPEC);

    LOGGER.info("PortalGun 1.20.1 migration bootstrap loaded");
  }
}
