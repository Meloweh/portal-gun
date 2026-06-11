/*     */ package portalgun.common.core;
/*     */ 
/*     */ import ce;
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.IPlayerTracker;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.network.IConnectionHandler;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import cpw.mods.fml.common.network.Player;
/*     */ import dj;
/*     */ import dx;
/*     */ import eg;
/*     */ import eh;
/*     */ import it;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.IOException;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.server.MinecraftServer;
/*     */ import portalgun.common.PortalGun;
/*     */ import qx;
/*     */ import xv;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ConnectionHandler
/*     */   implements IConnectionHandler, IPlayerTracker
/*     */ {
/*     */   public void connectionOpened(eh netClientHandler, String server, int port, ce manager) {}
/*     */   
/*     */   public void connectionOpened(eh netClientHandler, MinecraftServer server, ce manager) {}
/*     */   
/*     */   public String connectionReceived(it netHandler, ce manager) {
/*  44 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void clientLoggedIn(eh clientHandler, ce manager, dx login) {
/*  50 */     PortalGun.proxy.tickHandlerClient.grabMap.clear();
/*  51 */     PortalGun.proxy.tickHandlerClient.portals.clear();
/*     */     
/*  53 */     Settings.map.put("oriModPartsDisabled", Settings.getSettingsInt("modPartsDisabled"));
/*  54 */     Settings.map.put("oriPortalGunFuel", Integer.valueOf(Settings.getSettings("portalGunFuel")));
/*     */     
/*  56 */     Minecraft mc = Minecraft.x();
/*  57 */     ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/*  58 */     DataOutputStream stream = new DataOutputStream(bytes);
/*     */ 
/*     */     
/*     */     try {
/*  62 */       stream.writeByte(0);
/*     */       
/*  64 */       stream.writeInt((PortalGun.blockPortal == PortalGun.blockDummy) ? PortalGun.getSettings("idPortal") : PortalGun.blockPortal.cm);
/*  65 */       stream.writeInt((PortalGun.blockMulti == PortalGun.blockDummy) ? PortalGun.getSettings("idMulti") : PortalGun.blockMulti.cm);
/*  66 */       stream.writeInt(PortalGun.getSettings("itemIdIndex"));
/*  67 */       stream.writeInt(PortalGun.getSettings("recordIdIndex"));
/*     */       
/*  69 */       stream.writeInt(PortalGun.getCHex(mc.g.bQ + "_A1"));
/*  70 */       stream.writeInt(PortalGun.getCHex(mc.g.bQ + "_A2"));
/*  71 */       stream.writeInt(PortalGun.getCHex(mc.g.bQ + "_B1"));
/*  72 */       stream.writeInt(PortalGun.getCHex(mc.g.bQ + "_B2"));
/*     */       
/*  74 */       int[] disabled = Settings.getSettingsInt("modPartsDisabled");
/*  75 */       stream.writeByte(disabled.length);
/*  76 */       for (int i = 0; i < disabled.length; i++)
/*     */       {
/*  78 */         stream.writeByte(disabled[i]);
/*     */       }
/*  80 */       PacketDispatcher.sendPacketToServer((eg)new dj("PortalGun", bytes.toByteArray()));
/*  81 */       PortalGun.console("Sending client info to server");
/*     */     }
/*  83 */     catch (IOException e) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void playerLoggedIn(Player player, eh netHandler, ce manager) {}
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void connectionClosed(ce manager) {
/*  96 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
/*     */       
/*     */       try {
/*     */         
/* 100 */         int i1 = Integer.parseInt(Settings.map.get("oriPortalGunFuel".trim()).toString());
/* 101 */         Settings.map.put("portalGunFuel", Integer.valueOf(i1));
/* 102 */         Settings.map.put("modPartsDisabled", Settings.getSettingsInt("oriModPartsDisabled"));
/*     */       }
/* 104 */       catch (Exception e) {
/*     */         
/* 106 */         PortalGun.console("Failed to restore setting, probably due to unsuccessful connection to a server.");
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void onPlayerLogin(qx player) {}
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void onPlayerLogout(qx player) {
/* 122 */     PortalGun.proxy.tickHandlerServer.setGrabbed((md)player, null);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onPlayerChangedDimension(qx player) {
/* 128 */     lq grabbed = PortalGun.proxy.tickHandlerServer.getGrabbed((md)player);
/* 129 */     if (grabbed != null) {
/*     */       
/*     */       try {
/*     */         
/* 133 */         lq newGrabbed = grabbed.getClass().getConstructor(new Class[] { xv.class }).newInstance(new Object[] { player.p });
/*     */         
/* 135 */         double pX = player.t - 3.5D * Math.sin(Math.toRadians(player.z)) * Math.cos(Math.toRadians(player.A));
/* 136 */         double pY = player.u + player.e() - 3.5D * Math.sin(Math.toRadians(player.A));
/* 137 */         double pZ = player.v + 3.5D * Math.cos(Math.toRadians(player.z)) * Math.cos(Math.toRadians(player.A));
/*     */         
/* 139 */         grabbed.an = 0;
/*     */         
/* 141 */         grabbed.getEntityData().a("portalGunGrabber", player.k);
/* 142 */         grabbed.b(pX, pY, pZ, grabbed.z, grabbed.A);
/*     */         
/* 144 */         PortalGun.proxy.tickHandlerServer.watchingSpawnFor = (md)player;
/* 145 */         grabbed.b(player.ap);
/* 146 */         PortalGun.proxy.tickHandlerServer.watchingSpawnFor = null;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*     */       }
/* 157 */       catch (Exception e) {
/*     */         
/* 159 */         PortalGun.proxy.tickHandlerServer.setGrabbed((md)player, null);
/* 160 */         if (player.bT() != null && player.bT().b() instanceof portalgun.common.item.ItemPortalGun)
/*     */         {
/* 162 */           player.p.a((lq)player, "pg.object_use_stop_", 0.3F, 1.0F);
/*     */         }
/*     */       } 
/*     */     }
/*     */     
/* 167 */     PortalGun.updateOverlay(null, player.bQ);
/*     */   }
/*     */   
/*     */   public void onPlayerRespawn(qx player) {}
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/ConnectionHandler.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */