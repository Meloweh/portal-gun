package github.meloweh.portalgun.blockentity;

import github.meloweh.portalgun.menu.SpringPlatformMenu;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SpringPlatformBlockEntity extends BlockEntity implements MenuProvider {
  public static final int DEFAULT_HORIZONTAL_STRENGTH_CENTI = 150;
  public static final int DEFAULT_VERTICAL_STRENGTH_CENTI = 150;
  public static final int MIN_STRENGTH_CENTI = 0;
  public static final int MAX_STRENGTH_CENTI = 500;
  public static final int STRENGTH_STEP_CENTI = 10;

  private long launchGameTime = Long.MIN_VALUE;
  private int horizontalStrengthCenti = DEFAULT_HORIZONTAL_STRENGTH_CENTI;
  private int verticalStrengthCenti = DEFAULT_VERTICAL_STRENGTH_CENTI;
  private final ContainerData settingsData = new ContainerData() {
    @Override
    public int get(int index) {
      return switch (index) {
        case 0 -> horizontalStrengthCenti;
        case 1 -> verticalStrengthCenti;
        default -> 0;
      };
    }

    @Override
    public void set(int index, int value) {
      switch (index) {
        case 0 -> setHorizontalStrengthCenti(value);
        case 1 -> setVerticalStrengthCenti(value);
        default -> {
        }
      }
    }

    @Override
    public int getCount() {
      return 2;
    }
  };

  public SpringPlatformBlockEntity(BlockPos pos, BlockState state) {
    super(PortalGunRegistries.SPRING_PLATFORM_BLOCK_ENTITY.get(), pos, state);
  }

  public void triggerLaunch() {
    if (level == null) {
      return;
    }

    launchGameTime = level.getGameTime();
    setChanged();
    if (!level.isClientSide()) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
  }

  public long getLaunchGameTime() {
    return launchGameTime;
  }

  public int getHorizontalStrengthCenti() {
    return horizontalStrengthCenti;
  }

  public int getVerticalStrengthCenti() {
    return verticalStrengthCenti;
  }

  public double getHorizontalLaunchStrength() {
    return horizontalStrengthCenti / 100.0D;
  }

  public double getVerticalLaunchStrength() {
    return verticalStrengthCenti / 100.0D;
  }

  public void setHorizontalStrengthCenti(int strengthCenti) {
    int clamped = clampStrength(strengthCenti);
    if (horizontalStrengthCenti != clamped) {
      horizontalStrengthCenti = clamped;
      sync();
    }
  }

  public void setVerticalStrengthCenti(int strengthCenti) {
    int clamped = clampStrength(strengthCenti);
    if (verticalStrengthCenti != clamped) {
      verticalStrengthCenti = clamped;
      sync();
    }
  }

  public static int clampStrength(int strengthCenti) {
    return Mth.clamp(strengthCenti, MIN_STRENGTH_CENTI, MAX_STRENGTH_CENTI);
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable("container.portalgun.spring_platform");
  }

  @Override
  public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
    return new SpringPlatformMenu(containerId, inventory, this, settingsData);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    launchGameTime = tag.getLong("launchGameTime");
    horizontalStrengthCenti = tag.contains("horizontalStrengthCenti")
        ? clampStrength(tag.getInt("horizontalStrengthCenti"))
        : DEFAULT_HORIZONTAL_STRENGTH_CENTI;
    verticalStrengthCenti = tag.contains("verticalStrengthCenti")
        ? clampStrength(tag.getInt("verticalStrengthCenti"))
        : DEFAULT_VERTICAL_STRENGTH_CENTI;
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.putLong("launchGameTime", launchGameTime);
    tag.putInt("horizontalStrengthCenti", horizontalStrengthCenti);
    tag.putInt("verticalStrengthCenti", verticalStrengthCenti);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    return saveWithoutMetadata(registries);
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  private void sync() {
    setChanged();
    if (level != null && !level.isClientSide()) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
  }
}
