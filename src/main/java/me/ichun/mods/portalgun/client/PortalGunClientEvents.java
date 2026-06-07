package me.ichun.mods.portalgun.client;

import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.client.input.PortalGunKeyMappings;
import me.ichun.mods.portalgun.client.render.MoonDimensionEffects;
import me.ichun.mods.portalgun.client.render.PortalBlockEntityRenderer;
import me.ichun.mods.portalgun.client.render.PortalGunPortalRenderer;
import me.ichun.mods.portalgun.client.render.PortalProjectileRenderer;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import me.ichun.mods.portalgun.world.PortalGunDimensions;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PortalGunClientEvents {
  private PortalGunClientEvents() {}

  @SubscribeEvent
  public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(PortalGunRegistries.PORTAL_PROJECTILE.get(), PortalProjectileRenderer::new);
    event.registerEntityRenderer(PortalGunRegistries.PORTAL_GUN_PORTAL.get(), PortalGunPortalRenderer::new);
    event.registerBlockEntityRenderer(PortalGunRegistries.PORTAL_BLOCK_ENTITY.get(), PortalBlockEntityRenderer::new);
  }

  @SubscribeEvent
  public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
    event.register(PortalGunKeyMappings.GRAB);
    event.register(PortalGunKeyMappings.RESET);
    event.register(PortalGunKeyMappings.ZOOM);
  }

  @SubscribeEvent
  public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
    event.register(PortalGunDimensions.MOON_EFFECTS, new MoonDimensionEffects());
  }

  @SubscribeEvent
  public static void setupClient(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      ItemBlockRenderTypes.setRenderLayer(PortalGunRegistries.PORTAL_BLOCK.get(), RenderType.translucent());
    });
  }
}
