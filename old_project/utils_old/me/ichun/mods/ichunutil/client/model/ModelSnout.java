/*    */ package me.ichun.mods.ichunutil.client.model;
/*    */ 
/*    */ import net.minecraft.client.model.ModelBase;
/*    */ import net.minecraft.client.model.ModelRenderer;
/*    */ 
/*    */ public class ModelSnout
/*    */   extends ModelBase
/*    */ {
/*    */   public ModelRenderer snout;
/*    */   
/*    */   public ModelSnout() {
/* 12 */     this.snout = new ModelRenderer(this, 16, 16);
/* 13 */     this.snout.func_78793_a(0.0F, 0.0F, 0.0F);
/* 14 */     this.snout.func_78790_a(-2.0F, -3.5F, -5.0F, 4, 3, 1, 0.0F);
/*    */   }
/*    */ 
/*    */   
/*    */   public void render(float f5) {
/* 19 */     this.snout.func_78785_a(f5);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/model/ModelSnout.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */