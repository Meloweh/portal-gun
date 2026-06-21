package github.meloweh.portalgun.client;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.render.PortalGunArmRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PortalGunClientRenderEvents {
  private PortalGunClientRenderEvents() {}

  @SubscribeEvent
  public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
    PortalGunArmRenderState.hidePortalGunPlayerArm(event);
  }

  @SubscribeEvent
  public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
    PortalGunArmRenderState.restorePortalGunPlayerArm(event);
  }
}
