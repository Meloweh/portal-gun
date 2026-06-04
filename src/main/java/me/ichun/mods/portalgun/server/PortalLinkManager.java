package me.ichun.mods.portalgun.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import me.ichun.mods.portalgun.network.PortalAvailabilityPacket;
import me.ichun.mods.portalgun.network.PortalGunNetwork;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PortalLinkManager {
  private static final Map<ResourceKey<Level>, Map<String, PortalEndpoint>> ENDPOINTS = new HashMap<>();
  private static final String TAG_LAST_PORTAL_TICK = "portalgunLastPortalTick";
  private static final int TELEPORT_COOLDOWN_TICKS = 10;

  private PortalLinkManager() {}

  public static void registerPlaceholderPortal(Level level, String portalKey, boolean typeA, int colour, Direction facing, Direction extension, List<BlockPos> positions) {
    if (level.isClientSide()) {
      return;
    }

    PortalEndpoint endpoint = new PortalEndpoint(level.dimension(), portalKey, typeA, colour, facing, extension, List.copyOf(positions), averageCenter(positions));
    PortalEndpoint previous = ENDPOINTS.computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(portalKey, endpoint);
    if (!endpoint.equals(previous)) {
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, true));
    }
  }

  public static void registerFromBlockEntity(Level level, PortalBlockEntity portal) {
    registerPlaceholderPortal(level, portal.getPortalKey(), portal.isTypeA(), portal.getColour(), portal.getFacing(), portal.getExtension(), getPortalPositions(portal));
  }

  public static boolean removePlaceholderPortal(Level level, String portalKey) {
    PortalEndpoint endpoint = removeEndpoint(level, portalKey);
    if (endpoint == null) {
      return false;
    }

    boolean removed = false;
    for (BlockPos pos : endpoint.positions()) {
      if (level.getBlockState(pos).is(PortalGunRegistries.PORTAL_BLOCK.get())) {
        level.removeBlock(pos, false);
        removed = true;
      }
    }
    return removed;
  }

  public static void forgetIfEndpointContains(Level level, String portalKey, BlockPos pos) {
    Map<String, PortalEndpoint> byKey = ENDPOINTS.get(level.dimension());
    if (byKey == null) {
      return;
    }

    PortalEndpoint endpoint = byKey.get(portalKey);
    if (endpoint != null && endpoint.positions().contains(pos)) {
      byKey.remove(portalKey);
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, false));
      if (byKey.isEmpty()) {
        ENDPOINTS.remove(level.dimension());
      }
    }
  }

  public static void syncAvailabilityTo(ServerPlayer player) {
    for (Map<String, PortalEndpoint> endpointsByKey : ENDPOINTS.values()) {
      for (String portalKey : endpointsByKey.keySet()) {
        PortalGunNetwork.sendToPlayer(player, new PortalAvailabilityPacket(portalKey, true));
      }
    }
  }

  public static void clear() {
    ENDPOINTS.clear();
  }

  public static void tickPortalTriggers(Level level) {
    if (level.isClientSide()) {
      return;
    }

    Map<String, PortalEndpoint> byKey = ENDPOINTS.get(level.dimension());
    if (byKey == null || byKey.isEmpty()) {
      return;
    }

    for (PortalEndpoint endpoint : List.copyOf(byKey.values())) {
      if (getEndpoint(level, pairedKey(endpoint.portalKey())) == null) {
        continue;
      }

      AABB triggerBounds = triggerBounds(endpoint);
      for (Entity entity : level.getEntities((Entity) null, triggerBounds, PortalLinkManager::canTriggerPortal)) {
        handleEntityInside(level, BlockPos.containing(endpoint.center()), entity, endpoint.portalKey());
      }
    }
  }

  public static void handleEntityInside(Level level, BlockPos portalPos, Entity entity, String portalKey) {
    if (level.isClientSide() || entity.isPassenger() || entity.isVehicle() || entity.isRemoved() || entity.isOnPortalCooldown()) {
      return;
    }
    if (entity.tickCount - entity.getPersistentData().getInt(TAG_LAST_PORTAL_TICK) < TELEPORT_COOLDOWN_TICKS) {
      return;
    }

    PortalEndpoint source = getEndpoint(level, portalKey);
    PortalEndpoint destination = getEndpoint(level, pairedKey(portalKey));
    if (source == null || destination == null) {
      return;
    }

    Vec3 transformedOffset = transformOffset(entity.position().subtract(source.center()), source, destination);
    double exitDistance = Math.max(0.65D, entity.getBbWidth() + 0.25D);
    Vec3 target = destination.center()
        .add(transformedOffset)
        .add(directionVector(destination.facing()).scale(exitDistance));

    Vec3 transformedMotion = transformVector(entity.getDeltaMovement(), source, destination);
    if (transformedMotion.lengthSqr() < 0.0025D) {
      transformedMotion = directionVector(destination.facing()).scale(0.08D);
    }

    Vec3 transformedLook = transformVector(entity.getLookAngle(), source, destination).normalize();
    float newYaw = (float) (Mth.atan2(transformedLook.x, transformedLook.z) * Mth.RAD_TO_DEG);
    float newPitch = (float) (Mth.atan2(-transformedLook.y, transformedLook.horizontalDistance()) * Mth.RAD_TO_DEG);

    entity.teleportTo(target.x, target.y, target.z);
    entity.setYRot(newYaw);
    entity.setXRot(Mth.clamp(newPitch, -90.0F, 90.0F));
    entity.setDeltaMovement(transformedMotion);
    entity.resetFallDistance();
    entity.setPortalCooldown(TELEPORT_COOLDOWN_TICKS);
    entity.getPersistentData().putInt(TAG_LAST_PORTAL_TICK, entity.tickCount);
    entity.hasImpulse = true;

    level.playSound(null, target.x, target.y, target.z, PortalGunRegistries.PORTAL_EXIT.get(), SoundSource.BLOCKS, 0.35F, 1.0F);
  }

  private static PortalEndpoint getEndpoint(Level level, String portalKey) {
    Map<String, PortalEndpoint> byKey = ENDPOINTS.get(level.dimension());
    return byKey == null ? null : byKey.get(portalKey);
  }

  private static PortalEndpoint removeEndpoint(Level level, String portalKey) {
    Map<String, PortalEndpoint> byKey = ENDPOINTS.get(level.dimension());
    if (byKey == null) {
      return null;
    }

    PortalEndpoint removed = byKey.remove(portalKey);
    if (byKey.isEmpty()) {
      ENDPOINTS.remove(level.dimension());
    }
    if (removed != null) {
      PortalGunNetwork.sendToAll(new PortalAvailabilityPacket(portalKey, false));
    }
    return removed;
  }

  private static String pairedKey(String portalKey) {
    if (portalKey.endsWith(":a")) {
      return portalKey.substring(0, portalKey.length() - 2) + ":b";
    }
    if (portalKey.endsWith(":b")) {
      return portalKey.substring(0, portalKey.length() - 2) + ":a";
    }
    return portalKey;
  }

  private static List<BlockPos> getPortalPositions(PortalBlockEntity portal) {
    List<BlockPos> positions = new ArrayList<>();
    Direction widthDirection = portalWidthDirection(portal.getFacing(), portal.getExtension());
    BlockPos base = portal.getBlockPos()
        .relative(widthDirection.getOpposite(), portal.getWidthIndex())
        .relative(portal.getExtension().getOpposite(), portal.getHeightIndex());
    for (int heightIndex = 0; heightIndex < Math.max(1, portal.getPortalHeight()); heightIndex++) {
      for (int widthIndex = 0; widthIndex < Math.max(1, portal.getPortalWidth()); widthIndex++) {
        positions.add(base.relative(widthDirection, widthIndex).relative(portal.getExtension(), heightIndex));
      }
    }
    return positions;
  }

  private static Vec3 averageCenter(List<BlockPos> positions) {
    double x = 0.0D;
    double y = 0.0D;
    double z = 0.0D;
    for (BlockPos pos : positions) {
      x += pos.getX() + 0.5D;
      y += pos.getY() + 0.5D;
      z += pos.getZ() + 0.5D;
    }
    double count = Math.max(1, positions.size());
    return new Vec3(x / count, y / count, z / count);
  }

  private static Vec3 transformOffset(Vec3 offset, PortalEndpoint source, PortalEndpoint destination) {
    PortalBasis sourceBasis = PortalBasis.from(source);
    PortalBasis destinationBasis = PortalBasis.from(destination);
    double right = offset.dot(sourceBasis.right());
    double up = offset.dot(sourceBasis.up());
    return destinationBasis.right().scale(right).add(destinationBasis.up().scale(up));
  }

  private static Vec3 transformVector(Vec3 vector, PortalEndpoint source, PortalEndpoint destination) {
    PortalBasis sourceBasis = PortalBasis.from(source);
    PortalBasis destinationBasis = PortalBasis.from(destination);
    double right = vector.dot(sourceBasis.right());
    double up = vector.dot(sourceBasis.up());
    double normal = vector.dot(sourceBasis.normal());
    return destinationBasis.right().scale(right)
        .add(destinationBasis.up().scale(up))
        .add(destinationBasis.normal().scale(-normal));
  }

  private static Vec3 directionVector(Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  private static Direction portalWidthDirection(Direction facing, Direction extension) {
    int x = facing.getStepY() * extension.getStepZ() - facing.getStepZ() * extension.getStepY();
    int y = facing.getStepZ() * extension.getStepX() - facing.getStepX() * extension.getStepZ();
    int z = facing.getStepX() * extension.getStepY() - facing.getStepY() * extension.getStepX();
    for (Direction direction : Direction.values()) {
      if (direction.getStepX() == x && direction.getStepY() == y && direction.getStepZ() == z) {
        return direction;
      }
    }
    return Direction.EAST;
  }

  private static boolean canTriggerPortal(Entity entity) {
    return !entity.isRemoved() && !entity.isPassenger() && !entity.isVehicle();
  }

  private static AABB triggerBounds(PortalEndpoint endpoint) {
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double minZ = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    double maxZ = Double.NEGATIVE_INFINITY;
    for (BlockPos pos : endpoint.positions()) {
      minX = Math.min(minX, pos.getX());
      minY = Math.min(minY, pos.getY());
      minZ = Math.min(minZ, pos.getZ());
      maxX = Math.max(maxX, pos.getX() + 1.0D);
      maxY = Math.max(maxY, pos.getY() + 1.0D);
      maxZ = Math.max(maxZ, pos.getZ() + 1.0D);
    }
    if (endpoint.positions().isEmpty()) {
      Vec3 center = endpoint.center();
      minX = center.x - 0.5D;
      minY = center.y - 0.5D;
      minZ = center.z - 0.5D;
      maxX = center.x + 0.5D;
      maxY = center.y + 0.5D;
      maxZ = center.z + 0.5D;
    }
    return new AABB(minX, minY, minZ, maxX, maxY, maxZ).inflate(0.15D);
  }

  public record PortalEndpoint(ResourceKey<Level> dimension, String portalKey, boolean typeA, int colour, Direction facing, Direction extension,
                               List<BlockPos> positions, Vec3 center) {}

  private record PortalBasis(Vec3 right, Vec3 up, Vec3 normal) {
    static PortalBasis from(PortalEndpoint endpoint) {
      Vec3 normal = directionVector(endpoint.facing()).normalize();
      Vec3 up = directionVector(endpoint.extension()).normalize();
      Vec3 right = up.cross(normal).normalize();
      if (right.lengthSqr() < 1.0E-6D) {
        right = normal.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
      }
      if (right.lengthSqr() < 1.0E-6D) {
        right = normal.cross(new Vec3(1.0D, 0.0D, 0.0D)).normalize();
      }
      up = normal.cross(right).normalize();
      return new PortalBasis(right, up, normal);
    }
  }
}
