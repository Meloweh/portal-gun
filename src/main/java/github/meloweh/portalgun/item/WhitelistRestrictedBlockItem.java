package github.meloweh.portalgun.item;

import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class WhitelistRestrictedBlockItem extends BlockItem {
  public WhitelistRestrictedBlockItem(Block block, Properties properties) {
    super(block, properties);
  }

  @Override
  protected boolean canPlace(BlockPlaceContext context, BlockState state) {
    Player player = context.getPlayer();
    return (player == null || PortalGunWhitelistMode.canOwnModItems(player)) && super.canPlace(context, state);
  }
}
