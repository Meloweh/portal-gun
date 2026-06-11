/*     */ package portalgun.common.core;
/*     */ 
/*     */ import bq;
/*     */ import ce;
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.network.IPacketHandler;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import cpw.mods.fml.common.network.Player;
/*     */ import dj;
/*     */ import eg;
/*     */ import iq;
/*     */ import java.io.ByteArrayInputStream;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataInputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import lq;
/*     */ import md;
/*     */ import portalgun.common.PortalGun;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PacketHandlerServer
/*     */   implements IPacketHandler
/*     */ {
/*     */   public void onPacketData(ce manager, dj packet, Player plyr) {
/*  34 */     iq player = (iq)plyr;
/*  35 */     DataInputStream stream = new DataInputStream(new ByteArrayInputStream(packet.c)); try {
/*     */       int idPortal, idMulti;
/*     */       boolean kick1, kick2, kick3;
/*  38 */       int BcHex1, BcHex2, PcHex1, PcHex2, disabled[], list[], i, id = stream.readByte();
/*  39 */       switch (id) {
/*     */ 
/*     */ 
/*     */         
/*     */         case 0:
/*  44 */           idPortal = stream.readInt();
/*  45 */           idMulti = stream.readInt();
/*  46 */           kick1 = (PortalGun.getSettings("itemIdIndex") != stream.readInt());
/*  47 */           kick2 = (PortalGun.getSettings("recordIdIndex") != stream.readInt() && PortalGun.isModPartEnabled(PortalGun.EnumModPart.STORAGECUBES));
/*  48 */           kick3 = false;
/*     */           
/*  50 */           BcHex1 = stream.readInt();
/*  51 */           BcHex2 = stream.readInt();
/*  52 */           PcHex1 = stream.readInt();
/*  53 */           PcHex2 = stream.readInt();
/*     */           
/*  55 */           disabled = Settings.getSettingsInt("modPartsDisabled");
/*  56 */           list = new int[stream.readByte()];
/*  57 */           for (i = 0; i < list.length; i++)
/*     */           {
/*  59 */             list[i] = stream.readByte();
/*     */           }
/*  61 */           for (i = 0; i < list.length; i++) {
/*     */             
/*  63 */             if (list[i] != -1 && PortalGun.isModPartEnabled(PortalGun.getModPartEnum(list[i]))) {
/*     */               
/*  65 */               kick3 = true;
/*     */               break;
/*     */             } 
/*     */           } 
/*  69 */           if (!kick3);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */           
/*  79 */           PortalGun.console("Recieved client info from " + player.bQ);
/*     */           
/*  81 */           if (kick1 || kick2 || kick3) {
/*     */             
/*  83 */             player.a.c("Portal Gun: " + (kick1 ? ("Item IDs does not match server! Server ID is " + PortalGun.getSettings("itemIdIndex")) : (kick2 ? ("Record IDs does not match server! Server ID is " + PortalGun.getSettings("recordIdIndex")) : "Block IDs does not match server! Ask the server admin for their block IDs")));
/*     */ 
/*     */             
/*     */             break;
/*     */           } 
/*     */           
/*  89 */           PortalGun.cHex.put(player.bQ + "_A1", Integer.valueOf(BcHex1));
/*  90 */           PortalGun.cHex.put(player.bQ + "_A2", Integer.valueOf(BcHex2));
/*  91 */           PortalGun.cHex.put(player.bQ + "_B1", Integer.valueOf(PcHex1));
/*  92 */           PortalGun.cHex.put(player.bQ + "_B2", Integer.valueOf(PcHex2));
/*     */           
/*  94 */           PacketDispatcher.sendPacketToPlayer((eg)Settings.getWorldPropsAsPacket(), (Player)player);
/*     */           
/*  96 */           updatePlayerCHexes(player);
/*  97 */           updateGrabbed(player);
/*  98 */           PortalGun.updateOverlay(null, player.bQ);
/*     */           
/* 100 */           if (PortalGun.proxy.tickHandlerServer.data != null && PortalGun.proxy.tickHandlerServer.potatosProgression.get(player.bQ) == null) {
/*     */             
/* 102 */             bq tag = PortalGun.proxy.tickHandlerServer.data;
/* 103 */             PortalGun.proxy.tickHandlerServer.potatosProgression.put(player.bQ, new int[] { tag.e(player.bQ + "_SP"), 0 });
/* 104 */             PortalGun.proxy.tickHandlerServer.hasFallen.put(player.bQ, Boolean.valueOf(tag.n(player.bQ + "_Fallen")));
/*     */           } 
/*     */           break;
/*     */       } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 112 */     } catch (IOException e) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void updatePlayerCHexes(iq player) {
/* 120 */     List<iq> players = (FMLCommonHandler.instance().getMinecraftServerInstance().ad()).b;
/*     */     
/*     */     try {
/* 123 */       ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 124 */       DataOutputStream stream = new DataOutputStream(bytes);
/*     */       
/* 126 */       stream.writeByte(1);
/* 127 */       stream.writeInt(1);
/*     */       
/* 129 */       stream.writeUTF(player.bQ + "_A1");
/* 130 */       stream.writeInt(PortalGun.getCHex(player.bQ + "_A1"));
/* 131 */       stream.writeUTF(player.bQ + "_A2");
/* 132 */       stream.writeInt(PortalGun.getCHex(player.bQ + "_A2"));
/* 133 */       stream.writeUTF(player.bQ + "_B1");
/* 134 */       stream.writeInt(PortalGun.getCHex(player.bQ + "_B1"));
/* 135 */       stream.writeUTF(player.bQ + "_B2");
/* 136 */       stream.writeInt(PortalGun.getCHex(player.bQ + "_B2"));
/*     */       
/* 138 */       for (int i = 0; i < players.size(); i++) {
/*     */         
/* 140 */         if (players.get(i) != player)
/*     */         {
/*     */ 
/*     */           
/* 144 */           PacketDispatcher.sendPacketToPlayer((eg)new dj("PortalGun", bytes.toByteArray()), (Player)players.get(i));
/*     */         }
/*     */       } 
/* 147 */     } catch (IOException e) {}
/*     */ 
/*     */     
/*     */     try {
/* 151 */       ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 152 */       DataOutputStream stream = new DataOutputStream(bytes);
/*     */       
/* 154 */       stream.writeByte(1);
/* 155 */       stream.writeInt(PortalGun.cHex.entrySet().size());
/*     */       
/* 157 */       for (Map.Entry e : PortalGun.cHex.entrySet()) {
/*     */         
/* 159 */         stream.writeUTF((String)e.getKey());
/* 160 */         stream.writeInt(((Integer)e.getValue()).intValue());
/*     */       } 
/*     */       
/* 163 */       PacketDispatcher.sendPacketToPlayer((eg)new dj("PortalGun", bytes.toByteArray()), (Player)player);
/*     */     }
/* 165 */     catch (IOException e) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void updateGrabbed(iq player) {
/*     */     try {
/* 173 */       ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 174 */       DataOutputStream stream = new DataOutputStream(bytes);
/*     */       
/* 176 */       stream.writeByte(2);
/* 177 */       stream.writeInt(PortalGun.proxy.tickHandlerServer.grabMap.entrySet().size());
/*     */       
/* 179 */       for (Map.Entry e : PortalGun.proxy.tickHandlerServer.grabMap.entrySet()) {
/*     */         
/* 181 */         stream.writeInt(((md)e.getKey()).k);
/* 182 */         stream.writeInt(((lq)e.getValue()).k);
/*     */       } 
/*     */       
/* 185 */       PacketDispatcher.sendPacketToPlayer((eg)new dj("PortalGun", bytes.toByteArray()), (Player)player);
/*     */     }
/* 187 */     catch (IOException e) {}
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/PacketHandlerServer.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */