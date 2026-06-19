package github.meloweh.portalgun.block;

import com.mojang.serialization.MapCodec;
import github.meloweh.portalgun.blockentity.HighEnergyPelletBlockEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class HighEnergyPelletBlock extends BaseEntityBlock {
  public static final DirectionProperty FACING = BlockStateProperties.FACING;
  public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
  private static final VoxelShape FULL_SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
  private static final VoxelShape CATCHER_DOWN_SHAPE = box(0.0D, 12.0D, 0.0D, 16.0D, 16.0D, 16.0D);
  private static final VoxelShape CATCHER_UP_SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D);
  private static final VoxelShape CATCHER_NORTH_SHAPE = box(0.0D, 0.0D, 12.0D, 16.0D, 16.0D, 16.0D);
  private static final VoxelShape CATCHER_SOUTH_SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 4.0D);
  private static final VoxelShape CATCHER_WEST_SHAPE = box(12.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
  private static final VoxelShape CATCHER_EAST_SHAPE = box(0.0D, 0.0D, 0.0D, 4.0D, 16.0D, 16.0D);

  private final boolean catcher;
  private final MapCodec<HighEnergyPelletBlock> codec;

  public HighEnergyPelletBlock(boolean catcher, Properties properties) {
    super(properties);
    this.catcher = catcher;
    this.codec = simpleCodec(props -> new HighEnergyPelletBlock(catcher, props));
    registerDefaultState(stateDefinition.any()
        .setValue(FACING, Direction.NORTH)
        .setValue(ACTIVE, false));
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return codec;
  }

  public boolean isCatcher() {
    return catcher;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new HighEnergyPelletBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
    return level.isClientSide()
        ? null
        : createTickerHelper(blockEntityType, PortalGunRegistries.HIGH_ENERGY_PELLET_BLOCK_ENTITY.get(),
            HighEnergyPelletBlockEntity::serverTick);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    Direction facing = context.getClickedFace();
    return defaultBlockState()
        .setValue(FACING, facing)
        .setValue(ACTIVE, false);
  }

  @Override
  public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    Direction facing = state.getValue(FACING);
    BlockPos supportPos = pos.relative(facing.getOpposite());
    return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
  }

  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos,
      BlockPos neighborPos) {
    if (direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos)) {
      return Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
  }

  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
    if (!level.isClientSide() && level.getBlockEntity(pos) instanceof HighEnergyPelletBlockEntity pelletBlock) {
      pelletBlock.onNeighborSignalChanged();
    }
  }

  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (!catcher) {
      return InteractionResult.PASS;
    }
    if (!state.getValue(ACTIVE) || !player.isShiftKeyDown()) {
      if (level.isClientSide()) {
        return InteractionResult.SUCCESS;
      }
      if (level.getBlockEntity(pos) instanceof HighEnergyPelletBlockEntity pelletBlock) {
        player.openMenu(pelletBlock);
        return InteractionResult.CONSUME;
      }
      return InteractionResult.PASS;
    }
    if (level.isClientSide()) {
      return InteractionResult.SUCCESS;
    }
    if (level.getBlockEntity(pos) instanceof HighEnergyPelletBlockEntity pelletBlock && pelletBlock.releaseCapturedPellet()) {
      return InteractionResult.CONSUME;
    }
    return InteractionResult.PASS;
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
    if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof HighEnergyPelletBlockEntity pelletBlock) {
      pelletBlock.onDestroyed();
    }
    if (!state.is(newState.getBlock()) && catcher && state.getValue(ACTIVE)) {
      if (level.getBlockEntity(pos) instanceof HighEnergyPelletBlockEntity pelletBlock) {
        pelletBlock.onActiveCatcherRemoved();
      }
      updateReceiverOutput(level, pos, state);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }

  @Override
  protected boolean isSignalSource(BlockState state) {
    return catcher;
  }

  @Override
  protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
    return catcher && state.getValue(ACTIVE) ? 15 : 0;
  }

  @Override
  protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
    return catcher && state.getValue(ACTIVE) && direction == state.getValue(FACING) ? 15 : 0;
  }

  @Override
  protected RenderShape getRenderShape(BlockState state) {
    return RenderShape.MODEL;
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return catcher && state.getValue(ACTIVE) ? catcherShape(state.getValue(FACING)) : FULL_SHAPE;
  }

  @Override
  public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return getShape(state, level, pos, context);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, ACTIVE);
  }

  public static boolean isReceivingRedstoneSignal(SignalGetter level, BlockPos pos) {
    return level.hasNeighborSignal(pos);
  }

  public static void updateReceiverOutput(Level level, BlockPos pos, BlockState state) {
    Block block = state.getBlock();
    level.updateNeighborsAt(pos, block);
    level.updateNeighborsAt(pos.relative(state.getValue(FACING)), block);
    level.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), block);
  }

  private static VoxelShape catcherShape(Direction facing) {
    return switch (facing) {
      case DOWN -> CATCHER_DOWN_SHAPE;
      case UP -> CATCHER_UP_SHAPE;
      case NORTH -> CATCHER_NORTH_SHAPE;
      case SOUTH -> CATCHER_SOUTH_SHAPE;
      case WEST -> CATCHER_WEST_SHAPE;
      case EAST -> CATCHER_EAST_SHAPE;
    };
  }
}
