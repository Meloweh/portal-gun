package github.meloweh.portalgun.item;

import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.entity.TurretVariant;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGunPrivateMode;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TurretItem extends Item {
  private final TurretVariant variant;

  public TurretItem(TurretVariant variant, Properties properties) {
    super(properties);
    this.variant = variant;
  }

  public TurretVariant getVariant() {
    return variant;
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    Player player = context.getPlayer();
    if (player != null && !PortalGunPrivateMode.canOwnRestrictedItems(player)) {
      return InteractionResult.FAIL;
    }

    Vec3 position = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
    float playerYaw = player == null ? 0.0F : player.getYRot();
    float yaw = Mth.wrapDegrees(Math.round(playerYaw / 45.0F) * 45.0F);

    TurretEntity turret = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), level);
    TurretVariant placedVariant = variant;
    int oracleChance = PortalGunConfig.TURRET_ORACLE_CHANCE.get();
    if (variant == TurretVariant.SENTRY && oracleChance >= 0 && level.getRandom().nextInt(oracleChance + 1) == 0) {
      placedVariant = TurretVariant.ORACLE;
    }
    turret.setVariant(placedVariant);
    if (player != null) {
      turret.setOwner(player);
    }
    turret.moveTo(position.x, position.y, position.z, yaw, 0.0F);
    turret.initializePlacedYaw(yaw);
    if (!level.noCollision(turret)) {
      return InteractionResult.FAIL;
    }

    if (!level.isClientSide()) {
      level.addFreshEntity(turret);
      if (player == null || !player.hasInfiniteMaterials()) {
        context.getItemInHand().shrink(1);
      }
    }
    return InteractionResult.sidedSuccess(level.isClientSide());
  }
}
