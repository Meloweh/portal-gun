package github.meloweh.portalgun.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.ParseResults;
import java.util.List;
import java.util.UUID;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.entity.TurretBulletEntity;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.server.PortalGunServerEvents;
import github.meloweh.portalgun.server.PortalGunWhitelistMode;
import github.meloweh.portalgun.server.PortalGeometry;
import github.meloweh.portalgun.server.PortalLinkManager;
import github.meloweh.portalgun.server.PortalRayTrace;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.CommandEvent;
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

  @GameTest(batch = "whitelist", templateNamespace = "minecraft", template = "bastion/mobs/empty")
  public static void whitelistModeRejectsUnauthorizedTurretSpawns(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    boolean previousWhitelistMode = PortalGunWhitelistMode.WHITELIST_MODE;
    TurretEntity authorizedTurret = null;
    TurretEntity existingUnauthorizedTurret = null;
    try {
      PortalGunWhitelistMode.WHITELIST_MODE = true;

      TurretEntity ownerlessTurret = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), level);
      ownerlessTurret.setPos(helper.absolutePos(new BlockPos(1, 2, 1)).getCenter());
      helper.assertTrue(!level.addFreshEntity(ownerlessTurret),
          "Whitelist mode must reject ownerless turrets at the server entity-join boundary");

      FakePlayer whitelistedOwner = FakePlayerFactory.get(level,
          new GameProfile(UUID.randomUUID(), PortalGunWhitelistMode.WHITELIST[0]));
      authorizedTurret = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), level);
      authorizedTurret.setOwner(whitelistedOwner);
      authorizedTurret.setPos(helper.absolutePos(new BlockPos(2, 2, 1)).getCenter());
      helper.assertTrue(level.addFreshEntity(authorizedTurret),
          "Whitelist mode must allow turrets owned by a whitelisted player");

      PortalGunWhitelistMode.WHITELIST_MODE = false;
      existingUnauthorizedTurret = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), level);
      existingUnauthorizedTurret.setPos(helper.absolutePos(new BlockPos(3, 2, 1)).getCenter());
      helper.assertTrue(level.addFreshEntity(existingUnauthorizedTurret),
          "The test must create an existing ownerless turret before enabling whitelist mode");
      PortalGunWhitelistMode.WHITELIST_MODE = true;
      existingUnauthorizedTurret.tick();
      helper.assertTrue(existingUnauthorizedTurret.isRemoved(),
          "Existing ownerless turrets must discard themselves after whitelist mode is enabled");

      FakePlayer unauthorizedPlayer = FakePlayerFactory.get(level,
          new GameProfile(UUID.randomUUID(), "PortalGunBlockedPlayer"));
      CommandSourceStack source = unauthorizedPlayer.createCommandSourceStack().withPermission(4);
      ParseResults<CommandSourceStack> parseResults = level.getServer().getCommands().getDispatcher()
          .parse("summon portalgun:sentry_turret", source);
      CommandEvent commandEvent = new CommandEvent(parseResults);
      PortalGunServerEvents.onCommand(commandEvent);
      helper.assertTrue(commandEvent.isCanceled(),
          "Whitelist mode must block non-whitelisted players from using /summon for turrets");

      ParseResults<CommandSourceStack> nestedParseResults = level.getServer().getCommands().getDispatcher()
          .parse("execute run summon portalgun:sentry_turret", source);
      CommandEvent nestedCommandEvent = new CommandEvent(nestedParseResults);
      PortalGunServerEvents.onCommand(nestedCommandEvent);
      helper.assertTrue(nestedCommandEvent.isCanceled(),
          "Whitelist mode must block turret summons nested inside /execute");

      helper.assertTrue(SpawnEggItem.byId(PortalGunRegistries.SENTRY_TURRET.get()) == null,
          "The mod must not register a generally obtainable sentry turret spawn egg");
    }
    finally {
      PortalGunWhitelistMode.WHITELIST_MODE = previousWhitelistMode;
      if (authorizedTurret != null && !authorizedTurret.isRemoved()) {
        authorizedTurret.discard();
      }
      if (existingUnauthorizedTurret != null && !existingUnauthorizedTurret.isRemoved()) {
        existingUnauthorizedTurret.discard();
      }
    }

    helper.succeed();
  }

  @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
  public static void turretBulletsCrossDimensionsThroughPortals(GameTestHelper helper) {
    ServerLevel sourceLevel = helper.getLevel();
    ServerLevel destinationLevel = sourceLevel.getServer().getLevel(Level.NETHER);
    helper.assertTrue(destinationLevel != null, "The Nether must be available for the portal traversal test");

    String sourceKey = "gametest:turret_portal:a";
    String destinationKey = "gametest:turret_portal:b";
    PortalLinkManager.removePlaceholderPortal(sourceLevel, sourceKey);
    PortalLinkManager.removePlaceholderPortal(sourceLevel, destinationKey);

    TurretBulletEntity transferredBullet = null;
    Zombie target = null;
    try {
      BlockPos sourcePos = helper.absolutePos(new BlockPos(1, 2, 1));
      BlockPos destinationPos = new BlockPos(0, 80, 0);
      destinationLevel.getChunkAt(destinationPos);
      sourceLevel.setBlockAndUpdate(sourcePos, Blocks.AIR.defaultBlockState());
      destinationLevel.setBlockAndUpdate(destinationPos, Blocks.AIR.defaultBlockState());

      PortalLinkManager.registerPlaceholderPortal(sourceLevel, sourceKey, true, 0x37A6FF,
          Direction.NORTH, Direction.UP, List.of(sourcePos));
      PortalLinkManager.registerPlaceholderPortal(destinationLevel, destinationKey, false, 0xFF9A24,
          Direction.SOUTH, Direction.UP, List.of(destinationPos));

      PortalLinkManager.PortalEndpoint sourceEndpoint = PortalLinkManager.getEndpoint(sourceLevel, sourceKey);
      PortalLinkManager.PortalEndpoint destinationEndpoint = PortalLinkManager.getEndpoint(destinationLevel, destinationKey);
      helper.assertTrue(sourceEndpoint != null && destinationEndpoint != null, "Both portal endpoints must be registered");

      Vec3 sourcePlane = PortalGeometry.planeCenter(sourceEndpoint);
      Vec3 origin = sourcePlane.add(PortalGeometry.directionVector(sourceEndpoint.facing()).scale(0.5D));
      Vec3 direction = PortalGeometry.directionVector(sourceEndpoint.facing()).scale(-1.0D);

      TurretEntity turret = new TurretEntity(PortalGunRegistries.SENTRY_TURRET.get(), sourceLevel);
      turret.setPos(origin.subtract(direction));
      PortalRayTrace.Result trace = PortalRayTrace.trace(sourceLevel, turret, origin, direction, 8.0D, true, null);
      helper.assertTrue(trace.segments().size() >= 2, "The turret laser trace must continue after crossing the portal");
      helper.assertTrue(trace.endLevel() == destinationLevel, "The turret laser trace must finish in the destination dimension");

      TurretBulletEntity.shoot(sourceLevel, turret, origin, direction);
      List<TurretBulletEntity> sourceBullets = sourceLevel.getEntitiesOfClass(
          TurretBulletEntity.class, new AABB(origin, origin).inflate(5.0D));
      helper.assertTrue(sourceBullets.size() == 1, "Exactly one turret bullet must be spawned");

      TurretBulletEntity sourceBullet = sourceBullets.getFirst();
      UUID bulletId = sourceBullet.getUUID();
      sourceBullet.tick();

      helper.assertTrue(sourceBullet.isRemoved(), "The source-dimension bullet must be removed after transfer");
      helper.assertTrue(destinationLevel.getEntity(bulletId) instanceof TurretBulletEntity,
          "The turret bullet must be recreated in the destination dimension");
      transferredBullet = (TurretBulletEntity) destinationLevel.getEntity(bulletId);
      helper.assertTrue(transferredBullet.getOwner() == turret,
          "The transferred bullet must retain its turret owner");

      Vec3 expectedExit = PortalGeometry.planeCenter(destinationEndpoint)
          .add(PortalGeometry.directionVector(destinationEndpoint.facing()).scale(0.05D));
      helper.assertTrue(transferredBullet.position().distanceToSqr(expectedExit) < 0.1D,
          "The transferred bullet must resume immediately outside the destination portal");
      helper.assertTrue(transferredBullet.getDeltaMovement().dot(
          PortalGeometry.directionVector(destinationEndpoint.facing())) > 0.0D,
          "The transferred bullet must travel away from the destination portal");

      target = EntityType.ZOMBIE.create(destinationLevel);
      helper.assertTrue(target != null, "A destination target must be created");
      target.setNoAi(true);
      Vec3 targetEye = expectedExit.add(
          PortalGeometry.directionVector(destinationEndpoint.facing()).scale(2.0D));
      target.setPos(targetEye.x, targetEye.y - target.getEyeHeight(), targetEye.z);
      destinationLevel.addFreshEntity(target);
      float healthBeforeHit = target.getHealth();

      transferredBullet.tick();
      helper.assertTrue(transferredBullet.isRemoved(),
          "The transferred bullet must collide with the destination target");
      helper.assertTrue(target.getHealth() < healthBeforeHit,
          "The transferred bullet must damage the destination target");
    }
    finally {
      if (transferredBullet != null && !transferredBullet.isRemoved()) {
        transferredBullet.discard();
      }
      if (target != null && !target.isRemoved()) {
        target.discard();
      }
      PortalLinkManager.removePlaceholderPortal(sourceLevel, sourceKey);
      PortalLinkManager.removePlaceholderPortal(sourceLevel, destinationKey);
    }

    helper.succeed();
  }
}
