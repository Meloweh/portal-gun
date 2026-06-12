package github.meloweh.portalgun.server;

import java.util.ArrayList;
import java.util.List;
import github.meloweh.portalgun.server.PortalLinkManager.PortalCrossing;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class PortalRayTrace {
  private static final double PORTAL_EXIT_NUDGE = 0.05D;
  private static final int MAX_PORTAL_DEPTH = 5;

  private PortalRayTrace() {}

  public static Result trace(Entity source, Vec3 start, Vec3 direction, double distance, boolean stopAtBlocks, String ignoredPortalKey) {
    return trace(source.level(), source, start, direction, distance, stopAtBlocks, ignoredPortalKey);
  }

  public static Result trace(Level initialLevel, Entity source, Vec3 start, Vec3 direction, double distance,
      boolean stopAtBlocks, String ignoredPortalKey) {
    return trace(initialLevel, source, start, direction, distance, stopAtBlocks, ignoredPortalKey, ClipContext.Block.COLLIDER);
  }

  public static Result trace(Level initialLevel, Entity source, Vec3 start, Vec3 direction, double distance,
      boolean stopAtBlocks, String ignoredPortalKey, ClipContext.Block blockClipMode) {
    Level level = initialLevel;
    Vec3 normalizedDirection = direction.normalize();
    double remainingDistance = distance;
    List<Segment> segments = new ArrayList<>();
    String locallyIgnoredPortalKey = ignoredPortalKey;
    PortalCrossing firstCrossing = null;
    Level firstCrossingLevel = null;

    for (int depth = 0; depth <= MAX_PORTAL_DEPTH && remainingDistance > 1.0E-4D; depth++) {
      Vec3 end = start.add(normalizedDirection.scale(remainingDistance));
      BlockHitResult blockHit = stopAtBlocks
          ? level.clip(new ClipContext(start, end, blockClipMode, ClipContext.Fluid.NONE, source))
          : null;
      Vec3 blockedEnd = blockHit != null && blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getLocation() : end;
      PortalCrossing crossing = PortalLinkManager.findFirstPortalCrossing(level, start, blockedEnd, locallyIgnoredPortalKey);
      locallyIgnoredPortalKey = null;

      if (crossing != null) {
        if (firstCrossing == null) {
          firstCrossing = crossing;
          firstCrossingLevel = level;
        }
        segments.add(new Segment(level, start, crossing.hitPosition()));
        remainingDistance -= start.distanceTo(crossing.hitPosition());

        PortalTransform transform = PortalTransform.between(crossing.source(), crossing.destination());
        Vec3 transformedDirection = transform.transformVector(normalizedDirection);
        Level destinationLevel = destinationLevel(level, crossing.destination());
        if (transformedDirection.lengthSqr() < 1.0E-7D || destinationLevel == null) {
          return new Result(segments, null, null, level, crossing.hitPosition(), firstCrossing, firstCrossingLevel);
        }

        normalizedDirection = transformedDirection.normalize();
        level = destinationLevel;
        start = transform.transformPoint(crossing.hitPosition()).add(normalizedDirection.scale(PORTAL_EXIT_NUDGE));
        locallyIgnoredPortalKey = crossing.destination().portalKey();
        remainingDistance = Math.max(0.0D, remainingDistance - PORTAL_EXIT_NUDGE);
        continue;
      }

      segments.add(new Segment(level, start, blockedEnd));
      if (blockHit != null && blockHit.getType() == HitResult.Type.BLOCK) {
        return new Result(segments, blockHit, level, level, blockHit.getLocation(), firstCrossing, firstCrossingLevel);
      }
      return new Result(segments, null, null, level, end, firstCrossing, firstCrossingLevel);
    }

    return new Result(segments, null, null, level, start, firstCrossing, firstCrossingLevel);
  }

  private static Level destinationLevel(Level level, PortalLinkManager.PortalEndpoint destination) {
    if (destination.dimension().equals(level.dimension())) {
      return level;
    }
    if (level instanceof ServerLevel serverLevel) {
      return serverLevel.getServer().getLevel(destination.dimension());
    }
    return null;
  }

  public record Result(List<Segment> segments, BlockHitResult blockHit, Level blockLevel, Level endLevel, Vec3 end,
                       PortalCrossing firstCrossing, Level firstCrossingLevel) {}

  public record Segment(Level level, Vec3 start, Vec3 end) {}
}
