/*     */ package portalgun.common;
/*     */ import ajp;
/*     */ import amj;
/*     */ import anq;
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.IPlayerTracker;
/*     */ import cpw.mods.fml.common.Mod;
/*     */ import cpw.mods.fml.common.Mod.IMCCallback;
/*     */ import cpw.mods.fml.common.Mod.Init;
/*     */ import cpw.mods.fml.common.Mod.Instance;
/*     */ import cpw.mods.fml.common.Mod.PostInit;
/*     */ import cpw.mods.fml.common.Mod.PreInit;
/*     */ import cpw.mods.fml.common.Mod.ServerStarted;
/*     */ import cpw.mods.fml.common.Mod.ServerStarting;
/*     */ import cpw.mods.fml.common.ObfuscationReflectionHelper;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.SidedProxy;
/*     */ import cpw.mods.fml.common.event.FMLInitializationEvent;
/*     */ import cpw.mods.fml.common.event.FMLInterModComms;
/*     */ import cpw.mods.fml.common.event.FMLPostInitializationEvent;
/*     */ import cpw.mods.fml.common.event.FMLPreInitializationEvent;
/*     */ import cpw.mods.fml.common.event.FMLServerStartedEvent;
/*     */ import cpw.mods.fml.common.event.FMLServerStartingEvent;
/*     */ import cpw.mods.fml.common.event.FMLServerStoppingEvent;
/*     */ import cpw.mods.fml.common.network.FMLNetworkHandler;
/*     */ import cpw.mods.fml.common.network.NetworkMod;
/*     */ import cpw.mods.fml.common.network.NetworkMod.SidedPacketHandler;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import cpw.mods.fml.common.network.Player;
/*     */ import cpw.mods.fml.common.registry.GameRegistry;
/*     */ import dj;
/*     */ import eg;
/*     */ import iq;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.logging.Level;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraftforge.common.DimensionManager;
/*     */ import net.minecraftforge.common.ForgeChunkManager;
/*     */ import net.minecraftforge.common.MinecraftForge;
/*     */ import portalgun.client.core.PacketHandlerClient;
/*     */ import portalgun.common.behavior.BehaviorDispensePortalGun;
/*     */ import portalgun.common.core.ChunkLoadHandler;
/*     */ import portalgun.common.core.CommonProxy;
/*     */ import portalgun.common.core.ConnectionHandler;
/*     */ import portalgun.common.core.EventHandler;
/*     */ import portalgun.common.core.LoggerHelper;
/*     */ import portalgun.common.core.MapPacketHandler;
/*     */ import portalgun.common.core.PacketHandlerServer;
/*     */ import portalgun.common.core.Settings;
/*     */ import portalgun.common.entity.EntityPortalBall;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import qx;
/*     */ import th;
/*     */ import uk;
/*     */ import um;
/*     */ import wh;
/*     */ import wl;
/*     */ import xv;
/*     */ 
/*     */ @Mod(modid = "PortalGun", name = "PortalGun", version = "1.4.5.2", dependencies = "required-after:Forge@[6.0.1.339,)")
/*     */ @NetworkMod(clientSideRequired = true, serverSideRequired = false, connectionHandler = ConnectionHandler.class, tinyPacketHandler = MapPacketHandler.class, clientPacketHandlerSpec = @SidedPacketHandler(channels = {"PortalGun"}, packetHandler = PacketHandlerClient.class), serverPacketHandlerSpec = @SidedPacketHandler(channels = {"PortalGun"}, packetHandler = PacketHandlerServer.class))
/*     */ public class PortalGun {
/*  70 */   public static final String version = "1.4.5v" + Integer.toString(2);
/*     */   
/*     */   public static final String mcVersion = "1.4.5";
/*     */   
/*     */   public static final int build = 2;
/*     */   
/*     */   public static th creativeTabPortalGun;
/*     */   
/*     */   public static amj blockDummy;
/*     */   
/*     */   public static amj blockPortal;
/*     */   
/*     */   public static amj blockMulti;
/*     */   
/*     */   public static uk itemDummy;
/*     */   
/*     */   public static uk itemBacon;
/*     */   public static uk itemPGBlue;
/*     */   public static uk itemPGOrange;
/*     */   public static uk itemPortalSpawner;
/*     */   public static uk itemPotato;
/*     */   public static uk itemDust;
/*     */   public static uk itemMiniBlackHole;
/*     */   public static uk itemPedestal;
/*     */   public static uk itemLFB;
/*     */   public static uk itemLFBs;
/*     */   public static uk itemAFP;
/*     */   public static uk itemMulti;
/*     */   public static uk itemTurret;
/*     */   public static uk itemRecordStillAlive;
/*     */   public static uk itemRecordRadioLoop;
/*     */   public static uk itemRecordWantYouGone;
/* 102 */   public static HashMap cHex = new HashMap<Object, Object>();
/*     */   
/* 104 */   public static HashMap modPartMap = new HashMap<Object, Object>();
/*     */   
/* 106 */   public static int renderMultiBlock = 0;
/*     */   
/*     */   @Instance("PortalGun")
/*     */   public static PortalGun instance;
/*     */   
/*     */   @SidedProxy(clientSide = "portalgun.client.core.ClientProxy", serverSide = "portalgun.common.core.CommonProxy")
/*     */   public static CommonProxy proxy;
/*     */ 
/*     */   
/*     */   @PreInit
/*     */   public void preLoad(FMLPreInitializationEvent event) {
/* 117 */     LoggerHelper.init();
/*     */     
/* 119 */     mapModPartEnums();
/*     */     
/* 121 */     proxy.setupAndLoadProperties(event.getModConfigurationDirectory());
/*     */   }
/*     */ 
/*     */   
/*     */   @Init
/*     */   public void load(FMLInitializationEvent event) {
/* 127 */     proxy.initModParts();
/* 128 */     proxy.initTickHandlers();
/*     */     
/* 130 */     MinecraftForge.EVENT_BUS.register(new EventHandler());
/* 131 */     GameRegistry.registerPlayerTracker((IPlayerTracker)new ConnectionHandler());
/* 132 */     ForgeChunkManager.setForcedChunkLoadingCallback(this, (ForgeChunkManager.LoadingCallback)new ChunkLoadHandler());
/*     */     
/* 134 */     proxy.initRenderersAndTextures();
/* 135 */     proxy.initSounds();
/*     */     
/* 137 */     FMLInterModComms.sendMessage("GraviGun", "PortalGun", "");
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @PostInit
/*     */   public void postLoad(FMLPostInitializationEvent event) {}
/*     */ 
/*     */   
/*     */   @ServerStarting
/*     */   public void serverStarting(FMLServerStartingEvent event) {
/* 148 */     proxy.initCommands(event.getServer());
/* 149 */     ajp.a.a(itemPGBlue, new BehaviorDispensePortalGun(event.getServer()));
/* 150 */     ajp.a.a(itemPGOrange, new BehaviorDispensePortalGun(event.getServer()));
/*     */   }
/*     */ 
/*     */   
/*     */   @ServerStarted
/*     */   public void serverStarted(FMLServerStartedEvent event) {
/* 156 */     Settings.loadProperties(proxy instanceof portalgun.client.core.ClientProxy, true, DimensionManager.getWorld(0).getChunkSaveLocation());
/*     */   }
/*     */ 
/*     */   
/*     */   @ServerStopping
/*     */   public void serverStopping(FMLServerStoppingEvent event) {
/* 162 */     proxy.tickHandlerServer.saveData(DimensionManager.getWorld(0));
/*     */     
/* 164 */     proxy.tickHandlerServer.grabMap.clear();
/* 165 */     proxy.tickHandlerServer.portals.clear();
/* 166 */     proxy.tickHandlerServer.potatosProgression.clear();
/* 167 */     proxy.tickHandlerServer.lastSeenEntity.clear();
/* 168 */     proxy.tickHandlerServer.hasFallen.clear();
/*     */     
/* 170 */     proxy.tickHandlerServer.data = null;
/*     */     
/* 172 */     ChunkLoadHandler.entTickets.clear();
/* 173 */     ChunkLoadHandler.portalTickets.clear();
/*     */   }
/*     */ 
/*     */   
/*     */   @IMCCallback
/*     */   public void processIMCRequests(FMLInterModComms.IMCEvent event) {
/* 179 */     for (FMLInterModComms.IMCMessage m : event.getMessages()) {
/*     */       
/* 181 */       if (m.key.equalsIgnoreCase("addBlockIDToGrabList".toLowerCase())) {
/*     */         
/* 183 */         console("Received mod blacklist request from: " + m.sender);
/* 184 */         Settings.setBlockIdsToMap(Settings.modBlockIds, m.value, false); continue;
/*     */       } 
/* 186 */       if (m.key.equalsIgnoreCase("addEntityToTurretException".toLowerCase())) {
/*     */ 
/*     */         
/*     */         try {
/* 190 */           Class<?> clz = Class.forName(m.value);
/* 191 */           addEntityToTurretException(clz);
/* 192 */           console("Adding class " + m.value + " to turret exceptions by mod " + m.sender + ".");
/*     */         }
/* 194 */         catch (Exception e) {
/*     */           
/* 196 */           console("Failed to add class " + m.value + " to turret exceptions by mod " + m.sender + ".", true);
/*     */         }  continue;
/*     */       } 
/* 199 */       if (m.key.equalsIgnoreCase("BaconMod".toLowerCase())) {
/*     */         
/* 201 */         String[] split = m.value.split(", *");
/* 202 */         if (split.length != 2) {
/*     */           
/* 204 */           console("Received invalid bacon replacement from " + m.sender, true);
/*     */           
/*     */           continue;
/*     */         } 
/* 208 */         uk item = null;
/*     */         
/*     */         try {
/* 211 */           Class<?> clz = Class.forName(split[0]);
/* 212 */           Object obj = null;
/* 213 */           obj = ObfuscationReflectionHelper.getPrivateValue(clz, null, new String[] { split[1] });
/* 214 */           if (obj instanceof um) {
/*     */             
/* 216 */             item = ((um)obj).b();
/*     */           }
/* 218 */           else if (obj instanceof uk) {
/*     */             
/* 220 */             item = (uk)obj;
/*     */           } 
/* 222 */           if (item != null)
/*     */           {
/* 224 */             itemBacon = item;
/* 225 */             StringBuilder sb = new StringBuilder();
/* 226 */             sb.append("Overriding Bacon Gun's recipe with ").append(item).append(" by mod " + m.sender);
/* 227 */             console(sb.toString());
/*     */             
/* 229 */             List<wl> recipes = wh.a().b();
/* 230 */             for (int i = recipes.size() - 1; i >= 0; i--) {
/*     */               
/* 232 */               if (recipes.get(i) instanceof wl) {
/*     */                 
/* 234 */                 wl recipe = recipes.get(i);
/* 235 */                 if (recipe.b().a(new um(itemPGBlue, 1, 3)) || recipe.b().a(new um(itemPGOrange, 1, 3))) {
/*     */                   
/* 237 */                   List<um> ingredients = recipe.b;
/* 238 */                   if (ingredients.size() == 2)
/*     */                   {
/* 240 */                     for (int j = 0; j < ingredients.size(); j++) {
/*     */                       
/* 242 */                       um is = ingredients.get(j);
/* 243 */                       if (is.a(new um(uk.aq))) {
/*     */                         
/* 245 */                         recipes.remove(i);
/*     */                         
/*     */                         break;
/*     */                       } 
/*     */                     } 
/*     */                   }
/*     */                 } 
/*     */               } 
/*     */             } 
/* 254 */             GameRegistry.addShapelessRecipe(new um(itemPGBlue, 1, 3), new Object[] { new um(itemPGBlue, 1, 0), itemBacon });
/*     */ 
/*     */             
/* 257 */             GameRegistry.addShapelessRecipe(new um(itemPGOrange, 1, 3), new Object[] { new um(itemPGOrange, 1, 0), itemBacon });
/*     */           }
/*     */         
/*     */         }
/* 261 */         catch (Exception e) {
/*     */           
/* 263 */           console("Received invalid bacon replacement from " + m.sender, true);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void addBlockIDToGrabList(int i, int[] i1) {
/* 272 */     if (i1 == null) {
/*     */       
/* 274 */       Settings.modBlockIds.remove(Integer.valueOf(i));
/* 275 */       console("Removed Block ID " + i + " from grabbing blacklist.");
/*     */     }
/*     */     else {
/*     */       
/* 279 */       Settings.modBlockIds.put(Integer.valueOf(i), i1);
/* 280 */       console("Added Block ID " + i + " to grabbing blacklist. " + ((i1.length != 0 && i1[0] == -1) ? "Not metadata specific." : ("Metadata specific: " + Settings.intArrayToString(i1))));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void addEntityToTurretException(Class<?> cls) {
/* 286 */     if (md.class.isAssignableFrom(cls))
/*     */     {
/* 288 */       if (!Settings.turretExceptions.contains(cls))
/*     */       {
/* 290 */         Settings.turretExceptions.add(cls);
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static void spawnPortalAt(xv world, int i, int j, int k, anq portalPair) {
/* 297 */     if (world == null || portalPair == null || !(portalPair instanceof TileEntityPortalMod)) {
/*     */       return;
/*     */     }
/*     */     
/* 301 */     TileEntityPortalMod tep = (TileEntityPortalMod)portalPair;
/* 302 */     EntityPortalBall ball = new EntityPortalBall(world, null, (tep.colour == 1) ? 2 : 1, tep.owner);
/* 303 */     ball.b(i + 0.5D, j + 0.5D, k + 0.5D, 0.0F, 90.0F);
/* 304 */     ball.w = ball.y = 0.0D;
/* 305 */     ball.x = 2.0D;
/* 306 */     ball.L = false;
/* 307 */     ball.j_();
/* 308 */     if (world.a(i, j, k) != blockPortal.cm) {
/*     */       
/* 310 */       ball.b(i + 0.5D, j + 0.5D, k + 0.5D, 90.0F, 90.0F);
/* 311 */       ball.w = ball.y = 0.0D;
/* 312 */       ball.x = 2.0D;
/* 313 */       ball.L = false;
/* 314 */       ball.j_();
/*     */     } 
/* 316 */     ball.x();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void addPortalToList(TileEntityPortalMod tep) {
/* 321 */     StringBuilder sb = (new StringBuilder()).append((tep.k == null) ? 0 : tep.k.v.h).append(":").append(tep.getOwnerType(true));
/*     */     
/* 323 */     if (tep.k == null || !tep.k.J) {
/*     */       
/* 325 */       TileEntityPortalMod tep1 = (TileEntityPortalMod)proxy.tickHandlerServer.portals.get(sb.toString());
/* 326 */       if (tep1 != null && tep1 != tep && tep1.k.q(tep1.l, tep1.m, tep1.n) == tep1)
/*     */       {
/* 328 */         tep1.removePortal();
/*     */       }
/* 330 */       if (proxy.tickHandlerServer.portals.get(sb.toString()) != tep.getBase())
/*     */       {
/* 332 */         proxy.tickHandlerServer.portals.put(sb.toString(), tep.getBase());
/* 333 */         updateOverlay(tep.getBase(), null);
/* 334 */         ChunkLoadHandler.addPortalAsChunkLoader(tep.getBase());
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 339 */       proxy.tickHandlerClient.portals.put(sb.toString(), tep.getBase());
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void removePortalFromList(TileEntityPortalMod tep) {
/* 345 */     if (tep.getBase() == null) {
/*     */       return;
/*     */     }
/*     */     
/* 349 */     StringBuilder sb = new StringBuilder();
/* 350 */     sb.append(tep.k.v.h).append(":").append(tep.getOwnerType(true));
/*     */     
/* 352 */     if (tep.k == null || !tep.k.J) {
/*     */       
/* 354 */       TileEntityPortalMod tep1 = tep.getLink();
/* 355 */       if (tep1 != null)
/*     */       {
/* 357 */         tep1 = tep1.getBase();
/*     */       }
/* 359 */       if (tep1 != null && tep1.getLink() == tep.getBase()) {
/*     */         
/* 361 */         tep1.tepLink = null;
/* 362 */         tep1.isLinkSpacePortal = false;
/* 363 */         tep1.k.i(tep1.l, tep1.m, tep1.n);
/* 364 */         if (tep1.tepPair != null) {
/*     */           
/* 366 */           tep1.tepPair.isLinkSpacePortal = false;
/* 367 */           tep1.k.i(tep1.tepPair.l, tep1.tepPair.m, tep1.tepPair.n);
/*     */         } 
/*     */       } 
/* 370 */       (tep.getBase()).tepLink = null;
/* 371 */       if (proxy.tickHandlerServer.portals.containsKey(sb.toString())) {
/*     */         
/* 373 */         proxy.tickHandlerServer.portals.remove(sb.toString());
/* 374 */         updateOverlay(tep.getBase(), null);
/*     */       } 
/* 376 */       ChunkLoadHandler.removePortalAsChunkLoader(tep.getBase());
/*     */     }
/*     */     else {
/*     */       
/* 380 */       proxy.tickHandlerClient.portals.remove(sb.toString());
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void updateOverlay(TileEntityPortalMod tep, String username) {
/* 386 */     if (tep != null) {
/*     */       
/* 388 */       StringBuilder sb = (new StringBuilder()).append(tep.k.v.h).append(":").append(tep.getOwnerType(true));
/*     */       
/*     */       try {
/* 391 */         ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 392 */         DataOutputStream stream = new DataOutputStream(bytes);
/*     */         
/* 394 */         stream.writeByte(3);
/* 395 */         stream.writeInt(1);
/*     */         
/* 397 */         stream.writeUTF(tep.getOwnerType(true));
/* 398 */         stream.writeBoolean((proxy.tickHandlerServer.portals.get(sb.toString()) != null));
/*     */         
/* 400 */         if (tep.owner.equalsIgnoreCase("def") || tep.owner.equalsIgnoreCase("coopA") || tep.owner.equalsIgnoreCase("coopB"))
/*     */         {
/* 402 */           PacketDispatcher.sendPacketToAllInDimension((eg)new dj("PortalGun", bytes.toByteArray()), tep.k.v.h);
/*     */         }
/*     */         else
/*     */         {
/* 406 */           iq player = FMLCommonHandler.instance().getMinecraftServerInstance().ad().f(tep.owner.substring(0, tep.owner.length() - 2));
/* 407 */           if (player != null)
/*     */           {
/* 409 */             PacketDispatcher.sendPacketToPlayer((eg)new dj("PortalGun", bytes.toByteArray()), (Player)player);
/*     */           }
/*     */         }
/*     */       
/* 413 */       } catch (IOException e) {}
/*     */     } 
/*     */     
/* 416 */     if (username != null && !username.equalsIgnoreCase("")) {
/*     */       
/* 418 */       iq player = FMLCommonHandler.instance().getMinecraftServerInstance().ad().f(username);
/* 419 */       if (player != null) {
/*     */         
/*     */         try {
/*     */           
/* 423 */           ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 424 */           DataOutputStream stream = new DataOutputStream(bytes);
/*     */           
/* 426 */           stream.writeByte(3);
/* 427 */           stream.writeInt(10);
/*     */           
/* 429 */           String[] names = { "def", "coopA", "coopB", username + "_A", username + "_B" };
/* 430 */           for (String s : names) {
/*     */             
/* 432 */             StringBuilder sb = (new StringBuilder()).append(player.ap).append(":").append(s);
/* 433 */             stream.writeUTF(s + "1");
/* 434 */             stream.writeBoolean((proxy.tickHandlerServer.portals.get(sb.toString() + "1") != null));
/* 435 */             stream.writeUTF(s + "2");
/* 436 */             stream.writeBoolean((proxy.tickHandlerServer.portals.get(sb.toString() + "2") != null));
/*     */           } 
/*     */           
/* 439 */           PacketDispatcher.sendPacketToPlayer((eg)new dj("PortalGun", bytes.toByteArray()), (Player)player);
/*     */         }
/* 441 */         catch (IOException e) {}
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean isEntityTurretException(md ent) {
/* 449 */     return Settings.isEntityTurretException(ent);
/*     */   }
/*     */ 
/*     */   
/*     */   public static int getNetId() {
/* 454 */     return FMLNetworkHandler.instance().findNetworkModHandler(instance).getNetworkId();
/*     */   }
/*     */ 
/*     */   
/*     */   public static int getBaseItemID() {
/* 459 */     return Settings.getSettings("itemIdIndex");
/*     */   }
/*     */ 
/*     */   
/*     */   public static int getBaseRecordID() {
/* 464 */     return Settings.getSettings("recordIdIndex");
/*     */   }
/*     */ 
/*     */   
/*     */   public static int getSettings(String s) {
/* 469 */     return Settings.getSettings(s);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static int getCHex(String s) {
/*     */     try {
/* 476 */       return Integer.parseInt(((Integer)cHex.get(s)).toString());
/*     */     }
/* 478 */     catch (NullPointerException e) {
/*     */       
/* 480 */       int clr = 0;
/* 481 */       if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER)
/*     */       {
/* 483 */         if (proxy.tickHandlerServer.data != null) {
/*     */           
/* 485 */           clr = proxy.tickHandlerServer.data.e("chex_" + s);
/* 486 */           if (clr != 0)
/*     */           {
/* 488 */             cHex.put(s, Integer.valueOf(clr));
/*     */           }
/*     */         } 
/*     */       }
/*     */       
/* 493 */       return clr;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static int[] getBlockMetaInMap(Map map, int i) {
/* 499 */     return Settings.getBlockMetaInMap(map, i);
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getOwnerName(um is) {
/* 504 */     int dmg = is.j();
/* 505 */     return (dmg == 0) ? "def" : ((dmg == 1) ? "coopA" : ((dmg == 2) ? "coopB" : ((dmg == 3) ? ((Minecraft.x()).j.b + "_A") : ((dmg == 4) ? ((Minecraft.x()).j.b + "_B") : "def"))));
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getOwnerName(qx player, int slot) {
/* 510 */     if (slot > 50)
/*     */     {
/* 512 */       return "def";
/*     */     }
/* 514 */     um is = player.bI.a[slot];
/* 515 */     if (is == null)
/*     */     {
/* 517 */       return "def";
/*     */     }
/* 519 */     int dmg = is.j();
/* 520 */     return (dmg == 0) ? "def" : ((dmg == 1) ? "coopA" : ((dmg == 2) ? "coopB" : ((dmg == 3) ? (player.bQ + "_A") : ((dmg == 4) ? (player.bQ + "_B") : "def"))));
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getOwnerName(md living, int slot) {
/* 525 */     if (living instanceof qx)
/*     */     {
/* 527 */       return getOwnerName((qx)living, slot);
/*     */     }
/* 529 */     um is = living.bD();
/* 530 */     if (is == null)
/*     */     {
/* 532 */       return "def";
/*     */     }
/* 534 */     int dmg = is.j();
/* 535 */     qx player = living.p.b((lq)living, 20.0D);
/* 536 */     return (dmg == 0) ? "def" : ((dmg == 1) ? "coopA" : ((dmg == 2) ? "coopB" : ((player != null) ? ((dmg == 3) ? (player.bQ + "_A") : (player.bQ + "_B")) : "def")));
/*     */   }
/*     */   
/*     */   public enum EnumModPart
/*     */   {
/* 541 */     PORTAL,
/* 542 */     LONGFALLBOOTS,
/* 543 */     STORAGECUBES,
/* 544 */     FIZZLER,
/* 545 */     TURRETS,
/* 546 */     FAITHPLATE,
/* 547 */     HEP,
/* 548 */     TDB,
/* 549 */     CHECKPOINT,
/* 550 */     DECORATIVE,
/* 551 */     NULL;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void mapModPartEnums() {
/* 556 */     EnumModPart[] parts = { EnumModPart.PORTAL, EnumModPart.LONGFALLBOOTS, EnumModPart.STORAGECUBES, EnumModPart.FIZZLER, EnumModPart.TURRETS, EnumModPart.FAITHPLATE, EnumModPart.HEP, EnumModPart.TDB, EnumModPart.CHECKPOINT, EnumModPart.DECORATIVE };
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
/*     */ 
/*     */     
/* 570 */     for (int i = 0; i < parts.length; i++)
/*     */     {
/* 572 */       modPartMap.put(Integer.valueOf(i), parts[i]);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static EnumModPart getModPartEnum(int i) {
/* 578 */     EnumModPart part = (EnumModPart)modPartMap.get(Integer.valueOf(i));
/* 579 */     if (part == null)
/*     */     {
/* 581 */       return EnumModPart.NULL;
/*     */     }
/* 583 */     return part;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isModPartEnabled(EnumModPart part) {
/* 588 */     for (Map.Entry e : modPartMap.entrySet()) {
/*     */       
/* 590 */       if (e.getValue() == part)
/*     */       {
/* 592 */         return Settings.isModPartEnabled(((Integer)e.getKey()).intValue());
/*     */       }
/*     */     } 
/* 595 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isGrabbed(lq ent) {
/* 600 */     if (ent.p.J)
/*     */     {
/* 602 */       return proxy.tickHandlerClient.grabMap.containsValue(Integer.valueOf(ent.k));
/*     */     }
/* 604 */     return proxy.tickHandlerServer.grabMap.containsValue(ent);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void console(String s, boolean warning) {
/* 609 */     StringBuilder sb = new StringBuilder();
/* 610 */     LoggerHelper.log(warning ? Level.WARNING : Level.INFO, sb.append("[").append(version).append("] ").append(s).toString());
/*     */   }
/*     */ 
/*     */   
/*     */   public static void console(String s) {
/* 615 */     console(s, false);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void console(int i) {
/* 620 */     console((new Integer(i)).toString());
/*     */   }
/*     */ 
/*     */   
/*     */   public static void console(boolean b) {
/* 625 */     console((new Boolean(b)).toString());
/*     */   }
/*     */ 
/*     */   
/*     */   public static void console(float f) {
/* 630 */     console((new Float(f)).toString());
/*     */   }
/*     */ 
/*     */   
/*     */   public static void console(double d) {
/* 635 */     console((new Double(d)).toString());
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/PortalGun.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */