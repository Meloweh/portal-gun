/*     */ package portalgun.common.core;
/*     */ 
/*     */ import amj;
/*     */ import anw;
/*     */ import anz;
/*     */ import aob;
/*     */ import cpw.mods.fml.common.ObfuscationReflectionHelper;
/*     */ import java.lang.reflect.Method;
/*     */ import java.util.List;
/*     */ import ke;
/*     */ import ll;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraftforge.common.ForgeHooks;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityBlock;
/*     */ import portalgun.common.entity.EntityPortalBall;
/*     */ import portalgun.common.entity.EntityTurret;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import qr;
/*     */ import qw;
/*     */ import qx;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class EntityHelper {
/*     */   public static anz getEntityLook(md ent, double d) {
/*  28 */     return getEntityLook(ent, d, false);
/*     */   }
/*     */ 
/*     */   
/*     */   public static anz getEntityLook(md ent, double d, boolean ignoreEntities) {
/*  33 */     if (ent == null)
/*     */     {
/*  35 */       return null;
/*     */     }
/*  37 */     double d1 = d;
/*  38 */     float f = 1.0F;
/*  39 */     anz mop = rayTrace(ent, d, f);
/*  40 */     aob vec3d = getPosition((lq)ent, f);
/*  41 */     if (mop != null)
/*     */     {
/*  43 */       d1 = mop.f.d(vec3d);
/*     */     }
/*  45 */     double dd2 = d;
/*  46 */     if (d1 > dd2)
/*     */     {
/*  48 */       d1 = dd2;
/*     */     }
/*  50 */     d = d1;
/*  51 */     aob vec3d1 = ent.i(f);
/*  52 */     aob vec3d2 = vec3d.c(vec3d1.c * d, vec3d1.d * d, vec3d1.e * d);
/*  53 */     if (!ignoreEntities) {
/*     */       
/*  55 */       lq entity1 = null;
/*  56 */       float f1 = 1.0F;
/*  57 */       List<lq> list = ent.p.b((lq)ent, ent.D.a(vec3d1.c * d, vec3d1.d * d, vec3d1.e * d).b(f1, f1, f1));
/*  58 */       double d2 = 0.0D;
/*  59 */       for (int i = 0; i < list.size(); i++) {
/*     */         
/*  61 */         lq entity = list.get(i);
/*  62 */         if (entity.L()) {
/*     */ 
/*     */ 
/*     */           
/*  66 */           float f2 = entity.Y();
/*  67 */           anw axisalignedbb = entity.D.b(f2, f2, f2);
/*  68 */           anz movingobjectposition = axisalignedbb.a(vec3d, vec3d2);
/*  69 */           if (axisalignedbb.a(vec3d)) {
/*     */             
/*  71 */             if (0.0D < d2 || d2 == 0.0D)
/*     */             {
/*  73 */               entity1 = entity;
/*  74 */               d2 = 0.0D;
/*     */             }
/*     */           
/*     */           }
/*  78 */           else if (movingobjectposition != null) {
/*     */ 
/*     */ 
/*     */             
/*  82 */             double d3 = vec3d.d(movingobjectposition.f);
/*  83 */             if (d3 < d2 || d2 == 0.0D)
/*     */             
/*  85 */             { entity1 = entity;
/*  86 */               d2 = d3; } 
/*     */           } 
/*     */         } 
/*  89 */       }  if (entity1 != null)
/*     */       {
/*  91 */         mop = new anz(entity1);
/*     */       }
/*     */     } 
/*  94 */     return mop;
/*     */   }
/*     */ 
/*     */   
/*     */   public static aob getPosition(lq ent, float par1) {
/*  99 */     if (par1 == 1.0F)
/*     */     {
/* 101 */       return ent.p.S().a(ent.t, ent.u + ent.e(), ent.v);
/*     */     }
/*     */ 
/*     */     
/* 105 */     double var2 = ent.q + (ent.t - ent.q) * par1;
/* 106 */     double var4 = ent.r + ent.e() + (ent.u - ent.r) * par1;
/* 107 */     double var6 = ent.s + (ent.v - ent.s) * par1;
/* 108 */     return ent.p.S().a(var2, var4, var6);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static anz rayTrace(md ent, double par1, float par3) {
/* 114 */     aob var4 = getPosition((lq)ent, par3);
/* 115 */     aob var5 = ent.i(par3);
/* 116 */     aob var6 = var4.c(var5.c * par1, var5.d * par1, var5.e * par1);
/* 117 */     return ent.p.a(var4, var6);
/*     */   }
/*     */ 
/*     */   
/*     */   public anz rayTrace(xv world, aob vec3d, aob vec3d1, boolean flag, boolean flag1, boolean goThroughTransparentBlocks) {
/* 122 */     if (Double.isNaN(vec3d.c) || Double.isNaN(vec3d.d) || Double.isNaN(vec3d.e))
/*     */     {
/* 124 */       return null;
/*     */     }
/* 126 */     if (Double.isNaN(vec3d1.c) || Double.isNaN(vec3d1.d) || Double.isNaN(vec3d1.e))
/*     */     {
/* 128 */       return null;
/*     */     }
/* 130 */     int i = ke.c(vec3d1.c);
/* 131 */     int j = ke.c(vec3d1.d);
/* 132 */     int k = ke.c(vec3d1.e);
/* 133 */     int l = ke.c(vec3d.c);
/* 134 */     int i1 = ke.c(vec3d.d);
/* 135 */     int j1 = ke.c(vec3d.e);
/* 136 */     int k1 = world.a(l, i1, j1);
/* 137 */     int i2 = world.h(l, i1, j1);
/* 138 */     amj block = amj.p[k1];
/* 139 */     if ((!flag1 || block == null || block.e(world, l, i1, j1) != null) && k1 > 0 && block.a(i2, flag)) {
/*     */       
/* 141 */       anz movingobjectposition = block.a(world, l, i1, j1, vec3d, vec3d1);
/* 142 */       if (movingobjectposition != null)
/*     */       {
/* 144 */         return movingobjectposition;
/*     */       }
/*     */     } 
/* 147 */     for (int l1 = 200; l1-- >= 0; ) {
/*     */       
/* 149 */       if (Double.isNaN(vec3d.c) || Double.isNaN(vec3d.d) || Double.isNaN(vec3d.e))
/*     */       {
/* 151 */         return null;
/*     */       }
/* 153 */       if (l == i && i1 == j && j1 == k)
/*     */       {
/* 155 */         return null;
/*     */       }
/* 157 */       boolean flag2 = true;
/* 158 */       boolean flag3 = true;
/* 159 */       boolean flag4 = true;
/* 160 */       double d = 999.0D;
/* 161 */       double d1 = 999.0D;
/* 162 */       double d2 = 999.0D;
/* 163 */       if (i > l) {
/*     */         
/* 165 */         d = l + 1.0D;
/*     */       }
/* 167 */       else if (i < l) {
/*     */         
/* 169 */         d = l + 0.0D;
/*     */       } else {
/*     */         
/* 172 */         flag2 = false;
/*     */       } 
/* 174 */       if (j > i1) {
/*     */         
/* 176 */         d1 = i1 + 1.0D;
/*     */       }
/* 178 */       else if (j < i1) {
/*     */         
/* 180 */         d1 = i1 + 0.0D;
/*     */       } else {
/*     */         
/* 183 */         flag3 = false;
/*     */       } 
/* 185 */       if (k > j1) {
/*     */         
/* 187 */         d2 = j1 + 1.0D;
/*     */       }
/* 189 */       else if (k < j1) {
/*     */         
/* 191 */         d2 = j1 + 0.0D;
/*     */       } else {
/*     */         
/* 194 */         flag4 = false;
/*     */       } 
/* 196 */       double d3 = 999.0D;
/* 197 */       double d4 = 999.0D;
/* 198 */       double d5 = 999.0D;
/* 199 */       double d6 = vec3d1.c - vec3d.c;
/* 200 */       double d7 = vec3d1.d - vec3d.d;
/* 201 */       double d8 = vec3d1.e - vec3d.e;
/* 202 */       if (flag2)
/*     */       {
/* 204 */         d3 = (d - vec3d.c) / d6;
/*     */       }
/* 206 */       if (flag3)
/*     */       {
/* 208 */         d4 = (d1 - vec3d.d) / d7;
/*     */       }
/* 210 */       if (flag4)
/*     */       {
/* 212 */         d5 = (d2 - vec3d.e) / d8;
/*     */       }
/* 214 */       byte byte0 = 0;
/* 215 */       if (d3 < d4 && d3 < d5) {
/*     */         
/* 217 */         if (i > l) {
/*     */           
/* 219 */           byte0 = 4;
/*     */         } else {
/*     */           
/* 222 */           byte0 = 5;
/*     */         } 
/* 224 */         vec3d.c = d;
/* 225 */         vec3d.d += d7 * d3;
/* 226 */         vec3d.e += d8 * d3;
/*     */       }
/* 228 */       else if (d4 < d5) {
/*     */         
/* 230 */         if (j > i1) {
/*     */           
/* 232 */           byte0 = 0;
/*     */         } else {
/*     */           
/* 235 */           byte0 = 1;
/*     */         } 
/* 237 */         vec3d.c += d6 * d4;
/* 238 */         vec3d.d = d1;
/* 239 */         vec3d.e += d8 * d4;
/*     */       } else {
/*     */         
/* 242 */         if (k > j1) {
/*     */           
/* 244 */           byte0 = 2;
/*     */         } else {
/*     */           
/* 247 */           byte0 = 3;
/*     */         } 
/* 249 */         vec3d.c += d6 * d5;
/* 250 */         vec3d.d += d7 * d5;
/* 251 */         vec3d.e = d2;
/*     */       } 
/* 253 */       aob vec3d2 = world.S().a(vec3d.c, vec3d.d, vec3d.e);
/* 254 */       l = (int)(vec3d2.c = ke.c(vec3d.c));
/* 255 */       if (byte0 == 5) {
/*     */         
/* 257 */         l--;
/* 258 */         vec3d2.c++;
/*     */       } 
/* 260 */       i1 = (int)(vec3d2.d = ke.c(vec3d.d));
/* 261 */       if (byte0 == 1) {
/*     */         
/* 263 */         i1--;
/* 264 */         vec3d2.d++;
/*     */       } 
/* 266 */       j1 = (int)(vec3d2.e = ke.c(vec3d.e));
/* 267 */       if (byte0 == 3) {
/*     */         
/* 269 */         j1--;
/* 270 */         vec3d2.e++;
/*     */       } 
/* 272 */       int j2 = world.a(l, i1, j1);
/* 273 */       if (goThroughTransparentBlocks && isTransparent(j2)) {
/*     */         continue;
/*     */       }
/*     */       
/* 277 */       int k2 = world.h(l, i1, j1);
/* 278 */       amj block1 = amj.p[j2];
/* 279 */       if ((!flag1 || block1 == null || block1.e(world, l, i1, j1) != null) && j2 > 0 && block1.a(k2, flag)) {
/*     */         
/* 281 */         anz movingobjectposition1 = block1.a(world, l, i1, j1, vec3d, vec3d1);
/* 282 */         if (movingobjectposition1 != null)
/*     */         {
/* 284 */           return movingobjectposition1;
/*     */         }
/*     */       } 
/*     */     } 
/* 288 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isTransparent(int i) {
/* 293 */     return (amj.r[i] != 255);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isLookingAtMoon(xv world, md ent, float renderTick) {
/* 298 */     if (ent.ap == -1 || ent.ap == 1)
/*     */     {
/* 300 */       return false;
/*     */     }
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
/*     */ 
/*     */     
/* 317 */     double de = 2.71828183D;
/* 318 */     float f = world.c(1.0F);
/* 319 */     if (f < 0.26D || f > 0.74D)
/*     */     {
/* 321 */       return false;
/*     */     }
/* 323 */     float f2 = (f > 0.5F) ? (f - 0.5F) : (0.5F - f);
/* 324 */     float f3 = (ent.z > 0.0F) ? 270.0F : -90.0F;
/* 325 */     f3 = (f > 0.5F) ? ((ent.z > 0.0F) ? 90.0F : -270.0F) : f3;
/* 326 */     f = (f > 0.5F) ? (1.0F - f) : f;
/* 327 */     if (f <= 0.475D) {
/*     */       
/* 329 */       de = 2.71828183D;
/*     */     }
/* 331 */     else if (f <= 0.4875D) {
/*     */       
/* 333 */       de = 3.88377D;
/*     */     }
/* 335 */     else if (f <= 0.4935D) {
/*     */       
/* 337 */       de = 4.91616D;
/*     */     }
/* 339 */     else if (f <= 0.4965D) {
/*     */       
/* 341 */       de = 5.40624D;
/*     */     }
/* 343 */     else if (f <= 0.5D) {
/*     */       
/* 345 */       de = 9.8D;
/*     */     } 
/*     */ 
/*     */     
/* 349 */     boolean yawCheck = ((ent.z % 360.0F) <= Math.pow(de, 4.92574D * world.c(1.0F)) + f3 && (ent.z % 360.0F) >= -Math.pow(de, 4.92574D * world.c(1.0F)) + f3);
/*     */     
/* 351 */     float ff = world.c(1.0F);
/* 352 */     ff = (ff > 0.5F) ? (1.0F - ff) : ff;
/* 353 */     ff -= 0.26F;
/* 354 */     ff = ff / 0.26F * -94.0F - 4.0F;
/*     */ 
/*     */     
/* 357 */     boolean pitchCheck = (ent.A <= ff + 2.5F && ent.A >= ff - 2.5F);
/*     */     
/* 359 */     aob vec3d = getPosition((lq)ent, renderTick);
/* 360 */     aob vec3d1 = ent.i(renderTick);
/* 361 */     aob vec3d2 = vec3d.c(vec3d1.c * 300.0D, vec3d1.d * 300.0D, vec3d1.e * 300.0D);
/*     */     
/* 363 */     boolean mopCheck = (world.a(vec3d, vec3d2, true) == null);
/*     */     
/* 365 */     return (yawCheck && pitchCheck && mopCheck);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void spawnMoonPortal(xv world, int colour, boolean active, String owner) {
/* 370 */     if (world.J) {
/*     */       return;
/*     */     }
/*     */     
/* 374 */     TileEntityPortalMod tep = new TileEntityPortalMod();
/* 375 */     tep.isSpacePortal = true;
/* 376 */     tep.k = world;
/* 377 */     tep.setupPortal(1, 1, 0, colour, false, null, false, owner);
/* 378 */     if (active) {
/*     */       
/* 380 */       PortalGun.addPortalToList(tep);
/* 381 */       tep.findLink();
/*     */     }
/*     */     else {
/*     */       
/* 385 */       PortalGun.proxy.tickHandlerServer.moonPortals.put(tep, Integer.valueOf(0));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean consumeInventoryItem(qw inventory, int itemID, int damage, int amount) {
/* 391 */     if (amount <= 0)
/*     */     {
/* 393 */       return true;
/*     */     }
/* 395 */     int amountFound = 0; int var3;
/* 396 */     for (var3 = 0; var3 < inventory.a.length; var3++) {
/*     */       
/* 398 */       if (inventory.a[var3] != null && (inventory.a[var3]).c == itemID && inventory.a[var3].j() == damage) {
/*     */         
/* 400 */         amountFound += (inventory.a[var3]).a;
/* 401 */         if (amountFound >= amount) {
/*     */           break;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 407 */     if (amountFound >= amount)
/*     */     {
/* 409 */       for (var3 = 0; var3 < inventory.a.length; var3++) {
/*     */         
/* 411 */         if (inventory.a[var3] != null && (inventory.a[var3]).c == itemID && inventory.a[var3].j() == damage)
/*     */         {
/* 413 */           while (amount > 0 && (inventory.a[var3]).a > 0) {
/*     */             
/* 415 */             amount--;
/* 416 */             (inventory.a[var3]).a--;
/* 417 */             if ((inventory.a[var3]).a <= 0)
/*     */             {
/* 419 */               inventory.a[var3] = null;
/*     */             }
/* 421 */             if (amount <= 0)
/*     */             {
/* 423 */               return true;
/*     */             }
/*     */           } 
/*     */         }
/*     */       } 
/*     */     }
/* 429 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void tryGrab(md ent, boolean holdGun) {
/* 434 */     anz mop = getEntityLook(ent, 4.0D);
/* 435 */     boolean grabSuccess = false;
/* 436 */     if (mop != null)
/*     */     {
/* 438 */       if (mop.g == null) {
/*     */         
/* 440 */         if (holdGun) {
/*     */           
/* 442 */           int bId = ent.p.a(mop.b, mop.c, mop.d);
/* 443 */           if (bId != amj.C.cm) {
/*     */             
/* 445 */             boolean grabable = canGrab(bId, ent.p.h(mop.b, mop.c, mop.d));
/* 446 */             if (grabable && (!(ent instanceof qr) || (ent instanceof qr && ent.p.L().b("mobGriefing"))))
/*     */             {
/* 448 */               if (amj.p[bId].isBlockNormalCube(ent.p, mop.b, mop.c, mop.d) || bId == amj.P.cm || bId == amj.bg.cm || bId == amj.bj.cm || bId == amj.ap.cm || bId == amj.aW.cm || amj.p[bId] instanceof ake || bId == amj.ck.cm)
/*     */               {
/*     */                 
/* 451 */                 EntityBlock entBlock = new EntityBlock(ent.p, mop.b, mop.c, mop.d, false);
/* 452 */                 ent.p.d((lq)entBlock);
/*     */                 
/* 454 */                 PortalGun.proxy.tickHandlerServer.setGrabbed(ent, (lq)entBlock);
/*     */                 
/* 456 */                 grabSuccess = true;
/*     */               }
/*     */             
/*     */             }
/*     */           } 
/*     */         } 
/* 462 */       } else if (ent.o != mop.g && ent.n != mop.g) {
/*     */         
/* 464 */         boolean grabable = false;
/* 465 */         if ((!(mop.g instanceof portalgun.common.entity.EntityPedestal) && !(mop.g instanceof portalgun.common.entity.EntityHEP) && !(mop.g instanceof mg) && !(mop.g instanceof qx) && !(mop.g instanceof pp) && !(mop.g instanceof pn)) || (mop.g instanceof qx && PortalGun.getSettings("grabablePlayers") == 1)) {
/*     */           
/* 467 */           if ((mop.g instanceof EntityBlock && !((EntityBlock)mop.g).dummy) || mop.g instanceof portalgun.common.entity.EntityCube || mop.g instanceof portalgun.common.entity.EntityRadio || mop.g instanceof EntityTurret) {
/*     */             
/* 469 */             grabable = true;
/*     */           }
/* 471 */           else if (PortalGun.getSettings("grabEntityMode") == 1) {
/*     */             
/* 473 */             grabable = true;
/*     */           }
/* 475 */           else if (PortalGun.getSettings("grabEntityMode") == 2) {
/*     */             
/* 477 */             if (mop.g instanceof md)
/*     */             {
/* 479 */               grabable = true;
/*     */             }
/*     */           } 
/* 482 */           if (mop.g instanceof EntityTurret) {
/*     */             
/* 484 */             EntityTurret turret = (EntityTurret)mop.g;
/* 485 */             if (turret.getBouncy())
/*     */             {
/* 487 */               grabable = false;
/*     */             }
/*     */           } 
/*     */         } 
/* 491 */         if (grabable && (holdGun || mop.g instanceof portalgun.common.entity.EntityCube || mop.g instanceof portalgun.common.entity.EntityRadio)) {
/*     */           
/* 493 */           if (mop.g.o != null) {
/*     */             
/* 495 */             PortalGun.proxy.tickHandlerServer.setGrabbed(ent, mop.g.o);
/*     */           }
/*     */           else {
/*     */             
/* 499 */             PortalGun.proxy.tickHandlerServer.setGrabbed(ent, mop.g);
/*     */           } 
/* 501 */           grabSuccess = true;
/*     */         } 
/*     */       } 
/*     */     }
/* 505 */     if (holdGun)
/*     */     {
/* 507 */       if (grabSuccess) {
/*     */         
/* 509 */         ent.p.a((lq)ent, "pg.object_use_start_", 0.3F, 1.0F);
/*     */       }
/*     */       else {
/*     */         
/* 513 */         ent.p.a((lq)ent, "pg.object_use_failure_", 0.3F, 1.0F);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean canGrab(int blockID, int metadata) {
/* 520 */     boolean grabable = true;
/* 521 */     int[] meta = PortalGun.getBlockMetaInMap(Settings.grabBlockIds, blockID);
/* 522 */     if (meta != null)
/*     */     {
/* 524 */       if (PortalGun.getSettings("grabBlockWhitelist") == 1) {
/*     */         
/* 526 */         grabable = false;
/* 527 */         if (meta.length != 0 && meta[0] == -1)
/*     */         {
/* 529 */           grabable = true;
/*     */         }
/* 531 */         for (int j1 = 0; j1 < meta.length; j1++) {
/*     */           
/* 533 */           if (metadata == meta[j1]) {
/*     */             
/* 535 */             grabable = true;
/*     */ 
/*     */ 
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/* 542 */       } else if (meta.length != 0 && meta[0] == -1) {
/*     */         
/* 544 */         grabable = false;
/*     */       }
/*     */       else {
/*     */         
/* 548 */         for (int j1 = 0; j1 < meta.length; j1++) {
/*     */           
/* 550 */           if (metadata == meta[j1]) {
/*     */             
/* 552 */             grabable = false;
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     }
/* 559 */     int[] modMeta = PortalGun.getBlockMetaInMap(Settings.modBlockIds, blockID);
/* 560 */     if (modMeta != null)
/*     */     {
/* 562 */       if (modMeta.length != 0 && modMeta[0] == -1) {
/*     */         
/* 564 */         grabable = false;
/*     */       }
/*     */       else {
/*     */         
/* 568 */         for (int j1 = 0; j1 < modMeta.length; j1++) {
/*     */           
/* 570 */           if (metadata == modMeta[j1]) {
/*     */             
/* 572 */             grabable = false;
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     }
/* 578 */     return grabable;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean shootPortal(md living, um is, int key) {
/* 583 */     qx player = null;
/* 584 */     if (living instanceof qx)
/*     */     {
/* 586 */       player = (qx)living;
/*     */     }
/* 588 */     if (PortalGun.proxy.tickHandlerServer.getGrabbed(living) != null) {
/*     */       
/* 590 */       if (key == 1) {
/*     */         
/* 592 */         lq grabbed = PortalGun.proxy.tickHandlerServer.getGrabbed(living);
/* 593 */         double d = living.t - grabbed.t;
/*     */         double d1;
/* 595 */         for (d1 = living.v - grabbed.v; d * d + d1 * d1 < 1.0E-4D; d1 = (Math.random() - Math.random()) * 0.01D)
/*     */         {
/* 597 */           d = (Math.random() - Math.random()) * 0.01D;
/*     */         }
/*     */         
/* 600 */         grabbed.am = true;
/* 601 */         float f = ke.a(d * d + d1 * d1);
/* 602 */         float f1 = 0.4F;
/* 603 */         grabbed.w -= 0.5D * d / f * f1;
/* 604 */         grabbed.x += 0.5D * ((grabbed instanceof md) ? 0.6D : 0.4000000059604645D);
/* 605 */         grabbed.y -= 0.5D * d1 / f * f1;
/*     */       } 
/* 607 */       PortalGun.proxy.tickHandlerServer.setGrabbed(living, null);
/* 608 */       if ((player != null) ? (player.bT() != null && player.bT().b() instanceof portalgun.common.item.ItemPortalGun) : (living.bD() != null && living.bD().b() instanceof portalgun.common.item.ItemPortalGun))
/*     */       {
/* 610 */         living.p.a((lq)living, "pg.object_use_stop_", 0.3F, 1.0F);
/*     */       }
/*     */     }
/* 613 */     else if (is != null && ((is.j() < 5 && is.b() instanceof portalgun.common.item.ItemPortalGun) || (is.j() == 5 && (key != 1 || !(is.b() instanceof portalgun.common.item.ItemPortalGunOrange)) && (key != 2 || !(is.b() instanceof portalgun.common.item.ItemPortalGunBlue))))) {
/*     */       
/* 615 */       if (player != null && PortalGun.getSettings("portalGunFuel") == 1 && !player.cc.d && !player.p.L().b("keepInventory")) {
/*     */         
/* 617 */         boolean customFuel = (PortalGun.getSettings("customFuel") == 1);
/* 618 */         if (!consumeInventoryItem(player.bI, customFuel ? PortalGun.getSettings("customFuelId") : PortalGun.itemDust.cg, customFuel ? PortalGun.getSettings("customFuelMetadata") : 0, customFuel ? PortalGun.getSettings("customFuelAmount") : 1)) {
/*     */           
/* 620 */           player.p.a((lq)player, "pg.wpn_portal_reset_", 0.3F, 1.0F);
/* 621 */           return false;
/*     */         } 
/* 623 */         player.bI.d();
/*     */       } 
/* 625 */       if (isLookingAtMoon(living.p, living, 0.0F))
/*     */       {
/* 627 */         if (PortalGun.getSettings("enableMoonPortals") != 1) {
/*     */           
/* 629 */           if (player != null)
/*     */           {
/* 631 */             player.b("Server has disabled shooting portals on the moon");
/*     */           }
/*     */         }
/*     */         else {
/*     */           
/* 636 */           spawnMoonPortal(player.p, key, false, PortalGun.getOwnerName(living, (player != null) ? player.bI.c : 0));
/*     */         } 
/*     */       }
/*     */       
/* 640 */       EntityPortalBall ball = new EntityPortalBall(living.p, (lq)living, key, PortalGun.getOwnerName(living, (player != null) ? player.bI.c : 0));
/* 641 */       living.p.d((lq)ball);
/*     */       
/* 643 */       if (key == 1) {
/*     */         
/* 645 */         if (is.b() instanceof portalgun.common.item.ItemPortalGunOrange && is.j() != 5)
/*     */         {
/* 647 */           if (player != null) {
/*     */             
/* 649 */             um is1 = new um(PortalGun.itemPGBlue, 1, player.bT().j());
/* 650 */             is1.d(player.bI.a[player.bI.c].p());
/* 651 */             player.bI.a[player.bI.c] = is1;
/*     */           }
/*     */           else {
/*     */             
/* 655 */             um is1 = new um(PortalGun.itemPGBlue, 1, living.bD().j());
/* 656 */             is1.d(living.bD().p());
/* 657 */             living.b(0, is1);
/*     */           } 
/*     */         }
/* 660 */         living.p.a((lq)living, "pg.wpn_portal_gun_fire_b", 0.3F, 1.0F);
/*     */       }
/*     */       else {
/*     */         
/* 664 */         if (is.b() instanceof portalgun.common.item.ItemPortalGunBlue && is.j() != 5)
/*     */         {
/* 666 */           if (player != null) {
/*     */             
/* 668 */             player.bI.a[player.bI.c] = new um(PortalGun.itemPGOrange, 1, player.bT().j());
/*     */           }
/*     */           else {
/*     */             
/* 672 */             living.b(0, new um(PortalGun.itemPGOrange, 1, living.bD().j()));
/*     */           } 
/*     */         }
/* 675 */         living.p.a((lq)living, "pg.wpn_portal_gun_fire_r", 0.3F, 1.0F);
/*     */       } 
/*     */     } 
/* 678 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void forceJump(md ent) {
/*     */     try {
/* 685 */       Class<?> entClass = ent.getClass();
/* 686 */       if (ObfuscationReflectionHelper.obfuscation)
/*     */       {
/* 688 */         Method m = entClass.getDeclaredMethod("bi", new Class[0]);
/* 689 */         m.setAccessible(true);
/* 690 */         m.invoke(ent, (Object[])null);
/*     */       }
/*     */       else
/*     */       {
/* 694 */         Method m = entClass.getDeclaredMethod("jump", new Class[0]);
/* 695 */         m.setAccessible(true);
/* 696 */         m.invoke(ent, (Object[])null);
/*     */       }
/*     */     
/*     */     }
/* 700 */     catch (NoSuchMethodException e) {
/*     */       
/* 702 */       ent.x = 0.41999998688697815D;
/*     */       
/* 704 */       if (ent.a(ll.j))
/*     */       {
/* 706 */         ent.x += ((ent.b(ll.j).c() + 1) * 0.1F);
/*     */       }
/*     */       
/* 709 */       if (ent.ai()) {
/*     */         
/* 711 */         float var1 = ent.z * 0.017453292F;
/* 712 */         ent.w -= (ke.a(var1) * 0.2F);
/* 713 */         ent.y += (ke.b(var1) * 0.2F);
/*     */       } 
/*     */       
/* 716 */       ent.am = true;
/* 717 */       ForgeHooks.onLivingJump(ent);
/*     */     }
/* 719 */     catch (Exception e) {
/*     */       
/* 721 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getDeathSound(md ent) {
/* 727 */     String s = "";
/*     */     
/*     */     try {
/* 730 */       Class<?> entClass = ent.getClass();
/* 731 */       if (ObfuscationReflectionHelper.obfuscation)
/*     */       {
/* 733 */         Method m = entClass.getDeclaredMethod("ba", new Class[0]);
/* 734 */         m.setAccessible(true);
/* 735 */         s = (String)m.invoke(ent, (Object[])null);
/*     */       }
/*     */       else
/*     */       {
/* 739 */         Method m = entClass.getDeclaredMethod("getDeathSound", new Class[0]);
/* 740 */         m.setAccessible(true);
/* 741 */         s = (String)m.invoke(ent, (Object[])null);
/*     */       }
/*     */     
/* 744 */     } catch (Exception e) {}
/*     */     
/* 746 */     return s;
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean holdingPortalGun(qx player) {
/* 768 */     um is = player.bT();
/* 769 */     if (is != null && is.b() instanceof portalgun.common.item.ItemPortalGun)
/*     */     {
/* 771 */       return true;
/*     */     }
/* 773 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean holdingPotatoGun(qx player) {
/* 778 */     um is = player.bT();
/* 779 */     if (is != null && is.b() instanceof portalgun.common.item.ItemPortalGun && is.j() == 4)
/*     */     {
/* 781 */       return true;
/*     */     }
/* 783 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isEntityWearingLFB(lq ent) {
/* 788 */     if (ent instanceof qx) {
/*     */       
/* 790 */       qx player = (qx)ent;
/* 791 */       um ar0 = player.bI.b[0];
/* 792 */       if (ar0 != null && ar0.c == PortalGun.itemLFBs.cg)
/*     */       {
/* 794 */         return true;
/*     */       }
/*     */     }
/* 797 */     else if (ent instanceof qr) {
/*     */       
/* 799 */       qr zombie = (qr)ent;
/* 800 */       um ar0 = zombie.q(0);
/* 801 */       if (ar0 != null && ar0.c == PortalGun.itemLFBs.cg)
/*     */       {
/* 803 */         return true;
/*     */       }
/*     */     } 
/* 806 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/EntityHelper.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */