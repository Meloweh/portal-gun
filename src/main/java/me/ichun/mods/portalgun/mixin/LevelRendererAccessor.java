package me.ichun.mods.portalgun.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
  @Accessor("renderChunksInFrustum")
  ObjectArrayList<?> portalgun$getRenderChunksInFrustum();

  @Accessor("renderChunkStorage")
  AtomicReference<Object> portalgun$getRenderChunkStorage();

  @Accessor("lastFullRenderChunkUpdate")
  Future<?> portalgun$getLastFullRenderChunkUpdate();

  @Accessor("lastFullRenderChunkUpdate")
  void portalgun$setLastFullRenderChunkUpdate(Future<?> future);

  @Accessor("lastCameraX")
  double portalgun$getLastCameraX();

  @Accessor("lastCameraX")
  void portalgun$setLastCameraX(double value);

  @Accessor("lastCameraY")
  double portalgun$getLastCameraY();

  @Accessor("lastCameraY")
  void portalgun$setLastCameraY(double value);

  @Accessor("lastCameraZ")
  double portalgun$getLastCameraZ();

  @Accessor("lastCameraZ")
  void portalgun$setLastCameraZ(double value);

  @Accessor("lastCameraChunkX")
  int portalgun$getLastCameraChunkX();

  @Accessor("lastCameraChunkX")
  void portalgun$setLastCameraChunkX(int value);

  @Accessor("lastCameraChunkY")
  int portalgun$getLastCameraChunkY();

  @Accessor("lastCameraChunkY")
  void portalgun$setLastCameraChunkY(int value);

  @Accessor("lastCameraChunkZ")
  int portalgun$getLastCameraChunkZ();

  @Accessor("lastCameraChunkZ")
  void portalgun$setLastCameraChunkZ(int value);

  @Accessor("prevCamX")
  double portalgun$getPrevCamX();

  @Accessor("prevCamX")
  void portalgun$setPrevCamX(double value);

  @Accessor("prevCamY")
  double portalgun$getPrevCamY();

  @Accessor("prevCamY")
  void portalgun$setPrevCamY(double value);

  @Accessor("prevCamZ")
  double portalgun$getPrevCamZ();

  @Accessor("prevCamZ")
  void portalgun$setPrevCamZ(double value);

  @Accessor("prevCamRotX")
  double portalgun$getPrevCamRotX();

  @Accessor("prevCamRotX")
  void portalgun$setPrevCamRotX(double value);

  @Accessor("prevCamRotY")
  double portalgun$getPrevCamRotY();

  @Accessor("prevCamRotY")
  void portalgun$setPrevCamRotY(double value);

  @Accessor("xTransparentOld")
  double portalgun$getXTransparentOld();

  @Accessor("xTransparentOld")
  void portalgun$setXTransparentOld(double value);

  @Accessor("yTransparentOld")
  double portalgun$getYTransparentOld();

  @Accessor("yTransparentOld")
  void portalgun$setYTransparentOld(double value);

  @Accessor("zTransparentOld")
  double portalgun$getZTransparentOld();

  @Accessor("zTransparentOld")
  void portalgun$setZTransparentOld(double value);

  @Accessor("needsFullRenderChunkUpdate")
  boolean portalgun$getNeedsFullRenderChunkUpdate();

  @Accessor("needsFullRenderChunkUpdate")
  void portalgun$setNeedsFullRenderChunkUpdate(boolean value);

  @Accessor("needsFrustumUpdate")
  AtomicBoolean portalgun$getNeedsFrustumUpdate();

  @Accessor("viewArea")
  ViewArea portalgun$getViewArea();

  @Accessor("viewArea")
  void portalgun$setViewArea(ViewArea viewArea);
}
