package me.ichun.mods.portalgun.server;

import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class PortalTransform {
  private static final double EPSILON = 1.0E-7D;

  private final PortalEndpoint source;
  private final PortalEndpoint destination;
  private final PortalBasis sourceBasis;
  private final PortalBasis destinationBasis;
  private final Vec3 sourcePlaneCenter;
  private final Vec3 destinationPlaneCenter;

  private PortalTransform(PortalEndpoint source, PortalEndpoint destination) {
    this.source = source;
    this.destination = destination;
    this.sourceBasis = PortalBasis.from(source);
    this.destinationBasis = PortalBasis.from(destination);
    this.sourcePlaneCenter = planeCenter(source);
    this.destinationPlaneCenter = planeCenter(destination);
  }

  public static PortalTransform between(PortalEndpoint source, PortalEndpoint destination) {
    return new PortalTransform(source, destination);
  }

  static boolean crossesPortal(PortalEndpoint endpoint, Entity entity, double leniency) {
    Vec3 from = entity.getEyePosition(0.0F);
    Vec3 to = entity.getEyePosition(1.0F);
    if (from.distanceToSqr(to) < EPSILON) {
      to = to.add(entity.getDeltaMovement());
    }
    return crossesPortal(endpoint, from, to, leniency);
  }

  static boolean crossesPortal(PortalEndpoint endpoint, Vec3 fromWorld, Vec3 toWorld, double leniency) {
    PortalBasis basis = PortalBasis.from(endpoint);
    Vec3 center = planeCenter(endpoint);
    Vec3 from = localPosition(fromWorld, center, basis);
    Vec3 to = localPosition(toWorld, center, basis);

    if (from.z <= 0.0D || to.z > 0.0D) {
      return false;
    }

    double deltaZ = to.z - from.z;
    if (Math.abs(deltaZ) < EPSILON) {
      return false;
    }

    double t = -from.z / deltaZ;
    if (t < 0.0D || t > 1.0D) {
      return false;
    }

    Vec3 hit = from.add(to.subtract(from).scale(t));
    PortalSpan span = portalSpan(endpoint, basis);
    return hit.x >= span.minRight() - leniency && hit.x <= span.maxRight() + leniency
        && hit.y >= span.minUp() - leniency && hit.y <= span.maxUp() + leniency;
  }

  public Vec3 transformPoint(Vec3 point) {
    Vec3 local = localPosition(point, sourcePlaneCenter, sourceBasis);
    return destinationPlaneCenter
        .add(destinationBasis.right().scale(-local.x))
        .add(destinationBasis.up().scale(local.y))
        .add(destinationBasis.normal().scale(-local.z));
  }

  public Vec3 transformPlanarOffset(Vec3 offset) {
    double right = offset.dot(sourceBasis.right());
    double up = offset.dot(sourceBasis.up());
    return destinationBasis.right().scale(-right).add(destinationBasis.up().scale(up));
  }

  public Vec3 transformVector(Vec3 vector) {
    double right = vector.dot(sourceBasis.right());
    double up = vector.dot(sourceBasis.up());
    double normal = vector.dot(sourceBasis.normal());
    return destinationBasis.right().scale(-right)
        .add(destinationBasis.up().scale(up))
        .add(destinationBasis.normal().scale(-normal));
  }

  public Vec3 sourcePlaneCenter() {
    return sourcePlaneCenter;
  }

  public Vec3 destinationPlaneCenter() {
    return destinationPlaneCenter;
  }

  public Vec3 destinationNormal() {
    return destinationBasis.normal();
  }

  private static Vec3 localPosition(Vec3 worldPosition, Vec3 center, PortalBasis basis) {
    Vec3 offset = worldPosition.subtract(center);
    return new Vec3(offset.dot(basis.right()), offset.dot(basis.up()), offset.dot(basis.normal()));
  }

  private static PortalSpan portalSpan(PortalEndpoint endpoint, PortalBasis basis) {
    double minRight = Double.POSITIVE_INFINITY;
    double maxRight = Double.NEGATIVE_INFINITY;
    double minUp = Double.POSITIVE_INFINITY;
    double maxUp = Double.NEGATIVE_INFINITY;

    for (BlockPos pos : endpoint.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(endpoint.center());
      double blockRight = blockCenter.dot(basis.right());
      double blockUp = blockCenter.dot(basis.up());
      minRight = Math.min(minRight, blockRight - 0.5D);
      maxRight = Math.max(maxRight, blockRight + 0.5D);
      minUp = Math.min(minUp, blockUp - 0.5D);
      maxUp = Math.max(maxUp, blockUp + 0.5D);
    }

    if (endpoint.positions().isEmpty()) {
      minRight = -0.5D;
      maxRight = 0.5D;
      minUp = -0.5D;
      maxUp = 0.5D;
    }
    return new PortalSpan(minRight, maxRight, minUp, maxUp);
  }

  private static Vec3 planeCenter(PortalEndpoint endpoint) {
    return endpoint.center().subtract(directionVector(endpoint.facing()).scale(0.5D));
  }

  private static Vec3 directionVector(Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  private record PortalSpan(double minRight, double maxRight, double minUp, double maxUp) {}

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
