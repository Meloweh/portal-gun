/*     */ package portalgun.client.model;
/*     */ 
/*     */ import awt;
/*     */ import axx;
/*     */ import lq;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ModelAPG
/*     */   extends awt
/*     */ {
/*     */   public axx base2;
/*     */   public axx leg2;
/*     */   public axx leg1;
/*     */   public axx leg3;
/*     */   public axx holder;
/*     */   public axx gunSideL;
/*     */   public axx gunColour;
/*     */   public axx gunBody;
/*     */   public axx gunGrip;
/*     */   public axx gunSideR;
/*     */   public axx gunCenterL;
/*     */   public axx gunCenterR;
/*     */   public axx gunCenter;
/*     */   public axx frontIndicator;
/*     */   public axx base1;
/*     */   public axx barrel;
/*     */   public axx[] rotatingModels;
/*     */   public axx[] bodyModels;
/*     */   public axx[] gunModels;
/*     */   public boolean hasGun;
/*     */   public int renderColour;
/*     */   
/*     */   public ModelAPG() {
/* 245 */     this.hasGun = false;
/*     */     
/* 247 */     this.renderColour = 6666239;
/*     */     this.base2 = new axx(this, 0, 15);
/*     */     this.base2.a(-4.0F, 0.0F, -4.0F, 8, 1, 8, 0.0F);
/*     */     this.base2.a(0.0F, 20.0F, 0.0F);
/*     */     this.base2.f = 0.0F;
/*     */     this.base2.g = 0.0F;
/*     */     this.base2.h = 0.0F;
/*     */     this.leg2 = new axx(this, 36, 0);
/*     */     this.leg2.a(-1.0F, 0.0F, -1.0F, 2, 6, 2, 0.0F);
/*     */     this.leg2.a(0.0F, 12.0F, 0.0F);
/*     */     this.leg2.f = 0.0F;
/*     */     this.leg2.g = 0.0F;
/*     */     this.leg2.h = 0.0F;
/*     */     this.leg1 = new axx(this, 32, 15);
/*     */     this.leg1.a(-2.0F, 0.0F, -2.0F, 4, 2, 4, 0.0F);
/*     */     this.leg1.a(0.0F, 18.0F, 0.0F);
/*     */     this.leg1.f = 0.0F;
/*     */     this.leg1.g = 0.0F;
/*     */     this.leg1.h = 0.0F;
/*     */     this.leg3 = new axx(this, 44, 0);
/*     */     this.leg3.a(-0.5F, 0.0F, -0.5F, 1, 6, 1, 0.0F);
/*     */     this.leg3.a(0.0F, 6.0F, 0.0F);
/*     */     this.leg3.f = 0.0F;
/*     */     this.leg3.g = 0.0F;
/*     */     this.leg3.h = 0.0F;
/*     */     this.holder = new axx(this, 48, 8);
/*     */     this.holder.a(-1.0F, -1.0F, -2.0F, 2, 1, 4, 0.0F);
/*     */     this.holder.a(0.0F, 6.0F, 0.0F);
/*     */     this.holder.f = 0.0F;
/*     */     this.holder.g = 0.0F;
/*     */     this.holder.h = 0.0F;
/*     */     this.gunSideL = new axx(this, 48, 0);
/*     */     this.gunSideL.i = true;
/*     */     this.gunSideL.a(-1.5F, -4.25F, -5.0F, 1, 3, 5, 0.0F);
/*     */     this.gunSideL.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunSideL.f = 0.0F;
/*     */     this.gunSideL.g = 0.0F;
/*     */     this.gunSideL.h = 0.0F;
/*     */     this.gunColour = new axx(this, 0, 15);
/*     */     this.gunColour.a(-0.5F, -4.3F, -2.0F, 1, 1, 1, 0.0F);
/*     */     this.gunColour.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunColour.f = 0.0F;
/*     */     this.gunColour.g = 0.0F;
/*     */     this.gunColour.h = 0.0F;
/*     */     this.gunBody = new axx(this, 12, 24);
/*     */     this.gunBody.a(-1.0F, -3.5F, -1.0F, 2, 2, 3, 0.0F);
/*     */     this.gunBody.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunBody.f = 0.0F;
/*     */     this.gunBody.g = 0.0F;
/*     */     this.gunBody.h = 0.0F;
/*     */     this.gunGrip = new axx(this, 48, 13);
/*     */     this.gunGrip.a(-1.5F, -3.1F, 1.0F, 3, 2, 2, 0.0F);
/*     */     this.gunGrip.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunGrip.f = 0.0F;
/*     */     this.gunGrip.g = 0.0F;
/*     */     this.gunGrip.h = 0.0F;
/*     */     this.gunSideR = new axx(this, 48, 0);
/*     */     this.gunSideR.a(0.5F, -4.25F, -5.0F, 1, 3, 5, 0.0F);
/*     */     this.gunSideR.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunSideR.f = 0.0F;
/*     */     this.gunSideR.g = 0.0F;
/*     */     this.gunSideR.h = 0.0F;
/*     */     this.gunCenterL = new axx(this, 0, 24);
/*     */     this.gunCenterL.i = true;
/*     */     this.gunCenterL.a(-1.05F, -4.25F, -5.0F, 1, 3, 5, 0.0F);
/*     */     this.gunCenterL.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunCenterL.f = 0.0F;
/*     */     this.gunCenterL.g = 0.0F;
/*     */     this.gunCenterL.h = 0.0F;
/*     */     this.gunCenterR = new axx(this, 0, 24);
/*     */     this.gunCenterR.a(0.05F, -4.25F, -5.0F, 1, 3, 5, 0.0F);
/*     */     this.gunCenterR.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunCenterR.f = 0.0F;
/*     */     this.gunCenterR.g = 0.0F;
/*     */     this.gunCenterR.h = 0.0F;
/*     */     this.gunCenter = new axx(this, 0, 0);
/*     */     this.gunCenter.a(-0.5F, -3.75F, -4.5F, 1, 2, 4, 0.0F);
/*     */     this.gunCenter.a(0.0F, 6.0F, 0.0F);
/*     */     this.gunCenter.f = 0.0F;
/*     */     this.gunCenter.g = 0.0F;
/*     */     this.gunCenter.h = 0.0F;
/*     */     this.frontIndicator = new axx(this, 0, 6);
/*     */     this.frontIndicator.a(1.0F, -1.0F, -2.0F, 1, 2, 4, 0.0F);
/*     */     this.frontIndicator.a(0.0F, 6.0F, 0.0F);
/*     */     this.frontIndicator.f = 0.0F;
/*     */     this.frontIndicator.g = 0.0F;
/*     */     this.frontIndicator.h = 0.0F;
/*     */     this.base1 = new axx(this, 0, 0);
/*     */     this.base1.a(-6.0F, 0.0F, -6.0F, 12, 3, 12, 0.0F);
/*     */     this.base1.a(0.0F, 21.0F, 0.0F);
/*     */     this.base1.f = 0.0F;
/*     */     this.base1.g = 0.0F;
/*     */     this.base1.h = 0.0F;
/*     */     this.barrel = new axx(this, 22, 25);
/*     */     this.barrel.a(-1.0F, -3.6F, 2.0F, 2, 2, 2, 0.0F);
/*     */     this.barrel.a(0.0F, 6.0F, 0.0F);
/*     */     this.barrel.f = 0.0F;
/*     */     this.barrel.g = 0.0F;
/*     */     this.barrel.h = 0.0F;
/*     */     this.rotatingModels = new axx[] { this.leg1, this.leg2, this.leg3, this.holder, this.frontIndicator };
/*     */     this.bodyModels = new axx[] { this.base2, this.base1 };
/*     */     this.gunModels = new axx[] { this.gunSideL, this.gunGrip, this.gunSideR, this.gunCenterL, this.gunCenterR, this.gunCenter, this.barrel };
/*     */   }
/*     */   
/*     */   public void a(lq entity, float f, float f1, float f2, float f3, float f4, float f5) {
/*     */     a(f, f1, f2, f3, f4, f5, entity);
/*     */     for (int i = 0; i < this.rotatingModels.length; i++)
/*     */       this.rotatingModels[i].a(f5); 
/*     */     for (int j = 0; j < this.bodyModels.length; j++)
/*     */       this.bodyModels[j].a(f5); 
/*     */     if (this.hasGun) {
/*     */       for (int k = 0; k < this.gunModels.length; k++)
/*     */         this.gunModels[k].a(f5); 
/*     */       float ff = (this.renderColour >> 16 & 0xFF) / 255.0F;
/*     */       float ff1 = (this.renderColour >> 8 & 0xFF) / 255.0F;
/*     */       float ff2 = (this.renderColour & 0xFF) / 255.0F;
/*     */       float ff3 = 0.5F;
/*     */       float ff10 = ff3 * ff;
/*     */       float ff13 = ff3 * ff1;
/*     */       float ff16 = ff3 * ff2;
/*     */       float ff19 = 1.2F;
/*     */       GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*     */       this.gunColour.a(f5);
/*     */       this.gunBody.a(f5);
/*     */       GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */     } 
/*     */   }
/*     */   
/*     */   public void a(float f, float f1, float f2, float f3, float f4, float f5, lq ent) {
/*     */     for (int i = 0; i < this.rotatingModels.length; i++)
/*     */       (this.rotatingModels[i]).g = f3 / 57.29578F; 
/*     */     for (int j = 0; j < this.gunModels.length; j++) {
/*     */       (this.gunModels[j]).g = f3 / 57.29578F;
/*     */       if (this.hasGun) {
/*     */         (this.gunModels[j]).d = 6.0F;
/*     */       } else {
/*     */         (this.gunModels[j]).d = 29.0F;
/*     */       } 
/*     */     } 
/*     */     this.gunColour.g = f3 / 57.29578F;
/*     */     this.gunBody.g = f3 / 57.29578F;
/*     */     if (this.hasGun) {
/*     */       this.gunColour.d = 6.0F;
/*     */       this.gunBody.d = 6.0F;
/*     */     } else {
/*     */       this.gunColour.d = 29.0F;
/*     */       this.gunBody.d = 29.0F;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/model/ModelAPG.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */