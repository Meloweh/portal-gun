package github.meloweh.portalgun.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class PortalGunKeyMappings {
  public static final String CATEGORY = "key.categories.portalgun";

  public static final KeyMapping GRAB = new KeyMapping("key.portalgun.grab",
      InputConstants.Type.KEYSYM, InputConstants.KEY_G, CATEGORY);
  public static final KeyMapping RESET = new KeyMapping("key.portalgun.reset",
      InputConstants.Type.KEYSYM, InputConstants.KEY_R, CATEGORY);
  public static final KeyMapping ZOOM = new KeyMapping("key.portalgun.zoom",
      InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_MIDDLE, CATEGORY);

  private PortalGunKeyMappings() {}
}
