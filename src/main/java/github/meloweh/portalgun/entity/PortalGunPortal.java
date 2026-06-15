package github.meloweh.portalgun.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalDebugLog;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import qouteall.imm_ptl.core.ClientWorldLoader;
import qouteall.imm_ptl.core.chunk_loading.ImmPtlChunkTracking;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.portal.PortalManipulation;
import qouteall.q_misc_util.my_util.DQuaternion;

public class PortalGunPortal extends Portal implements IEntityWithComplexSpawn {
  private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> TYPE_A = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Integer> FACING = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> EXTENSION = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> PORTAL_WIDTH = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> PORTAL_HEIGHT = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> VISIBLE = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Integer> OPEN_TICKS = SynchedEntityData.defineId(PortalGunPortal.class, EntityDataSerializers.INT);
  private static final int OPEN_ANIMATION_TICKS = 8;
  private static final double MIN_OPEN_SCALE = 0.05D;
  private static final double VISUAL_SIZE_MULTIPLIER = 31.0D / 32.0D;
  private static final double TUNNEL_SIZE_MULTIPLIER = VISUAL_SIZE_MULTIPLIER * 0.99D;
  private static final double PORTAL_OFFSET = 0.001D;

  private String portalKey = "unknown:a";
  private List<BlockPos> portalPositions = List.of();
  private int lastGeometrySignature = Integer.MIN_VALUE;
  private int lastLinkSignature = Integer.MIN_VALUE;
  private double lastOpenScale = -1.0D;

  public PortalGunPortal(EntityType<?> type, Level level) {
    super(type, level);
    setNoGravity(true);
    noPhysics = true;
    noCulling = true;
    installSafeUnlinkedPortalState();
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
    entityData.set(OPEN_TICKS, 0);
    disableDefaultPortalAnimation();
    syncImmersiveGeometry(true);
    syncImmersiveLink(true);
  }

  public void refreshImmersiveLink() {
    syncImmersiveLink(true);
    if (!level().isClientSide()) {
      reloadAndSyncToClientNextTick();
    }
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
    return isVisible();
  }

  public float getOpenProgress(float partialTick) {
    int ticks = entityData.get(OPEN_TICKS);
    if (ticks >= OPEN_ANIMATION_TICKS) {
      return 1.0F;
    }
    float progress = Mth.clamp((ticks + partialTick) / (float)OPEN_ANIMATION_TICKS, 0.0F, 1.0F);
    float remaining = 1.0F - progress;
    return 1.0F - remaining * remaining * remaining;
  }

  public double getOpenScale(float partialTick) {
    return MIN_OPEN_SCALE + (1.0D - MIN_OPEN_SCALE) * getOpenProgress(partialTick);
  }

  public List<BlockPos> getPortalPositions() {
    return List.copyOf(portalPositions);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(COLOUR, 0x37A6FF);
    builder.define(TYPE_A, true);
    builder.define(FACING, Direction.NORTH.get3DDataValue());
    builder.define(EXTENSION, Direction.UP.get3DDataValue());
    builder.define(PORTAL_WIDTH, 1);
    builder.define(PORTAL_HEIGHT, 2);
    builder.define(VISIBLE, false);
    builder.define(OPEN_TICKS, OPEN_ANIMATION_TICKS);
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
      PortalLinkManager.forgetPortalEntity(level(), this);
      discard();
      return;
    }

