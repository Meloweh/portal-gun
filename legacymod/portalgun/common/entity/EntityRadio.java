/*     */ package portalgun.common.entity;
/*     */ 
/*     */ import anz;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import java.util.List;
/*     */ import lh;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import px;
/*     */ import qx;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class EntityRadio
/*     */   extends lq {
/*     */   public EntityRadio(xv world) {
/*  19 */     super(world);
/*     */     
/*  21 */     this.isOn = true;
/*  22 */     this.currentSound = 1;
/*  23 */     this.tickCounter = 0;
/*     */     
/*  25 */     a(0.4F, 0.4F);
/*  26 */     this.al = true;
/*     */   }
/*     */   public boolean isOn; public int currentSound;
/*     */   public int tickCounter;
/*     */   
/*     */   public EntityRadio(xv world, double d, double d1, double d2, float f) {
/*  32 */     this(world);
/*  33 */     b(d, d1, d2, f - 180.0F, 0.0F);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a() {}
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(bq tag) {
/*  44 */     this.currentSound = tag.d("currentSound");
/*  45 */     this.isOn = tag.n("isOn");
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void b(bq tag) {
/*  51 */     tag.a("currentSound", (short)this.currentSound);
/*  52 */     tag.a("isOn", this.isOn);
/*     */   }
/*     */ 
/*     */   
/*     */   public void dropAsItem() {
/*  57 */     if (!this.p.J) {
/*     */       
/*  59 */       double f1 = 0.5D;
/*  60 */       double d = (this.aa.nextDouble() - this.aa.nextDouble()) * f1;
/*  61 */       double d1 = this.aa.nextDouble() * f1;
/*  62 */       double d2 = (this.aa.nextDouble() - this.aa.nextDouble()) * f1;
/*  63 */       px entityitem = new px(this.p, this.t + d, this.u + d1, this.v + d2, new um(PortalGun.itemMulti, 1, 11));
/*  64 */       entityitem.c = 10;
/*  65 */       this.p.d((lq)entityitem);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(lh damagesource, int i) {
/*  72 */     if (PortalGun.getSettings("radioIsInvincible") != 1 && !this.p.J) {
/*     */       
/*  74 */       x();
/*  75 */       K();
/*  76 */       dropAsItem();
/*  77 */       return true;
/*     */     } 
/*  79 */     return (PortalGun.getSettings("radioIsInvincible") != 1);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void j_() {
/*  85 */     super.j_();
/*  86 */     f(300);
/*  87 */     this.A = 0.0F;
/*  88 */     if (this.isOn) {
/*     */       
/*  90 */       this.tickCounter--;
/*  91 */       if (this.tickCounter <= 0) {
/*     */         
/*  93 */         this.tickCounter = 20;
/*  94 */         this.p.a(this, "pg.radioloop.radioloop" + this.currentSound + "a", 0.2F, 1.0F);
/*  95 */         this.currentSound++;
/*  96 */         if (this.currentSound == 23) {
/*  97 */           this.currentSound = 1;
/*     */         }
/*     */       } 
/*     */     } 
/* 101 */     d(this.w, this.x, this.y);
/*     */     
/* 103 */     if (!PortalGun.isGrabbed(this))
/*     */     {
/* 105 */       if (!this.E) {
/*     */         
/* 107 */         this.x -= 0.03999999910593033D;
/* 108 */         this.w *= 0.98D;
/* 109 */         this.x *= 0.98D;
/* 110 */         this.y *= 0.98D;
/*     */       }
/*     */       else {
/*     */         
/* 114 */         this.w *= 0.5D;
/* 115 */         this.x *= 0.5D;
/* 116 */         this.y *= 0.5D;
/*     */       } 
/*     */     }
/*     */     
/* 120 */     List<lq> list = this.p.b(this, this.D.b(0.05000000298023224D + Math.abs(this.w), 0.0D + Math.abs(this.x), 0.05000000298023224D + Math.abs(this.y)));
/* 121 */     if (list != null && list.size() > 0)
/*     */     {
/* 123 */       for (int iq = 0; iq < list.size(); iq++) {
/*     */         
/* 125 */         lq entity = list.get(iq);
/* 126 */         if (entity.M() && entity.D.b < this.D.e)
/*     */         {
/* 128 */           if ((!(entity instanceof EntityCube) && !(entity instanceof EntityBlock)) || entity.D.e > this.D.b) {
/* 129 */             f(entity);
/*     */           }
/*     */         }
/*     */       } 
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean L() {
/* 152 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean M() {
/* 158 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float e() {
/* 164 */     return 0.3F;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void d(int i) {
/* 171 */     B();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(float f) {}
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public um getPickedResult(anz target) {
/* 183 */     return new um(PortalGun.itemMulti, 1, 11);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean a(qx entityplayer) {
/* 188 */     if (PortalGun.getSettings("radioCanBeTurnedOff") == 1) {
/*     */       
/* 190 */       this.isOn = !this.isOn;
/* 191 */       this.currentSound = 1;
/* 192 */       this.tickCounter = 0;
/* 193 */       entityplayer.bH();
/* 194 */       return true;
/*     */     } 
/* 196 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean av() {
/* 203 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityRadio.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */