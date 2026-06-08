package github.meloweh.portalgun.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
  @Accessor("cameraEntity")
  Entity portalgun$getCameraEntityRaw();

  @Accessor("cameraEntity")
  void portalgun$setCameraEntityRaw(Entity cameraEntity);

  @Mutable
  @Accessor("mainRenderTarget")
  void portalgun$setMainRenderTarget(RenderTarget mainRenderTarget);
}
