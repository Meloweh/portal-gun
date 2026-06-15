/*     */ package portalgun.client.render;
/*     */ import anw;
/*     */ import anz;
/*     */ import aob;
/*     */ import bao;
/*     */ import java.util.List;
/*     */ import ke;
/*     */ import lq;
/*     */ import md;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.client.model.ModelTurret;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityTurret;
/*     */ 
/*     */ public class RenderTurret extends bby {
/*     */   public RenderTurret() {
/*  17 */     super((awt)new ModelTurret(), 0.5F);
/*  18 */     this.modelTurret = (ModelTurret)this.i;
/*     */   }
/*     */   private ModelTurret modelTurret;
/*     */   
/*     */   protected void preRenderScale(EntityTurret entityportalturret, float f) {
/*  23 */     float scale = 1.15F;
/*  24 */     GL11.glScalef(scale, scale, scale);
/*     */   }
/*     */ 
/*     */   
/*     */   protected void a(md entityliving, float f) {
/*  29 */     preRenderScale((EntityTurret)entityliving, f);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderTurret(EntityTurret turret, double d, double d1, double d2, float f, float f1) {
/*  35 */     this.modelTurret.retraction = turret.retraction;
/*  36 */     this.modelTurret.prevRetraction = turret.prevRetraction;
/*     */     
/*  38 */     this.modelTurret.bouncy = turret.getBouncy();
/*  39 */     super.a((md)turret, d, d1, d2, f, f1);
/*     */     
/*  41 */     if (turret.aU() > 0 && !PortalGun.isGrabbed((lq)turret) && !turret.offLaser && !turret.singing && !turret.getBouncy() && PortalGun.getSettings("renderTurretLaser") == 1) {
/*     */       
/*  43 */       bao tessellator = bao.a;
/*  44 */       float f9 = (turret.B + (turret.z - turret.B) * f1) * 3.141593F / 180.0F;
/*  45 */       double d3 = ke.a(f9);
/*  46 */       double d5 = ke.b(f9);
/*  47 */       float f11 = turret.g(f1);
/*  48 */       float f12 = ke.a(ke.c(f11) * 3.141593F);
/*  49 */       aob vec3d = turret.p.S().a(-0.5D, 0.03D, 0.8D);
/*  50 */       vec3d.a(-(turret.C + (turret.A - turret.C) * f1) * 3.141593F / 180.0F);
/*  51 */       vec3d.b(-(turret.B + (turret.z - turret.B) * f1) * 3.141593F / 180.0F);
/*  52 */       vec3d.b(f12 * 0.5F);
/*  53 */       vec3d.a(-f12 * 0.7F);
/*  54 */       double dx = 0.0D;
/*  55 */       double dz = 0.0D;
/*     */       
/*  57 */       dx -= 0.37D * Math.sin(turret.aw / 57.29577951308232D);
/*  58 */       dz += 0.37D * Math.cos(turret.aw / 57.29577951308232D);
/*     */       
/*  60 */       double ddd = (-ke.a((turret.z + (turret.z - turret.B) * f1) / 180.0F * 3.141593F) * ke.b((turret.A + (turret.A - turret.C) * f1) / 180.0F * 3.141593F));
/*  61 */       double ddd1 = (ke.b((turret.z + (turret.z - turret.B) * f1) / 180.0F * 3.141593F) * ke.b((turret.A + (turret.A - turret.C) * f1) / 180.0F * 3.141593F));
/*  62 */       double ddd2 = -ke.a((turret.A + (turret.A - turret.C) * f1) / 180.0F * 3.141593F);
/*  63 */       float ff = PortalGun.getSettings("turretRange");
/*  64 */       float f2 = ke.a(ddd * ddd + ddd1 * ddd1 + ddd2 * ddd2);
/*  65 */       ddd /= f2;
/*  66 */       ddd1 /= f2;
/*  67 */       ddd2 /= f2;
/*  68 */       ddd *= ff;
/*  69 */       ddd1 *= ff;
/*  70 */       ddd2 *= ff;
/*     */       
/*  72 */       aob vec3dd = turret.p.S().a(turret.t, turret.u + turret.e(), turret.v);
/*  73 */       aob vec3d1 = turret.p.S().a(turret.t + ddd, turret.u + turret.e() + ddd2, turret.v + ddd1);
/*  74 */       anz mop = turret.rayTrace(vec3dd, vec3d1, false, true, false, true);
/*  75 */       vec3dd = turret.p.S().a(turret.t, turret.u + turret.e(), turret.v);
/*  76 */       vec3d1 = turret.p.S().a(turret.t + ddd, turret.u + turret.e() + ddd2, turret.v + ddd1);
/*  77 */       if (mop != null)
/*     */       {
/*  79 */         vec3d1 = turret.p.S().a(mop.f.c, mop.f.d, mop.f.e);
/*     */       }
/*  81 */       lq entity = null;
/*  82 */       List<lq> list = turret.p.b((lq)turret, turret.D.a(ddd, ddd2, ddd1).b(1.0D, 1.0D, 1.0D));
/*  83 */       double dd = 0.0D;
/*  84 */       for (int l = 0; l < list.size(); l++) {
/*     */         
/*  86 */         lq entity1 = list.get(l);
/*  87 */         if (entity1.L() && entity1 != turret) {
/*     */ 
/*     */ 
/*     */           
/*  91 */           float f5 = 0.3F;
/*  92 */           anw axisalignedbb1 = entity1.D.b(f5, f5, f5);
/*  93 */           anz movingobjectposition1 = axisalignedbb1.a(vec3dd, vec3d1);
/*  94 */           if (movingobjectposition1 != null) {
/*     */ 
/*     */ 
/*     */             
/*  98 */             double dd1 = vec3dd.d(movingobjectposition1.f);
/*  99 */             if (dd1 < dd || dd == 0.0D)
/*     */             
/* 101 */             { entity = entity1;
/* 102 */               dd = dd1; } 
/*     */           } 
/*     */         } 
/* 105 */       }  if (entity != null)
/*     */       {
/* 107 */         mop = new anz(entity);
/*     */       }
/* 109 */       if (mop != null)
/*     */       {
/* 111 */         if (mop.g != null) {
/*     */           
/* 113 */           ddd *= (turret.d(mop.g) / ff) * 0.95D;
/* 114 */           ddd1 *= (turret.d(mop.g) / ff) * 0.95D;
/* 115 */           ddd2 *= (turret.d(mop.g) / ff) * 0.95D;
/* 116 */           ddd -= dx;
/* 117 */           ddd1 -= dz;
/*     */         }
/*     */         else {
/*     */           
/* 121 */           ddd = mop.f.c - turret.t - dx;
/* 122 */           ddd2 = mop.f.d - turret.u + turret.e();
/* 123 */           ddd1 = mop.f.e - turret.v - dz;
/*     */         } 
/*     */       }
/* 126 */       GL11.glDisable(3553);
/* 127 */       GL11.glDisable(2896);
/* 128 */       GL11.glEnable(3042);
/* 129 */       GL11.glBlendFunc(770, 771);
/* 130 */       GL11.glLineWidth(2.0F);
/* 131 */       tessellator.b(3);
/* 132 */       tessellator.a(255, 0, 0, 150);
/* 133 */       int j = 16;
/* 134 */       for (int k = 0; k <= j; k++) {
/*     */         
/* 136 */         float f13 = k / j;
/* 137 */         tessellator.a(d + dx + ddd * f13, d1 + turret.e() + ddd2 * f13, d2 + dz + ddd1 * f13);
/*     */       } 
/*     */       
/* 140 */       tessellator.a();
/* 141 */       GL11.glDisable(3042);
/* 142 */       GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/* 143 */       GL11.glEnable(2896);
/* 144 */       GL11.glEnable(3553);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(md entityliving, double d, double d1, double d2, float f, float f1) {
/* 151 */     renderTurret((EntityTurret)entityliving, d, d1, d2, f, f1);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(lq entity, double d, double d1, double d2, float f, float f1) {
/* 157 */     renderTurret((EntityTurret)entity, d, d1, d2, f, f1);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderTurret.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */