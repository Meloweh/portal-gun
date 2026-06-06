package me.ichun.mods.portalgun.entity;

import java.util.ArrayList;
import java.util.List;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import me.ichun.mods.portalgun.server.PortalGeometry;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

public class PortalGunPortal extends Entity implements IEntityWithComplexSpawn {
  private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> TYPE_A = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Integer> FACING = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> EXTENSION = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> PORTAL_WIDTH = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> PORTAL_HEIGHT = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> VISIBLE = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.BOOLEAN);

  private String portalKey = "unknown:a";
  private List<BlockPos> portalPositions = List.of();

  public PortalGunPortal(EntityType<? extends PortalGunPortal> type, Level level) {
    super(type, level);
    setNoGravity(true);
    noPhysics = true;
    noCulling = true;
  }

  public static PortalGunPortal create(Level level, String portalKey, boolean typeA, int colour, Direction facing, Direction extension,
      List<BlockPos> positions, int width, int height) {
    PortalGunPortal portal = new PortalGunPortal(PortalGunRegistries.PORTAL_GUN_PORTAL.get(), level);
    portal.configure(portalKey, typeA, colour, facing, extension, positions, width, height);
    return portal;
  }

  public void configure(String portalKey, boolean typeA, int colour, Direction facing, Direction extension, List<BlockPos> positions,
      int width, int height) {
    this.portalKey = portalKey;
    this.portalPositions = List.copyOf(positions);
    entityData.set(TYPE_A, typeA);
    entityData.set(COLOUR, colour);
    entityData.set(FACING, facing.get3DDataValue());
    entityData.set(EXTENSION, extension.get3DDataValue());
    entityData.set(PORTAL_WIDTH, Math.max(1, width));
    entityData.set(PORTAL_HEIGHT, Math.max(2, height));
    entityData.set(VISIBLE, true);
    updatePositionAndBounds();
  }

  public PortalEndpoint asEndpoint() {
    return new PortalEndpoint(level().dimension(), portalKey, isTypeA(), getColour(), getFacing(), getExtension(),
        List.copyOf(portalPositions), PortalGeometry.averageCenter(portalPositions), true);
  }

  public String getPortalKey() {
    return portalKey;
  }

  public boolean isTypeA() {
    return entityData.get(TYPE_A);
  }

  public int getColour() {
    return entityData.get(COLOUR);
  }

  public Direction getFacing() {
    return Direction.from3DDataValue(entityData.get(FACING));
  }

  public Direction getExtension() {
    return Direction.from3DDataValue(entityData.get(EXTENSION));
  }

  public int getPortalWidth() {
    return Math.max(1, entityData.get(PORTAL_WIDTH));
  }

  public int getPortalHeight() {
    return Math.max(2, entityData.get(PORTAL_HEIGHT));
  }

  public boolean isPortalVisible() {
    return entityData.get(VISIBLE);
  }

  public List<BlockPos> getPortalPositions() {
    return List.copyOf(portalPositions);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(COLOUR, 0x37A6FF);
    builder.define(TYPE_A, true);
    builder.define(FACING, Direction.NORTH.get3DDataValue());
    builder.define(EXTENSION, Direction.UP.get3DDataValue());
    builder.define(PORTAL_WIDTH, 1);
    builder.define(PORTAL_HEIGHT, 2);
    builder.define(VISIBLE, true);
  }

  @Override
  public void tick() {
    super.tick();
    setDeltaMovement(Vec3.ZERO);
    noPhysics = true;
    if (portalPositions.isEmpty() || portalKey.isBlank() || portalKey.startsWith("unknown:")) {
      discard();
      return;
    }
    if (!level().isClientSide() && !PortalLinkManager.isPortalEndpointAreaValid(level(), asEndpoint())) {
      discard();
      return;
    }
    PortalLinkManager.registerFromEntity(level(), this);
  }

  @Override
  public void remove(Entity.RemovalReason reason) {
    if (reason.shouldDestroy()) {
      PortalLinkManager.forgetPortalEntity(level(), this);
    }
    super.remove(reason);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {
    portalKey = tag.getString("portalKey");
    entityData.set(TYPE_A, tag.getBoolean("typeA"));
    entityData.set(COLOUR, tag.getInt("colour"));
    entityData.set(FACING, tag.getInt("facing"));
    entityData.set(EXTENSION, tag.getInt("extension"));
    entityData.set(PORTAL_WIDTH, Math.max(1, tag.getInt("portalWidth")));
    entityData.set(PORTAL_HEIGHT, Math.max(2, tag.getInt("portalHeight")));
    entityData.set(VISIBLE, !tag.contains("visible") || tag.getBoolean("visible"));
    portalPositions = readPositions(tag.getList("positions", Tag.TAG_COMPOUND));
    updatePositionAndBounds();
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {
    tag.putString("portalKey", portalKey);
    tag.putBoolean("typeA", isTypeA());
    tag.putInt("colour", getColour());
    tag.putInt("facing", getFacing().get3DDataValue());
    tag.putInt("extension", getExtension().get3DDataValue());
    tag.putInt("portalWidth", getPortalWidth());
    tag.putInt("portalHeight", getPortalHeight());
    tag.putBoolean("visible", isPortalVisible());
    tag.put("positions", writePositions(portalPositions));
  }

  @Override
  public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
    buffer.writeUtf(portalKey);
    buffer.writeBoolean(isTypeA());
    buffer.writeVarInt(getColour());
    buffer.writeVarInt(getFacing().get3DDataValue());
    buffer.writeVarInt(getExtension().get3DDataValue());
    buffer.writeVarInt(getPortalWidth());
    buffer.writeVarInt(getPortalHeight());
    buffer.writeBoolean(isPortalVisible());
    buffer.writeVarInt(portalPositions.size());
    for (BlockPos pos : portalPositions) {
      buffer.writeBlockPos(pos);
    }
  }

  @Override
  public void readSpawnData(RegistryFriendlyByteBuf buffer) {
    portalKey = buffer.readUtf();
    entityData.set(TYPE_A, buffer.readBoolean());
    entityData.set(COLOUR, buffer.readVarInt());
    entityData.set(FACING, buffer.readVarInt());
    entityData.set(EXTENSION, buffer.readVarInt());
    entityData.set(PORTAL_WIDTH, Math.max(1, buffer.readVarInt()));
    entityData.set(PORTAL_HEIGHT, Math.max(2, buffer.readVarInt()));
    entityData.set(VISIBLE, buffer.readBoolean());
    int count = buffer.readVarInt();
    List<BlockPos> positions = new ArrayList<>(count);
    for (int i = 0; i < count; i++) {
      positions.add(buffer.readBlockPos());
    }
    portalPositions = List.copyOf(positions);
    updatePositionAndBounds();
  }

  @Override
  public AABB getBoundingBoxForCulling() {
    return PortalGeometry.blockBounds(portalPositions).inflate(0.5D);
  }

  @Override
  public boolean shouldRenderAtSqrDistance(double distance) {
    return distance < 256.0D * 256.0D;
  }

  @Override
  public boolean isPickable() {
    return false;
  }

  @Override
  public boolean isAttackable() {
    return false;
  }

  @Override
  public boolean fireImmune() {
    return true;
  }

  private void updatePositionAndBounds() {
    Vec3 center = PortalGeometry.averageCenter(portalPositions);
    setPos(center.x, center.y, center.z);
    setBoundingBox(PortalGeometry.blockBounds(portalPositions).inflate(0.02D));
  }

  private static ListTag writePositions(List<BlockPos> positions) {
    ListTag list = new ListTag();
    for (BlockPos pos : positions) {
      CompoundTag posTag = new CompoundTag();
      posTag.putInt("x", pos.getX());
      posTag.putInt("y", pos.getY());
      posTag.putInt("z", pos.getZ());
      list.add(posTag);
    }
    return list;
  }

  private static List<BlockPos> readPositions(ListTag list) {
    List<BlockPos> positions = new ArrayList<>(list.size());
    for (int i = 0; i < list.size(); i++) {
      CompoundTag posTag = list.getCompound(i);
      positions.add(new BlockPos(posTag.getInt("x"), posTag.getInt("y"), posTag.getInt("z")));
    }
    return List.copyOf(positions);
  }
}
