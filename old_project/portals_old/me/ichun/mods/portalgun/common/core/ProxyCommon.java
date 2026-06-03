/*    */ package me.ichun.mods.portalgun.common.core;
/*    */ 
/*    */ import java.util.List;
/*    */ import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
/*    */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*    */ import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
/*    */ import me.ichun.mods.portalgun.common.PortalGun;
/*    */ import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
/*    */ import me.ichun.mods.portalgun.common.item.ItemPortalGun;
/*    */ import me.ichun.mods.portalgun.common.packet.PacketGrabEvent;
/*    */ import me.ichun.mods.portalgun.common.packet.PacketKeyEvent;
/*    */ import me.ichun.mods.portalgun.common.packet.PacketPortalChannelIndicator;
/*    */ import me.ichun.mods.portalgun.common.packet.PacketRequestPortalChannelIndicator;
/*    */ import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
/*    */ import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraftforge.common.ForgeChunkManager;
/*    */ import net.minecraftforge.common.MinecraftForge;
/*    */ import net.minecraftforge.fml.common.registry.EntityRegistry;
/*    */ import net.minecraftforge.fml.common.registry.GameRegistry;
/*    */ import net.minecraftforge.oredict.OreDictionary;
/*    */ 
/*    */ public class ProxyCommon
/*    */ {
/*    */   public void preInit() {
/* 26 */     WorldPortals.init();
/*    */     
/* 28 */     ItemHandler.registerDualHandedItem(ItemPortalGun.class);
/*    */     
/* 30 */     GameRegistry.registerTileEntity(TilePortalMaster.class, "PortalGun_TileEntityPortalMaster");
/* 31 */     GameRegistry.registerTileEntity(TilePortalBase.class, "PortalGun_TileEntityPortalBase");
/*    */     
/* 33 */     EntityRegistry.registerModEntity(new ResourceLocation("portalgun", "entity_portal"), EntityPortalProjectile.class, "EntityPortalProjectile", 800, PortalGun.instance, 160, 5, true);
/*    */     
/* 35 */     PortalGun.eventHandlerServer = new EventHandlerServer();
/* 36 */     MinecraftForge.EVENT_BUS.register(PortalGun.eventHandlerServer);
/*    */     
/* 38 */     if (PortalGun.config.canPortalProjectilesChunkload == 1)
/*    */     {
/* 40 */       ForgeChunkManager.setForcedChunkLoadingCallback(PortalGun.instance, new ChunkLoadHandler());
/*    */     }
/*    */     
/* 43 */     PortalGun.channel = new PacketChannel("PortalGun", new Class[] { PacketRequestPortalChannelIndicator.class, PacketPortalChannelIndicator.class, PacketKeyEvent.class, PacketGrabEvent.class });
/*    */   }
/*    */ 
/*    */   
/*    */   public void postInit() {
/* 48 */     PortalGun.oreDictDustEnderPearl = (List)OreDictionary.getOres("dustEnderPearl");
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/core/ProxyCommon.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */