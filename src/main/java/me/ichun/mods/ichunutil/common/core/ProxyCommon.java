package me.ichun.mods.ichunutil.common.core;

import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.util.UUID;
import me.ichun.mods.ichunutil.client.keybind.KeyBind;
import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
import me.ichun.mods.ichunutil.common.core.event.EventHandlerServer;
import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.iChunUtil;
import me.ichun.mods.ichunutil.common.packet.mod.PacketBlockEntityData;
import me.ichun.mods.ichunutil.common.packet.mod.PacketRequestBlockEntityData;
import me.ichun.mods.portalgun.common.PortalGun;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ProxyCommon {
  public void preInit() {
    EntityRegistry.registerModEntity(new ResourceLocation("ichunutil", "entity_block"), EntityBlock.class, "EntityBlock", 500, PortalGun.instance, 160, 3, true);
    iChunUtil.channel = new PacketChannel("ichunutil", PacketBlockEntityData.class, PacketRequestBlockEntityData.class);
    MinecraftForge.EVENT_BUS.register(new EventHandlerServer());
  }

  public void init() {
  }

  public void postInit() {
    for (ConfigBase cfg : ConfigHandler.configs) {
      cfg.setup();
    }
  }

  public String getPlayerId() {
    return EntityHelper.uuidExample.toString().replaceAll("-", "");
  }

  public String getPlayerName() {
    return "Server";
  }

  public void setGameProfileLookupService() {
    MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (server != null) {
      EntityHelper.sessionService = server.getMinecraftSessionService();
      EntityHelper.profileCache = server.getPlayerProfileCache();
    }
  }

  public void nudgeHand(float mag) {
  }

  public void adjustRotation(Entity entity, float yawChange, float pitchChange) {
    entity.prevRotationYaw += yawChange;
    entity.rotationYaw += yawChange;
    entity.prevRotationPitch += pitchChange;
    entity.rotationPitch += pitchChange;
    entity.prevRotationYaw %= 360.0F;
    entity.rotationYaw %= 360.0F;
    while (entity.prevRotationYaw < 0.0F) {
      entity.prevRotationYaw += 360.0F;
    }
    while (entity.rotationYaw < 0.0F) {
      entity.rotationYaw += 360.0F;
    }
    entity.prevRotationPitch %= 90.05F;
    entity.rotationPitch %= 90.05F;
  }

  public EntityPlayer getMcPlayer() {
    return null;
  }

  public void rebuildRecipeTable() {
  }

  @SideOnly(Side.CLIENT)
  public KeyBind registerKeyBind(KeyBind bind, KeyBind replacing) {
    return bind;
  }

  @SideOnly(Side.CLIENT)
  public void registerMinecraftKeyBind(KeyBinding bind) {
  }
}
