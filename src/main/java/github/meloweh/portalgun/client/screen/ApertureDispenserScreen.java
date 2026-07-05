package github.meloweh.portalgun.client.screen;

import github.meloweh.portalgun.menu.ApertureDispenserMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ApertureDispenserScreen extends AbstractContainerScreen<ApertureDispenserMenu> {
  private static final ResourceLocation CONTAINER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/dispenser.png");
  private Button autoButton;
  private Button trackLandedBlocksButton;
  private Button jamStopButton;
  private Button cooldownDownButton;
  private Button cooldownUpButton;

  public ApertureDispenserScreen(ApertureDispenserMenu menu, Inventory inventory, Component title) {
    super(menu, inventory, title);
  }

  @Override
  protected void init() {
    super.init();
    titleLabelX = (imageWidth - font.width(title)) / 2;
    autoButton = addRenderableWidget(Button.builder(autoButtonLabel(), button -> sendButton(0))
        .bounds(leftPos + 8, topPos + 17, 50, 20)
        .build());
    trackLandedBlocksButton = addRenderableWidget(Button.builder(trackLandedBlocksButtonLabel(), button -> sendButton(3))
        .bounds(leftPos + 118, topPos + 17, 50, 20)
        .build());
    jamStopButton = addRenderableWidget(Button.builder(jamStopButtonLabel(), button -> sendButton(4))
        .bounds(leftPos + 118, topPos + 42, 82, 20)
        .build());
    cooldownDownButton = addRenderableWidget(Button.builder(Component.literal("-"), button -> sendButton(1))
        .bounds(leftPos + 8, topPos + 42, 23, 20)
        .build());
    cooldownUpButton = addRenderableWidget(Button.builder(Component.literal("+"), button -> sendButton(2))
        .bounds(leftPos + 35, topPos + 42, 23, 20)
        .build());
    updateButtonMessages();
  }

  @Override
  protected void containerTick() {
    super.containerTick();
    updateButtonMessages();
  }

  @Override
  public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    super.render(guiGraphics, mouseX, mouseY, partialTick);
    renderTooltip(guiGraphics, mouseX, mouseY);
  }

  @Override
  protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    int x = (width - imageWidth) / 2;
    int y = (height - imageHeight) / 2;
    guiGraphics.blit(CONTAINER_LOCATION, x, y, 0, 0, imageWidth, imageHeight);
  }

  @Override
  protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    super.renderLabels(guiGraphics, mouseX, mouseY);
    guiGraphics.drawString(font, Component.literal(menu.getRespawnCooldownMillis() + " ms"), 8, 66, 0x404040, false);
  }

  private void sendButton(int buttonId) {
    if (minecraft != null && minecraft.player != null && minecraft.gameMode != null && menu.clickMenuButton(minecraft.player, buttonId)) {
      minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
      updateButtonMessages();
    }
  }

  private void updateButtonMessages() {
    if (autoButton != null) {
      autoButton.setMessage(autoButtonLabel());
    }
    if (trackLandedBlocksButton != null) {
      trackLandedBlocksButton.setMessage(trackLandedBlocksButtonLabel());
    }
    if (jamStopButton != null) {
      jamStopButton.setMessage(jamStopButtonLabel());
    }
  }

  private Component autoButtonLabel() {
    return Component.literal(menu.isAutoRespawn() ? "Auto" : "Manual");
  }

  private Component trackLandedBlocksButtonLabel() {
    return Component.literal(menu.isTrackingLandedBlocks() ? "[x] Block" : "[ ] Block");
  }

  private Component jamStopButtonLabel() {
    return Component.literal(menu.isJamStop() ? "[x] Jam Stop" : "[ ] Jam Stop");
  }
}
