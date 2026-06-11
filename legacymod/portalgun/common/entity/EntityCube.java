/*     */ package portalgun.common.entity;
/*     */ 
/*     */ import amj;
/*     */ import anq;
/*     */ import anw;
/*     */ import anz;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import da;
/*     */ import eg;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.List;
/*     */ import ke;
/*     */ import lh;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityCubeDeployer;
/*     */ import px;
/*     */ import qx;
/*     */ import uk;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class EntityCube
/*     */   extends lq
/*     */ {
/*     */   public int lastHit;
/*     */   public int timesHit;
/*     */   public int activeTimeout;
/*     */   public boolean firstUpdate;
/*     */   public boolean active;
/*     */   
/*     */   public EntityCube(xv world) {
/*  40 */     super(world);
/*  41 */     setType(1);
/*  42 */     this.l = 10.0D;
/*  43 */     this.m = true;
/*  44 */     a(0.925F, 0.925F);
/*  45 */     this.M = this.O / 2.0F;
/*  46 */     this.lastHit = 0;
/*  47 */     this.timesHit = 0;
/*  48 */     this.activeTimeout = 0;
/*  49 */     this.af = true;
/*  50 */     this.al = true;
/*  51 */     this.z = 0.1F;
/*     */     
/*  53 */     this.rotationChangeFactor = 0.0F;
/*  54 */     this.rotationChangeFactor2 = 0.0F;
/*     */     
/*  56 */     this.deployer = null;
/*  57 */     this.nbt = null;
/*     */     
/*  59 */     setFromDeployer(false);
/*  60 */     this.active = false;
/*  61 */     setBouncy(false);
/*  62 */     this.wasCollided = false;
/*  63 */     this.firstUpdate = true;
/*     */   }
/*     */   public boolean wasCollided; public float rotationChangeFactor; public float rotationChangeFactor2; public TileEntityCubeDeployer deployer;
/*     */   public bq nbt;
/*     */   
/*     */   public EntityCube(xv world, double d, double d1, double d2, int i) {
/*  69 */     super(world);
/*  70 */     setType(i);
/*  71 */     this.l = 10.0D;
/*  72 */     this.m = true;
/*  73 */     this.af = true;
/*  74 */     this.al = true;
/*  75 */     this.z = 0.1F;
/*  76 */     a(0.925F, 0.925F);
/*  77 */     this.M = this.O / 2.0F;
/*  78 */     b(d, d1, d2);
/*  79 */     this.w = 0.0D;
/*  80 */     this.x = 0.0D;
/*  81 */     this.y = 0.0D;
/*  82 */     this.q = d;
/*  83 */     this.r = d1;
/*  84 */     this.s = d2;
/*  85 */     this.lastHit = 0;
/*  86 */     this.timesHit = 0;
/*  87 */     this.activeTimeout = 0;
/*     */     
/*  89 */     this.rotationChangeFactor = 0.0F;
/*  90 */     this.rotationChangeFactor2 = 0.0F;
/*     */     
/*  92 */     setFromDeployer(false);
/*  93 */     this.active = false;
/*  94 */     setBouncy(false);
/*  95 */     this.wasCollided = false;
/*  96 */     this.firstUpdate = true;
/*     */     
/*  98 */     this.deployer = null;
/*  99 */     this.nbt = null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public EntityCube(xv world, double d, double d1, double d2, int i, TileEntityCubeDeployer dep) {
/* 105 */     this(world, d, d1, d2, i);
/* 106 */     if (dep != null) {
/*     */       
/* 108 */       setFromDeployer(true);
/* 109 */       this.deployer = dep;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   protected boolean f_() {
/* 115 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   protected void a() {
/* 120 */     this.ag.a(16, Integer.valueOf(1));
/* 121 */     this.ag.a(17, Byte.valueOf((byte)1));
/* 122 */     this.ag.a(18, Byte.valueOf((byte)0));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getType() {
/* 127 */     return this.ag.c(16);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setType(int i) {
/* 132 */     this.ag.b(16, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean getBouncy() {
/* 137 */     return ((this.ag.a(17) & 0x1) != 0);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setBouncy(boolean flag) {
/* 142 */     if (flag) {
/*     */       
/* 144 */       this.ag.b(17, Byte.valueOf((byte)1));
/*     */     } else {
/*     */       
/* 147 */       this.ag.b(17, Byte.valueOf((byte)0));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean getFromDeployer() {
/* 153 */     return ((this.ag.a(18) & 0x1) != 0);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setFromDeployer(boolean flag) {
/* 158 */     if (flag) {
/*     */       
/* 160 */       this.ag.b(18, Byte.valueOf((byte)1));
/*     */     } else {
/*     */       
/* 163 */       this.ag.b(18, Byte.valueOf((byte)0));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean L() {
/* 169 */     return !this.L;
/*     */   }
/*     */ 
/*     */   
/*     */   public anw g(lq entity) {
/* 174 */     return entity.D;
/*     */   }
/*     */ 
/*     */   
/*     */   public anw E() {
/* 179 */     return this.D;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean M() {
/* 185 */     return !this.L;
/*     */   }
/*     */ 
/*     */   
/*     */   public void j_() {
/* 190 */     this.ab++;
/* 191 */     this.B = this.z;
/* 192 */     B();
/* 193 */     if (this.firstUpdate) {
/*     */       
/* 195 */       this.firstUpdate = false;
/* 196 */       if (getFromDeployer() && this.nbt != null) {
/*     */         
/* 198 */         anq te = this.p.q(this.nbt.e("depX"), this.nbt.e("depY"), this.nbt.e("depZ"));
/* 199 */         if (te != null && te instanceof TileEntityCubeDeployer) {
/*     */           
/* 201 */           this.deployer = (TileEntityCubeDeployer)te;
/* 202 */           if ((int)Math.floor(this.t) != this.deployer.l || (int)Math.floor(this.u - this.M) != this.deployer.m || (int)Math.floor(this.v) != this.deployer.n)
/*     */           {
/* 204 */             if (this.deployer.entCubeDeployed == null)
/*     */             {
/* 206 */               this.deployer.entCubeDeployed = this;
/*     */             }
/*     */             else
/*     */             {
/* 210 */               x();
/*     */             }
/*     */           
/*     */           }
/*     */         } else {
/*     */           
/* 216 */           x();
/*     */           
/*     */           return;
/*     */         } 
/*     */       } 
/*     */     } 
/* 222 */     if (getType() == 0) {
/*     */       
/* 224 */       x();
/*     */       return;
/*     */     } 
/* 227 */     if (this.lastHit > 0) {
/*     */       
/* 229 */       this.lastHit--;
/* 230 */       if (this.lastHit == 0)
/*     */       {
/* 232 */         this.timesHit = 0;
/*     */       }
/*     */     } 
/* 235 */     int i = ke.c(this.t);
/* 236 */     int j = ke.c(this.u);
/* 237 */     int k = ke.c(this.v);
/* 238 */     this.q = this.t;
/* 239 */     this.r = this.u;
/* 240 */     this.s = this.v;
/* 241 */     d(this.w, this.x, this.y);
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
/*     */ 
/*     */     
/* 263 */     if (getType() == 3 && this.active) {
/*     */       
/* 265 */       this.activeTimeout++;
/* 266 */       if (this.activeTimeout > 3) {
/*     */         
/* 268 */         this.activeTimeout = 0;
/* 269 */         this.active = false;
/*     */       } 
/*     */     } 
/*     */     
/* 273 */     if (!PortalGun.isGrabbed(this)) {
/*     */       
/* 275 */       this.x -= 0.03999999910593033D;
/* 276 */       this.w *= 0.9800000190734863D;
/* 277 */       this.x *= 0.9800000190734863D;
/* 278 */       this.y *= 0.9800000190734863D;
/*     */       
/* 280 */       if (getFromDeployer())
/*     */       {
/* 282 */         if (!this.p.J)
/*     */         {
/* 284 */           if (this.deployer == null)
/*     */           {
/* 286 */             x();
/*     */           }
/*     */         }
/*     */       }
/*     */       
/* 291 */       List<lq> list = this.p.b(this, this.D.b(0.05000000298023224D + Math.abs(this.w), 0.0D + Math.abs(this.x), 0.05000000298023224D + Math.abs(this.y)));
/* 292 */       if (list != null && list.size() > 0)
/*     */       {
/* 294 */         for (int iq = 0; iq < list.size(); iq++) {
/*     */           
/* 296 */           lq entity = list.get(iq);
/* 297 */           if (entity.M() && entity.D.b < this.D.e)
/*     */           {
/* 299 */             if ((!(entity instanceof EntityCube) && !(entity instanceof EntityBlock)) || entity.D.e > this.D.b)
/* 300 */               f(entity); 
/*     */           }
/* 302 */           if (entity instanceof EntityTurret && !PortalGun.isGrabbed(entity) && entity.D.b < this.D.e)
/*     */           {
/* 304 */             ((EntityTurret)entity).C();
/*     */           }
/*     */         } 
/*     */       }
/*     */       
/* 309 */       this.z += this.rotationChangeFactor;
/* 310 */       this.A += this.rotationChangeFactor;
/* 311 */       if (this.H) {
/*     */         
/* 313 */         this.rotationChangeFactor = this.aa.nextInt(23) * ((this.aa.nextInt(2) == 0) ? true : -1);
/* 314 */         this.rotationChangeFactor2 = this.aa.nextInt(23) * ((this.aa.nextInt(2) == 0) ? true : -1);
/* 315 */         if (PortalGun.getSettings("cubeBreaksGlassPanes") == 1) {
/*     */           
/* 317 */           int pX = (int)Math.floor(this.t + 3.0D * this.w);
/* 318 */           int pY = (int)Math.floor(this.u + 3.0D * this.x);
/* 319 */           int pZ = (int)Math.floor(this.v + 3.0D * this.y);
/*     */           
/* 321 */           if (this.p.a(pX, pY, pZ) == amj.bt.cm) {
/*     */             
/* 323 */             this.p.a(pX, pY, pZ, "random.glass", 0.6F, 1.0F + (this.aa.nextFloat() - this.aa.nextFloat()) * 0.2F);
/* 324 */             if (!this.p.J)
/*     */             {
/* 326 */               if (this.aa.nextInt(4) == 0) {
/*     */                 
/* 328 */                 this.p.f(2001, pX, pY, pZ, amj.bt.cm);
/* 329 */                 this.p.e(pX, pY, pZ, 0);
/*     */               } 
/*     */             }
/*     */           } 
/*     */         } 
/*     */         
/* 335 */         if (getBouncy() && !this.p.J) {
/*     */           
/* 337 */           this.x = (this.aa.nextFloat() * ((this.aa.nextInt(2) == 0) ? true : -1));
/* 338 */           this.w = this.aa.nextFloat() * Math.sin(this.A);
/* 339 */           this.y = this.aa.nextFloat() * Math.cos(this.A);
/*     */         } 
/*     */       } 
/* 342 */       if (this.wasCollided && !this.H && getBouncy())
/*     */       {
/* 344 */         this.p.a(this, "pg.phys_bouncy_cube_lg_", 0.2F, 1.0F);
/*     */       }
/* 346 */       if (this.E)
/*     */       {
/* 348 */         if (!getBouncy()) {
/*     */           
/* 350 */           this.rotationChangeFactor = 0.0F;
/* 351 */           this.rotationChangeFactor2 = 0.0F;
/* 352 */           this.A = (float)(this.A * 0.8D);
/* 353 */           this.w *= (this.aa.nextFloat() * 0.8F);
/* 354 */           this.x *= (this.aa.nextFloat() * 0.8F);
/* 355 */           this.y *= (this.aa.nextFloat() * 0.8F);
/*     */         } 
/*     */       }
/* 358 */       this.wasCollided = this.H;
/*     */     } 
/* 360 */     if (J());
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
/* 372 */     if (I())
/*     */     {
/* 374 */       setBouncy(false);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void x() {
/* 381 */     super.x();
/* 382 */     if (this.p.J)
/*     */     {
/* 384 */       for (int k2 = 0; k2 < 5; k2++) {
/*     */         
/* 386 */         float f3 = 0.25F;
/* 387 */         this.p.a("explode", this.t - this.w * f3, this.u - this.x * f3, this.v - this.y * f3, this.w, this.x, this.y);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean a(qx entityplayer) {
/* 394 */     if (d((lq)entityplayer) <= 3.0D) {
/*     */       
/* 396 */       um is = entityplayer.bI.g();
/* 397 */       if (!getFromDeployer()) {
/*     */         
/* 399 */         if (getType() == 1)
/*     */         {
/* 401 */           if (is != null && (is.b()).cg == amj.ah.cm) {
/*     */             
/* 403 */             if (!this.p.J) {
/*     */               
/* 405 */               if (!entityplayer.cc.d) {
/*     */                 
/* 407 */                 is.a--;
/* 408 */                 if (is.a == 0 && entityplayer.bI.c < 9 && entityplayer.bI.c >= 0)
/*     */                 {
/* 410 */                   entityplayer.bI.a[entityplayer.bI.c] = null;
/*     */                 }
/*     */               } 
/* 413 */               ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 414 */               DataOutputStream dataStream = new DataOutputStream(bytes);
/*     */               
/*     */               try {
/* 417 */                 dataStream.writeInt(this.k);
/* 418 */                 dataStream.writeInt(entityplayer.k);
/*     */               }
/* 420 */               catch (IOException e) {
/*     */                 
/* 422 */                 e.printStackTrace();
/*     */               } 
/*     */               
/* 425 */               PacketDispatcher.sendPacketToAllInDimension((eg)new da((short)PortalGun.getNetId(), (short)0, bytes.toByteArray()), this.p.v.h);
/* 426 */               setType(2);
/*     */             } 
/* 428 */             return true;
/*     */           } 
/*     */         }
/* 431 */         if (getType() == 2 && (is == null || is.c != uk.aW.cg || is.j() != 6))
/*     */         {
/* 433 */           if (!this.p.J) {
/*     */             
/* 435 */             ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 436 */             DataOutputStream dataStream = new DataOutputStream(bytes);
/*     */             
/*     */             try {
/* 439 */               dataStream.writeInt(this.k);
/* 440 */               dataStream.writeInt(entityplayer.k);
/*     */             }
/* 442 */             catch (IOException e) {
/*     */               
/* 444 */               e.printStackTrace();
/*     */             } 
/*     */             
/* 447 */             PacketDispatcher.sendPacketToAllInDimension((eg)new da((short)PortalGun.getNetId(), (short)0, bytes.toByteArray()), this.p.v.h);
/*     */ 
/*     */           
/*     */           }
/* 451 */           else if (is == null || is.c != uk.aW.cg || is.j() != 6) {
/* 452 */             return true;
/*     */           } 
/*     */         }
/*     */       } 
/* 456 */       if (is != null && is.c == uk.aW.cg && is.j() == 6) {
/*     */         
/* 458 */         entityplayer.bH();
/* 459 */         if (!this.p.J) {
/*     */           
/* 461 */           setBouncy(true);
/* 462 */           if (!entityplayer.cc.d) {
/*     */             
/* 464 */             is.a--;
/* 465 */             if (is.a == 0 && entityplayer.bI.c < 9 && entityplayer.bI.c >= 0)
/*     */             {
/* 467 */               entityplayer.bI.a[entityplayer.bI.c] = null;
/*     */             }
/*     */           } 
/*     */         } 
/* 471 */         return true;
/*     */       } 
/*     */     } 
/* 474 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public um getPickedResult(anz target) {
/* 480 */     return new um(PortalGun.itemMulti, 1, (getType() <= 2) ? (getType() - 1) : 6);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void d(int i) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(lh damagesource, int i) {
/* 490 */     if (PortalGun.getSettings("cubeIsInvincible") == 1 || getFromDeployer() || (damagesource.f() != null && d(damagesource.f()) > 3.0D))
/*     */     {
/* 492 */       return false;
/*     */     }
/*     */ 
/*     */     
/* 496 */     this.lastHit = 20;
/* 497 */     this.timesHit++;
/* 498 */     this.x += 0.1D;
/* 499 */     if (this.timesHit >= 5 && !this.L)
/*     */     {
/* 501 */       if (!this.p.J) {
/*     */         
/* 503 */         x();
/* 504 */         float f = 0.7F;
/* 505 */         double d = (this.p.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 506 */         double d1 = (this.p.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 507 */         double d2 = (this.p.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 508 */         px entityitem = new px(this.p, this.t + d, this.u + d1, this.v + d2, new um(PortalGun.itemMulti, 1, (getType() <= 2) ? (getType() - 1) : 6));
/* 509 */         entityitem.c = 10;
/* 510 */         this.p.d((lq)entityitem);
/*     */       } 
/*     */     }
/* 513 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void b(bq nbttagcompound) {
/* 519 */     nbttagcompound.a("type", (byte)getType());
/*     */     
/* 521 */     nbttagcompound.a("fromDeployer", getFromDeployer());
/* 522 */     nbttagcompound.a("bouncy", getBouncy());
/*     */     
/* 524 */     if (getFromDeployer() && this.deployer != null) {
/*     */       
/* 526 */       nbttagcompound.a("depX", this.deployer.l);
/* 527 */       nbttagcompound.a("depY", this.deployer.m);
/* 528 */       nbttagcompound.a("depZ", this.deployer.n);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   protected void a(bq nbttagcompound) {
/* 534 */     setType(nbttagcompound.c("type") & 0xFF);
/* 535 */     setFromDeployer(nbttagcompound.n("fromDeployer"));
/* 536 */     setBouncy(nbttagcompound.n("bouncy"));
/*     */     
/* 538 */     if (getFromDeployer())
/*     */     {
/* 540 */       this.nbt = nbttagcompound;
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float R() {
/* 547 */     return 0.0F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean av() {
/* 554 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityCube.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */