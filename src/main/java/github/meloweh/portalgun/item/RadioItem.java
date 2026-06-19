package github.meloweh.portalgun.item;

import github.meloweh.portalgun.entity.RadioEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RadioItem extends Item {
  public RadioItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    Player player = context.getPlayer();
    if (player != null && !PortalGunWhitelistMode.canOwnModItems(player)) {
      return InteractionResult.FAIL;
    }

    Vec3 position = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
    float playerYaw = player == null ? 0.0F : player.getYRot();
    float yaw = Mth.wrapDegrees(Math.round(playerYaw / 45.0F) * 45.0F);
    RadioEntity radio = new RadioEntity(PortalGunRegistries.RADIO.get(), level);
    radio.moveTo(position.x, position.y, position.z, yaw, 0.0F);
    if (!level.noCollision(radio)) {
      return InteractionResult.FAIL;
    }

    if (!level.isClientSide()) {
      level.addFreshEntity(radio);
      if (player == null || !player.hasInfiniteMaterials()) {
        context.getItemInHand().shrink(1);
      }
    }
    return InteractionResult.sidedSuccess(level.isClientSide());
  }
}
