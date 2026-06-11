/*     */ package portalgun.client.core;
/*     */ import anq;
/*     */ import aue;
/*     */ import aze;
/*     */ import bbk;
/*     */ import bcv;
/*     */ import cpw.mods.fml.client.FMLClientHandler;
/*     */ import cpw.mods.fml.client.TextureFXManager;
/*     */ import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
/*     */ import cpw.mods.fml.client.registry.RenderingRegistry;
/*     */ import cpw.mods.fml.common.ITickHandler;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.registry.TickRegistry;
/*     */ import java.awt.image.BufferedImage;
/*     */ import java.io.IOException;
/*     */ import java.util.Calendar;
/*     */ import lq;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraftforge.client.IItemRenderer;
/*     */ import net.minecraftforge.client.MinecraftForgeClient;
/*     */ import portalgun.client.entity.EntityPortalModFX;
/*     */ import portalgun.client.render.RenderBlock;
/*     */ import portalgun.client.render.RenderHEP;
/*     */ import portalgun.client.render.RenderPortalBall;
/*     */ import portalgun.client.render.RenderTurret;
/*     */ import portalgun.client.render.TextureAnimation;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.core.CommonProxy;
/*     */ import portalgun.common.core.Settings;
/*     */ import portalgun.common.entity.EntityBullet;
/*     */ import portalgun.common.entity.EntityPortalBall;
/*     */ import qx;
/*     */ import xv;
/*     */ 
/*     */ public class ClientProxy extends CommonProxy {
/*     */   public void handleGUI(qx player, anq te, int num) {
/*  37 */     switch (num) {
/*     */ 
/*     */       
/*     */       case 0:
/*  41 */         FMLClientHandler.instance().displayGuiScreen(player, (aue)new GuiPortalSpawner((TileEntityPortalMod)te));
/*     */         break;
/*     */ 
/*     */       
/*     */       case 1:
/*  46 */         FMLClientHandler.instance().displayGuiScreen(player, (aue)new GuiAFP((TileEntityAFP)te));
/*     */         break;
/*     */     } 
/*     */   }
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
/*     */   public void initItemRenderer(int shiftedIndex) {
/*  61 */     if (shiftedIndex == PortalGun.itemPGBlue.cg || shiftedIndex == PortalGun.itemPGOrange.cg)
/*     */     {
/*  63 */       MinecraftForgeClient.registerItemRenderer(shiftedIndex, (IItemRenderer)new ItemRenderPortalGun());
/*     */     }
/*  65 */     if (shiftedIndex == PortalGun.itemMulti.cg)
/*     */     {
/*  67 */       MinecraftForgeClient.registerItemRenderer(shiftedIndex, (IItemRenderer)new ItemRenderMultiItem());
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void initRenderersAndTextures() {
/*  74 */     MinecraftForgeClient.preloadTexture("/portalgun/items.png");
/*  75 */     MinecraftForgeClient.preloadTexture("/portalgun/blocks.png");
/*     */     
/*  77 */     RenderingRegistry.registerEntityRenderingHandler(EntityBlock.class, (bbk)new RenderBlock());
/*  78 */     RenderingRegistry.registerEntityRenderingHandler(EntityPortalBall.class, (bbk)new RenderPortalBall());
/*  79 */     RenderingRegistry.registerEntityRenderingHandler(EntityCube.class, (bbk)new RenderCube());
/*  80 */     RenderingRegistry.registerEntityRenderingHandler(EntityRadio.class, (bbk)new RenderRadio());
/*  81 */     RenderingRegistry.registerEntityRenderingHandler(EntityBullet.class, (bbk)new RenderBullet());
/*  82 */     RenderingRegistry.registerEntityRenderingHandler(EntityTurret.class, (bbk)new RenderTurret());
/*  83 */     RenderingRegistry.registerEntityRenderingHandler(EntityHEP.class, (bbk)new RenderHEP());
/*  84 */     RenderingRegistry.registerEntityRenderingHandler(EntityPedestal.class, (bbk)new RenderPedestal());
/*     */ 
/*     */     
/*  87 */     PortalGun.renderMultiBlock = RenderingRegistry.getNextAvailableRenderId();
/*     */     
/*  89 */     RenderingRegistry.registerBlockHandler((ISimpleBlockRenderingHandler)new BlockRenderMulti());
/*     */ 
/*     */     
/*     */     try {
/*  93 */       TextureFXManager.instance().addAnimation((bcv)new TextureAnimation(5, 0, TextureFXManager.instance().loadImageFromTexturePack((Minecraft.x()).o, "/portalgun/tx_fizzler.png"), 1, "/portalgun/blocks.png"));
/*     */     }
/*  95 */     catch (IOException e) {
/*     */       
/*  97 */       e.printStackTrace();
/*     */       
/*     */       try {
/* 100 */         BufferedImage bufferedimage = ImageIO.read(Minecraft.x().getClass().getResource("/portalgun/tx_fizzler.png"));
/* 101 */         TextureFXManager.instance().addAnimation((bcv)new TextureAnimation(5, 0, bufferedimage, 1, "/portalgun/blocks.png"));
/*     */       }
/* 103 */       catch (Exception e1) {
/*     */         
/* 105 */         PortalGun.console("Failed to animate Fizzler sprite!");
/* 106 */         e1.printStackTrace();
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void initSounds() {
/* 114 */     if (PortalGun.getSettings("enableSounds") == 1) {
/*     */       
/*     */       try {
/*     */         
/* 118 */         (new ThreadDownloadResources(Minecraft.b(), Minecraft.x())).start();
/*     */       }
/* 120 */       catch (Exception e) {}
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void initTickHandlers() {
/* 130 */     this.tickHandlerServer = new TickHandlerServer();
/* 131 */     TickRegistry.registerTickHandler((ITickHandler)this.tickHandlerServer, Side.SERVER);
/*     */     
/* 133 */     this.tickHandlerClient = new TickHandlerClient();
/* 134 */     TickRegistry.registerTickHandler(this.tickHandlerClient, Side.CLIENT);
/*     */     
/* 136 */     Calendar calendar = Calendar.getInstance();
/* 137 */     calendar.setTimeInMillis(System.currentTimeMillis());
/*     */     
/* 139 */     if (calendar.get(2) + 1 == 12 && calendar.get(5) == 25)
/*     */     {
/* 141 */       this.tickHandlerClient.isChristmas = true;
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void registerTileEntity(Class cls, String id) {
/* 148 */     super.registerTileEntity(cls, id);
/* 149 */     if (id.equalsIgnoreCase("PortalTE_Portal"))
/*     */     {
/* 151 */       ClientRegistry.bindTileEntitySpecialRenderer(cls, (bdm)new TileRendererPortalMod());
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void spawnParticle(lq ent, int i, double xCoord, double yCoord, double zCoord, int blockID, int side, int meta) {
/* 158 */     switch (i) {
/*     */ 
/*     */ 
/*     */       
/*     */       case 0:
/* 163 */         (Minecraft.x()).i.a((aze)new EntityPortalModFX((xv)(Minecraft.x()).e, xCoord, yCoord, zCoord, (EntityPortalBall)ent));
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case 1:
/* 169 */         (Minecraft.x()).i.a((aze)new azr((xv)(Minecraft.x()).e, xCoord, yCoord, zCoord, 0.0D, 0.0D, 0.0D, amj.p[blockID], side, meta));
/*     */         break;
/*     */ 
/*     */       
/*     */       case 2:
/* 174 */         (Minecraft.x()).i.a((aze)new EntityPortalModFX((xv)(Minecraft.x()).e, xCoord, yCoord, zCoord, 16777215));
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void mapCHexes() {
/* 185 */     super.mapCHexes();
/*     */     
/* 187 */     PortalGun.cHex.put((Minecraft.x()).j.b + "_A1", Integer.valueOf(16373344));
/* 188 */     PortalGun.cHex.put((Minecraft.x()).j.b + "_A2", Integer.valueOf(8394260));
/* 189 */     PortalGun.cHex.put((Minecraft.x()).j.b + "_B1", Integer.valueOf(16373344));
/* 190 */     PortalGun.cHex.put((Minecraft.x()).j.b + "_B2", Integer.valueOf(8394260));
/*     */     
/* 192 */     Calendar calendar = Calendar.getInstance();
/* 193 */     calendar.setTimeInMillis(System.currentTimeMillis());
/*     */     
/* 195 */     if (calendar.get(2) + 1 != 12 || calendar.get(5) == 25);
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 200 */     if (Settings.getSettings("customBaconGunColour") == 1) {
/*     */       
/* 202 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_A1", Integer.valueOf(Settings.getSettings("colourBaconGun1")));
/* 203 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_A2", Integer.valueOf(Settings.getSettings("colourBaconGun2")));
/*     */     }
/*     */     else {
/*     */       
/* 207 */       String s3 = Integer.toString(Math.abs((Minecraft.x()).j.b.hashCode()));
/* 208 */       StringBuilder sb = new StringBuilder();
/* 209 */       sb.append("#").append(s3);
/* 210 */       s3 = sb.toString();
/* 211 */       if (sb.length() < 7) {
/*     */         
/* 213 */         for (int h = sb.length(); h < 7; h++)
/*     */         {
/* 215 */           sb.append("0");
/*     */         }
/* 217 */         s3 = sb.toString();
/*     */       }
/*     */       else {
/*     */         
/* 221 */         s3 = s3.substring(0, 7).trim();
/*     */       } 
/* 223 */       int c1 = 16777215 - Integer.decode(s3).intValue();
/* 224 */       String s4 = Integer.toHexString(c1);
/* 225 */       StringBuilder sb3 = new StringBuilder();
/* 226 */       if (s4.length() < 6)
/*     */       {
/* 228 */         for (int h = 0; h < 6 - s4.length(); h++)
/*     */         {
/* 230 */           sb3.append("0");
/*     */         }
/*     */       }
/* 233 */       sb3.append(s4);
/* 234 */       s4 = sb3.toString();
/* 235 */       String[] rgb = new String[3];
/* 236 */       rgb[0] = s4.substring(0, 2);
/* 237 */       rgb[1] = s4.substring(2, 4);
/* 238 */       rgb[2] = s4.substring(4, 6);
/*     */       
/* 240 */       StringBuilder sb1 = new StringBuilder();
/* 241 */       sb1.append("#");
/* 242 */       for (int h1 = 0; h1 < rgb.length; h1++) {
/*     */         
/* 244 */         StringBuilder sb2 = new StringBuilder();
/* 245 */         sb2.append("0x");
/* 246 */         sb2.append(rgb[h1]);
/* 247 */         int l2 = 255 - Integer.decode(sb2.toString()).intValue();
/* 248 */         sb1.append(Integer.toHexString(l2));
/*     */       } 
/* 250 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_A1", Integer.valueOf(c1));
/* 251 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_A2", Integer.decode(sb1.toString()));
/*     */     } 
/*     */     
/* 254 */     if (Settings.getSettings("customPotatoGunColour") == 1) {
/*     */       
/* 256 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_B1", Integer.valueOf(Settings.getSettings("colourPotatoGun1")));
/* 257 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_B2", Integer.valueOf(Settings.getSettings("colourPotatoGun2")));
/*     */     }
/* 259 */     else if (calendar.get(2) + 1 == 12 && calendar.get(5) == 25) {
/*     */       
/* 261 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_B1", Integer.valueOf(16711680));
/* 262 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_B2", Integer.valueOf(16777215));
/*     */     }
/*     */     else {
/*     */       
/* 266 */       String s3 = Integer.toString((Minecraft.x()).j.b.hashCode());
/* 267 */       for (int h = s3.length(); h < 7; h++)
/*     */       {
/* 269 */         s3 = "0" + s3;
/*     */       }
/* 271 */       s3 = s3.substring(s3.length() - 6);
/* 272 */       StringBuilder sb = new StringBuilder();
/* 273 */       sb.append("#").append(s3);
/* 274 */       s3 = sb.toString();
/* 275 */       if (sb.length() < 7) {
/*     */         
/* 277 */         for (int i = sb.length(); i < 7; i++)
/*     */         {
/* 279 */           sb.append("0");
/*     */         }
/* 281 */         s3 = sb.toString();
/*     */       }
/*     */       else {
/*     */         
/* 285 */         s3 = s3.substring(0, 7).trim();
/*     */       } 
/* 287 */       int c1 = 16777215 - Integer.decode(s3).intValue();
/* 288 */       String s4 = Integer.toHexString(c1);
/* 289 */       StringBuilder sb3 = new StringBuilder();
/* 290 */       if (s4.length() < 6)
/*     */       {
/* 292 */         for (int i = 0; i < 6 - s4.length(); i++)
/*     */         {
/* 294 */           sb3.append("0");
/*     */         }
/*     */       }
/* 297 */       sb3.append(s4);
/* 298 */       s4 = sb3.toString();
/* 299 */       String[] rgb = new String[3];
/* 300 */       rgb[0] = s4.substring(0, 2);
/* 301 */       rgb[1] = s4.substring(2, 4);
/* 302 */       rgb[2] = s4.substring(4, 6);
/*     */       
/* 304 */       StringBuilder sb1 = new StringBuilder();
/* 305 */       sb1.append("#");
/* 306 */       for (int h1 = 0; h1 < rgb.length; h1++) {
/*     */         
/* 308 */         StringBuilder sb2 = new StringBuilder();
/* 309 */         sb2.append("0x");
/* 310 */         sb2.append(rgb[h1]);
/* 311 */         int l2 = 255 - Integer.decode(sb2.toString()).intValue();
/* 312 */         sb1.append(Integer.toHexString(l2));
/*     */       } 
/* 314 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_B1", Integer.valueOf(c1));
/* 315 */       PortalGun.cHex.put((Minecraft.x()).j.b + "_B2", Integer.decode(sb1.toString()));
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/core/ClientProxy.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */