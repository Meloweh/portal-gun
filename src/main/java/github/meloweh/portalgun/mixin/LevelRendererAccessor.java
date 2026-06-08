package github.meloweh.portalgun.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
  @Accessor("visibleSections")
  ObjectArrayList<SectionRenderDispatcher.RenderSection> portalgun$getVisibleSections();

  @Accessor("lastCameraSectionX")
  int portalgun$getLastCameraSectionX();

  @Accessor("lastCameraSectionX")
  void portalgun$setLastCameraSectionX(int value);

  @Accessor("lastCameraSectionY")
  int portalgun$getLastCameraSectionY();

  @Accessor("lastCameraSectionY")
  void portalgun$setLastCameraSectionY(int value);

  @Accessor("lastCameraSectionZ")
  int portalgun$getLastCameraSectionZ();

  @Accessor("lastCameraSectionZ")
  void portalgun$setLastCameraSectionZ(int value);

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

  @Accessor("cullingFrustum")
  Frustum portalgun$getCullingFrustum();

  @Accessor("cullingFrustum")
  void portalgun$setCullingFrustum(Frustum frustum);

  @Accessor("capturedFrustum")
  Frustum portalgun$getCapturedFrustum();

  @Accessor("capturedFrustum")
  void portalgun$setCapturedFrustum(Frustum frustum);

  @Accessor("captureFrustum")
  boolean portalgun$getCaptureFrustum();

  @Accessor("captureFrustum")
  void portalgun$setCaptureFrustum(boolean value);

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
}
