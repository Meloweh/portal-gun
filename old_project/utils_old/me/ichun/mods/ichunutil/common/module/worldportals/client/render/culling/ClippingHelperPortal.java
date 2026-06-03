/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.client.render.culling;
/*     */ 
/*     */ import java.nio.FloatBuffer;
/*     */ import net.minecraft.client.renderer.GLAllocation;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.culling.ClippingHelper;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class ClippingHelperPortal
/*     */   extends ClippingHelper
/*     */ {
/*  15 */   private static ClippingHelperPortal instance = new ClippingHelperPortal();
/*  16 */   private FloatBuffer projectionMatrixBuffer = GLAllocation.func_74529_h(16);
/*  17 */   private FloatBuffer modelviewMatrixBuffer = GLAllocation.func_74529_h(16);
/*  18 */   private FloatBuffer floatBuffer16 = GLAllocation.func_74529_h(16);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static ClippingHelper getInstance() {
/*  25 */     instance.init();
/*  26 */     return instance;
/*     */   }
/*     */ 
/*     */   
/*     */   private void normalize(float[] p_180547_1_) {
/*  31 */     float f = MathHelper.func_76129_c(p_180547_1_[0] * p_180547_1_[0] + p_180547_1_[1] * p_180547_1_[1] + p_180547_1_[2] * p_180547_1_[2]);
/*  32 */     p_180547_1_[0] = p_180547_1_[0] / f;
/*  33 */     p_180547_1_[1] = p_180547_1_[1] / f;
/*  34 */     p_180547_1_[2] = p_180547_1_[2] / f;
/*  35 */     p_180547_1_[3] = p_180547_1_[3] / f;
/*     */   }
/*     */ 
/*     */   
/*     */   public void init() {
/*  40 */     this.projectionMatrixBuffer.clear();
/*  41 */     this.modelviewMatrixBuffer.clear();
/*  42 */     this.floatBuffer16.clear();
/*  43 */     GlStateManager.func_179111_a(2983, this.projectionMatrixBuffer);
/*  44 */     GlStateManager.func_179111_a(2982, this.modelviewMatrixBuffer);
/*  45 */     float[] afloat = this.field_178625_b;
/*  46 */     float[] afloat1 = this.field_178626_c;
/*  47 */     this.projectionMatrixBuffer.flip().limit(16);
/*  48 */     this.projectionMatrixBuffer.get(afloat);
/*  49 */     this.modelviewMatrixBuffer.flip().limit(16);
/*  50 */     this.modelviewMatrixBuffer.get(afloat1);
/*  51 */     this.field_78554_d[0] = afloat1[0] * afloat[0] + afloat1[1] * afloat[4] + afloat1[2] * afloat[8] + afloat1[3] * afloat[12];
/*  52 */     this.field_78554_d[1] = afloat1[0] * afloat[1] + afloat1[1] * afloat[5] + afloat1[2] * afloat[9] + afloat1[3] * afloat[13];
/*  53 */     this.field_78554_d[2] = afloat1[0] * afloat[2] + afloat1[1] * afloat[6] + afloat1[2] * afloat[10] + afloat1[3] * afloat[14];
/*  54 */     this.field_78554_d[3] = afloat1[0] * afloat[3] + afloat1[1] * afloat[7] + afloat1[2] * afloat[11] + afloat1[3] * afloat[15];
/*  55 */     this.field_78554_d[4] = afloat1[4] * afloat[0] + afloat1[5] * afloat[4] + afloat1[6] * afloat[8] + afloat1[7] * afloat[12];
/*  56 */     this.field_78554_d[5] = afloat1[4] * afloat[1] + afloat1[5] * afloat[5] + afloat1[6] * afloat[9] + afloat1[7] * afloat[13];
/*  57 */     this.field_78554_d[6] = afloat1[4] * afloat[2] + afloat1[5] * afloat[6] + afloat1[6] * afloat[10] + afloat1[7] * afloat[14];
/*  58 */     this.field_78554_d[7] = afloat1[4] * afloat[3] + afloat1[5] * afloat[7] + afloat1[6] * afloat[11] + afloat1[7] * afloat[15];
/*  59 */     this.field_78554_d[8] = afloat1[8] * afloat[0] + afloat1[9] * afloat[4] + afloat1[10] * afloat[8] + afloat1[11] * afloat[12];
/*  60 */     this.field_78554_d[9] = afloat1[8] * afloat[1] + afloat1[9] * afloat[5] + afloat1[10] * afloat[9] + afloat1[11] * afloat[13];
/*  61 */     this.field_78554_d[10] = afloat1[8] * afloat[2] + afloat1[9] * afloat[6] + afloat1[10] * afloat[10] + afloat1[11] * afloat[14];
/*  62 */     this.field_78554_d[11] = afloat1[8] * afloat[3] + afloat1[9] * afloat[7] + afloat1[10] * afloat[11] + afloat1[11] * afloat[15];
/*  63 */     this.field_78554_d[12] = afloat1[12] * afloat[0] + afloat1[13] * afloat[4] + afloat1[14] * afloat[8] + afloat1[15] * afloat[12];
/*  64 */     this.field_78554_d[13] = afloat1[12] * afloat[1] + afloat1[13] * afloat[5] + afloat1[14] * afloat[9] + afloat1[15] * afloat[13];
/*  65 */     this.field_78554_d[14] = afloat1[12] * afloat[2] + afloat1[13] * afloat[6] + afloat1[14] * afloat[10] + afloat1[15] * afloat[14];
/*  66 */     this.field_78554_d[15] = afloat1[12] * afloat[3] + afloat1[13] * afloat[7] + afloat1[14] * afloat[11] + afloat1[15] * afloat[15];
/*  67 */     float[] afloat2 = this.field_78557_a[0];
/*  68 */     afloat2[0] = this.field_78554_d[3] - this.field_78554_d[0];
/*  69 */     afloat2[1] = this.field_78554_d[7] - this.field_78554_d[4];
/*  70 */     afloat2[2] = this.field_78554_d[11] - this.field_78554_d[8];
/*  71 */     afloat2[3] = this.field_78554_d[15] - this.field_78554_d[12];
/*  72 */     normalize(afloat2);
/*  73 */     float[] afloat3 = this.field_78557_a[1];
/*  74 */     afloat3[0] = this.field_78554_d[3] + this.field_78554_d[0];
/*  75 */     afloat3[1] = this.field_78554_d[7] + this.field_78554_d[4];
/*  76 */     afloat3[2] = this.field_78554_d[11] + this.field_78554_d[8];
/*  77 */     afloat3[3] = this.field_78554_d[15] + this.field_78554_d[12];
/*  78 */     normalize(afloat3);
/*  79 */     float[] afloat4 = this.field_78557_a[2];
/*  80 */     afloat4[0] = this.field_78554_d[3] + this.field_78554_d[1];
/*  81 */     afloat4[1] = this.field_78554_d[7] + this.field_78554_d[5];
/*  82 */     afloat4[2] = this.field_78554_d[11] + this.field_78554_d[9];
/*  83 */     afloat4[3] = this.field_78554_d[15] + this.field_78554_d[13];
/*  84 */     normalize(afloat4);
/*  85 */     float[] afloat5 = this.field_78557_a[3];
/*  86 */     afloat5[0] = this.field_78554_d[3] - this.field_78554_d[1];
/*  87 */     afloat5[1] = this.field_78554_d[7] - this.field_78554_d[5];
/*  88 */     afloat5[2] = this.field_78554_d[11] - this.field_78554_d[9];
/*  89 */     afloat5[3] = this.field_78554_d[15] - this.field_78554_d[13];
/*  90 */     normalize(afloat5);
/*  91 */     float[] afloat6 = this.field_78557_a[4];
/*  92 */     afloat6[0] = this.field_78554_d[3] - this.field_78554_d[2];
/*  93 */     afloat6[1] = this.field_78554_d[7] - this.field_78554_d[6];
/*  94 */     afloat6[2] = this.field_78554_d[11] - this.field_78554_d[10];
/*  95 */     afloat6[3] = this.field_78554_d[15] - this.field_78554_d[14];
/*  96 */     normalize(afloat6);
/*  97 */     float[] afloat7 = this.field_78557_a[5];
/*  98 */     afloat7[0] = this.field_78554_d[3] + this.field_78554_d[2];
/*  99 */     afloat7[1] = this.field_78554_d[7] + this.field_78554_d[6];
/* 100 */     afloat7[2] = this.field_78554_d[11] + this.field_78554_d[10];
/* 101 */     afloat7[3] = this.field_78554_d[15] + this.field_78554_d[14];
/* 102 */     normalize(afloat7);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/render/culling/ClippingHelperPortal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */