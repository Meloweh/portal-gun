package github.meloweh.portalgun.block;

import com.mojang.serialization.MapCodec;
import github.meloweh.portalgun.blockentity.ApertureDispenserBlockEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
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

public class ApertureDispenserBlock extends BaseEntityBlock {
  public static final MapCodec<ApertureDispenserBlock> CODEC = simpleCodec(ApertureDispenserBlock::new);
  public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
  public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
  private static final VoxelShape SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);

  public ApertureDispenserBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any()
        .setValue(FACING, Direction.NORTH)
        .setValue(POWERED, false)
        .setValue(OPEN, false));
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ApertureDispenserBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
    return level.isClientSide()
        ? null
        : createTickerHelper(blockEntityType, PortalGunRegistries.APERTURE_DISPENSER_BLOCK_ENTITY.get(),
            ApertureDispenserBlockEntity::serverTick);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    boolean powered = isReceivingRedstoneSignal(context.getLevel(), context.getClickedPos());
    return defaultBlockState()
        .setValue(FACING, context.getHorizontalDirection().getOpposite())
        .setValue(POWERED, powered);
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
    if (!level.isClientSide() && placer instanceof Player player
        && level.getBlockEntity(pos) instanceof ApertureDispenserBlockEntity dispenser) {
      dispenser.setOwner(player);
    }
  }

  @Override
  public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    return level.getBlockState(pos.above()).is(Blocks.IRON_BLOCK);
  }

  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos,
      BlockPos neighborPos) {
    if (direction == Direction.UP && !canSurvive(state, level, pos)) {
      return Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
  }

  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
    if (level.isClientSide()) {
      return;
    }

    boolean powered = isReceivingRedstoneSignal(level, pos);
    boolean wasPowered = state.getValue(POWERED);
    if (powered != wasPowered) {
      level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
    }
    if (powered && !wasPowered && level.getBlockEntity(pos) instanceof ApertureDispenserBlockEntity dispenser) {
      dispenser.requestManualRelease();
    }
  }

  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (level.isClientSide()) {
      return InteractionResult.SUCCESS;
    }

    if (level.getBlockEntity(pos) instanceof ApertureDispenserBlockEntity dispenser) {
      player.openMenu(dispenser);
      if (player instanceof ServerPlayer serverPlayer) {
        serverPlayer.awardStat(Stats.INSPECT_DISPENSER);
      }
    }
    return InteractionResult.CONSUME;
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
    if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ApertureDispenserBlockEntity dispenser) {
      Containers.dropContents(level, pos, dispenser);
      level.updateNeighbourForOutputSignal(pos, this);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }

  @Override
  protected RenderShape getRenderShape(BlockState state) {
    return RenderShape.MODEL;
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, POWERED, OPEN);
  }

  public static boolean isReceivingRedstoneSignal(SignalGetter level, BlockPos pos) {
    if (level.hasNeighborSignal(pos)) {
      return true;
    }

    BlockPos above = pos.above();
    for (Direction direction : Direction.values()) {
      if (direction != Direction.DOWN && level.hasSignal(above.relative(direction), direction)) {
        return true;
      }
    }

    return false;
  }
}
