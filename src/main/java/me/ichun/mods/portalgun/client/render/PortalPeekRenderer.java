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
import com.mojang.blaze3d.vertex.VertexSorting;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;
import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import me.ichun.mods.portalgun.config.PortalGunConfig;
import me.ichun.mods.portalgun.mixin.LevelRendererAccessor;
import me.ichun.mods.portalgun.mixin.MinecraftAccessor;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class PortalPeekRenderer {
  private static final Map<String, CachedView> VIEWS = new HashMap<>();
  private static final List<QueuedPortalView> QUEUED_VIEWS = new ArrayList<>();
  private static final float EDGE_INSET = 0.02F;
  private static final float SURFACE_EPSILON = 0.006F;
  private static final double EXIT_CAMERA_NUDGE = 0.05D;
  private static int renderDepth;
  private static PortalCameraEntity cameraMarker;
  private static Level markerLevel;
  private static Constructor<?> renderChunkStorageConstructor;
  private static boolean reportedRenderChunkStorageFailure;
  private static int queuedReports;
  private static int processedReports;
  private static int emptyBatchReports;
  private static int textureReports;

  private PortalPeekRenderer() {}

  static boolean renderPortalView(PortalBlockEntity portal, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
    int maxRecursions = PortalGunConfig.PORTAL_RECURSION_LEVELS.get();
    if (!PortalGunConfig.SEE_THROUGH_PORTALS.get() || maxRecursions <= 0) {
      return false;
    }
    if (renderDepth >= maxRecursions) {
      return renderDepth > 0;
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

    String suppressedPortalKey = PortalRenderState.suppressedPortalKey();
    if (portal.getPortalKey().equals(suppressedPortalKey)) {
      return true;
    }

    if (portal.getWidthIndex() != 0 || portal.getHeightIndex() != 0) {
      return true;
    }

    QUEUED_VIEWS.add(new QueuedPortalView(renderDepth, new Matrix4f(poseStack.last().pose()), portal.getFacing(), portal.getExtension(),
        Math.max(1, portal.getPortalWidth()), Math.max(1, portal.getPortalHeight()), source, destination));
    if (queuedReports < 8) {
      queuedReports++;
      PortalGunMod.LOGGER.info("Portal peek queued: depth={}, source={}, facing={}, destination={}, queued={}",
          renderDepth, portal.getBlockPos(), portal.getFacing(), destination.center(), QUEUED_VIEWS.size());
    }
    return true;
  }

  static void renderQueuedPortalViews(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || QUEUED_VIEWS.isEmpty()) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || minecraft.player == null) {
      QUEUED_VIEWS.clear();
      return;
    }

    if (event.getLevelRenderer() != minecraft.levelRenderer) {
      return;
    }

    float partialTick = event.getPartialTick();
    Camera sourceCamera = event.getCamera();
    List<QueuedPortalView> batch = new ArrayList<>();
    Iterator<QueuedPortalView> iterator = QUEUED_VIEWS.iterator();
    while (iterator.hasNext()) {
      QueuedPortalView queued = iterator.next();
      if (queued.depth() != renderDepth) {
        continue;
      }

      iterator.remove();
      batch.add(queued);
    }

    if (batch.isEmpty()) {
      if (emptyBatchReports < 8) {
        emptyBatchReports++;
        PortalGunMod.LOGGER.info("Portal peek queue deferred: depth={}, queued={}", renderDepth, QUEUED_VIEWS.size());
      }
      return;
    }

    if (processedReports < 8) {
      processedReports++;
      PortalGunMod.LOGGER.info("Portal peek processing: depth={}, batch={}, queuedRemaining={}", renderDepth, batch.size(), QUEUED_VIEWS.size());
    }

    for (QueuedPortalView queued : batch) {
      CachedView view = VIEWS.computeIfAbsent(queued.source().portalKey() + "#" + renderDepth, ignored -> new CachedView());
      renderPortalTexture(minecraft, view, queued.source(), queued.destination(), queued.facing(), queued.extension(), queued.width(), queued.height(),
          queued.portalMatrix(), event.getProjectionMatrix(), sourceCamera, partialTick);
    }
  }

  private static boolean renderPortalTexture(Minecraft minecraft, CachedView view, PortalEndpoint source, PortalEndpoint destination,
      Direction portalFacing, Direction portalExtension, int portalWidth, int portalHeight, Matrix4f portalMatrix, Matrix4f projectionMatrix,
      Camera sourceCamera, float partialTick) {
    if (minecraft.level == null) {
      return false;
    }

    Vec3 transformedPosition = transformCameraPosition(sourceCamera.getPosition(), source, destination);
    Vec3 transformedLook = transformDirection(vector(sourceCamera.getLookVector()), source, destination).normalize();
    if (transformedLook.lengthSqr() < 1.0E-6D) {
      transformedLook = directionVector(destination.facing());
    }

    float yaw = (float) (Mth.atan2(transformedLook.x, transformedLook.z) * Mth.RAD_TO_DEG);
    float pitch = (float) (Mth.atan2(-transformedLook.y, transformedLook.horizontalDistance()) * Mth.RAD_TO_DEG);
    pitch = Mth.clamp(pitch, -90.0F, 90.0F);

    PortalCameraEntity marker = marker(minecraft.level);
    marker.lerpTo(transformedPosition.x, transformedPosition.y, transformedPosition.z, yaw, pitch, 0, false);
    marker.setYRot(yaw);
    marker.setXRot(pitch);
    marker.xo = marker.xOld = transformedPosition.x;
    marker.yo = marker.yOld = transformedPosition.y;
    marker.zo = marker.zOld = transformedPosition.z;
    marker.yRotO = yaw;
    marker.xRotO = pitch;

    MinecraftAccessor accessor = (MinecraftAccessor) minecraft;
    RenderTarget originalTarget = minecraft.getMainRenderTarget();
    Entity originalCameraEntity = minecraft.getCameraEntity();
    Entity originalCrosshairPickEntity = minecraft.crosshairPickEntity;
    CameraType originalCameraType = minecraft.options.getCameraType();
    HitResult originalHitResult = minecraft.hitResult;
    boolean originalHideGui = minecraft.options.hideGui;
    Matrix4f originalProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    Float originalPortalAspect = PortalRenderState.projectionAspect();
    String originalSuppressedPortalKey = PortalRenderState.suppressedPortalKey();
    LevelRendererAccessor levelRendererAccessor = (LevelRendererAccessor)minecraft.levelRenderer;
    LevelRendererSnapshot rendererSnapshot = LevelRendererSnapshot.capture(levelRendererAccessor);
    Vec3 originalChunkCameraPosition = minecraft.levelRenderer.getChunkRenderDispatcher().getCameraPosition();
    ViewArea originalViewArea = levelRendererAccessor.portalgun$getViewArea();
    ViewArea portalViewArea = view.viewArea(minecraft);
    ObjectArrayList<?> renderChunksInFrustum = levelRendererAccessor.portalgun$getRenderChunksInFrustum();
    ObjectArrayList<?> originalRenderChunksInFrustum = new ObjectArrayList<>(renderChunksInFrustum);
    AtomicReference<Object> renderChunkStorage = levelRendererAccessor.portalgun$getRenderChunkStorage();
    Object originalRenderChunkStorage = renderChunkStorage.get();
    Object portalRenderChunkStorage = view.renderChunkStorage(portalViewArea);

    if (portalViewArea != null) {
      levelRendererAccessor.portalgun$setViewArea(portalViewArea);
      portalViewArea.repositionCamera(transformedPosition.x, transformedPosition.z);
      levelRendererAccessor.portalgun$setLastCameraChunkX(Integer.MIN_VALUE);
      levelRendererAccessor.portalgun$setLastCameraChunkY(Integer.MIN_VALUE);
      levelRendererAccessor.portalgun$setLastCameraChunkZ(Integer.MIN_VALUE);
      levelRendererAccessor.portalgun$setNeedsFullRenderChunkUpdate(true);
      levelRendererAccessor.portalgun$getNeedsFrustumUpdate().set(true);
    }
    if (portalRenderChunkStorage != null) {
      renderChunkStorage.set(portalRenderChunkStorage);
    }
    boolean portalRenderStarted = false;
    boolean renderedTexture = false;
    TargetView targetView = targetView(originalTarget, portalWidth, portalHeight);
    try {
      view.ensureTarget(targetView.width(), targetView.height());
      if (view.target == null) {
        return false;
      }

      accessor.portalgun$setMainRenderTarget(view.target);
      accessor.portalgun$setCameraEntityRaw(marker);
      minecraft.options.setCameraType(CameraType.FIRST_PERSON);
      minecraft.options.hideGui = true;
      minecraft.gameRenderer.setRenderHand(false);
      renderDepth++;
      PortalRenderState.setTerrainCameraPosition(transformedPosition);
      PortalRenderState.setPortalRenderTarget(view.target);
      PortalRenderState.restoreProjectionAspect(originalPortalAspect);
      PortalRenderState.suppressPortalKey(destination.portalKey());
      portalRenderStarted = true;
      view.target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      view.target.bindWrite(true);
      view.target.clear(Minecraft.ON_OSX);
      minecraft.gameRenderer.renderLevel(partialTick, 0L, new PoseStack());
      renderedTexture = true;
    }
    finally {
      if (portalRenderStarted) {
        PortalRenderState.clearTerrainCameraPosition();
        PortalRenderState.clearPortalRenderTarget();
        PortalRenderState.restoreProjectionAspect(originalPortalAspect);
        PortalRenderState.restoreSuppressedPortalKey(originalSuppressedPortalKey);
        renderDepth--;
      }
      minecraft.gameRenderer.setRenderHand(renderDepth == 0);
      minecraft.options.hideGui = originalHideGui;
      minecraft.options.setCameraType(originalCameraType);
      minecraft.hitResult = originalHitResult;
      minecraft.crosshairPickEntity = originalCrosshairPickEntity;
      accessor.portalgun$setCameraEntityRaw(originalCameraEntity);
      accessor.portalgun$setMainRenderTarget(originalTarget);
      if (portalRenderChunkStorage != null) {
        renderChunkStorage.set(originalRenderChunkStorage);
      }
      if (portalViewArea != null) {
        levelRendererAccessor.portalgun$setViewArea(originalViewArea);
      }
      restoreList(renderChunksInFrustum, originalRenderChunksInFrustum);
      rendererSnapshot.restore(levelRendererAccessor);
      if (originalChunkCameraPosition != null) {
        minecraft.levelRenderer.getChunkRenderDispatcher().setCamera(originalChunkCameraPosition);
      }
      minecraft.gameRenderer.resetProjectionMatrix(originalProjection);
      originalTarget.bindWrite(true);
      restoreMainCamera(minecraft, originalCameraEntity, originalCameraType, partialTick);
    }

    if (renderedTexture && view.target != null) {
      originalTarget.bindWrite(false);
      drawPortalTexture(view.target.getColorTextureId(), portalFacing, portalExtension, portalWidth, portalHeight, portalMatrix, projectionMatrix,
          targetView.u0(), targetView.u1(), targetView.v0(), targetView.v1());
      if (textureReports < 8) {
        textureReports++;
        PortalGunMod.LOGGER.info("Portal peek texture: depth={}, facing={}, extension={}, size={}x{}, target={}x{}, uv=({}, {})-({}, {})",
            renderDepth, portalFacing, portalExtension, portalWidth, portalHeight, view.target.width, view.target.height,
            targetView.u0(), targetView.v0(), targetView.u1(), targetView.v1());
      }
      return true;
    }
    return false;
  }

  private static Object createPortalRenderChunkStorage(int storageSize) {
    try {
      Constructor<?> constructor = renderChunkStorageConstructor();
      return constructor.newInstance(storageSize);
    }
    catch (ClassNotFoundException | NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException
        | RuntimeException e) {
      if (!reportedRenderChunkStorageFailure) {
        reportedRenderChunkStorageFailure = true;
        PortalGunMod.LOGGER.warn("Failed to create isolated portal render chunk storage; portal terrain may be missing", e);
      }
      return null;
    }
  }

  private static TargetView targetView(RenderTarget originalTarget, int portalWidth, int portalHeight) {
    float portalAspect = Math.max(0.125F, Math.min(8.0F, (float)Math.max(1, portalWidth) / Math.max(1, portalHeight)));
    float windowAspect = (float)Math.max(1, originalTarget.width) / Math.max(1, originalTarget.height);
    float u0 = 0.0F;
    float u1 = 1.0F;
    float v0 = 0.0F;
    float v1 = 1.0F;
    if (portalAspect < windowAspect) {
      float cropWidth = portalAspect / windowAspect;
      u0 = (1.0F - cropWidth) * 0.5F;
      u1 = 1.0F - u0;
    }
    else if (portalAspect > windowAspect) {
      float cropHeight = windowAspect / portalAspect;
      v0 = (1.0F - cropHeight) * 0.5F;
      v1 = 1.0F - v0;
    }
    return new TargetView(Math.max(128, originalTarget.width), Math.max(128, originalTarget.height), u0, u1, v0, v1);
  }

  private static Constructor<?> renderChunkStorageConstructor() throws ClassNotFoundException, NoSuchMethodException {
    if (renderChunkStorageConstructor == null) {
      renderChunkStorageConstructor = Class.forName("net.minecraft.client.renderer.LevelRenderer$RenderChunkStorage").getDeclaredConstructor(int.class);
      renderChunkStorageConstructor.setAccessible(true);
    }
    return renderChunkStorageConstructor;
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static void restoreList(ObjectArrayList target, ObjectArrayList source) {
    target.clear();
    target.addAll(source);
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

  private static PortalCameraEntity marker(Level level) {
    if (cameraMarker == null || markerLevel != level) {
      cameraMarker = new PortalCameraEntity(level);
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

  private static void drawPortalTexture(int textureId, Direction facing, Direction extension, int width, int height, Matrix4f portalMatrix,
      Matrix4f projectionMatrix, float u0, float u1, float v0, float v1) {
    Direction widthDirection = portalWidthDirection(facing, extension);
    Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    VertexSorting previousSorting = RenderSystem.getVertexSorting();
    RenderSystem.setProjectionMatrix(new Matrix4f(projectionMatrix), previousSorting);

    PoseStack modelView = RenderSystem.getModelViewStack();
    modelView.pushPose();
    modelView.setIdentity();
    RenderSystem.applyModelViewMatrix();
    try {
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.setShaderTexture(0, textureId);

      BufferBuilder buffer = Tesselator.getInstance().getBuilder();
      buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      drawTexturedPortalPlane(buffer, portalMatrix, facing, extension, widthDirection, width, height, u0, u1, v0, v1);
      BufferUploader.drawWithShader(buffer.end());
    }
    finally {
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      modelView.popPose();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
    }
  }

  private static void drawTexturedPortalPlane(BufferBuilder vertices, Matrix4f matrix, Direction facing, Direction extension,
      Direction widthDirection, int width, int height, float u0, float u1, float v0, float v1) {
    float minWidth = EDGE_INSET;
    float maxWidth = width - EDGE_INSET;
    float minHeight = EDGE_INSET;
    float maxHeight = height - EDGE_INSET;

    float[] p1 = fullPortalPoint(facing, widthDirection, extension, minWidth, minHeight);
    float[] p2 = fullPortalPoint(facing, widthDirection, extension, maxWidth, minHeight);
    float[] p3 = fullPortalPoint(facing, widthDirection, extension, maxWidth, maxHeight);
    float[] p4 = fullPortalPoint(facing, widthDirection, extension, minWidth, maxHeight);
    textureVertex(vertices, matrix, p1, u0, v0);
    textureVertex(vertices, matrix, p2, u1, v0);
    textureVertex(vertices, matrix, p3, u1, v1);
    textureVertex(vertices, matrix, p4, u0, v1);
  }

  private static float[] fullPortalPoint(Direction facing, Direction widthDirection, Direction extension, float widthDistance, float heightDistance) {
    float[] point = new float[3];
    setPlaneCoordinate(point, facing);
    setDirectionalCoordinate(point, widthDirection, widthDistance);
    setDirectionalCoordinate(point, extension, heightDistance);
    return point;
  }

  private static void setPlaneCoordinate(float[] point, Direction direction) {
    setAxis(point, direction.getAxis(), direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? SURFACE_EPSILON : 1.0F - SURFACE_EPSILON);
  }

  private static void setDirectionalCoordinate(float[] point, Direction direction, float distance) {
    setAxis(point, direction.getAxis(), direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? distance : 1.0F - distance);
  }

  private static void setAxis(float[] point, Direction.Axis axis, float value) {
    switch (axis) {
      case X -> point[0] = value;
      case Y -> point[1] = value;
      case Z -> point[2] = value;
    }
  }

  private static void textureVertex(BufferBuilder vertices, Matrix4f matrix, float[] point, float u, float v) {
    vertices.vertex(matrix, point[0], point[1], point[2]).uv(u, v).color(255, 255, 255, 255).endVertex();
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

  private record QueuedPortalView(int depth, Matrix4f portalMatrix, Direction facing, Direction extension, int width, int height,
                                  PortalEndpoint source, PortalEndpoint destination) {}

  private record TargetView(int width, int height, float u0, float u1, float v0, float v1) {}

  private static final class PortalCameraEntity extends Marker {
    private PortalCameraEntity(Level level) {
      super(EntityType.MARKER, level);
      noPhysics = true;
    }

    @Override
    protected float getEyeHeight(Pose pose, EntityDimensions dimensions) {
      return 0.0F;
    }
  }

  private static final class CachedView {
    private ViewArea viewArea;
    private Level viewAreaLevel;
    private int viewDistance = -1;
    private Object renderChunkStorage;
    private int renderChunkStorageSize = -1;
    private TextureTarget target;

    private ViewArea viewArea(Minecraft minecraft) {
      if (minecraft.level == null) {
        return null;
      }

      int effectiveViewDistance = minecraft.options.getEffectiveRenderDistance();
      if (viewArea == null || viewAreaLevel != minecraft.level || viewDistance != effectiveViewDistance) {
        if (viewArea != null) {
          viewArea.releaseAllBuffers();
        }
        viewArea = new ViewArea(minecraft.levelRenderer.getChunkRenderDispatcher(), minecraft.level, effectiveViewDistance, minecraft.levelRenderer);
        viewAreaLevel = minecraft.level;
        viewDistance = effectiveViewDistance;
        renderChunkStorage = null;
        renderChunkStorageSize = -1;
      }
      return viewArea;
    }

    private Object renderChunkStorage(ViewArea viewArea) {
      if (reportedRenderChunkStorageFailure || viewArea == null || viewArea.chunks == null) {
        return null;
      }

      int storageSize = viewArea.chunks.length;
      if (renderChunkStorage == null || renderChunkStorageSize != storageSize) {
        renderChunkStorage = createPortalRenderChunkStorage(storageSize);
        renderChunkStorageSize = renderChunkStorage == null ? -1 : storageSize;
      }
      return renderChunkStorage;
    }

    private void ensureTarget(int width, int height) {
      if (target == null) {
        target = new TextureTarget(width, height, true, Minecraft.ON_OSX);
      }
      else if (target.width != width || target.height != height) {
        target.resize(width, height, Minecraft.ON_OSX);
      }
    }
  }

  private record LevelRendererSnapshot(Future<?> lastFullRenderChunkUpdate,
                                       double lastCameraX,
                                       double lastCameraY,
                                       double lastCameraZ,
                                       int lastCameraChunkX,
                                       int lastCameraChunkY,
                                       int lastCameraChunkZ,
                                       double prevCamX,
                                       double prevCamY,
                                       double prevCamZ,
                                       double prevCamRotX,
                                       double prevCamRotY,
                                       double xTransparentOld,
                                       double yTransparentOld,
                                       double zTransparentOld,
                                       boolean needsFullRenderChunkUpdate,
                                       boolean needsFrustumUpdate) {
    private static LevelRendererSnapshot capture(LevelRendererAccessor accessor) {
      return new LevelRendererSnapshot(
          accessor.portalgun$getLastFullRenderChunkUpdate(),
          accessor.portalgun$getLastCameraX(),
          accessor.portalgun$getLastCameraY(),
          accessor.portalgun$getLastCameraZ(),
          accessor.portalgun$getLastCameraChunkX(),
          accessor.portalgun$getLastCameraChunkY(),
          accessor.portalgun$getLastCameraChunkZ(),
          accessor.portalgun$getPrevCamX(),
          accessor.portalgun$getPrevCamY(),
          accessor.portalgun$getPrevCamZ(),
          accessor.portalgun$getPrevCamRotX(),
          accessor.portalgun$getPrevCamRotY(),
          accessor.portalgun$getXTransparentOld(),
          accessor.portalgun$getYTransparentOld(),
          accessor.portalgun$getZTransparentOld(),
          accessor.portalgun$getNeedsFullRenderChunkUpdate(),
          accessor.portalgun$getNeedsFrustumUpdate().get());
    }

    private void restore(LevelRendererAccessor accessor) {
      accessor.portalgun$setLastFullRenderChunkUpdate(lastFullRenderChunkUpdate);
      accessor.portalgun$setLastCameraX(lastCameraX);
      accessor.portalgun$setLastCameraY(lastCameraY);
      accessor.portalgun$setLastCameraZ(lastCameraZ);
      accessor.portalgun$setLastCameraChunkX(lastCameraChunkX);
      accessor.portalgun$setLastCameraChunkY(lastCameraChunkY);
      accessor.portalgun$setLastCameraChunkZ(lastCameraChunkZ);
      accessor.portalgun$setPrevCamX(prevCamX);
      accessor.portalgun$setPrevCamY(prevCamY);
      accessor.portalgun$setPrevCamZ(prevCamZ);
      accessor.portalgun$setPrevCamRotX(prevCamRotX);
      accessor.portalgun$setPrevCamRotY(prevCamRotY);
      accessor.portalgun$setXTransparentOld(xTransparentOld);
      accessor.portalgun$setYTransparentOld(yTransparentOld);
      accessor.portalgun$setZTransparentOld(zTransparentOld);
      accessor.portalgun$setNeedsFullRenderChunkUpdate(needsFullRenderChunkUpdate);
      accessor.portalgun$getNeedsFrustumUpdate().set(needsFrustumUpdate);
    }
  }
}
