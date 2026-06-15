/*     */ package portalgun.common.core;
/*     */ import anq;
/*     */ import axz;
/*     */ import ayk;
/*     */ import azv;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.network.ITinyPacketHandler;
/*     */ import da;
/*     */ import eh;
/*     */ import iq;
/*     */ import iv;
/*     */ import java.io.ByteArrayInputStream;
/*     */ import java.io.DataInputStream;
/*     */ import java.io.IOException;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityAFP;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import qx;
/*     */ import rb;
/*     */ import um;
/*     */ 
/*     */ public class MapPacketHandler implements ITinyPacketHandler {
/*     */   public void handle(eh handler, da mapData) {
/*  27 */     int id = mapData.b;
/*  28 */     if (handler instanceof iv) {
/*     */       
/*  30 */       handleServerPacket((iv)handler, mapData.b, mapData.c, (iq)handler.getPlayer());
/*     */     }
/*     */     else {
/*     */       
/*  34 */       handleClientPacket((axz)handler, mapData.b, mapData.c);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void handleServerPacket(iv handler, short id, byte[] data, iq player) {
/*  41 */     DataInputStream stream = new DataInputStream(new ByteArrayInputStream(data)); try {
/*     */       um is; int x; DataInputStream dataStream; int key; int y; lq grabbed; int z; boolean currentItemIsPortalGun; double d; double d1; double d2; float f; float f1; double motionX; double motionY; double motionZ;
/*     */       anq te;
/*  44 */       switch (id) {
/*     */ 
/*     */         
/*     */         case 0:
/*  48 */           is = player.bT();
/*  49 */           key = stream.readByte();
/*     */           
/*  51 */           if (key <= 2) {
/*     */             
/*  53 */             if (!EntityHelper.shootPortal((md)player, is, key));
/*     */ 
/*     */             
/*     */             break;
/*     */           } 
/*     */ 
/*     */           
/*  60 */           switch (key) {
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */             
/*     */             case 4:
/*  68 */               if (PortalGun.getSettings("canResetPortals") == 1)
/*     */               {
/*  70 */                 if (is.b() instanceof portalgun.common.item.ItemPortalGun) {
/*     */                   
/*  72 */                   StringBuilder sb = (new StringBuilder()).append(player.ap).append(":").append(PortalGun.getOwnerName((qx)player, player.bI.c));
/*  73 */                   int num = stream.readByte();
/*  74 */                   if (num == 1 || num == 0) {
/*     */                     
/*  76 */                     TileEntityPortalMod tep = (TileEntityPortalMod)PortalGun.proxy.tickHandlerServer.portals.get(sb.toString() + "1");
/*  77 */                     if (tep != null)
/*     */                     {
/*  79 */                       tep.removePortal();
/*     */                     }
/*     */                   } 
/*  82 */                   if (num == 2 || num == 0) {
/*     */                     
/*  84 */                     TileEntityPortalMod tep = (TileEntityPortalMod)PortalGun.proxy.tickHandlerServer.portals.get(sb.toString() + "2");
/*  85 */                     if (tep != null)
/*     */                     {
/*  87 */                       tep.removePortal();
/*     */                     }
/*     */                   } 
/*     */                 } 
/*     */               }
/*     */               break;
/*     */ 
/*     */ 
/*     */             
/*     */             case 5:
/*  97 */               grabbed = PortalGun.proxy.tickHandlerServer.getGrabbed((md)player);
/*  98 */               if (grabbed != null) {
/*     */                 
/* 100 */                 if (grabbed instanceof rb) {
/*     */                   
/* 102 */                   rb fireball = (rb)grabbed;
/* 103 */                   fireball.b = fireball.w / 8.0D;
/* 104 */                   fireball.c = fireball.x / 8.0D - 0.03D;
/* 105 */                   fireball.d = fireball.y / 8.0D;
/*     */                 } 
/* 107 */                 PortalGun.proxy.tickHandlerServer.setGrabbed((md)player, null);
/* 108 */                 if (player.bT() != null && player.bT().b() instanceof portalgun.common.item.ItemPortalGun)
/*     */                 {
/* 110 */                   player.p.a((lq)player, "pg.object_use_stop_", 0.3F, 1.0F);
/*     */                 }
/*     */                 
/*     */                 break;
/*     */               } 
/* 115 */               currentItemIsPortalGun = (player.bT() != null && player.bT().b() instanceof portalgun.common.item.ItemPortalGun);
/* 116 */               EntityHelper.tryGrab((md)player, currentItemIsPortalGun);
/*     */               break;
/*     */           } 
/*     */ 
/*     */ 
/*     */           
/*     */           break;
/*     */ 
/*     */ 
/*     */         
/*     */         case 1:
/* 127 */           x = stream.readInt();
/* 128 */           y = stream.readInt();
/* 129 */           z = stream.readInt();
/*     */           
/* 131 */           if (player.p.a(x, y, z) == PortalGun.blockPortal.cm) {
/*     */             
/* 133 */             anq anq = player.p.q(x, y, z);
/* 134 */             if (anq != null && anq instanceof TileEntityPortalMod) {
/*     */               
/* 136 */               TileEntityPortalMod spawner = (TileEntityPortalMod)anq;
/* 137 */               int buttonID = stream.readInt();
/* 138 */               if (buttonID % 2 == 1)
/*     */               {
/* 140 */                 if (spawner != null) {
/*     */                   
/* 142 */                   spawner.spColour = 1;
/* 143 */                   spawner.spOwner = (buttonID == 1) ? "def" : ((buttonID == 3) ? "coopA" : ((buttonID == 5) ? "coopB" : ((buttonID == 7) ? (player.bQ + "_A") : ((buttonID == 9) ? (player.bQ + "_B") : "def"))));
/* 144 */                   if (spawner.spPair != null) {
/*     */                     
/* 146 */                     spawner.spPair.spColour = 1;
/* 147 */                     spawner.spPair.spOwner = spawner.spOwner;
/*     */                   } 
/*     */                 } 
/*     */               }
/* 151 */               if (buttonID % 2 == 0)
/*     */               {
/* 153 */                 if (spawner != null) {
/*     */                   
/* 155 */                   spawner.spColour = 2;
/* 156 */                   spawner.spOwner = (buttonID == 2) ? "def" : ((buttonID == 4) ? "coopA" : ((buttonID == 6) ? "coopB" : ((buttonID == 8) ? (player.bQ + "_A") : ((buttonID == 10) ? (player.bQ + "_B") : "def"))));
/* 157 */                   if (spawner.spPair != null) {
/*     */                     
/* 159 */                     spawner.spPair.spColour = 2;
/* 160 */                     spawner.spPair.spOwner = spawner.spOwner;
/*     */                   } 
/*     */                 } 
/*     */               }
/* 164 */               spawner.spawnerPowered = stream.readBoolean();
/* 165 */               spawner.spPair.spawnerPowered = spawner.spawnerPowered;
/*     */               
/* 167 */               player.p.i(spawner.l, spawner.m, spawner.n);
/* 168 */               player.p.i(spawner.spPair.l, spawner.spPair.m, spawner.spPair.n);
/*     */             } 
/*     */           } 
/*     */           break;
/*     */ 
/*     */ 
/*     */         
/*     */         case 2:
/* 176 */           x = stream.readInt();
/* 177 */           y = stream.readInt();
/* 178 */           z = stream.readInt();
/*     */           
/* 180 */           d = stream.readDouble();
/* 181 */           d1 = stream.readDouble();
/* 182 */           d2 = stream.readDouble();
/*     */           
/* 184 */           f = stream.readFloat();
/* 185 */           f1 = stream.readFloat();
/*     */           
/* 187 */           motionX = stream.readDouble();
/* 188 */           motionY = stream.readDouble();
/* 189 */           motionZ = stream.readDouble();
/*     */           
/* 191 */           te = player.p.q(x, y, z);
/* 192 */           if (te != null && te instanceof TileEntityPortalMod) {
/*     */             
/* 194 */             TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 195 */             player.b(d, d1, d2, f, f1);
/* 196 */             player.w = motionX;
/* 197 */             player.x = motionY;
/* 198 */             player.y = motionZ;
/*     */             
/* 200 */             tep.portalEntity((lq)player);
/*     */           } 
/*     */           break;
/*     */ 
/*     */ 
/*     */         
/*     */         case 3:
/* 207 */           dataStream = new DataInputStream(new ByteArrayInputStream(data));
/*     */           
/*     */           try {
/* 210 */             int i = dataStream.readInt();
/* 211 */             int j = dataStream.readInt();
/* 212 */             int k = dataStream.readInt();
/*     */             
/* 214 */             if (player.p.f(i, j, k) && player.p.a(i, j, k) == PortalGun.blockMulti.cm) {
/*     */               
/* 216 */               anq anq = player.p.q(i, j, k);
/* 217 */               if (anq != null && anq instanceof TileEntityAFP) {
/*     */                 
/* 219 */                 TileEntityAFP afp = (TileEntityAFP)anq;
/* 220 */                 if (afp.pair != null)
/*     */                 {
/* 222 */                   afp.strHori = dataStream.readDouble();
/* 223 */                   afp.pair.strHori = afp.strHori;
/*     */                   
/* 225 */                   afp.strVert = dataStream.readDouble();
/* 226 */                   afp.pair.strVert = afp.strVert;
/*     */                   
/* 228 */                   afp.needsPower = dataStream.readBoolean();
/* 229 */                   afp.pair.needsPower = afp.needsPower;
/*     */                   
/* 231 */                   player.p.i(afp.l, afp.m, afp.n);
/* 232 */                   player.p.i(afp.pair.l, afp.pair.m, afp.pair.n);
/*     */                 }
/*     */               
/*     */               } 
/*     */             } 
/* 237 */           } catch (IOException e) {
/*     */             
/* 239 */             e.printStackTrace();
/*     */           } 
/*     */           break;
/*     */       } 
/*     */ 
/*     */ 
/*     */     
/* 246 */     } catch (IOException e) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void handleClientPacket(axz handler, short id, byte[] data) {
/* 257 */     DataInputStream stream = new DataInputStream(new ByteArrayInputStream(data)); try {
/*     */       lq ent; ayk ayk;
/*     */       lq ent1;
/* 260 */       switch (id) {
/*     */ 
/*     */         
/*     */         case 0:
/* 264 */           ent = (Minecraft.x()).e.a(stream.readInt());
/* 265 */           if (ent != null)
/*     */           {
/* 267 */             for (int i1 = 0; i1 < 11; i1++) {
/*     */               
/* 269 */               double d = ent.p.u.nextGaussian() * 0.02D;
/* 270 */               double d1 = ent.p.u.nextGaussian() * 0.02D;
/* 271 */               double d2 = ent.p.u.nextGaussian() * 0.02D;
/* 272 */               ent.p.a("heart", ent.t + (ent.p.u.nextFloat() * 2.0F) - 1.0D, ent.u + ent.p.u.nextFloat(), ent.v + (ent.p.u.nextFloat() * 2.0F) - 1.0D, d, d1, d2);
/*     */             } 
/*     */           }
/* 275 */           ent1 = (Minecraft.x()).e.a(stream.readInt());
/* 276 */           if (ent1 instanceof qx) {
/*     */             
/* 278 */             qx player = (qx)ent1;
/* 279 */             player.bH();
/*     */           } 
/*     */           break;
/*     */ 
/*     */ 
/*     */         
/*     */         case 1:
/* 286 */           ayk = (Minecraft.x()).g;
/* 287 */           if (PortalGun.getSettings("afpLocksKeys") == 1)
/*     */           {
/* 289 */             if (!((azv)ayk).cc.b) {
/*     */               
/* 291 */               PortalGun.proxy.tickHandlerClient.AFPed = true;
/* 292 */               if (((azv)ayk).b instanceof azu) {
/*     */                 
/* 294 */                 PortalGun.proxy.tickHandlerClient.playerInput = ((azv)ayk).b;
/* 295 */                 ((azv)ayk).b = new azt();
/*     */               } 
/*     */             } 
/*     */           }
/*     */           break;
/*     */       } 
/*     */ 
/*     */ 
/*     */     
/* 304 */     } catch (IOException e) {}
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/MapPacketHandler.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */