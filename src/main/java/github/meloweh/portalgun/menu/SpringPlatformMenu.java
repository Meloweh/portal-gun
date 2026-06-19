package github.meloweh.portalgun.menu;

import github.meloweh.portalgun.blockentity.SpringPlatformBlockEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class SpringPlatformMenu extends AbstractContainerMenu {
  private static final int SETTINGS_COUNT = 2;
  private static final int BUTTON_HORIZONTAL_DOWN = 0;
  private static final int BUTTON_HORIZONTAL_UP = 1;
  private static final int BUTTON_VERTICAL_DOWN = 2;
  private static final int BUTTON_VERTICAL_UP = 3;

  private final ContainerData settings;
  @Nullable
  private final SpringPlatformBlockEntity springPlatform;

  public SpringPlatformMenu(int containerId, Inventory inventory) {
    this(containerId, inventory, null, new SimpleContainerData(SETTINGS_COUNT));
  }

  public SpringPlatformMenu(int containerId, Inventory inventory, @Nullable SpringPlatformBlockEntity springPlatform,
      ContainerData settings) {
    super(PortalGunRegistries.SPRING_PLATFORM_MENU.get(), containerId);
    checkContainerDataCount(settings, SETTINGS_COUNT);
    this.springPlatform = springPlatform;
    this.settings = settings;
    addDataSlots(settings);
  }

  public int getHorizontalStrengthCenti() {
    return settings.get(0);
  }

  public int getVerticalStrengthCenti() {
    return settings.get(1);
  }

  public String getHorizontalStrengthText() {
    return formatStrength(getHorizontalStrengthCenti());
  }

  public String getVerticalStrengthText() {
    return formatStrength(getVerticalStrengthCenti());
  }

  @Override
  public boolean clickMenuButton(Player player, int buttonId) {
    switch (buttonId) {
      case BUTTON_HORIZONTAL_DOWN -> {
        settings.set(0, adjustStrength(getHorizontalStrengthCenti(), -SpringPlatformBlockEntity.STRENGTH_STEP_CENTI));
        return true;
      }
      case BUTTON_HORIZONTAL_UP -> {
        settings.set(0, adjustStrength(getHorizontalStrengthCenti(), SpringPlatformBlockEntity.STRENGTH_STEP_CENTI));
        return true;
      }
      case BUTTON_VERTICAL_DOWN -> {
        settings.set(1, adjustStrength(getVerticalStrengthCenti(), -SpringPlatformBlockEntity.STRENGTH_STEP_CENTI));
        return true;
      }
      case BUTTON_VERTICAL_UP -> {
        settings.set(1, adjustStrength(getVerticalStrengthCenti(), SpringPlatformBlockEntity.STRENGTH_STEP_CENTI));
        return true;
      }
      default -> {
        return false;
      }
    }
  }

  @Override
  public boolean stillValid(Player player) {
    return springPlatform == null || (!springPlatform.isRemoved()
        && springPlatform.getLevel() == player.level()
        && player.distanceToSqr(springPlatform.getBlockPos().getCenter()) <= 64.0D);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int slotIndex) {
    return ItemStack.EMPTY;
  }

  private static int adjustStrength(int strengthCenti, int delta) {
    return SpringPlatformBlockEntity.clampStrength(strengthCenti + delta);
  }

  private static String formatStrength(int strengthCenti) {
    return String.format(java.util.Locale.ROOT, "%.2f", strengthCenti / 100.0D);
  }
}
