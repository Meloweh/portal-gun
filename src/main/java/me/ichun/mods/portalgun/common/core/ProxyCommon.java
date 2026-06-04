package me.ichun.mods.portalgun.common.core;

import java.util.List;
import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
import me.ichun.mods.portalgun.common.item.ItemPortalGun;
import me.ichun.mods.portalgun.common.packet.PacketGrabEvent;
import me.ichun.mods.portalgun.common.packet.PacketKeyEvent;
import me.ichun.mods.portalgun.common.packet.PacketPortalChannelIndicator;
import me.ichun.mods.portalgun.common.packet.PacketRequestPortalChannelIndicator;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.oredict.OreDictionary;

public class ProxyCommon
{
  public void preInit() {
    WorldPortals.init();

    ItemHandler.registerDualHandedItem(ItemPortalGun.class);

    PortalGun.eventHandlerServer = new EventHandlerServer();
    MinecraftForge.EVENT_BUS.register(PortalGun.eventHandlerServer);
    FMLJavaModLoadingContext.get().getModEventBus().register(PortalGun.eventHandlerServer);

    if (PortalGun.config.canPortalProjectilesChunkload == 1)
    {
      ForgeChunkManager.setForcedChunkLoadingCallback(PortalGun.instance, new ChunkLoadHandler());
    }

    PortalGun.channel = new PacketChannel("PortalGun", new Class[] { PacketRequestPortalChannelIndicator.class, PacketPortalChannelIndicator.class, PacketKeyEvent.class, PacketGrabEvent.class });
  }


  public void postInit() {
    PortalGun.oreDictDustEnderPearl = (List)OreDictionary.getOres("dustEnderPearl");
  }
}
