package me.ichun.mods.portalgun.blockentity;

import me.ichun.mods.portalgun.block.PortalBlock;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

  public void configure(String portalKey, boolean typeA, int colour, Direction facing, Direction extension, int pieceIndex, int portalHeight) {
    this.portalKey = portalKey;
    this.typeA = typeA;
    this.colour = colour;
    this.facing = facing;
    this.extension = extension;
    this.pieceIndex = pieceIndex;
    this.portalHeight = portalHeight;
    setChanged();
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

  public int getPieceIndex() {
    return pieceIndex;
  }

  public int getPortalHeight() {
    return portalHeight;
  }

  @Override
  public void load(CompoundTag tag) {
    super.load(tag);
    portalKey = tag.getString("portalKey");
    typeA = tag.getBoolean("typeA");
    colour = tag.getInt("colour");
    facing = Direction.from3DDataValue(tag.getInt("facing"));
    extension = Direction.from3DDataValue(tag.getInt("extension"));
    pieceIndex = tag.getInt("pieceIndex");
    portalHeight = Math.max(1, tag.getInt("portalHeight"));
  }

  @Override
  protected void saveAdditional(CompoundTag tag) {
    super.saveAdditional(tag);
    tag.putString("portalKey", portalKey);
    tag.putBoolean("typeA", typeA);
    tag.putInt("colour", colour);
    tag.putInt("facing", facing.get3DDataValue());
    tag.putInt("extension", extension.get3DDataValue());
    tag.putInt("pieceIndex", pieceIndex);
    tag.putInt("portalHeight", portalHeight);
  }

  @Override
  public CompoundTag getUpdateTag() {
    return saveWithoutMetadata();
  }

  @Override
  public void onLoad() {
    super.onLoad();
    if (level != null && !level.isClientSide()) {
      PortalLinkManager.registerFromBlockEntity(level, this);
    }
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }
}
