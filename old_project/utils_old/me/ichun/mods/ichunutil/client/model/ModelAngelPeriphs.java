/*     */ package me.ichun.mods.ichunutil.client.model;
/*     */ 
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ 
/*     */ public class ModelAngelPeriphs
/*     */   extends ModelBase
/*     */ {
/*     */   public ModelRenderer haloOuter;
/*     */   public ModelRenderer haloInner;
/*     */   public ModelRenderer wingSpineLeft1;
/*     */   public ModelRenderer wingSpineLeft2;
/*     */   public ModelRenderer wingFeathersLeftFront1;
/*     */   public ModelRenderer wingFeathersLeftBack1;
/*     */   public ModelRenderer wingSpineLeft3;
/*     */   public ModelRenderer wingFeathersLeftFront2;
/*     */   public ModelRenderer wingFeathersLeftBack2;
/*     */   public ModelRenderer wingSpineLeft4;
/*     */   public ModelRenderer wingFeathersLeftFront3;
/*     */   public ModelRenderer wingFeathersLeftBack3;
/*     */   public ModelRenderer wingSpineLeft5;
/*     */   public ModelRenderer wingFeathersLeftFront4;
/*     */   public ModelRenderer wingFeathersLeftBack4;
/*     */   public ModelRenderer wingFeathersLeftFront5;
/*     */   public ModelRenderer wingFeathersLeftBack5;
/*     */   
/*     */   public ModelAngelPeriphs() {
/*  28 */     this.field_78090_t = 64;
/*  29 */     this.field_78089_u = 64;
/*  30 */     this.wingSpineLeft2 = new ModelRenderer(this, 25, 6);
/*  31 */     this.wingSpineLeft2.func_78793_a(0.0F, 0.0F, 4.5F);
/*  32 */     this.wingSpineLeft2.func_78790_a(-0.3F, -0.4F, 0.0F, 1, 1, 8, 0.0F);
/*  33 */     setRotateAngle(this.wingSpineLeft2, 0.68294734F, 0.8196066F, 0.0F);
/*  34 */     this.wingFeathersLeftBack5 = new ModelRenderer(this, 0, 1);
/*  35 */     this.wingFeathersLeftBack5.func_78793_a(0.5F, -0.3F, 0.0F);
/*  36 */     this.wingFeathersLeftBack5.func_78790_a(-1.0F, 0.4F, 0.0F, 0, 9, 17, 0.0F);
/*  37 */     setRotateAngle(this.wingFeathersLeftBack5, 0.0F, 0.0F, -0.05235988F);
/*  38 */     this.wingFeathersLeftBack1 = new ModelRenderer(this, 26, 30);
/*  39 */     this.wingFeathersLeftBack1.func_78793_a(0.5F, 0.0F, 0.0F);
/*  40 */     this.wingFeathersLeftBack1.func_78790_a(-0.6F, 0.4F, 0.0F, 0, 4, 6, 0.0F);
/*  41 */     setRotateAngle(this.wingFeathersLeftBack1, 0.0F, 0.0F, -0.1134464F);
/*  42 */     this.wingFeathersLeftBack2 = new ModelRenderer(this, 8, 27);
/*  43 */     this.wingFeathersLeftBack2.func_78793_a(-0.5F, 0.0F, -1.0F);
/*  44 */     this.wingFeathersLeftBack2.func_78790_a(0.1F, 0.4F, 0.0F, 0, 5, 9, 0.0F);
/*  45 */     setRotateAngle(this.wingFeathersLeftBack2, 0.0F, 0.0F, -0.09599311F);
/*  46 */     this.wingFeathersLeftFront4 = new ModelRenderer(this, 1, 12);
/*  47 */     this.wingFeathersLeftFront4.func_78793_a(0.5F, -0.3F, 0.0F);
/*  48 */     this.wingFeathersLeftFront4.func_78790_a(0.0F, 0.4F, 0.0F, 0, 9, 15, 0.0F);
/*  49 */     setRotateAngle(this.wingFeathersLeftFront4, 0.0F, 0.0F, 0.05235988F);
/*  50 */     this.wingFeathersLeftFront2 = new ModelRenderer(this, 8, 27);
/*  51 */     this.wingFeathersLeftFront2.func_78793_a(0.5F, 0.0F, -1.0F);
/*  52 */     this.wingFeathersLeftFront2.func_78790_a(0.2F, 0.4F, 0.0F, 0, 5, 9, 0.0F);
/*  53 */     setRotateAngle(this.wingFeathersLeftFront2, 0.0F, 0.0F, 0.09599311F);
/*  54 */     this.wingSpineLeft4 = new ModelRenderer(this, 32, 18);
/*  55 */     this.wingSpineLeft4.func_78793_a(0.4F, 0.0F, 3.7F);
/*  56 */     this.wingSpineLeft4.func_78790_a(-0.5F, -0.5F, 0.0F, 1, 1, 15, 0.0F);
/*  57 */     setRotateAngle(this.wingSpineLeft4, -1.1838568F, 0.8196066F, -0.22759093F);
/*  58 */     this.wingFeathersLeftBack3 = new ModelRenderer(this, 0, 32);
/*  59 */     this.wingFeathersLeftBack3.func_78793_a(0.5F, 0.0F, 0.0F);
/*  60 */     this.wingFeathersLeftBack3.func_78790_a(-0.5F, 0.4F, 0.0F, 0, 6, 4, 0.0F);
/*  61 */     setRotateAngle(this.wingFeathersLeftBack3, 0.0F, 0.0F, -0.064577185F);
/*  62 */     this.haloInner = new ModelRenderer(this, 14, 2);
/*  63 */     this.haloInner.func_78793_a(0.0F, 0.0F, 0.0F);
/*  64 */     this.haloInner.func_78790_a(-2.0F, -10.5F, -2.0F, 4, 1, 4, 0.0F);
/*  65 */     this.wingFeathersLeftFront3 = new ModelRenderer(this, 0, 32);
/*  66 */     this.wingFeathersLeftFront3.func_78793_a(0.5F, 0.0F, 0.0F);
/*  67 */     this.wingFeathersLeftFront3.func_78790_a(0.5F, 0.4F, 0.0F, 0, 6, 4, 0.0F);
/*  68 */     setRotateAngle(this.wingFeathersLeftFront3, 0.0F, 0.0F, 0.064577185F);
/*  69 */     this.wingFeathersLeftFront5 = new ModelRenderer(this, 0, 1);
/*  70 */     this.wingFeathersLeftFront5.func_78793_a(0.5F, -0.3F, 0.0F);
/*  71 */     this.wingFeathersLeftFront5.func_78790_a(0.0F, 0.4F, 0.0F, 0, 9, 17, 0.0F);
/*  72 */     setRotateAngle(this.wingFeathersLeftFront5, 0.0F, 0.0F, 0.05235988F);
/*  73 */     this.haloOuter = new ModelRenderer(this, 0, 0);
/*  74 */     this.haloOuter.func_78793_a(0.0F, 0.0F, 0.0F);
/*  75 */     this.haloOuter.func_78790_a(-3.0F, -10.5F, -3.0F, 6, 1, 6, 0.0F);
/*  76 */     this.wingSpineLeft3 = new ModelRenderer(this, 33, 0);
/*  77 */     this.wingSpineLeft3.func_78793_a(0.0F, 0.0F, 7.9F);
/*  78 */     this.wingSpineLeft3.func_78790_a(0.0F, -0.5F, 0.0F, 1, 1, 4, 0.0F);
/*  79 */     setRotateAngle(this.wingSpineLeft3, -1.0471976F, 0.13665928F, -0.4098033F);
/*  80 */     this.wingFeathersLeftBack4 = new ModelRenderer(this, 1, 12);
/*  81 */     this.wingFeathersLeftBack4.func_78793_a(0.5F, -0.3F, 0.0F);
/*  82 */     this.wingFeathersLeftBack4.func_78790_a(-1.0F, 0.4F, 0.0F, 0, 9, 15, 0.0F);
/*  83 */     setRotateAngle(this.wingFeathersLeftBack4, 0.0F, 0.0F, -0.05235988F);
/*  84 */     this.wingSpineLeft5 = new ModelRenderer(this, 28, 0);
/*  85 */     this.wingSpineLeft5.func_78793_a(0.0F, 0.0F, 14.7F);
/*  86 */     this.wingSpineLeft5.func_78790_a(-0.5F, -0.5F, 0.0F, 1, 1, 17, 0.0F);
/*  87 */     setRotateAngle(this.wingSpineLeft5, -0.5462881F, 0.31869712F, 0.0F);
/*  88 */     this.wingSpineLeft1 = new ModelRenderer(this, 48, 0);
/*  89 */     this.wingSpineLeft1.func_78793_a(1.5F, 2.0F, 1.9F);
/*  90 */     this.wingSpineLeft1.func_78790_a(0.0F, -0.5F, 0.0F, 1, 1, 5, 0.0F);
/*  91 */     setRotateAngle(this.wingSpineLeft1, 0.59184116F, 0.27314404F, 0.0F);
/*  92 */     this.wingFeathersLeftFront1 = new ModelRenderer(this, 26, 30);
/*  93 */     this.wingFeathersLeftFront1.func_78793_a(0.5F, 0.0F, 0.0F);
/*  94 */     this.wingFeathersLeftFront1.func_78790_a(0.6F, 0.4F, 0.0F, 0, 4, 6, 0.0F);
/*  95 */     setRotateAngle(this.wingFeathersLeftFront1, 0.0F, 0.0F, 0.1134464F);
/*  96 */     this.wingSpineLeft1.func_78792_a(this.wingSpineLeft2);
/*  97 */     this.wingSpineLeft5.func_78792_a(this.wingFeathersLeftBack5);
/*  98 */     this.wingSpineLeft1.func_78792_a(this.wingFeathersLeftBack1);
/*  99 */     this.wingSpineLeft2.func_78792_a(this.wingFeathersLeftBack2);
/* 100 */     this.wingSpineLeft4.func_78792_a(this.wingFeathersLeftFront4);
/* 101 */     this.wingSpineLeft2.func_78792_a(this.wingFeathersLeftFront2);
/* 102 */     this.wingSpineLeft3.func_78792_a(this.wingSpineLeft4);
/* 103 */     this.wingSpineLeft3.func_78792_a(this.wingFeathersLeftBack3);
/* 104 */     this.wingSpineLeft3.func_78792_a(this.wingFeathersLeftFront3);
/* 105 */     this.wingSpineLeft5.func_78792_a(this.wingFeathersLeftFront5);
/* 106 */     this.wingSpineLeft2.func_78792_a(this.wingSpineLeft3);
/* 107 */     this.wingSpineLeft4.func_78792_a(this.wingFeathersLeftBack4);
/* 108 */     this.wingSpineLeft4.func_78792_a(this.wingSpineLeft5);
/* 109 */     this.wingSpineLeft1.func_78792_a(this.wingFeathersLeftFront1);
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderHalo(float f5) {
/* 114 */     this.haloInner.func_78785_a(f5);
/* 115 */     this.haloOuter.func_78785_a(f5);
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderWing(float f5) {
/* 120 */     this.wingSpineLeft1.func_78785_a(f5);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setRotations(float progress) {
/* 125 */     setRotateAngle(this.wingSpineLeft1, 0.59184116F, 0.27314404F, 0.0F);
/* 126 */     setRotateAngle(this.wingSpineLeft2, 0.68294734F - 0.22759093F * progress, 0.8196066F, 0.0F);
/* 127 */     setRotateAngle(this.wingSpineLeft3, -1.0471976F - -0.8196066F * progress, 0.13665928F - -0.090931654F * progress, -0.4098033F - -0.3642502F * progress);
/* 128 */     setRotateAngle(this.wingSpineLeft4, -1.1838568F - -1.1838568F * progress, 0.8196066F - 0.18221237F * progress, -0.22759093F);
/* 129 */     setRotateAngle(this.wingSpineLeft5, -0.5462881F - -0.5462881F * progress, 0.31869712F, 0.0F);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
/* 137 */     modelRenderer.field_78795_f = x;
/* 138 */     modelRenderer.field_78796_g = y;
/* 139 */     modelRenderer.field_78808_h = z;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/model/ModelAngelPeriphs.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */