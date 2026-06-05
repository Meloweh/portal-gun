package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.mixin.MinecraftAccessor;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class PortalPeekRenderer {
  private static final Map<String, CachedView> VIEWS = new HashMap<>();
  private static final float EDGE_INSET = 0.02F;
  private static final float SURFACE_EPSILON = 0.006F;
  private static final double EXIT_CAMERA_NUDGE = 0.05D;
  private static int renderDepth;
  private static Marker cameraMarker;
  private static Level markerLevel;

  private PortalPeekRenderer() {}

  static boolean renderPortalView(PortalBlockEntity portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
    if (!PortalGunConfig.SEE_THROUGH_PORTALS.get() || PortalGunConfig.PORTAL_RECURSION_LEVELS.get() <= 0 || renderDepth > 0) {
      return false;
    }

    Minecraft minecraft = Minecraft.getInstance();
    Level level = portal.getLevel();
    if (minecraft.level == null || level == null || minecraft.player == null) {
      return false;
    }

    PortalLinkManager.registerFromBlockEntity(level, portal);
    PortalEndpoint source = PortalLinkManager.getEndpoint(level, portal.getPortalKey());
    PortalEndpoint destination = PortalLinkManager.getPairedEndpoint(level, portal.getPortalKey());
    if (source == null || destination == null) {
      return false;
    }

    CachedView view = VIEWS.computeIfAbsent(portal.getPortalKey(), ignored -> new CachedView());
    int targetWidth = Math.max(320, minecraft.getWindow().getWidth() / 2);
    int targetHeight = Math.max(180, minecraft.getWindow().getHeight() / 2);
    int renderTick = minecraft.player.tickCount;
    if (!view.isFresh(renderTick, partialTick, targetWidth, targetHeight)) {
      renderPortalTexture(minecraft, view, source, destination, partialTick, targetWidth, targetHeight);
    }
    if (view.target == null) {
      return false;
    }

    if (buffer instanceof MultiBufferSource.BufferSource bufferSource) {
      bufferSource.endBatch();
    }
    drawPortalTexture(view.target.getColorTextureId(), portal, poseStack.last());
    return true;
  }

  private static void renderPortalTexture(Minecraft minecraft, CachedView view, PortalEndpoint source, PortalEndpoint destination,
      float partialTick, int targetWidth, int targetHeight) {
    view.ensureTarget(targetWidth, targetHeight);
    if (view.target == null || minecraft.level == null) {
      return;
    }

    Camera sourceCamera = minecraft.gameRenderer.getMainCamera();
    Vec3 transformedPosition = transformCameraPosition(sourceCamera.getPosition(), source, destination);
    Vec3 transformedLook = transformDirection(vector(sourceCamera.getLookVector()), source, destination).normalize();
    if (transformedLook.lengthSqr() < 1.0E-6D) {
      transformedLook = directionVector(destination.facing());
    }

    float yaw = (float) (Mth.atan2(transformedLook.x, transformedLook.z) * Mth.RAD_TO_DEG);
    float pitch = (float) (Mth.atan2(-transformedLook.y, transformedLook.horizontalDistance()) * Mth.RAD_TO_DEG);
    pitch = Mth.clamp(pitch, -90.0F, 90.0F);

    Marker marker = marker(minecraft.level);
    marker.lerpTo(transformedPosition.x, transformedPosition.y, transformedPosition.z, yaw, pitch, 0, false);
    marker.xo = marker.xOld = transformedPosition.x;
    marker.yo = marker.yOld = transformedPosition.y;
    marker.zo = marker.zOld = transformedPosition.z;
    marker.yRotO = yaw;
    marker.xRotO = pitch;

    MinecraftAccessor accessor = (MinecraftAccessor) minecraft;
    RenderTarget originalTarget = minecraft.getMainRenderTarget();
    Entity originalCameraEntity = minecraft.getCameraEntity();
    CameraType originalCameraType = minecraft.options.getCameraType();
    boolean originalHideGui = minecraft.options.hideGui;

    accessor.portalgun$setMainRenderTarget(view.target);
    accessor.portalgun$setCameraEntityRaw(marker);
    minecraft.options.setCameraType(CameraType.FIRST_PERSON);
    minecraft.options.hideGui = true;
    minecraft.gameRenderer.setRenderHand(false);
    renderDepth++;
    try {
      view.target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      view.target.bindWrite(true);
      view.target.clear(Minecraft.ON_OSX);
      minecraft.gameRenderer.renderLevel(partialTick, 0L, new PoseStack());
      view.markFresh(minecraft.player.tickCount, partialTick);
    }
    finally {
      renderDepth--;
      minecraft.gameRenderer.setRenderHand(true);
      minecraft.options.hideGui = originalHideGui;
      minecraft.options.setCameraType(originalCameraType);
      accessor.portalgun$setCameraEntityRaw(originalCameraEntity);
      accessor.portalgun$setMainRenderTarget(originalTarget);
      originalTarget.bindWrite(true);
      restoreMainCamera(minecraft, originalCameraEntity, originalCameraType, partialTick);
    }
  }

  private static void restoreMainCamera(Minecraft minecraft, Entity originalCameraEntity, CameraType originalCameraType, float partialTick) {
    if (minecraft.level == null) {
      return;
    }

    Entity restoredEntity = originalCameraEntity == null ? minecraft.player : originalCameraEntity;
    if (restoredEntity == null) {
      return;
    }

    Camera camera = minecraft.gameRenderer.getMainCamera();
    camera.setup(minecraft.level, restoredEntity, !originalCameraType.isFirstPerson(), originalCameraType.isMirrored(), partialTick);
    PoseStack view = new PoseStack();
    view.mulPose(com.mojang.math.Axis.XP.rotationDegrees(camera.getXRot()));
    view.mulPose(com.mojang.math.Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
    RenderSystem.setInverseViewRotationMatrix(new Matrix3f(view.last().normal()).invert());
  }

  private static Marker marker(Level level) {
    if (cameraMarker == null || markerLevel != level) {
      cameraMarker = new Marker(EntityType.MARKER, level);
      markerLevel = level;
    }
    return cameraMarker;
  }

  private static Vec3 transformCameraPosition(Vec3 position, PortalEndpoint source, PortalEndpoint destination) {
    Vec3 sourceCenter = portalPlaneCenter(source);
    Vec3 destinationCenter = portalPlaneCenter(destination);
    Vec3 transformedOffset = transformOffset(position.subtract(sourceCenter), source, destination);
    return destinationCenter.add(transformedOffset).add(directionVector(destination.facing()).scale(EXIT_CAMERA_NUDGE));
  }

  private static Vec3 transformOffset(Vec3 vector, PortalEndpoint source, PortalEndpoint destination) {
    PortalBasis sourceBasis = PortalBasis.from(source);
    PortalBasis destinationBasis = PortalBasis.from(destination);
    double right = vector.dot(sourceBasis.right());
    double up = vector.dot(sourceBasis.up());
    double normal = vector.dot(sourceBasis.normal());
    return destinationBasis.right().scale(right)
        .add(destinationBasis.up().scale(up))
        .add(destinationBasis.normal().scale(normal));
  }

  private static Vec3 transformDirection(Vec3 vector, PortalEndpoint source, PortalEndpoint destination) {
    PortalBasis sourceBasis = PortalBasis.from(source);
    PortalBasis destinationBasis = PortalBasis.from(destination);
    double right = vector.dot(sourceBasis.right());
    double up = vector.dot(sourceBasis.up());
    double normal = vector.dot(sourceBasis.normal());
    return destinationBasis.right().scale(right)
        .add(destinationBasis.up().scale(up))
        .add(destinationBasis.normal().scale(-normal));
  }

  private static Vec3 portalPlaneCenter(PortalEndpoint endpoint) {
    return endpoint.center().subtract(directionVector(endpoint.facing()).scale(0.5D));
  }

  private static Vec3 directionVector(Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  private static Vec3 vector(Vector3f vector) {
    return new Vec3(vector.x(), vector.y(), vector.z());
  }

  private static void drawPortalTexture(int textureId, PortalBlockEntity portal, PoseStack.Pose pose) {
    int width = Math.max(1, portal.getPortalWidth());
    int height = Math.max(1, portal.getPortalHeight());
    int widthIndex = Math.max(0, Math.min(width - 1, portal.getWidthIndex()));
    int heightIndex = Math.max(0, Math.min(height - 1, portal.getHeightIndex()));
    Direction widthDirection = portalWidthDirection(portal.getFacing(), portal.getExtension());

    RenderSystem.enableDepthTest();
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.disableCull();
    RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
    RenderSystem.setShaderTexture(0, textureId);

    BufferBuilder buffer = Tesselator.getInstance().getBuilder();
    buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
    drawPlane(buffer, pose.pose(), portal.getFacing(), portal.getExtension(), widthDirection, widthIndex, heightIndex, width, height);
    BufferUploader.drawWithShader(buffer.end());

    RenderSystem.enableCull();
    RenderSystem.disableBlend();
  }

  private static void drawPlane(BufferBuilder vertices, Matrix4f matrix, Direction facing, Direction extension, Direction widthDirection,
      int widthIndex, int heightIndex, int width, int height) {
    float min = EDGE_INSET;
    float max = 1.0F - EDGE_INSET;
    float low = SURFACE_EPSILON;
    float high = 1.0F - SURFACE_EPSILON;

    switch (facing) {
      case NORTH -> drawQuad(vertices, matrix, extension, widthDirection, widthIndex, heightIndex, width, height, max, min, high, min, min, high, min, max, high, max, max, high);
      case SOUTH -> drawQuad(vertices, matrix, extension, widthDirection, widthIndex, heightIndex, width, height, min, min, low, max, min, low, max, max, low, min, max, low);
      case WEST -> drawQuad(vertices, matrix, extension, widthDirection, widthIndex, heightIndex, width, height, high, min, min, high, min, max, high, max, max, high, max, min);
      case EAST -> drawQuad(vertices, matrix, extension, widthDirection, widthIndex, heightIndex, width, height, low, min, max, low, min, min, low, max, min, low, max, max);
      case UP -> drawQuad(vertices, matrix, extension, widthDirection, widthIndex, heightIndex, width, height, min, low, max, max, low, max, max, low, min, min, low, min);
      case DOWN -> drawQuad(vertices, matrix, extension, widthDirection, widthIndex, heightIndex, width, height, min, high, min, max, high, min, max, high, max, min, high, max);
    }
  }

  private static void drawQuad(BufferBuilder vertices, Matrix4f matrix, Direction extension, Direction widthDirection,
      int widthIndex, int heightIndex, int width, int height,
      float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4) {
    vertex(vertices, matrix, x1, y1, z1, widthDirection, extension, widthIndex, heightIndex, width, height);
    vertex(vertices, matrix, x2, y2, z2, widthDirection, extension, widthIndex, heightIndex, width, height);
    vertex(vertices, matrix, x3, y3, z3, widthDirection, extension, widthIndex, heightIndex, width, height);
    vertex(vertices, matrix, x4, y4, z4, widthDirection, extension, widthIndex, heightIndex, width, height);
  }

  private static void vertex(BufferBuilder vertices, Matrix4f matrix, float x, float y, float z,
      Direction widthDirection, Direction extension, int widthIndex, int heightIndex, int width, int height) {
    float u = (widthIndex + projectedCoordinate(x, y, z, widthDirection)) / width;
    float v = 1.0F - (heightIndex + projectedCoordinate(x, y, z, extension)) / height;
    vertices.vertex(matrix, x, y, z).uv(u, v).color(255, 255, 255, 255).endVertex();
  }

  private static float projectedCoordinate(float x, float y, float z, Direction direction) {
    float value = switch (direction) {
      case EAST, WEST -> x;
      case UP, DOWN -> y;
      case SOUTH, NORTH -> z;
    };
    float normalized = (value - EDGE_INSET) / (1.0F - EDGE_INSET * 2.0F);
    normalized = Math.max(0.0F, Math.min(1.0F, normalized));
    return switch (direction) {
      case EAST, UP, SOUTH -> normalized;
      case WEST, DOWN, NORTH -> 1.0F - normalized;
    };
  }

  private static Direction portalWidthDirection(Direction facing, Direction extension) {
    if (facing == Direction.NORTH || facing == Direction.SOUTH) {
      return Direction.EAST;
    }
    if (facing == Direction.WEST || facing == Direction.EAST) {
      return Direction.SOUTH;
    }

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

  private static final class CachedView {
    private TextureTarget target;
    private int tick = Integer.MIN_VALUE;
    private float partialTick = Float.NaN;

    private boolean isFresh(int tick, float partialTick, int width, int height) {
      return target != null && target.width == width && target.height == height && this.tick == tick && Float.compare(this.partialTick, partialTick) == 0;
    }

    private void ensureTarget(int width, int height) {
      if (target == null) {
        target = new TextureTarget(width, height, true, Minecraft.ON_OSX);
      }
      else if (target.width != width || target.height != height) {
        target.resize(width, height, Minecraft.ON_OSX);
      }
    }

    private void markFresh(int tick, float partialTick) {
      this.tick = tick;
      this.partialTick = partialTick;
    }
  }
}
