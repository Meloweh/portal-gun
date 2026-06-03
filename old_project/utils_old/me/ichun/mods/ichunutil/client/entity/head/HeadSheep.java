/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.passive.EntitySheep;
/*    */ import net.minecraft.item.EnumDyeColor;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadSheep
/*    */   extends HeadBase<EntitySheep>
/*    */ {
/*    */   public float getPupilScale(EntitySheep living, float partialTick, int eye) {
/* 18 */     if (living.func_70892_o())
/*    */     {
/* 20 */       return 0.5F;
/*    */     }
/* 22 */     return super.getPupilScale((EntityLivingBase)living, partialTick, eye);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getIrisColours(EntitySheep living, float partialTick, int eye) {
/* 28 */     if (living.func_145818_k_() && "jeb_".equals(living.func_95999_t())) {
/*    */       
/* 30 */       this.livingRand.setSeed((Math.abs(living.hashCode()) * 9823 * (eye + 1)));
/* 31 */       int i = living.field_70173_aa / 25 + living.func_145782_y() + this.livingRand.nextInt(25);
/* 32 */       int j = (EnumDyeColor.values()).length;
/* 33 */       int k = i % j;
/* 34 */       int l = (i + 1) % j;
/* 35 */       float f = ((living.field_70173_aa % 25) + partialTick) / 25.0F;
/* 36 */       float[] afloat1 = EntitySheep.func_175513_a(EnumDyeColor.func_176764_b(k));
/* 37 */       float[] afloat2 = EntitySheep.func_175513_a(EnumDyeColor.func_176764_b(l));
/* 38 */       return new float[] { afloat1[0] * (1.0F - f) + afloat2[0] * f, afloat1[1] * (1.0F - f) + afloat2[1] * f, afloat1[2] * (1.0F - f) + afloat2[2] * f };
/*    */     } 
/* 40 */     if (living.func_70892_o()) {
/*    */       
/* 42 */       float[] afloat = EntitySheep.func_175513_a(living.func_175509_cj());
/* 43 */       return afloat;
/*    */     } 
/* 45 */     return this.irisColour;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getPupilColours(EntitySheep living, float partialTick, int eye) {
/* 51 */     if (living.func_145818_k_() && "jeb_".equals(living.func_95999_t())) {
/*    */       
/* 53 */       this.livingRand.setSeed((Math.abs(living.hashCode()) * 2145 * (eye + 1)));
/* 54 */       int i = living.field_70173_aa / 25 + living.func_145782_y() + this.livingRand.nextInt(25);
/* 55 */       int j = (EnumDyeColor.values()).length;
/* 56 */       int k = i % j;
/* 57 */       int l = (i + 1) % j;
/* 58 */       float f = ((living.field_70173_aa % 25) + partialTick) / 25.0F;
/* 59 */       float[] afloat1 = EntitySheep.func_175513_a(EnumDyeColor.func_176764_b(k));
/* 60 */       float[] afloat2 = EntitySheep.func_175513_a(EnumDyeColor.func_176764_b(l));
/* 61 */       return new float[] { afloat1[0] * (1.0F - f) + afloat2[0] * f, afloat1[1] * (1.0F - f) + afloat2[1] * f, afloat1[2] * (1.0F - f) + afloat2[2] * f };
/*    */     } 
/* 63 */     if (living.func_70892_o())
/*    */     {
/* 65 */       return this.irisColour;
/*    */     }
/*    */ 
/*    */     
/* 69 */     EnumDyeColor clr = living.func_175509_cj();
/* 70 */     if (clr != EnumDyeColor.WHITE) {
/*    */       
/* 72 */       float[] afloat = EntitySheep.func_175513_a(clr);
/* 73 */       return afloat;
/*    */     } 
/* 75 */     return this.pupilColour;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadSheep.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */