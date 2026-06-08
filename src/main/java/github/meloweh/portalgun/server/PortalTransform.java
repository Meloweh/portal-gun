package github.meloweh.portalgun.server;

import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import github.meloweh.portalgun.server.PortalGeometry.PortalBasis;
import github.meloweh.portalgun.server.PortalGeometry.PortalSpan;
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
    this.sourceBasis = PortalGeometry.basis(source);
    this.destinationBasis = PortalGeometry.basis(destination);
    this.sourcePlaneCenter = PortalGeometry.planeCenter(source);
    this.destinationPlaneCenter = PortalGeometry.planeCenter(destination);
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
    PortalBasis basis = PortalGeometry.basis(endpoint);
    Vec3 center = PortalGeometry.planeCenter(endpoint);
    Vec3 from = PortalGeometry.localPosition(fromWorld, center, basis);
    Vec3 to = PortalGeometry.localPosition(toWorld, center, basis);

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
    PortalSpan span = PortalGeometry.span(endpoint, basis);
    return hit.x >= span.minRight() - leniency && hit.x <= span.maxRight() + leniency
        && hit.y >= span.minUp() - leniency && hit.y <= span.maxUp() + leniency;
  }

  public Vec3 transformPoint(Vec3 point) {
    Vec3 local = PortalGeometry.localPosition(point, sourcePlaneCenter, sourceBasis);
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
    return PortalGeometry.transformVector(vector, sourceBasis, destinationBasis);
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

}
