package github.meloweh.portalgun.client;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.input.PortalGunKeyMappings;
import github.meloweh.portalgun.client.model.RadioModel;
import github.meloweh.portalgun.client.model.TurretModel;
import github.meloweh.portalgun.client.render.ApertureDispenserBlockEntityRenderer;
import github.meloweh.portalgun.client.render.HighEnergyPelletRenderer;
import github.meloweh.portalgun.client.render.MoonDimensionEffects;
import github.meloweh.portalgun.client.render.PortalBlockEntityRenderer;
import github.meloweh.portalgun.client.render.PortalGunPortalRenderer;
import github.meloweh.portalgun.client.render.PortalProjectileRenderer;
import github.meloweh.portalgun.client.render.RadioRenderer;
import github.meloweh.portalgun.client.render.SpringPlatformBlockEntityRenderer;
import github.meloweh.portalgun.client.render.TurretBulletRenderer;
import github.meloweh.portalgun.client.render.TurretLaserSegmentRenderer;
import github.meloweh.portalgun.client.render.TurretRenderer;
import github.meloweh.portalgun.client.screen.ApertureDispenserScreen;
import github.meloweh.portalgun.client.screen.HighEnergyPelletCatcherScreen;
import github.meloweh.portalgun.client.screen.SpringPlatformScreen;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import github.meloweh.portalgun.world.PortalGunDimensions;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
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
    event.registerEntityRenderer(PortalGunRegistries.SENTRY_TURRET.get(), TurretRenderer::new);
    event.registerEntityRenderer(PortalGunRegistries.TURRET_BULLET.get(), TurretBulletRenderer::new);
    event.registerEntityRenderer(PortalGunRegistries.HIGH_ENERGY_PELLET.get(), HighEnergyPelletRenderer::new);
    event.registerEntityRenderer(PortalGunRegistries.RADIO.get(), RadioRenderer::new);
    event.registerEntityRenderer(PortalGunRegistries.TURRET_LASER_SEGMENT.get(), TurretLaserSegmentRenderer::new);
    event.registerBlockEntityRenderer(PortalGunRegistries.PORTAL_BLOCK_ENTITY.get(), PortalBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(PortalGunRegistries.SPRING_PLATFORM_BLOCK_ENTITY.get(), SpringPlatformBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(PortalGunRegistries.APERTURE_DISPENSER_BLOCK_ENTITY.get(), ApertureDispenserBlockEntityRenderer::new);
  }

  @SubscribeEvent
  public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
    event.registerLayerDefinition(TurretModel.LAYER, TurretModel::createBodyLayer);
    event.registerLayerDefinition(RadioModel.LAYER, RadioModel::createBodyLayer);
  }

  @SubscribeEvent
  public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
    event.register(PortalGunKeyMappings.GRAB);
    event.register(PortalGunKeyMappings.RESET);
    event.register(PortalGunKeyMappings.ZOOM);
  }

  @SubscribeEvent
  public static void registerMenuScreens(RegisterMenuScreensEvent event) {
    event.register(PortalGunRegistries.APERTURE_DISPENSER_MENU.get(), ApertureDispenserScreen::new);
    event.register(PortalGunRegistries.HIGH_ENERGY_PELLET_CATCHER_MENU.get(), HighEnergyPelletCatcherScreen::new);
    event.register(PortalGunRegistries.SPRING_PLATFORM_MENU.get(), SpringPlatformScreen::new);
  }

  @SubscribeEvent
  public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
    event.register(PortalGunDimensions.MOON_EFFECTS, new MoonDimensionEffects());
  }

  @SubscribeEvent
  public static void setupClient(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      ItemBlockRenderTypes.setRenderLayer(PortalGunRegistries.PORTAL_BLOCK.get(), RenderType.translucent());
      ItemBlockRenderTypes.setRenderLayer(PortalGunRegistries.APERTURE_DISPENSER.get(), RenderType.cutout());
      ItemBlockRenderTypes.setRenderLayer(PortalGunRegistries.HIGH_ENERGY_PELLET_LAUNCHER.get(), RenderType.cutout());
      ItemBlockRenderTypes.setRenderLayer(PortalGunRegistries.HIGH_ENERGY_PELLET_CATCHER.get(), RenderType.cutout());
    });
  }
}
