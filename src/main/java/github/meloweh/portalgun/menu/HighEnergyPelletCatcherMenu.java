package github.meloweh.portalgun.menu;

import github.meloweh.portalgun.blockentity.HighEnergyPelletBlockEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class HighEnergyPelletCatcherMenu extends AbstractContainerMenu {
  private static final int SETTINGS_COUNT = 2;
  private static final int BUTTON_TIMEOUT_DOWN = 0;
  private static final int BUTTON_TIMEOUT_UP = 1;
  private final ContainerData settings;
  @Nullable
  private final HighEnergyPelletBlockEntity catcher;

  public HighEnergyPelletCatcherMenu(int containerId, Inventory inventory) {
    this(containerId, inventory, null, new SimpleContainerData(SETTINGS_COUNT));
  }

  public HighEnergyPelletCatcherMenu(int containerId, Inventory inventory, @Nullable HighEnergyPelletBlockEntity catcher,
      ContainerData settings) {
    super(PortalGunRegistries.HIGH_ENERGY_PELLET_CATCHER_MENU.get(), containerId);
    checkContainerDataCount(settings, SETTINGS_COUNT);
    this.catcher = catcher;
    this.settings = settings;
    addDataSlots(settings);
  }

  public int getCaptureTimeoutTicks() {
    return settings.get(0);
  }

  public int getCaptureTimeoutMillis() {
    return getCaptureTimeoutTicks() * 50;
  }

  public int getCapturedTicksRemaining() {
    return settings.get(1);
  }

  public int getCapturedMillisRemaining() {
    return getCapturedTicksRemaining() * 50;
  }

  @Override
  public boolean clickMenuButton(Player player, int buttonId) {
    switch (buttonId) {
      case BUTTON_TIMEOUT_DOWN -> {
        settings.set(0, clampTimeout(getCaptureTimeoutTicks() - HighEnergyPelletBlockEntity.CAPTURE_TIMEOUT_STEP_TICKS));
        return true;
      }
      case BUTTON_TIMEOUT_UP -> {
        settings.set(0, clampTimeout(getCaptureTimeoutTicks() + HighEnergyPelletBlockEntity.CAPTURE_TIMEOUT_STEP_TICKS));
        return true;
      }
      default -> {
        return false;
      }
    }
  }

  @Override
  public boolean stillValid(Player player) {
    return catcher == null || (!catcher.isRemoved()
        && catcher.getLevel() == player.level()
        && player.distanceToSqr(catcher.getBlockPos().getCenter()) <= 64.0D);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int slotIndex) {
    return ItemStack.EMPTY;
  }

  private static int clampTimeout(int ticks) {
    return Mth.clamp(ticks, HighEnergyPelletBlockEntity.MIN_CAPTURE_TIMEOUT_TICKS,
        HighEnergyPelletBlockEntity.MAX_CAPTURE_TIMEOUT_TICKS);
  }
}
