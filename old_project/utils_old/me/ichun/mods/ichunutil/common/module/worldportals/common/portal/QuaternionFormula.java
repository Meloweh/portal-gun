/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.common.portal;
/*     */ 
/*     */ import java.util.HashMap;
/*     */ import javax.vecmath.Matrix3f;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class QuaternionFormula
/*     */ {
/*  11 */   public static final Quaternion NO_ROTATION_QUAT = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
/*  12 */   public static final QuaternionFormula NO_ROTATION = new QuaternionFormula(NO_ROTATION_QUAT, NO_ROTATION_QUAT);
/*  13 */   public static final float[] NO_ROTATION_FLOAT = new float[] { 0.0F, 0.0F, 0.0F };
/*     */   
/*  15 */   public static final HashMap<Float, Quaternion> horizontalQuats = new HashMap<>();
/*     */ 
/*     */   
/*     */   public static Quaternion getHorizontalQuaternion(EnumFacing in) {
/*  19 */     float horiAngle = in.func_185119_l() - 0.0125F;
/*  20 */     Quaternion quat = horizontalQuats.get(Float.valueOf(horiAngle));
/*  21 */     if (quat == null) {
/*     */       
/*  23 */       quat = createQuaternionFromZXYEuler(0.0F, horiAngle, 0.0F);
/*  24 */       horizontalQuats.put(Float.valueOf(horiAngle), quat);
/*     */     } 
/*  26 */     return quat;
/*     */   }
/*     */   
/*  29 */   public static final HashMap<Float, Quaternion> verticalQuats = new HashMap<>();
/*     */   public Quaternion qHI;
/*     */   
/*     */   public static Quaternion getVerticalQuaternion(EnumFacing in) {
/*  33 */     float vertAngle = in.func_96559_d() * 90.0F * 0.99F;
/*  34 */     Quaternion quat = verticalQuats.get(Float.valueOf(vertAngle));
/*  35 */     if (quat == null) {
/*     */       
/*  37 */       quat = createQuaternionFromZXYEuler(vertAngle, 0.0F, 0.0F);
/*  38 */       verticalQuats.put(Float.valueOf(vertAngle), quat);
/*     */     } 
/*  40 */     return quat;
/*     */   }
/*     */ 
/*     */   
/*     */   public Quaternion conjQHI;
/*     */   
/*     */   public Quaternion qHO;
/*     */   
/*     */   public Quaternion conjQHO;
/*     */   
/*     */   public Quaternion qVI;
/*     */   public Quaternion conjQVI;
/*     */   public Quaternion qVO;
/*     */   public Quaternion conjQVO;
/*     */   public boolean noRotation;
/*     */   
/*     */   public QuaternionFormula(Quaternion inH, Quaternion outH) {
/*  57 */     this.qHI = inH;
/*  58 */     this.conjQHI = this.qHI.conjugate();
/*  59 */     this.qHO = outH;
/*  60 */     this.conjQHO = this.qHO.conjugate();
/*  61 */     this.qVI = this.qVO = NO_ROTATION_QUAT;
/*  62 */     this.conjQVI = this.conjQVO = NO_ROTATION_QUAT.conjugate();
/*     */     
/*  64 */     this.noRotation = quaternionsIdentical(this.qHI, this.qHO);
/*     */   }
/*     */ 
/*     */   
/*     */   public QuaternionFormula(Quaternion inH, Quaternion outH, Quaternion inV, Quaternion outV) {
/*  69 */     this(inH, outH);
/*  70 */     this.qVI = inV;
/*  71 */     this.conjQVI = this.qVI.conjugate();
/*  72 */     this.qVO = outV;
/*  73 */     this.conjQVO = this.qVO.conjugate();
/*     */     
/*  75 */     this.noRotation = (quaternionsIdentical(this.qVI, this.qVO) && this.noRotation);
/*     */   }
/*     */ 
/*     */   
/*     */   public static QuaternionFormula createFromFaces(EnumFacing in, EnumFacing inUp, EnumFacing out, EnumFacing outUp) {
/*  80 */     if (in.func_176740_k().func_176720_b() || out.func_176740_k().func_176720_b())
/*     */     {
/*  82 */       return new QuaternionFormula(getHorizontalQuaternion(in.func_176740_k().func_176720_b() ? inUp : in), getHorizontalQuaternion(out.func_176740_k().func_176720_b() ? outUp : out), getVerticalQuaternion(in), getVerticalQuaternion(out));
/*     */     }
/*  84 */     return new QuaternionFormula(getHorizontalQuaternion(in), getHorizontalQuaternion(out));
/*     */   }
/*     */ 
/*     */   
/*     */   public static QuaternionFormula createFromPlanes(EnumFacing in, EnumFacing inUp, EnumFacing out, EnumFacing outUp) {
/*  89 */     return createFromFaces(in.func_176734_d(), (in == EnumFacing.UP) ? inUp : inUp.func_176734_d(), out, (out == EnumFacing.DOWN) ? outUp : outUp.func_176734_d());
/*     */   }
/*     */ 
/*     */   
/*     */   public float[] applyPositionalRotation(float[] ori) {
/*  94 */     if (this.noRotation)
/*     */     {
/*  96 */       return ori;
/*     */     }
/*  98 */     float[] applied = new float[3];
/*     */     
/* 100 */     Quaternion qPos = new Quaternion(ori[0], ori[1], ori[2], 0.0F);
/* 101 */     qPos = this.qHI.mul(qPos).mul(this.conjQHI);
/* 102 */     qPos = this.qVI.mul(qPos).mul(this.conjQVI);
/* 103 */     qPos = this.conjQVO.mul(qPos).mul(this.qVO);
/* 104 */     qPos = this.conjQHO.mul(qPos).mul(this.qHO);
/* 105 */     applied[0] = qPos.x;
/* 106 */     applied[1] = qPos.y;
/* 107 */     applied[2] = qPos.z;
/*     */     
/* 109 */     return applied;
/*     */   }
/*     */ 
/*     */   
/*     */   public float[] applyRotationalRotation(float[] ori) {
/* 114 */     if (this.noRotation)
/*     */     {
/* 116 */       return NO_ROTATION_FLOAT;
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 123 */     Quaternion qRot = createQuaternionFromZXYEuler(ori[1], ori[0], ori[2]);
/* 124 */     qRot = qRot.mul(this.conjQHI);
/*     */     
/* 126 */     if (!quaternionsIdentical(this.qVI, NO_ROTATION_QUAT))
/*     */     {
/* 128 */       qRot = qRot.mul(this.qVI);
/*     */     }
/* 130 */     if (!quaternionsIdentical(this.qVO, NO_ROTATION_QUAT))
/*     */     {
/* 132 */       qRot = qRot.mul(this.conjQVO);
/*     */     }
/* 134 */     qRot = qRot.mul(this.qHO);
/*     */     
/* 136 */     float[] angles = createZXYEulerFromQuaternion(qRot);
/* 137 */     return new float[] { angles[1] - ori[0], angles[0] - ori[1], angles[2] - ori[2] };
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static Quaternion createQuaternionFromZXYEuler(float x, float y, float z) {
/* 145 */     double radX = Math.toRadians(x);
/* 146 */     double radY = Math.toRadians(y);
/* 147 */     double radZ = Math.toRadians(z);
/*     */     
/* 149 */     float cx = (float)Math.cos(radX);
/* 150 */     float sx = (float)Math.sin(radX);
/* 151 */     float cy = (float)Math.cos(radY);
/* 152 */     float sy = (float)Math.sin(radY);
/* 153 */     float cz = (float)Math.cos(radZ);
/* 154 */     float sz = (float)Math.sin(radZ);
/*     */     
/* 156 */     return (new Quaternion()).setFromMatrix(new Matrix3f(new float[] { cy * cz - sx * sy * sz, -cx * sz, cz * sy + cy * sx * sz, cz * sx * sy + cy * sz, cx * cz, -cy * cz * sx + sy * sz, -cx * sy, sx, cx * cy }));
/*     */   }
/*     */   
/*     */   public static float[] createZXYEulerFromQuaternion(Quaternion q) {
/*     */     double thetaX, thetaY, thetaZ;
/* 161 */     float xx = q.x * q.x;
/* 162 */     float xy = q.x * q.y;
/* 163 */     float xz = q.x * q.z;
/* 164 */     float xw = q.x * q.w;
/* 165 */     float yy = q.y * q.y;
/* 166 */     float yz = q.y * q.z;
/* 167 */     float yw = q.y * q.w;
/* 168 */     float zz = q.z * q.z;
/* 169 */     float zw = q.z * q.w;
/*     */     
/* 171 */     Matrix3f matrix = new Matrix3f(new float[] { 1.0F - 2.0F * (yy + zz), 2.0F * (xy - zw), 2.0F * (xz + yw), 2.0F * (xy + zw), 1.0F - 2.0F * (xx + zz), 2.0F * (yz - xw), 2.0F * (xz - yw), 2.0F * (yz + xw), 1.0F - 2.0F * (xx + yy) });
/*     */ 
/*     */     
/* 174 */     if (matrix.m21 < 1.0F) {
/*     */       
/* 176 */       if (matrix.m21 > -1.0F)
/*     */       {
/* 178 */         thetaX = Math.asin(matrix.m21);
/* 179 */         thetaZ = Math.atan2(-matrix.m01, matrix.m11);
/* 180 */         thetaY = Math.atan2(-matrix.m20, matrix.m22);
/*     */       }
/*     */       else
/*     */       {
/* 184 */         thetaX = -1.5707963267948966D;
/* 185 */         thetaZ = -Math.atan2(matrix.m02, matrix.m00);
/* 186 */         thetaY = 0.0D;
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 191 */       thetaX = 1.5707963267948966D;
/* 192 */       thetaZ = Math.atan2(matrix.m02, matrix.m00);
/* 193 */       thetaY = 0.0D;
/*     */     } 
/*     */     
/* 196 */     float[] angles = new float[3];
/*     */     
/* 198 */     angles[0] = (float)Math.toDegrees(thetaX);
/* 199 */     angles[1] = (float)Math.toDegrees(thetaY);
/* 200 */     angles[2] = (float)Math.toDegrees(thetaZ);
/*     */ 
/*     */     
/* 203 */     return angles;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean quaternionsIdentical(Quaternion a, Quaternion b) {
/* 208 */     return (a.x == b.x && a.y == b.y && a.z == b.z && a.w == b.w);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/portal/QuaternionFormula.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */