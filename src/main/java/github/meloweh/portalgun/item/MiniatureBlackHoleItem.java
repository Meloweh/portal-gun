package github.meloweh.portalgun.item;

import github.meloweh.portalgun.client.render.PortalGunClientItemExtensions;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class MiniatureBlackHoleItem extends Item {
  public MiniatureBlackHoleItem(Properties properties) {
    super(properties);
  }

  @Override
  public void initializeClient(Consumer<IClientItemExtensions> consumer) {
    PortalGunClientItemExtensions.initializeMiniatureBlackHole(consumer);
  }
}
