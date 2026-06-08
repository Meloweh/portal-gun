package github.meloweh.portalgun.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import javax.annotation.Nullable;
import github.meloweh.portalgun.client.render.PortalRenderHooks;
import github.meloweh.portalgun.client.render.PortalRenderState;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
  @Shadow private ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;
  @Shadow @Nullable private SectionRenderDispatcher sectionRenderDispatcher;

  @Shadow private void applyFrustum(Frustum frustum) {}

  @Inject(method = "renderLevel", at = @At("HEAD"))
  private void portalgun$bindPortalTargetForLevel(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera,
      GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f viewMatrix, Matrix4f projectionMatrix, CallbackInfo callback) {
    portalgun$bindPortalRenderTarget(false);
    portalgun$applyPortalClipPlane(camera, viewMatrix, projectionMatrix);
    PortalRenderHooks.applyPortalViewStencil();
  }

  @Inject(method = "renderLevel", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/renderer/LevelRenderer;renderSectionLayer(Lnet/minecraft/client/renderer/RenderType;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"))
  private void portalgun$limitPortalStencilBeforeSectionLayer(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera,
      GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f viewMatrix, Matrix4f projectionMatrix, CallbackInfo callback) {
    PortalRenderHooks.applyPortalViewStencil();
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
  private void portalgun$forcePortalVisibleSections(Camera camera, Frustum frustum, boolean hasCapturedFrustum, boolean isSpectator,
      CallbackInfo callback) {
    if (PortalRenderState.terrainCameraPosition() == null || hasCapturedFrustum) {
      return;
    }
    if (sectionRenderDispatcher != null) {
      sectionRenderDispatcher.setCamera(camera.getPosition());
    }
    this.applyFrustum(new Frustum(frustum).offsetToFullyIncludeCameraCube(8));
  }

  private static void portalgun$bindPortalRenderTarget(boolean setViewport) {
    RenderTarget target = PortalRenderState.portalRenderTarget();
    if (target != null) {
      target.bindWrite(setViewport);
    }
  }

  private static void portalgun$applyPortalClipPlane(Camera camera, Matrix4f viewMatrix, Matrix4f projectionMatrix) {
    PortalRenderState.ClipPlane clipPlane = PortalRenderState.clipPlane();
    if (clipPlane == null) {
      return;
    }

    Vec3 relativePoint = clipPlane.point().subtract(camera.getPosition());
    Vector4f cameraPoint = new Vector4f((float)relativePoint.x, (float)relativePoint.y, (float)relativePoint.z, 1.0F).mul(viewMatrix);
    Vector4f cameraNormal = new Vector4f((float)clipPlane.normal().x, (float)clipPlane.normal().y, (float)clipPlane.normal().z, 0.0F)
        .mul(viewMatrix);
    float normalLength = (float)Math.sqrt(cameraNormal.x() * cameraNormal.x() + cameraNormal.y() * cameraNormal.y()
        + cameraNormal.z() * cameraNormal.z());
    if (normalLength < 1.0E-6F) {
      return;
    }

    float normalX = cameraNormal.x() / normalLength;
    float normalY = cameraNormal.y() / normalLength;
    float normalZ = cameraNormal.z() / normalLength;
    float distance = -(normalX * cameraPoint.x() + normalY * cameraPoint.y() + normalZ * cameraPoint.z());
    portalgun$applyObliqueNearPlane(projectionMatrix, normalX, normalY, normalZ, distance);
  }

  private static void portalgun$applyObliqueNearPlane(Matrix4f projectionMatrix, float planeX, float planeY, float planeZ, float planeW) {
    float qx = (Math.signum(planeX) + projectionMatrix.m20()) / projectionMatrix.m00();
    float qy = (Math.signum(planeY) + projectionMatrix.m21()) / projectionMatrix.m11();
    float qz = -1.0F;
    float qw = (1.0F + projectionMatrix.m22()) / projectionMatrix.m32();
    float scale = 2.0F / (planeX * qx + planeY * qy + planeZ * qz + planeW * qw);

    projectionMatrix.m02(planeX * scale);
    projectionMatrix.m12(planeY * scale);
    projectionMatrix.m22(planeZ * scale + 1.0F);
    projectionMatrix.m32(planeW * scale);
  }

}
