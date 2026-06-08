package github.meloweh.portalgun.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.PortalGunClientState;
import github.meloweh.portalgun.config.PortalGunConfig;
import github.meloweh.portalgun.item.PortalGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = PortalGunMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PortalGunHudOverlay {
  private static final ResourceLocation EMPTY_LEFT = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/overlay/lempty.png");
  private static final ResourceLocation EMPTY_RIGHT = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/overlay/rempty.png");
  private static final ResourceLocation FULL_LEFT = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/overlay/lfull.png");
  private static final ResourceLocation FULL_RIGHT = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/overlay/rfull.png");
  private static final int TEXTURE_SIZE = 256;

  private PortalGunHudOverlay() {}

  @SubscribeEvent
  public static void onRenderGuiOverlay(RenderGuiLayerEvent.Post event) {
    if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.options.hideGui || minecraft.screen != null) {
      return;
    }

    ItemStack stack = getHeldPortalGun(minecraft.player);
    if (stack.isEmpty()) {
      return;
    }

    int indicatorSizePercent = PortalGunConfig.PORTAL_GUN_INDICATOR_SIZE.get();
    if (indicatorSizePercent <= 0) {
      return;
    }

    GuiGraphics guiGraphics = event.getGuiGraphics();
    int width = guiGraphics.guiWidth();
    int height = guiGraphics.guiHeight();
    int size = Math.max(16, Math.min(width, height) * indicatorSizePercent / 100);
    int offset = Math.max(1, 5 * indicatorSizePercent / 100);
    int x = (width + offset - size) / 2;
    int y = (height + offset - size) / 2;

    RenderSystem.enableBlend();
    drawIndicatorHalf(guiGraphics, stack, true, x, y, size, PortalGunClientState.isPortalAvailable(stack, true));
    drawIndicatorHalf(guiGraphics, stack, false, x, y, size, PortalGunClientState.isPortalAvailable(stack, false));
    guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    RenderSystem.disableBlend();
  }

  private static ItemStack getHeldPortalGun(LocalPlayer player) {
    if (player == null) {
      return ItemStack.EMPTY;
    }

    ItemStack mainHand = player.getMainHandItem();
    if (PortalGunItem.isPortalGun(mainHand)) {
      return mainHand;
    }

    ItemStack offHand = player.getOffhandItem();
    return PortalGunItem.isPortalGun(offHand) ? offHand : ItemStack.EMPTY;
  }

  private static void drawIndicatorHalf(GuiGraphics guiGraphics, ItemStack stack, boolean typeA, int x, int y, int size, boolean available) {
    int colour = PortalGunItem.getPortalColour(stack, typeA);
    guiGraphics.setColor(((colour >> 16) & 0xFF) / 255.0F, ((colour >> 8) & 0xFF) / 255.0F, (colour & 0xFF) / 255.0F, 1.0F);
    ResourceLocation texture = typeA
        ? (available ? FULL_LEFT : EMPTY_LEFT)
        : (available ? FULL_RIGHT : EMPTY_RIGHT);
    guiGraphics.blit(texture, x, y, size, size, 0.0F, 0.0F, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
  }
}
