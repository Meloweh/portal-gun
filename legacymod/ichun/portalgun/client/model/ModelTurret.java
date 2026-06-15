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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ModelTurret
/*     */   extends awt
/*     */ {
/*     */   public axx frontR;
/*     */   public axx frontLegR;
/*     */   public axx frontLegL;
/*     */   public axx frontL;
/*     */   public axx sideL;
/*     */   public axx sideR;
/*     */   public axx mainBodySR;
/*     */   public axx eye;
/*     */   public axx back;
/*     */   public axx backLeg;
/*     */   public axx backProng3;
/*     */   public axx backProng1;
/*     */   public axx backProng2;
/*     */   public axx mainBodyCR;
/*     */   public axx mainBodySL;
/*     */   public axx mainBodyCL;
/*     */   public axx mainBodyFT;
/*     */   public axx frontLProng1;
/*     */   public axx frontLProng2;
/*     */   public axx frontLProng3;
/*     */   public axx frontLProng4;
/*     */   public axx frontRProng1;
/*     */   public axx frontRProng2;
/*     */   public axx frontRProng3;
/*     */   public axx frontRProng4;
/*     */   public axx sideSupportR;
/*     */   public axx sideSupportL;
/*     */   public axx sideGunR;
/*     */   public axx sideGunL;
/*     */   public axx barrelTopR;
/*     */   public axx barrelBottomR;
/*     */   public axx barrelTopL;
/*     */   public axx barrelBottomL;
/*     */   public axx[] movingModels;
/*     */   public axx[] bodyModels;
/*     */   public axx[] rightArmModels;
/*     */   public axx[] leftArmModels;
/*     */   public int retraction;
/*     */   public int prevRetraction;
/*     */   public boolean bouncy;
/*     */   
/*     */   public ModelTurret() {
/* 393 */     this.retraction = 0;
/* 394 */     this.prevRetraction = 0;
/* 395 */     this.bouncy = false;
/*     */     this.frontR = new axx(this, 0, 17);
/*     */     this.frontR.a(-2.0F, 0.0F, 0.0F, 2, 4, 1, 0.0F);
/*     */     this.frontR.a(-1.5F, 16.2F, -4.0F);
/*     */     this.frontR.f = -1.1752698F;
/*     */     this.frontR.g = 0.45202282F;
/*     */     this.frontR.h = 0.0F;
/*     */     this.frontLegR = new axx(this, 6, 17);
/*     */     this.frontLegR.a(-1.0F, 0.0F, 0.0F, 1, 6, 1, 0.0F);
/*     */     this.frontLegR.a(-3.5F, 18.0F, -7.0F);
/*     */     this.frontLegR.f = -0.18081611F;
/*     */     this.frontLegR.g = 0.45202282F;
/*     */     this.frontLegR.h = 0.0F;
/*     */     this.frontLegL = new axx(this, 6, 17);
/*     */     this.frontLegL.a(0.0F, 0.0F, 0.0F, 1, 6, 1, 0.0F);
/*     */     this.frontLegL.a(3.5F, 18.0F, -7.0F);
/*     */     this.frontLegL.f = -0.18081109F;
/*     */     this.frontLegL.g = -0.4520277F;
/*     */     this.frontLegL.h = 0.0F;
/*     */     this.frontL = new axx(this, 0, 17);
/*     */     this.frontL.a(0.0F, 0.0F, 0.0F, 2, 4, 1, 0.0F);
/*     */     this.frontL.a(1.5F, 16.2F, -4.0F);
/*     */     this.frontL.f = -1.1752721F;
/*     */     this.frontL.g = -0.4520277F;
/*     */     this.frontL.h = 0.0F;
/*     */     this.sideL = new axx(this, 14, 0);
/*     */     this.sideL.i = true;
/*     */     this.sideL.a(2.8F, -4.5F, -2.0F, 1, 9, 4, 0.0F);
/*     */     this.sideL.a(1.5F, 10.5F, -2.0F);
/*     */     this.sideL.f = 0.0F;
/*     */     this.sideL.g = 0.0F;
/*     */     this.sideL.h = 0.0F;
/*     */     this.sideR = new axx(this, 14, 0);
/*     */     this.sideR.a(-3.8F, -4.5F, -2.0F, 1, 9, 4, 0.0F);
/*     */     this.sideR.a(-1.5F, 10.5F, -2.0F);
/*     */     this.sideR.f = 0.0F;
/*     */     this.sideR.g = 0.0F;
/*     */     this.sideR.h = 0.0F;
/*     */     this.mainBodySR = new axx(this, 10, 13);
/*     */     this.mainBodySR.i = true;
/*     */     this.mainBodySR.a(-1.5F, 0.0F, -3.0F, 1, 11, 6, 0.0F);
/*     */     this.mainBodySR.a(0.0F, 5.0F, -2.0F);
/*     */     this.mainBodySR.f = 0.0F;
/*     */     this.mainBodySR.g = 0.0F;
/*     */     this.mainBodySR.h = 0.0F;
/*     */     this.eye = new axx(this, 9, 0);
/*     */     this.eye.a(-0.5F, -0.5F, -0.2F, 1, 1, 1, 0.0F);
/*     */     this.eye.a(0.0F, 10.5F, -5.0F);
/*     */     this.eye.f = 0.0F;
/*     */     this.eye.g = 0.0F;
/*     */     this.eye.h = 0.7853982F;
/*     */     this.back = new axx(this, 0, 17);
/*     */     this.back.a(-1.0F, 0.0F, -1.0F, 2, 5, 1, 0.0F);
/*     */     this.back.a(0.0F, 12.0F, 2.0F);
/*     */     this.back.f = 0.9040554F;
/*     */     this.back.g = 0.0F;
/*     */     this.back.h = 0.0F;
/*     */     this.backLeg = new axx(this, 6, 17);
/*     */     this.backLeg.a(-0.5F, 0.0F, 0.0F, 1, 9, 1, 0.0F);
/*     */     this.backLeg.a(0.0F, 15.0F, 4.5F);
/*     */     this.backLeg.f = 0.090405546F;
/*     */     this.backLeg.g = 0.0F;
/*     */     this.backLeg.h = 0.0F;
/*     */     this.backProng3 = new axx(this, 0, 0);
/*     */     this.backProng3.a(-0.5F, 0.0F, 0.0F, 1, 2, 1, 0.0F);
/*     */     this.backProng3.a(0.0F, 14.0F, 3.0F);
/*     */     this.backProng3.f = -0.6021386F;
/*     */     this.backProng3.g = 0.0F;
/*     */     this.backProng3.h = 0.0F;
/*     */     this.backProng1 = new axx(this, 0, 0);
/*     */     this.backProng1.a(-0.5F, 0.0F, 0.0F, 1, 1, 1, 0.0F);
/*     */     this.backProng1.a(0.0F, 16.0F, 0.0F);
/*     */     this.backProng1.f = 0.8588527F;
/*     */     this.backProng1.g = 0.0F;
/*     */     this.backProng1.h = 0.0F;
/*     */     this.backProng2 = new axx(this, 0, 0);
/*     */     this.backProng2.a(-0.5F, -2.0F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.backProng2.a(0.0F, 16.66F, 0.75F);
/*     */     this.backProng2.f = -1.3526301F;
/*     */     this.backProng2.g = 0.0F;
/*     */     this.backProng2.h = 0.0F;
/*     */     this.mainBodyCR = new axx(this, 0, 0);
/*     */     this.mainBodyCR.i = true;
/*     */     this.mainBodyCR.a(-1.5F, 0.0F, -3.0F, 1, 11, 6, 0.0F);
/*     */     this.mainBodyCR.a(0.47F, 5.0F, -2.0F);
/*     */     this.mainBodyCR.f = 0.0F;
/*     */     this.mainBodyCR.g = 0.0F;
/*     */     this.mainBodyCR.h = 0.0F;
/*     */     this.mainBodySL = new axx(this, 10, 13);
/*     */     this.mainBodySL.a(0.5F, 0.0F, -3.0F, 1, 11, 6, 0.0F);
/*     */     this.mainBodySL.a(0.0F, 5.0F, -2.0F);
/*     */     this.mainBodySL.f = 0.0F;
/*     */     this.mainBodySL.g = 0.0F;
/*     */     this.mainBodySL.h = 0.0F;
/*     */     this.mainBodyCL = new axx(this, 0, 0);
/*     */     this.mainBodyCL.a(0.0F, 0.0F, -3.0F, 1, 11, 6, 0.0F);
/*     */     this.mainBodyCL.a(0.03F, 5.0F, -2.0F);
/*     */     this.mainBodyCL.f = 0.0F;
/*     */     this.mainBodyCL.g = 0.0F;
/*     */     this.mainBodyCL.h = 0.0F;
/*     */     this.mainBodyFT = new axx(this, 24, 0);
/*     */     this.mainBodyFT.a(-0.5F, 0.0F, -3.0F, 1, 10, 5, 0.0F);
/*     */     this.mainBodyFT.a(0.0F, 5.5F, -1.5F);
/*     */     this.mainBodyFT.f = 0.0F;
/*     */     this.mainBodyFT.g = 0.0F;
/*     */     this.mainBodyFT.h = 0.0F;
/*     */     this.frontLProng1 = new axx(this, 0, 0);
/*     */     this.frontLProng1.a(-0.5F, 0.0F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontLProng1.a(0.66F, 16.0F, 0.84F);
/*     */     this.frontLProng1.f = -0.36162218F;
/*     */     this.frontLProng1.g = -0.36162218F;
/*     */     this.frontLProng1.h = 0.0F;
/*     */     this.frontLProng2 = new axx(this, 0, 0);
/*     */     this.frontLProng2.a(-0.6F, 0.0F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontLProng2.a(1.0F, 17.87F, 0.21F);
/*     */     this.frontLProng2.f = -1.1300619F;
/*     */     this.frontLProng2.g = -0.3616135F;
/*     */     this.frontLProng2.h = 0.0F;
/*     */     this.frontLProng3 = new axx(this, 0, 0);
/*     */     this.frontLProng3.a(-1.0F, 0.0F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontLProng3.a(2.0F, 18.73F, -1.32F);
/*     */     this.frontLProng3.f = -1.5707964F;
/*     */     this.frontLProng3.g = -0.40681627F;
/*     */     this.frontLProng3.h = 0.0F;
/*     */     this.frontLProng4 = new axx(this, 0, 0);
/*     */     this.frontLProng4.a(-0.18F, 0.1F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontLProng4.a(2.0F, 18.79F, -3.4F);
/*     */     this.frontLProng4.f = -2.0341249F;
/*     */     this.frontLProng4.g = -0.40681627F;
/*     */     this.frontLProng4.h = 0.0F;
/*     */     this.frontRProng1 = new axx(this, 0, 0);
/*     */     this.frontRProng1.a(-0.5F, 0.0F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontRProng1.a(-0.66F, 16.0F, 0.84F);
/*     */     this.frontRProng1.f = -0.36161476F;
/*     */     this.frontRProng1.g = 0.36161476F;
/*     */     this.frontRProng1.h = 0.0F;
/*     */     this.frontRProng2 = new axx(this, 0, 0);
/*     */     this.frontRProng2.a(-0.4F, 0.0F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontRProng2.a(-1.0F, 17.87F, 0.21F);
/*     */     this.frontRProng2.f = -1.1300619F;
/*     */     this.frontRProng2.g = 0.36161476F;
/*     */     this.frontRProng2.h = 0.0F;
/*     */     this.frontRProng3 = new axx(this, 0, 0);
/*     */     this.frontRProng3.a(0.0F, 0.0F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontRProng3.a(-2.0F, 18.73F, -1.32F);
/*     */     this.frontRProng3.f = -1.5707964F;
/*     */     this.frontRProng3.g = 0.4068188F;
/*     */     this.frontRProng3.h = 0.0F;
/*     */     this.frontRProng4 = new axx(this, 0, 0);
/*     */     this.frontRProng4.a(-0.82F, 0.1F, -1.0F, 1, 2, 1, 0.0F);
/*     */     this.frontRProng4.a(-2.0F, 18.79F, -3.4F);
/*     */     this.frontRProng4.f = -2.0341249F;
/*     */     this.frontRProng4.g = 0.4068188F;
/*     */     this.frontRProng4.h = 0.0F;
/*     */     this.sideSupportR = new axx(this, 21, 0);
/*     */     this.sideSupportR.a(-1.5F, -0.5F, -0.5F, 2, 1, 1, 0.0F);
/*     */     this.sideSupportR.a(-1.5F, 10.5F, -2.0F);
/*     */     this.sideSupportR.f = 0.0F;
/*     */     this.sideSupportR.g = 0.0F;
/*     */     this.sideSupportR.h = 0.0F;
/*     */     this.sideSupportL = new axx(this, 21, 0);
/*     */     this.sideSupportL.a(-0.5F, -0.5F, -0.5F, 2, 1, 1, 0.0F);
/*     */     this.sideSupportL.a(1.5F, 10.5F, -2.0F);
/*     */     this.sideSupportL.f = 0.0F;
/*     */     this.sideSupportL.g = 0.0F;
/*     */     this.sideSupportL.h = 0.0F;
/*     */     this.sideGunR = new axx(this, 24, 15);
/*     */     this.sideGunR.a(-3.5F, -2.0F, -1.0F, 2, 4, 2, 0.0F);
/*     */     this.sideGunR.a(-1.5F, 10.5F, -2.0F);
/*     */     this.sideGunR.f = 0.0F;
/*     */     this.sideGunR.g = 0.0F;
/*     */     this.sideGunR.h = 0.0F;
/*     */     this.sideGunL = new axx(this, 24, 15);
/*     */     this.sideGunL.a(1.5F, -2.0F, -1.0F, 2, 4, 2, 0.0F);
/*     */     this.sideGunL.a(1.5F, 10.5F, -2.0F);
/*     */     this.sideGunL.f = 0.0F;
/*     */     this.sideGunL.g = 0.0F;
/*     */     this.sideGunL.h = 0.0F;
/*     */     this.barrelTopR = new axx(this, 19, 14);
/*     */     this.barrelTopR.a(-2.65F, -1.4F, -1.8F, 1, 1, 1, 0.0F);
/*     */     this.barrelTopR.a(-1.5F, 10.5F, -2.0F);
/*     */     this.barrelTopR.f = 0.0F;
/*     */     this.barrelTopR.g = 0.0F;
/*     */     this.barrelTopR.h = 0.0F;
/*     */     this.barrelBottomR = new axx(this, 19, 14);
/*     */     this.barrelBottomR.a(-2.65F, 0.3F, -1.8F, 1, 1, 1, 0.0F);
/*     */     this.barrelBottomR.a(-1.5F, 10.5F, -2.0F);
/*     */     this.barrelBottomR.f = 0.0F;
/*     */     this.barrelBottomR.g = 0.0F;
/*     */     this.barrelBottomR.h = 0.0F;
/*     */     this.barrelTopL = new axx(this, 19, 14);
/*     */     this.barrelTopL.a(1.65F, -1.4F, -1.8F, 1, 1, 1, 0.0F);
/*     */     this.barrelTopL.a(1.5F, 10.5F, -2.0F);
/*     */     this.barrelTopL.f = 0.0F;
/*     */     this.barrelTopL.g = 0.0F;
/*     */     this.barrelTopL.h = 0.0F;
/*     */     this.barrelBottomL = new axx(this, 19, 14);
/*     */     this.barrelBottomL.a(1.65F, 0.3F, -1.8F, 1, 1, 1, 0.0F);
/*     */     this.barrelBottomL.a(1.5F, 10.5F, -2.0F);
/*     */     this.barrelBottomL.f = 0.0F;
/*     */     this.barrelBottomL.g = 0.0F;
/*     */     this.barrelBottomL.h = 0.0F;
/*     */     this.movingModels = new axx[] { this.sideL, this.sideR, this.sideGunR, this.sideGunL, this.barrelTopR, this.barrelTopL, this.barrelBottomR, this.barrelBottomL, this.sideSupportL, this.sideSupportR };
/*     */     this.rightArmModels = new axx[] { this.sideR, this.sideGunR, this.barrelTopR, this.barrelBottomR, this.sideSupportR };
/*     */     this.leftArmModels = new axx[] { this.sideL, this.sideGunL, this.barrelTopL, this.barrelBottomL, this.sideSupportL };
/*     */     this.bodyModels = new axx[] { 
/*     */         this.frontR, this.frontLegR, this.frontLegL, this.frontL, this.mainBodySR, this.back, this.backLeg, this.backProng1, this.backProng2, this.backProng3, 
/*     */         this.mainBodyCR, this.mainBodySL, this.mainBodyCL, this.mainBodyFT, this.frontLProng1, this.frontLProng2, this.frontLProng3, this.frontLProng4, this.frontRProng1, this.frontRProng2, 
/*     */         this.frontRProng3, this.frontRProng4 };
/*     */   }
/*     */   
/*     */   public void a(lq entity, float f, float f1, float f2, float f3, float f4, float f5) {
/*     */     setRotationAngles(f, f1, f2, f3, f4, f5);
/*     */     this.eye.a(f5);
/*     */     if (this.bouncy) {
/*     */       int renderColour = 2724563;
/*     */       float ff = (renderColour >> 16 & 0xFF) / 255.0F;
/*     */       float ff1 = (renderColour >> 8 & 0xFF) / 255.0F;
/*     */       float ff2 = (renderColour & 0xFF) / 255.0F;
/*     */       float ff3 = 0.8F;
/*     */       float ff10 = ff3 * ff;
/*     */       float ff13 = ff3 * ff1;
/*     */       float ff16 = ff3 * ff2;
/*     */       float ff19 = 1.2F;
/*     */       GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*     */     } 
/*     */     for (int i = 0; i < this.movingModels.length; i++)
/*     */       this.movingModels[i].a(f5); 
/*     */     for (int j = 0; j < this.bodyModels.length; j++)
/*     */       this.bodyModels[j].a(f5); 
/*     */     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */   }
/*     */   
/*     */   public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
/*     */     float retract = (this.retraction + (this.retraction - this.prevRetraction) * f2 % 1.0F) * 0.28F + -1.3F;
/*     */     int i;
/*     */     for (i = 0; i < this.rightArmModels.length; i++)
/*     */       (this.rightArmModels[i]).c = -retract; 
/*     */     for (i = 0; i < this.leftArmModels.length; i++)
/*     */       (this.leftArmModels[i]).c = retract; 
/*     */     if (retract < 0.5F) {
/*     */       this.sideSupportR.c = -0.5F;
/*     */       this.sideSupportL.c = 0.5F;
/*     */     } 
/*     */     for (i = 0; i < this.movingModels.length; i++) {
/*     */       (this.movingModels[i]).g = f3 / 57.29578F;
/*     */       (this.movingModels[i]).f = f4 / 57.29578F;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/model/ModelTurret.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */