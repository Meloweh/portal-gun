package github.meloweh.portalgun.item;

import github.meloweh.portalgun.block.SpringPlatformBlock;
import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

public class SpringPlatformItem extends BlockItem {
  public SpringPlatformItem(Block block, Properties properties) {
    super(block, properties);
  }

  @Override
  protected boolean canPlace(BlockPlaceContext context, BlockState state) {
    Player player = context.getPlayer();
    if (player != null && !PortalGunWhitelistMode.canOwnModItems(player)) {
      return false;
    }

    if (!(state.getBlock() instanceof SpringPlatformBlock springPlatform) || !super.canPlace(context, state)) {
      return false;
    }

    BlockPos secondaryPos = springPlatform.secondaryPos(context.getClickedPos(), state);
    BlockState secondaryState = springPlatform.secondaryState(state);
    Level level = context.getLevel();
    BlockPlaceContext secondaryContext = BlockPlaceContext.at(context, secondaryPos, state.getValue(SpringPlatformBlock.FACING));
    CollisionContext collisionContext = player == null ? CollisionContext.empty() : CollisionContext.of(player);
    return level.getBlockState(secondaryPos).canBeReplaced(secondaryContext)
        && secondaryState.canSurvive(level, secondaryPos)
        && level.isUnobstructed(secondaryState, secondaryPos, collisionContext);
  }

  @Override
  protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
    if (!(state.getBlock() instanceof SpringPlatformBlock springPlatform)) {
      return super.placeBlock(context, state);
    }

    Level level = context.getLevel();
    BlockPos primaryPos = context.getClickedPos();
    BlockPos secondaryPos = springPlatform.secondaryPos(primaryPos, state);
    BlockState secondaryState = springPlatform.secondaryState(state);
    if (!level.setBlock(primaryPos, state, Block.UPDATE_ALL)) {
      return false;
    }
    if (!level.setBlock(secondaryPos, secondaryState, Block.UPDATE_ALL)) {
      level.removeBlock(primaryPos, false);
      return false;
    }
    return true;
  }

  @Override
  public String getDescriptionId(ItemStack stack) {
    return getOrCreateDescriptionId();
  }
}
