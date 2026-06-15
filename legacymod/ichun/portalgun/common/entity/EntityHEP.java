/*     */ package portalgun.common.entity;
/*     */ 
/*     */ import amj;
/*     */ import anq;
/*     */ import anw;
/*     */ import anz;
/*     */ import aob;
/*     */ import bn;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import cpw.mods.fml.common.network.Player;
/*     */ import eg;
/*     */ import ev;
/*     */ import iq;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import ke;
/*     */ import lh;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraftforge.common.ForgeDirection;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.core.EntityHelper;
/*     */ import portalgun.common.tileentity.TileEntityHEP;
/*     */ import xv;
/*     */ 
/*     */ public class EntityHEP extends lq {
/*     */   public int expTimer;
/*     */   public int soundTick;
/*     */   public int liveTime;
/*     */   public short curSound;
/*     */   
/*     */   public EntityHEP(xv world) {
/*  34 */     super(world);
/*  35 */     a(0.4F, 0.4F);
/*  36 */     this.O = 0.0F;
/*  37 */     this.l = 10.0D;
/*  38 */     this.m = true;
/*  39 */     this.al = true;
/*     */     
/*  41 */     setBounced(0);
/*  42 */     this.expTimer = 0;
/*  43 */     this.soundTick = 0;
/*  44 */     this.liveTime = 0;
/*     */     
/*  46 */     this.curSound = 1;
/*     */     
/*  48 */     this.firstUpdate = true;
/*     */     
/*  50 */     this.hep = null;
/*  51 */     this.nbt = null;
/*     */     
/*  53 */     this.hitList = new ArrayList();
/*     */   }
/*     */   public boolean firstUpdate; public TileEntityHEP hep; public bq nbt; public List hitList;
/*     */   
/*     */   public EntityHEP(xv world, double d, double d1, double d2) {
/*  58 */     this(world);
/*  59 */     b(d, d1, d2);
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityHEP(xv world, TileEntityHEP hepTE) {
/*  64 */     this(world);
/*  65 */     this.hep = hepTE;
/*     */     
/*  67 */     double motion = 0.2751D;
/*     */     
/*  69 */     b((this.hep.sideOn == 4) ? (this.hep.l - 0.001D) : ((this.hep.sideOn == 5) ? (this.hep.l + 1.001D) : (this.hep.l + 0.5D)), (this.hep.sideOn == 0) ? (this.hep.m - 0.001D) : ((this.hep.sideOn == 1) ? (this.hep.m + 1.001D) : (this.hep.m + 0.5D)), (this.hep.sideOn == 2) ? (this.hep.n - 0.001D) : ((this.hep.sideOn == 3) ? (this.hep.n + 1.001D) : (this.hep.n + 0.5D)));
/*  70 */     setVelocity(this, (this.hep.sideOn == 4) ? -motion : ((this.hep.sideOn == 5) ? motion : 0.0D), (this.hep.sideOn == 0) ? -motion : ((this.hep.sideOn == 1) ? motion : 0.0D), (this.hep.sideOn == 2) ? -motion : ((this.hep.sideOn == 3) ? motion : 0.0D));
/*     */   }
/*     */ 
/*     */   
/*     */   public void setVelocity(lq entity, double d, double d1, double d2) {
/*  75 */     if (entity == null) {
/*     */       return;
/*     */     }
/*     */     
/*  79 */     entity.w = d;
/*  80 */     entity.x = d1;
/*  81 */     entity.y = d2;
/*     */   }
/*     */ 
/*     */   
/*     */   protected void a() {
/*  86 */     this.ag.a(16, Integer.valueOf(0));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getBounced() {
/*  91 */     return this.ag.c(16);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setBounced(int i) {
/*  96 */     this.ag.b(16, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean L() {
/* 101 */     return !this.L;
/*     */   }
/*     */ 
/*     */   
/*     */   public void j_() {
/* 106 */     if (this.firstUpdate) {
/*     */       
/* 108 */       this.firstUpdate = false;
/* 109 */       if (this.nbt != null) {
/*     */         
/* 111 */         anq te = this.p.q(this.nbt.e("hepX"), this.nbt.e("hepY"), this.nbt.e("hepZ"));
/* 112 */         if (te != null && te instanceof TileEntityHEP && !((TileEntityHEP)te).isCatcher)
/*     */         {
/* 114 */           this.hep = (TileEntityHEP)te;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 119 */     super.j_();
/* 120 */     aob vec3d = this.p.S().a(this.t, this.u, this.v);
/* 121 */     aob vec3d1 = this.p.S().a(this.t + this.w, this.u + this.x, this.v + this.y);
/* 122 */     anz movingobjectposition = this.p.a(vec3d, vec3d1, false, true);
/* 123 */     vec3d = this.p.S().a(this.t, this.u, this.v);
/* 124 */     vec3d1 = this.p.S().a(this.t + this.w, this.u + this.x, this.v + this.y);
/* 125 */     if (movingobjectposition != null)
/*     */     {
/* 127 */       vec3d1 = this.p.S().a(movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e);
/*     */     }
/* 129 */     lq entity = null;
/* 130 */     List<lq> list = this.p.b(this, this.D.a(this.w, this.x, this.y).b(1.0D, 1.0D, 1.0D));
/* 131 */     double d = 0.0D;
/* 132 */     for (int j = 0; j < list.size(); j++) {
/*     */       
/* 134 */       lq entity1 = list.get(j);
/* 135 */       if (entity1.L() && !(entity1 instanceof px) && !(entity1 instanceof qz) && !(entity1 instanceof EntityPedestal)) {
/*     */ 
/*     */ 
/*     */         
/* 139 */         float f2 = 0.3F;
/* 140 */         anw axisalignedbb = entity1.D.b(f2, f2, f2);
/* 141 */         anz movingobjectposition1 = axisalignedbb.a(vec3d, vec3d1);
/* 142 */         if (movingobjectposition1 != null) {
/*     */ 
/*     */ 
/*     */           
/* 146 */           double d1 = vec3d.d(movingobjectposition1.f);
/* 147 */           if (d1 < d || d == 0.0D)
/*     */           
/* 149 */           { entity = entity1;
/* 150 */             d = d1; } 
/*     */         } 
/*     */       } 
/* 153 */     }  if (entity != null)
/*     */     {
/* 155 */       movingobjectposition = new anz(entity);
/*     */     }
/* 157 */     if (movingobjectposition != null)
/*     */     {
/* 159 */       if (movingobjectposition.g != null) {
/*     */         
/* 161 */         if (movingobjectposition.g instanceof md && !this.p.J) {
/*     */           
/* 163 */           md entityliving = (md)movingobjectposition.g;
/* 164 */           if (entityliving instanceof EntityTurret) {
/*     */             
/* 166 */             if (!PortalGun.isGrabbed((lq)entityliving))
/*     */             {
/* 168 */               EntityTurret ept = (EntityTurret)entityliving;
/* 169 */               ept.C();
/*     */             }
/*     */             else
/*     */             {
/* 173 */               this.w *= -1.0D;
/* 174 */               this.x *= -1.0D;
/* 175 */               this.y *= -1.0D;
/* 176 */               setBounced(getBounced() + 1);
/* 177 */               this.p.a(this, "pg.energy_bounce", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/*     */             
/*     */             }
/*     */           
/*     */           }
/* 182 */           else if (PortalGun.getSettings("hepMode") == 1 || PortalGun.getSettings("hepMode") == 2) {
/*     */             
/* 184 */             if (movingobjectposition.g instanceof iq) {
/*     */               
/* 186 */               if (PortalGun.getSettings("hepMode") == 1)
/*     */               {
/* 188 */                 iq player = (iq)entityliving;
/* 189 */                 this.p.a((lq)player, EntityHelper.getDeathSound((md)player), 0.8F, 1.0F);
/* 190 */                 player.j(1);
/* 191 */                 if (bn.a().c().equalsIgnoreCase("en_US")) {
/*     */                   
/* 193 */                   String s = lh.g.q;
/* 194 */                   lh.g.q = "hep";
/* 195 */                   player.a(lh.g, 20);
/* 196 */                   lh.g.q = s;
/*     */                 }
/*     */                 else {
/*     */                   
/* 200 */                   player.a(lh.k, 20);
/*     */                 } 
/* 202 */                 setVelocity((lq)player, this.w * 5.0D, player.x + 0.42D, this.y * 5.0D);
/* 203 */                 PacketDispatcher.sendPacketToPlayer((eg)new ev(player.k, player.w, player.x, player.y), (Player)player);
/*     */                 
/* 205 */                 this.p.a(this, "pg.energy_sing_explosion", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/* 206 */                 x();
/*     */                 
/* 208 */                 if (this.hep != null)
/*     */                 {
/* 210 */                   this.hep.hepReleaseTimer = 20;
/*     */                 }
/*     */               }
/*     */             
/*     */             } else {
/*     */               
/* 216 */               this.p.a((lq)entityliving, EntityHelper.getDeathSound(entityliving), 0.8F, 1.0F);
/* 217 */               entityliving.j(1);
/* 218 */               entityliving.a(lh.a(this, (lq)entityliving), 20);
/* 219 */               entityliving.aR();
/* 220 */               entityliving.x();
/*     */               
/* 222 */               this.p.a(this, "pg.energy_sing_explosion", 1.0F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/* 223 */               x();
/*     */               
/* 225 */               if (this.hep != null)
/*     */               {
/* 227 */                 this.hep.hepReleaseTimer = 20;
/*     */               }
/*     */             }
/*     */           
/* 231 */           } else if (PortalGun.getSettings("hepMode") == 3 || PortalGun.getSettings("hepMode") == 4) {
/*     */             
/* 233 */             if (!(movingobjectposition.g instanceof qx) || PortalGun.getSettings("hepMode") != 4)
/*     */             {
/* 235 */               entityliving.aR();
/* 236 */               if (this.w < 0.1D)
/*     */               {
/* 238 */                 this.w = entityliving.w / 3.0D;
/*     */               }
/* 240 */               if (this.y < 0.1D)
/*     */               {
/* 242 */                 this.y = entityliving.y / 3.0D;
/*     */               }
/* 244 */               setVelocity((lq)entityliving, this.w * 3.0D, entityliving.x + 1.0D, this.y * 3.0D);
/* 245 */               if (entityliving instanceof iq) {
/*     */                 
/* 247 */                 iq player = (iq)entityliving;
/* 248 */                 PacketDispatcher.sendPacketToPlayer((eg)new ev(player.k, player.w, player.x, player.y), (Player)player);
/*     */               } 
/*     */               
/* 251 */               this.p.a(this, "pg.energy_sing_explosion", 1.0F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/* 252 */               x();
/*     */               
/* 254 */               if (this.hep != null)
/*     */               {
/* 256 */                 this.hep.hepReleaseTimer = 20;
/*     */               }
/*     */             }
/*     */           
/*     */           }
/*     */         
/* 262 */         } else if (movingobjectposition.g instanceof EntityCube) {
/*     */           
/* 264 */           if (Math.sqrt(this.w * this.w) + Math.sqrt(this.y * this.y) < 0.1D && Math.sqrt(this.x * this.x) > 0.2D) {
/*     */             
/* 266 */             this.x *= -1.0D;
/*     */           }
/*     */           else {
/*     */             
/* 270 */             bounceOffCube((EntityCube)movingobjectposition.g);
/*     */           } 
/* 272 */           setBounced(getBounced() + 1);
/* 273 */           this.p.a(this, "pg.energy_bounce", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/*     */         }
/* 275 */         else if (movingobjectposition.g instanceof EntityBlock) {
/*     */           
/* 277 */           this.w *= -1.0D;
/* 278 */           this.x *= -1.0D;
/* 279 */           this.y *= -1.0D;
/* 280 */           setBounced(getBounced() + 1);
/* 281 */           this.p.a(this, "pg.energy_bounce", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/*     */         }
/*     */       
/*     */       }
/*     */       else {
/*     */         
/* 287 */         int xTile = movingobjectposition.b;
/* 288 */         int yTile = movingobjectposition.c;
/* 289 */         int zTile = movingobjectposition.d;
/* 290 */         int inTile = this.p.a(xTile, yTile, zTile);
/* 291 */         if (inTile != PortalGun.blockPortal.cm && amj.p[inTile].m()) {
/*     */           
/* 293 */           boolean bounce = true;
/* 294 */           if (inTile == PortalGun.blockMulti.cm) {
/*     */             
/* 296 */             anq te = this.p.q(xTile, yTile, zTile);
/* 297 */             if (te != null && te instanceof TileEntityHEP) {
/*     */               
/* 299 */               TileEntityHEP hep1 = (TileEntityHEP)te;
/* 300 */               if (hep1.isCatcher) {
/*     */                 
/* 302 */                 bounce = false;
/* 303 */                 if ((hep1.sideOn == 0 && this.x > 0.1D) || (hep1.sideOn == 1 && this.x < -0.1D) || (hep1.sideOn == 2 && this.y > 0.1D) || (hep1.sideOn == 3 && this.y < -0.1D) || (hep1.sideOn == 4 && this.w > 0.1D) || (hep1.sideOn == 5 && this.w < -0.1D)) {
/*     */                   
/* 305 */                   if (!hep1.active) {
/*     */                     
/* 307 */                     if (!this.p.J) {
/*     */                       
/* 309 */                       hep1.active = true;
/* 310 */                       hep1.hepOrigin = this.hep;
/* 311 */                       this.p.a(this, "pg.superphys_small_zap", 1.0F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/*     */                       
/* 313 */                       if (hep1.sideOn == 0) {
/*     */                         
/* 315 */                         yTile++;
/*     */                       }
/* 317 */                       else if (hep1.sideOn == 1) {
/*     */                         
/* 319 */                         yTile--;
/*     */                       }
/* 321 */                       else if (hep1.sideOn == 2) {
/*     */                         
/* 323 */                         zTile++;
/*     */                       }
/* 325 */                       else if (hep1.sideOn == 3) {
/*     */                         
/* 327 */                         zTile--;
/*     */                       }
/* 329 */                       else if (hep1.sideOn == 4) {
/*     */                         
/* 331 */                         xTile++;
/*     */                       }
/* 333 */                       else if (hep1.sideOn == 5) {
/*     */                         
/* 335 */                         xTile--;
/*     */                       } 
/* 337 */                       this.p.i(hep1.l, hep1.m, hep1.n);
/* 338 */                       this.p.h(hep1.l, hep1.m, hep1.n, PortalGun.blockMulti.cm);
/* 339 */                       this.p.h(xTile, yTile, zTile, this.p.a(xTile, yTile, zTile));
/*     */                       
/* 341 */                       x();
/*     */                     } 
/*     */                     return;
/*     */                   } 
/* 345 */                   if ((int)Math.floor(this.t) == xTile && (int)Math.floor(this.u) == yTile && (int)Math.floor(this.v) == zTile)
/*     */                   {
/* 347 */                     bounce = true;
/*     */                   }
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */           } 
/* 353 */           if (bounce) {
/*     */             
/* 355 */             int sideHit = movingobjectposition.e;
/* 356 */             if (sideHit == 0 || sideHit == 1) {
/*     */               
/* 358 */               this.x = -this.x;
/*     */             }
/* 360 */             else if (sideHit == 2 || sideHit == 3) {
/*     */               
/* 362 */               this.y = -this.y;
/*     */             }
/* 364 */             else if (sideHit == 4 || sideHit == 5) {
/*     */               
/* 366 */               this.w = -this.w;
/*     */             } 
/* 368 */             setBounced(getBounced() + 1);
/* 369 */             this.p.a(this, "pg.energy_bounce", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/*     */             
/* 371 */             if (this.p.isBlockSolidOnSide(movingobjectposition.b, movingobjectposition.c, movingobjectposition.d, ForgeDirection.getOrientation(sideHit))) {
/*     */               
/* 373 */               if (this.hitList.size() >= 20)
/*     */               {
/* 375 */                 this.hitList.remove(0);
/*     */               }
/* 377 */               this.hitList.add(new int[] { movingobjectposition.b, movingobjectposition.c, movingobjectposition.d, sideHit });
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     }
/*     */     
/* 384 */     for (int i = 0; i < this.hitList.size(); i++) {
/*     */       
/* 386 */       int[] hit = this.hitList.get(i);
/* 387 */       int xTile = hit[0];
/* 388 */       int yTile = hit[1];
/* 389 */       int zTile = hit[2];
/* 390 */       if (hit[3] == 0) {
/*     */         
/* 392 */         yTile--;
/*     */       }
/* 394 */       else if (hit[3] == 1) {
/*     */         
/* 396 */         yTile++;
/*     */       }
/* 398 */       else if (hit[3] == 2) {
/*     */         
/* 400 */         zTile--;
/*     */       }
/* 402 */       else if (hit[3] == 3) {
/*     */         
/* 404 */         zTile++;
/*     */       }
/* 406 */       else if (hit[3] == 4) {
/*     */         
/* 408 */         xTile--;
/*     */       }
/* 410 */       else if (hit[3] == 5) {
/*     */         
/* 412 */         xTile++;
/*     */       } 
/* 414 */       if (!this.p.isBlockSolidOnSide(hit[0], hit[1], hit[2], ForgeDirection.getOrientation(hit[3])) || this.p.a(xTile, yTile, zTile) == PortalGun.blockPortal.cm)
/*     */       {
/* 416 */         this.hitList.remove(i);
/*     */       }
/*     */     } 
/* 419 */     double d4 = 0.0D;
/* 420 */     if (this.hep != null)
/*     */     {
/* 422 */       d4 = f(this.hep.l, this.hep.m, this.hep.n);
/*     */     }
/* 424 */     if (getBounced() >= 10 || d4 >= 300.0D || this.liveTime >= 1200) {
/*     */       
/* 426 */       this.expTimer++;
/* 427 */       for (int k3 = 0; k3 < (int)Math.floor((this.expTimer / 4)); k3++) {
/*     */         
/* 429 */         if (k3 > 0) {
/*     */           
/* 431 */           float f3 = 0.25F;
/* 432 */           this.p.a("explode", this.t - this.w * f3, this.u - this.x * f3, this.v - this.y * f3, this.w, this.x, this.y);
/*     */         } 
/*     */       } 
/* 435 */       if (this.expTimer >= 15) {
/*     */         
/* 437 */         this.p.a(this, "pg.energy_sing_explosion", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/* 438 */         x();
/* 439 */         if (this.hep != null)
/*     */         {
/* 441 */           this.hep.hepReleaseTimer = 20;
/*     */         }
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 447 */     this.liveTime++;
/* 448 */     this.soundTick++;
/* 449 */     if (this.soundTick >= 2) {
/*     */       
/* 451 */       this.soundTick = 0;
/* 452 */       this.p.a(this, "pg.heploop.energy_sing_" + this.curSound + "_loop", 0.3F, 1.0F);
/* 453 */       this.curSound = (short)(this.curSound + 1);
/* 454 */       if (this.curSound >= 18)
/*     */       {
/* 456 */         this.curSound = 1;
/*     */       }
/*     */     } 
/*     */     
/* 460 */     float f1 = ke.a(this.w * this.w + this.y * this.y);
/* 461 */     this.z = (float)(Math.atan2(this.w, this.y) * 180.0D / 3.1415927410125732D);
/* 462 */     for (this.A = (float)(Math.atan2(this.x, f1) * 180.0D / 3.1415927410125732D); this.A - this.C < -180.0F; this.C -= 360.0F);
/* 463 */     for (; this.A - this.C >= 180.0F; this.C += 360.0F);
/* 464 */     for (; this.z - this.B < -180.0F; this.B -= 360.0F);
/* 465 */     for (; this.z - this.B >= 180.0F; this.B += 360.0F);
/* 466 */     this.A = this.C + (this.A - this.C) * 0.2F;
/* 467 */     this.z = this.B + (this.z - this.B) * 0.2F;
/* 468 */     if (I()) {
/*     */       
/* 470 */       float f3 = 0.25F;
/* 471 */       this.p.a("bubble", this.t - this.w * f3, this.u - this.x * f3, this.v - this.y * f3, this.w, this.x, this.y);
/* 472 */       this.p.a(this, "pg.energy_sing_explosion", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/* 473 */       x();
/*     */       
/* 475 */       if (this.hep != null)
/*     */       {
/* 477 */         this.hep.hepReleaseTimer = 20;
/*     */       }
/*     */     } 
/* 480 */     if (J()) {
/*     */       
/* 482 */       this.p.a(this, "pg.energy_sing_explosion", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/* 483 */       x();
/* 484 */       if (this.hep != null)
/*     */       {
/* 486 */         this.hep.hepReleaseTimer = 20;
/*     */       }
/*     */     } 
/* 489 */     this.q = this.t;
/* 490 */     this.r = this.u;
/* 491 */     this.s = this.v;
/* 492 */     this.t += this.w;
/* 493 */     this.u += this.x;
/* 494 */     this.v += this.y;
/* 495 */     b(this.t, this.u, this.v);
/*     */   }
/*     */ 
/*     */   
/*     */   public void bounceOffCube(EntityCube cube) {
/* 500 */     if (cube == null) {
/*     */       return;
/*     */     }
/*     */     
/* 504 */     String disclaimer = "Soz for crappy code here, my math just sucks like hell D:";
/*     */     
/* 506 */     double dd = 0.4625D * Math.sin(Math.toRadians(cube.z));
/* 507 */     double dd1 = 0.4625D * Math.cos(Math.toRadians(cube.z));
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 514 */     double cubeX1 = cube.t + -dd + dd1;
/* 515 */     double cubeX2 = cube.t - dd + dd1;
/* 516 */     double cubeX3 = cube.t - -dd + dd1;
/* 517 */     double cubeX4 = cube.t + dd + dd1;
/*     */     
/* 519 */     double cubeY1 = cube.v + dd + dd1;
/* 520 */     double cubeY2 = cube.v - dd - dd1;
/* 521 */     double cubeY3 = cube.v - dd + dd1;
/* 522 */     double cubeY4 = cube.v + dd - dd1;
/*     */     
/* 524 */     double pX = this.t + this.w;
/* 525 */     double pZ = this.v + this.y;
/*     */     
/* 527 */     double pX1 = this.t;
/* 528 */     double pZ1 = this.v;
/*     */     
/* 530 */     double mHEP = (pZ - this.v) / (pX - this.t);
/*     */     
/* 532 */     boolean swapXY = (mHEP == Double.POSITIVE_INFINITY || mHEP == Double.NEGATIVE_INFINITY);
/*     */     
/* 534 */     if (swapXY) {
/*     */       
/* 536 */       mHEP = (pX - this.t) / (pZ - this.v);
/* 537 */       cubeY1 = cube.t + -dd + dd1;
/* 538 */       cubeY2 = cube.t - dd + dd1;
/* 539 */       cubeY3 = cube.t - -dd + dd1;
/* 540 */       cubeY4 = cube.t + dd + dd1;
/*     */       
/* 542 */       cubeX1 = cube.v + dd + dd1;
/* 543 */       cubeX2 = cube.v - dd - dd1;
/* 544 */       cubeX3 = cube.v - dd + dd1;
/* 545 */       cubeX4 = cube.v + dd - dd1;
/* 546 */       pX1 = this.v;
/* 547 */       pZ1 = this.t;
/*     */     } 
/*     */     
/* 550 */     float m1 = (float)((cubeY1 - cubeY2) / (cubeX1 - cubeX2));
/*     */     
/* 552 */     float x1 = (float)((-(mHEP * pX1) + pZ1 + m1 * cubeX1 - cubeY1) / (m1 - mHEP));
/* 553 */     float y1 = (float)(m1 * (x1 - cubeX1) + cubeY1);
/*     */     
/* 555 */     boolean intersect1 = (((cubeX1 <= x1 && cubeX2 >= x1) || (cubeX1 >= x1 && cubeX2 <= x1)) && ((cubeY1 <= y1 && cubeY2 >= y1) || (cubeY1 >= y1 && cubeY2 <= y1)));
/*     */ 
/*     */ 
/*     */     
/* 559 */     float m2 = (float)((cubeY2 - cubeY3) / (cubeX2 - cubeX3));
/*     */     
/* 561 */     float x2 = (float)((-(mHEP * pX1) + pZ1 + m2 * cubeX2 - cubeY2) / (m2 - mHEP));
/* 562 */     float y2 = (float)(m2 * (x2 - cubeX2) + cubeY2);
/* 563 */     boolean intersect2 = (((cubeX2 <= x2 && cubeX3 >= x2) || (cubeX2 >= x2 && cubeX3 <= x2)) && ((cubeY2 <= y2 && cubeY3 >= y2) || (cubeY2 >= y2 && cubeY3 <= y2)));
/*     */ 
/*     */ 
/*     */     
/* 567 */     float m3 = (float)((cubeY1 - cubeY2) / (cubeX1 - cubeX2));
/*     */     
/* 569 */     float x3 = (float)((-(mHEP * pX1) + pZ1 + m3 * cubeX3 - cubeY3) / (m3 - mHEP));
/* 570 */     float y3 = (float)(m3 * (x3 - cubeX3) + cubeY3);
/*     */     
/* 572 */     boolean intersect3 = (((cubeX3 <= x3 && cubeX4 >= x3) || (cubeX3 >= x3 && cubeX4 <= x3)) && ((cubeY3 <= y3 && cubeY4 >= y3) || (cubeY3 >= y3 && cubeY4 <= y3)));
/*     */ 
/*     */ 
/*     */     
/* 576 */     float m4 = (float)((cubeY2 - cubeY3) / (cubeX2 - cubeX3));
/*     */     
/* 578 */     float x4 = (float)((-(mHEP * pX1) + pZ1 + m4 * cubeX4 - cubeY4) / (m4 - mHEP));
/* 579 */     float y4 = (float)(m4 * (x4 - cubeX4) + cubeY4);
/* 580 */     boolean intersect4 = (((cubeX4 <= x4 && cubeX1 >= x4) || (cubeX4 >= x4 && cubeX1 <= x4)) && ((cubeY4 <= y4 && cubeY1 >= y4) || (cubeY4 >= y4 && cubeY1 <= y4)));
/*     */ 
/*     */ 
/*     */     
/* 584 */     float distFromCube = d(cube);
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 589 */     float dist4 = distFromCube + 5.0F, dist3 = dist4, dist2 = dist3, dist1 = dist2;
/*     */     
/* 591 */     dist1 = intersect1 ? (float)f(x1, this.u, y1) : dist1;
/* 592 */     dist2 = intersect2 ? (float)f(x2, this.u, y2) : dist2;
/* 593 */     dist3 = intersect3 ? (float)f(x3, this.u, y3) : dist3;
/* 594 */     dist4 = intersect4 ? (float)f(x4, this.u, y4) : dist4;
/*     */     
/* 596 */     if (swapXY) {
/*     */       
/* 598 */       dist1 = intersect1 ? (float)f(y1, this.u, x1) : dist1;
/* 599 */       dist2 = intersect2 ? (float)f(y2, this.u, x2) : dist2;
/* 600 */       dist3 = intersect3 ? (float)f(y3, this.u, x3) : dist3;
/* 601 */       dist4 = intersect4 ? (float)f(y4, this.u, x4) : dist4;
/*     */       
/* 603 */       cubeX1 = cube.t + -dd + dd1;
/* 604 */       cubeX2 = cube.t - dd + dd1;
/* 605 */       cubeX3 = cube.t - -dd + dd1;
/* 606 */       cubeX4 = cube.t + dd + dd1;
/*     */       
/* 608 */       cubeY1 = cube.v + dd + dd1;
/* 609 */       cubeY2 = cube.v - dd - dd1;
/* 610 */       cubeY3 = cube.v - dd + dd1;
/* 611 */       cubeY4 = cube.v + dd - dd1;
/*     */     } 
/*     */     
/* 614 */     double cornerX1 = cubeX1;
/* 615 */     double cornerX2 = cubeX2;
/* 616 */     double cornerY1 = cubeY1;
/* 617 */     double cornerY2 = cubeY2;
/*     */     
/* 619 */     if (dist1 < dist2 && dist1 < dist3 && dist1 < dist4) {
/*     */       
/* 621 */       cornerX1 = cubeX1;
/* 622 */       cornerX2 = cubeX2;
/* 623 */       cornerY1 = cubeY1;
/* 624 */       cornerY2 = cubeY2;
/*     */     } 
/*     */     
/* 627 */     if (dist2 < dist1 && dist2 < dist3 && dist2 < dist4) {
/*     */       
/* 629 */       cornerX1 = cubeX2;
/* 630 */       cornerX2 = cubeX3;
/* 631 */       cornerY1 = cubeY2;
/* 632 */       cornerY2 = cubeY3;
/*     */     } 
/*     */     
/* 635 */     if (dist3 < dist1 && dist3 < dist2 && dist3 < dist4) {
/*     */       
/* 637 */       cornerX1 = cubeX3;
/* 638 */       cornerX2 = cubeX4;
/* 639 */       cornerY1 = cubeY3;
/* 640 */       cornerY2 = cubeY4;
/*     */     } 
/*     */     
/* 643 */     if (dist4 < dist3 && dist4 < dist2 && dist4 < dist1) {
/*     */       
/* 645 */       cornerX1 = cubeX4;
/* 646 */       cornerX2 = cubeX1;
/* 647 */       cornerY1 = cubeY4;
/* 648 */       cornerY2 = cubeY1;
/*     */     } 
/*     */     
/* 651 */     double len = 0.925D;
/*     */     
/* 653 */     double ac = (cornerX1 - cornerX2) / len;
/* 654 */     double bd = (cornerY1 - cornerY2) / len;
/*     */     
/* 656 */     double dotProduct = this.w * ac + this.y * bd;
/* 657 */     double xp = dotProduct * ac;
/* 658 */     double yp = dotProduct * bd;
/*     */     
/* 660 */     double xr = this.w - xp;
/* 661 */     double yr = this.y - yp;
/*     */     
/* 663 */     this.w = xr - xp;
/* 664 */     this.y = yr - yp;
/*     */     
/* 666 */     this.w *= -1.0D;
/* 667 */     this.y *= -1.0D;
/*     */   }
/*     */ 
/*     */   
/*     */   public void b(bq nbttagcompound) {
/* 672 */     if (this.hep != null) {
/*     */       
/* 674 */       nbttagcompound.a("hepX", this.hep.l);
/* 675 */       nbttagcompound.a("hepY", this.hep.m);
/* 676 */       nbttagcompound.a("hepZ", this.hep.n);
/*     */     } 
/* 678 */     nbttagcompound.a("bounced", getBounced());
/*     */     
/* 680 */     nbttagcompound.a("curSound", this.curSound);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(bq nbttagcompound) {
/* 686 */     setBounced(nbttagcompound.e("bounced"));
/* 687 */     this.curSound = nbttagcompound.d("curSound");
/* 688 */     this.nbt = nbttagcompound;
/*     */   }
/*     */ 
/*     */   
/*     */   public float R() {
/* 693 */     return 0.0F;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityHEP.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */