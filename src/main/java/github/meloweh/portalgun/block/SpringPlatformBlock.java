package github.meloweh.portalgun.block;

import com.mojang.serialization.MapCodec;
import github.meloweh.portalgun.blockentity.SpringPlatformBlockEntity;
import github.meloweh.portalgun.entity.PortalProjectile;
import github.meloweh.portalgun.entity.TurretBulletEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SpringPlatformBlock extends BaseEntityBlock {
  public static final MapCodec<SpringPlatformBlock> CODEC = simpleCodec(SpringPlatformBlock::new);
  public static final DirectionProperty FACING = BlockStateProperties.FACING;
  public static final DirectionProperty LAUNCH_DIRECTION = DirectionProperty.create("launch_direction", Direction.Plane.HORIZONTAL);
  public static final DirectionProperty PAIR_DIRECTION = DirectionProperty.create("pair_direction");
  public static final BooleanProperty SECONDARY = BooleanProperty.create("secondary");
  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
  private static final String LAUNCH_COOLDOWN_TAG = "portalgunSpringPlatformCooldown";
  private static final int LAUNCH_COOLDOWN_TICKS = 10;
  private static final double DEFAULT_HORIZONTAL_STRENGTH = SpringPlatformBlockEntity.DEFAULT_HORIZONTAL_STRENGTH_CENTI / 100.0D;
  private static final double DEFAULT_VERTICAL_STRENGTH = SpringPlatformBlockEntity.DEFAULT_VERTICAL_STRENGTH_CENTI / 100.0D;
  private static final VoxelShape UP_SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);
  private static final VoxelShape DOWN_SHAPE = box(0.0D, 14.0D, 0.0D, 16.0D, 16.0D, 16.0D);
  private static final VoxelShape NORTH_SHAPE = box(0.0D, 0.0D, 14.0D, 16.0D, 16.0D, 16.0D);
  private static final VoxelShape SOUTH_SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 2.0D);
  private static final VoxelShape WEST_SHAPE = box(14.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
  private static final VoxelShape EAST_SHAPE = box(0.0D, 0.0D, 0.0D, 2.0D, 16.0D, 16.0D);

  public SpringPlatformBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any()
        .setValue(FACING, Direction.UP)
        .setValue(LAUNCH_DIRECTION, Direction.NORTH)
        .setValue(PAIR_DIRECTION, Direction.NORTH)
        .setValue(SECONDARY, false)
        .setValue(POWERED, false));
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new SpringPlatformBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    Direction facing = context.getClickedFace();
    Direction launchDirection = facing.getAxis().isHorizontal() ? facing : context.getHorizontalDirection();
    Direction pairDirection = choosePairDirection(context, facing, launchDirection);
    BlockState state = defaultBlockState()
        .setValue(FACING, facing)
        .setValue(LAUNCH_DIRECTION, launchDirection)
        .setValue(PAIR_DIRECTION, pairDirection)
        .setValue(SECONDARY, false);
    return state.setValue(POWERED, isPairReceivingRedstoneSignal(context.getLevel(), context.getClickedPos(), state));
  }

  private static Direction choosePairDirection(BlockPlaceContext context, Direction facing, Direction launchDirection) {
    if (facing.getAxis().isVertical()) {
      return launchDirection;
    }

    Direction preferred = context.getPlayer() != null && context.getPlayer().getXRot() > 0.0F ? Direction.DOWN : Direction.UP;
    BlockPos preferredPos = context.getClickedPos().relative(preferred);
    if (context.getLevel().getBlockState(preferredPos).canBeReplaced(BlockPlaceContext.at(context, preferredPos, facing))) {
      return preferred;
    }
    return preferred.getOpposite();
  }

  public BlockPos secondaryPos(BlockPos primaryPos, BlockState primaryState) {
    return primaryPos.relative(primaryState.getValue(PAIR_DIRECTION));
  }

  public BlockState secondaryState(BlockState primaryState) {
    return primaryState.setValue(SECONDARY, true);
  }

  public BlockPos pairedPos(BlockPos pos, BlockState state) {
    Direction direction = state.getValue(PAIR_DIRECTION);
    return state.getValue(SECONDARY) ? pos.relative(direction.getOpposite()) : pos.relative(direction);
  }

  @Override
  public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    Direction facing = state.getValue(FACING);
    BlockPos supportPos = pos.relative(facing.getOpposite());
    return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
  }

  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
    if (!canSurvive(state, level, pos)) {
      return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
    }

    Direction pairDirection = state.getValue(SECONDARY) ? state.getValue(PAIR_DIRECTION).getOpposite() : state.getValue(PAIR_DIRECTION);
    if (direction == pairDirection && !isMatchingPair(state, neighborState)) {
      return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
  }

  private static boolean isMatchingPair(BlockState state, BlockState other) {
    return other.getBlock() instanceof SpringPlatformBlock
        && other.getValue(FACING) == state.getValue(FACING)
        && other.getValue(LAUNCH_DIRECTION) == state.getValue(LAUNCH_DIRECTION)
        && other.getValue(PAIR_DIRECTION) == state.getValue(PAIR_DIRECTION)
        && other.getValue(SECONDARY) != state.getValue(SECONDARY);
  }

  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
    if (!level.isClientSide()) {
      updatePoweredState(level, pos, state);
    }
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
    if (!newState.is(this)) {
      BlockPos pairedPos = pairedPos(pos, state);
      BlockState pairedState = level.getBlockState(pairedPos);
      if (isMatchingPair(state, pairedState)) {
        level.removeBlock(pairedPos, false);
      }
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.INVISIBLE;
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return shapeFor(state.getValue(FACING));
  }

  @Override
  public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return shapeFor(state.getValue(FACING));
  }

  private static VoxelShape shapeFor(Direction facing) {
    return switch (facing) {
      case DOWN -> DOWN_SHAPE;
      case NORTH -> NORTH_SHAPE;
      case SOUTH -> SOUTH_SHAPE;
      case WEST -> WEST_SHAPE;
      case EAST -> EAST_SHAPE;
      case UP -> UP_SHAPE;
    };
  }

  @Override
  public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    launchEntity(state, level, pos, entity);
  }

  @Override
  public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
    if (state.getValue(FACING) == Direction.UP) {
      launchEntity(state, level, pos, entity);
    }
    super.stepOn(level, pos, state, entity);
  }

  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (level.isClientSide()) {
      return InteractionResult.SUCCESS;
    }

    SpringPlatformBlockEntity settings = settingsBlockEntity(level, pos, state);
    if (settings != null) {
      player.openMenu(settings);
      return InteractionResult.CONSUME;
    }
    return InteractionResult.PASS;
  }

  private static void launchEntity(BlockState state, Level level, BlockPos pos, Entity entity) {
    if (level.isClientSide() || entity instanceof PortalProjectile || entity instanceof TurretBulletEntity || entity.isSpectator()) {
      return;
    }

    long gameTime = level.getGameTime();
    if (entity.getPersistentData().getLong(LAUNCH_COOLDOWN_TAG) > gameTime) {
      return;
    }

    Vec3 launch = launchVector(state, level, pos);
    if (launch.lengthSqr() < 1.0E-7D) {
      return;
    }

    entity.getPersistentData().putLong(LAUNCH_COOLDOWN_TAG, gameTime + LAUNCH_COOLDOWN_TICKS);
    triggerLaunchAnimation(state, level, pos);
    entity.setDeltaMovement(launch);
    entity.setOnGround(false);
    entity.resetFallDistance();
    entity.hasImpulse = true;
    if (entity instanceof ServerPlayer player) {
      player.connection.send(new ClientboundSetEntityMotionPacket(player));
    }
    level.playSound(null, pos, PortalGunRegistries.SPRING_PLATFORM_LAUNCH.get(), SoundSource.BLOCKS, 0.55F, 1.0F);
  }

  private static void triggerLaunchAnimation(BlockState state, Level level, BlockPos pos) {
    triggerLaunchAnimation(level, pos);
    if (state.getBlock() instanceof SpringPlatformBlock springPlatform) {
      triggerLaunchAnimation(level, springPlatform.pairedPos(pos, state));
    }
  }

  private static void triggerLaunchAnimation(Level level, BlockPos pos) {
    if (level.getBlockEntity(pos) instanceof SpringPlatformBlockEntity springPlatform) {
      springPlatform.triggerLaunch();
    }
  }

  private static Vec3 launchVector(BlockState state, Level level, BlockPos pos) {
    Direction facing = state.getValue(FACING);
    SpringPlatformBlockEntity settings = settingsBlockEntity(level, pos, state);
    double horizontalStrength = settings == null ? DEFAULT_HORIZONTAL_STRENGTH : settings.getHorizontalLaunchStrength();
    double verticalStrength = settings == null ? DEFAULT_VERTICAL_STRENGTH : settings.getVerticalLaunchStrength();
    if (facing.getAxis().isVertical()) {
      Direction launchDirection = state.getValue(LAUNCH_DIRECTION);
      return new Vec3(launchDirection.getStepX() * horizontalStrength, facing.getStepY() * verticalStrength,
          launchDirection.getStepZ() * horizontalStrength);
    }
    return new Vec3(facing.getStepX() * horizontalStrength, verticalStrength, facing.getStepZ() * horizontalStrength);
  }

  @Nullable
  private static SpringPlatformBlockEntity settingsBlockEntity(Level level, BlockPos pos, BlockState state) {
    if (!(state.getBlock() instanceof SpringPlatformBlock springPlatform)) {
      return null;
    }

    BlockPos settingsPos = state.getValue(SECONDARY) ? springPlatform.pairedPos(pos, state) : pos;
    BlockState settingsState = level.getBlockState(settingsPos);
    if (settingsState.getBlock() instanceof SpringPlatformBlock
        && !settingsState.getValue(SECONDARY)
        && isMatchingPair(state, settingsState)
        && level.getBlockEntity(settingsPos) instanceof SpringPlatformBlockEntity springPlatformEntity) {
      return springPlatformEntity;
    }
    if (!state.getValue(SECONDARY) && level.getBlockEntity(pos) instanceof SpringPlatformBlockEntity springPlatformEntity) {
      return springPlatformEntity;
    }
    return null;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, LAUNCH_DIRECTION, PAIR_DIRECTION, SECONDARY, POWERED);
  }

  private static void updatePoweredState(Level level, BlockPos pos, BlockState state) {
    boolean powered = isPairReceivingRedstoneSignal(level, pos, state);
    setPoweredState(level, pos, state, powered);

    if (state.getBlock() instanceof SpringPlatformBlock springPlatform) {
      BlockPos pairedPos = springPlatform.pairedPos(pos, state);
      BlockState pairedState = level.getBlockState(pairedPos);
      if (isMatchingPair(state, pairedState)) {
        setPoweredState(level, pairedPos, pairedState, powered);
      }
    }
  }

  private static void setPoweredState(Level level, BlockPos pos, BlockState state, boolean powered) {
    if (state.hasProperty(POWERED) && state.getValue(POWERED) != powered) {
      level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
    }
  }

  private static boolean isPairReceivingRedstoneSignal(Level level, BlockPos pos, BlockState state) {
    if (level.hasNeighborSignal(pos)) {
      return true;
    }
    if (state.getBlock() instanceof SpringPlatformBlock springPlatform) {
      BlockPos pairedPos = springPlatform.pairedPos(pos, state);
      return level.hasNeighborSignal(pairedPos);
    }
    return false;
  }
}
