package github.meloweh.portalgun.blockentity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import github.meloweh.portalgun.block.HighEnergyPelletBlock;
import github.meloweh.portalgun.entity.HighEnergyPelletEntity;
import github.meloweh.portalgun.menu.HighEnergyPelletCatcherMenu;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class HighEnergyPelletBlockEntity extends BlockEntity implements MenuProvider {
  private static final Map<OriginKey, ReceiverClaim> ACTIVE_RECEIVER_CLAIMS = new HashMap<>();
  private static final int CHARGE_SPAWN_TICK = 10;
  private static final int CHARGE_DURATION_TICKS = 20;
  private static final int RESPAWN_COOLDOWN_TICKS = 20;
  private static final int RECEIVER_LOOP_SOUND_INTERVAL_TICKS = 90;
  private static final float LAUNCHER_CHARGE_SOUND_VOLUME = 0.45F;
  private static final float RECEIVER_CAPTURE_SOUND_VOLUME = 0.5F;
  private static final float RECEIVER_RELEASE_SOUND_VOLUME = 0.42F;
  private static final float RECEIVER_LOOP_SOUND_VOLUME = 0.14F;
  private static final double STOP_SOUND_DISTANCE = 24.0D;
  private static final double STOP_SOUND_DISTANCE_SQR = STOP_SOUND_DISTANCE * STOP_SOUND_DISTANCE;
  public static final int DEFAULT_CAPTURE_TIMEOUT_TICKS = 20 * 10;
  public static final int MIN_CAPTURE_TIMEOUT_TICKS = 20;
  public static final int MAX_CAPTURE_TIMEOUT_TICKS = 20 * 60 * 20;
  public static final int CAPTURE_TIMEOUT_STEP_TICKS = 20 * 10;

  private int chargeTicks = -1;
  private int cooldownTicks;
  private int receiverLoopSoundCooldown;
  private int captureTimeoutTicks = DEFAULT_CAPTURE_TIMEOUT_TICKS;
  private int capturedTicksRemaining;
  private int launcherCaptureSyncCooldown;
  private boolean pelletCapturedByReceiver;
  private UUID activePelletUuid;
  private ResourceKey<Level> capturedByReceiverDimension = Level.OVERWORLD;
  private BlockPos capturedByReceiverPos = BlockPos.ZERO;
  private ResourceKey<Level> capturedOriginDimension = Level.OVERWORLD;
  private BlockPos capturedOriginPos = BlockPos.ZERO;
  private final ContainerData settingsData = new ContainerData() {
    @Override
    public int get(int index) {
      return switch (index) {
        case 0 -> captureTimeoutTicks;
        case 1 -> capturedTicksRemaining;
        default -> 0;
      };
    }

    @Override
    public void set(int index, int value) {
      switch (index) {
        case 0 -> setCaptureTimeoutTicks(value);
        case 1 -> setCapturedTicksRemaining(value);
        default -> {
        }
      }
    }

    @Override
    public int getCount() {
      return 2;
    }
  };

  public HighEnergyPelletBlockEntity(BlockPos pos, BlockState state) {
    super(PortalGunRegistries.HIGH_ENERGY_PELLET_BLOCK_ENTITY.get(), pos, state);
  }

  public static void serverTick(Level level, BlockPos pos, BlockState state, HighEnergyPelletBlockEntity pelletBlock) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return;
    }

    if (pelletBlock.isCatcher()) {
      pelletBlock.tickCapturedTimeout(serverLevel);
      pelletBlock.tickReceiverLoop(serverLevel);
      return;
    }

    if (pelletBlock.chargeTicks >= 0) {
      pelletBlock.tickCharge(serverLevel, state);
      return;
    }

    if (pelletBlock.pelletCapturedByReceiver) {
      if (pelletBlock.isCapturedReceiverStillHolding(serverLevel.getServer())) {
        return;
      }
      pelletBlock.clearLauncherPelletState(RESPAWN_COOLDOWN_TICKS);
    }

    if (pelletBlock.activePelletUuid != null) {
      return;
    }

    if (pelletBlock.cooldownTicks > 0) {
      pelletBlock.cooldownTicks--;
      pelletBlock.setChanged();
      return;
    }

    if (HighEnergyPelletBlock.isReceivingRedstoneSignal(level, pos)) {
      if (pelletBlock.hasExternalPelletClaim(serverLevel)) {
        return;
      }
      pelletBlock.beginCharge(state);
    }
  }

  public void onNeighborSignalChanged() {
    if (!(level instanceof ServerLevel serverLevel) || isCatcher()) {
      return;
    }
    if (chargeTicks < 0 && activePelletUuid == null && !pelletCapturedByReceiver && cooldownTicks <= 0
        && !hasExternalPelletClaim(serverLevel)
        && HighEnergyPelletBlock.isReceivingRedstoneSignal(level, worldPosition)) {
      beginCharge(getBlockState());
    }
  }

  public boolean capturePellet(HighEnergyPelletEntity pellet) {
    if (!(level instanceof ServerLevel serverLevel) || !isCatcher() || isActive()) {
      return false;
    }

    capturedOriginDimension = pellet.getOriginDimension();
    capturedOriginPos = pellet.getOriginPos();
    capturedTicksRemaining = captureTimeoutTicks;
    registerReceiverClaim(serverLevel);
    markLauncherPelletCaptured(serverLevel.getServer(), capturedOriginDimension, capturedOriginPos, serverLevel.dimension(), worldPosition);
    setActive(true);
    playBlockSound(receiverBodySoundPosition(), PortalGunRegistries.HEP_RECEIVER_CAPTURE.get(), RECEIVER_CAPTURE_SOUND_VOLUME, 1.0F);
    return true;
  }

  public boolean releaseCapturedPellet() {
    if (!(level instanceof ServerLevel serverLevel) || !isCatcher() || !isActive()) {
      return false;
    }

    Direction facing = getFacing();
    ResourceKey<Level> originDimension = capturedOriginDimension == null ? serverLevel.dimension() : capturedOriginDimension;
    BlockPos originPos = capturedOriginPos == null ? worldPosition : capturedOriginPos;
    HighEnergyPelletEntity pellet = HighEnergyPelletEntity.spawnFromBlock(serverLevel, worldPosition, facing, originDimension, originPos);
    removeReceiverClaim(serverLevel.getServer(), originDimension, originPos, serverLevel.dimension(), worldPosition);
    markLauncherPelletReleased(serverLevel.getServer(), originDimension, originPos, pellet.getUUID());
    clearCapturedReceiverState();
    setActive(false);
    playBlockSound(receiverBodySoundPosition(), PortalGunRegistries.HEP_RECEIVER_RELEASE.get(), RECEIVER_RELEASE_SOUND_VOLUME, 1.0F);
    return true;
  }

  public void onActiveCatcherRemoved() {
    if (level instanceof ServerLevel serverLevel && isCatcher()) {
      clearLauncherCapturedPellet(serverLevel.getServer(), capturedOriginDimension, capturedOriginPos, serverLevel.dimension(), worldPosition);
      clearCapturedReceiverState();
    }
  }

  public void onDestroyed() {
    stopBlockSounds();
  }

  public static void scheduleLauncherRespawn(MinecraftServer server, ResourceKey<Level> dimension, BlockPos pos) {
    if (server == null) {
      return;
    }
    ServerLevel level = server.getLevel(dimension);
    if (level == null || !(level.getBlockEntity(pos) instanceof HighEnergyPelletBlockEntity pelletBlock)
        || pelletBlock.isCatcher()) {
      return;
    }

    pelletBlock.clearLauncherPelletState(RESPAWN_COOLDOWN_TICKS);
  }

  public static void markLauncherPelletCaptured(MinecraftServer server, ResourceKey<Level> launcherDimension, BlockPos launcherPos,
      ResourceKey<Level> receiverDimension, BlockPos receiverPos) {
    HighEnergyPelletBlockEntity pelletBlock = findLauncher(server, launcherDimension, launcherPos);
    if (pelletBlock == null) {
      return;
    }
    pelletBlock.activePelletUuid = null;
    pelletBlock.pelletCapturedByReceiver = true;
    pelletBlock.capturedByReceiverDimension = receiverDimension;
    pelletBlock.capturedByReceiverPos = receiverPos.immutable();
    pelletBlock.cooldownTicks = 0;
    pelletBlock.setChanged();
  }

  public static void markLauncherPelletReleased(MinecraftServer server, ResourceKey<Level> launcherDimension, BlockPos launcherPos,
      UUID pelletUuid) {
    HighEnergyPelletBlockEntity pelletBlock = findLauncher(server, launcherDimension, launcherPos);
    if (pelletBlock == null) {
      return;
    }
    pelletBlock.pelletCapturedByReceiver = false;
    pelletBlock.capturedByReceiverDimension = Level.OVERWORLD;
    pelletBlock.capturedByReceiverPos = BlockPos.ZERO;
    pelletBlock.activePelletUuid = pelletUuid;
    pelletBlock.cooldownTicks = 0;
    pelletBlock.setChanged();
  }

  private void beginCharge(BlockState state) {
    chargeTicks = 0;
    setActive(true, state);
    playBlockSound(PortalGunRegistries.HEP_LAUNCHER_CHARGE.get(), LAUNCHER_CHARGE_SOUND_VOLUME, 1.0F);
  }

  private void tickCharge(ServerLevel level, BlockState state) {
    if (hasExternalPelletClaim(level)) {
      chargeTicks = -1;
      setActive(false, state);
      return;
    }

    chargeTicks++;
    if (chargeTicks == CHARGE_SPAWN_TICK) {
      HighEnergyPelletEntity pellet = HighEnergyPelletEntity.spawnFromBlock(level, worldPosition, getFacing(),
          level.dimension(), worldPosition);
      activePelletUuid = pellet.getUUID();
      setChanged();
    }
    if (chargeTicks >= CHARGE_DURATION_TICKS) {
      chargeTicks = -1;
      setActive(false, state);
    }
  }

  private void tickReceiverLoop(ServerLevel level) {
    if (!isActive()) {
      receiverLoopSoundCooldown = 0;
      return;
    }
    if (receiverLoopSoundCooldown > 0) {
      receiverLoopSoundCooldown--;
      return;
    }
    playBlockSound(level, receiverBodySoundPosition(), PortalGunRegistries.HEP_RECEIVER_LOOP.get(), RECEIVER_LOOP_SOUND_VOLUME, 1.0F);
    receiverLoopSoundCooldown = RECEIVER_LOOP_SOUND_INTERVAL_TICKS;
  }

  private void tickCapturedTimeout(ServerLevel level) {
    if (!isActive()) {
      if (capturedTicksRemaining != 0) {
        removeReceiverClaim(level.getServer(), capturedOriginDimension, capturedOriginPos, level.dimension(), worldPosition);
        capturedTicksRemaining = 0;
        setChanged();
      }
      return;
    }

    if (capturedTicksRemaining <= 0) {
      capturedTicksRemaining = captureTimeoutTicks;
      setChanged();
    }

    syncCapturedLauncher(level);
    capturedTicksRemaining--;
    if (capturedTicksRemaining <= 0) {
      expireCapturedPellet(level);
    }
    else if (capturedTicksRemaining % 20 == 0) {
      setChanged();
    }
  }

  private void expireCapturedPellet(ServerLevel level) {
    clearLauncherCapturedPellet(level.getServer(), capturedOriginDimension, capturedOriginPos, level.dimension(), worldPosition);
    clearCapturedReceiverState();
    setActive(false);
    playBlockSound(level, receiverBodySoundPosition(), PortalGunRegistries.HEP_RECEIVER_RELEASE.get(), RECEIVER_RELEASE_SOUND_VOLUME, 1.0F);
  }

  private void syncCapturedLauncher(ServerLevel level) {
    if (launcherCaptureSyncCooldown > 0) {
      launcherCaptureSyncCooldown--;
      return;
    }
    registerReceiverClaim(level);
    markLauncherPelletCaptured(level.getServer(), capturedOriginDimension, capturedOriginPos, level.dimension(), worldPosition);
    launcherCaptureSyncCooldown = 20;
  }

  private boolean isCapturedReceiverStillHolding(MinecraftServer server) {
    ServerLevel receiverLevel = server.getLevel(capturedByReceiverDimension);
    if (receiverLevel == null) {
      return false;
    }
    if (!receiverLevel.isLoaded(capturedByReceiverPos)) {
      return true;
    }
    if (!(receiverLevel.getBlockEntity(capturedByReceiverPos) instanceof HighEnergyPelletBlockEntity receiver)
        || !receiver.isCatcher() || !receiver.isActive()) {
      return false;
    }
    return worldPosition.equals(receiver.capturedOriginPos) && level != null
        && level.dimension().equals(receiver.capturedOriginDimension);
  }

  private boolean hasExternalPelletClaim(ServerLevel level) {
    return tryAdoptCapturedReceiver(level) || activePelletUuid != null || reclaimActivePellet(level.getServer());
  }

  private boolean tryAdoptCapturedReceiver(ServerLevel level) {
    ReceiverClaim claim = findReceiverClaim(level.getServer(), level.dimension(), worldPosition);
    if (claim == null) {
      return false;
    }

    activePelletUuid = null;
    pelletCapturedByReceiver = true;
    capturedByReceiverDimension = claim.dimension();
    capturedByReceiverPos = claim.pos();
    cooldownTicks = 0;
    setChanged();
    return true;
  }

  private boolean reclaimActivePellet(MinecraftServer server) {
    HighEnergyPelletEntity pellet = findActivePellet(server, level.dimension(), worldPosition);
    if (pellet == null) {
      return false;
    }

    pelletCapturedByReceiver = false;
    capturedByReceiverDimension = Level.OVERWORLD;
    capturedByReceiverPos = BlockPos.ZERO;
    activePelletUuid = pellet.getUUID();
    cooldownTicks = 0;
    setChanged();
    return true;
  }

  private static HighEnergyPelletEntity findActivePellet(MinecraftServer server, ResourceKey<Level> originDimension, BlockPos originPos) {
    if (server == null) {
      return null;
    }
    for (ServerLevel serverLevel : server.getAllLevels()) {
      for (Entity entity : serverLevel.getAllEntities()) {
        if (entity instanceof HighEnergyPelletEntity pellet && !pellet.isRemoved()
            && originDimension.equals(pellet.getOriginDimension()) && originPos.equals(pellet.getOriginPos())) {
          return pellet;
        }
      }
    }
    return null;
  }

  private void registerReceiverClaim(ServerLevel receiverLevel) {
    ACTIVE_RECEIVER_CLAIMS.put(
        new OriginKey(receiverLevel.getServer(), capturedOriginDimension, capturedOriginPos),
        new ReceiverClaim(receiverLevel.dimension(), worldPosition));
  }

  private static ReceiverClaim findReceiverClaim(MinecraftServer server, ResourceKey<Level> originDimension, BlockPos originPos) {
    OriginKey originKey = new OriginKey(server, originDimension, originPos);
    ReceiverClaim claim = ACTIVE_RECEIVER_CLAIMS.get(originKey);
    if (claim == null) {
      return null;
    }

    ServerLevel receiverLevel = server.getLevel(claim.dimension());
    if (receiverLevel == null) {
      ACTIVE_RECEIVER_CLAIMS.remove(originKey);
      return null;
    }
    if (!receiverLevel.isLoaded(claim.pos())) {
      return claim;
    }
    if (receiverLevel.getBlockEntity(claim.pos()) instanceof HighEnergyPelletBlockEntity receiver
        && receiver.isCatcher() && receiver.isActive()
        && originDimension.equals(receiver.capturedOriginDimension) && originPos.equals(receiver.capturedOriginPos)) {
      return claim;
    }

    ACTIVE_RECEIVER_CLAIMS.remove(originKey);
    return null;
  }

  private static void clearLauncherCapturedPellet(MinecraftServer server, ResourceKey<Level> launcherDimension, BlockPos launcherPos,
      ResourceKey<Level> receiverDimension, BlockPos receiverPos) {
    removeReceiverClaim(server, launcherDimension, launcherPos, receiverDimension, receiverPos);

    HighEnergyPelletBlockEntity pelletBlock = findLauncher(server, launcherDimension, launcherPos);
    if (pelletBlock == null || !pelletBlock.pelletCapturedByReceiver
        || !receiverDimension.equals(pelletBlock.capturedByReceiverDimension)
        || !receiverPos.equals(pelletBlock.capturedByReceiverPos)) {
      return;
    }

    pelletBlock.clearLauncherPelletState(RESPAWN_COOLDOWN_TICKS);
  }

  private static void removeReceiverClaim(MinecraftServer server, ResourceKey<Level> originDimension, BlockPos originPos,
      ResourceKey<Level> receiverDimension, BlockPos receiverPos) {
    OriginKey originKey = new OriginKey(server, originDimension, originPos);
    ReceiverClaim claim = ACTIVE_RECEIVER_CLAIMS.get(originKey);
    if (claim != null && receiverDimension.equals(claim.dimension()) && receiverPos.equals(claim.pos())) {
      ACTIVE_RECEIVER_CLAIMS.remove(originKey);
    }
  }

  private void clearLauncherPelletState(int cooldownTicks) {
    pelletCapturedByReceiver = false;
    capturedByReceiverDimension = Level.OVERWORLD;
    capturedByReceiverPos = BlockPos.ZERO;
    activePelletUuid = null;
    this.cooldownTicks = Math.max(this.cooldownTicks, cooldownTicks);
    setChanged();
  }

  private void clearCapturedReceiverState() {
    capturedOriginDimension = Level.OVERWORLD;
    capturedOriginPos = BlockPos.ZERO;
    capturedTicksRemaining = 0;
    setChanged();
  }

  private static HighEnergyPelletBlockEntity findLauncher(MinecraftServer server, ResourceKey<Level> dimension, BlockPos pos) {
    if (server == null || dimension == null || pos == null) {
      return null;
    }
    ServerLevel level = server.getLevel(dimension);
    if (level == null || !level.isLoaded(pos)
        || !(level.getBlockEntity(pos) instanceof HighEnergyPelletBlockEntity pelletBlock)
        || pelletBlock.isCatcher()) {
      return null;
    }
    return pelletBlock;
  }

  public void setCaptureTimeoutTicks(int ticks) {
    captureTimeoutTicks = Mth.clamp(ticks, MIN_CAPTURE_TIMEOUT_TICKS, MAX_CAPTURE_TIMEOUT_TICKS);
    if (capturedTicksRemaining > captureTimeoutTicks) {
      capturedTicksRemaining = captureTimeoutTicks;
    }
    setChanged();
  }

  private void setCapturedTicksRemaining(int ticks) {
    capturedTicksRemaining = Mth.clamp(ticks, 0, captureTimeoutTicks);
    setChanged();
  }

  private boolean isCatcher() {
    return getBlockState().getBlock() instanceof HighEnergyPelletBlock block && block.isCatcher();
  }

  private boolean isActive() {
    BlockState state = getBlockState();
    return state.hasProperty(HighEnergyPelletBlock.ACTIVE) && state.getValue(HighEnergyPelletBlock.ACTIVE);
  }

  private Direction getFacing() {
    BlockState state = getBlockState();
    return state.hasProperty(HighEnergyPelletBlock.FACING) ? state.getValue(HighEnergyPelletBlock.FACING) : Direction.NORTH;
  }

  private void setActive(boolean active) {
    setActive(active, getBlockState());
  }

  private void setActive(boolean active, BlockState state) {
    if (level == null || !state.hasProperty(HighEnergyPelletBlock.ACTIVE)) {
      return;
    }
    if (state.getValue(HighEnergyPelletBlock.ACTIVE) != active) {
      level.setBlock(worldPosition, state.setValue(HighEnergyPelletBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
      if (isCatcher()) {
        HighEnergyPelletBlock.updateReceiverOutput(level, worldPosition, getBlockState());
      }
    }
    setChanged();
    if (!level.isClientSide()) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
  }

  private void playBlockSound(SoundEvent sound, float volume, float pitch) {
    if (level instanceof ServerLevel serverLevel) {
      playBlockSound(serverLevel, frontSoundPosition(), sound, volume, pitch);
    }
  }

  private void playBlockSound(Vec3 position, SoundEvent sound, float volume, float pitch) {
    if (level instanceof ServerLevel serverLevel) {
      playBlockSound(serverLevel, position, sound, volume, pitch);
    }
  }

  private void playBlockSound(ServerLevel serverLevel, Vec3 position, SoundEvent sound, float volume, float pitch) {
    serverLevel.playSound(null, position.x, position.y, position.z, sound, SoundSource.BLOCKS, volume, pitch);
  }

  private void stopBlockSounds() {
    if (!(level instanceof ServerLevel serverLevel)) {
      return;
    }

    Vec3 position = isCatcher() ? receiverBodySoundPosition() : frontSoundPosition();
    if (isCatcher()) {
      stopBlockSound(serverLevel, position, PortalGunRegistries.HEP_RECEIVER_CAPTURE.get());
      stopBlockSound(serverLevel, position, PortalGunRegistries.HEP_RECEIVER_RELEASE.get());
      stopBlockSound(serverLevel, position, PortalGunRegistries.HEP_RECEIVER_LOOP.get());
    }
    else {
      stopBlockSound(serverLevel, position, PortalGunRegistries.HEP_LAUNCHER_CHARGE.get());
    }
  }

  private void stopBlockSound(ServerLevel serverLevel, Vec3 position, SoundEvent sound) {
    ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(sound.getLocation(), SoundSource.BLOCKS);
    for (ServerPlayer player : serverLevel.players()) {
      if (player.distanceToSqr(position) <= STOP_SOUND_DISTANCE_SQR) {
        player.connection.send(packet);
      }
    }
  }

  private Vec3 frontSoundPosition() {
    Direction facing = getFacing();
    return Vec3.atCenterOf(worldPosition).add(
        facing.getStepX() * 0.58D,
        facing.getStepY() * 0.58D,
        facing.getStepZ() * 0.58D);
  }

  private Vec3 receiverBodySoundPosition() {
    Direction attachedSide = getFacing().getOpposite();
    return Vec3.atCenterOf(worldPosition).add(
        attachedSide.getStepX() * 0.375D,
        attachedSide.getStepY() * 0.375D,
        attachedSide.getStepZ() * 0.375D);
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable("container.portalgun.high_energy_pellet_catcher");
  }

  @Override
  public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
    return new HighEnergyPelletCatcherMenu(containerId, inventory, this, settingsData);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    chargeTicks = tag.getInt("chargeTicks");
    cooldownTicks = tag.getInt("cooldownTicks");
    captureTimeoutTicks = tag.contains("captureTimeoutTicks")
        ? Mth.clamp(tag.getInt("captureTimeoutTicks"), MIN_CAPTURE_TIMEOUT_TICKS, MAX_CAPTURE_TIMEOUT_TICKS)
        : DEFAULT_CAPTURE_TIMEOUT_TICKS;
    capturedTicksRemaining = tag.contains("capturedTicksRemaining")
        ? Mth.clamp(tag.getInt("capturedTicksRemaining"), 0, captureTimeoutTicks)
        : (isCatcher() && isActive() ? captureTimeoutTicks : 0);
    pelletCapturedByReceiver = tag.getBoolean("pelletCapturedByReceiver");
    capturedByReceiverDimension = tag.contains("capturedByReceiverDimension")
        ? HighEnergyPelletEntity.readDimension(tag.getString("capturedByReceiverDimension"))
        : Level.OVERWORLD;
    capturedByReceiverPos = tag.contains("capturedByReceiverX")
        ? new BlockPos(tag.getInt("capturedByReceiverX"), tag.getInt("capturedByReceiverY"), tag.getInt("capturedByReceiverZ"))
        : BlockPos.ZERO;
    activePelletUuid = null;
    if (!isCatcher() && tag.hasUUID("activePelletUuid")) {
      cooldownTicks = Math.max(cooldownTicks, RESPAWN_COOLDOWN_TICKS);
    }
    capturedOriginDimension = HighEnergyPelletEntity.readDimension(tag.getString("capturedOriginDimension"));
    capturedOriginPos = tag.contains("capturedOriginX")
        ? new BlockPos(tag.getInt("capturedOriginX"), tag.getInt("capturedOriginY"), tag.getInt("capturedOriginZ"))
        : BlockPos.ZERO;
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.putInt("chargeTicks", chargeTicks);
    tag.putInt("cooldownTicks", cooldownTicks);
    tag.putInt("captureTimeoutTicks", captureTimeoutTicks);
    tag.putInt("capturedTicksRemaining", capturedTicksRemaining);
    tag.putBoolean("pelletCapturedByReceiver", pelletCapturedByReceiver);
    tag.putString("capturedByReceiverDimension", capturedByReceiverDimension.location().toString());
    tag.putInt("capturedByReceiverX", capturedByReceiverPos.getX());
    tag.putInt("capturedByReceiverY", capturedByReceiverPos.getY());
    tag.putInt("capturedByReceiverZ", capturedByReceiverPos.getZ());
    tag.putString("capturedOriginDimension", capturedOriginDimension.location().toString());
    tag.putInt("capturedOriginX", capturedOriginPos.getX());
    tag.putInt("capturedOriginY", capturedOriginPos.getY());
    tag.putInt("capturedOriginZ", capturedOriginPos.getZ());
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    return saveWithoutMetadata(registries);
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  private record OriginKey(MinecraftServer server, ResourceKey<Level> dimension, BlockPos pos) {
    private OriginKey {
      pos = pos.immutable();
    }
  }

  private record ReceiverClaim(ResourceKey<Level> dimension, BlockPos pos) {
    private ReceiverClaim {
      pos = pos.immutable();
    }
  }
}
