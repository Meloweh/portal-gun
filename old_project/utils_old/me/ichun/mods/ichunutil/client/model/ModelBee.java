/*    */ package me.ichun.mods.ichunutil.client.model;
/*    */ 
/*    */ import net.minecraft.client.model.ModelBase;
/*    */ import net.minecraft.client.model.ModelRenderer;
/*    */ 
/*    */ public class ModelBee
/*    */   extends ModelBase
/*    */ {
/*    */   public ModelRenderer shape1;
/*    */   
/*    */   public ModelBee() {
/* 12 */     this.field_78090_t = 4;
/* 13 */     this.field_78089_u = 2;
/* 14 */     this.shape1 = new ModelRenderer(this, 0, 0);
/* 15 */     this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
/* 16 */     this.shape1.func_78790_a(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
/*    */   }
/*    */ 
/*    */   
/*    */   public void render(float f5) {
/* 21 */     this.shape1.func_78785_a(f5);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/model/ModelBee.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */