package github.meloweh.portalgun.blockentity;

import java.util.UUID;
import github.meloweh.portalgun.block.ApertureDispenserBlock;
import github.meloweh.portalgun.entity.PortalGunCarriedBlockData;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.entity.TurretEntity.TurretState;
import github.meloweh.portalgun.item.TurretItem;
import github.meloweh.portalgun.menu.ApertureDispenserMenu;
import github.meloweh.portalgun.mixin.FallingBlockEntityAccessor;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class ApertureDispenserBlockEntity extends BaseContainerBlockEntity {
  private static final int CONTAINER_SIZE = 9;
  private static final int DEFAULT_RESPAWN_COOLDOWN_TICKS = 40;
  private static final int RELOAD_ANIMATION_TICKS = 18;
  private static final int RELEASE_ANIMATION_TICKS = 10;
  private static final int HATCH_ANIMATION_TICKS = 8;
  private static final int RELEASE_TOTAL_TICKS = HATCH_ANIMATION_TICKS + RELEASE_ANIMATION_TICKS;
  private static final int HATCH_OPEN_TICKS = 12;
  private static final double RELEASE_DOWNWARD_SPEED = -0.08D;

  private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
  private ItemStack displayStack = ItemStack.EMPTY;
  private boolean autoRespawn;
  private boolean loaded;
  private boolean pendingManualRelease;
  private boolean deliveryCycleInProgress;
  private boolean deferredPowerOff;
  private int respawnCooldownTicks = DEFAULT_RESPAWN_COOLDOWN_TICKS;
  private int cooldownRemaining;
  private int reloadTicksRemaining;
  private int releaseTicksRemaining;
  private int hatchOpenTicks;
  private int blockedReleaseTicks;
  private int displaySlot = -1;
  private long reloadStartGameTime = Long.MIN_VALUE;
  private long releaseStartGameTime = Long.MIN_VALUE;
  private long hatchAnimationStartGameTime = Long.MIN_VALUE;
  private boolean hatchTargetOpen;
  private UUID trackedPayloadUuid;
  private UUID ownerUuid;
  private String ownerName = "";
  private final ContainerData settingsData = new ContainerData() {
    @Override
    public int get(int index) {
      return switch (index) {
        case 0 -> autoRespawn ? 1 : 0;
        case 1 -> respawnCooldownTicks;
        default -> 0;
      };
    }

    @Override
    public void set(int index, int value) {
      switch (index) {
        case 0 -> setAutoRespawn(value != 0);
        case 1 -> setRespawnCooldownTicks(value);
        default -> {
        }
      }
    }

    @Override
    public int getCount() {
      return 2;
    }
  };

  public ApertureDispenserBlockEntity(BlockPos pos, BlockState state) {
    super(PortalGunRegistries.APERTURE_DISPENSER_BLOCK_ENTITY.get(), pos, state);
  }

  public static void serverTick(Level level, BlockPos pos, BlockState state, ApertureDispenserBlockEntity dispenser) {
    if (level instanceof ServerLevel serverLevel) {
      dispenser.tickServer(serverLevel, state);
    }
  }

  public void setOwner(Player player) {
    ownerUuid = player.getUUID();
    ownerName = player.getGameProfile().getName();
    setChanged();
  }

  public void setAutoRespawn(boolean autoRespawn) {
    if (this.autoRespawn != autoRespawn) {
      this.autoRespawn = autoRespawn;
      setChanged();
    }
  }

  public void setRespawnCooldownTicks(int respawnCooldownTicks) {
    int clamped = Mth.clamp(respawnCooldownTicks, 0, 20 * 60);
    if (this.respawnCooldownTicks != clamped) {
      this.respawnCooldownTicks = clamped;
      cooldownRemaining = Math.min(cooldownRemaining, clamped);
      setChanged();
    }
  }

  public ItemStack getDisplayStack() {
    return displayStack;
  }

  public long getReloadStartGameTime() {
    return reloadStartGameTime;
  }

  public boolean isLoaded() {
    return loaded;
  }

  public int getReloadAnimationTicks() {
    return RELOAD_ANIMATION_TICKS;
  }

  public boolean isReleasing() {
    return releaseStartGameTime != Long.MIN_VALUE;
  }

  public float getReloadProgress(float partialTick) {
    if (level == null || displayStack.isEmpty()) {
      return 0.0F;
    }
    if (loaded || reloadStartGameTime == Long.MIN_VALUE) {
      return 1.0F;
    }

    float age = (level.getGameTime() - reloadStartGameTime) + partialTick;
    return Mth.clamp(age / RELOAD_ANIMATION_TICKS, 0.0F, 1.0F);
  }

  public float getReleaseProgress(float partialTick) {
    if (level == null || displayStack.isEmpty() || releaseStartGameTime == Long.MIN_VALUE) {
      return 0.0F;
    }

    float age = (level.getGameTime() - releaseStartGameTime) + partialTick - HATCH_ANIMATION_TICKS;
    return Mth.clamp(age / RELEASE_ANIMATION_TICKS, 0.0F, 1.0F);
  }

  public float getHatchOpenProgress(float partialTick) {
    if (level == null || hatchAnimationStartGameTime == Long.MIN_VALUE) {
      return hatchTargetOpen ? 1.0F : 0.0F;
    }

    float age = (level.getGameTime() - hatchAnimationStartGameTime) + partialTick;
    float progress = Mth.clamp(age / HATCH_ANIMATION_TICKS, 0.0F, 1.0F);
    return hatchTargetOpen ? progress : 1.0F - progress;
  }

  public void requestManualRelease() {
    if (!isPowered(getBlockState())) {
      pendingManualRelease = false;
      return;
    }
    if (releaseTicksRemaining > 0) {
      return;
    }

    pendingManualRelease = true;
    if (loaded) {
      beginReleaseLoadedPayload();
      return;
    }
    scheduleReloadIfNeeded();
    sync();
  }

  public void updateRedstoneSignal(boolean powered) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return;
    }

    applyRedstoneSignal(serverLevel, getBlockState(), powered);
  }

  private void tickServer(ServerLevel serverLevel, BlockState state) {
    if (!state.getBlock().equals(PortalGunRegistries.APERTURE_DISPENSER.get())) {
      return;
    }

    boolean redstonePowered = ApertureDispenserBlock.isReceivingRedstoneSignal(serverLevel, worldPosition);
    state = refreshPoweredState(serverLevel, state, redstonePowered);

    if (hatchOpenTicks > 0 && --hatchOpenTicks == 0) {
      startHatchClosing();
    }

    if (trackedPayloadUuid != null && isTrackedPayloadGone(serverLevel)) {
      trackedPayloadUuid = null;
      setChanged();
    }

    boolean powered = isPowered(state);
    if (cooldownRemaining > 0 && powered && --cooldownRemaining == 0) {
      startReload();
    }

    if (reloadTicksRemaining > 0 && powered && --reloadTicksRemaining == 0) {
      loaded = !displayStack.isEmpty();
      sync();
    }

    if (releaseTicksRemaining > 0) {
      if (!powered) {
        return;
      }
      if (--releaseTicksRemaining == 0) {
        completeReleaseLoadedPayload(serverLevel);
      }
      return;
    }

    if (!powered) {
      pendingManualRelease = false;
      return;
    }

    if (blockedReleaseTicks > 0) {
      blockedReleaseTicks--;
    }

    if (redstonePowered && loaded && (pendingManualRelease || autoRespawn && trackedPayloadUuid == null) && blockedReleaseTicks <= 0) {
      beginReleaseLoadedPayload();
      return;
    }

    if (!loaded && reloadTicksRemaining <= 0 && cooldownRemaining <= 0) {
      scheduleReloadIfNeeded();
    }

    completeDeferredPowerOffIfReady(serverLevel, redstonePowered);
  }

  private void scheduleReloadIfNeeded() {
    if (!isPowered(getBlockState()) || loaded || reloadTicksRemaining > 0 || releaseTicksRemaining > 0 || cooldownRemaining > 0
        || nextPayloadSlot() < 0) {
      return;
    }

    cooldownRemaining = Math.max(0, respawnCooldownTicks);
    if (cooldownRemaining == 0) {
      startReload();
    }
    else {
      displayStack = ItemStack.EMPTY;
      sync();
    }
  }

  private void startReload() {
    int payloadSlot = nextPayloadSlot();
    if (payloadSlot < 0) {
      clearLoadedPayload();
      return;
    }

    displaySlot = payloadSlot;
    displayStack = payloadStackFor(payloadSlot);
    loaded = false;
    reloadTicksRemaining = RELOAD_ANIMATION_TICKS;
    reloadStartGameTime = level == null ? Long.MIN_VALUE : level.getGameTime();
    sync();
  }

  private void beginReleaseLoadedPayload() {
    if (!(level instanceof ServerLevel serverLevel) || displayStack.isEmpty()) {
      pendingManualRelease = false;
      return;
    }

    if (!hasLoadedPayloadSource()) {
      clearLoadedPayload();
      return;
    }

    Entity payload = createReleasedPayload(serverLevel, displayStack);
    if (payload == null) {
      pendingManualRelease = false;
      serverLevel.playSound(null, worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.6F, 1.0F);
      return;
    }

    if (!serverLevel.noCollision(payload)) {
      pendingManualRelease = false;
      blockedReleaseTicks = 10;
      return;
    }

    pendingManualRelease = false;
    deliveryCycleInProgress = true;
    releaseTicksRemaining = RELEASE_TOTAL_TICKS;
    releaseStartGameTime = level == null ? Long.MIN_VALUE : level.getGameTime();
    hatchOpenTicks = RELEASE_TOTAL_TICKS + HATCH_OPEN_TICKS;
    startHatchOpening();
    sync();
  }

  private void completeReleaseLoadedPayload(ServerLevel serverLevel) {
    releaseTicksRemaining = 0;
    releaseStartGameTime = Long.MIN_VALUE;

    if (displayStack.isEmpty()) {
      pendingManualRelease = false;
      sync();
      return;
    }

    if (!hasLoadedPayloadSource()) {
      clearLoadedPayload();
      return;
    }

    Entity payload = createReleasedPayload(serverLevel, displayStack);
    if (payload == null) {
      pendingManualRelease = false;
      serverLevel.playSound(null, worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.6F, 1.0F);
      sync();
      return;
    }

    if (!serverLevel.noCollision(payload)) {
      blockedReleaseTicks = 10;
      sync();
      return;
    }

    if (!serverLevel.addFreshEntity(payload)) {
      pendingManualRelease = false;
      serverLevel.playSound(null, worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.6F, 1.0F);
      sync();
      return;
    }

    consumeLoadedPayloadSource();
    trackedPayloadUuid = payload.getUUID();
    displayStack = ItemStack.EMPTY;
    displaySlot = -1;
    loaded = false;
    pendingManualRelease = false;
    cooldownRemaining = Math.max(0, respawnCooldownTicks);
    reloadTicksRemaining = 0;
    reloadStartGameTime = Long.MIN_VALUE;
    releaseTicksRemaining = 0;
    releaseStartGameTime = Long.MIN_VALUE;
    hatchOpenTicks = HATCH_OPEN_TICKS;
    startHatchOpening();
    setChanged();
    sync();
    serverLevel.playSound(null, worldPosition, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 0.7F, 0.9F);
  }

  private Entity createReleasedPayload(ServerLevel serverLevel, ItemStack payloadStack) {
    if (payloadStack.getItem() instanceof TurretItem turretItem) {
      return createReleasedTurret(serverLevel, turretItem);
    }
    if (payloadStack.getItem() instanceof BlockItem blockItem) {
      return createReleasedBlock(serverLevel, blockItem, payloadStack);
    }
    return null;
  }

  private TurretEntity createReleasedTurret(ServerLevel serverLevel, TurretItem turretItem) {
    TurretEntity turret = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), serverLevel);
    turret.setVariant(turretItem.getVariant());
    if (ownerUuid != null) {
      turret.setOwner(ownerUuid, ownerName);
    }

    float yaw = getReleaseYaw();
    double x = worldPosition.getX() + 0.5D;
    double y = worldPosition.getY() - turret.getBbHeight();
    double z = worldPosition.getZ() + 0.5D;
    turret.moveTo(x, y, z, yaw, 0.0F);
    turret.initializePlacedYaw(yaw);
    turret.setDeltaMovement(0.0D, RELEASE_DOWNWARD_SPEED, 0.0D);
    return turret;
  }

  private FallingBlockEntity createReleasedBlock(ServerLevel serverLevel, BlockItem blockItem, ItemStack payloadStack) {
    Block block = blockItem.getBlock();
    if (block == Blocks.AIR) {
      return null;
    }

    BlockState state = orientPayloadBlockState(block.defaultBlockState(), getReleaseFacing());
    if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
      state = state.setValue(BlockStateProperties.WATERLOGGED, false);
    }

    double x = worldPosition.getX() + 0.5D;
    double y = worldPosition.getY() - 1.0D;
    double z = worldPosition.getZ() + 0.5D;
    FallingBlockEntity fallingBlock = new FallingBlockEntity(EntityType.FALLING_BLOCK, serverLevel);
    ((FallingBlockEntityAccessor) fallingBlock).portalgun$setBlockState(state);
    fallingBlock.blocksBuilding = true;
    fallingBlock.setPos(x, y, z);
    fallingBlock.setDeltaMovement(Vec3.ZERO);
    fallingBlock.xo = x;
    fallingBlock.yo = y;
    fallingBlock.zo = z;
    fallingBlock.setStartPos(fallingBlock.blockPosition());
    fallingBlock.setDeltaMovement(0.0D, RELEASE_DOWNWARD_SPEED, 0.0D);
    fallingBlock.dropItem = true;
    fallingBlock.time = 1;
    CustomData blockEntityData = payloadStack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
    if (!blockEntityData.isEmpty() && state.hasBlockEntity()) {
      CompoundTag tag = blockEntityData.copyTag();
      fallingBlock.blockData = tag;
      if (fallingBlock instanceof PortalGunCarriedBlockData carriedBlockData) {
        carriedBlockData.portalgun$setCarriedBlockEntityData(tag);
      }
    }
    return fallingBlock;
  }

  public Direction getReleaseFacing() {
    BlockState state = getBlockState();
    if (state.hasProperty(ApertureDispenserBlock.FACING)) {
      return state.getValue(ApertureDispenserBlock.FACING);
    }
    return Direction.NORTH;
  }

  private float getReleaseYaw() {
    return getReleaseFacing().toYRot();
  }

  public static BlockState orientPayloadBlockState(BlockState state, Direction facing) {
    if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
      return state.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
    }
    if (state.hasProperty(BlockStateProperties.FACING)) {
      return state.setValue(BlockStateProperties.FACING, facing);
    }
    return state;
  }

  private boolean isTrackedPayloadGone(ServerLevel serverLevel) {
    Entity tracked = findTrackedPayload(serverLevel);
    if (tracked == null || tracked.isRemoved() || !tracked.isAlive()) {
      return true;
    }
    return tracked instanceof TurretEntity turret && turret.getTurretState() == TurretState.TIPPED;
  }

  private Entity findTrackedPayload(ServerLevel serverLevel) {
    if (trackedPayloadUuid == null || serverLevel.getServer() == null) {
      return null;
    }
    for (ServerLevel level : serverLevel.getServer().getAllLevels()) {
      Entity entity = level.getEntity(trackedPayloadUuid);
      if (entity != null) {
        return entity;
      }
    }
    return null;
  }

  private int nextPayloadSlot() {
    for (int slot = 0; slot < items.size(); slot++) {
      if (isSupportedPayload(items.get(slot))) {
        return slot;
      }
    }
    return -1;
  }

  private ItemStack payloadStackFor(int slot) {
    if (slot < 0 || slot >= items.size()) {
      return ItemStack.EMPTY;
    }
    ItemStack payload = items.get(slot).copy();
    payload.setCount(1);
    return payload;
  }

  private boolean hasLoadedPayloadSource() {
    if (displayStack.isEmpty() || displaySlot < 0 || displaySlot >= items.size()) {
      return false;
    }
    ItemStack source = items.get(displaySlot);
    return !source.isEmpty() && ItemStack.isSameItemSameComponents(source, displayStack);
  }

  private void consumeLoadedPayloadSource() {
    if (!hasLoadedPayloadSource()) {
      return;
    }
    ItemStack source = items.get(displaySlot);
    source.shrink(1);
    if (source.isEmpty()) {
      items.set(displaySlot, ItemStack.EMPTY);
    }
    setChanged();
  }

  private void clearLoadedPayload() {
    displayStack = ItemStack.EMPTY;
    displaySlot = -1;
    loaded = false;
    pendingManualRelease = false;
    reloadTicksRemaining = 0;
    reloadStartGameTime = Long.MIN_VALUE;
    releaseTicksRemaining = 0;
    releaseStartGameTime = Long.MIN_VALUE;
    sync();
  }

  public static boolean isSupportedPayload(ItemStack stack) {
    return stack.getItem() instanceof BlockItem || stack.getItem() instanceof TurretItem;
  }

  private static boolean isPowered(BlockState state) {
    return state.hasProperty(ApertureDispenserBlock.POWERED) && state.getValue(ApertureDispenserBlock.POWERED);
  }

  private BlockState refreshPoweredState(ServerLevel serverLevel, BlockState state, boolean redstonePowered) {
    return applyRedstoneSignal(serverLevel, state, redstonePowered);
  }

  private BlockState applyRedstoneSignal(ServerLevel serverLevel, BlockState state, boolean redstonePowered) {
    if (!state.hasProperty(ApertureDispenserBlock.POWERED)) {
      return state;
    }

    boolean wasPowered = state.getValue(ApertureDispenserBlock.POWERED);
    if (redstonePowered) {
      boolean wasDeferred = deferredPowerOff;
      deferredPowerOff = false;
      if (wasDeferred) {
        pendingManualRelease = true;
        setChanged();
      }
      if (wasPowered) {
        return state;
      }
      pendingManualRelease = true;
      return setPoweredState(serverLevel, state, true);
    }

    pendingManualRelease = false;
    if (wasPowered && shouldDelayPowerOff()) {
      if (!deferredPowerOff) {
        deferredPowerOff = true;
        setChanged();
      }
      return state;
    }

    completeDeliveryCycleIfReady();
    deferredPowerOff = false;
    if (!wasPowered) {
      return state;
    }

    return setPoweredState(serverLevel, state, false);
  }

  private BlockState setPoweredState(ServerLevel serverLevel, BlockState state, boolean powered) {
    BlockState updated = state.setValue(ApertureDispenserBlock.POWERED, powered);
    serverLevel.setBlock(worldPosition, updated, Block.UPDATE_CLIENTS);
    return updated;
  }

  private boolean shouldDelayPowerOff() {
    return deliveryCycleInProgress && !isDeliveryCycleComplete();
  }

  private void completeDeferredPowerOffIfReady(ServerLevel serverLevel, boolean redstonePowered) {
    completeDeliveryCycleIfReady();

    if (!deferredPowerOff || redstonePowered || deliveryCycleInProgress) {
      return;
    }

    deferredPowerOff = false;
    pendingManualRelease = false;
    BlockState state = getBlockState();
    if (state.hasProperty(ApertureDispenserBlock.POWERED) && state.getValue(ApertureDispenserBlock.POWERED)) {
      setPoweredState(serverLevel, state, false);
    }
    else {
      setChanged();
    }
  }

  private void completeDeliveryCycleIfReady() {
    if (deliveryCycleInProgress && isDeliveryCycleComplete()) {
      deliveryCycleInProgress = false;
      setChanged();
    }
  }

  private boolean isDeliveryCycleComplete() {
    if (releaseTicksRemaining > 0 || releaseStartGameTime != Long.MIN_VALUE) {
      return false;
    }
    if (!isHatchFullyClosed()) {
      return false;
    }
    if (displayStack.isEmpty()) {
      return nextPayloadSlot() < 0;
    }
    return loaded;
  }

  private boolean isHatchFullyClosed() {
    if (hatchTargetOpen || hatchOpenTicks > 0) {
      return false;
    }
    if (hatchAnimationStartGameTime == Long.MIN_VALUE || level == null) {
      return true;
    }
    return level.getGameTime() - hatchAnimationStartGameTime >= HATCH_ANIMATION_TICKS;
  }

  private void startHatchOpening() {
    if (hatchTargetOpen) {
      setOpenState(true);
      return;
    }
    hatchTargetOpen = true;
    hatchAnimationStartGameTime = level == null ? Long.MIN_VALUE : level.getGameTime();
    setOpenState(true);
  }

  private void startHatchClosing() {
    if (!hatchTargetOpen) {
      setOpenState(false);
      return;
    }
    hatchTargetOpen = false;
    hatchAnimationStartGameTime = level == null ? Long.MIN_VALUE : level.getGameTime();
    setOpenState(false);
  }

  private void setOpenState(boolean open) {
    if (level == null) {
      return;
    }

    BlockState state = getBlockState();
    if (state.hasProperty(ApertureDispenserBlock.OPEN) && state.getValue(ApertureDispenserBlock.OPEN) != open) {
      level.setBlock(worldPosition, state.setValue(ApertureDispenserBlock.OPEN, open), Block.UPDATE_CLIENTS);
    }
  }

  private void sync() {
    setChanged();
    if (level != null && !level.isClientSide()) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    super.setItem(slot, stack);
    if (level != null && !level.isClientSide()) {
      if (!displayStack.isEmpty() && !hasLoadedPayloadSource()) {
        clearLoadedPayload();
      }
      scheduleReloadIfNeeded();
      sync();
    }
  }

  @Override
  public int getContainerSize() {
    return CONTAINER_SIZE;
  }

  @Override
  protected Component getDefaultName() {
    return Component.translatable("container.portalgun.aperture_dispenser");
  }

  @Override
  protected NonNullList<ItemStack> getItems() {
    return items;
  }

  @Override
  protected void setItems(NonNullList<ItemStack> items) {
    this.items = items;
  }

  @Override
  protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
    return new ApertureDispenserMenu(containerId, inventory, this, settingsData);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
    ContainerHelper.loadAllItems(tag, items, registries);
    autoRespawn = tag.contains("autoRespawn") && tag.getBoolean("autoRespawn");
    respawnCooldownTicks = tag.contains("respawnCooldownTicks")
        ? Math.max(0, tag.getInt("respawnCooldownTicks"))
        : DEFAULT_RESPAWN_COOLDOWN_TICKS;
    cooldownRemaining = Math.max(0, tag.getInt("cooldownRemaining"));
    reloadTicksRemaining = Math.max(0, tag.getInt("reloadTicksRemaining"));
    releaseTicksRemaining = Math.max(0, tag.getInt("releaseTicksRemaining"));
    hatchOpenTicks = Math.max(0, tag.getInt("hatchOpenTicks"));
    displaySlot = tag.contains("displaySlot") ? tag.getInt("displaySlot") : -1;
    loaded = tag.getBoolean("loaded");
    pendingManualRelease = tag.getBoolean("pendingManualRelease");
    deliveryCycleInProgress = tag.getBoolean("deliveryCycleInProgress");
    deferredPowerOff = tag.getBoolean("deferredPowerOff");
    reloadStartGameTime = tag.contains("reloadStartGameTime") ? tag.getLong("reloadStartGameTime") : Long.MIN_VALUE;
    releaseStartGameTime = tag.contains("releaseStartGameTime") ? tag.getLong("releaseStartGameTime") : Long.MIN_VALUE;
    hatchAnimationStartGameTime = tag.contains("hatchAnimationStartGameTime") ? tag.getLong("hatchAnimationStartGameTime") : Long.MIN_VALUE;
    hatchTargetOpen = tag.getBoolean("hatchTargetOpen");
    displayStack = tag.contains("displayStack")
        ? ItemStack.parse(registries, tag.getCompound("displayStack")).orElse(ItemStack.EMPTY)
        : ItemStack.EMPTY;
    trackedPayloadUuid = tag.hasUUID("trackedPayloadUuid") ? tag.getUUID("trackedPayloadUuid") : null;
    ownerUuid = tag.hasUUID("ownerUuid") ? tag.getUUID("ownerUuid") : null;
    ownerName = tag.getString("ownerName");
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    ContainerHelper.saveAllItems(tag, items, registries);
    tag.putBoolean("autoRespawn", autoRespawn);
    tag.putInt("respawnCooldownTicks", respawnCooldownTicks);
    tag.putInt("cooldownRemaining", cooldownRemaining);
    tag.putInt("reloadTicksRemaining", reloadTicksRemaining);
    tag.putInt("releaseTicksRemaining", releaseTicksRemaining);
    tag.putInt("hatchOpenTicks", hatchOpenTicks);
    tag.putInt("displaySlot", displaySlot);
    tag.putBoolean("loaded", loaded);
    tag.putBoolean("pendingManualRelease", pendingManualRelease);
    tag.putBoolean("deliveryCycleInProgress", deliveryCycleInProgress);
    tag.putBoolean("deferredPowerOff", deferredPowerOff);
    tag.putLong("reloadStartGameTime", reloadStartGameTime);
    tag.putLong("releaseStartGameTime", releaseStartGameTime);
    tag.putLong("hatchAnimationStartGameTime", hatchAnimationStartGameTime);
    tag.putBoolean("hatchTargetOpen", hatchTargetOpen);
    if (!displayStack.isEmpty()) {
      tag.put("displayStack", displayStack.save(registries, new CompoundTag()));
    }
    if (trackedPayloadUuid != null) {
      tag.putUUID("trackedPayloadUuid", trackedPayloadUuid);
    }
    if (ownerUuid != null) {
      tag.putUUID("ownerUuid", ownerUuid);
    }
    tag.putString("ownerName", ownerName);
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
