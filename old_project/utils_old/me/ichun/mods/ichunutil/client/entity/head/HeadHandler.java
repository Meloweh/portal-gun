/*     */ package me.ichun.mods.ichunutil.client.entity.head;
/*     */ import java.util.HashMap;
/*     */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelBox;
/*     */ import net.minecraft.client.model.ModelLlama;
/*     */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.monster.EntityCreeper;
/*     */ import net.minecraft.entity.monster.EntityGuardian;
/*     */ import net.minecraft.entity.monster.EntityPigZombie;
/*     */ import net.minecraft.entity.monster.EntitySnowman;
/*     */ import net.minecraft.entity.monster.EntityWitch;
/*     */ import net.minecraft.entity.passive.EntityBat;
/*     */ import net.minecraft.entity.passive.EntityCow;
/*     */ import net.minecraft.entity.passive.EntityPig;
/*     */ import net.minecraft.entity.passive.EntitySquid;
/*     */ import net.minecraft.entity.passive.EntityVillager;
/*     */ 
/*     */ public class HeadHandler {
/*  22 */   public static HashMap<Class<? extends EntityLivingBase>, HeadBase> modelOffsetHelpers = new HashMap<Class<? extends EntityLivingBase>, HeadBase>()
/*     */     {
/*     */     
/*     */     };
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   @Nullable
/*     */   public static HeadBase getHelperBase(Class<? extends EntityLivingBase> clz) {
/*  67 */     HeadBase helper = modelOffsetHelpers.get(clz);
/*  68 */     Class<? super EntityLivingBase> clzz = clz.getSuperclass();
/*  69 */     while (helper == null && clzz != EntityLivingBase.class) {
/*     */       
/*  71 */       helper = getHelperBase((Class)clzz);
/*  72 */       if (helper != null) {
/*     */         
/*  74 */         helper = helper.clone();
/*  75 */         modelOffsetHelpers.put(clz, helper);
/*     */         break;
/*     */       } 
/*  78 */       clzz = clzz.getSuperclass();
/*     */     } 
/*  80 */     return helper;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void setHeadModel(HeadBase helper, RenderLivingBase renderer) {
/*  85 */     if (helper.headModel == null || iChunUtil.config.aggressiveHeadTracking == 1 || (iChunUtil.config.aggressiveHeadTracking == 2 && renderer instanceof net.minecraft.client.renderer.entity.RenderPlayer)) {
/*     */       
/*  87 */       ModelBase model = renderer.func_177087_b();
/*  88 */       helper.headModel = new ModelRenderer[1];
/*  89 */       if (model instanceof ModelBiped) {
/*     */         
/*  91 */         helper.headModel[0] = ((ModelBiped)model).field_78116_c;
/*     */       }
/*  93 */       else if (model instanceof ModelHorse) {
/*     */         
/*  95 */         helper.headModel[0] = (iChunUtil.config.horseEasterEgg == 1) ? ((ModelHorse)model).field_110715_k : ((ModelHorse)model).field_110709_a;
/*     */       }
/*  97 */       else if (model instanceof ModelLlama) {
/*     */         
/*  99 */         helper.headModel[0] = (iChunUtil.config.horseEasterEgg == 1) ? ((ModelLlama)model).field_78148_b : ((ModelLlama)model).field_78150_a;
/*     */       }
/* 101 */       else if (model instanceof ModelIllager) {
/*     */         
/* 103 */         helper.headModel[0] = ((ModelIllager)model).field_191217_a;
/*     */       }
/* 105 */       else if (model instanceof ModelBat) {
/*     */         
/* 107 */         helper.headModel[0] = ((ModelBat)model).field_82895_a;
/*     */       }
/* 109 */       else if (model instanceof ModelBlaze) {
/*     */         
/* 111 */         helper.headModel[0] = ((ModelBlaze)model).field_78105_b;
/*     */       }
/* 113 */       else if (model instanceof ModelChicken) {
/*     */         
/* 115 */         helper.headModel[0] = ((ModelChicken)model).field_78142_a;
/*     */       }
/* 117 */       else if (model instanceof ModelQuadruped) {
/*     */         
/* 119 */         helper.headModel[0] = ((ModelQuadruped)model).field_78150_a;
/*     */       }
/* 121 */       else if (model instanceof ModelCreeper) {
/*     */         
/* 123 */         helper.headModel[0] = ((ModelCreeper)model).field_78135_a;
/*     */       }
/* 125 */       else if (model instanceof ModelDragon) {
/*     */         
/* 127 */         helper.headModel[0] = ((ModelDragon)model).field_78221_a;
/*     */       }
/* 129 */       else if (model instanceof ModelEnderMite) {
/*     */         
/* 131 */         helper.headModel[0] = ((ModelEnderMite)model).field_178713_d[0];
/*     */       }
/* 133 */       else if (model instanceof ModelGhast) {
/*     */         
/* 135 */         helper.headModel[0] = ((ModelGhast)model).field_78128_a;
/*     */       }
/* 137 */       else if (model instanceof ModelGuardian) {
/*     */         
/* 139 */         helper.headModel[0] = ((ModelGuardian)model).field_178710_a;
/*     */       }
/* 141 */       else if (model instanceof ModelIronGolem) {
/*     */         
/* 143 */         helper.headModel[0] = ((ModelIronGolem)model).field_78178_a;
/*     */       }
/* 145 */       else if (model instanceof ModelMagmaCube) {
/*     */         
/* 147 */         helper.headModel[0] = ((ModelMagmaCube)model).field_78108_b;
/*     */       }
/* 149 */       else if (model instanceof ModelOcelot) {
/*     */         
/* 151 */         helper.headModel[0] = ((ModelOcelot)model).field_78156_g;
/*     */       }
/* 153 */       else if (model instanceof ModelParrot) {
/*     */         
/* 155 */         helper.headModel[0] = ((ModelParrot)model).field_192768_e;
/*     */       }
/* 157 */       else if (model instanceof ModelRabbit) {
/*     */         
/* 159 */         helper.headModel[0] = ((ModelRabbit)model).field_178704_h;
/*     */       }
/* 161 */       else if (model instanceof ModelShulker) {
/*     */         
/* 163 */         helper.headModel[0] = ((ModelShulker)model).field_187066_a;
/*     */       }
/* 165 */       else if (model instanceof ModelSilverfish) {
/*     */         
/* 167 */         helper.headModel[0] = ((ModelSilverfish)model).field_78171_a[0];
/*     */       }
/* 169 */       else if (model instanceof ModelSlime) {
/*     */         
/* 171 */         helper.headModel[0] = ((ModelSlime)model).field_78200_a;
/*     */       }
/* 173 */       else if (model instanceof ModelSnowMan) {
/*     */         
/* 175 */         helper.headModel[0] = ((ModelSnowMan)model).field_78195_c;
/*     */       }
/* 177 */       else if (model instanceof ModelSpider) {
/*     */         
/* 179 */         helper.headModel[0] = ((ModelSpider)model).field_78209_a;
/*     */       }
/* 181 */       else if (model instanceof ModelSquid) {
/*     */         
/* 183 */         helper.headModel[0] = ((ModelSquid)model).field_78202_a;
/*     */       }
/* 185 */       else if (model instanceof ModelVillager) {
/*     */         
/* 187 */         helper.headModel[0] = ((ModelVillager)model).field_78191_a;
/*     */       }
/* 189 */       else if (model instanceof ModelWither) {
/*     */         
/* 191 */         helper.headModel = ((ModelWither)model).field_82904_b;
/*     */       }
/* 193 */       else if (model instanceof ModelWolf) {
/*     */         
/* 195 */         helper.headModel[0] = ((ModelWolf)model).field_78185_a;
/*     */       } 
/* 197 */       for (ModelRenderer head : helper.headModel) {
/*     */         
/* 199 */         if (head == null) {
/*     */           
/* 201 */           helper.headModel = null;
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @Nullable
/*     */   public static CubeInfo getHeadInfo(HeadBase helper) {
/* 211 */     if (helper.headInfo == null && helper.headModel != null && !(helper.headModel[0]).field_78804_l.isEmpty()) {
/*     */       
/* 213 */       ModelBox box = (helper.headModel[0]).field_78804_l.get(0);
/* 214 */       helper.headInfo = ModelHelper.createCubeInfoFromModelBox(helper.headModel[0], box, (box.field_78247_g != null) ? box.field_78247_g.substring(box.field_78247_g.lastIndexOf(".") + 1) : "");
/*     */     } 
/* 216 */     return (CubeInfo)helper.headInfo;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */