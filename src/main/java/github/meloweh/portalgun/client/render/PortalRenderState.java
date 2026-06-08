package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;

public final class PortalRenderState {
  private static final ThreadLocal<Vec3> TERRAIN_CAMERA_POSITION = new ThreadLocal<>();
  private static final ThreadLocal<Float> PROJECTION_ASPECT = new ThreadLocal<>();
  private static final ThreadLocal<String> SUPPRESSED_PORTAL_KEY = new ThreadLocal<>();
  private static final ThreadLocal<RenderTarget> PORTAL_RENDER_TARGET = new ThreadLocal<>();
  private static final ThreadLocal<ClipPlane> CLIP_PLANE = new ThreadLocal<>();

  private PortalRenderState() {}

  public static void setTerrainCameraPosition(Vec3 position) {
    TERRAIN_CAMERA_POSITION.set(position);
  }

  public static void clearTerrainCameraPosition() {
    TERRAIN_CAMERA_POSITION.remove();
  }

  @Nullable
  public static Vec3 terrainCameraPosition() {
    return TERRAIN_CAMERA_POSITION.get();
  }

  public static void setPortalRenderTarget(RenderTarget target) {
    PORTAL_RENDER_TARGET.set(target);
  }

  public static void clearPortalRenderTarget() {
    PORTAL_RENDER_TARGET.remove();
  }

  @Nullable
  public static RenderTarget portalRenderTarget() {
    return PORTAL_RENDER_TARGET.get();
  }

  public static void setClipPlane(Vec3 point, Vec3 normal) {
    CLIP_PLANE.set(new ClipPlane(point, normal.normalize()));
  }

  public static void clearClipPlane() {
    CLIP_PLANE.remove();
  }

  @Nullable
  public static ClipPlane clipPlane() {
    return CLIP_PLANE.get();
  }

  public static void setProjectionAspect(float aspect) {
    PROJECTION_ASPECT.set(aspect);
  }

  public static void restoreProjectionAspect(@Nullable Float aspect) {
    if (aspect == null) {
      PROJECTION_ASPECT.remove();
    }
    else {
      PROJECTION_ASPECT.set(aspect);
    }
  }

  @Nullable
  public static Float projectionAspect() {
    return PROJECTION_ASPECT.get();
  }

  public static void suppressPortalKey(String portalKey) {
    SUPPRESSED_PORTAL_KEY.set(portalKey);
  }

  public static void restoreSuppressedPortalKey(@Nullable String portalKey) {
    if (portalKey == null) {
      SUPPRESSED_PORTAL_KEY.remove();
    }
    else {
      SUPPRESSED_PORTAL_KEY.set(portalKey);
    }
  }

  @Nullable
  public static String suppressedPortalKey() {
    return SUPPRESSED_PORTAL_KEY.get();
  }

  public record ClipPlane(Vec3 point, Vec3 normal) {
  }
}
