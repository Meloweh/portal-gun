package github.meloweh.portalgun.blockentity;

import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SpringPlatformBlockEntity extends BlockEntity {
  private long launchGameTime = Long.MIN_VALUE;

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

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    launchGameTime = tag.getLong("launchGameTime");
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.putLong("launchGameTime", launchGameTime);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    return saveWithoutMetadata(registries);
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }
}
