package github.meloweh.portalgun.server;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public final class PortalFluidTransfer {
  private static final double DESTINATION_CELL_MAX_DISTANCE_SQR = 0.76D;
  private static final int OUTLET_STALE_TICKS = 6;
  private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> ACTIVE_OUTLETS = new HashMap<>();

  private PortalFluidTransfer() {}

  public static void tick(ServerLevel level) {
    for (PortalEndpoint source : PortalLinkManager.getEndpoints(level)) {
      PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(level, source.portalKey());
      if (destination == null || source.portalKey().equals(destination.portalKey())) {
        continue;
      }

      ServerLevel destinationLevel = level.getServer().getLevel(destination.dimension());
      if (destinationLevel == null) {
        continue;
      }

      transferFluid(level, source, destinationLevel, destination);
    }
    cleanupInactiveOutlets(level);
  }

  public static void clear() {
    ACTIVE_OUTLETS.clear();
  }

  public static boolean isMaintainedPortalFluidOutlet(Level level, BlockPos pos) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return false;
    }

    Map<BlockPos, Long> outlets = ACTIVE_OUTLETS.get(serverLevel.dimension());
    if (outlets == null) {
      return false;
    }

    Long lastActive = outlets.get(pos);
    return lastActive != null && serverLevel.getGameTime() - lastActive <= OUTLET_STALE_TICKS;
  }

  private static void transferFluid(ServerLevel sourceLevel, PortalEndpoint source, ServerLevel destinationLevel, PortalEndpoint destination) {
    for (BlockPos sourcePortalPos : source.positions()) {
      FluidState sourceFluid = strongestTouchingFluid(sourceLevel, sourcePortalPos, source.facing());
      if (sourceFluid == null || !canFlowIntoDimension(sourceFluid, destinationLevel)) {
        continue;
      }

      BlockPos destinationPortalPos = correspondingDestinationPortalPos(source, destination, sourcePortalPos);
      if (destinationPortalPos == null) {
        continue;
      }

      BlockPos destinationFluidPos = destinationFluidPos(destination, destinationPortalPos);
      FluidState outgoingFluid = flowingFluidThroughPortal(sourceFluid, destination.facing());
      if (outgoingFluid != null) {
        placeFluid(destinationLevel, destinationFluidPos, outgoingFluid);
        if (destination.entityBacked()) {
          maintainOutlet(destinationLevel, destinationFluidPos, outgoingFluid);
        }
      }
    }
  }

  private static BlockPos destinationFluidPos(PortalEndpoint destination, BlockPos destinationPortalPos) {
    return destination.entityBacked() ? destinationPortalPos : destinationPortalPos.relative(destination.facing());
  }

  private static FluidState strongestTouchingFluid(ServerLevel level, BlockPos portalPos, Direction facing) {
    FluidState best = strongestFluid(null, fluidSourceCandidate(level, portalPos));
    return strongestFluid(best, level.getFluidState(portalPos.relative(facing)));
  }

  private static FluidState fluidSourceCandidate(ServerLevel level, BlockPos pos) {
    FluidState fluid = level.getFluidState(pos);
    if (!fluid.isSource() && isMaintainedPortalFluidOutlet(level, pos)) {
      return Fluids.EMPTY.defaultFluidState();
    }
    return fluid;
  }

  private static FluidState strongestFluid(FluidState best, FluidState candidate) {
    if (candidate.isEmpty()) {
      return best;
    }
    if (best == null || candidate.isSource() && !best.isSource() || candidate.getAmount() > best.getAmount()) {
      return candidate;
    }
    return best;
  }

  private static BlockPos correspondingDestinationPortalPos(PortalEndpoint source, PortalEndpoint destination, BlockPos sourcePortalPos) {
    PortalTransform transform = PortalTransform.between(source, destination);
    Vec3 destinationCellCenter = transform.destinationPlaneCenter()
        .add(transform.transformPlanarOffset(Vec3.atCenterOf(sourcePortalPos).subtract(transform.sourcePlaneCenter())))
        .add(transform.destinationNormal().scale(0.5D));

    BlockPos rounded = BlockPos.containing(destinationCellCenter);
    if (destination.positions().contains(rounded)) {
      return rounded;
    }

    BlockPos nearest = null;
    double nearestDistance = Double.MAX_VALUE;
    for (BlockPos destinationPos : destination.positions()) {
      double distance = Vec3.atCenterOf(destinationPos).distanceToSqr(destinationCellCenter);
      if (distance < nearestDistance) {
        nearestDistance = distance;
        nearest = destinationPos;
      }
    }
    return nearestDistance <= DESTINATION_CELL_MAX_DISTANCE_SQR ? nearest : null;
  }

  private static boolean placeFluid(ServerLevel level, BlockPos pos, FluidState sourceFluid) {
    if (!level.isLoaded(pos)) {
      return false;
    }

    BlockState existing = level.getBlockState(pos);
    FluidState existingFluid = existing.getFluidState();
    if (!existing.isAir() && !existingFluid.getType().isSame(sourceFluid.getType())) {
      return false;
    }
    if (existing.is(PortalGunRegistries.PORTAL_BLOCK.get())) {
      return false;
    }
    if (existingFluid.getType().isSame(sourceFluid.getType()) && (existingFluid.isSource() || existingFluid.getAmount() >= sourceFluid.getAmount())) {
      return false;
    }

    BlockState fluidBlock = sourceFluid.createLegacyBlock();
    if (!level.setBlock(pos, fluidBlock, Block.UPDATE_ALL)) {
      return false;
    }

    FluidState placedFluid = fluidBlock.getFluidState();
    level.scheduleTick(pos, placedFluid.getType(), placedFluid.getType().getTickDelay(level));
    return true;
  }

  private static void maintainOutlet(ServerLevel level, BlockPos pos, FluidState expectedFluid) {
    if (!level.isLoaded(pos) || expectedFluid.isSource() || expectedFluid.isEmpty()) {
      return;
    }

    FluidState existingFluid = level.getFluidState(pos);
    if (!existingFluid.getType().isSame(expectedFluid.getType()) || existingFluid.isSource()) {
      return;
    }

    ACTIVE_OUTLETS
        .computeIfAbsent(level.dimension(), ignored -> new HashMap<>())
        .put(pos.immutable(), level.getGameTime());
    level.scheduleTick(pos, existingFluid.getType(), existingFluid.getType().getTickDelay(level));
  }

  private static void cleanupInactiveOutlets(ServerLevel level) {
    Map<BlockPos, Long> outlets = ACTIVE_OUTLETS.get(level.dimension());
    if (outlets == null) {
      return;
    }

    long cutoff = level.getGameTime() - OUTLET_STALE_TICKS;
    for (Iterator<Map.Entry<BlockPos, Long>> iterator = outlets.entrySet().iterator(); iterator.hasNext();) {
      Map.Entry<BlockPos, Long> entry = iterator.next();
      if (entry.getValue() >= cutoff) {
        continue;
      }

      FluidState fluid = level.getFluidState(entry.getKey());
      if (!fluid.isEmpty() && !fluid.isSource()) {
        level.scheduleTick(entry.getKey(), fluid.getType(), 1);
      }
      iterator.remove();
    }

    if (outlets.isEmpty()) {
      ACTIVE_OUTLETS.remove(level.dimension());
    }
  }

  private static boolean canFlowIntoDimension(FluidState sourceFluid, ServerLevel destinationLevel) {
    return !destinationLevel.dimensionType().ultraWarm() || !sourceFluid.getType().isSame(Fluids.WATER);
  }

  private static FluidState flowingFluidThroughPortal(FluidState sourceFluid, Direction destinationFacing) {
    if (!(sourceFluid.getType() instanceof FlowingFluid flowingFluid)) {
      return null;
    }

    int outgoingAmount = Math.min(7, sourceFluid.getAmount() - 1);
    if (outgoingAmount <= 0) {
      return null;
    }
    return flowingFluid.getFlowing(outgoingAmount, destinationFacing == Direction.DOWN);
  }
}
