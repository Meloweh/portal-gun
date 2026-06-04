package me.ichun.mods.portalgun.client.core;

import java.util.ArrayList;
import java.util.HashMap;
import me.ichun.mods.ichunutil.client.keybind.KeyBind;
import me.ichun.mods.ichunutil.client.keybind.KeyEvent;
import me.ichun.mods.ichunutil.client.model.item.IModelBase;
import me.ichun.mods.ichunutil.client.model.item.ModelBaseWrapper;
import me.ichun.mods.ichunutil.client.model.item.ModelEmpty;
import me.ichun.mods.ichunutil.client.render.RendererHelper;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import me.ichun.mods.ichunutil.common.iChunUtil;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.client.render.ItemRenderPortalGun;
import me.ichun.mods.portalgun.client.render.PortalGunItemStackRenderer;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.packet.PacketKeyEvent;
import me.ichun.mods.portalgun.common.packet.PacketRequestPortalChannelIndicator;
import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
import me.ichun.mods.portalgun.common.portal.info.ChannelInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.glfw.GLFW;

public class EventHandlerClient
{
  public static final int GRAB_FAIL_SHAKE_DURATION = 8;

  public final ResourceLocation texEmptyL = new ResourceLocation("portalgun", "textures/overlay/lempty.png");
  public final ResourceLocation texEmptyR = new ResourceLocation("portalgun", "textures/overlay/rempty.png");
  public final ResourceLocation texFullL = new ResourceLocation("portalgun", "textures/overlay/lfull.png");
  public final ResourceLocation texFullR = new ResourceLocation("portalgun", "textures/overlay/rfull.png");

  public HashMap<String, HashMap<String, ChannelIndicator>> portalChannels = new HashMap<>();

  public ArrayList<ChannelIndicator> requestedChannels = new ArrayList<>();

  public int lastCurrentItem = -1;
  public ItemStack lastPortalGun = ItemStack.EMPTY;

  public boolean zoom;

  public int zoomCounter = -1;
  public float zoomOriFov = -1.0F;
  public float zoomOriMouse = -1.0F;

  public boolean handHack;

  public boolean holdingResetKey;

  public boolean hasResetPortal;

  public int firingTime;
  public int grabFailShakeTime;
  public int prevGrabFailShakeTime;

  private int lastHandledInputTick = -1;
  private int lastHandledInputKey = Integer.MIN_VALUE;
  private boolean lastHandledInputPressed;


  @SubscribeEvent
  public void onModelRegistry(ModelRegistryEvent event) {
  }


  @SubscribeEvent
  public void onModelBake(ModelBakeEvent event) {
    event.getModelRegistry().put(new ModelResourceLocation("portalgun:item_portalgun", "inventory"), PortalGunItemStackRenderer.createModel());
    event.getModelRegistry().put(new ModelResourceLocation("portalgun:block_portal", "master=true"), ModelEmpty.INSTANCE);
    event.getModelRegistry().put(new ModelResourceLocation("portalgun:block_portal", "master=false"), ModelEmpty.INSTANCE);
  }


  @SubscribeEvent
  public void onKeyEvent(KeyEvent event) {
    handlePortalGunInput(event.keyBind, event.keyBind.isPressed());
  }


  @SubscribeEvent
  public void onMouseInput(InputEvent.MouseInputEvent event) {
    if (event.getAction() == GLFW.GLFW_PRESS || event.getAction() == GLFW.GLFW_RELEASE)
    {
      handlePortalGunInput(new KeyBind(event.getButton() - 100, false, false, false, true).setIsMinecraftBind(), event.getAction() == GLFW.GLFW_PRESS);
    }
  }


  @SubscribeEvent
  public void onKeyboardInput(InputEvent.KeyInputEvent event) {
    if (event.getAction() == GLFW.GLFW_PRESS || event.getAction() == GLFW.GLFW_RELEASE)
    {
      handlePortalGunInput(new KeyBind(KeyBind.glfwToLegacyKey(event.getKey()), false, false, false, true).setIsMinecraftBind(), event.getAction() == GLFW.GLFW_PRESS);
    }
  }


