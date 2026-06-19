package github.meloweh.portalgun.client.screen;

import github.meloweh.portalgun.menu.SpringPlatformMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class SpringPlatformScreen extends AbstractContainerScreen<SpringPlatformMenu> {
  public SpringPlatformScreen(SpringPlatformMenu menu, Inventory inventory, Component title) {
    super(menu, inventory, title);
    imageHeight = 112;
  }

  @Override
  protected void init() {
    super.init();
    titleLabelX = (imageWidth - font.width(title)) / 2;
    addRenderableWidget(Button.builder(Component.literal("-"), button -> sendButton(0))
        .bounds(leftPos + 48, topPos + 38, 32, 20)
        .build());
    addRenderableWidget(Button.builder(Component.literal("+"), button -> sendButton(1))
        .bounds(leftPos + 96, topPos + 38, 32, 20)
        .build());
    addRenderableWidget(Button.builder(Component.literal("-"), button -> sendButton(2))
        .bounds(leftPos + 48, topPos + 78, 32, 20)
        .build());
    addRenderableWidget(Button.builder(Component.literal("+"), button -> sendButton(3))
        .bounds(leftPos + 96, topPos + 78, 32, 20)
        .build());
  }

  @Override
  public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    super.render(guiGraphics, mouseX, mouseY, partialTick);
    renderTooltip(guiGraphics, mouseX, mouseY);
  }

  @Override
  protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    guiGraphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFB9B4AA);
    guiGraphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xFFE3DDD2);
    guiGraphics.fill(leftPos + 8, topPos + 24, leftPos + imageWidth - 8, topPos + 64, 0xFFD0C8B9);
    guiGraphics.fill(leftPos + 8, topPos + 68, leftPos + imageWidth - 8, topPos + 104, 0xFFD0C8B9);
  }

  @Override
  protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    guiGraphics.drawString(font, title, titleLabelX, 6, 0x404040, false);
    guiGraphics.drawString(font, Component.literal("X Strength: " + menu.getHorizontalStrengthText()), 14, 28, 0x404040, false);
    guiGraphics.drawString(font, Component.literal("Y Strength: " + menu.getVerticalStrengthText()), 14, 72, 0x404040, false);
  }

  private void sendButton(int buttonId) {
    if (minecraft != null && minecraft.player != null && minecraft.gameMode != null && menu.clickMenuButton(minecraft.player, buttonId)) {
      minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
    }
  }
}
