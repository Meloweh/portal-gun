package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import javax.annotation.Nullable;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.config.PortalGunConfig;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import qouteall.imm_ptl.core.compat.iris_compatibility.IrisInterface;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PortalRenderTypes extends RenderStateShard {
  private static final ResourceLocation BLACK_HOLE_ITEM_TEXTURE =
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/item/item_miniature_black_hole.png");
  @Nullable
  private static ShaderInstance portalShader;
  @Nullable
  private static ShaderInstance blackHoleItemShader;
  private static final ShaderStateShard PORTAL_SHADER = new ShaderStateShard(() -> portalShader);
  private static final ShaderStateShard BLACK_HOLE_ITEM_SHADER = new ShaderStateShard(() -> blackHoleItemShader);
  private static final RenderType PORTAL = RenderType.create("portalgun_portal",
      DefaultVertexFormat.NEW_ENTITY,
      VertexFormat.Mode.QUADS,
      256,
      false,
      true,
      RenderType.CompositeState.builder()
          .setShaderState(PORTAL_SHADER)
          .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
          .setCullState(NO_CULL)
          .setLightmapState(NO_LIGHTMAP)
          .setOverlayState(NO_OVERLAY)
          .setDepthTestState(LEQUAL_DEPTH_TEST)
          .setLayeringState(VIEW_OFFSET_Z_LAYERING)
          .setWriteMaskState(COLOR_WRITE)
          .createCompositeState(false));
  private static final RenderType BLACK_HOLE_ITEM = RenderType.create("portalgun_black_hole_item",
      DefaultVertexFormat.NEW_ENTITY,
      VertexFormat.Mode.QUADS,
      256,
      false,
      true,
      RenderType.CompositeState.builder()
          .setShaderState(BLACK_HOLE_ITEM_SHADER)
          .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
          .setCullState(NO_CULL)
          .setLightmapState(NO_LIGHTMAP)
          .setOverlayState(NO_OVERLAY)
          .setDepthTestState(LEQUAL_DEPTH_TEST)
          .setWriteMaskState(COLOR_WRITE)
          .createCompositeState(false));

  private PortalRenderTypes(String name, Runnable setupState, Runnable clearState) {
    super(name, setupState, clearState);
  }

  public static RenderType portal() {
    return !usesPortalRenderTypeShader() ? RenderType.entityTranslucentEmissive(PortalBlockEntityRenderer.OPEN_TEXTURE) : PORTAL;
  }

  public static RenderType blackHoleItem() {
    return blackHoleItemShader == null || isIrisShaderpackActive()
        ? RenderType.entityTranslucentEmissive(BLACK_HOLE_ITEM_TEXTURE)
        : BLACK_HOLE_ITEM;
  }

  static boolean hasPortalShader() {
    return portalShader != null && PortalGunConfig.FANCY_PORTALS.get();
  }

  static boolean usesPortalRenderTypeShader() {
    return hasPortalShader() && !isIrisShaderpackActive();
  }

  static boolean isIrisShaderpackActive() {
    return IrisInterface.invoker.isShaders();
  }

  static ShaderInstance portalShader() {
    return portalShader;
  }

  @SubscribeEvent
  public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
    event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "portal"), DefaultVertexFormat.NEW_ENTITY),
        shader -> portalShader = shader);
    event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "black_hole_item"), DefaultVertexFormat.NEW_ENTITY),
        shader -> blackHoleItemShader = shader);
  }
}