  private void handlePortalGunInput(KeyBind keyBind, boolean pressed) {
    int tick = iChunUtil.eventHandlerClient != null ? iChunUtil.eventHandlerClient.ticks : -1;
    if (this.lastHandledInputTick == tick && this.lastHandledInputKey == keyBind.keyIndex && this.lastHandledInputPressed == pressed)
    {
      return;
    }
    this.lastHandledInputTick = tick;
    this.lastHandledInputKey = keyBind.keyIndex;
    this.lastHandledInputPressed = pressed;

    Minecraft mc = Minecraft.getInstance();
    if (mc.player != null && mc.currentScreen == null && !iChunUtil.eventHandlerClient.hasScreen) {

      ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.player);
      boolean isHoldingPortalGun = (is.getItem() == PortalGun.itemPortalGun);
      if (pressed) {

        if (keyMatches(keyBind, PortalGun.config.keyZoom)) {

          if (!isHoldingPortalGun && this.lastCurrentItem >= 0 && this.lastCurrentItem < 9 && this.lastPortalGun != null && this.lastPortalGun.getItem() == PortalGun.itemPortalGun && (ItemStack.areItemStacksEqual((ItemStack)mc.player.inventory.mainInventory.get(this.lastCurrentItem), this.lastPortalGun) || ItemStack.areItemStacksEqual((ItemStack)mc.player.inventory.offHandInventory.get(0), this.lastPortalGun))) {

            mc.player.inventory.currentItem = this.lastCurrentItem;
            isHoldingPortalGun = true;
          } 
          if (isHoldingPortalGun) {

            this.zoom = !this.zoom;
            if (this.zoom && this.zoomOriFov == -1.0F)
            {
              this.zoomOriFov = (float)mc.gameSettings.fovSetting;
              this.zoomOriMouse = (float)mc.gameSettings.mouseSensitivity;
            }

          } 
        } else if (keyMatches(keyBind, PortalGun.config.keyReset)) {

          this.holdingResetKey = isHoldingPortalGun;
        }
        else if (keyMatches(keyBind, PortalGun.config.keyGrab)) {

          if (isHoldingPortalGun)
          {
            if (hasLocalGrabTarget((EntityLivingBase)mc.player))
            {
              iChunUtil.proxy.nudgeHand(-15.0F);
            }
            else
            {
              startGrabFailShake();
            }
          }
          PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(5));
        }
        else if (isHoldingPortalGun) {

          KeyBind attackBind = iChunUtil.eventHandlerClient.mcKeyBindList.get(mc.gameSettings.keyBindAttack);
          KeyBind useBind = iChunUtil.eventHandlerClient.mcKeyBindList.get(mc.gameSettings.keyBindUseItem);
          if (keyMatches(keyBind, attackBind)) {

            if (this.holdingResetKey)
            {
              this.hasResetPortal = true;
              PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(1));
              iChunUtil.proxy.nudgeHand(-15.0F);
            }
            else
            {
              this.firingTime = 0;
              PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(3));
              iChunUtil.proxy.nudgeHand(50.0F);
            }

          } else if (keyMatches(keyBind, useBind)) {

            if (this.holdingResetKey)
            {
              this.hasResetPortal = true;
              PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(2));
              iChunUtil.proxy.nudgeHand(-15.0F);
            }
            else
            {
              this.firingTime = 0;
              PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(4));
              iChunUtil.proxy.nudgeHand(50.0F);
            }

          } 
        } 
      } else if (keyMatches(keyBind, PortalGun.config.keyReset) && isHoldingPortalGun) {

        if (this.holdingResetKey && !this.hasResetPortal) {

          PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(0));
          iChunUtil.proxy.nudgeHand(-15.0F);
        } 
        this.holdingResetKey = false;
        this.hasResetPortal = false;
      } 
    } 
  }


  private boolean keyMatches(KeyBind actual, KeyBind expected) {
    return expected != null && actual.keyIndex == expected.keyIndex && actual.holdShift == expected.holdShift && actual.holdCtrl == expected.holdCtrl && actual.holdAlt == expected.holdAlt;
  }


  private boolean hasLocalGrabTarget(EntityLivingBase living) {
    if (GrabHandler.hasHandlerType(living, Side.CLIENT, null))
    {
      return true;
    }
    RayTraceResult hit = EntityHelper.getEntityLook(living, 5.0D);
    return hit != null && (hit.type == RayTraceResult.Type.BLOCK || hit.type == RayTraceResult.Type.ENTITY);
  }


  private void startGrabFailShake() {
    this.grabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
    this.prevGrabFailShakeTime = GRAB_FAIL_SHAKE_DURATION;
  }


  public float getGrabFailShakeProgress(float partialTick) {
    if (this.grabFailShakeTime <= 0 && this.prevGrabFailShakeTime <= 0)
    {
      return 0.0F;
    }
    float shakeTime = this.prevGrabFailShakeTime + (this.grabFailShakeTime - this.prevGrabFailShakeTime) * partialTick;
    return MathHelper.clamp(shakeTime / (float)GRAB_FAIL_SHAKE_DURATION, 0.0F, 1.0F);
  }


  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    Minecraft mc = Minecraft.getInstance();
    if (event.phase == TickEvent.Phase.START) {

      if (this.zoomCounter > -1)
      {
        if (this.zoom)
        {
          mc.gameSettings.fovSetting = this.zoomOriFov * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.clamp((this.zoomCounter + event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
          mc.gameSettings.mouseSensitivity = this.zoomOriMouse * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.clamp((this.zoomCounter + event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
        }
        else
        {
          if (this.zoomCounter == 0) {

            mc.gameSettings.fovSetting = this.zoomOriFov;
            mc.gameSettings.mouseSensitivity = this.zoomOriMouse;
          }
          else {

            mc.gameSettings.fovSetting = this.zoomOriFov * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.clamp((this.zoomCounter - event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
            mc.gameSettings.mouseSensitivity = this.zoomOriMouse * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.clamp((this.zoomCounter - event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
          } 
          mc.renderGlobal.lastViewEntityYaw -= 10.0D;

        }

      }
    }
    else if (mc.player != null && mc.currentScreen == null && PortalGun.config.portalgunIndicatorSize > 0 && !mc.gameSettings.hideGUI) {

      ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.player);
      boolean isHoldingPortalGun = (is.getItem() == PortalGun.itemPortalGun);
      if (isHoldingPortalGun && is.getTag() != null && !GrabHandler.hasHandlerType((EntityLivingBase)mc.player, Side.CLIENT, null)) {

        NBTTagCompound tag = is.getTag();
        ChannelIndicator indicator = getPortalChannelIndicator(tag.getString("uuid"), tag.getString("channelName"), (mc.player.getEntityWorld()).dimension.getType().getId());
        if (indicator.info.colourA != -1) {

          GlStateManager.enableBlend();
          GlStateManager.blendFunc(770, 771);
          GlStateManager.alphaFunc(516, 0.005F);
          ScaledResolution reso = new ScaledResolution(mc);
          double width = reso.getScaledWidth_double();
          double height = reso.getScaledHeight_double();
          double size = Math.min(width, height) * PortalGun.config.portalgunIndicatorSize / 100.0D;
          double posX = (width + (5 * PortalGun.config.portalgunIndicatorSize) / 100.0D - size) / 2.0D;
          double posY = (height + (5 * PortalGun.config.portalgunIndicatorSize) / 100.0D - size) / 2.0D;
          RendererHelper.setColorFromInt(indicator.info.colourA);
          RendererHelper.drawTextureOnScreen(indicator.portalAAvailable ? this.texFullL : this.texEmptyL, posX, indicator.portalAAvailable ? (posY - 0.5D) : posY, size, size, 0.0D);
          RendererHelper.setColorFromInt(indicator.info.colourB);
          RendererHelper.drawTextureOnScreen(indicator.portalBAvailable ? this.texFullR : this.texEmptyR, posX, posY, size, size, 0.0D);
          RendererHelper.setColorFromInt(16777215);
          GlStateManager.alphaFunc(516, 0.1F);
          GlStateManager.disableBlend();
        } 
      } 
    } 
  }


  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.END) {

      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {

        ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.player);
        boolean isHoldingPortalGun = (is.getItem() == PortalGun.itemPortalGun);
        if (this.zoom) {

          if (this.zoomCounter < 5 && !mc.isGamePaused())
          {
            this.zoomCounter++;
          }
          if (!isHoldingPortalGun)
          {
            this.zoom = false;
            this.zoomCounter--;

          }

        }
        else if (this.zoomCounter > -1) {

          this.zoomCounter--;
          if (this.zoomCounter == -1) {

            this.zoomOriFov = -1.0F;
            this.zoomOriMouse = -1.0F;
          } 
        } 

        this.lastCurrentItem = mc.player.inventory.currentItem;
        this.lastPortalGun = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.player);
        this.firingTime++;
        this.prevGrabFailShakeTime = this.grabFailShakeTime;
        if (this.grabFailShakeTime > 0 && !mc.isGamePaused())
        {
          this.grabFailShakeTime--;
        }
      } 
    } 
  }


  @SubscribeEvent
  public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
    Minecraft.getInstance().addScheduledTask(this::disconnectFromServer);
  }


  public void disconnectFromServer() {
    this.portalChannels.clear();
    this.requestedChannels.clear();
    this.lastCurrentItem = -1;
    this.lastPortalGun = null;
    this.zoom = false;
    this.zoomCounter = -1;
    if (this.zoomOriFov > 0.0F) {

      (Minecraft.getInstance()).gameSettings.fovSetting = this.zoomOriFov;
      (Minecraft.getInstance()).gameSettings.mouseSensitivity = this.zoomOriMouse;
    } 
    this.zoomOriFov = -1.0F;
    this.zoomOriMouse = -1.0F;
    this.holdingResetKey = false;
    this.hasResetPortal = false;
    this.grabFailShakeTime = 0;
    this.prevGrabFailShakeTime = 0;
  }


  @SubscribeEvent
  public void onHandRender(RenderHandEvent event) {
    Minecraft mc = Minecraft.getInstance();
    ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.player);
    boolean isHoldingPortalGun = (is.getItem() == PortalGun.itemPortalGun);
    if (isHoldingPortalGun && this.zoomCounter >= 0)
    {
      this.handHack = true;
    }
  }


  @SubscribeEvent
  public void onFovModifierEvent(EntityViewRenderEvent.FOVModifier event) {
    if (this.handHack && event.getFOV() == 70.0F) {

      this.handHack = false;
      event.setFOV((Minecraft.getInstance()).gameSettings.fovSetting);
    } 
  }


  public ChannelIndicator getPortalChannelIndicator(String uuid, String channel, int dimension) {
    boolean request = false;
    HashMap<String, ChannelIndicator> channels = this.portalChannels.get(uuid);
    if (channels == null) {

      request = true;
      channels = new HashMap<>();
      this.portalChannels.put(uuid, channels);
    } 
    ChannelIndicator indicator = channels.get(channel);
    if (indicator == null) {

      request = true;
      indicator = new ChannelIndicator(new ChannelInfo(uuid, channel), dimension);
      channels.put(channel, indicator);
    } 
    if (request && !this.requestedChannels.contains(indicator)) {

      this.requestedChannels.add(indicator);
      PortalGun.channel.sendToServer((AbstractPacket)new PacketRequestPortalChannelIndicator(uuid, channel, dimension));
    } 
    return indicator;
  }
}
