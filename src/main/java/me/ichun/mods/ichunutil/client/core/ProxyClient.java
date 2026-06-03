package me.ichun.mods.ichunutil.client.core;

import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.File;
import java.util.UUID;
import me.ichun.mods.ichunutil.client.core.event.EventHandlerClient;
import me.ichun.mods.ichunutil.client.keybind.KeyBind;
import me.ichun.mods.ichunutil.client.render.RendererHelper;
import me.ichun.mods.ichunutil.client.render.entity.RenderBlock;
import me.ichun.mods.ichunutil.common.core.ProxyCommon;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.iChunUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ProxyClient extends ProxyCommon {
  public void preInit() {
    super.preInit();
    RendererHelper.init();
    EntityHelper.injectMinecraftPlayerGameProfile();
    iChunUtil.eventHandlerClient = new EventHandlerClient();
    MinecraftForge.EVENT_BUS.register(iChunUtil.eventHandlerClient);
    RenderingRegistry.registerEntityRenderingHandler(EntityBlock.class, (IRenderFactory)new RenderBlock.RenderFactory());
  }

  public String getPlayerId() {
    return Minecraft.getMinecraft().getSession().getPlayerID().replaceAll("-", "");
  }

  public String getPlayerName() {
    return Minecraft.getMinecraft().getSession().getUsername();
  }

  public void setGameProfileLookupService() {
    YggdrasilAuthenticationService auth = new YggdrasilAuthenticationService(Minecraft.getMinecraft().getProxy(), UUID.randomUUID().toString());
    EntityHelper.sessionService = auth.createMinecraftSessionService();
    GameProfileRepository repository = auth.createProfileRepository();
    EntityHelper.profileCache = new PlayerProfileCache(repository, new File(Minecraft.getMinecraft().mcDataDir, MinecraftServer.USER_CACHE_FILE.getName()));
  }

  public void adjustRotation(Entity ent, float yawChange, float pitchChange) {
    float prevYaw = 0.0F;
    float yaw = 0.0F;
    float prevPitch = 0.0F;
    float pitch = 0.0F;
    if (ent instanceof EntityPlayerSP) {
      EntityPlayerSP player = (EntityPlayerSP)ent;
      prevYaw = player.prevRotationYaw - player.prevRenderArmYaw;
      yaw = player.rotationYaw - player.renderArmYaw;
      prevPitch = player.prevRotationPitch - player.prevRenderArmPitch;
      pitch = player.rotationPitch - player.renderArmPitch;
    }
    super.adjustRotation(ent, yawChange, pitchChange);
    if (ent instanceof EntityPlayerSP) {
      EntityPlayerSP player = (EntityPlayerSP)ent;
      player.prevRenderArmYaw = player.prevRotationYaw - prevYaw;
      player.renderArmYaw = player.rotationYaw - yaw;
      player.prevRenderArmPitch = player.prevRotationPitch - prevPitch;
      player.renderArmPitch = player.rotationPitch - pitch;
    }
  }

  public void nudgeHand(float mag) {
    Minecraft.getMinecraft().player.prevRenderArmPitch += mag;
  }

  public EntityPlayer getMcPlayer() {
    return Minecraft.getMinecraft().player;
  }

  @SideOnly(Side.CLIENT)
  public KeyBind registerKeyBind(KeyBind bind, KeyBind replacing) {
    if (replacing != null) {
      if (bind.equals(replacing)) {
        return replacing;
      }
      for (int i = iChunUtil.eventHandlerClient.keyBindList.size() - 1; i >= 0; i--) {
        KeyBind keybind = iChunUtil.eventHandlerClient.keyBindList.get(i);
        if (keybind.equals(replacing)) {
          keybind.usages--;
          if (keybind.usages <= 0) {
            iChunUtil.eventHandlerClient.keyBindList.remove(i);
          }
          bind.ignoreHold = keybind.ignoreHold;
        }
      }
    }
    for (KeyBind keybind : iChunUtil.eventHandlerClient.keyBindList) {
      if (keybind.equals(bind)) {
        keybind.usages++;
        return keybind;
      }
    }
    bind.usages++;
    iChunUtil.eventHandlerClient.keyBindList.add(bind);
    return bind;
  }

  @SideOnly(Side.CLIENT)
  public void registerMinecraftKeyBind(KeyBinding bind) {
    iChunUtil.eventHandlerClient.mcKeyBindList.put(bind, new KeyBind(bind.getKeyCode(), false, false, false, true).setIsMinecraftBind());
  }
}
