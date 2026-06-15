/*     */ package portalgun.common.entity;
/*     */ import amj;
/*     */ import anq;
/*     */ import anz;
/*     */ import aob;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import ke;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import qx;
/*     */ import xv;
/*     */ 
/*     */ public class EntityPortalBall extends lq {
/*     */   public EntityPortalBall(xv world) {
/*  19 */     super(world);
/*  20 */     a(0.5F, 0.5F);
/*  21 */     this.l = 10.0D;
/*  22 */     this.age = 0;
/*     */   }
/*     */   public int age;
/*     */   
/*     */   public EntityPortalBall(xv world, double d, double d1, double d2) {
/*  27 */     super(world);
/*  28 */     a(0.5F, 0.5F);
/*  29 */     b(d, d1, d2);
/*  30 */     this.M = 0.0F;
/*  31 */     this.l = 10.0D;
/*  32 */     this.age = 0;
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityPortalBall(xv world, lq entity, int num, String Owner) {
/*  37 */     super(world);
/*  38 */     a(0.5F, 0.5F);
/*  39 */     this.l = 10.0D;
/*  40 */     this.age = 0;
/*  41 */     setType(num);
/*  42 */     setOwner(Owner);
/*  43 */     setRendColour(PortalGun.getCHex(Owner + num));
/*     */     
/*  45 */     if (entity instanceof qx || entity instanceof qr) {
/*     */       
/*  47 */       b(entity.t, entity.u + entity.e(), entity.v, entity.z, entity.A);
/*  48 */       this.t -= (ke.b(this.z / 180.0F * 3.141593F) * 0.16F);
/*  49 */       this.u -= 0.1800000014901161D;
/*  50 */       this.v -= (ke.a(this.z / 180.0F * 3.141593F) * 0.16F);
/*  51 */       this.w = (-ke.a(this.z / 180.0F * 3.141593F) * ke.b(this.A / 180.0F * 3.141593F));
/*  52 */       this.y = (ke.b(this.z / 180.0F * 3.141593F) * ke.b(this.A / 180.0F * 3.141593F));
/*  53 */       this.x = -ke.a(this.A / 180.0F * 3.141593F);
/*     */     }
/*  55 */     else if (entity != null) {
/*     */       
/*  57 */       b(entity.t, entity.u + 1.325D, entity.v, entity.z, entity.A);
/*  58 */       this.x = 0.0D;
/*  59 */       this.w = -Math.round(-ke.a(this.z / 180.0F * 3.141593F));
/*  60 */       this.y = -Math.round(ke.b(this.z / 180.0F * 3.141593F));
/*     */     } 
/*     */     
/*  63 */     b(this.t, this.u, this.v);
/*  64 */     this.M = 0.0F;
/*  65 */     setHeading(this.w, this.x, this.y, 5.0F);
/*  66 */     b(this.t + this.w / 20.0D, this.u + this.x / 20.0D, this.v + this.y / 20.0D);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setHeading(double d, double d1, double d2, float f) {
/*  71 */     float f2 = ke.a(d * d + d1 * d1 + d2 * d2);
/*  72 */     d /= f2;
/*  73 */     d1 /= f2;
/*  74 */     d2 /= f2;
/*  75 */     d *= f;
/*  76 */     d1 *= f;
/*  77 */     d2 *= f;
/*  78 */     this.w = d;
/*  79 */     this.x = d1;
/*  80 */     this.y = d2;
/*  81 */     float f3 = ke.a(d * d + d2 * d2);
/*  82 */     this.B = this.z = (float)(Math.atan2(d, d2) * 180.0D / 3.1415927410125732D);
/*  83 */     this.C = this.A = (float)(Math.atan2(d1, f3) * 180.0D / 3.1415927410125732D);
/*     */   }
/*     */ 
/*     */   
/*     */   public void h(double d, double d1, double d2) {
/*  88 */     this.w = d;
/*  89 */     this.x = d1;
/*  90 */     this.y = d2;
/*  91 */     if (this.C == 0.0F && this.B == 0.0F) {
/*     */       
/*  93 */       float f = ke.a(d * d + d2 * d2);
/*  94 */       this.B = this.z = (float)(Math.atan2(d, d2) * 180.0D / 3.1415927410125732D);
/*  95 */       this.C = this.A = (float)(Math.atan2(d1, f) * 180.0D / 3.1415927410125732D);
/*  96 */       this.C = this.A;
/*  97 */       this.B = this.z;
/*  98 */       b(this.t, this.u, this.v, this.z, this.A);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean c(bq par1NBTTagCompound) {
/* 105 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a() {
/* 111 */     this.ag.a(16, Integer.valueOf(361215));
/* 112 */     this.ag.a(17, Integer.valueOf(1));
/* 113 */     this.ag.a(18, "def");
/*     */   }
/*     */ 
/*     */   
/*     */   public int getRendColour() {
/* 118 */     return this.ag.c(16);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setRendColour(int i) {
/* 123 */     this.ag.b(16, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getType() {
/* 128 */     return this.ag.c(17);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setType(int i) {
/* 133 */     this.ag.b(17, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public String getOwner() {
/* 138 */     return this.ag.e(18);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setOwner(String s) {
/* 143 */     this.ag.b(18, s);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean spawnBlock(int i, int j, int k, int blockID, int side) {
/* 148 */     if (j < 0 || (j == 0 && side == 0)) {
/*     */       
/* 150 */       x();
/* 151 */       return false;
/*     */     } 
/* 153 */     if (blockID == amj.bx.cm || blockID == amj.aa.cm)
/*     */     {
/* 155 */       return false;
/*     */     }
/*     */ 
/*     */     
/* 159 */     x();
/*     */ 
/*     */     
/* 162 */     int set = 2;
/* 163 */     switch (side) {
/*     */ 
/*     */       
/*     */       case 0:
/* 167 */         j--;
/* 168 */         set = 0;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 1:
/* 173 */         j++;
/* 174 */         set = 1;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 2:
/* 179 */         k--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 3:
/* 184 */         k++;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 4:
/* 189 */         i--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 5:
/* 194 */         i++;
/*     */         break;
/*     */     } 
/*     */     
/* 198 */     int ii = i;
/* 199 */     int jj = j;
/* 200 */     int kk = k;
/* 201 */     int blockID1 = this.p.a(i, j, k);
/*     */     
/* 203 */     int yawDir = ke.c(((this.z + 180.0F) * 4.0F / 360.0F) - 0.5D) & 0x3;
/* 204 */     if (side <= 1) {
/*     */       
/* 206 */       switch (yawDir) {
/*     */ 
/*     */         
/*     */         case 0:
/* 210 */           ii--;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 1:
/* 215 */           kk++;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 2:
/* 220 */           ii++;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 3:
/* 225 */           kk--;
/*     */           break;
/*     */       } 
/*     */ 
/*     */ 
/*     */     
/*     */     } else {
/* 232 */       jj--;
/*     */     } 
/*     */     
/* 235 */     int canPlace = 0;
/*     */     
/* 237 */     checkAndRemovePortalAt(i, j, k);
/* 238 */     if (this.p.a(PortalGun.blockPortal.cm, i, j, k, true, side, (lq)null)) {
/*     */       
/* 240 */       checkAndRemovePortalAt(ii, jj, kk);
/* 241 */       if (this.p.a(PortalGun.blockPortal.cm, ii, jj, kk, true, side, (lq)null)) {
/*     */         
/* 243 */         canPlace = 1;
/*     */       }
/*     */       else {
/*     */         
/* 247 */         if (side <= 1) {
/*     */           
/* 249 */           switch (yawDir) {
/*     */ 
/*     */             
/*     */             case 0:
/* 253 */               ii += 2;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 1:
/* 258 */               kk -= 2;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 2:
/* 263 */               ii -= 2;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 3:
/* 268 */               kk += 2;
/*     */               break;
/*     */           } 
/*     */ 
/*     */ 
/*     */         
/*     */         } else {
/* 275 */           jj += 2;
/*     */         } 
/*     */         
/* 278 */         checkAndRemovePortalAt(ii, jj, kk);
/* 279 */         if (this.p.a(PortalGun.blockPortal.cm, ii, jj, kk, true, side, (lq)null))
/*     */         {
/* 281 */           canPlace = 2;
/*     */         }
/*     */       } 
/*     */     } 
/* 285 */     if (canPlace > 0) {
/*     */       
/* 287 */       if (this.p.J)
/*     */       {
/* 289 */         return true;
/*     */       }
/* 291 */       anq te = null;
/* 292 */       anq te1 = null;
/* 293 */       boolean wasPortal = false;
/* 294 */       boolean wasPortal1 = false;
/*     */       
/* 296 */       if (this.p.a(i, j, k) == PortalGun.blockPortal.cm) {
/*     */         
/* 298 */         te = this.p.q(i, j, k);
/* 299 */         if (te == null || !(te instanceof TileEntityPortalMod))
/*     */         {
/* 301 */           te = null;
/*     */         }
/*     */         else
/*     */         {
/* 305 */           wasPortal = true;
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 310 */         this.p.e(i, j, k, PortalGun.blockPortal.cm);
/* 311 */         te = this.p.q(i, j, k);
/*     */       } 
/*     */       
/* 314 */       if (this.p.a(ii, jj, kk) == PortalGun.blockPortal.cm) {
/*     */         
/* 316 */         te1 = this.p.q(ii, jj, kk);
/* 317 */         if (te1 == null || !(te instanceof TileEntityPortalMod))
/*     */         {
/* 319 */           te1 = null;
/*     */         }
/*     */         else
/*     */         {
/* 323 */           wasPortal1 = true;
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 328 */         this.p.e(ii, jj, kk, PortalGun.blockPortal.cm);
/* 329 */         te1 = this.p.q(ii, jj, kk);
/*     */       } 
/*     */       
/* 332 */       if (te != null && te1 != null)
/*     */       {
/* 334 */         if (te instanceof TileEntityPortalMod && te1 instanceof TileEntityPortalMod) {
/*     */ 
/*     */           
/* 337 */           TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 338 */           TileEntityPortalMod tep1 = (TileEntityPortalMod)te1;
/* 339 */           tep.setupPortal(set, side, yawDir, getType(), (side <= 1) ? (!(canPlace == 1)) : ((canPlace == 1)), tep1, false, getOwner());
/* 340 */           tep1.setupPortal(set, side, yawDir, getType(), (side <= 1) ? ((canPlace == 1)) : (!(canPlace == 1)), tep, false, getOwner());
/* 341 */           tep.getBase().findLink();
/*     */           
/* 343 */           if (wasPortal)
/*     */           {
/* 345 */             PacketDispatcher.sendPacketToAllInDimension(tep.l(), tep.k.v.h);
/*     */           }
/* 347 */           if (wasPortal1)
/*     */           {
/* 349 */             PacketDispatcher.sendPacketToAllInDimension(tep1.l(), tep1.k.v.h);
/*     */           }
/* 351 */           return true;
/*     */         } 
/*     */       }
/*     */     } 
/* 355 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public void checkAndRemovePortalAt(int i, int j, int k) {
/* 360 */     if (!this.p.J && this.p.a(i, j, k) == PortalGun.blockPortal.cm) {
/*     */       
/* 362 */       anq te = this.p.q(i, j, k);
/* 363 */       if (te != null && te instanceof TileEntityPortalMod) {
/*     */         
/* 365 */         TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 366 */         if (tep.isPortal && (tep.colour == getType() || !tep.owner.equalsIgnoreCase(getOwner())))
/*     */         {
/* 368 */           tep.removePortal();
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void j_() {
/* 377 */     super.j_();
/* 378 */     this.age++;
/* 379 */     if (this.C == 0.0F && this.B == 0.0F) {
/*     */       
/* 381 */       float f = ke.a(this.w * this.w + this.y * this.y);
/* 382 */       this.B = this.z = (float)(Math.atan2(this.w, this.y) * 180.0D / 3.1415927410125732D);
/* 383 */       this.C = this.A = (float)(Math.atan2(this.x, f) * 180.0D / 3.1415927410125732D);
/*     */     } 
/*     */     
/* 386 */     if (this.u > (this.p.v.getHeight() * 2) || this.u < -1000.0D || this.age > (int)Math.ceil(PortalGun.getSettings("portalRange") / 5.0D))
/*     */     {
/* 388 */       x();
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 393 */     aob vec3d = this.p.S().a(this.t, this.u, this.v);
/* 394 */     aob vec3d1 = this.p.S().a(this.t + this.w, this.u + this.x, this.v + this.y);
/* 395 */     anz mop = this.p.a(vec3d, vec3d1, false, true);
/* 396 */     vec3d = this.p.S().a(this.t, this.u, this.v);
/* 397 */     vec3d1 = this.p.S().a(this.t + this.w, this.u + this.x, this.v + this.y);
/* 398 */     if (mop != null)
/*     */     {
/* 400 */       vec3d1 = this.p.S().a(mop.f.c, mop.f.d, mop.f.e);
/*     */     }
/* 402 */     if (mop != null)
/*     */     {
/* 404 */       if (mop.g == null) {
/*     */         
/* 406 */         int xTile = mop.b;
/* 407 */         int yTile = mop.c;
/* 408 */         int zTile = mop.d;
/* 409 */         int inTile = this.p.a(xTile, yTile, zTile);
/*     */         
/* 411 */         if (((inTile == amj.P.cm || inTile == amj.bt.cm) && PortalGun.getSettings("canShootPortalsThroughGlass") == 1) || inTile == amj.bs.cm) {
/*     */           
/* 413 */           b(mop.f.c + this.w / 20.0D, mop.f.d + this.x / 20.0D, mop.f.e + this.y / 20.0D);
/*     */ 
/*     */         
/*     */         }
/* 417 */         else if (!spawnBlock(xTile, yTile, zTile, inTile, mop.e)) {
/*     */           
/* 419 */           if (this.p.J)
/*     */           {
/* 421 */             for (int i = 0; i < 35; i++)
/*     */             {
/* 423 */               PortalGun.proxy.spawnParticle(this, 0, mop.f.c, mop.f.d, mop.f.e, 0, 0, 0);
/*     */             }
/*     */           }
/* 426 */           this.p.a(this, "pg.portal_invalid_", 0.4F, 1.0F);
/*     */ 
/*     */         
/*     */         }
/* 430 */         else if (getType() == 1) {
/*     */           
/* 432 */           this.p.a(this, "pg.portal_open_blue_", 0.3F, 1.0F);
/*     */         }
/* 434 */         else if (getType() == 2) {
/*     */           
/* 436 */           this.p.a(this, "pg.portal_open_red_", 0.3F, 1.0F);
/*     */         } 
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 443 */     this.t += this.w;
/* 444 */     this.u += this.x;
/* 445 */     this.v += this.y;
/*     */     
/* 447 */     b(this.t, this.u, this.v);
/*     */     
/* 449 */     if (I()) {
/*     */       
/* 451 */       for (int k1 = 0; k1 < 4; k1++) {
/*     */         
/* 453 */         float f7 = 0.25F;
/* 454 */         this.p.a("bubble", this.t - this.w * f7, this.u - this.x * f7, this.v - this.y * f7, this.w, this.x, this.y);
/*     */       } 
/* 456 */       float f = ke.a(this.w * this.w * 0.20000000298023224D + this.x * this.x + this.y * this.y * 0.20000000298023224D) * 0.2F;
/* 457 */       this.p.a(this, "random.splash", f, 1.0F + (this.aa.nextFloat() - this.aa.nextFloat()) * 0.4F);
/* 458 */       x();
/*     */       return;
/*     */     } 
/* 461 */     if (J()) {
/*     */       
/* 463 */       x();
/*     */       
/*     */       return;
/*     */     } 
/* 467 */     float f3 = ke.a(this.w * this.w + this.y * this.y);
/* 468 */     this.z = (float)(Math.atan2(this.w, this.y) * 180.0D / 3.1415927410125732D);
/* 469 */     for (this.A = (float)(Math.atan2(this.x, f3) * 180.0D / 3.1415927410125732D); this.A - this.C < -180.0F; this.C -= 360.0F);
/* 470 */     for (; this.A - this.C >= 180.0F; this.C += 360.0F);
/* 471 */     for (; this.z - this.B < -180.0F; this.B -= 360.0F);
/* 472 */     for (; this.z - this.B >= 180.0F; this.B += 360.0F);
/* 473 */     this.A = this.C + (this.A - this.C) * 0.2F;
/* 474 */     this.z = this.B + (this.z - this.B) * 0.2F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void x() {
/* 480 */     super.x();
/* 481 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER)
/*     */     {
/* 483 */       ChunkLoadHandler.removeTicket(this);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(bq var1) {}
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void b(bq var1) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public void c_(qx entityplayer) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public float R() {
/* 504 */     return 0.0F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean av() {
/* 511 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityPortalBall.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */