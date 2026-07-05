package github.meloweh.portalgun.menu;

import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ApertureDispenserMenu extends AbstractContainerMenu {
  private static final int SLOT_COUNT = 9;
  private static final int SETTINGS_COUNT = 4;
  private static final int BUTTON_TOGGLE_AUTO = 0;
  private static final int BUTTON_COOLDOWN_DOWN = 1;
  private static final int BUTTON_COOLDOWN_UP = 2;
  private static final int BUTTON_TOGGLE_TRACK_LANDED_BLOCKS = 3;
  private static final int BUTTON_TOGGLE_JAM_STOP = 4;
  private static final int COOLDOWN_STEP_TICKS = 5;
  private static final int MAX_COOLDOWN_TICKS = 20 * 60;
  private final Container dispenser;
  private final ContainerData settings;

  public ApertureDispenserMenu(int containerId, Inventory inventory) {
    this(containerId, inventory, new SimpleContainer(SLOT_COUNT), new SimpleContainerData(SETTINGS_COUNT));
  }

  public ApertureDispenserMenu(int containerId, Inventory inventory, Container dispenser, ContainerData settings) {
    super(PortalGunRegistries.APERTURE_DISPENSER_MENU.get(), containerId);
    checkContainerSize(dispenser, SLOT_COUNT);
    checkContainerDataCount(settings, SETTINGS_COUNT);
    this.dispenser = dispenser;
    this.settings = settings;
    dispenser.startOpen(inventory.player);

    for (int row = 0; row < 3; row++) {
      for (int column = 0; column < 3; column++) {
        addSlot(new Slot(dispenser, column + row * 3, 62 + column * 18, 17 + row * 18));
      }
    }

    for (int row = 0; row < 3; row++) {
      for (int column = 0; column < 9; column++) {
        addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
      }
    }

    for (int column = 0; column < 9; column++) {
      addSlot(new Slot(inventory, column, 8 + column * 18, 142));
    }

    addDataSlots(settings);
  }

  public boolean isAutoRespawn() {
    return settings.get(0) != 0;
  }

  public int getRespawnCooldownTicks() {
    return settings.get(1);
  }

  public int getRespawnCooldownMillis() {
    return getRespawnCooldownTicks() * 50;
  }

  public boolean isTrackingLandedBlocks() {
    return settings.get(2) != 0;
  }

  public boolean isJamStop() {
    return settings.get(3) != 0;
  }

  @Override
  public boolean clickMenuButton(Player player, int buttonId) {
    switch (buttonId) {
      case BUTTON_TOGGLE_AUTO -> {
        settings.set(0, isAutoRespawn() ? 0 : 1);
        return true;
      }
      case BUTTON_COOLDOWN_DOWN -> {
        settings.set(1, Mth.clamp(getRespawnCooldownTicks() - COOLDOWN_STEP_TICKS, 0, MAX_COOLDOWN_TICKS));
        return true;
      }
      case BUTTON_COOLDOWN_UP -> {
        settings.set(1, Mth.clamp(getRespawnCooldownTicks() + COOLDOWN_STEP_TICKS, 0, MAX_COOLDOWN_TICKS));
        return true;
      }
      case BUTTON_TOGGLE_TRACK_LANDED_BLOCKS -> {
        settings.set(2, isTrackingLandedBlocks() ? 0 : 1);
        return true;
      }
      case BUTTON_TOGGLE_JAM_STOP -> {
        settings.set(3, isJamStop() ? 0 : 1);
        return true;
      }
      default -> {
        return false;
      }
    }
  }

  @Override
  public boolean stillValid(Player player) {
    return dispenser.stillValid(player);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int slotIndex) {
    ItemStack result = ItemStack.EMPTY;
    Slot slot = slots.get(slotIndex);
    if (slot != null && slot.hasItem()) {
      ItemStack stack = slot.getItem();
      result = stack.copy();
      if (slotIndex < SLOT_COUNT) {
        if (!moveItemStackTo(stack, SLOT_COUNT, slots.size(), true)) {
          return ItemStack.EMPTY;
        }
      }
      else if (!moveItemStackTo(stack, 0, SLOT_COUNT, false)) {
        return ItemStack.EMPTY;
      }

      if (stack.isEmpty()) {
        slot.setByPlayer(ItemStack.EMPTY);
      }
      else {
        slot.setChanged();
      }

      if (stack.getCount() == result.getCount()) {
        return ItemStack.EMPTY;
      }
      slot.onTake(player, stack);
    }
    return result;
  }

  @Override
  public void removed(Player player) {
    super.removed(player);
    dispenser.stopOpen(player);
  }
}
