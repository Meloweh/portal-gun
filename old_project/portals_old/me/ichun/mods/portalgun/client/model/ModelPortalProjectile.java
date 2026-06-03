/*    */ package me.ichun.mods.portalgun.client.model;
/*    */ 
/*    */ import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
/*    */ import net.minecraft.client.model.ModelBase;
/*    */ import net.minecraft.client.model.ModelRenderer;
/*    */ import net.minecraft.entity.Entity;
/*    */ 
/*    */ public class ModelPortalProjectile
/*    */   extends ModelBase {
/*    */   public static final float FORTY_FIVE_DEGS_IN_RAD = 0.7853982F;
/*    */   public ModelRenderer inner1;
/*    */   public ModelRenderer inner2;
/*    */   public ModelRenderer inner3;
/*    */   public ModelRenderer outer1;
/*    */   public ModelRenderer outer2;
/*    */   public ModelRenderer outer3;
/*    */   
/*    */   public ModelPortalProjectile() {
/* 19 */     this.field_78090_t = 64;
/* 20 */     this.field_78089_u = 32;
/*    */     
/* 22 */     this.inner1 = new ModelRenderer(this, 0, 0);
/* 23 */     this.inner1.func_78793_a(0.0F, 0.0F, 0.0F);
/* 24 */     this.inner1.func_78790_a(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
/*    */     
/* 26 */     this.inner2 = new ModelRenderer(this, 0, 0);
/* 27 */     this.inner2.func_78793_a(0.0F, 0.0F, 0.0F);
/* 28 */     this.inner2.func_78790_a(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
/* 29 */     setRotateAngle(this.inner2, 0.0F, 0.7853982F, 0.7853982F);
/*    */     
/* 31 */     this.inner3 = new ModelRenderer(this, 0, 0);
/* 32 */     this.inner3.func_78793_a(0.0F, 0.0F, 0.0F);
/* 33 */     this.inner3.func_78790_a(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
/* 34 */     setRotateAngle(this.inner3, 0.7853982F, 0.0F, 0.7853982F);
/*    */     
/* 36 */     this.outer1 = new ModelRenderer(this, 0, 0);
/* 37 */     this.outer1.func_78793_a(0.0F, 0.0F, 0.0F);
/* 38 */     this.outer1.func_78790_a(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
/*    */     
/* 40 */     this.outer2 = new ModelRenderer(this, 0, 0);
/* 41 */     this.outer2.func_78793_a(0.0F, 0.0F, 0.0F);
/* 42 */     this.outer2.func_78790_a(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
/* 43 */     setRotateAngle(this.outer2, 0.7853982F, 0.0F, 0.7853982F);
/*    */     
/* 45 */     this.outer3 = new ModelRenderer(this, 0, 0);
/* 46 */     this.outer3.func_78793_a(0.0F, 0.0F, 0.0F);
/* 47 */     this.outer3.func_78790_a(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
/* 48 */     setRotateAngle(this.outer3, 0.0F, 0.7853982F, 0.7853982F);
/*    */   }
/*    */ 
/*    */   
/*    */   public void func_78088_a(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {}
/*    */ 
/*    */   
/*    */   public void render(EntityPortalProjectile epp, float partialTick, float f5) {
/* 56 */     float currentTick = (epp.field_70173_aa + partialTick) / 2.0F;
/*    */     
/* 58 */     this.inner1.field_78795_f = 0.0F + currentTick * 1.2F;
/* 59 */     this.inner1.field_78796_g = 0.0F + currentTick * 1.4F;
/* 60 */     this.inner1.field_78808_h = 0.0F + currentTick * 1.1F;
/*    */     
/* 62 */     this.inner2.field_78795_f = 0.0F + currentTick * 0.8F;
/* 63 */     this.inner2.field_78796_g = 0.7853982F + currentTick * 0.4F;
/* 64 */     this.inner2.field_78808_h = 0.7853982F + currentTick * 0.6F;
/*    */     
/* 66 */     this.inner3.field_78795_f = 0.7853982F + currentTick * 1.5F;
/* 67 */     this.inner3.field_78796_g = 0.0F + currentTick * 1.2F;
/* 68 */     this.inner3.field_78808_h = 0.7853982F + currentTick * 1.3F;
/*    */     
/* 70 */     this.outer1.field_78795_f = 0.0F + currentTick * 0.7F;
/* 71 */     this.outer1.field_78796_g = 0.0F + currentTick * 0.5F;
/* 72 */     this.outer1.field_78808_h = 0.0F + currentTick * 0.6F;
/*    */     
/* 74 */     this.outer2.field_78795_f = 0.7853982F + currentTick * 0.9F;
/* 75 */     this.outer2.field_78796_g = 0.0F + currentTick * 1.0F;
/* 76 */     this.outer2.field_78808_h = 0.7853982F + currentTick * 0.4F;
/*    */     
/* 78 */     this.outer3.field_78795_f = 0.0F + currentTick * 0.3F;
/* 79 */     this.outer3.field_78796_g = 0.7853982F + currentTick * 0.1F;
/* 80 */     this.outer3.field_78808_h = 0.7853982F + currentTick * 0.4F;
/*    */     
/* 82 */     this.inner1.func_78785_a(f5);
/* 83 */     this.inner2.func_78785_a(f5);
/* 84 */     this.inner3.func_78785_a(f5);
/*    */     
/* 86 */     this.outer1.func_78785_a(f5);
/* 87 */     this.outer2.func_78785_a(f5);
/* 88 */     this.outer3.func_78785_a(f5);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
/* 95 */     modelRenderer.field_78795_f = x;
/* 96 */     modelRenderer.field_78796_g = y;
/* 97 */     modelRenderer.field_78808_h = z;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/model/ModelPortalProjectile.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */