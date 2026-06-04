package me.ichun.mods.portalgun.client;

import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.client.render.PortalProjectileRenderer;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PortalGunClientEvents {
  private PortalGunClientEvents() {}

  @SubscribeEvent
  public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(PortalGunRegistries.PORTAL_PROJECTILE.get(), PortalProjectileRenderer::new);
  }

  @SubscribeEvent
  public static void setupClient(FMLClientSetupEvent event) {
    event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(PortalGunRegistries.PORTAL_BLOCK.get(), RenderType.translucent()));
  }
}
