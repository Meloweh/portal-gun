/*    */ package me.ichun.mods.ichunutil.client.module.tabula.model;
/*    */ 
/*    */ import net.minecraft.client.model.ModelBase;
/*    */ import net.minecraft.client.model.ModelRenderer;
/*    */ import net.minecraft.client.renderer.GLAllocation;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ModelSizeControls
/*    */   extends ModelBase
/*    */ {
/*    */   public ModelRenderer shape1;
/*    */   public ModelRenderer shape2;
/*    */   public ModelRenderer shape2_1;
/*    */   public ModelRenderer shape2_2;
/*    */   public ModelRenderer shape2_3;
/*    */   
/*    */   public ModelSizeControls() {
/* 19 */     this.field_78090_t = 64;
/* 20 */     this.field_78089_u = 32;
/* 21 */     this.shape2_1 = new ModelRenderer(this, 0, 0);
/* 22 */     this.shape2_1.func_78793_a(0.0F, 0.0F, 0.0F);
/* 23 */     this.shape2_1.func_78790_a(-0.5F, 1.93F, -4.08F, 1, 1, 3, 0.0F);
/* 24 */     setRotateAngle(this.shape2_1, 1.0471976F, 1.5707964F, 0.0F);
/* 25 */     this.shape1 = new ModelRenderer(this, 0, 0);
/* 26 */     this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
/* 27 */     this.shape1.func_78790_a(-0.5F, -1.0F, -0.5F, 1, 6, 1, 0.0F);
/* 28 */     this.shape2 = new ModelRenderer(this, 0, 0);
/* 29 */     this.shape2.func_78793_a(0.0F, 0.0F, 0.0F);
/* 30 */     this.shape2.func_78790_a(-0.5F, 1.93F, -4.08F, 1, 1, 3, 0.0F);
/* 31 */     setRotateAngle(this.shape2, 1.0471976F, 0.0F, 0.0F);
/* 32 */     this.shape2_3 = new ModelRenderer(this, 0, 0);
/* 33 */     this.shape2_3.func_78793_a(0.0F, 0.0F, 0.0F);
/* 34 */     this.shape2_3.func_78790_a(-0.5F, 1.93F, -4.08F, 1, 1, 3, 0.0F);
/* 35 */     setRotateAngle(this.shape2_3, 1.0471976F, 4.712389F, 0.0F);
/* 36 */     this.shape2_2 = new ModelRenderer(this, 0, 0);
/* 37 */     this.shape2_2.func_78793_a(0.0F, 0.0F, 0.0F);
/* 38 */     this.shape2_2.func_78790_a(-0.5F, 1.93F, -4.08F, 1, 1, 3, 0.0F);
/* 39 */     setRotateAngle(this.shape2_2, 1.0471976F, 3.1415927F, 0.0F);
/* 40 */     this.shape1.func_78792_a(this.shape2_1);
/* 41 */     this.shape1.func_78792_a(this.shape2);
/* 42 */     this.shape1.func_78792_a(this.shape2_3);
/* 43 */     this.shape1.func_78792_a(this.shape2_2);
/*    */   }
/*    */   
/*    */   public void render(float f5) {
/* 47 */     this.shape1.func_78785_a(f5);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
/* 54 */     modelRenderer.field_78795_f = x;
/* 55 */     modelRenderer.field_78796_g = y;
/* 56 */     modelRenderer.field_78808_h = z;
/*    */   }
/*    */ 
/*    */   
/*    */   public void destroy() {
/* 61 */     if (this.shape1.field_78812_q)
/*    */     {
/* 63 */       GLAllocation.func_74523_b(this.shape1.field_78811_r);
/*    */     }
/* 65 */     if (this.shape2.field_78812_q)
/*    */     {
/* 67 */       GLAllocation.func_74523_b(this.shape2.field_78811_r);
/*    */     }
/* 69 */     if (this.shape2_1.field_78812_q)
/*    */     {
/* 71 */       GLAllocation.func_74523_b(this.shape2_1.field_78811_r);
/*    */     }
/* 73 */     if (this.shape2_2.field_78812_q)
/*    */     {
/* 75 */       GLAllocation.func_74523_b(this.shape2_2.field_78811_r);
/*    */     }
/* 77 */     if (this.shape2_3.field_78812_q)
/*    */     {
/* 79 */       GLAllocation.func_74523_b(this.shape2_3.field_78811_r);
/*    */     }
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/tabula/model/ModelSizeControls.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */