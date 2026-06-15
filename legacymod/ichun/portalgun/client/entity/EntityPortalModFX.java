/*     */ package portalgun.client.entity;
/*     */ 
/*     */ import agb;
/*     */ import akq;
/*     */ import aze;
/*     */ import bao;
/*     */ import ke;
/*     */ import portalgun.common.entity.EntityPortalBall;
/*     */ import xv;
/*     */ 
/*     */ public class EntityPortalModFX
/*     */   extends aze {
/*     */   public EntityPortalModFX(xv world, double d, double d1, double d2, EntityPortalBall ball) {
/*  14 */     super(world, d, d1, d2, 0.0D, 0.0D, 0.0D);
/*  15 */     double dx = 0.1D;
/*  16 */     this.w = (Math.random() - Math.random()) * dx;
/*  17 */     this.x = (Math.random() - Math.random()) * 0.75D + 0.1D;
/*  18 */     this.y = (Math.random() - Math.random()) * dx;
/*  19 */     this.h = 0.0F;
/*  20 */     this.i = 0.0F;
/*  21 */     this.j = 0.0F;
/*  22 */     this.f *= 1.2F;
/*  23 */     this.colour = ball.getRendColour();
/*  24 */     this.txIndex = (int)(Math.random() * 4.0D);
/*  25 */     a(this.txIndex);
/*  26 */     a(0.01F, 0.01F);
/*  27 */     this.g = 0.06F;
/*  28 */     this.e = (int)(12.0D / (Math.random() * 0.8D + 0.2D));
/*     */   }
/*     */   private int txIndex;
/*     */   private int colour;
/*     */   
/*     */   public EntityPortalModFX(xv world, double d, double d1, double d2, int clr) {
/*  34 */     super(world, d, d1, d2, 0.0D, 0.0D, 0.0D);
/*  35 */     double dx = 0.1D;
/*  36 */     this.w = (Math.random() - Math.random()) * dx;
/*  37 */     this.x = (Math.random() - Math.random()) * 0.2D + 0.1D;
/*  38 */     this.y = (Math.random() - Math.random()) * dx;
/*  39 */     this.h = 0.0F;
/*  40 */     this.i = 0.0F;
/*  41 */     this.j = 0.0F;
/*  42 */     this.f *= 1.2F;
/*  43 */     this.colour = clr;
/*  44 */     this.txIndex = (int)(Math.random() * 2.0D);
/*  45 */     a(this.txIndex);
/*  46 */     a(0.01F, 0.01F);
/*  47 */     this.g = 0.06F;
/*  48 */     this.e = (int)(12.0D / (Math.random() * 0.8D + 0.2D));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(bao tessellator, float f, float f1, float f2, float f3, float f4, float f5) {
/*  54 */     float f6 = (this.txIndex % 16) / 16.0F;
/*  55 */     float f7 = f6 + 0.0624375F;
/*  56 */     float f8 = (this.txIndex / 16) / 16.0F;
/*  57 */     float f9 = f8 + 0.0624375F;
/*  58 */     float f10 = 0.1F * this.f;
/*  59 */     float f11 = (float)(this.q + (this.t - this.q) * f - at);
/*  60 */     float f12 = (float)(this.r + (this.u - this.r) * f - au);
/*  61 */     float f13 = (float)(this.s + (this.v - this.s) * f - av);
/*  62 */     float f14 = 1.0F;
/*     */     
/*  64 */     int ll = this.colour;
/*  65 */     float ff = (ll >> 16 & 0xFF) / 255.0F;
/*  66 */     float ff1 = (ll >> 8 & 0xFF) / 255.0F;
/*  67 */     float ff2 = (ll & 0xFF) / 255.0F;
/*  68 */     float ff3 = 0.5F;
/*  69 */     float ff10 = ff3 * ff;
/*  70 */     float ff13 = ff3 * ff1;
/*  71 */     float ff16 = ff3 * ff2;
/*  72 */     float ff19 = 1.8F;
/*  73 */     tessellator.a(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.6F);
/*     */ 
/*     */     
/*  76 */     tessellator.a((f11 - f1 * f10 - f4 * f10), (f12 - f2 * f10), (f13 - f3 * f10 - f5 * f10), f7, f9);
/*  77 */     tessellator.a((f11 - f1 * f10 + f4 * f10), (f12 + f2 * f10), (f13 - f3 * f10 + f5 * f10), f7, f8);
/*  78 */     tessellator.a((f11 + f1 * f10 + f4 * f10), (f12 + f2 * f10), (f13 + f3 * f10 + f5 * f10), f6, f8);
/*  79 */     tessellator.a((f11 + f1 * f10 - f4 * f10), (f12 - f2 * f10), (f13 + f3 * f10 - f5 * f10), f6, f9);
/*     */   }
/*     */ 
/*     */   
/*     */   public float getEntityBrightness(float f) {
/*  84 */     float f1 = c(f);
/*  85 */     float f2 = this.d / this.e;
/*  86 */     f2 *= f2;
/*  87 */     f2 *= f2;
/*  88 */     return f1 * (1.0F - f2) + f2;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void j_() {
/*  94 */     this.q = this.t;
/*  95 */     this.r = this.u;
/*  96 */     this.s = this.v;
/*  97 */     this.x -= this.g;
/*  98 */     d(this.w, this.x, this.y);
/*  99 */     this.w *= 0.9800000190734863D;
/* 100 */     this.x *= 0.9800000190734863D;
/* 101 */     this.y *= 0.9800000190734863D;
/* 102 */     if (this.e-- <= 0)
/*     */     {
/* 104 */       x();
/*     */     }
/* 106 */     if (this.E) {
/*     */       
/* 108 */       if (Math.random() < 0.5D)
/*     */       {
/* 110 */         x();
/*     */       }
/* 112 */       this.w *= 0.699999988079071D;
/* 113 */       this.y *= 0.699999988079071D;
/*     */     } 
/* 115 */     agb material = this.p.g(ke.c(this.t), ke.c(this.u), ke.c(this.v));
/* 116 */     if (material.d() || material.a()) {
/*     */       
/* 118 */       double d = ((ke.c(this.u) + 1) - akq.d(this.p.h(ke.c(this.t), ke.c(this.u), ke.c(this.v))));
/* 119 */       if (this.u < d)
/*     */       {
/* 121 */         x();
/*     */       }
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/entity/EntityPortalModFX.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */