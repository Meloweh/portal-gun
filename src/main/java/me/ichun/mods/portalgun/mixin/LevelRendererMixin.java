package me.ichun.mods.portalgun.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.LinkedHashSet;
import java.util.Queue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.client.render.PortalRenderState;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
  private static final int PORTAL_SYNC_CHUNK_COMPILE_BUDGET = 96;
  private static Method portalgun$updateRenderChunks;
  private static Field portalgun$renderInfoMap;
  private static Field portalgun$renderChunks;
  private static Field portalgun$renderChunkInfoChunk;
  private static boolean portalgun$reportedChunkRefreshFailure;
  private static boolean portalgun$reportedChunkCompileFailure;
  private static int portalgun$terrainCompileReports;
  private static int portalgun$chunkLayerReports;

  @Shadow private ChunkRenderDispatcher chunkRenderDispatcher;
  @Shadow private ObjectArrayList<?> renderChunksInFrustum;
  @Shadow private ClientLevel level;

  @Shadow private void applyFrustum(Frustum frustum) {}

  @SuppressWarnings("rawtypes")
  @Shadow private void initializeQueueForFullUpdate(Camera camera, Queue queue) {}

  @Inject(method = "compileChunks", at = @At("HEAD"))
  private void portalgun$compilePortalChunksSynchronously(Camera camera, CallbackInfo callback) {
    if (PortalRenderState.terrainCameraPosition() == null) {
      return;
    }

    try {
      int visible = renderChunksInFrustum.size();
      int dirty = 0;
      int lightPending = 0;
      int compiled = 0;
      RenderRegionCache regionCache = new RenderRegionCache();
      LevelLightEngine lightEngine = this.level.getLightEngine();
      Vec3 cameraPosition = camera.getPosition();
      List<ChunkRenderDispatcher.RenderChunk> dirtyChunks = new ArrayList<>();
      List<ChunkRenderDispatcher.RenderChunk> attempted = new ArrayList<>();
      for (Object chunkInfo : renderChunksInFrustum) {
        ChunkRenderDispatcher.RenderChunk chunk = portalgun$renderChunkInfoChunk(chunkInfo);
        if (chunk == null || !chunk.isDirty()) {
          continue;
        }

        dirty++;
        if (!lightEngine.lightOnInSection(SectionPos.of(chunk.getOrigin()))) {
          lightPending++;
          continue;
        }

        dirtyChunks.add(chunk);
      }

      dirtyChunks.sort(Comparator.comparingDouble(chunk -> portalgun$distanceToCameraSqr(chunk, cameraPosition)));
      for (ChunkRenderDispatcher.RenderChunk chunk : dirtyChunks) {
        if (compiled >= PORTAL_SYNC_CHUNK_COMPILE_BUDGET) {
          break;
        }
        this.chunkRenderDispatcher.rebuildChunkSync(chunk, regionCache);
        chunk.setNotDirty();
        attempted.add(chunk);
        compiled++;
      }
      this.chunkRenderDispatcher.uploadAllPendingUploads();

      int renderable = 0;
      int empty = 0;
      int uncompiled = 0;
      int solid = 0;
      int cutout = 0;
      int cutoutMipped = 0;
      int translucent = 0;
      for (ChunkRenderDispatcher.RenderChunk chunk : attempted) {
        ChunkRenderDispatcher.CompiledChunk compiledChunk = chunk.getCompiledChunk();
        if (compiledChunk == ChunkRenderDispatcher.CompiledChunk.UNCOMPILED) {
          uncompiled++;
        }
        else if (compiledChunk.hasNoRenderableLayers()) {
          empty++;
        }
        else {
          renderable++;
          if (!compiledChunk.isEmpty(RenderType.solid())) {
            solid++;
          }
          if (!compiledChunk.isEmpty(RenderType.cutout())) {
            cutout++;
          }
          if (!compiledChunk.isEmpty(RenderType.cutoutMipped())) {
            cutoutMipped++;
          }
          if (!compiledChunk.isEmpty(RenderType.translucent())) {
            translucent++;
          }
        }
      }

      if (portalgun$terrainCompileReports < 12 && (visible == 0 || dirty > 0 || compiled > 0)) {
        portalgun$terrainCompileReports++;
        PortalGunMod.LOGGER.info(
            "Portal terrain chunks: visible={}, dirty={}, lightPending={}, syncCompiled={}, renderable={}, empty={}, uncompiled={}, layers=[solid={}, cutout={}, cutoutMipped={}, translucent={}], budget={}",
            visible, dirty, lightPending, compiled, renderable, empty, uncompiled, solid, cutout, cutoutMipped, translucent, PORTAL_SYNC_CHUNK_COMPILE_BUDGET);
      }
    }
    catch (ReflectiveOperationException | RuntimeException e) {
      if (!portalgun$reportedChunkCompileFailure) {
        portalgun$reportedChunkCompileFailure = true;
        PortalGunMod.LOGGER.warn("Failed to synchronously compile portal terrain chunks; portal terrain may be missing", e);
      }
    }
  }

  @Inject(method = "renderLevel", at = @At("HEAD"))
  private void portalgun$bindPortalTargetForLevel(PoseStack poseStack, float partialTick, long finishTimeNano, boolean renderBlockOutline,
      Camera camera, net.minecraft.client.renderer.GameRenderer gameRenderer, net.minecraft.client.renderer.LightTexture lightTexture,
      Matrix4f projection, CallbackInfo callback) {
    portalgun$bindPortalRenderTarget(false);
  }

  @Inject(method = "renderChunkLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;setupRenderState()V", shift = At.Shift.AFTER))
  private void portalgun$stabilizePortalChunkState(RenderType layer, PoseStack poseStack, double cameraX, double cameraY, double cameraZ,
      Matrix4f projection, CallbackInfo callback) {
    if (PortalRenderState.terrainCameraPosition() == null) {
      return;
    }
    if (!portalgun$isOpaqueBlockChunkLayer(layer)) {
      return;
    }

    portalgun$bindPortalRenderTarget(false);
    RenderSystem.enableDepthTest();
    RenderSystem.depthFunc(515);
    RenderSystem.depthMask(true);
    RenderSystem.colorMask(true, true, true, true);
    RenderSystem.disableBlend();
    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);

    if (portalgun$chunkLayerReports < 12) {
      portalgun$chunkLayerReports++;
      PortalGunMod.LOGGER.info("Portal chunk layer: layer={}, nonEmpty={}, texture0={}, camera=({}, {}, {})",
          layer, portalgun$nonEmptyChunks(layer), RenderSystem.getShaderTexture(0), cameraX, cameraY, cameraZ);
    }
  }

  private static void portalgun$bindPortalRenderTarget(boolean setViewport) {
    RenderTarget target = PortalRenderState.portalRenderTarget();
    if (target != null) {
      target.bindWrite(setViewport);
    }
  }

  @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/ExecutorService;submit(Ljava/lang/Runnable;)Ljava/util/concurrent/Future;"), require = 1)
  private Future<?> portalgun$skipAsyncPortalFullUpdate(ExecutorService executor, Runnable task) {
    if (PortalRenderState.terrainCameraPosition() != null) {
      return CompletableFuture.completedFuture(null);
    }
    return executor.submit(task);
  }

  @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getX()D"), require = 1)
  private double portalgun$terrainCameraX(LocalPlayer player) {
    Vec3 position = PortalRenderState.terrainCameraPosition();
    return position == null ? player.getX() : position.x;
  }

  @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getY()D"), require = 1)
  private double portalgun$terrainCameraY(LocalPlayer player) {
    Vec3 position = PortalRenderState.terrainCameraPosition();
    return position == null ? player.getY() : position.y;
  }

  @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getZ()D"), require = 1)
  private double portalgun$terrainCameraZ(LocalPlayer player) {
    Vec3 position = PortalRenderState.terrainCameraPosition();
    return position == null ? player.getZ() : position.z;
  }

  @Inject(method = "setupRender", at = @At("TAIL"))
  private void portalgun$forcePortalVisibleSections(Camera camera, Frustum frustum, boolean hasCapturedFrustum, boolean isSpectator, CallbackInfo callback) {
    if (PortalRenderState.terrainCameraPosition() == null || hasCapturedFrustum) {
      return;
    }

    portalgun$refreshPortalRenderChunks(camera);
    this.applyFrustum(new Frustum(frustum).offsetToFullyIncludeCameraCube(8));
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private void portalgun$refreshPortalRenderChunks(Camera camera) {
    try {
      Object renderChunkStorage = ((LevelRendererAccessor)this).portalgun$getRenderChunkStorage().get();
      if (renderChunkStorage == null) {
        return;
      }

      portalgun$ensureRenderChunkAccess(renderChunkStorage.getClass());
      Queue queue = new ArrayDeque();
      this.initializeQueueForFullUpdate(camera, queue);
      portalgun$updateRenderChunks.invoke(this,
          (LinkedHashSet)portalgun$renderChunks.get(renderChunkStorage),
          portalgun$renderInfoMap.get(renderChunkStorage),
          camera.getPosition(),
          queue,
          false);
    }
    catch (ReflectiveOperationException | RuntimeException e) {
      if (!portalgun$reportedChunkRefreshFailure) {
        portalgun$reportedChunkRefreshFailure = true;
        PortalGunMod.LOGGER.warn("Failed to refresh portal render chunks; portal terrain may be missing", e);
      }
    }
  }

  private static void portalgun$ensureRenderChunkAccess(Class<?> storageClass) throws ReflectiveOperationException {
    if (portalgun$updateRenderChunks != null) {
      return;
    }

    Class<?> renderInfoMapClass = Class.forName("net.minecraft.client.renderer.LevelRenderer$RenderInfoMap");
    Method updateRenderChunks = LevelRenderer.class.getDeclaredMethod("updateRenderChunks",
        LinkedHashSet.class,
        renderInfoMapClass,
        Vec3.class,
        Queue.class,
        boolean.class);
    updateRenderChunks.setAccessible(true);

    Field renderChunks = storageClass.getDeclaredField("renderChunks");
    renderChunks.setAccessible(true);
    Field renderInfoMap = storageClass.getDeclaredField("renderInfoMap");
    renderInfoMap.setAccessible(true);

    portalgun$updateRenderChunks = updateRenderChunks;
    portalgun$renderChunks = renderChunks;
    portalgun$renderInfoMap = renderInfoMap;
  }

  private static ChunkRenderDispatcher.RenderChunk portalgun$renderChunkInfoChunk(Object renderChunkInfo) throws ReflectiveOperationException {
    if (renderChunkInfo == null) {
      return null;
    }
    if (portalgun$renderChunkInfoChunk == null) {
      Field chunk = renderChunkInfo.getClass().getDeclaredField("chunk");
      chunk.setAccessible(true);
      portalgun$renderChunkInfoChunk = chunk;
    }
    return (ChunkRenderDispatcher.RenderChunk)portalgun$renderChunkInfoChunk.get(renderChunkInfo);
  }

  private static double portalgun$distanceToCameraSqr(ChunkRenderDispatcher.RenderChunk chunk, Vec3 cameraPosition) {
    double x = chunk.getOrigin().getX() + 8.0D - cameraPosition.x;
    double y = chunk.getOrigin().getY() + 8.0D - cameraPosition.y;
    double z = chunk.getOrigin().getZ() + 8.0D - cameraPosition.z;
    return x * x + y * y + z * z;
  }

  private boolean portalgun$isOpaqueBlockChunkLayer(RenderType layer) {
    return layer == RenderType.solid()
        || layer == RenderType.cutoutMipped()
        || layer == RenderType.cutout();
  }

  private int portalgun$nonEmptyChunks(RenderType layer) {
    int count = 0;
    for (Object chunkInfo : renderChunksInFrustum) {
      try {
        ChunkRenderDispatcher.RenderChunk chunk = portalgun$renderChunkInfoChunk(chunkInfo);
        if (chunk != null && !chunk.getCompiledChunk().isEmpty(layer)) {
          count++;
        }
      }
      catch (ReflectiveOperationException e) {
        return -1;
      }
    }
    return count;
  }
}
