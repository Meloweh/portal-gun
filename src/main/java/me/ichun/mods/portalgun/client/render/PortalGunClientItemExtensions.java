package me.ichun.mods.portalgun.client.render;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public final class PortalGunClientItemExtensions {
  private PortalGunClientItemExtensions() {}

  public static void initializePortalGun(Consumer<IClientItemExtensions> consumer) {
    consumer.accept(new IClientItemExtensions() {
      private final PortalGunItemRenderer renderer = new PortalGunItemRenderer();

      @Override
      public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return this.renderer;
      }
    });
  }
}
