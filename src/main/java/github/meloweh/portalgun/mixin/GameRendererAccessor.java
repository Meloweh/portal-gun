package github.meloweh.portalgun.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
  @Accessor("mainCamera")
  Camera portalgun$getMainCameraRaw();

  @Mutable
  @Accessor("mainCamera")
  void portalgun$setMainCameraRaw(Camera camera);

  @Accessor("renderHand")
  boolean portalgun$getRenderHandRaw();
}
