package github.meloweh.portalgun.client;

import github.meloweh.portalgun.client.input.PortalGunKeyMappings;
import net.minecraft.client.Minecraft;

public final class PortalGunZoom {
  public static final double FOV_SCALE = 1.0D / 3.0D;
  public static final double MOUSE_SCALE = 1.0D / 3.0D;

  private PortalGunZoom() {}

  public static boolean isActive() {
    Minecraft minecraft = Minecraft.getInstance();
    return minecraft.player != null
        && minecraft.level != null
        && minecraft.screen == null
        && PortalGunKeyMappings.ZOOM.isDown();
  }
}
