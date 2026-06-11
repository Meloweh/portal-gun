/*    */ package portalgun.client.core;
/*    */ 
/*    */ import ce;
/*    */ import cpw.mods.fml.common.network.IPacketHandler;
/*    */ import cpw.mods.fml.common.network.Player;
/*    */ import dj;
/*    */ import java.io.ByteArrayInputStream;
/*    */ import java.io.DataInputStream;
/*    */ import java.io.IOException;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import portalgun.common.PortalGun;
/*    */ import portalgun.common.core.Settings;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class PacketHandlerClient
/*    */   implements IPacketHandler
/*    */ {
/*    */   public void onPacketData(ce manager, dj packet, Player player) {
/* 22 */     Minecraft mc = Minecraft.x();
/* 23 */     DataInputStream stream = new DataInputStream(new ByteArrayInputStream(packet.c));
/*    */     
/*    */     try {
/* 26 */       int i, amount, j, id = stream.readByte();
/* 27 */       switch (id) {
/*    */ 
/*    */ 
/*    */         
/*    */         case 0:
/* 32 */           for (i = 0; i < Settings.settingsMap.length; i++)
/*    */           {
/* 34 */             Settings.setInt(Settings.settingsMap[i], stream.readInt());
/*    */           }
/* 36 */           Settings.setBlockIdsToMap(Settings.grabBlockIds, stream.readUTF(), true);
/* 37 */           Settings.setBlockIdsToMap(Settings.portalBlockIds, stream.readUTF(), true);
/*    */           
/* 39 */           Settings.setTurretExceptions(stream.readUTF());
/*    */           
/* 41 */           Settings.setInt("portalGunFuel", stream.readInt());
/*    */           
/* 43 */           PortalGun.console("Received world props from server.");
/*    */           break;
/*    */ 
/*    */ 
/*    */         
/*    */         case 1:
/* 49 */           amount = stream.readInt();
/*    */           
/* 51 */           for (j = 0; j < amount; j++)
/*    */           {
/* 53 */             PortalGun.cHex.put(stream.readUTF(), Integer.valueOf(stream.readInt()));
/*    */           }
/*    */           break;
/*    */ 
/*    */ 
/*    */         
/*    */         case 2:
/* 60 */           amount = stream.readInt();
/*    */           
/* 62 */           for (j = 0; j < amount; j++) {
/*    */             
/* 64 */             int living = stream.readInt();
/* 65 */             int ent = stream.readInt();
/* 66 */             if (ent == -1) {
/*    */               
/* 68 */               PortalGun.proxy.tickHandlerClient.grabMap.remove(Integer.valueOf(living));
/*    */             }
/*    */             else {
/*    */               
/* 72 */               PortalGun.proxy.tickHandlerClient.grabMap.put(Integer.valueOf(living), Integer.valueOf(ent));
/*    */             } 
/*    */           } 
/*    */           break;
/*    */ 
/*    */ 
/*    */         
/*    */         case 3:
/* 80 */           amount = stream.readInt();
/*    */           
/* 82 */           for (j = 0; j < amount; j++)
/*    */           {
/* 84 */             PortalGun.proxy.tickHandlerClient.overlayMap.put(stream.readUTF(), Boolean.valueOf(stream.readBoolean()));
/*    */           }
/*    */           break;
/*    */       } 
/*    */ 
/*    */ 
/*    */     
/* 91 */     } catch (IOException e) {}
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/core/PacketHandlerClient.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */