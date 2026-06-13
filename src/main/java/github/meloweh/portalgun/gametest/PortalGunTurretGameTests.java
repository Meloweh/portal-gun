package github.meloweh.portalgun.gametest;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(PortalGunMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PortalGunTurretGameTests {
  private PortalGunTurretGameTests() {}

  @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
  public static void placedTurretsDoNotDespawnAtDistance(GameTestHelper helper) {
    TurretEntity turret = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), helper.getLevel());
    helper.assertTrue(!turret.removeWhenFarAway(Double.MAX_VALUE),
        "Placed turrets must remain persistent regardless of player distance");
    helper.succeed();
  }
}
