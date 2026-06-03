/*     */ package me.ichun.mods.ichunutil.api.client.head;
/*     */ 
/*     */ import java.util.Map;
/*     */ import java.util.Random;
/*     */ import java.util.function.BooleanSupplier;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelQuadruped;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class HeadBase<E extends EntityLivingBase>
/*     */ {
/*     */   public static BooleanSupplier acidEyesBooleanSupplier = () -> false;
/*  25 */   public ModelRenderer[] headModel = null;
/*  26 */   public Object headInfo = null;
/*     */ 
/*     */   
/*  29 */   public float[] headJoint = new float[3];
/*  30 */   public float[] eyeOffset = new float[] { 0.0F, 0.25F, 0.25F };
/*  31 */   public float[] irisColour = new float[] { 0.9F, 0.9F, 0.9F };
/*  32 */   public float[] pupilColour = new float[] { 0.0F, 0.0F, 0.0F };
/*  33 */   public float halfInterpupillaryDistance = 0.125F;
/*  34 */   public float eyeScale = 0.75F;
/*     */ 
/*     */   
/*  37 */   public float headTop = 0.5F;
/*  38 */   public float headFront = 0.25F;
/*     */   
/*  40 */   public Random livingRand = new Random();
/*     */   
/*     */   public int[] acidTime;
/*     */   
/*     */   public HeadBase setHeadJoint(float jointX, float jointY, float jointZ) {
/*  45 */     this.headJoint = new float[] { jointX, jointY, jointZ };
/*  46 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public HeadBase setEyeOffset(float offsetX, float offsetY, float offsetZ) {
/*  51 */     this.eyeOffset = new float[] { offsetX, offsetY, offsetZ };
/*  52 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public HeadBase setHalfInterpupillaryDistance(float dist) {
/*  57 */     this.halfInterpupillaryDistance = dist;
/*  58 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public HeadBase setEyeScale(float scale) {
/*  63 */     this.eyeScale = scale;
/*  64 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public float[] getHeadJointOffset(E living, float partialTick, int eye) {
/*  69 */     this.headJoint[0] = -((this.headModel[0]).field_78800_c / 16.0F);
/*  70 */     this.headJoint[1] = -((this.headModel[0]).field_78797_d / 16.0F);
/*  71 */     this.headJoint[2] = -((this.headModel[0]).field_78798_e / 16.0F);
/*  72 */     return this.headJoint;
/*     */   }
/*     */ 
/*     */   
/*     */   public float[] getEyeOffsetFromJoint(E living, float partialTick, int eye) {
/*  77 */     return this.eyeOffset;
/*     */   }
/*     */ 
/*     */   
/*     */   public int getEyeCount(E living) {
/*  82 */     return 2;
/*     */   }
/*     */ 
/*     */   
/*     */   public float maxEyeSizeGrowth(E living, int eye) {
/*  87 */     return 0.0F;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getEyeSideOffset(E living, float partialTick, int eye) {
/*  92 */     return (eye == 0) ? this.halfInterpupillaryDistance : -this.halfInterpupillaryDistance;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getEyeScale(E living, float partialTick, int eye) {
/*  97 */     return this.eyeScale;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getEyeRotation(E living, float partialTick, int eye) {
/* 102 */     return 0.0F;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getPupilScale(E living, float partialTick, int eye) {
/* 107 */     if (acidEyesBooleanSupplier.getAsBoolean() || ((Integer)living.func_184212_Q().func_187225_a(EntityLivingBase.field_184633_f)).intValue() > 0) {
/*     */       
/* 109 */       this.livingRand.setSeed((Math.abs(living.hashCode()) * 1000));
/* 110 */       int eyeCount = getEyeCount(living);
/* 111 */       if (this.acidTime == null || this.acidTime.length < eyeCount)
/*     */       {
/* 113 */         this.acidTime = new int[eyeCount];
/*     */       }
/* 115 */       for (int i = 0; i < eyeCount; i++)
/*     */       {
/* 117 */         this.acidTime[i] = 20 + this.livingRand.nextInt(20);
/*     */       }
/* 119 */       return 0.3F + ((float)Math.sin(Math.toRadians(((((EntityLivingBase)living).field_70173_aa + partialTick) / this.acidTime[eye] * 360.0F))) + 1.0F) / 2.0F;
/*     */     } 
/* 121 */     return 1.0F + 0.35F * (((EntityLivingBase)living).field_70725_aQ + partialTick) / 20.0F;
/*     */   }
/*     */ 
/*     */   
/*     */   public float[] getIrisColours(E living, float partialTick, int eye) {
/* 126 */     return this.irisColour;
/*     */   }
/*     */ 
/*     */   
/*     */   public float[] getPupilColours(E living, float partialTick, int eye) {
/* 131 */     return this.pupilColour;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getHeadTopOffsetFromJoint(E living, float partialTick, int eye) {
/* 136 */     return this.headTop;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getHeadFrontOffsetFromJoint(E living, float partialTick, int eye) {
/* 141 */     return this.headFront;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getHeadYaw(E living, float partialTick, int eye) {
/* 146 */     return (float)Math.toDegrees((this.headModel[0]).field_78796_g);
/*     */   }
/*     */ 
/*     */   
/*     */   public float getHeadPitch(E living, float partialTick, int eye) {
/* 151 */     return (float)Math.toDegrees((this.headModel[0]).field_78795_f);
/*     */   }
/*     */ 
/*     */   
/*     */   public float getHeadRoll(E living, float partialTick, int eye) {
/* 156 */     return (float)Math.toDegrees((this.headModel[0]).field_78808_h);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean affectedByInvisibility(E living, int eye) {
/* 161 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean doesEyeGlow(E living, int eye) {
/* 166 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public void preChildEntHeadRenderCalls(E living, RenderLivingBase render) {
/* 171 */     if (living.func_70631_g_()) {
/*     */       
/* 173 */       float modelScale = 0.0625F;
/* 174 */       ModelBase model = render.func_177087_b();
/* 175 */       if (model instanceof net.minecraft.client.model.ModelBiped) {
/*     */         
/* 177 */         GlStateManager.func_179152_a(0.75F, 0.75F, 0.75F);
/* 178 */         GlStateManager.func_179109_b(0.0F, 16.0F * modelScale, 0.0F);
/*     */       }
/* 180 */       else if (model instanceof ModelQuadruped) {
/*     */         
/* 182 */         if (model instanceof net.minecraft.client.model.ModelPolarBear)
/*     */         {
/* 184 */           GlStateManager.func_179152_a(0.6666667F, 0.6666667F, 0.6666667F);
/*     */         }
/* 186 */         GlStateManager.func_179109_b(0.0F, ((ModelQuadruped)model).field_78145_g * modelScale, ((ModelQuadruped)model).field_78151_h * modelScale);
/*     */       }
/* 188 */       else if (model instanceof net.minecraft.client.model.ModelChicken) {
/*     */         
/* 190 */         GlStateManager.func_179109_b(0.0F, 5.0F * modelScale, 2.0F * modelScale);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public HeadBase clone() {
/*     */     try {
/* 199 */       HeadBase clone = (HeadBase)getClass().newInstance();
/* 200 */       for (int i = 0; i < 3; i++) {
/*     */         
/* 202 */         clone.headJoint[i] = this.headJoint[i];
/* 203 */         clone.eyeOffset[i] = this.eyeOffset[i];
/*     */       } 
/* 205 */       clone.halfInterpupillaryDistance = this.halfInterpupillaryDistance;
/* 206 */       clone.eyeScale = this.eyeScale;
/* 207 */       return clone;
/*     */     }
/* 209 */     catch (Exception exception) {
/* 210 */       return new HeadBase();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void registerHeadHelper(Class<? extends EntityLivingBase> clz, HeadBase base) {
/*     */     try {
/* 218 */       Class<?> clzz = Class.forName("me.ichun.mods.ichunutil.client.entity.head.HeadHandler");
/* 219 */       Map<Class<? extends EntityLivingBase>, HeadBase> modelOffsetHelpers = (Map)ObfuscationReflectionHelper.getPrivateValue(clzz, null, "modelOffsetHelpers");
/* 220 */       modelOffsetHelpers.put(clz, base);
/*     */     }
/* 222 */     catch (Exception e) {
/*     */       
/* 224 */       System.out.println("Error registering head helper class: " + clz.getName());
/* 225 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/api/client/head/HeadBase.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */