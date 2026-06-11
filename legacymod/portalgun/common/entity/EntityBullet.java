/*     */ package portalgun.common.entity;
/*     */ 
/*     */ import amj;
/*     */ import anz;
/*     */ import aob;
/*     */ import bq;
/*     */ import java.util.List;
/*     */ import ke;
/*     */ import lq;
/*     */ import md;
/*     */ import portalgun.common.PortalGun;
/*     */ import xv;
/*     */ 
/*     */ public class EntityBullet extends lq {
/*     */   public EntityTurret ept;
/*     */   public int liveTime;
/*     */   public boolean justSpawned;
/*     */   
/*  19 */   public EntityBullet(xv world) { super(world);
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
/* 309 */     this.justSpawned = false; this.liveTime = 0; this.justSpawned = true; this.O = 0.0F; this.l = 10.0D; this.ept = null; a(0.0625F, 0.03125F); } public EntityBullet(xv world, EntityTurret turret, int barrel) { super(world); this.justSpawned = false;
/*     */     a(0.0625F, 0.03125F);
/*     */     b(turret.t, turret.u + turret.e(), turret.v, turret.z, turret.A);
/*     */     if (barrel == 1 || barrel == 3) {
/*     */       this.u += 0.06D;
/*     */     } else if (barrel == 2 || barrel == 4) {
/*     */       this.u -= 0.06D;
/*     */     } 
/*     */     if (barrel == 1 || barrel == 2) {
/*     */       this.t += 0.23D * Math.cos(turret.aw / 57.29577951308232D);
/*     */       this.v += 0.23D * Math.sin(turret.aw / 57.29577951308232D);
/*     */     } else if (barrel == 3 || barrel == 4) {
/*     */       this.t -= 0.23D * Math.cos(turret.aw / 57.29577951308232D);
/*     */       this.v -= 0.23D * Math.sin(turret.aw / 57.29577951308232D);
/*     */     } 
/*     */     this.justSpawned = true;
/*     */     this.ept = turret;
/*     */     this.ag.b(16, Integer.valueOf(this.ept.k));
/*     */     this.O = 0.0F;
/*     */     this.l = 10.0D;
/*     */     this.w = (-ke.a(this.z / 180.0F * 3.141593F) * ke.b(this.A / 180.0F * 3.141593F));
/*     */     this.y = (ke.b(this.z / 180.0F * 3.141593F) * ke.b(this.A / 180.0F * 3.141593F));
/*     */     this.x = -ke.a(this.A / 180.0F * 3.141593F);
/*     */     b(this.t + this.w * 0.75D, this.u + this.x * 0.75D, this.v + this.y * 0.75D);
/*     */     calcVelo(this.w, this.x, this.y, 3.999F, 2.8F); }
/*     */ 
/*     */   
/*     */   public EntityBullet(xv world, double d, double d1, double d2) {
/*     */     this(world);
/*     */     b(d, d1, d2);
/*     */     this.p.a(this, "pg.turret.shoot", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/*     */   }
/*     */   
/*     */   public void calcVelo(double d, double d1, double d2, float f, float f1) {
/*     */     float f2 = ke.a(d * d + d1 * d1 + d2 * d2);
/*     */     d /= f2;
/*     */     d1 /= f2;
/*     */     d2 /= f2;
/*     */     d += this.aa.nextGaussian() * 0.007499999832361937D * f1;
/*     */     d1 += this.aa.nextGaussian() * 0.007499999832361937D * f1;
/*     */     d2 += this.aa.nextGaussian() * 0.007499999832361937D * f1;
/*     */     d *= f;
/*     */     d1 *= f;
/*     */     d2 *= f;
/*     */     this.w = d;
/*     */     this.x = d1;
/*     */     this.y = d2;
/*     */     float f3 = ke.a(d * d + d2 * d2);
/*     */     this.B = this.z = (float)(Math.atan2(d, d2) * 180.0D / 3.1415927410125732D);
/*     */     this.C = this.A = (float)(Math.atan2(d1, f3) * 180.0D / 3.1415927410125732D);
/*     */   }
/*     */   
/*     */   protected void a() {
/*     */     this.ag.a(16, Integer.valueOf(0));
/*     */   }
/*     */   
/*     */   public void j_() {
/*     */     super.j_();
/*     */     if (this.liveTime > Math.ceil((PortalGun.getSettings("turretRange") + 5.0D) / 4.0D))
/*     */       x(); 
/*     */     if (this.justSpawned) {
/*     */       this.justSpawned = false;
/*     */       if (this.p.J) {
/*     */         if (this.ept == null && this.p instanceof ayh) {
/*     */           lq ent = ((ayh)this.p).a(this.ag.c(16));
/*     */           if (ent != null && ent instanceof EntityTurret)
/*     */             this.ept = this.ept; 
/*     */         } 
/*     */       } else {
/*     */         b(this.t + this.w / 16.0D, this.u + this.x / 16.0D, this.v + this.y / 16.0D);
/*     */         if (this.p.a((int)Math.floor(this.t), (int)Math.floor(this.u), (int)Math.floor(this.v)) == amj.P.cm) {
/*     */           x();
/*     */           return;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     aob vec3d = this.p.S().a(this.t, this.u, this.v);
/*     */     aob vec3d1 = this.p.S().a(this.t + this.w, this.u + this.x, this.v + this.y);
/*     */     anz movingobjectposition = this.p.a(vec3d, vec3d1);
/*     */     vec3d = this.p.S().a(this.t, this.u, this.v);
/*     */     vec3d1 = this.p.S().a(this.t + this.w, this.u + this.x, this.v + this.y);
/*     */     if (movingobjectposition != null)
/*     */       vec3d1 = this.p.S().a(movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e); 
/*     */     lq entity = null;
/*     */     List<lq> list = this.p.b(this, this.D.a(this.w, this.x, this.y).b(0.25D, 0.25D, 0.25D));
/*     */     double d = 0.0D;
/*     */     for (int j = 0; j < list.size(); j++) {
/*     */       lq entity1 = list.get(j);
/*     */       if (entity1.L() && !(entity1 instanceof px) && !(entity1 instanceof qz) && entity1 != this.ept) {
/*     */         float f2 = 0.3F;
/*     */         anw axisalignedbb = entity1.D.b(f2, f2, f2);
/*     */         anz movingobjectposition1 = axisalignedbb.a(vec3d, vec3d1);
/*     */         if (movingobjectposition1 != null) {
/*     */           double d1 = vec3d.d(movingobjectposition1.f);
/*     */           if (d1 < d || d == 0.0D) {
/*     */             entity = entity1;
/*     */             d = d1;
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     if (entity != null)
/*     */       movingobjectposition = new anz(entity); 
/*     */     if (movingobjectposition != null)
/*     */       if (movingobjectposition.g != null) {
/*     */         if (movingobjectposition.g instanceof md) {
/*     */           md entityliving = (md)movingobjectposition.g;
/*     */           if (entityliving != this.ept) {
/*     */             if (entityliving instanceof EntityTurret) {
/*     */               EntityTurret ept1 = (EntityTurret)entityliving;
/*     */               if (ept1.ffTime <= 0 && (!this.p.J || (this.p.J && !this.justSpawned)))
/*     */                 ept1.ffTime = 60; 
/*     */             } else if (this.aa.nextInt(5) == 0) {
/*     */               if (!this.p.J) {
/*     */                 entityliving.a((lh)new li("arrow", (lq)this.ept), PortalGun.getSettings("turretDamage"));
/*     */                 this.p.a(movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e, "pg.turret.flesh_impact_bullet", 0.15F, 1.0F);
/*     */               } 
/*     */             } else if (this.p.J) {
/*     */               if (entityliving == (Minecraft.x()).h)
/*     */                 if (this.aa.nextInt(4) == 0)
/*     */                   (Minecraft.x()).A.a("pg.turret.bulletltor", (float)movingobjectposition.f.c, (float)movingobjectposition.f.d, (float)movingobjectposition.f.e, 0.1F, 1.0F);  
/*     */             } 
/*     */             x();
/*     */           } 
/*     */         } 
/*     */         if (movingobjectposition.g instanceof EntityCube || movingobjectposition.g instanceof EntityRadio) {
/*     */           this.p.a(movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e, "pg.turret.ric", 0.05F, 1.3F);
/*     */           x();
/*     */         } 
/*     */       } else {
/*     */         int xTile = movingobjectposition.b;
/*     */         int yTile = movingobjectposition.c;
/*     */         int zTile = movingobjectposition.d;
/*     */         int inTile = this.p.a(xTile, yTile, zTile);
/*     */         if (inTile == amj.bs.cm) {
/*     */           b(movingobjectposition.f.c + this.w / 10.0D, movingobjectposition.f.d + this.x / 10.0D, movingobjectposition.f.e + this.y / 10.0D);
/*     */         } else {
/*     */           if (this.p.g(xTile, yTile, zTile) == agb.r) {
/*     */             if (!this.p.J && PortalGun.getSettings("turretBulletsBreakGlass") > 0)
/*     */               if (this.aa.nextInt(4) == 0)
/*     */                 if (inTile == amj.P.cm && PortalGun.getSettings("turretBulletsBreakGlass") == 2) {
/*     */                   this.p.f(2001, xTile, yTile, zTile, amj.P.cm);
/*     */                   this.p.e(xTile, yTile, zTile, 0);
/*     */                 } else if (inTile == amj.bt.cm) {
/*     */                   this.p.f(2001, xTile, yTile, zTile, amj.bt.cm);
/*     */                   this.p.e(xTile, yTile, zTile, 0);
/*     */                 }   
/*     */             this.p.a(movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e, "random.glass", 0.1F, 1.0F + (this.aa.nextFloat() - this.aa.nextFloat()) * 0.2F);
/*     */           } else {
/*     */             this.p.a(movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e, "pg.turret.ric", 0.05F, 1.0F);
/*     */           } 
/*     */           if (this.p.J)
/*     */             PortalGun.proxy.spawnParticle((lq)null, 1, movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e, inTile, movingobjectposition.e, this.p.h(xTile, yTile, zTile)); 
/*     */           x();
/*     */         } 
/*     */       }  
/*     */     float f1 = ke.a(this.w * this.w + this.y * this.y);
/*     */     this.z = (float)(Math.atan2(this.w, this.y) * 180.0D / 3.1415927410125732D);
/*     */     for (this.A = (float)(Math.atan2(this.x, f1) * 180.0D / 3.1415927410125732D); this.A - this.C < -180.0F; this.C -= 360.0F);
/*     */     for (; this.A - this.C >= 180.0F; this.C += 360.0F);
/*     */     for (; this.z - this.B < -180.0F; this.B -= 360.0F);
/*     */     for (; this.z - this.B >= 180.0F; this.B += 360.0F);
/*     */     this.A = this.C + (this.A - this.C) * 0.2F;
/*     */     this.z = this.B + (this.z - this.B) * 0.2F;
/*     */     if (I()) {
/*     */       float f3 = 0.25F;
/*     */       this.p.a("bubble", this.t - this.w * f3, this.u - this.x * f3, this.v - this.y * f3, this.w, this.x, this.y);
/*     */       x();
/*     */     } 
/*     */     if (J())
/*     */       x(); 
/*     */     this.q = this.t;
/*     */     this.r = this.u;
/*     */     this.s = this.v;
/*     */     this.t += this.w;
/*     */     this.u += this.x;
/*     */     this.v += this.y;
/*     */     b(this.t, this.u, this.v);
/*     */     this.liveTime++;
/*     */   }
/*     */   
/*     */   public boolean c(bq par1NBTTagCompound) {
/*     */     return false;
/*     */   }
/*     */   
/*     */   public void b(bq nbttagcompound) {}
/*     */   
/*     */   public void a(bq nbttagcompound) {}
/*     */   
/*     */   public float R() {
/*     */     return 0.0F;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityBullet.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */