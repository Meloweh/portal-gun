package github.meloweh.portalgun.blockentity;

import github.meloweh.portalgun.block.PortalBlock;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalLinkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PortalBlockEntity extends BlockEntity {
  private String portalKey = "unknown:a";
  private boolean typeA = true;
  private int colour = 0x37A6FF;
  private Direction facing = Direction.NORTH;
  private Direction extension = Direction.UP;
  private int widthIndex;
  private int heightIndex;
  private int portalWidth = 1;
  private int pieceIndex;
  private int portalHeight = 2;

  public PortalBlockEntity(BlockPos pos, BlockState state) {
    super(PortalGunRegistries.PORTAL_BLOCK_ENTITY.get(), pos, state);
    if (state.hasProperty(PortalBlock.FACING)) {
      facing = state.getValue(PortalBlock.FACING);
    }
    if (state.hasProperty(PortalBlock.TYPE_A)) {
      typeA = state.getValue(PortalBlock.TYPE_A);
    }
  }

  public void configure(String portalKey, boolean typeA, int colour, Direction facing, Direction extension, int widthIndex, int heightIndex, int portalWidth, int portalHeight) {
    this.portalKey = portalKey;
    this.typeA = typeA;
    this.colour = colour;
    this.facing = facing;
    this.extension = extension;
    this.widthIndex = widthIndex;
    this.heightIndex = heightIndex;
    this.portalWidth = Math.max(1, portalWidth);
    this.pieceIndex = heightIndex;
    this.portalHeight = Math.max(2, portalHeight);
    setChanged();
    syncPortalEndpoint();
    if (level != null && !level.isClientSide()) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
  }

  public String getPortalKey() {
    return portalKey;
  }

  public boolean isTypeA() {
    return typeA;
  }

  public int getColour() {
    return colour;
  }

  public Direction getFacing() {
    return facing;
  }

  public Direction getExtension() {
    return extension;
  }

  public int getWidthIndex() {
    return widthIndex;
  }

  public int getHeightIndex() {
    return heightIndex;
  }

  public int getPortalWidth() {
    return portalWidth;
  }

  public int getPieceIndex() {
    return pieceIndex;
  }

  public int getPortalHeight() {
    return portalHeight;
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    portalKey = tag.getString("portalKey");
    typeA = tag.getBoolean("typeA");
    colour = tag.getInt("colour");
    facing = Direction.from3DDataValue(tag.getInt("facing"));
    extension = Direction.from3DDataValue(tag.getInt("extension"));
    widthIndex = tag.getInt("widthIndex");
    heightIndex = tag.contains("heightIndex") ? tag.getInt("heightIndex") : tag.getInt("pieceIndex");
    portalWidth = Math.max(1, tag.contains("portalWidth") ? tag.getInt("portalWidth") : 1);
    pieceIndex = tag.contains("pieceIndex") ? tag.getInt("pieceIndex") : heightIndex;
    portalHeight = Math.max(2, tag.contains("portalHeight") ? tag.getInt("portalHeight") : 2);
    syncPortalEndpoint();
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.putString("portalKey", portalKey);
    tag.putBoolean("typeA", typeA);
    tag.putInt("colour", colour);
    tag.putInt("facing", facing.get3DDataValue());
    tag.putInt("extension", extension.get3DDataValue());
    tag.putInt("widthIndex", widthIndex);
    tag.putInt("heightIndex", heightIndex);
    tag.putInt("portalWidth", portalWidth);
    tag.putInt("pieceIndex", pieceIndex);
    tag.putInt("portalHeight", portalHeight);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    return saveWithoutMetadata(registries);
  }

  @Override
  public void onLoad() {
    super.onLoad();
    syncPortalEndpoint();
  }

  private void syncPortalEndpoint() {
    if (level != null) {
      PortalLinkManager.registerFromBlockEntity(level, this);
    }
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }
}
