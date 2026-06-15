/*     */ package portalgun.common.tileentity;
/*     */ 
/*     */ import agb;
/*     */ import anq;
/*     */ import bq;
/*     */ import ce;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import cpw.mods.fml.common.network.Player;
/*     */ import da;
/*     */ import eg;
/*     */ import ev;
/*     */ import fh;
/*     */ import iq;
/*     */ import java.util.ArrayList;
/*     */ import ke;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityTurret;
/*     */ import pw;
/*     */ import px;
/*     */ import um;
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
/*     */ public class TileEntityAFP
/*     */   extends anq
/*     */ {
/*  39 */   public int set = 1;
/*  40 */   public int type = 1;
/*  41 */   public int sideOn = 1;
/*     */   
/*  43 */   public int launchingTimer = 0;
/*     */   
/*  45 */   public double strHori = 3.0D;
/*  46 */   public double strVert = 3.0D;
/*     */   
/*     */   public boolean setup = false;
/*     */   
/*     */   public boolean top = false;
/*     */   
/*     */   public boolean readNBT = true;
/*     */   public boolean needsPower = false;
/*  54 */   public bq nbt = null;
/*  55 */   public TileEntityAFP pair = null;
/*     */   
/*  57 */   public ArrayList launchedEnts = new ArrayList();
/*     */ 
/*     */ 
/*     */   
/*     */   public void setPosition(lq entity, double d, double d1, double d2) {
/*  62 */     if (entity == null) {
/*     */       return;
/*     */     }
/*     */     
/*  66 */     if (entity.n != null) {
/*     */       
/*  68 */       entity.n.T = entity.n.q = entity.n.t = entity.n.t - entity.t + d;
/*  69 */       entity.n.U = entity.n.r = entity.n.u = entity.n.u - entity.u + d1;
/*  70 */       entity.n.V = entity.n.s = entity.n.v = entity.n.v - entity.v + d2;
/*  71 */       entity.n.b(entity.n.t, entity.n.u, entity.n.v);
/*     */     } 
/*  73 */     entity.T = entity.q = entity.t = d;
/*  74 */     entity.U = entity.r = entity.u = d1;
/*  75 */     entity.V = entity.s = entity.v = d2;
/*  76 */     entity.b(d, d1, d2);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setRotation(lq entity, float f, float f1) {
/*  81 */     if (entity == null) {
/*     */       return;
/*     */     }
/*     */     
/*  85 */     if (entity instanceof EntityTurret) {
/*     */       
/*  87 */       EntityTurret turret = (EntityTurret)entity;
/*  88 */       float f2 = turret.aw - entity.z;
/*  89 */       turret.updateRenderYaw(f);
/*  90 */       turret.ax = f;
/*  91 */       entity.z = turret.aw - f2;
/*  92 */       entity.B = turret.aw - f2;
/*     */     } 
/*  94 */     if (entity.n != null) {
/*     */       
/*  96 */       float mountYawDiff = entity.n.z - entity.z;
/*  97 */       entity.n.B = (f + mountYawDiff) % 360.0F;
/*  98 */       entity.n.z = (f + mountYawDiff) % 360.0F;
/*     */     } 
/* 100 */     entity.B = f % 360.0F;
/* 101 */     entity.C = f1 % 360.0F;
/* 102 */     entity.z = f % 360.0F;
/* 103 */     entity.A = f1 % 360.0F;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setupType(int pset, int side, int yawDir, boolean isTop, TileEntityAFP afp) {
/* 108 */     this.set = pset;
/* 109 */     this.top = isTop;
/* 110 */     this.sideOn = side;
/* 111 */     this.pair = afp;
/* 112 */     if (side <= 1) {
/*     */       
/* 114 */       this.type = Math.abs(yawDir - 4);
/*     */     }
/*     */     else {
/*     */       
/* 118 */       switch (side) {
/*     */ 
/*     */         
/*     */         case 2:
/* 122 */           this.type = 3;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 3:
/* 127 */           this.type = 1;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 4:
/* 132 */           this.type = 2;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 5:
/* 137 */           this.type = 4;
/*     */           break;
/*     */       } 
/*     */     
/*     */     } 
/* 142 */     this.setup = true;
/* 143 */     this.readNBT = false;
/*     */   }
/*     */ 
/*     */   
/*     */   public int getBB(int i, boolean start) {
/* 148 */     if (start) {
/*     */       
/* 150 */       switch (this.set) {
/*     */ 
/*     */         
/*     */         case 0:
/* 154 */           switch (i) {
/*     */             case 0:
/* 156 */               return this.l;
/* 157 */             case 1: return this.m - 4;
/* 158 */             case 2: return this.n;
/*     */           } 
/*     */         
/*     */         
/*     */         case 1:
/* 163 */           switch (i) {
/*     */             case 0:
/* 165 */               return this.l;
/* 166 */             case 1: return this.m;
/* 167 */             case 2: return this.n;
/*     */           } 
/*     */         
/*     */         
/*     */         case 2:
/* 172 */           if (i == 1) return this.m; 
/* 173 */           switch (this.type) {
/*     */             case 1:
/* 175 */               return (i == 0) ? this.l : this.n;
/* 176 */             case 2: return (i == 0) ? (this.l - 4) : this.n;
/* 177 */             case 3: return (i == 0) ? this.l : (this.n - 4);
/* 178 */             case 4: return (i == 0) ? this.l : this.n;
/*     */           } 
/*     */           
/*     */           break;
/*     */       } 
/*     */     
/*     */     } else {
/* 185 */       switch (this.set) {
/*     */ 
/*     */         
/*     */         case 0:
/* 189 */           switch (i) {
/*     */             case 0:
/* 191 */               return this.l + 1;
/* 192 */             case 1: return this.m + 1;
/* 193 */             case 2: return this.n + 1;
/*     */           } 
/*     */         
/*     */         
/*     */         case 1:
/* 198 */           switch (i) {
/*     */             case 0:
/* 200 */               return this.l + 1;
/* 201 */             case 1: return this.m + 5;
/* 202 */             case 2: return this.n + 1;
/*     */           } 
/*     */         
/*     */         
/*     */         case 2:
/* 207 */           if (i == 1) return this.m + 1; 
/* 208 */           switch (this.type) {
/*     */             case 1:
/* 210 */               return (i == 0) ? (this.l + 1) : (this.n + 5);
/* 211 */             case 2: return (i == 0) ? (this.l + 1) : (this.n + 1);
/* 212 */             case 3: return (i == 0) ? (this.l + 1) : (this.n + 1);
/* 213 */             case 4: return (i == 0) ? (this.l + 5) : (this.n + 1);
/*     */           } 
/*     */           break;
/*     */       } 
/*     */     } 
/* 218 */     return this.l;
/*     */   }
/*     */ 
/*     */   
/*     */   public void remove() {
/* 223 */     if (this.setup) {
/*     */       
/* 225 */       this.setup = false;
/* 226 */       if (this.pair != null) {
/*     */         
/* 228 */         this.pair.setup = false;
/* 229 */         if (this.k.a(this.pair.l, this.pair.m, this.pair.n) == PortalGun.blockMulti.cm && this.k.h(this.pair.l, this.pair.m, this.pair.n) == 15 && this.k.q(this.pair.l, this.pair.m, this.pair.n) == this.pair)
/*     */         {
/* 231 */           this.k.e(this.pair.l, this.pair.m, this.pair.n, 0);
/*     */         }
/*     */         
/* 234 */         if (!this.k.J) {
/*     */           
/* 236 */           float f = 0.5F;
/* 237 */           double d = (this.k.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 238 */           double d1 = (this.k.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 239 */           double d2 = (this.k.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 240 */           px entityitem = new px(this.k, this.l + d, this.m + d1, this.n + d2, new um(PortalGun.itemAFP, 1));
/* 241 */           entityitem.c = 10;
/* 242 */           this.k.d((lq)entityitem);
/*     */         } 
/*     */       } 
/* 245 */       if (this.k.a(this.l, this.m, this.n) == PortalGun.blockMulti.cm && this.k.h(this.l, this.m, this.n) == 15 && this.k.q(this.l, this.m, this.n) == this)
/*     */       {
/* 247 */         this.k.e(this.l, this.m, this.n, 0);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void g() {
/* 254 */     if (this.readNBT) {
/*     */       
/* 256 */       this.readNBT = false;
/* 257 */       if (this.nbt != null) {
/*     */         
/* 259 */         anq te = this.k.q(this.nbt.e("pairX"), this.nbt.e("pairY"), this.nbt.e("pairZ"));
/* 260 */         if (te != null && te instanceof TileEntityAFP) {
/*     */           
/* 262 */           this.pair = (TileEntityAFP)te;
/* 263 */           this.pair.pair = this;
/*     */         }
/*     */         else {
/*     */           
/* 267 */           remove();
/*     */         } 
/*     */       } 
/* 270 */       this.k.i(this.l, this.m, this.n);
/*     */     } 
/* 272 */     if (!this.k.J && (!this.setup || this.pair == null))
/*     */     {
/* 274 */       remove();
/*     */     }
/* 276 */     if (this.launchingTimer > 0) {
/*     */       
/* 278 */       this.launchingTimer--;
/* 279 */       if (this.launchingTimer == 0)
/*     */       {
/* 281 */         this.k.i(this.l, this.m, this.n);
/*     */       }
/*     */     } 
/* 284 */     for (int i = this.launchedEnts.size() - 1; i >= 0; i--) {
/*     */       
/* 286 */       lq ent = this.launchedEnts.get(i);
/* 287 */       if (ent.x <= 0.0D || ent.L || ent.H) {
/*     */         
/* 289 */         ent.S = 0.0F;
/* 290 */         this.launchedEnts.remove(i);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void launchEntity(lq entity) {
/* 297 */     if (entity instanceof portalgun.common.entity.EntityPortalBall || entity instanceof portalgun.common.entity.EntityPedestal || entity instanceof mg || entity instanceof mc || PortalGun.isGrabbed(entity)) {
/*     */       return;
/*     */     }
/*     */     
/* 301 */     if (this.needsPower && !isPowered() && this.pair != null && !this.pair.isPowered()) {
/*     */       return;
/*     */     }
/*     */     
/* 305 */     if (isSuitable(entity))
/*     */     {
/* 307 */       if (entity.E && this.set >= 1) {
/*     */         
/* 309 */         entity.E = false;
/* 310 */         entity.am = true;
/* 311 */         setPosition(entity, entity.t, entity.u + ((this.set == 1) ? 0.12D : 0.3501D), entity.v);
/*     */       }
/*     */       else {
/*     */         
/* 315 */         if (!(entity instanceof qx) || !this.k.J) {
/*     */           
/* 317 */           double motion = (entity instanceof md) ? (1.0D * this.strHori) : (0.33D * this.strHori);
/* 318 */           double motionY = (entity instanceof md) ? (0.5D * this.strVert) : (0.36D * this.strVert);
/* 319 */           motion *= 0.98D;
/* 320 */           if (this.type == 1) {
/*     */             
/* 322 */             entity.w = 0.0D;
/* 323 */             entity.y = (this.set == 2) ? motion : -motion;
/* 324 */             entity.x = (this.set == 0) ? -motionY : motionY;
/*     */           }
/* 326 */           else if (this.type == 2) {
/*     */             
/* 328 */             entity.w = -motion;
/* 329 */             entity.y = 0.0D;
/* 330 */             entity.x = (this.set == 0) ? -motionY : motionY;
/*     */           }
/* 332 */           else if (this.type == 3) {
/*     */             
/* 334 */             entity.w = 0.0D;
/* 335 */             entity.y = (this.set == 2) ? -motion : motion;
/* 336 */             entity.x = (this.set == 0) ? -motionY : motionY;
/*     */           }
/* 338 */           else if (this.type == 4) {
/*     */             
/* 340 */             entity.w = motion;
/* 341 */             entity.y = 0.0D;
/* 342 */             entity.x = (this.set == 0) ? -motionY : motionY;
/*     */           } 
/* 344 */           this.k.a((this.l + 0.5F), (this.m + 0.5F), (this.n + 0.5F), "pg.afp_launch", 0.5F, 1.0F);
/*     */         } 
/*     */         
/* 347 */         if (entity instanceof EntityTurret && this.set >= 1) {
/*     */           
/* 349 */           EntityTurret turret = (EntityTurret)entity;
/* 350 */           turret.launched = true;
/*     */         } 
/* 352 */         if (entity instanceof pw) {
/*     */           
/* 354 */           pw sandEnt = (pw)entity;
/* 355 */           sandEnt.c = 2;
/*     */         } 
/* 357 */         if (entity instanceof iq)
/*     */         {
/* 359 */           if (!this.launchedEnts.contains(entity) && this.pair != null && !this.pair.launchedEnts.contains(entity)) {
/*     */             
/* 361 */             iq player = (iq)entity;
/* 362 */             if (this.set == 2) {
/*     */               
/* 364 */               player.a.a(this.l + 0.5D, player.u, this.n + 0.5D, player.z, player.A);
/*     */             }
/*     */             else {
/*     */               
/* 368 */               player.a.a(player.t, player.u, player.v, player.z, player.A);
/*     */             } 
/* 370 */             player.a.b((eg)new ev(player.k, player.w, player.x, player.y));
/*     */             
/* 372 */             PacketDispatcher.sendPacketToPlayer((eg)new da((short)PortalGun.getNetId(), (short)1, new byte[0]), (Player)player);
/*     */           } 
/*     */         }
/* 375 */         this.launchingTimer = 40;
/* 376 */         this.k.i(this.l, this.m, this.n);
/* 377 */         if (this.pair != null) {
/*     */           
/* 379 */           this.pair.launchingTimer = 40;
/* 380 */           this.k.i(this.pair.l, this.pair.m, this.pair.n);
/* 381 */           if (!this.launchedEnts.contains(entity) && !this.pair.launchedEnts.contains(entity))
/*     */           {
/* 383 */             this.launchedEnts.add(entity);
/*     */           }
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isSuitable(lq entity) {
/* 392 */     double distX = (entity.D.a + entity.D.d) / 2.0D - this.l + 0.5D;
/* 393 */     double distZ = (entity.D.c + entity.D.f) / 2.0D - this.n + 0.5D;
/* 394 */     double centerX = Math.abs(distX);
/* 395 */     double centerZ = Math.abs(distZ);
/* 396 */     double centerXZ = (centerX + centerZ) / 2.0D;
/*     */     
/* 398 */     if (this.set == 0) {
/*     */       
/* 400 */       if ((centerXZ < 0.45D && getBB(1, false) - entity.D.e == 0.0D) || (centerXZ < 0.45D && entity.x > getBB(1, false) - entity.D.e && entity.x > 0.0D))
/*     */       {
/* 402 */         return true;
/*     */       }
/*     */     }
/* 405 */     else if (this.set == 1) {
/*     */       
/* 407 */       if ((centerXZ < 0.45D && entity.D.b - this.m <= 0.15D) || (centerXZ < 0.45D && entity.x < this.m - entity.D.b && entity.x < 0.0D))
/*     */       {
/* 409 */         return true;
/*     */       }
/*     */     }
/* 412 */     else if (this.set == 2) {
/*     */       
/* 414 */       if (this.type == 1) {
/*     */         
/* 416 */         if ((centerX < 0.45D && this.n - entity.D.c == 0.0D) || (centerX < 0.45D && 2.0D * entity.y < this.n - entity.D.c))
/*     */         {
/* 418 */           if (this.m <= ((this.pair != null) ? this.pair.m : (this.top ? (this.m - 1) : this.m)) || entity.D.e - getBB(1, false) >= 0.15D) { if (this.m < ((this.pair != null) ? this.pair.m : (!this.top ? (this.m + 1) : this.m)) && entity.D.b - getBB(1, true) > -0.15D)
/*     */             {
/* 420 */               return true; }  } else { return true; }
/*     */ 
/*     */         
/*     */         }
/* 424 */       } else if (this.type == 2) {
/*     */         
/* 426 */         if ((centerZ < 0.45D && getBB(0, false) - entity.D.d == 0.0D) || (centerZ < 0.45D && 2.0D * entity.w > getBB(0, false) - entity.D.d))
/*     */         {
/* 428 */           if (this.m <= ((this.pair != null) ? this.pair.m : (this.top ? (this.m - 1) : this.m)) || entity.D.e - getBB(1, false) >= 0.15D) { if (this.m < ((this.pair != null) ? this.pair.m : (!this.top ? (this.m + 1) : this.m)) && entity.D.b - getBB(1, true) > -0.15D)
/*     */             {
/* 430 */               return true; }  } else { return true; }
/*     */ 
/*     */         
/*     */         }
/* 434 */       } else if (this.type == 3) {
/*     */         
/* 436 */         if ((centerX < 0.45D && getBB(2, false) - entity.D.f == 0.0D) || (centerX < 0.45D && 2.0D * entity.y > getBB(2, false) - entity.D.f))
/*     */         {
/* 438 */           if (this.m <= ((this.pair != null) ? this.pair.m : (this.top ? (this.m - 1) : this.m)) || entity.D.e - getBB(1, false) >= 0.15D) { if (this.m < ((this.pair != null) ? this.pair.m : (!this.top ? (this.m + 1) : this.m)) && entity.D.b - getBB(1, true) > -0.15D)
/*     */             {
/* 440 */               return true; }  } else { return true; }
/*     */ 
/*     */         
/*     */         }
/* 444 */       } else if (this.type == 4) {
/*     */         
/* 446 */         if ((centerZ < 0.45D && this.l - entity.D.a == 0.0D) || (centerZ < 0.45D && 2.0D * entity.w < this.l - entity.D.a))
/*     */         {
/* 448 */           if (this.m <= ((this.pair != null) ? this.pair.m : (this.top ? (this.m - 1) : this.m)) || entity.D.e - getBB(1, false) >= 0.15D) { if (this.m < ((this.pair != null) ? this.pair.m : (!this.top ? (this.m + 1) : this.m)) && entity.D.b - getBB(1, true) > -0.15D)
/*     */             {
/* 450 */               return true; }  } else { return true; }
/*     */         
/*     */         }
/*     */       } 
/*     */     } 
/* 455 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public double getXCenter() {
/* 460 */     if (this.set == 2) {
/*     */       
/* 462 */       if (this.type == 2)
/*     */       {
/* 464 */         return 0.95D;
/*     */       }
/* 466 */       if (this.type == 4)
/*     */       {
/* 468 */         return 0.05D;
/*     */       }
/*     */     } 
/* 471 */     return 0.5D;
/*     */   }
/*     */ 
/*     */   
/*     */   public double getYCenter() {
/* 476 */     if (this.set == 0)
/*     */     {
/* 478 */       return 0.95D;
/*     */     }
/* 480 */     if (this.set == 1)
/*     */     {
/* 482 */       return 0.05D;
/*     */     }
/* 484 */     return 0.5D;
/*     */   }
/*     */ 
/*     */   
/*     */   public double getZCenter() {
/* 489 */     if (this.set == 2) {
/*     */       
/* 491 */       if (this.type == 1)
/*     */       {
/* 493 */         return 0.05D;
/*     */       }
/* 495 */       if (this.type == 3)
/*     */       {
/* 497 */         return 0.95D;
/*     */       }
/*     */     } 
/* 500 */     return 0.5D;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isPowered() {
/* 505 */     return this.k.B(this.l, this.m, this.n);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canStay() {
/* 510 */     int i = this.l;
/* 511 */     int j = this.m;
/* 512 */     int k = this.n;
/*     */     
/* 514 */     if (this.k.g(i, j, k) != agb.i && this.k.g(i, j, k) != agb.h) {
/*     */       int ii;
/* 516 */       switch (this.sideOn) {
/*     */         case 0:
/* 518 */           return this.k.s(i, j + 1, k);
/*     */         
/*     */         case 1:
/* 521 */           for (ii = 0; ii < this.k.e.size(); ii++) {
/*     */             
/* 523 */             lq entity = this.k.e.get(ii);
/* 524 */             if (entity instanceof portalgun.common.entity.EntityPedestal && entity.S()) {
/*     */ 
/*     */ 
/*     */               
/* 528 */               float f = (float)(i + 0.5D - entity.t);
/* 529 */               float f1 = (float)(j - entity.u);
/* 530 */               float f2 = (float)(k + 0.5D - entity.v);
/* 531 */               float f3 = ke.c(f * f + f1 * f1 + f2 * f2);
/* 532 */               if (f3 < 0.4F)
/*     */               {
/* 534 */                 return false; } 
/*     */             } 
/*     */           } 
/* 537 */           return this.k.s(i, j - 1, k);
/*     */         case 2:
/* 539 */           return this.k.s(i, j, k + 1);
/* 540 */         case 3: return this.k.s(i, j, k - 1);
/* 541 */         case 4: return this.k.s(i + 1, j, k);
/* 542 */         case 5: return this.k.s(i - 1, j, k);
/*     */       } 
/*     */     } 
/* 545 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onDataPacket(ce net, fh pkt) {
/* 551 */     a(pkt.e);
/* 552 */     this.readNBT = true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public eg l() {
/* 558 */     bq tag = new bq();
/* 559 */     b(tag);
/* 560 */     return (eg)new fh(this.l, this.m, this.n, 0, tag);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void b(bq tag) {
/* 566 */     super.b(tag);
/* 567 */     tag.a("set", this.set);
/* 568 */     tag.a("type", this.type);
/* 569 */     tag.a("sideOn", this.sideOn);
/*     */     
/* 571 */     tag.a("strHori", this.strHori);
/* 572 */     tag.a("strVert", this.strVert);
/*     */     
/* 574 */     tag.a("launchingTimer", this.launchingTimer);
/*     */     
/* 576 */     tag.a("setup", (byte)(this.setup ? 1 : 0));
/* 577 */     tag.a("top", (byte)(this.top ? 1 : 0));
/*     */     
/* 579 */     tag.a("needsPower", (byte)(this.needsPower ? 1 : 0));
/*     */     
/* 581 */     if (this.pair != null && this.pair instanceof TileEntityAFP) {
/*     */       
/* 583 */       tag.a("pairX", this.pair.l);
/* 584 */       tag.a("pairY", this.pair.m);
/* 585 */       tag.a("pairZ", this.pair.n);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(bq tag) {
/* 592 */     super.a(tag);
/* 593 */     this.set = tag.e("set");
/* 594 */     this.type = tag.e("type");
/* 595 */     this.sideOn = tag.e("sideOn");
/*     */     
/* 597 */     this.strHori = tag.h("strHori");
/* 598 */     this.strVert = tag.h("strVert");
/*     */     
/* 600 */     this.launchingTimer = tag.e("launchingTimer");
/*     */     
/* 602 */     this.setup = (tag.c("setup") == 1);
/* 603 */     this.top = (tag.c("top") == 1);
/*     */     
/* 605 */     this.needsPower = (tag.c("needsPower") == 1);
/*     */     
/* 607 */     this.nbt = tag;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/tileentity/TileEntityAFP.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */