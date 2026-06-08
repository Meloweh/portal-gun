package github.meloweh.portalgun.server;

import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PortalGeometry {
  private static final double VISUAL_SIZE_MULTIPLIER = 31.0D / 32.0D;
  private static final double VISUAL_INSET_FRACTION = (1.0D - VISUAL_SIZE_MULTIPLIER) * 0.5D;

  private PortalGeometry() {}

  public static Vec3 directionVector(Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  public static Vec3 planeCenter(PortalEndpoint endpoint) {
    return endpoint.center().subtract(directionVector(endpoint.facing()).scale(0.5D));
  }

  public static Vec3 averageCenter(Iterable<BlockPos> positions) {
    double x = 0.0D;
    double y = 0.0D;
    double z = 0.0D;
    int count = 0;
    for (BlockPos pos : positions) {
      x += pos.getX() + 0.5D;
      y += pos.getY() + 0.5D;
      z += pos.getZ() + 0.5D;
      count++;
    }
    if (count == 0) {
      return Vec3.ZERO;
    }
    return new Vec3(x / count, y / count, z / count);
  }

  public static AABB blockBounds(Iterable<BlockPos> positions) {
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double minZ = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    double maxZ = Double.NEGATIVE_INFINITY;
    boolean found = false;
    for (BlockPos pos : positions) {
      found = true;
      minX = Math.min(minX, pos.getX());
      minY = Math.min(minY, pos.getY());
      minZ = Math.min(minZ, pos.getZ());
      maxX = Math.max(maxX, pos.getX() + 1.0D);
      maxY = Math.max(maxY, pos.getY() + 1.0D);
      maxZ = Math.max(maxZ, pos.getZ() + 1.0D);
    }
    if (!found) {
      return new AABB(Vec3.ZERO, Vec3.ZERO);
    }
    return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
  }

  public static AABB endpointBounds(PortalEndpoint endpoint) {
    if (!endpoint.positions().isEmpty()) {
      return blockBounds(endpoint.positions());
    }
    Vec3 center = endpoint.center();
    return new AABB(
        center.x - 0.5D, center.y - 0.5D, center.z - 0.5D,
        center.x + 0.5D, center.y + 0.5D, center.z + 0.5D);
  }

  public static PortalBasis basis(PortalEndpoint endpoint) {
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

  public static PortalSpan span(PortalEndpoint endpoint) {
    return span(endpoint, basis(endpoint));
  }

  public static PortalSpan span(PortalEndpoint endpoint, PortalBasis basis) {
    double minRight = Double.POSITIVE_INFINITY;
    double maxRight = Double.NEGATIVE_INFINITY;
    double minUp = Double.POSITIVE_INFINITY;
    double maxUp = Double.NEGATIVE_INFINITY;
    Vec3 center = planeCenter(endpoint);

    for (BlockPos pos : endpoint.positions()) {
      Vec3 blockCenter = Vec3.atCenterOf(pos).subtract(center);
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

  public static PortalSpan visualSpan(PortalEndpoint endpoint, PortalBasis basis) {
    PortalSpan span = span(endpoint, basis);
    double rightInset = (span.maxRight() - span.minRight()) * VISUAL_INSET_FRACTION;
    double upInset = (span.maxUp() - span.minUp()) * VISUAL_INSET_FRACTION;
    return span.inset(rightInset, upInset);
  }

  public static Vec3 localPosition(Vec3 worldPosition, Vec3 center, PortalBasis basis) {
    Vec3 offset = worldPosition.subtract(center);
    return new Vec3(offset.dot(basis.right()), offset.dot(basis.up()), offset.dot(basis.normal()));
  }

  public static Vec3 transformVector(Vec3 vector, PortalBasis sourceBasis, PortalBasis destinationBasis) {
    double right = vector.dot(sourceBasis.right());
    double up = vector.dot(sourceBasis.up());
    double normal = vector.dot(sourceBasis.normal());
    return destinationBasis.right().scale(-right)
        .add(destinationBasis.up().scale(up))
        .add(destinationBasis.normal().scale(-normal));
  }

  public record PortalBasis(Vec3 right, Vec3 up, Vec3 normal) {}

  public record PortalSpan(double minRight, double maxRight, double minUp, double maxUp) {
    public PortalSpan inset(double rightAmount, double upAmount) {
      double rightInset = Math.max(0.0D, Math.min(rightAmount, (maxRight - minRight) * 0.5D - 1.0E-6D));
      double upInset = Math.max(0.0D, Math.min(upAmount, (maxUp - minUp) * 0.5D - 1.0E-6D));
      return new PortalSpan(minRight + rightInset, maxRight - rightInset, minUp + upInset, maxUp - upInset);
    }

    public float u(double right) {
      return (float)((right - minRight) / Math.max(1.0E-6D, maxRight - minRight));
    }

    public float v(double up) {
      return 1.0F - (float)((up - minUp) / Math.max(1.0E-6D, maxUp - minUp));
    }
  }
}
