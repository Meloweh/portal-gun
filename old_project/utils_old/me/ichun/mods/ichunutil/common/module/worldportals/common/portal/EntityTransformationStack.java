/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.common.portal;
/*     */ 
/*     */ import java.util.ArrayDeque;
/*     */ import java.util.Deque;
/*     */ import net.minecraft.client.entity.EntityPlayerSP;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ public class EntityTransformationStack
/*     */ {
/*  14 */   private final Deque<EntityTransformation> stack = new ArrayDeque<>();
/*     */   
/*     */   private final Entity entity;
/*     */   
/*     */   public EntityTransformationStack(Entity ent) {
/*  19 */     this.entity = ent;
/*     */   }
/*     */ 
/*     */   
/*     */   public void push() {
/*  24 */     this.stack.push(new EntityTransformationSeparator());
/*     */   }
/*     */ 
/*     */   
/*     */   public void pop() {
/*     */     EntityTransformation last;
/*  30 */     while ((last = this.stack.poll()) != null && !(last instanceof EntityTransformationSeparator))
/*     */     {
/*  32 */       last.revert();
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void translate(double x, double y, double z) {
/*  39 */     EntityTransformation transformation = new EntityTransformation(x, y, z, 0.0F, 0.0F, 0.0F);
/*  40 */     this.stack.push(transformation);
/*  41 */     transformation.apply();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void rotate(float yaw, float pitch, float roll) {
/*  47 */     EntityTransformation transformation = new EntityTransformation(0.0D, 0.0D, 0.0D, yaw, pitch, roll);
/*  48 */     this.stack.push(transformation);
/*  49 */     transformation.apply();
/*     */   }
/*     */ 
/*     */   
/*     */   private class EntityTransformation
/*     */   {
/*     */     private double x;
/*     */     private double y;
/*     */     private double z;
/*     */     
/*     */     public EntityTransformation(double x, double y, double z, float yaw, float pitch, float roll) {
/*  60 */       this.x = x;
/*  61 */       this.y = y;
/*  62 */       this.z = z;
/*  63 */       this.yaw = yaw;
/*  64 */       this.pitch = pitch;
/*  65 */       this.roll = roll;
/*     */     }
/*     */     
/*     */     private float yaw;
/*     */     private float pitch;
/*     */     private float roll;
/*     */     
/*     */     public EntityTransformation() {}
/*     */     
/*     */     public void apply() {
/*  75 */       if (EntityTransformationStack.this.entity.field_70170_p.field_72995_K) {
/*     */         
/*  77 */         applyClient();
/*     */       }
/*     */       else {
/*     */         
/*  81 */         applyMain();
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     @SideOnly(Side.CLIENT)
/*     */     private void applyClient() {
/*  90 */       float prevYaw = 0.0F;
/*  91 */       float yaw = 0.0F;
/*  92 */       float prevPitch = 0.0F;
/*  93 */       float pitch = 0.0F;
/*     */       
/*  95 */       if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {
/*     */         
/*  97 */         EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
/*  98 */         prevYaw = player.field_70126_B - player.field_71163_h;
/*  99 */         yaw = player.field_70177_z - player.field_71154_f;
/* 100 */         prevPitch = player.field_70127_C - player.field_71164_i;
/* 101 */         pitch = player.field_70125_A - player.field_71155_g;
/*     */       } 
/*     */       
/* 104 */       applyMain();
/*     */       
/* 106 */       if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {
/*     */         
/* 108 */         EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
/* 109 */         player.field_71163_h = player.field_70126_B;
/* 110 */         player.field_71154_f = player.field_70177_z;
/* 111 */         player.field_71164_i = player.field_70127_C;
/* 112 */         player.field_71155_g = player.field_70125_A;
/* 113 */         player.field_71163_h -= prevYaw;
/* 114 */         player.field_71154_f -= yaw;
/* 115 */         player.field_71164_i -= prevPitch;
/* 116 */         player.field_71155_g -= pitch;
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/*     */     private void applyMain() {
/* 122 */       EntityTransformationStack.this.entity.field_70165_t += this.x;
/* 123 */       EntityTransformationStack.this.entity.field_70163_u += this.y;
/* 124 */       EntityTransformationStack.this.entity.field_70161_v += this.z;
/* 125 */       EntityTransformationStack.this.entity.field_70169_q += this.x;
/* 126 */       EntityTransformationStack.this.entity.field_70167_r += this.y;
/* 127 */       EntityTransformationStack.this.entity.field_70166_s += this.z;
/* 128 */       EntityTransformationStack.this.entity.field_70142_S += this.x;
/* 129 */       EntityTransformationStack.this.entity.field_70137_T += this.y;
/* 130 */       EntityTransformationStack.this.entity.field_70136_U += this.z;
/*     */       
/* 132 */       EntityTransformationStack.this.entity.field_70125_A += this.pitch;
/* 133 */       EntityTransformationStack.this.entity.field_70177_z += this.yaw;
/* 134 */       EntityTransformationStack.this.entity.field_70127_C += this.pitch;
/* 135 */       EntityTransformationStack.this.entity.field_70126_B += this.yaw;
/* 136 */       if (EntityTransformationStack.this.entity instanceof EntityLivingBase) {
/*     */         
/* 138 */         EntityLivingBase living = (EntityLivingBase)EntityTransformationStack.this.entity;
/* 139 */         living.field_70759_as += this.yaw;
/* 140 */         living.field_70758_at += this.yaw;
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/*     */     public void revert() {
/* 146 */       if (EntityTransformationStack.this.entity.field_70170_p.field_72995_K) {
/*     */         
/* 148 */         revertClient();
/*     */       }
/*     */       else {
/*     */         
/* 152 */         revertMain();
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     @SideOnly(Side.CLIENT)
/*     */     private void revertClient() {
/* 160 */       float prevYaw = 0.0F;
/* 161 */       float yaw = 0.0F;
/* 162 */       float prevPitch = 0.0F;
/* 163 */       float pitch = 0.0F;
/*     */       
/* 165 */       if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {
/*     */         
/* 167 */         EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
/* 168 */         prevYaw = player.field_70126_B - player.field_71163_h;
/* 169 */         yaw = player.field_70177_z - player.field_71154_f;
/* 170 */         prevPitch = player.field_70127_C - player.field_71164_i;
/* 171 */         pitch = player.field_70125_A - player.field_71155_g;
/*     */       } 
/*     */       
/* 174 */       revertMain();
/*     */       
/* 176 */       if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {
/*     */         
/* 178 */         EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
/* 179 */         player.field_71163_h = player.field_70126_B;
/* 180 */         player.field_71154_f = player.field_70177_z;
/* 181 */         player.field_71164_i = player.field_70127_C;
/* 182 */         player.field_71155_g = player.field_70125_A;
/* 183 */         player.field_71163_h -= prevYaw;
/* 184 */         player.field_71154_f -= yaw;
/* 185 */         player.field_71164_i -= prevPitch;
/* 186 */         player.field_71155_g -= pitch;
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/*     */     private void revertMain() {
/* 192 */       EntityTransformationStack.this.entity.field_70165_t -= this.x;
/* 193 */       EntityTransformationStack.this.entity.field_70163_u -= this.y;
/* 194 */       EntityTransformationStack.this.entity.field_70161_v -= this.z;
/* 195 */       EntityTransformationStack.this.entity.field_70169_q -= this.x;
/* 196 */       EntityTransformationStack.this.entity.field_70167_r -= this.y;
/* 197 */       EntityTransformationStack.this.entity.field_70166_s -= this.z;
/* 198 */       EntityTransformationStack.this.entity.field_70142_S -= this.x;
/* 199 */       EntityTransformationStack.this.entity.field_70137_T -= this.y;
/* 200 */       EntityTransformationStack.this.entity.field_70136_U -= this.z;
/*     */       
/* 202 */       EntityTransformationStack.this.entity.field_70125_A -= this.pitch;
/* 203 */       EntityTransformationStack.this.entity.field_70177_z -= this.yaw;
/* 204 */       EntityTransformationStack.this.entity.field_70127_C -= this.pitch;
/* 205 */       EntityTransformationStack.this.entity.field_70126_B -= this.yaw;
/* 206 */       if (EntityTransformationStack.this.entity instanceof EntityLivingBase) {
/*     */         
/* 208 */         EntityLivingBase living = (EntityLivingBase)EntityTransformationStack.this.entity;
/* 209 */         living.field_70759_as -= this.yaw;
/* 210 */         living.field_70758_at -= this.yaw;
/*     */       } 
/*     */     }
/*     */   }
/*     */   
/*     */   private class EntityTransformationSeparator extends EntityTransformation {
/*     */     private EntityTransformationSeparator() {}
/*     */   }
/*     */   
/*     */   public EntityTransformationStack moveEntity(double destX, double destY, double destZ, float[] pos, float[] rot, float partialTicks) {
/* 220 */     push();
/*     */     
/* 222 */     double ePosX = this.entity.field_70142_S + (this.entity.field_70165_t - this.entity.field_70142_S) * partialTicks;
/* 223 */     double ePosY = this.entity.field_70137_T + (this.entity.field_70163_u - this.entity.field_70137_T) * partialTicks + this.entity.func_70047_e();
/* 224 */     double ePosZ = this.entity.field_70136_U + (this.entity.field_70161_v - this.entity.field_70136_U) * partialTicks;
/*     */     
/* 226 */     translate(destX - ePosX + pos[0], destY - ePosY + pos[1], destZ - ePosZ + pos[2]);
/* 227 */     rotate(rot[0], rot[1], rot[2]);
/*     */     
/* 229 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public void reset() {
/* 234 */     pop();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/portal/EntityTransformationStack.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */