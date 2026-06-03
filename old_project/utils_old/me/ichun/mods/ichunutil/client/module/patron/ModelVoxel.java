/*     */ package me.ichun.mods.ichunutil.client.module.patron;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.Random;
/*     */ import me.ichun.mods.ichunutil.client.entity.EntityLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.common.core.tracker.EntityTrackerRegistry;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ 
/*     */ 
/*     */ public class ModelVoxel
/*     */   extends ModelBase
/*     */ {
/*  16 */   public Random rand = new Random();
/*     */   
/*     */   public ModelRenderer[] modelHead;
/*     */   
/*     */   public ModelRenderer[] modelBody;
/*     */   public ModelRenderer[] modelLimb;
/*     */   public ModelRenderer[] modelLimbMirrored;
/*     */   
/*     */   public ModelVoxel() {
/*  25 */     this.modelHead = new ModelRenderer[512];
/*  26 */     this.modelBody = new ModelRenderer[384];
/*  27 */     this.modelLimb = new ModelRenderer[192];
/*  28 */     this.modelLimbMirrored = new ModelRenderer[192];
/*     */     
/*  30 */     int sizeX = 8;
/*  31 */     int sizeY = 8;
/*  32 */     int sizeZ = 8;
/*     */     
/*  34 */     this.field_78090_t = 48;
/*  35 */     this.field_78089_u = 24;
/*     */     int i;
/*  37 */     for (i = 0; i < sizeX; i++) {
/*     */       
/*  39 */       for (int j = 0; j < sizeY; j++) {
/*     */         
/*  41 */         for (int k = 0; k < sizeZ; k++) {
/*     */           
/*  43 */           if (i == 0 || i == sizeX - 1 || j == 0 || j == sizeY - 1 || k == 0 || k == sizeZ - 1) {
/*     */             
/*  45 */             int x = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeX + sizeZ + i) : ((k == 0) ? (sizeX + sizeZ + sizeX + sizeZ + i - 3) : ((k == sizeZ - 1) ? (sizeX + sizeZ + i - 1) : ((k > 0 && i < sizeX / 2) ? (sizeX + sizeZ + sizeX + sizeZ - 3 - k) : (sizeX - 1 + k))));
/*  46 */             int y = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeZ - k) : (sizeZ + sizeY - j - 2);
/*     */             
/*  48 */             ModelRenderer pixel = new ModelRenderer(this, x, sizeZ + sizeY - j - 2);
/*  49 */             this.modelHead[i + j * sizeX + k * sizeY * sizeX] = pixel;
/*  50 */             pixel.func_78789_a(-0.5F, -0.5F, -0.5F, 1, 1, 1);
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/*  56 */     sizeX = 8;
/*  57 */     sizeY = 12;
/*  58 */     sizeZ = 4;
/*     */     
/*  60 */     for (i = 0; i < sizeX; i++) {
/*     */       
/*  62 */       for (int j = 0; j < sizeY; j++) {
/*     */         
/*  64 */         for (int k = 0; k < sizeZ; k++) {
/*     */           
/*  66 */           if (i == 0 || i == sizeX - 1 || j == 0 || j == sizeY - 1 || k == 0 || k == sizeZ - 1) {
/*     */             
/*  68 */             int x = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeX + sizeZ + i) : ((k == 0) ? (sizeX + sizeZ + sizeX + sizeZ + i - 3) : ((k == sizeZ - 1) ? (sizeX + sizeZ + i - 1) : ((k > 0 && i < sizeX / 2) ? (sizeX + sizeZ + sizeX + sizeZ - 3 - k) : (sizeX - 1 + k))));
/*  69 */             int y = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeZ - k) : (sizeZ + sizeY - j - 2);
/*     */             
/*  71 */             ModelRenderer pixel = new ModelRenderer(this, x, sizeZ + sizeY - j - 2);
/*  72 */             this.modelBody[i + j * sizeX + k * sizeY * sizeX] = pixel;
/*  73 */             pixel.func_78789_a(-0.5F, -0.5F, -0.5F, 1, 1, 1);
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/*  79 */     sizeX = 4;
/*  80 */     sizeY = 12;
/*  81 */     sizeZ = 4;
/*     */     
/*  83 */     for (i = 0; i < sizeX; i++) {
/*     */       
/*  85 */       for (int j = 0; j < sizeY; j++) {
/*     */         
/*  87 */         for (int k = 0; k < sizeZ; k++) {
/*     */           
/*  89 */           if (i == 0 || i == sizeX - 1 || j == 0 || j == sizeY - 1 || k == 0 || k == sizeZ - 1) {
/*     */             
/*  91 */             int x = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeX + sizeZ + i) : ((k == 0) ? (sizeX + sizeZ + sizeX + sizeZ + i - 3) : ((k == sizeZ - 1) ? (sizeX + sizeZ + i - 1) : ((k > 0 && i < sizeX / 2) ? (sizeX + sizeZ + sizeX + sizeZ - 3 - k) : (sizeX - 1 + k))));
/*  92 */             int y = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeZ - k) : (sizeZ + sizeY - j - 2);
/*     */             
/*  94 */             ModelRenderer pixel = new ModelRenderer(this, x, sizeZ + sizeY - j - 2);
/*  95 */             this.modelLimb[i + j * sizeX + k * sizeY * sizeX] = pixel;
/*  96 */             pixel.func_78789_a(-0.5F, -0.5F, -0.5F, 1, 1, 1);
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 102 */     for (i = 0; i < sizeX; i++) {
/*     */       
/* 104 */       for (int j = 0; j < sizeY; j++) {
/*     */         
/* 106 */         for (int k = 0; k < sizeZ; k++) {
/*     */           
/* 108 */           if (i == 0 || i == sizeX - 1 || j == 0 || j == sizeY - 1 || k == 0 || k == sizeZ - 1) {
/*     */             
/* 110 */             int x = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeX + sizeZ + i) : ((k == 0) ? (sizeX + sizeZ + sizeX + sizeZ + i - 3) : ((k == sizeZ - 1) ? (sizeX + sizeZ + i - 1) : ((k > 0 && i < sizeX / 2) ? (sizeX + sizeZ + sizeX + sizeZ - 3 - k) : (sizeX - 1 + k))));
/* 111 */             int y = (j == sizeY - 1 && i != 0 && i != sizeX - 1 && k != 0 && k != sizeZ - 1) ? (sizeZ - k) : (sizeZ + sizeY - j - 2);
/*     */             
/* 113 */             ModelRenderer pixel = new ModelRenderer(this, x, sizeZ + sizeY - j - 2);
/* 114 */             pixel.field_78809_i = true;
/* 115 */             this.modelLimbMirrored[i + j * sizeX + k * sizeY * sizeX] = pixel;
/* 116 */             pixel.func_78789_a(-0.5F, -0.5F, -0.5F, 1, 1, 1);
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderPlayer(EntityLatchedRenderer trail, long time, int seedBase, ArrayList<EntityTrackerRegistry.EntityInfo> loc, double pX, double pY, double pZ, float f5, float renderTick, int[] skins) {
/* 125 */     GlStateManager.func_179094_E();
/*     */     
/* 127 */     GlStateManager.func_179092_a(516, 0.003921569F);
/*     */     
/* 129 */     GlStateManager.func_179147_l();
/* 130 */     GlStateManager.func_179112_b(770, 771);
/*     */     
/* 132 */     GlStateManager.func_179129_p();
/* 133 */     GlStateManager.func_179126_j();
/* 134 */     GlStateManager.func_179132_a(true);
/*     */ 
/*     */     
/* 137 */     for (int j = 0; j < Math.min(loc.size(), 100); j++) {
/*     */       
/* 139 */       EntityTrackerRegistry.EntityInfo info = loc.get(j);
/*     */       
/* 141 */       if (info.lastTick % 2L != 0L) {
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 146 */         boolean canRender = false;
/*     */         
/* 148 */         PatronTracker info1 = (PatronTracker)info.getTracker(PatronTracker.class);
/* 149 */         if (info1 != null)
/*     */         {
/* 151 */           canRender = info1.canRender;
/*     */         }
/*     */         
/* 154 */         if (canRender) {
/*     */ 
/*     */ 
/*     */ 
/*     */           
/* 159 */           int prog = j;
/* 160 */           float prog2 = MathHelper.func_76131_a((prog + renderTick) / 100.0F, 0.0F, 1.0F);
/*     */           
/* 162 */           GlStateManager.func_179094_E();
/* 163 */           double tX = trail.field_70169_q + (trail.field_70165_t - trail.field_70169_q) * renderTick;
/* 164 */           double tY = trail.field_70167_r + (trail.field_70163_u - trail.field_70167_r) * renderTick;
/* 165 */           double tZ = trail.field_70166_s + (trail.field_70161_v - trail.field_70166_s) * renderTick;
/* 166 */           GlStateManager.func_179137_b(info.posX - tX + pX, info.posY - tY + pY, info.posZ - tZ + pZ);
/*     */           
/* 168 */           GlStateManager.func_179152_a(-1.0F, -1.0F, 1.0F);
/*     */           
/* 170 */           float scale = 0.9375F;
/* 171 */           GlStateManager.func_179152_a(scale, scale, scale);
/* 172 */           GlStateManager.func_179109_b(0.0F, -0.6825F, 0.0F);
/*     */           
/* 174 */           GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/*     */           
/* 176 */           this.rand.setSeed(info.lastTick + seedBase);
/*     */           
/* 178 */           int i = this.rand.nextInt(6);
/*     */           
/* 180 */           if (skins == null) {
/*     */             
/* 182 */             GlStateManager.func_179090_x();
/* 183 */             GlStateManager.func_179131_c(0.7F, 0.7F, 0.7F, 0.8F);
/*     */           }
/*     */           else {
/*     */             
/* 187 */             GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 0.9F - 0.9F * MathHelper.func_76131_a((prog + renderTick) / 100.0F, 0.0F, 1.0F));
/*     */           } 
/*     */           
/* 190 */           if (skins != null)
/*     */           {
/* 192 */             if (i < 2) {
/*     */               
/* 194 */               GlStateManager.func_179144_i(skins[0]);
/*     */             }
/* 196 */             else if (i < 4) {
/*     */               
/* 198 */               GlStateManager.func_179144_i(skins[1]);
/*     */             }
/*     */             else {
/*     */               
/* 202 */               GlStateManager.func_179144_i(skins[i - 2]);
/*     */             } 
/*     */           }
/* 205 */           renderLimb(prog, i, info.sneaking, info.renderYawOffset, info.rotationYawHead, info.rotationPitch, info.limbSwing, info.limbSwingAmount, info1.yawChange * prog * (1.0F - 0.4F * prog2), info1.pitchChange * prog * (1.0F - 0.4F * prog2), f5, renderTick);
/* 206 */           GlStateManager.func_179121_F();
/*     */         } 
/*     */       } 
/* 209 */     }  GlStateManager.func_179084_k();
/*     */     
/* 211 */     if (skins == null)
/*     */     {
/* 213 */       GlStateManager.func_179098_w();
/*     */     }
/*     */     
/* 216 */     GlStateManager.func_179092_a(516, 0.1F);
/*     */     
/* 218 */     GlStateManager.func_179121_F();
/*     */   }
/*     */   
/*     */   public void renderLimb(int progInt, int limb, boolean sneaking, float renderYaw, float rotationYaw, float rotationPitch, float limbSwing, float limbSwingAmount, float yaw, float pitch, float f5, float renderTick) {
/*     */     ModelRenderer[] list;
/* 223 */     GlStateManager.func_179094_E();
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 231 */     float prog = MathHelper.func_76131_a((progInt + renderTick) / 100.0F, 0.0F, 1.0F);
/*     */     
/* 233 */     float shatterProg = 1.0F + 0.7F * prog;
/* 234 */     float properShatterProg = 1.0F - MathHelper.func_76131_a((float)Math.pow((1.0F - MathHelper.func_76131_a((prog - 0.025F) / 0.2F, 0.0F, 1.0F)), 2.0D), 0.0F, 1.0F);
/*     */     
/* 236 */     rotationPitch *= shatterProg;
/*     */     
/* 238 */     if (limb != 5) {
/*     */       
/* 240 */       GlStateManager.func_179114_b(renderYaw, 0.0F, 1.0F, 0.0F);
/*     */     }
/*     */     else {
/*     */       
/* 244 */       GlStateManager.func_179114_b(rotationYaw, 0.0F, 1.0F, 0.0F);
/*     */     } 
/*     */ 
/*     */     
/* 248 */     float f8 = limbSwing - limbSwingAmount;
/*     */     
/* 250 */     int sizeX = 4;
/* 251 */     int sizeY = 12;
/* 252 */     int sizeZ = 4;
/*     */     
/* 254 */     float offsetX = 0.0F;
/* 255 */     float offsetY = 0.0F;
/* 256 */     float offsetZ = 0.0F;
/*     */     
/* 258 */     float spread = 0.65F;
/*     */     
/* 260 */     if (limb == 4) {
/*     */       
/* 262 */       sizeX = 8;
/*     */     }
/* 264 */     else if (limb == 5) {
/*     */       
/* 266 */       sizeX = 8;
/* 267 */       sizeY = 8;
/* 268 */       sizeZ = 8;
/*     */     } 
/*     */     
/* 271 */     int i = 0, j = 0, k = 0;
/* 272 */     while (i != -(sizeX / 2) && i != sizeX / 2 - 1 && j != -sizeY && j != -1 && k != -(sizeZ / 2) && k != sizeZ / 2 - 1) {
/*     */       
/* 274 */       i = this.rand.nextInt(sizeX) - sizeX / 2;
/* 275 */       j = this.rand.nextInt(sizeY) - sizeY;
/* 276 */       k = this.rand.nextInt(sizeZ) - sizeZ / 2;
/*     */     } 
/* 278 */     GlStateManager.func_179094_E();
/*     */ 
/*     */     
/* 281 */     if (limb < 4) {
/*     */       
/* 283 */       list = (limb % 2 == 0) ? this.modelLimbMirrored : this.modelLimb;
/*     */     }
/* 285 */     else if (limb == 4) {
/*     */       
/* 287 */       list = this.modelBody;
/*     */     }
/*     */     else {
/*     */       
/* 291 */       list = this.modelHead;
/*     */     } 
/*     */     
/* 294 */     ModelRenderer pixel = list[sizeX / 2 + i + (sizeY + j) * sizeX + (sizeZ / 2 + k) * sizeX * sizeY];
/*     */ 
/*     */     
/* 297 */     pixel.field_78800_c = 0.0F;
/* 298 */     pixel.field_78797_d = 0.0F;
/* 299 */     pixel.field_78798_e = 0.0F;
/*     */     
/* 301 */     if (limb == 0) {
/*     */       
/* 303 */       GlStateManager.func_179109_b(0.125F + (this.rand.nextFloat() - 0.5F) * spread * properShatterProg, 0.0F, 0.0F);
/*     */     }
/* 305 */     else if (limb == 1) {
/*     */       
/* 307 */       GlStateManager.func_179109_b(-0.125F + (this.rand.nextFloat() - 0.5F) * spread * properShatterProg, 0.0F, 0.0F);
/*     */     }
/* 309 */     else if (limb == 2) {
/*     */       
/* 311 */       GlStateManager.func_179109_b(0.25F + (this.rand.nextFloat() - 0.5F) * spread * properShatterProg, -0.625F * shatterProg, 0.0F);
/* 312 */       pixel.field_78800_c = 2.0F;
/* 313 */       pixel.field_78797_d = -2.0F * shatterProg;
/*     */     }
/* 315 */     else if (limb == 3) {
/*     */       
/* 317 */       GlStateManager.func_179109_b(-0.25F + (this.rand.nextFloat() - 0.5F) * spread * properShatterProg, -0.625F * shatterProg, 0.0F);
/* 318 */       pixel.field_78800_c = -2.0F;
/* 319 */       pixel.field_78797_d = -2.0F * shatterProg;
/*     */     }
/* 321 */     else if (limb == 4) {
/*     */       
/* 323 */       GlStateManager.func_179109_b(0.0F, -0.75F * shatterProg, 0.0F);
/*     */     }
/* 325 */     else if (limb == 5) {
/*     */       
/* 327 */       GlStateManager.func_179109_b(0.0F, sneaking ? -0.5625F : (-0.75F * shatterProg), 0.0F);
/*     */       
/* 329 */       GlStateManager.func_179114_b(rotationPitch, 1.0F, 0.0F, 0.0F);
/* 330 */       pixel.field_78797_d = -8.0F * shatterProg;
/*     */     } 
/*     */     
/* 333 */     if (limb < 4) {
/*     */       
/* 335 */       if (limb == 0 || limb == 3)
/*     */       {
/* 337 */         GlStateManager.func_179114_b((float)Math.toDegrees(Math.cos((f8 * 0.6662F + 3.1415927F)) * 1.399999976158142D * limbSwingAmount) * shatterProg, 1.0F, 0.0F, 0.0F);
/*     */       }
/* 339 */       if (limb == 1 || limb == 2)
/*     */       {
/* 341 */         GlStateManager.func_179114_b((float)Math.toDegrees(Math.cos((f8 * 0.6662F)) * 1.399999976158142D * limbSwingAmount) * shatterProg, 1.0F, 0.0F, 0.0F);
/*     */       }
/*     */     } 
/*     */     
/* 345 */     GlStateManager.func_179109_b(0.0F, 0.6875F * (1.0F - shatterProg) + this.rand.nextFloat() * 0.01F, 0.0F);
/*     */     
/* 347 */     GlStateManager.func_179109_b(-(offsetX + i + 0.5F) / 16.0F + (this.rand.nextFloat() - 0.5F) * spread * properShatterProg, -(offsetY + j + 0.5F) / 16.0F * shatterProg, -(offsetZ + k + 0.5F) / 16.0F + (this.rand.nextFloat() - 0.5F) * spread * properShatterProg);
/* 348 */     pixel.field_78795_f = pitch / 57.295776F;
/* 349 */     pixel.field_78796_g = yaw / 57.295776F;
/*     */     
/* 351 */     double vScale = Math.pow(1.0D - prog, 0.75D);
/* 352 */     GlStateManager.func_179139_a(vScale, vScale, vScale);
/* 353 */     pixel.func_78785_a(f5);
/*     */     
/* 355 */     GlStateManager.func_179121_F();
/* 356 */     GlStateManager.func_179121_F();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/patron/ModelVoxel.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */