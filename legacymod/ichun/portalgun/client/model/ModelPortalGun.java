/*     */ package portalgun.client.model;
/*     */ 
/*     */ import awt;
/*     */ import axx;
/*     */ import lq;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.common.PortalGun;
/*     */ import qx;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ModelPortalGun
/*     */   extends awt
/*     */ {
/*     */   public axx[] gunModels;
/*     */   public int renderColour;
/*     */   public axx GunIndicatorLight;
/*     */   public axx GunCore;
/*     */   public axx GunCoreLight;
/*     */   public axx GunCoreCover;
/*     */   public axx GunCoreBackplate;
/*     */   public axx GunGrip;
/*     */   public axx GunPreMuzzle;
/*     */   public axx GunMuzzleTop;
/*     */   public axx GunMuzzleBottom;
/*     */   public axx GunMuzzleLeft;
/*     */   public axx GunMuzzleRight;
/*     */   public axx GunUnderShaft;
/*     */   public axx GunTopClaw1;
/*     */   public axx GunTopClaw2;
/*     */   public axx GunTopClaw3;
/*     */   public axx GunRightClaw1;
/*     */   public axx GunRightClaw2;
/*     */   public axx GunRightClaw3;
/*     */   public axx GunLeftClaw1;
/*     */   public axx GunLeftClaw2;
/*     */   public axx GunLeftClaw3;
/*     */   public axx GunUnderShellRight;
/*     */   public axx GunUnderShellLeft;
/*     */   public axx GunShellRight;
/*     */   public axx GunShellLeft;
/*     */   public axx GunShellLeftCenter;
/*     */   public axx GunShellRightCenter;
/*     */   public axx GunShellRightBumper;
/*     */   public axx GunShellLeftBumper;
/*     */   public axx GunDark1;
/*     */   public axx GunDark2;
/*     */   
/*     */   public ModelPortalGun() {
/* 276 */     this.renderColour = 6666239;
/*     */     this.t = 128;
/*     */     this.u = 64;
/*     */     this.GunIndicatorLight = new axx(this, 116, 7);
/*     */     this.GunIndicatorLight.a(-0.5F, -5.4F, -3.0F, 1, 2, 1);
/*     */     this.GunIndicatorLight.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunIndicatorLight.b(128, 64);
/*     */     this.GunIndicatorLight.i = true;
/*     */     setRotation(this.GunIndicatorLight, 0.0349066F, 0.0F, 0.0F);
/*     */     this.GunCore = new axx(this, 116, 0);
/*     */     this.GunCore.a(-1.0F, -3.5F, -1.0F, 2, 2, 4);
/*     */     this.GunCore.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunCore.b(128, 64);
/*     */     this.GunCore.i = true;
/*     */     setRotation(this.GunCore, 0.0F, 0.0F, 0.0F);
/*     */     this.GunCoreLight = new axx(this, 121, 7);
/*     */     this.GunCoreLight.a(-0.5F, -3.0F, 6.5F, 1, 1, 1);
/*     */     this.GunCoreLight.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunCoreLight.b(128, 64);
/*     */     this.GunCoreLight.i = true;
/*     */     setRotation(this.GunCoreLight, 0.0F, 0.0F, 0.0F);
/*     */     this.GunCoreCover = new axx(this, 93, 27);
/*     */     this.GunCoreCover.a(-1.5F, -4.0F, -1.0F, 3, 3, 4);
/*     */     this.GunCoreCover.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunCoreCover.b(128, 64);
/*     */     this.GunCoreCover.i = true;
/*     */     setRotation(this.GunCoreCover, 0.0F, 0.0F, 0.0F);
/*     */     this.GunCoreBackplate = new axx(this, 98, 41);
/*     */     this.GunCoreBackplate.a(-1.5F, -4.0F, -1.08F, 3, 3, 1);
/*     */     this.GunCoreBackplate.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunCoreBackplate.b(128, 64);
/*     */     this.GunCoreBackplate.i = true;
/*     */     setRotation(this.GunCoreBackplate, 0.0F, 0.0F, 0.0F);
/*     */     this.GunGrip = new axx(this, 72, 26);
/*     */     this.GunGrip.a(-2.5F, -3.0F, 2.0F, 5, 3, 5);
/*     */     this.GunGrip.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunGrip.b(128, 64);
/*     */     this.GunGrip.i = true;
/*     */     setRotation(this.GunGrip, 0.0F, 0.0F, 0.0F);
/*     */     this.GunPreMuzzle = new axx(this, 72, 35);
/*     */     this.GunPreMuzzle.a(-2.0F, -4.5F, 3.0F, 4, 4, 3);
/*     */     this.GunPreMuzzle.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunPreMuzzle.b(128, 64);
/*     */     this.GunPreMuzzle.i = true;
/*     */     setRotation(this.GunPreMuzzle, 0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleTop = new axx(this, 87, 41);
/*     */     this.GunMuzzleTop.a(-1.5F, -4.0F, 6.0F, 3, 1, 2);
/*     */     this.GunMuzzleTop.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleTop.b(128, 64);
/*     */     this.GunMuzzleTop.i = true;
/*     */     setRotation(this.GunMuzzleTop, 0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleBottom = new axx(this, 87, 41);
/*     */     this.GunMuzzleBottom.a(-1.5F, -2.0F, 6.0F, 3, 1, 2);
/*     */     this.GunMuzzleBottom.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleBottom.b(128, 64);
/*     */     this.GunMuzzleBottom.i = true;
/*     */     setRotation(this.GunMuzzleBottom, 0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleLeft = new axx(this, 82, 43);
/*     */     this.GunMuzzleLeft.a(-1.5F, -3.0F, 7.0F, 1, 1, 1);
/*     */     this.GunMuzzleLeft.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleLeft.b(128, 64);
/*     */     this.GunMuzzleLeft.i = true;
/*     */     setRotation(this.GunMuzzleLeft, 0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleRight = new axx(this, 82, 43);
/*     */     this.GunMuzzleRight.a(0.5F, -3.0F, 7.0F, 1, 1, 1);
/*     */     this.GunMuzzleRight.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunMuzzleRight.b(128, 64);
/*     */     this.GunMuzzleRight.i = true;
/*     */     setRotation(this.GunMuzzleRight, 0.0F, 0.0F, 0.0F);
/*     */     this.GunUnderShaft = new axx(this, 87, 35);
/*     */     this.GunUnderShaft.a(-2.0F, -2.5F, -1.0F, 4, 2, 3);
/*     */     this.GunUnderShaft.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunUnderShaft.b(128, 64);
/*     */     this.GunUnderShaft.i = true;
/*     */     setRotation(this.GunUnderShaft, 0.0F, 0.0F, 0.0F);
/*     */     this.GunTopClaw1 = new axx(this, 109, 27);
/*     */     this.GunTopClaw1.a(-0.5F, -9.5F, -1.0F, 1, 4, 1);
/*     */     this.GunTopClaw1.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunTopClaw1.b(128, 64);
/*     */     this.GunTopClaw1.i = true;
/*     */     setRotation(this.GunTopClaw1, -0.8551066F, 0.0F, 0.0F);
/*     */     this.GunTopClaw2 = new axx(this, 114, 27);
/*     */     this.GunTopClaw2.a(-0.5F, -6.6F, 6.92F, 1, 1, 3);
/*     */     this.GunTopClaw2.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunTopClaw2.b(128, 64);
/*     */     this.GunTopClaw2.i = true;
/*     */     setRotation(this.GunTopClaw2, 0.0645423F, 0.0F, 0.0F);
/*     */     this.GunTopClaw3 = new axx(this, 109, 33);
/*     */     this.GunTopClaw3.a(-0.5F, -4.3F, 10.7F, 1, 2, 1);
/*     */     this.GunTopClaw3.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunTopClaw3.b(128, 64);
/*     */     this.GunTopClaw3.i = true;
/*     */     setRotation(this.GunTopClaw3, 0.2890614F, 0.0F, 0.0F);
/*     */     this.GunRightClaw1 = new axx(this, 114, 32);
/*     */     this.GunRightClaw1.a(3.0F, -3.8F, 0.3F, 4, 1, 1);
/*     */     this.GunRightClaw1.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunRightClaw1.b(128, 64);
/*     */     this.GunRightClaw1.i = true;
/*     */     setRotation(this.GunRightClaw1, 0.0F, -0.8922821F, 0.4363323F);
/*     */     this.GunRightClaw2 = new axx(this, 114, 27);
/*     */     this.GunRightClaw2.a(2.2F, -1.9F, 6.8F, 1, 1, 3);
/*     */     this.GunRightClaw2.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunRightClaw2.b(128, 64);
/*     */     this.GunRightClaw2.i = true;
/*     */     setRotation(this.GunRightClaw2, 0.0F, 0.1745329F, 0.4363323F);
/*     */     this.GunRightClaw3 = new axx(this, 114, 35);
/*     */     this.GunRightClaw3.a(-1.3F, -0.8F, 10.0F, 2, 1, 1);
/*     */     this.GunRightClaw3.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunRightClaw3.b(128, 64);
/*     */     this.GunRightClaw3.i = true;
/*     */     setRotation(this.GunRightClaw3, 0.0F, 0.4476944F, 0.4363323F);
/*     */     this.GunLeftClaw1 = new axx(this, 114, 32);
/*     */     this.GunLeftClaw1.a(-7.0F, -3.8F, 0.3F, 4, 1, 1);
/*     */     this.GunLeftClaw1.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunLeftClaw1.b(128, 64);
/*     */     this.GunLeftClaw1.i = true;
/*     */     setRotation(this.GunLeftClaw1, 0.0F, 0.8922821F, -0.4363323F);
/*     */     this.GunLeftClaw2 = new axx(this, 114, 27);
/*     */     this.GunLeftClaw2.a(-3.1F, -1.9F, 6.8F, 1, 1, 3);
/*     */     this.GunLeftClaw2.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunLeftClaw2.b(128, 64);
/*     */     this.GunLeftClaw2.i = true;
/*     */     setRotation(this.GunLeftClaw2, 0.0F, -0.1745329F, -0.4363323F);
/*     */     this.GunLeftClaw3 = new axx(this, 114, 35);
/*     */     this.GunLeftClaw3.a(-0.7F, -0.8F, 10.0F, 2, 1, 1);
/*     */     this.GunLeftClaw3.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunLeftClaw3.b(128, 64);
/*     */     this.GunLeftClaw3.i = true;
/*     */     setRotation(this.GunLeftClaw3, 0.0F, -0.4476944F, -0.4363323F);
/*     */     this.GunUnderShellRight = new axx(this, 72, 47);
/*     */     this.GunUnderShellRight.a(-0.7F, -3.2F, -7.0F, 3, 3, 6);
/*     */     this.GunUnderShellRight.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunUnderShellRight.b(128, 64);
/*     */     this.GunUnderShellRight.i = true;
/*     */     setRotation(this.GunUnderShellRight, 0.0F, 0.0F, 0.0F);
/*     */     this.GunUnderShellLeft = new axx(this, 72, 47);
/*     */     this.GunUnderShellLeft.a(-2.3F, -3.2F, -7.0F, 3, 3, 6);
/*     */     this.GunUnderShellLeft.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunUnderShellLeft.b(128, 64);
/*     */     this.GunUnderShellLeft.i = true;
/*     */     setRotation(this.GunUnderShellLeft, 0.0F, 0.0F, 0.0F);
/*     */     this.GunShellRight = new axx(this, 93, 0);
/*     */     this.GunShellRight.a(0.6F, -5.3F, -8.0F, 2, 4, 8);
/*     */     this.GunShellRight.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunShellRight.b(128, 64);
/*     */     this.GunShellRight.i = true;
/*     */     setRotation(this.GunShellRight, 0.0349066F, 0.0F, 0.0F);
/*     */     this.GunShellLeft = new axx(this, 72, 0);
/*     */     this.GunShellLeft.a(-2.6F, -5.3F, -8.0F, 2, 4, 8);
/*     */     this.GunShellLeft.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunShellLeft.b(128, 64);
/*     */     this.GunShellLeft.i = true;
/*     */     setRotation(this.GunShellLeft, 0.0349066F, 0.0F, 0.0F);
/*     */     this.GunShellLeftCenter = new axx(this, 91, 13);
/*     */     this.GunShellLeftCenter.a(-1.1F, -5.3F, -8.0F, 1, 4, 8);
/*     */     this.GunShellLeftCenter.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunShellLeftCenter.b(128, 64);
/*     */     this.GunShellLeftCenter.i = true;
/*     */     setRotation(this.GunShellLeftCenter, 0.0349066F, 0.0F, 0.0F);
/*     */     this.GunShellRightCenter = new axx(this, 72, 13);
/*     */     this.GunShellRightCenter.a(0.1F, -5.3F, -8.0F, 1, 4, 8);
/*     */     this.GunShellRightCenter.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunShellRightCenter.b(128, 64);
/*     */     this.GunShellRightCenter.i = true;
/*     */     setRotation(this.GunShellRightCenter, 0.0349066F, 0.0F, 0.0F);
/*     */     this.GunShellRightBumper = new axx(this, 110, 18);
/*     */     this.GunShellRightBumper.a(1.5F, -2.7F, -6.6F, 1, 2, 5);
/*     */     this.GunShellRightBumper.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunShellRightBumper.b(128, 64);
/*     */     this.GunShellRightBumper.i = true;
/*     */     setRotation(this.GunShellRightBumper, 0.0349066F, 0.0F, 0.0F);
/*     */     this.GunShellLeftBumper = new axx(this, 110, 18);
/*     */     this.GunShellLeftBumper.a(-2.5F, -2.7F, -6.6F, 1, 2, 5);
/*     */     this.GunShellLeftBumper.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunShellLeftBumper.b(128, 64);
/*     */     this.GunShellLeftBumper.i = true;
/*     */     setRotation(this.GunShellLeftBumper, 0.0349066F, 0.0F, 0.0F);
/*     */     this.GunDark1 = new axx(this, 72, 57);
/*     */     this.GunDark1.a(-2.0F, -3.2F, -6.5F, 4, 1, 6);
/*     */     this.GunDark1.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunDark1.b(128, 64);
/*     */     this.GunDark1.i = true;
/*     */     setRotation(this.GunDark1, 0.0F, 0.0F, 0.0F);
/*     */     this.GunDark2 = new axx(this, 93, 56);
/*     */     this.GunDark2.a(-0.5F, -5.0F, -7.0F, 1, 2, 6);
/*     */     this.GunDark2.a(0.0F, 0.0F, 0.0F);
/*     */     this.GunDark2.b(128, 64);
/*     */     this.GunDark2.i = true;
/*     */     setRotation(this.GunDark2, 0.0349066F, 0.0F, 0.0F);
/*     */     this.gunModels = new axx[] { 
/*     */         this.GunCoreBackplate, this.GunGrip, this.GunPreMuzzle, this.GunMuzzleTop, this.GunMuzzleBottom, this.GunMuzzleLeft, this.GunMuzzleRight, this.GunUnderShaft, this.GunTopClaw1, this.GunTopClaw2, 
/*     */         this.GunTopClaw3, this.GunRightClaw1, this.GunRightClaw2, this.GunRightClaw3, this.GunLeftClaw1, this.GunLeftClaw2, this.GunLeftClaw3, this.GunUnderShellRight, this.GunUnderShellLeft, this.GunShellRight, 
/*     */         this.GunShellLeft, this.GunShellLeftCenter, this.GunShellRightCenter, this.GunShellRightBumper, this.GunShellLeftBumper, this.GunDark1, this.GunDark2 };
/*     */   }
/*     */   
/*     */   private void setRotation(axx model, float x, float y, float z) {
/*     */     model.f = x;
/*     */     model.g = y;
/*     */     model.h = z;
/*     */   }
/*     */   
/*     */   public void a(lq entity, float f, float f1, float f2, float f3, float f4, float f5) {
/*     */     a(f, f1, f2, f3, f4, f5, entity);
/*     */     for (axx model : this.gunModels)
/*     */       model.b(f5); 
/*     */     float ff = (this.renderColour >> 16 & 0xFF) / 255.0F;
/*     */     float ff1 = (this.renderColour >> 8 & 0xFF) / 255.0F;
/*     */     float ff2 = (this.renderColour & 0xFF) / 255.0F;
/*     */     float ff3 = 0.5F;
/*     */     float ff10 = ff3 * ff;
/*     */     float ff13 = ff3 * ff1;
/*     */     float ff16 = ff3 * ff2;
/*     */     float ff19 = (PortalGun.getSettings("portalGunFuel") != 1) ? 1.2F : 0.6F;
/*     */     if (entity instanceof qx) {
/*     */       qx player = (qx)entity;
/*     */       int fuelSlot = -1;
/*     */       for (int var2 = 0; var2 < player.bI.a.length; var2++) {
/*     */         if (player.bI.a[var2] != null && (player.bI.a[var2]).c == PortalGun.itemDust.cg) {
/*     */           fuelSlot = var2;
/*     */           break;
/*     */         } 
/*     */       } 
/*     */       ff19 = (PortalGun.getSettings("portalGunFuel") != 1 || player.cc.d || player != (Minecraft.x()).g || fuelSlot >= 0) ? 1.2F : 0.6F;
/*     */     } 
/*     */     GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*     */     this.GunIndicatorLight.a(f5);
/*     */     this.GunCore.a(f5);
/*     */     this.GunCoreLight.a(f5);
/*     */     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */     this.GunCoreCover.a(f5);
/*     */   }
/*     */   
/*     */   public void a(float f, float f1, float f2, float f3, float f4, float f5, lq ent) {
/*     */     super.a(f, f1, f2, f3, f4, f5, ent);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/model/ModelPortalGun.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */