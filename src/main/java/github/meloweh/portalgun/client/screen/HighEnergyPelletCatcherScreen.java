package github.meloweh.portalgun.client.screen;

import github.meloweh.portalgun.menu.HighEnergyPelletCatcherMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class HighEnergyPelletCatcherScreen extends AbstractContainerScreen<HighEnergyPelletCatcherMenu> {
  private Button timeoutDownButton;
  private Button timeoutUpButton;

  public HighEnergyPelletCatcherScreen(HighEnergyPelletCatcherMenu menu, Inventory inventory, Component title) {
    super(menu, inventory, title);
    imageHeight = 96;
  }

  @Override
  protected void init() {
    super.init();
    titleLabelX = (imageWidth - font.width(title)) / 2;
    timeoutDownButton = addRenderableWidget(Button.builder(Component.literal("-"), button -> sendButton(0))
        .bounds(leftPos + 48, topPos + 48, 32, 20)
        .build());
    timeoutUpButton = addRenderableWidget(Button.builder(Component.literal("+"), button -> sendButton(1))
        .bounds(leftPos + 96, topPos + 48, 32, 20)
        .build());
  }

  @Override
  public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    super.render(guiGraphics, mouseX, mouseY, partialTick);
    renderTooltip(guiGraphics, mouseX, mouseY);
  }

  @Override
  protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    guiGraphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFCBC6C0);
    guiGraphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xFFE8E0D4);
    guiGraphics.fill(leftPos + 8, topPos + 24, leftPos + imageWidth - 8, topPos + 40, 0xFFD5CDC0);
    guiGraphics.fill(leftPos + 8, topPos + 72, leftPos + imageWidth - 8, topPos + 88, 0xFFD5CDC0);
  }

  @Override
  protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    guiGraphics.drawString(font, title, titleLabelX, 6, 0x404040, false);
    guiGraphics.drawString(font, Component.literal("Timeout: " + menu.getCaptureTimeoutMillis() + " ms"), 14, 28, 0x404040, false);
    guiGraphics.drawString(font, Component.literal("Remaining: " + menu.getCapturedMillisRemaining() + " ms"), 14, 76, 0x404040, false);
  }

  private void sendButton(int buttonId) {
    if (minecraft != null && minecraft.player != null && minecraft.gameMode != null && menu.clickMenuButton(minecraft.player, buttonId)) {
      minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
    }
  }
}
