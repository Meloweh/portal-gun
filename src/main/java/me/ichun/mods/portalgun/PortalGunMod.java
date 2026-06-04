package me.ichun.mods.portalgun;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(PortalGunMod.MOD_ID)
public class PortalGunMod {
  public static final String MOD_ID = "portalgun";
  public static final Logger LOGGER = LogUtils.getLogger();

  public PortalGunMod() {
    LOGGER.info("PortalGun 1.20.1 migration bootstrap loaded");
  }
}
