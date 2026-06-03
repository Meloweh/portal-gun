/*     */ package me.ichun.mods.ichunutil.client.module.tabula.model;
/*     */ 
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ import net.minecraft.client.renderer.GLAllocation;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ModelRotationControls
/*     */   extends ModelBase
/*     */ {
/*     */   public ModelRenderer shape1;
/*     */   public ModelRenderer shape1_1;
/*     */   public ModelRenderer shape1_2;
/*     */   public ModelRenderer shape1_3;
/*     */   public ModelRenderer shape1_4;
/*     */   public ModelRenderer shape1_5;
/*     */   public ModelRenderer shape1_6;
/*     */   public ModelRenderer shape1_7;
/*     */   
/*     */   public ModelRotationControls() {
/*  22 */     this.field_78090_t = 64;
/*  23 */     this.field_78089_u = 32;
/*  24 */     this.shape1_2 = new ModelRenderer(this, 0, 0);
/*  25 */     this.shape1_2.func_78793_a(0.0F, 0.0F, 0.0F);
/*  26 */     this.shape1_2.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*  27 */     setRotateAngle(this.shape1_2, 0.0F, 3.1415927F, 0.0F);
/*  28 */     this.shape1_1 = new ModelRenderer(this, 0, 0);
/*  29 */     this.shape1_1.func_78793_a(0.0F, 0.0F, 0.0F);
/*  30 */     this.shape1_1.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*  31 */     setRotateAngle(this.shape1_1, 0.0F, 2.3561945F, 0.0F);
/*  32 */     this.shape1_7 = new ModelRenderer(this, 0, 0);
/*  33 */     this.shape1_7.func_78793_a(0.0F, 0.0F, 0.0F);
/*  34 */     this.shape1_7.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*  35 */     setRotateAngle(this.shape1_7, 0.0F, 0.7853982F, 0.0F);
/*  36 */     this.shape1_6 = new ModelRenderer(this, 0, 0);
/*  37 */     this.shape1_6.func_78793_a(0.0F, 0.0F, 0.0F);
/*  38 */     this.shape1_6.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*  39 */     setRotateAngle(this.shape1_6, 0.0F, 1.5707964F, 0.0F);
/*  40 */     this.shape1_5 = new ModelRenderer(this, 0, 0);
/*  41 */     this.shape1_5.func_78793_a(0.0F, 0.0F, 0.0F);
/*  42 */     this.shape1_5.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*  43 */     setRotateAngle(this.shape1_5, 0.0F, 5.497787F, 0.0F);
/*  44 */     this.shape1_4 = new ModelRenderer(this, 0, 0);
/*  45 */     this.shape1_4.func_78793_a(0.0F, 0.0F, 0.0F);
/*  46 */     this.shape1_4.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*  47 */     setRotateAngle(this.shape1_4, 0.0F, 4.712389F, 0.0F);
/*  48 */     this.shape1_3 = new ModelRenderer(this, 0, 0);
/*  49 */     this.shape1_3.func_78793_a(0.0F, 0.0F, 0.0F);
/*  50 */     this.shape1_3.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*  51 */     setRotateAngle(this.shape1_3, 0.0F, 3.9269907F, 0.0F);
/*  52 */     this.shape1 = new ModelRenderer(this, 0, 0);
/*  53 */     this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
/*  54 */     this.shape1.func_78790_a(-2.5F, -0.5F, 5.04F, 5, 1, 1, 0.0F);
/*     */   }
/*     */   
/*     */   public void render(float f5) {
/*  58 */     this.shape1_2.func_78785_a(f5);
/*  59 */     this.shape1_1.func_78785_a(f5);
/*  60 */     this.shape1_7.func_78785_a(f5);
/*  61 */     this.shape1_6.func_78785_a(f5);
/*  62 */     this.shape1_5.func_78785_a(f5);
/*  63 */     this.shape1_4.func_78785_a(f5);
/*  64 */     this.shape1_3.func_78785_a(f5);
/*  65 */     this.shape1.func_78785_a(f5);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
/*  72 */     modelRenderer.field_78795_f = x;
/*  73 */     modelRenderer.field_78796_g = y;
/*  74 */     modelRenderer.field_78808_h = z;
/*     */   }
/*     */ 
/*     */   
/*     */   public void destroy() {
/*  79 */     if (this.shape1.field_78812_q)
/*     */     {
/*  81 */       GLAllocation.func_74523_b(this.shape1.field_78811_r);
/*     */     }
/*  83 */     if (this.shape1_1.field_78812_q)
/*     */     {
/*  85 */       GLAllocation.func_74523_b(this.shape1_1.field_78811_r);
/*     */     }
/*  87 */     if (this.shape1_2.field_78812_q)
/*     */     {
/*  89 */       GLAllocation.func_74523_b(this.shape1_2.field_78811_r);
/*     */     }
/*  91 */     if (this.shape1_3.field_78812_q)
/*     */     {
/*  93 */       GLAllocation.func_74523_b(this.shape1_3.field_78811_r);
/*     */     }
/*  95 */     if (this.shape1_4.field_78812_q)
/*     */     {
/*  97 */       GLAllocation.func_74523_b(this.shape1_4.field_78811_r);
/*     */     }
/*  99 */     if (this.shape1_5.field_78812_q)
/*     */     {
/* 101 */       GLAllocation.func_74523_b(this.shape1_5.field_78811_r);
/*     */     }
/* 103 */     if (this.shape1_6.field_78812_q)
/*     */     {
/* 105 */       GLAllocation.func_74523_b(this.shape1_6.field_78811_r);
/*     */     }
/* 107 */     if (this.shape1_7.field_78812_q)
/*     */     {
/* 109 */       GLAllocation.func_74523_b(this.shape1_7.field_78811_r);
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/tabula/model/ModelRotationControls.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */