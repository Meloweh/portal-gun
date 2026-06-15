/*     */ package portalgun.common.core;
/*     */ import amj;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.registry.EntityRegistry;
/*     */ import cpw.mods.fml.common.registry.GameRegistry;
/*     */ import cpw.mods.fml.common.registry.LanguageRegistry;
/*     */ import java.io.File;
/*     */ import java.lang.reflect.Method;
/*     */ import java.util.Map;
/*     */ import lq;
/*     */ import net.minecraft.server.MinecraftServer;
/*     */ import net.minecraftforge.common.DungeonHooks;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.block.BlockPortalMod;
/*     */ import portalgun.common.creativetab.CreativeTabPortalGun;
/*     */ import portalgun.common.entity.EntityBlock;
/*     */ import portalgun.common.entity.EntityBullet;
/*     */ import portalgun.common.entity.EntityPortalBall;
/*     */ import portalgun.common.item.ItemAFP;
/*     */ import portalgun.common.item.ItemArmour;
/*     */ import portalgun.common.item.ItemEnderDust;
/*     */ import portalgun.common.item.ItemPedestal;
/*     */ import portalgun.common.item.ItemPlaceholder;
/*     */ import portalgun.common.item.ItemPortalGunOrange;
/*     */ import portalgun.common.item.ItemPortalSpawner;
/*     */ import portalgun.common.item.ItemRecords;
/*     */ import portalgun.common.item.ItemTurret;
/*     */ import portalgun.common.tileentity.TileEntityEEI;
/*     */ import qx;
/*     */ import th;
/*     */ import uk;
/*     */ import um;
/*     */ import wd;
/*     */ import x;
/*     */ import z;
/*     */ 
/*     */ public class CommonProxy {
/*  38 */   public TickHandlerClient tickHandlerClient = null;
/*  39 */   public TickHandlerServer tickHandlerServer = null;
/*     */   
/*     */   private boolean registerCube = false;
/*     */ 
/*     */   
/*     */   public void handleGUI(qx player, anq te, int num) {}
/*     */   
/*     */   public void initCommands(MinecraftServer server) {
/*  47 */     z manager = server.E();
/*  48 */     if (manager instanceof x) {
/*     */       
/*  50 */       x handler = (x)manager;
/*  51 */       handler.a((y)new CommandPortalGun());
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private static void initDummies() {
/*  57 */     uk item = uk.e[PortalGun.getBaseItemID() + 256];
/*  58 */     uk.e[PortalGun.getBaseItemID() + 256] = null;
/*  59 */     PortalGun.itemDummy = (uk)new ItemPlaceholder(PortalGun.getBaseItemID(), 0);
/*  60 */     uk.e[PortalGun.getBaseItemID() + 256] = item;
/*     */     
/*  62 */     PortalGun.itemBacon = uk.aq;
/*     */     
/*  64 */     PortalGun.itemPGBlue = PortalGun.itemPGOrange = PortalGun.itemPotato = PortalGun.itemDust = PortalGun.itemMiniBlackHole = PortalGun.itemPedestal = PortalGun.itemDummy;
/*  65 */     PortalGun.itemMulti = PortalGun.itemPortalSpawner = PortalGun.itemTurret = PortalGun.itemDummy;
/*  66 */     PortalGun.itemLFB = PortalGun.itemLFBs = PortalGun.itemAFP = PortalGun.itemDummy;
/*  67 */     PortalGun.itemRecordStillAlive = PortalGun.itemRecordRadioLoop = PortalGun.itemRecordWantYouGone = PortalGun.itemDummy;
/*     */     
/*  69 */     PortalGun.blockPortal = PortalGun.blockMulti = PortalGun.blockDummy = amj.bm;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void initMultiItemAndBlock() {
/*  75 */     if (PortalGun.itemMulti != PortalGun.itemDummy && PortalGun.blockMulti != PortalGun.blockDummy) {
/*     */       return;
/*     */     }
/*     */     
/*  79 */     PortalGun.itemMulti = (new ItemMulti(PortalGun.getBaseItemID() + 6)).c(9).o().b("PortalMultiItem").a(th.f);
/*     */     
/*  81 */     PortalGun.blockMulti = (new BlockMulti(PortalGun.getSettings("idMulti"))).a(0.5F).c(0.5F).b("PortalMultiBlock").a(amj.d).a(th.c);
/*  82 */     GameRegistry.registerBlock(PortalGun.blockMulti);
/*     */     
/*  84 */     initItemRenderer(PortalGun.itemMulti.cg);
/*     */   }
/*     */ 
/*     */   
/*     */   private void initCubeEntity() {
/*  89 */     if (!this.registerCube) {
/*     */       
/*  91 */       this.registerCube = true;
/*     */       
/*  93 */       registerTileEntity(TileEntityCubeDeployer.class, "PortalTE_CubeDeployer");
/*     */       
/*  95 */       EntityRegistry.registerModEntity(EntityCube.class, "portal_entitycube", 81, PortalGun.instance, 80, 5, true);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void initModParts() {
/* 101 */     initDummies();
/*     */     
/* 103 */     PortalGun.creativeTabPortalGun = (th)new CreativeTabPortalGun("portalgun");
/*     */     
/* 105 */     LanguageRegistry.instance().addStringLocalization("itemGroup.portalgun", "PortalGun");
/*     */     
/* 107 */     int[] list1 = Settings.getSettingsInt("modPartsDisabled");
/* 108 */     for (Map.Entry e : PortalGun.modPartMap.entrySet()) {
/*     */       
/* 110 */       if (e.getValue() != PortalGun.EnumModPart.NULL) {
/*     */         
/* 112 */         boolean load = true;
/* 113 */         for (int j = 0; j < list1.length; j++) {
/*     */           
/* 115 */           if (((Integer)e.getKey()).intValue() == list1[j]) {
/*     */             
/* 117 */             load = false;
/*     */             break;
/*     */           } 
/*     */         } 
/* 121 */         if (load)
/*     */         {
/* 123 */           initModPart((PortalGun.EnumModPart)e.getValue());
/*     */         }
/*     */       } 
/*     */     } 
/* 127 */     if (list1.length > 0 && list1[0] != -1)
/*     */     {
/* 129 */       PortalGun.console("Disabled mod parts: " + Settings.intArrayToString(list1)); } 
/*     */   }
/*     */   
/*     */   private void initModPart(PortalGun.EnumModPart part) {
/*     */     um is;
/*     */     bq tag;
/* 135 */     switch (part) {
/*     */ 
/*     */ 
/*     */       
/*     */       case PORTAL:
/* 140 */         PortalGun.blockPortal = (new BlockPortalMod(PortalGun.getSettings("idPortal"), 0)).a(0.75F).c(0.5F).b("PortalMod");
/*     */         
/* 142 */         PortalGun.itemPGBlue = (new ItemPortalGunBlue(PortalGun.getBaseItemID() + 1)).c(0).o().b("PortalGunBlue").a(th.i);
/* 143 */         PortalGun.itemPGOrange = (new ItemPortalGunOrange(PortalGun.getBaseItemID() + 2)).c(1).o().b("PortalGunOrange");
/*     */         
/* 145 */         PortalGun.itemPortalSpawner = (new ItemPortalSpawner(PortalGun.getBaseItemID() + 3)).c(8).o().b("PortalSpawner").a(th.e);
/*     */         
/* 147 */         PortalGun.itemDust = (new ItemEnderDust(PortalGun.getBaseItemID() + 10, 64)).c(22).b("PortalDust").a(th.f);
/*     */         
/* 149 */         PortalGun.itemPotato = (new ItemPotato(PortalGun.getBaseItemID() + 11)).c(20).b("PortalPotato").a(th.f);
/*     */         
/* 151 */         PortalGun.itemMiniBlackHole = (new ItemPlaceholder(PortalGun.getBaseItemID() + 12, 1)).c(23).b("PortalBlackHole").a(th.f);
/*     */         
/* 153 */         PortalGun.itemPedestal = (new ItemPedestal(PortalGun.getBaseItemID() + 8)).c(16).o().b("PortalAPG").a(th.i);
/*     */         
/* 155 */         initItemRenderer(PortalGun.itemPGBlue.cg);
/* 156 */         initItemRenderer(PortalGun.itemPGOrange.cg);
/*     */         
/* 158 */         EntityRegistry.registerModEntity(EntityBlock.class, "portal_entityblock", 80, PortalGun.instance, 80, 5, true);
/* 159 */         EntityRegistry.registerModEntity(EntityPortalBall.class, "portal_entityball", 82, PortalGun.instance, 160, 1, true);
/* 160 */         EntityRegistry.registerModEntity(EntityPedestal.class, "portal_entityapg", 86, PortalGun.instance, 160, 5, true);
/*     */         
/* 162 */         GameRegistry.addRecipe(new um(PortalGun.itemPedestal, 1), new Object[] { " X ", " # ", "#R#", Character.valueOf('#'), uk.o, Character.valueOf('X'), amj.as, Character.valueOf('R'), uk.aC });
/*     */ 
/*     */         
/* 165 */         GameRegistry.addRecipe(new um(PortalGun.itemMiniBlackHole, 1, 0), new Object[] { "###", "#C#", "###", Character.valueOf('#'), PortalGun.itemDust, Character.valueOf('C'), uk.bS });
/*     */ 
/*     */         
/* 168 */         is = new um(PortalGun.itemPortalSpawner, 2);
/* 169 */         tag = is.p();
/* 170 */         if (tag == null) {
/*     */           
/* 172 */           tag = new bq();
/* 173 */           is.d(tag);
/*     */         } 
/* 175 */         tag.a("closeWhenNoRedstone", false);
/* 176 */         tag.a("owner", "def");
/* 177 */         tag.a("colour", 1);
/* 178 */         tag.p("tag");
/*     */         
/* 180 */         GameRegistry.addRecipe(is, new Object[] { "# #", "DRD", "# #", Character.valueOf('#'), uk.o, Character.valueOf('R'), PortalGun.itemMiniBlackHole, Character.valueOf('D'), uk.n });
/*     */ 
/*     */         
/* 183 */         GameRegistry.addRecipe(new um(PortalGun.itemPGBlue, 1, 0), new Object[] { "X##", "DC#", "#X#", Character.valueOf('#'), uk.o, Character.valueOf('X'), amj.as, Character.valueOf('D'), uk.n, Character.valueOf('C'), PortalGun.itemMiniBlackHole });
/*     */         
/* 185 */         GameRegistry.addRecipe(new um(PortalGun.itemPotato, 1, 0), new Object[] { "RLY", "LJT", "BTP", Character.valueOf('P'), uk.bL, Character.valueOf('R'), uk.aC, Character.valueOf('L'), uk.bb, Character.valueOf('J'), amj.bb, Character.valueOf('Y'), new um(uk.aW, 1, 11), Character.valueOf('T'), amj.aT, Character.valueOf('B'), amj.aU });
/*     */ 
/*     */         
/* 188 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGBlue, 1, 0), new Object[] { new um(PortalGun.itemPGBlue, 1, 5), new um(PortalGun.itemPGOrange, 1, 5) });
/*     */ 
/*     */         
/* 191 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGBlue, 1, 1), new Object[] { new um(PortalGun.itemPGBlue, 1, 0), new um(uk.aW, 1, 12) });
/*     */         
/* 193 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGBlue, 1, 2), new Object[] { new um(PortalGun.itemPGBlue, 1, 0), new um(uk.aW, 1, 11) });
/*     */         
/* 195 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGBlue, 1, 3), new Object[] { new um(PortalGun.itemPGBlue, 1, 0), uk.aq });
/*     */         
/* 197 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGBlue, 1, 4), new Object[] { new um(PortalGun.itemPGBlue, 1, 0), PortalGun.itemPotato });
/*     */ 
/*     */ 
/*     */         
/* 201 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGOrange, 1, 1), new Object[] { new um(PortalGun.itemPGOrange, 1, 0), new um(uk.aW, 1, 12) });
/*     */         
/* 203 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGOrange, 1, 2), new Object[] { new um(PortalGun.itemPGOrange, 1, 0), new um(uk.aW, 1, 11) });
/*     */         
/* 205 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGOrange, 1, 3), new Object[] { new um(PortalGun.itemPGOrange, 1, 0), uk.aq });
/*     */         
/* 207 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemPGOrange, 1, 4), new Object[] { new um(PortalGun.itemPGOrange, 1, 0), PortalGun.itemPotato });
/*     */ 
/*     */         
/* 210 */         GameRegistry.addShapelessRecipe(new um(uk.bn, 1), new Object[] { PortalGun.itemDust, PortalGun.itemDust, PortalGun.itemDust, PortalGun.itemDust, PortalGun.itemDust, PortalGun.itemDust, PortalGun.itemDust, PortalGun.itemDust, PortalGun.itemDust });
/*     */ 
/*     */         
/* 213 */         wd.a().addSmelting(PortalGun.itemPGBlue.cg, 0, new um(PortalGun.itemPGBlue, 1, 5), 0.1F);
/* 214 */         wd.a().addSmelting(PortalGun.itemPGOrange.cg, 0, new um(PortalGun.itemPGOrange, 1, 5), 0.1F);
/*     */         
/* 216 */         wd.a().addSmelting(uk.bn.cg, 0, new um(PortalGun.itemDust, 8), 0.2F);
/*     */ 
/*     */         
/*     */         try {
/* 220 */           Class<?> ic2 = Class.forName("ic2.api.Ic2Recipes");
/* 221 */           Method m = ic2.getDeclaredMethod("addMaceratorRecipe", new Class[] { um.class, um.class });
/* 222 */           m.invoke(null, new Object[] { new um(uk.bn, 1), new um(PortalGun.itemDust, 9) });
/* 223 */           PortalGun.console("Added macerator recipe for ender pearl dust.");
/*     */         }
/* 225 */         catch (Exception e) {}
/*     */ 
/*     */         
/* 228 */         GameRegistry.registerBlock(PortalGun.blockPortal);
/* 229 */         registerTileEntity(TileEntityPortalMod.class, "PortalTE_Portal");
/*     */         
/* 231 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemPGBlue, "Portal Gun");
/* 232 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemPGOrange, "Portal Gun");
/*     */         
/* 234 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemPortalSpawner, "Portal Spawner");
/*     */         
/* 236 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemPotato, "PotatOS");
/* 237 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemMiniBlackHole, "Miniature Black Hole");
/*     */         
/* 239 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemDust, "Ender Pearl Dust");
/*     */         
/* 241 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemPedestal, "Portal Gun Pedestal");
/*     */         
/* 243 */         LanguageRegistry.instance().addStringLocalization("death.moon", "%1$s was sucked to the moon");
/*     */         
/* 245 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemPGBlue, 1, 0), 2, 1, 1);
/* 246 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemPGBlue, 1, 1), 2, 1, 1);
/* 247 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemPGBlue, 1, 2), 2, 1, 1);
/* 248 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemPGBlue, 1, 3), 2, 1, 1);
/* 249 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemPGBlue, 1, 4), 2, 1, 1);
/*     */         
/* 251 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemPortalSpawner, 1), 2, 1, 4);
/*     */         
/* 253 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemDust, 1), 10, 2, 9);
/*     */         
/* 255 */         mapCHexes();
/*     */         break;
/*     */ 
/*     */       
/*     */       case LONGFALLBOOTS:
/* 260 */         PortalGun.itemLFB = (new ItemPlaceholder(PortalGun.getBaseItemID() + 4, 2)).c(9).b("PortalLFB").a(th.j);
/* 261 */         PortalGun.itemLFBs = (new ItemArmour(PortalGun.getBaseItemID() + 5, su.e, 0, 3)).c(10).b("PortalLFBs").a(th.j);
/*     */         
/* 263 */         GameRegistry.addRecipe(new um(PortalGun.itemLFB, 1), new Object[] { "# #", "#O#", "#O#", Character.valueOf('#'), uk.o, Character.valueOf('O'), amj.as });
/*     */ 
/*     */         
/* 266 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemLFB, 2), new Object[] { new um(PortalGun.itemLFBs, 1) });
/*     */         
/* 268 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemLFBs, 1), new Object[] { new um(PortalGun.itemLFB, 1), new um(PortalGun.itemLFB, 1) });
/*     */ 
/*     */         
/* 271 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemLFB, "Long Fall Boot");
/* 272 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemLFBs, "Long Fall Boots");
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case STORAGECUBES:
/* 278 */         initMultiItemAndBlock();
/* 279 */         initCubeEntity();
/*     */         
/* 281 */         PortalGun.itemRecordStillAlive = (new ItemRecords(PortalGun.getBaseRecordID() + 1, "pg.stillalive", "Still Alive")).c(11).b("record");
/* 282 */         PortalGun.itemRecordRadioLoop = (new ItemRecords(PortalGun.getBaseRecordID() + 2, "pg.radioloop", "Radio Loop")).c(12).b("record");
/* 283 */         PortalGun.itemRecordWantYouGone = (new ItemRecords(PortalGun.getBaseRecordID() + 3, "pg.wantyougone", "Want You Gone")).c(13).b("record");
/*     */         
/* 285 */         GameRegistry.addRecipe(new um(PortalGun.itemMulti, 1, 0), new Object[] { "#X#", "X X", "#X#", Character.valueOf('#'), uk.o, Character.valueOf('X'), amj.w });
/*     */ 
/*     */         
/* 288 */         GameRegistry.addRecipe(new um(PortalGun.itemMulti, 1, 2), new Object[] { "#X#", "GCG", "###", Character.valueOf('#'), uk.o, Character.valueOf('X'), uk.aC, Character.valueOf('G'), amj.bt, Character.valueOf('C'), new um(PortalGun.itemMulti, 1, 0) });
/*     */         
/* 290 */         GameRegistry.addRecipe(new um(PortalGun.itemMulti, 1, 3), new Object[] { "#X#", "GCG", "###", Character.valueOf('#'), uk.o, Character.valueOf('X'), uk.aC, Character.valueOf('G'), amj.bt, Character.valueOf('C'), new um(PortalGun.itemMulti, 1, 1) });
/*     */ 
/*     */         
/* 293 */         GameRegistry.addRecipe(new um(PortalGun.itemMulti, 1, 11), new Object[] { "###", "#O#", Character.valueOf('#'), uk.o, Character.valueOf('O'), new um(PortalGun.itemRecordRadioLoop, 1) });
/*     */ 
/*     */         
/* 296 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemRecordWantYouGone, 1), new Object[] { new um(PortalGun.itemRecordStillAlive, 1), new um(PortalGun.itemRecordStillAlive, 1) });
/*     */ 
/*     */         
/* 299 */         EntityRegistry.registerModEntity(EntityRadio.class, "portal_entityradio", 85, PortalGun.instance, 80, 5, true);
/*     */         
/* 301 */         wd.a().addSmelting(PortalGun.itemMulti.cg, 1, new um(PortalGun.itemRecordStillAlive, 1), 0.15F);
/* 302 */         wd.a().addSmelting(PortalGun.itemRecordStillAlive.cg, 0, new um(PortalGun.itemRecordRadioLoop, 1), 0.1F);
/*     */         
/* 304 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 0), "Weighted Storage Cube");
/* 305 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 1), "Weighted Companion Cube");
/*     */         
/* 307 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 2), "Weighted Storage Cube Vent");
/* 308 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 3), "Weighted Companion Cube Vent");
/*     */         
/* 310 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 11), "Radio");
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case FIZZLER:
/* 316 */         initMultiItemAndBlock();
/*     */         
/* 318 */         GameRegistry.addShapelessRecipe(new um(PortalGun.itemMulti, 1, 14), new Object[] { new um(uk.o, 1), new um(uk.bn, 1), new um(amj.P, 1), new um(uk.bw, 1) });
/*     */ 
/*     */         
/* 321 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 14), "Material Emancipation Grid (Unfinished! Do not use!)");
/*     */         
/* 323 */         DungeonHooks.addDungeonLoot(new um(PortalGun.itemMulti, 1, 14), 2, 1, 1);
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case TURRETS:
/* 329 */         PortalGun.itemTurret = (new ItemTurret(PortalGun.getBaseItemID() + 7)).c(14).b("PortalTurret").a(th.j);
/*     */         
/* 331 */         GameRegistry.addRecipe(new um(PortalGun.itemTurret, 1, 0), new Object[] { "###", "#R#", "X X", Character.valueOf('#'), uk.o, Character.valueOf('X'), amj.as, Character.valueOf('R'), uk.aC });
/*     */ 
/*     */         
/* 334 */         EntityRegistry.registerModEntity(EntityBullet.class, "portal_entitybullet", 83, PortalGun.instance, 80, 5, true);
/* 335 */         EntityRegistry.registerModEntity(EntityTurret.class, "portal_entityturret", 87, PortalGun.instance, 160, 5, true);
/*     */         
/* 337 */         wd.a().addSmelting(PortalGun.itemTurret.cg, 0, new um(PortalGun.itemTurret, 1, 2), 0.15F);
/* 338 */         wd.a().addSmelting(PortalGun.itemTurret.cg, 1, new um(PortalGun.itemTurret, 1, 2), 0.1F);
/*     */         
/* 340 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemTurret, 1, 0), "Sentry Turret");
/* 341 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemTurret, 1, 1), "Oracle Turret");
/* 342 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemTurret, 1, 2), "Defective Turret");
/*     */         
/* 344 */         LanguageRegistry.instance().addStringLocalization("entity.portal_entityturret.name", "Sentry Turret");
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case FAITHPLATE:
/* 350 */         initMultiItemAndBlock();
/*     */         
/* 352 */         PortalGun.itemAFP = (new ItemAFP(PortalGun.getBaseItemID() + 9)).c(17).b("PortalAFPItem").a(th.e);
/*     */         
/* 354 */         registerTileEntity(TileEntityAFP.class, "PortalTE_AFP");
/*     */         
/* 356 */         GameRegistry.addRecipe(new um(PortalGun.itemAFP, 1), new Object[] { "XGX", " R#", " ##", Character.valueOf('#'), uk.o, Character.valueOf('X'), amj.as, Character.valueOf('G'), amj.P, Character.valueOf('R'), uk.aC });
/*     */ 
/*     */         
/* 359 */         LanguageRegistry.instance(); LanguageRegistry.addName(PortalGun.itemAFP, "Aerial Faith Plate");
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case HEP:
/* 365 */         initMultiItemAndBlock();
/*     */         
/* 367 */         GameRegistry.addRecipe(new um(PortalGun.itemMulti, 1, 4), new Object[] { "# #", "# #", "XOX", Character.valueOf('#'), uk.o, Character.valueOf('X'), uk.p, Character.valueOf('O'), uk.aC });
/*     */         
/* 369 */         GameRegistry.addRecipe(new um(PortalGun.itemMulti, 1, 5), new Object[] { "B B", "# #", "XOX", Character.valueOf('#'), uk.o, Character.valueOf('B'), amj.as, Character.valueOf('X'), uk.p, Character.valueOf('O'), uk.aC });
/*     */ 
/*     */         
/* 372 */         registerTileEntity(TileEntityHEP.class, "PortalTE_HEP");
/*     */         
/* 374 */         EntityRegistry.registerModEntity(EntityHEP.class, "portal_entityhep", 84, PortalGun.instance, 80, 20, true);
/*     */         
/* 376 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 4), "High Energy Pellet Launcher");
/* 377 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 5), "High Energy Pellet Catcher");
/*     */         
/* 379 */         LanguageRegistry.instance().addStringLocalization("death.hep", "%1$s was disintegrated");
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case DECORATIVE:
/* 385 */         initMultiItemAndBlock();
/*     */         
/* 387 */         registerTileEntity(TileEntityEEI.class, "PortalTE_EEI");
/*     */         
/* 389 */         GameRegistry.addRecipe(new um(PortalGun.itemMulti, 1, 13), new Object[] { "#OX", Character.valueOf('X'), amj.P, Character.valueOf('O'), uk.aC, Character.valueOf('#'), uk.o });
/*     */ 
/*     */         
/* 392 */         LanguageRegistry.instance(); LanguageRegistry.addName(new um(PortalGun.itemMulti, 1, 13), "Electronic Intelligence Indicator");
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case NULL:
/* 398 */         PortalGun.console("Tried to load invalid Mod Part!", true);
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void initItemRenderer(int shiftedIndex) {}
/*     */ 
/*     */   
/*     */   public void initRenderersAndTextures() {}
/*     */ 
/*     */   
/*     */   public void initSounds() {}
/*     */ 
/*     */   
/*     */   public void initTickHandlers() {
/* 414 */     this.tickHandlerServer = new TickHandlerServer();
/* 415 */     TickRegistry.registerTickHandler(this.tickHandlerServer, Side.SERVER);
/*     */   }
/*     */ 
/*     */   
/*     */   public void registerTileEntity(Class cls, String id) {
/* 420 */     GameRegistry.registerTileEntity(cls, id);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setupAndLoadProperties(File dir) {
/* 425 */     Settings.loadProperties(this instanceof portalgun.client.core.ClientProxy, false, dir);
/*     */   }
/*     */ 
/*     */   
/*     */   public void spawnParticle(lq ent, int i, double xCoord, double yCoord, double zCoord, int blockID, int side, int meta) {}
/*     */   
/*     */   public void mapCHexes() {
/* 432 */     PortalGun.cHex.put("def1", Integer.valueOf(361215));
/* 433 */     PortalGun.cHex.put("def2", Integer.valueOf(16756742));
/*     */     
/* 435 */     PortalGun.cHex.put("coopA1", Integer.valueOf(5482192));
/* 436 */     PortalGun.cHex.put("coopA2", Integer.valueOf(4064209));
/*     */     
/* 438 */     PortalGun.cHex.put("coopB1", Integer.valueOf(16373344));
/* 439 */     PortalGun.cHex.put("coopB2", Integer.valueOf(8394260));
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/CommonProxy.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */