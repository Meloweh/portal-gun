package github.meloweh.portalgun.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Camera.class)
public interface CameraAccessor {
  @Accessor("eyeHeight")
  float portalgun$getEyeHeight();

  @Accessor("eyeHeight")
  void portalgun$setEyeHeight(float eyeHeight);

  @Accessor("eyeHeightOld")
  float portalgun$getEyeHeightOld();

  @Accessor("eyeHeightOld")
  void portalgun$setEyeHeightOld(float eyeHeightOld);
}
