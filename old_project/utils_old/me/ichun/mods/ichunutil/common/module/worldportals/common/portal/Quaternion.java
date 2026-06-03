/*    */ package me.ichun.mods.ichunutil.common.module.worldportals.common.portal;
/*    */ 
/*    */ import javax.vecmath.Matrix3f;
/*    */ 
/*    */ public class Quaternion {
/*    */   public float x;
/*    */   public float y;
/*    */   public float z;
/*    */   public float w;
/*    */   
/*    */   public Quaternion() {}
/*    */   
/*    */   public Quaternion(float x, float y, float z, float w) {
/* 14 */     this.x = x;
/* 15 */     this.y = y;
/* 16 */     this.z = z;
/* 17 */     this.w = w;
/*    */   }
/*    */ 
/*    */   
/*    */   public Quaternion set(float x, float y, float z, float w) {
/* 22 */     this.x = x;
/* 23 */     this.y = y;
/* 24 */     this.z = z;
/* 25 */     this.w = w;
/* 26 */     return this;
/*    */   }
/*    */ 
/*    */   
/*    */   public Quaternion conjugate() {
/* 31 */     Quaternion q = new Quaternion();
/* 32 */     q.x = -this.x;
/* 33 */     q.y = -this.y;
/* 34 */     q.z = -this.z;
/* 35 */     q.w = this.w;
/* 36 */     return q;
/*    */   }
/*    */ 
/*    */   
/*    */   public Quaternion mul(Quaternion right) {
/* 41 */     Quaternion q = new Quaternion();
/* 42 */     q.set(this.x * right.w + this.w * right.x + this.y * right.z - this.z * right.y, this.y * right.w + this.w * right.y + this.z * right.x - this.x * right.z, this.z * right.w + this.w * right.z + this.x * right.y - this.y * right.x, this.w * right.w - this.x * right.x - this.y * right.y - this.z * right.z);
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 47 */     return q;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public Quaternion setFromMatrix(Matrix3f m) {
/* 53 */     float tr = m.m00 + m.m11 + m.m22;
/* 54 */     if (tr >= 0.0D) {
/* 55 */       float mag = (float)Math.sqrt(tr + 1.0D);
/* 56 */       this.w = mag * 0.5F;
/* 57 */       mag = 0.5F / mag;
/* 58 */       this.x = (m.m21 - m.m12) * mag;
/* 59 */       this.y = (m.m02 - m.m20) * mag;
/* 60 */       this.z = (m.m10 - m.m01) * mag;
/*    */     } else {
/* 62 */       float max = Math.max(Math.max(m.m00, m.m11), m.m22);
/* 63 */       if (max == m.m00) {
/* 64 */         float mag = (float)Math.sqrt((m.m00 - m.m11 + m.m22) + 1.0D);
/* 65 */         this.x = mag * 0.5F;
/* 66 */         mag = 0.5F / mag;
/* 67 */         this.y = (m.m01 + m.m10) * mag;
/* 68 */         this.z = (m.m20 + m.m02) * mag;
/* 69 */         this.w = (m.m21 - m.m12) * mag;
/* 70 */       } else if (max == m.m11) {
/* 71 */         float mag = (float)Math.sqrt((m.m11 - m.m22 + m.m00) + 1.0D);
/* 72 */         this.y = mag * 0.5F;
/* 73 */         mag = 0.5F / mag;
/* 74 */         this.z = (m.m12 + m.m21) * mag;
/* 75 */         this.x = (m.m01 + m.m10) * mag;
/* 76 */         this.w = (m.m02 - m.m20) * mag;
/*    */       } else {
/* 78 */         float mag = (float)Math.sqrt((m.m22 - m.m00 + m.m11) + 1.0D);
/* 79 */         this.z = mag * 0.5F;
/* 80 */         mag = 0.5F / mag;
/* 81 */         this.x = (m.m20 + m.m02) * mag;
/* 82 */         this.y = (m.m12 + m.m21) * mag;
/* 83 */         this.w = (m.m10 - m.m01) * mag;
/*    */       } 
/*    */     } 
/* 86 */     return this;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/portal/Quaternion.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */