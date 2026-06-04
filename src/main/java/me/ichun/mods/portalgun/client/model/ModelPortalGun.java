package me.ichun.mods.portalgun.client.model;

import net.minecraft.client.renderer.entity.model.ModelBase;
import net.minecraft.client.renderer.entity.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;

public class ModelPortalGun
  extends ModelBase
{
  public ModelRenderer claw2;
  public ModelRenderer claw3;
  public ModelRenderer block;
  public ModelRenderer block2;
  public ModelRenderer block3;
  public ModelRenderer block4;
  public ModelRenderer block5;
  public ModelRenderer edgeA;
  public ModelRenderer edgeB;
  public ModelRenderer edgeC;
  public ModelRenderer edgeD;
  public ModelRenderer edgeE;
  public ModelRenderer edgeF;
  public ModelRenderer edgeG;
  public ModelRenderer edgeH;
  public ModelRenderer claw1;
  public ModelRenderer claw1B;
  public ModelRenderer claw1C;
  public ModelRenderer claw1A;
  public ModelRenderer frontShell1;
  public ModelRenderer frontShell6;
  public ModelRenderer frontShell7;
  public ModelRenderer frontShell8;
  public ModelRenderer frontShell9;
  public ModelRenderer frontShell2;
  public ModelRenderer frontShell3;
  public ModelRenderer frontShell4;
  public ModelRenderer frontShell5;
  public ModelRenderer muzzle3A;
  public ModelRenderer muzzle3H;
  public ModelRenderer muzzle3G;
  public ModelRenderer muzzle3C;
  public ModelRenderer muzzle3D;
  public ModelRenderer muzzle3E;
  public ModelRenderer muzzle3F;
  public ModelRenderer muzzle3B;
  public ModelRenderer muzzle2A;
  public ModelRenderer muzzle2B;
  public ModelRenderer muzzle2C;
  public ModelRenderer muzzle2D;
  public ModelRenderer muzzle2E;
  public ModelRenderer muzzle2F;
  public ModelRenderer muzzle2G;
  public ModelRenderer muzzle2H;
  public ModelRenderer muzzle1A;
  public ModelRenderer muzzle1B;
  public ModelRenderer muzzle1C;
  public ModelRenderer muzzle1D;
  public ModelRenderer muzzle1E;
  public ModelRenderer muzzle1F;
  public ModelRenderer muzzle1G;
  public ModelRenderer muzzle1H;
  public ModelRenderer core;
  public ModelRenderer innerBlock;
  public ModelRenderer tube1;
  public ModelRenderer tube2;
  public ModelRenderer tube3;
  public ModelRenderer tube4;
  public ModelRenderer tube5;
  public ModelRenderer tube6;
  public ModelRenderer tube7;
  public ModelRenderer tube8;
  public ModelRenderer whiteBlock1;
  public ModelRenderer whiteBlock9;
  public ModelRenderer whiteBlock8;
  public ModelRenderer whiteBlock7;
  public ModelRenderer whiteBlock6;
  public ModelRenderer whiteBlock4;
  public ModelRenderer whiteBlock2;
  public ModelRenderer whiteBlock3;
  public ModelRenderer whiteBlock5;
  public ModelRenderer whiteBlock10;
  public ModelRenderer indicator;

  public ModelPortalGun() {
    this.textureWidth = 128;
    this.textureHeight = 128;

    this.claw2 = new ModelRenderer(this, 2, 16);
    this.claw2.addBox(-0.5F, 0.0F, -1.0F, 1, 1, 2);
    this.claw2.setRotationPoint(9.0F, 20.0F, 5.0F);
    setRotateAngle(this.claw2, -0.7853982F, 3.141593F, 3.141593F);

    this.claw3 = new ModelRenderer(this, 2, 16);
    this.claw3.addBox(-0.5F, 0.0F, -1.0F, 1, 1, 2);
    this.claw3.setRotationPoint(9.0F, 20.0F, -5.0F);
    setRotateAngle(this.claw3, 0.7853982F, 3.141593F, 3.141593F);

    this.block = new ModelRenderer(this, 0, 35);
    this.block.addBox(-8.0F, -5.0F, -4.5F, 16, 10, 9);
    this.block.setRotationPoint(-12.0F, 14.0F, 0.0F);

    this.block2 = new ModelRenderer(this, 1, 36);
    this.block2.addBox(-8.0F, -0.5F, -4.0F, 16, 1, 8);
    this.block2.setRotationPoint(-12.0F, 8.5F, 0.0F);

    this.block3 = new ModelRenderer(this, 2, 37);
    this.block3.addBox(-8.0F, -0.5F, -3.5F, 16, 1, 7);
    this.block3.setRotationPoint(-12.0F, 19.5F, 0.0F);

    this.block4 = new ModelRenderer(this, 3, 38);
    this.block4.addBox(-8.0F, -0.5F, -3.0F, 16, 1, 6);
    this.block4.setRotationPoint(-12.0F, 7.5F, 0.0F);

    this.block5 = new ModelRenderer(this, 3, 38);
    this.block5.addBox(-8.0F, -0.5F, -3.0F, 16, 1, 6);
    this.block5.setRotationPoint(-12.0F, 20.5F, 0.0F);

    this.edgeA = new ModelRenderer(this, 0, 14);
    this.edgeA.addBox(-1.0F, 0.0F, -3.5F, 2, 1, 4);
    this.edgeA.setRotationPoint(-3.0F, 10.15F, 1.5F);

    this.edgeB = new ModelRenderer(this, 1, 15);
    this.edgeB.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.edgeB.setRotationPoint(-3.0F, 10.5F, -1.5F);
    setRotateAngle(this.edgeB, 0.7853982F, 0.0F, 0.0F);

    this.edgeC = new ModelRenderer(this, 1, 15);
    this.edgeC.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.edgeC.setRotationPoint(-3.000002F, 12.62132F, -3.621318F);
    setRotateAngle(this.edgeC, 1.570796F, 0.0F, 0.0F);

    this.edgeD = new ModelRenderer(this, 1, 15);
    this.edgeD.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.edgeD.setRotationPoint(-3.0F, 15.62132F, -3.621317F);
    setRotateAngle(this.edgeD, 0.7853983F, -3.141593F, -3.141593F);

    this.edgeE = new ModelRenderer(this, 1, 15);
    this.edgeE.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.edgeE.setRotationPoint(-3.0F, 17.74264F, -1.499998F);
    setRotateAngle(this.edgeE, -2.642684E-7F, -3.141593F, -3.141593F);

    this.edgeF = new ModelRenderer(this, 1, 15);
    this.edgeF.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.edgeF.setRotationPoint(-3.000002F, 17.74264F, 1.500001F);
    setRotateAngle(this.edgeF, -0.7853986F, -3.141593F, -3.141593F);

    this.edgeG = new ModelRenderer(this, 1, 15);
    this.edgeG.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.edgeG.setRotationPoint(-3.0F, 15.62132F, 3.621321F);
    setRotateAngle(this.edgeG, -1.570796F, 0.0F, 0.0F);

    this.edgeH = new ModelRenderer(this, 1, 15);
    this.edgeH.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.edgeH.setRotationPoint(-2.999998F, 12.62132F, 3.621319F);
    setRotateAngle(this.edgeH, -0.7853976F, 0.0F, 0.0F);

    this.claw1 = new ModelRenderer(this, 2, 16);
    this.claw1.addBox(-0.5F, 0.0F, -2.5F, 1, 1, 2);
    this.claw1.setRotationPoint(9.0F, 9.0F, 1.5F);

    this.claw1A = new ModelRenderer(this, 15, 10);
    this.claw1A.addBox(-0.5F, -6.5F, -0.5F, 1, 6, 1);
    this.claw1A.setRotationPoint(9.0F, 9.5F, 0.0F);
    setRotateAngle(this.claw1A, 0.0F, 0.0F, 0.6981316F);

    this.claw1B = new ModelRenderer(this, 15, 10);
    this.claw1B.addBox(-0.5F, -7.5F, -0.5F, 1, 8, 1, 0.0F);
    this.claw1B.setRotationPoint(0.0F, -6.5F, 0.0F);
    setRotateAngle(this.claw1B, 0.0F, 0.0F, 0.87266463F);
    this.claw1A.addChild(this.claw1B);

    this.claw1C = new ModelRenderer(this, 13, 12);
    this.claw1C.addBox(-0.5F, -2.5F, -1.0F, 1, 3, 2, 0.0F);
    this.claw1C.setRotationPoint(0.0F, -7.5F, 0.0F);
    setRotateAngle(this.claw1C, 0.0F, 0.0F, 0.6981317F);
    this.claw1B.addChild(this.claw1C);

    this.frontShell1 = new ModelRenderer(this, 0, 21);
    this.frontShell1.addBox(-6.0F, -1.0F, -2.5F, 12, 1, 5);
    this.frontShell1.setRotationPoint(8.0F, 20.0F, 0.0F);
    setRotateAngle(this.frontShell1, 0.0F, 0.0F, -3.141593F);

    this.frontShell6 = new ModelRenderer(this, 0, 21);
    this.frontShell6.addBox(-6.0F, -1.0F, 0.0F, 12, 1, 5);
    this.frontShell6.setRotationPoint(8.0F, 21.0F, -2.5F);
    setRotateAngle(this.frontShell6, 0.7853979F, 3.141593F, -1.236345E-7F);

    this.frontShell7 = new ModelRenderer(this, 2, 24);
    this.frontShell7.addBox(-5.0F, -1.0F, 0.0F, 10, 1, 2);
    this.frontShell7.setRotationPoint(8.0F, 17.46447F, -6.035534F);
    setRotateAngle(this.frontShell7, 1.570796F, 3.141593F, 0.0F);

    this.frontShell8 = new ModelRenderer(this, 3, 25);
    this.frontShell8.addBox(-4.0F, -1.0F, 0.0F, 8, 1, 1);
    this.frontShell8.setRotationPoint(8.0F, 15.46447F, -6.035534F);
    setRotateAngle(this.frontShell8, 1.570796F, 3.141593F, 0.0F);

    this.frontShell9 = new ModelRenderer(this, 3, 25);
    this.frontShell9.addBox(-3.0F, -1.0F, 0.0F, 6, 1, 1);
    this.frontShell9.setRotationPoint(7.999999F, 14.46447F, -6.035534F);
    setRotateAngle(this.frontShell9, 1.570796F, 3.141593F, 0.0F);

    this.frontShell2 = new ModelRenderer(this, 0, 27);
    this.frontShell2.addBox(-6.0F, -1.0F, 0.0F, 12, 1, 5);
    this.frontShell2.setRotationPoint(8.0F, 21.0F, 2.5F);
    setRotateAngle(this.frontShell2, -5.497787F, -4.04601E-16F, 9.741252E-16F);

    this.frontShell3 = new ModelRenderer(this, 2, 24);
    this.frontShell3.addBox(-5.0F, -1.0F, 0.0F, 10, 1, 2);
    this.frontShell3.setRotationPoint(8.0F, 17.46447F, 6.035533F);
    setRotateAngle(this.frontShell3, 1.570796F, 6.283185F, 0.0F);

    this.frontShell4 = new ModelRenderer(this, 3, 25);
    this.frontShell4.addBox(-4.0F, -1.0F, 0.0F, 8, 1, 1);
    this.frontShell4.setRotationPoint(8.0F, 15.46447F, 6.035533F);
    setRotateAngle(this.frontShell4, 1.570796F, -6.283185F, 0.0F);

    this.frontShell5 = new ModelRenderer(this, 3, 25);
    this.frontShell5.addBox(-3.0F, -1.0F, 0.0F, 6, 1, 1);
    this.frontShell5.setRotationPoint(8.000001F, 14.46447F, 6.035532F);
    setRotateAngle(this.frontShell5, 1.570796F, -6.283185F, 0.0F);

    this.muzzle3A = new ModelRenderer(this, 0, 14);
    this.muzzle3A.addBox(-1.0F, 0.0F, -3.5F, 2, 1, 4);
    this.muzzle3A.setRotationPoint(9.0F, 9.5F, 1.5F);

    this.muzzle3H = new ModelRenderer(this, 0, 14);
    this.muzzle3H.addBox(-1.0F, -1.0F, -3.5F, 2, 1, 4);
    this.muzzle3H.setRotationPoint(9.000002F, 12.62132F, 3.621319F);
    setRotateAngle(this.muzzle3H, -0.7853973F, 0.0F, 0.0F);

    this.muzzle3G = new ModelRenderer(this, 0, 14);
    this.muzzle3G.addBox(-8.0F, -1.0F, -3.5F, 16, 1, 4);
    this.muzzle3G.setRotationPoint(2.0F, 15.62132F, 3.621321F);
    setRotateAngle(this.muzzle3G, -1.570796F, 0.0F, 0.0F);

    this.muzzle3C = new ModelRenderer(this, 0, 14);
    this.muzzle3C.addBox(-8.0F, -1.0F, -3.5F, 16, 1, 4);
    this.muzzle3C.setRotationPoint(2.0F, 12.62133F, -3.621317F);
    setRotateAngle(this.muzzle3C, 1.570796F, 0.0F, 0.0F);

    this.muzzle3D = new ModelRenderer(this, 0, 14);
    this.muzzle3D.addBox(-8.0F, -1.0F, -3.5F, 16, 1, 4);
    this.muzzle3D.setRotationPoint(2.000002F, 15.62133F, -3.621318F);
    setRotateAngle(this.muzzle3D, 0.7853978F, -3.141593F, -3.141593F);

    this.muzzle3E = new ModelRenderer(this, 0, 14);
    this.muzzle3E.addBox(-8.0F, -1.0F, -3.5F, 16, 1, 4);
    this.muzzle3E.setRotationPoint(2.0F, 17.74265F, -1.5F);
    setRotateAngle(this.muzzle3E, -1.685874E-7F, -3.141593F, -3.141593F);

    this.muzzle3F = new ModelRenderer(this, 0, 14);
    this.muzzle3F.addBox(-8.0F, -1.0F, -3.5F, 16, 1, 4);
    this.muzzle3F.setRotationPoint(2.0F, 17.74265F, 1.5F);
    setRotateAngle(this.muzzle3F, -0.7853987F, -3.141593F, -3.141593F);

    this.muzzle3B = new ModelRenderer(this, 0, 14);
    this.muzzle3B.addBox(-1.0F, -1.0F, -3.5F, 2, 1, 4);
    this.muzzle3B.setRotationPoint(9.0F, 10.5F, -1.5F);
    setRotateAngle(this.muzzle3B, 0.7853982F, 0.0F, 0.0F);

    this.muzzle2A = new ModelRenderer(this, 1, 15);
    this.muzzle2A.addBox(-1.0F, 0.0F, -3.0F, 2, 1, 3);
    this.muzzle2A.setRotationPoint(11.0F, 10.0F, 1.5F);

    this.muzzle2B = new ModelRenderer(this, 1, 15);
    this.muzzle2B.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.muzzle2B.setRotationPoint(11.0F, 10.5F, -1.5F);
    setRotateAngle(this.muzzle2B, 0.7853982F, 0.0F, 0.0F);

    this.muzzle2C = new ModelRenderer(this, 1, 15);
    this.muzzle2C.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.muzzle2C.setRotationPoint(11.0F, 12.62132F, -3.621318F);
    setRotateAngle(this.muzzle2C, 1.570796F, 0.0F, 0.0F);

    this.muzzle2D = new ModelRenderer(this, 1, 15);
    this.muzzle2D.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.muzzle2D.setRotationPoint(11.0F, 15.62132F, -3.621317F);
    setRotateAngle(this.muzzle2D, 0.7853983F, -3.141593F, -3.141593F);

    this.muzzle2E = new ModelRenderer(this, 1, 15);
    this.muzzle2E.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.muzzle2E.setRotationPoint(11.0F, 17.74264F, -1.499998F);
    setRotateAngle(this.muzzle2E, -2.642684E-7F, -3.141593F, -3.141593F);

    this.muzzle2F = new ModelRenderer(this, 1, 15);
    this.muzzle2F.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.muzzle2F.setRotationPoint(11.0F, 17.74264F, 1.500001F);
    setRotateAngle(this.muzzle2F, -0.7853986F, -3.141593F, -3.141593F);

    this.muzzle2G = new ModelRenderer(this, 1, 15);
    this.muzzle2G.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.muzzle2G.setRotationPoint(11.0F, 15.62132F, 3.621321F);
    setRotateAngle(this.muzzle2G, -1.570796F, 0.0F, 0.0F);

    this.muzzle2H = new ModelRenderer(this, 1, 15);
    this.muzzle2H.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
    this.muzzle2H.setRotationPoint(11.0F, 12.62132F, 3.621319F);
    setRotateAngle(this.muzzle2H, -0.7853976F, 0.0F, 0.0F);

    this.muzzle1A = new ModelRenderer(this, 0, 10);
    this.muzzle1A.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1A.setRotationPoint(12.5F, 10.5F, 1.5F);

    this.muzzle1B = new ModelRenderer(this, 0, 10);
    this.muzzle1B.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1B.setRotationPoint(12.5F, 10.5F, -1.5F);
    setRotateAngle(this.muzzle1B, 0.7853982F, 0.0F, 0.0F);

    this.muzzle1C = new ModelRenderer(this, 0, 10);
    this.muzzle1C.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1C.setRotationPoint(12.5F, 12.62132F, -3.62132F);
    setRotateAngle(this.muzzle1C, 1.570796F, 0.0F, 0.0F);

    this.muzzle1D = new ModelRenderer(this, 0, 10);
    this.muzzle1D.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1D.setRotationPoint(12.5F, 15.62132F, -3.62132F);
    setRotateAngle(this.muzzle1D, 0.7853979F, -3.141593F, -3.141593F);

    this.muzzle1E = new ModelRenderer(this, 0, 10);
    this.muzzle1E.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1E.setRotationPoint(12.5F, 17.74264F, -1.499999F);
    setRotateAngle(this.muzzle1E, -3.20957E-7F, -3.141593F, -3.141593F);

    this.muzzle1F = new ModelRenderer(this, 0, 10);
    this.muzzle1F.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1F.setRotationPoint(12.5F, 17.74264F, 1.500001F);
    setRotateAngle(this.muzzle1F, -0.7853984F, -3.141593F, -3.141593F);

    this.muzzle1G = new ModelRenderer(this, 0, 10);
    this.muzzle1G.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1G.setRotationPoint(12.5F, 15.62132F, 3.62132F);
    setRotateAngle(this.muzzle1G, -1.570796F, -6.283185F, 0.0F);

    this.muzzle1H = new ModelRenderer(this, 0, 10);
    this.muzzle1H.addBox(-4.5F, 0.0F, -3.0F, 9, 1, 3);
    this.muzzle1H.setRotationPoint(12.5F, 12.62132F, 3.621318F);
    setRotateAngle(this.muzzle1H, -0.7853974F, 0.0F, 0.0F);

    this.core = new ModelRenderer(this, 0, 0);
    this.core.addBox(-7.0F, -1.5F, -1.5F, 18, 3, 3);
    this.core.setRotationPoint(1.0F, 14.0F, 0.0F);

    this.innerBlock = new ModelRenderer(this, 3, 38);
    this.innerBlock.addBox(-4.5F, 0.0F, -3.0F, 2, 5, 6);
    this.innerBlock.setRotationPoint(13.5F, 11.6F, 0.0F);

    this.tube1 = new ModelRenderer(this, 0, 6);
    this.tube1.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube1.setRotationPoint(1.0F, 10.5F, 1.5F);

    this.tube2 = new ModelRenderer(this, 0, 6);
    this.tube2.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube2.setRotationPoint(1.0F, 10.5F, -1.5F);
    setRotateAngle(this.tube2, 0.7853982F, 0.0F, 0.0F);

    this.tube3 = new ModelRenderer(this, 0, 6);
    this.tube3.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube3.setRotationPoint(1.0F, 12.62132F, -3.62132F);
    setRotateAngle(this.tube3, 1.570796F, 0.0F, 0.0F);

    this.tube4 = new ModelRenderer(this, 0, 6);
    this.tube4.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube4.setRotationPoint(1.0F, 15.62132F, -3.62132F);
    setRotateAngle(this.tube4, 0.7853979F, -3.141593F, -3.141593F);

    this.tube5 = new ModelRenderer(this, 0, 6);
    this.tube5.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube5.setRotationPoint(1.0F, 17.74264F, -1.499999F);
    setRotateAngle(this.tube5, -3.20957E-7F, -3.141593F, -3.141593F);

    this.tube6 = new ModelRenderer(this, 0, 6);
    this.tube6.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube6.setRotationPoint(1.0F, 17.74264F, 1.500001F);
    setRotateAngle(this.tube6, -0.7853984F, -3.141593F, -3.141593F);

    this.tube7 = new ModelRenderer(this, 0, 6);
    this.tube7.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube7.setRotationPoint(1.0F, 15.62132F, 3.62132F);
    setRotateAngle(this.tube7, -1.570796F, -6.283185F, 0.0F);

    this.tube8 = new ModelRenderer(this, 0, 6);
    this.tube8.addBox(-7.0F, 0.0F, -3.0F, 14, 1, 3);
    this.tube8.setRotationPoint(1.0F, 12.62132F, 3.621318F);
    setRotateAngle(this.tube8, -0.7853974F, 0.0F, 0.0F);

    this.whiteBlock1 = new ModelRenderer(this, 44, 3);
    this.whiteBlock1.addBox(-8.0F, -3.5F, -6.5F, 16, 7, 13);
    this.whiteBlock1.setRotationPoint(-13.0F, 12.45F, 0.0F);

    this.whiteBlock9 = new ModelRenderer(this, 89, 1);
    this.whiteBlock9.addBox(-0.5F, -0.5F, -4.5F, 1, 1, 9);
    this.whiteBlock9.setRotationPoint(-21.5F, 8.45F, 0.0F);

    this.whiteBlock8 = new ModelRenderer(this, 98, 28);
    this.whiteBlock8.addBox(-0.5F, -3.5F, -4.5F, 1, 7, 9);
    this.whiteBlock8.setRotationPoint(-22.5F, 12.45F, 0.0F);

    this.whiteBlock7 = new ModelRenderer(this, 103, 7);
    this.whiteBlock7.addBox(-0.5F, -4.0F, -5.5F, 1, 8, 11);
    this.whiteBlock7.setRotationPoint(-21.5F, 12.95F, 0.0F);

    this.whiteBlock6 = new ModelRenderer(this, 50, 37);
    this.whiteBlock6.addBox(-8.0F, -0.5F, -3.5F, 16, 1, 7);
    this.whiteBlock6.setRotationPoint(-13.0F, 6.450001F, 0.0F);

    this.whiteBlock4 = new ModelRenderer(this, 49, 45);
    this.whiteBlock4.addBox(-8.0F, -0.5F, -4.5F, 16, 1, 9);
    this.whiteBlock4.setRotationPoint(-13.0F, 7.450001F, 0.0F);

    this.whiteBlock2 = new ModelRenderer(this, 46, 13);
    this.whiteBlock2.addBox(-8.0F, -0.5F, -5.5F, 16, 1, 11);
    this.whiteBlock2.setRotationPoint(-13.0F, 8.45F, 0.0F);

    this.whiteBlock3 = new ModelRenderer(this, 44, 3);
    this.whiteBlock3.addBox(-7.0F, -0.5F, -6.5F, 14, 1, 13);
    this.whiteBlock3.setRotationPoint(-14.0F, 16.45F, 0.0F);

    this.whiteBlock5 = new ModelRenderer(this, 49, 55);
    this.whiteBlock5.addBox(-6.0F, -0.5F, -6.5F, 12, 1, 13);
    this.whiteBlock5.setRotationPoint(-15.0F, 17.45F, 0.0F);

    this.whiteBlock10 = new ModelRenderer(this, 44, 3);
    this.whiteBlock10.addBox(-4.5F, -0.5F, -6.5F, 9, 1, 13);
    this.whiteBlock10.setRotationPoint(-15.0F, 18.45F, 0.0F);

    this.indicator = new ModelRenderer(this, 56, 32);
    this.indicator.addBox(-1.0F, -0.5F, -1.0F, 2, 1, 2);
    this.indicator.setRotationPoint(-10.84F, 6.35F, 0.0F);
  }


  public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {}


  public void renderBase(float f5) {
    this.block.renderWithRotation(f5);
    this.block2.renderWithRotation(f5);
    this.block3.renderWithRotation(f5);
    this.block4.renderWithRotation(f5);
    this.block5.renderWithRotation(f5);

    this.whiteBlock1.renderWithRotation(f5);
    this.whiteBlock9.renderWithRotation(f5);
    this.whiteBlock8.renderWithRotation(f5);
    this.whiteBlock7.renderWithRotation(f5);
    this.whiteBlock6.renderWithRotation(f5);
    this.whiteBlock4.renderWithRotation(f5);
    this.whiteBlock2.renderWithRotation(f5);
    this.whiteBlock3.renderWithRotation(f5);
    this.whiteBlock5.renderWithRotation(f5);
    this.whiteBlock10.renderWithRotation(f5);
  }


  public void renderBarrel(float f5) {
    this.claw2.renderWithRotation(f5);
    this.claw3.renderWithRotation(f5);

    this.edgeA.renderWithRotation(f5);
    this.edgeB.renderWithRotation(f5);
    this.edgeC.renderWithRotation(f5);
    this.edgeD.renderWithRotation(f5);
    this.edgeE.renderWithRotation(f5);
    this.edgeF.renderWithRotation(f5);
    this.edgeG.renderWithRotation(f5);
    this.edgeH.renderWithRotation(f5);

    this.innerBlock.renderWithRotation(f5);

    this.claw1.renderWithRotation(f5);

    this.frontShell1.renderWithRotation(f5);
    this.frontShell6.renderWithRotation(f5);
    this.frontShell7.renderWithRotation(f5);
    this.frontShell8.renderWithRotation(f5);
    this.frontShell9.renderWithRotation(f5);
    this.frontShell2.renderWithRotation(f5);
    this.frontShell3.renderWithRotation(f5);
    this.frontShell4.renderWithRotation(f5);
    this.frontShell5.renderWithRotation(f5);

    this.muzzle3A.renderWithRotation(f5);
    this.muzzle3H.renderWithRotation(f5);
    this.muzzle3G.renderWithRotation(f5);
    this.muzzle3C.renderWithRotation(f5);
    this.muzzle3D.renderWithRotation(f5);
    this.muzzle3E.renderWithRotation(f5);
    this.muzzle3F.renderWithRotation(f5);
    this.muzzle3B.renderWithRotation(f5);
    this.muzzle2A.renderWithRotation(f5);
    this.muzzle2B.renderWithRotation(f5);
    this.muzzle2C.renderWithRotation(f5);
    this.muzzle2D.renderWithRotation(f5);
    this.muzzle2E.renderWithRotation(f5);
    this.muzzle2F.renderWithRotation(f5);
    this.muzzle2G.renderWithRotation(f5);
    this.muzzle2H.renderWithRotation(f5);
    this.muzzle1A.renderWithRotation(f5);
    this.muzzle1B.renderWithRotation(f5);
    this.muzzle1C.renderWithRotation(f5);
    this.muzzle1D.renderWithRotation(f5);
    this.muzzle1E.renderWithRotation(f5);
    this.muzzle1F.renderWithRotation(f5);
    this.muzzle1G.renderWithRotation(f5);
    this.muzzle1H.renderWithRotation(f5);

    this.tube3.renderWithRotation(f5);
    this.tube4.renderWithRotation(f5);
    this.tube5.renderWithRotation(f5);
    this.tube6.renderWithRotation(f5);
    this.tube7.renderWithRotation(f5);
  }


  public void renderCore(float f5) {
    GlStateManager.pushMatrix();
    GlStateManager.translated(0.6875F, 0.875F, 0.0F);
    GlStateManager.scaled(0.99F, 0.7F, 0.7F);
    GlStateManager.translated(-0.6875F, -0.875F, 0.0F);
    this.core.renderWithRotation(f5);
    GlStateManager.popMatrix();
    this.core.renderWithRotation(f5);
  }


  public void renderIndicator(float f5) {
    GlStateManager.pushMatrix();
    GlStateManager.translated(-0.6775F, 0.396875F, 0.0F);
    GlStateManager.scaled(0.8F, 0.99F, 0.8F);
    GlStateManager.translated(0.6775F, -0.396875F, 0.0F);
    this.indicator.renderWithRotation(f5);
    GlStateManager.popMatrix();
    this.indicator.renderWithRotation(f5);
  }


  public void renderClaw(float prog, boolean firingPortal, float f5) {
    this.claw1A.rotateAngleZ = 0.6981316F + -0.3F * (firingPortal ? -prog : prog);
    this.claw1B.rotateAngleZ = 0.87266463F + -0.15F * prog;
    this.claw1C.rotateAngleZ = 0.6981317F + 0.9F * prog;

    this.claw1A.render(f5);
    GlStateManager.pushMatrix();
    GlStateManager.translated(0.0F, 0.96875F, 0.0F);
    GlStateManager.rotatef(135.0F, 1.0F, 0.0F, 0.0F);
    GlStateManager.translated(0.0F, -0.96875F, 0.0F);
    this.claw1A.render(f5);
    GlStateManager.popMatrix();
    GlStateManager.pushMatrix();
    GlStateManager.translated(0.0F, 0.96875F, 0.0F);
    GlStateManager.rotatef(-135.0F, 1.0F, 0.0F, 0.0F);
    GlStateManager.translated(0.0F, -0.96875F, 0.0F);
    this.claw1A.render(f5);
    GlStateManager.popMatrix();
  }


  public void renderTube(float f5) {
    this.tube1.renderWithRotation(f5);
    this.tube2.renderWithRotation(f5);
    this.tube8.renderWithRotation(f5);
  }

  public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
    modelRenderer.rotateAngleX = x;
    modelRenderer.rotateAngleY = y;
    modelRenderer.rotateAngleZ = z;
  }
}