    if (entityData.get(OPEN_TICKS) < OPEN_ANIMATION_TICKS) {
      entityData.set(OPEN_TICKS, entityData.get(OPEN_TICKS) + 1);
    }
    PortalLinkManager.registerFromEntity(level(), this);
    syncImmersiveGeometry(false);
    if (!level().isClientSide()) {
      syncImmersiveLink(false);
    }
  }

  @Override
  public void onEntityTeleportedOnServer(Entity entity) {
    super.onEntityTeleportedOnServer(entity);
    PortalLinkManager.playPortalExitSound(entity.level(), entity.position());
  }

  @Override
  public boolean canTeleportEntity(Entity entity) {
    if (!super.canTeleportEntity(entity)) {
      return false;
    }
    if (!(entity instanceof Player)) {
      return true;
    }

    BlockPos destinationFeet = BlockPos.containing(transformPoint(entity.position()));
    int chunkX = destinationFeet.getX() >> 4;
    int chunkZ = destinationFeet.getZ() >> 4;
    if (level().isClientSide()) {
      ClientLevel destinationLevel = ClientWorldLoader.getOptionalWorld(getDestDim());
      return destinationLevel != null && destinationLevel.hasChunk(chunkX, chunkZ);
    }
    if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
      net.minecraft.server.level.ServerLevel destinationLevel = player.server.getLevel(getDestDim());
      return destinationLevel != null
          && destinationLevel.getChunkSource().getChunkNow(chunkX, chunkZ) != null
          && ImmPtlChunkTracking.isPlayerWatchingChunk(player, getDestDim(), chunkX, chunkZ);
    }
    return true;
  }

  @Override
  public void setPos(double x, double y, double z) {
    super.setPos(x, y, z);
    setOldPosAndRot();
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
    boolean hasImmersivePortalState = hasImmersivePortalState(tag);
    if (hasImmersivePortalState) {
      super.readAdditionalSaveData(tag);
    }
    portalKey = tag.getString("portalKey");
    entityData.set(TYPE_A, tag.getBoolean("typeA"));
    entityData.set(COLOUR, tag.getInt("colour"));
    entityData.set(FACING, tag.getInt("facing"));
    entityData.set(EXTENSION, tag.getInt("extension"));
    entityData.set(PORTAL_WIDTH, Math.max(1, tag.getInt("portalWidth")));
    entityData.set(PORTAL_HEIGHT, Math.max(2, tag.getInt("portalHeight")));
    entityData.set(OPEN_TICKS, tag.contains("openTicks") ? Mth.clamp(tag.getInt("openTicks"), 0, OPEN_ANIMATION_TICKS) : OPEN_ANIMATION_TICKS);
    boolean visible = tag.contains("visible") ? tag.getBoolean("visible") : isVisible();
    entityData.set(VISIBLE, visible);
    portalPositions = readPositions(tag.getList("positions", Tag.TAG_COMPOUND));
    setIsVisible(visible);
    disableDefaultPortalAnimation();
    syncImmersiveGeometry(true);
    if (!hasImmersivePortalState) {
      ensureSafePortalState();
    }
    syncImmersiveLink(true);
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    tag.putString("portalKey", portalKey);
    tag.putBoolean("typeA", isTypeA());
    tag.putInt("colour", getColour());
    tag.putInt("facing", getFacing().get3DDataValue());
    tag.putInt("extension", getExtension().get3DDataValue());
    tag.putInt("portalWidth", getPortalWidth());
    tag.putInt("portalHeight", getPortalHeight());
    tag.putInt("openTicks", entityData.get(OPEN_TICKS));
    tag.putBoolean("visible", isVisible());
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
    buffer.writeVarInt(entityData.get(OPEN_TICKS));
    buffer.writeBoolean(isVisible());
    buffer.writeVarInt(portalPositions.size());
    for (BlockPos pos : portalPositions) {
      buffer.writeBlockPos(pos);
    }
    PortalEndpoint destination = level().isClientSide() ? null : PortalLinkManager.getPairedEndpoint(level(), portalKey);
    buffer.writeBoolean(destination != null);
    if (destination != null) {
      buffer.writeResourceLocation(destination.dimension().location());
      writeVec3(buffer, portalOrigin(destination));
      writeQuaternion(buffer, portalOrientation(destination));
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
    entityData.set(OPEN_TICKS, Mth.clamp(buffer.readVarInt(), 0, OPEN_ANIMATION_TICKS));
    entityData.set(VISIBLE, buffer.readBoolean());
    int count = buffer.readVarInt();
    List<BlockPos> positions = new ArrayList<>(count);
    for (int i = 0; i < count; i++) {
      positions.add(buffer.readBlockPos());
    }
    portalPositions = List.copyOf(positions);
    boolean linked = buffer.readBoolean();
    ResourceKey<Level> destinationDimension = null;
    Vec3 destinationOrigin = null;
    DQuaternion destinationOrientation = null;
    if (linked) {
      destinationDimension = ResourceKey.create(Registries.DIMENSION, buffer.readResourceLocation());
      destinationOrigin = readVec3(buffer);
      destinationOrientation = readQuaternion(buffer);
    }
    disableDefaultPortalAnimation();
    syncImmersiveGeometry(true);
    ensureSafePortalState();
    if (linked) {
      setDestinationDimension(destinationDimension);
      setDestination(destinationOrigin);
      setOtherSideOrientation(destinationOrientation);
      setIsVisible(true);
      setTeleportable(true);
      entityData.set(VISIBLE, true);
    }
    else {
      setIsVisible(entityData.get(VISIBLE));
    }
    if (!isVisible()) {
      setTeleportable(false);
    }
  }

  @Override
  public boolean shouldRenderAtSqrDistance(double distance) {
    return true;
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

  private void syncImmersiveGeometry(boolean force) {
    if (portalPositions.isEmpty()) {
      installSafeUnlinkedPortalState();
      return;
    }

    double openScale = getOpenScale(0.0F);
    int signature = Objects.hash(portalPositions, getFacing(), getExtension(), getPortalWidth(), getPortalHeight());
    if (!force && signature == lastGeometrySignature && Math.abs(openScale - lastOpenScale) < 1.0E-4D) {
      return;
    }
    boolean geometryChanged = force || signature != lastGeometrySignature;
    lastGeometrySignature = signature;
    lastOpenScale = openScale;
    if (geometryChanged) {
      lastLinkSignature = Integer.MIN_VALUE;
    }

    PortalEndpoint endpoint = asEndpoint();
    Vec3 origin = portalOrigin(endpoint);
    setOriginPos(origin);
    setOrientationAndSize(portalRight(endpoint.facing(), endpoint.extension()), PortalGeometry.directionVector(endpoint.extension()),
        getPortalWidth() * TUNNEL_SIZE_MULTIPLIER * openScale, getPortalHeight() * TUNNEL_SIZE_MULTIPLIER * openScale);
    setThickness(0.0D);

    if (!level().isClientSide()) {
      PortalManipulation.makePortalRound(this, 20);
      disableDefaultAnimation();
    }
  }

  private void installSafeUnlinkedPortalState() {
    ensureSafePortalState();
    setIsVisible(false);
    setTeleportable(false);
  }

  private void ensureSafePortalState() {
    disableDefaultPortalAnimation();
    if (axisW == null || axisH == null || width <= 0.0D || height <= 0.0D) {
      setOrientationAndSize(new Vec3(-1.0D, 0.0D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D),
          TUNNEL_SIZE_MULTIPLIER, 2.0D * TUNNEL_SIZE_MULTIPLIER);
      setThickness(0.0D);
    }
    if (dimensionTo == null) {
      setDestinationDimension(level().dimension());
    }
    if (destination == null) {
      setDestination(position().add(0.0D, 10.0D, 0.0D));
    }
  }

  private void disableDefaultPortalAnimation() {
    animation.defaultAnimation.durationTicks = 0;
  }

  private void syncImmersiveLink(boolean force) {
    if (level().isClientSide() || portalPositions.isEmpty() || portalKey.isBlank() || portalKey.startsWith("unknown:")) {
      return;
    }

    PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(level(), portalKey);
    int signature = destination == null ? 0 : endpointSignature(destination);
    if (!force && signature == lastLinkSignature) {
      return;
    }
    lastLinkSignature = signature;

    if (destination == null) {
      setDestinationDimension(level().dimension());
      setDestination(getOriginPos().add(0.0D, 10.0D, 0.0D));
      setIsVisible(false);
      setTeleportable(false);
      entityData.set(VISIBLE, false);
      PortalDebugLog.info("portal entity unlinked key={} dim={} origin={} uuid={}",
          portalKey, PortalDebugLog.dim(level().dimension()), formatVec(getOriginPos()), getUUID());
    }
    else {
      setDestinationDimension(destination.dimension());
      setDestination(portalOrigin(destination));
      setOtherSideOrientation(portalOrientation(destination));
      setIsVisible(true);
      setTeleportable(true);
      entityData.set(VISIBLE, true);
      PortalDebugLog.info("portal entity linked key={} dim={} origin={} destDim={} destOrigin={} uuid={}",
          portalKey, PortalDebugLog.dim(level().dimension()), formatVec(getOriginPos()), PortalDebugLog.dim(destination.dimension()),
          formatVec(portalOrigin(destination)), getUUID());
    }

    reloadAndSyncToClient();
  }

  private static int endpointSignature(PortalEndpoint endpoint) {
    return Objects.hash(endpoint.dimension(), endpoint.positions(), endpoint.facing(), endpoint.extension(), endpoint.center());
  }

  private static String formatVec(Vec3 vec) {
    return String.format(java.util.Locale.ROOT, "%.3f,%.3f,%.3f", vec.x, vec.y, vec.z);
  }

  private static boolean hasImmersivePortalState(CompoundTag tag) {
    return tag.contains("axisWX")
        && tag.contains("axisHX")
        && tag.contains("dimensionTo")
        && tag.contains("destinationX");
  }

  private static Vec3 portalOrigin(PortalEndpoint endpoint) {
    return PortalGeometry.planeCenter(endpoint).add(PortalGeometry.directionVector(endpoint.facing()).scale(PORTAL_OFFSET));
  }

  private static DQuaternion portalOrientation(PortalEndpoint endpoint) {
    return PortalManipulation.getPortalOrientationQuaternion(portalRight(endpoint.facing(), endpoint.extension()),
        PortalGeometry.directionVector(endpoint.extension()));
  }

  private static Vec3 portalRight(Direction facing, Direction extension) {
    Vec3 normal = PortalGeometry.directionVector(facing).normalize();
    Vec3 up = PortalGeometry.directionVector(extension).normalize();
    Vec3 right = up.cross(normal).normalize();
    if (right.lengthSqr() < 1.0E-6D) {
      right = normal.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
    }
    if (right.lengthSqr() < 1.0E-6D) {
      right = normal.cross(new Vec3(1.0D, 0.0D, 0.0D)).normalize();
    }
    return right;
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

  private static void writeVec3(RegistryFriendlyByteBuf buffer, Vec3 vec) {
    buffer.writeDouble(vec.x);
    buffer.writeDouble(vec.y);
    buffer.writeDouble(vec.z);
  }

  private static Vec3 readVec3(RegistryFriendlyByteBuf buffer) {
    return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
  }

  private static void writeQuaternion(RegistryFriendlyByteBuf buffer, DQuaternion quaternion) {
    buffer.writeDouble(quaternion.x);
    buffer.writeDouble(quaternion.y);
    buffer.writeDouble(quaternion.z);
    buffer.writeDouble(quaternion.w);
  }

  private static DQuaternion readQuaternion(RegistryFriendlyByteBuf buffer) {
    return new DQuaternion(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
  }
}
