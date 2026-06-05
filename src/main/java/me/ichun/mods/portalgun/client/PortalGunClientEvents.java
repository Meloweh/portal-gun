package me.ichun.mods.portalgun.client;

import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.client.input.PortalGunKeyMappings;
import me.ichun.mods.portalgun.client.render.PortalBlockEntityRenderer;
import me.ichun.mods.portalgun.client.render.PortalRenderStageEvents;
import me.ichun.mods.portalgun.client.render.PortalProjectileRenderer;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PortalGunClientEvents {
  private PortalGunClientEvents() {}

  @SubscribeEvent
  public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(PortalGunRegistries.PORTAL_PROJECTILE.get(), PortalProjectileRenderer::new);
    event.registerBlockEntityRenderer(PortalGunRegistries.PORTAL_BLOCK_ENTITY.get(), PortalBlockEntityRenderer::new);
  }

  @SubscribeEvent
  public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
    event.register(PortalGunKeyMappings.GRAB);
    event.register(PortalGunKeyMappings.RESET);
    event.register(PortalGunKeyMappings.ZOOM);
  }

  @SubscribeEvent
  public static void setupClient(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      ItemBlockRenderTypes.setRenderLayer(PortalGunRegistries.PORTAL_BLOCK.get(), RenderType.translucent());
      MinecraftForge.EVENT_BUS.addListener(PortalRenderStageEvents::onRenderLevelStage);
    });
  }
}
