/*     */ package me.ichun.mods.ichunutil.client.module.tabula.model;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.ProjectInfo;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeInfo;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.renderer.GLAllocation;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.entity.Entity;
/*     */ 
/*     */ 
/*     */ public class ModelBaseDummy
/*     */   extends ModelBase
/*     */ {
/*     */   public ProjectInfo parent;
/*  17 */   public ArrayList<CubeInfo> cubes = new ArrayList<>();
/*     */   
/*     */   public ModelRotationPoint rotationPoint;
/*     */   
/*     */   public ModelSizeControls sizeControls;
/*     */   public ModelRotationControls rotationControls;
/*     */   
/*     */   public ModelBaseDummy(ProjectInfo par) {
/*  25 */     this.parent = par;
/*  26 */     this.field_78089_u = this.parent.textureHeight;
/*  27 */     this.field_78090_t = this.parent.textureWidth;
/*     */     
/*  29 */     this.rotationPoint = new ModelRotationPoint();
/*  30 */     this.sizeControls = new ModelSizeControls();
/*  31 */     this.rotationControls = new ModelRotationControls();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_78088_a(Entity ent, float f, float f1, float f2, float f3, float f4, float f5) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isChild(ArrayList<CubeInfo> childList, CubeInfo cube) {
/*  41 */     boolean flag = false;
/*  42 */     for (CubeInfo cube1 : childList) {
/*     */       
/*  44 */       if (cube1.equals(cube))
/*     */       {
/*  46 */         return true;
/*     */       }
/*  48 */       if (!flag)
/*     */       {
/*  50 */         flag = isChild(cube1.getChildren(), cube);
/*     */       }
/*     */     } 
/*  53 */     return flag;
/*     */   }
/*     */ 
/*     */   
/*     */   public ArrayList<CubeInfo> getParents(CubeInfo info) {
/*  58 */     ArrayList<CubeInfo> parents = new ArrayList<>();
/*     */     
/*  60 */     for (CubeInfo cube : this.cubes)
/*     */     {
/*  62 */       addIfParent(parents, cube, info);
/*     */     }
/*     */     
/*  65 */     return parents;
/*     */   }
/*     */ 
/*     */   
/*     */   public void addIfParent(ArrayList<CubeInfo> parents, CubeInfo parent, CubeInfo cube) {
/*  70 */     for (CubeInfo children : parent.getChildren())
/*     */     {
/*  72 */       addIfParent(parents, children, cube);
/*     */     }
/*  74 */     if (parent.getChildren().contains(cube) || (!parents.isEmpty() && parent.getChildren().contains(parents.get(parents.size() - 1))))
/*     */     {
/*  76 */       parents.add(parent);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void render(float f5, ArrayList<CubeInfo> cubesToSelect, ArrayList<CubeInfo> cubesToHide, float zoomLevel, boolean hasTexture, int pass, boolean renderRotationPoint, boolean renderControls) {
/*  82 */     ArrayList<CubeInfo> cubesToRender = new ArrayList<>(cubesToSelect);
/*  83 */     ArrayList<CubeInfo> unrendered = new ArrayList<>(cubesToSelect);
/*  84 */     unrendered.removeAll(this.cubes);
/*  85 */     if (!unrendered.isEmpty())
/*     */     {
/*  87 */       for (CubeInfo cube : unrendered) {
/*     */         
/*  89 */         for (int j = this.cubes.size() - 1; j >= 0; j--) {
/*     */           
/*  91 */           if (isChild(((CubeInfo)this.cubes.get(j)).getChildren(), cube))
/*     */           {
/*  93 */             cubesToRender.add(this.cubes.get(j));
/*     */           }
/*     */         } 
/*     */       } 
/*     */     }
/*  98 */     for (int i = this.cubes.size() - 1; i >= 0; i--) {
/*     */       
/* 100 */       CubeInfo info = this.cubes.get(i);
/* 101 */       if (info.modelCube != null)
/*     */       {
/* 103 */         if (cubesToRender.isEmpty() && pass == 1 && !info.hidden && !cubesToHide.contains(info)) {
/*     */           
/* 105 */           GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F * (float)(info.opacity / 100.0D));
/*     */           
/* 107 */           GlStateManager.func_179094_E();
/* 108 */           GlStateManager.func_179109_b(info.modelCube.field_82906_o, info.modelCube.field_82908_p, info.modelCube.field_82907_q);
/* 109 */           GlStateManager.func_179109_b(info.modelCube.field_78800_c * f5, info.modelCube.field_78797_d * f5, info.modelCube.field_78798_e * f5);
/* 110 */           GlStateManager.func_179139_a(info.scale[0], info.scale[1], info.scale[2]);
/* 111 */           GlStateManager.func_179109_b(-info.modelCube.field_82906_o, -info.modelCube.field_82908_p, -info.modelCube.field_82907_q);
/* 112 */           GlStateManager.func_179109_b(-info.modelCube.field_78800_c * f5, -info.modelCube.field_78797_d * f5, -info.modelCube.field_78798_e * f5);
/*     */           
/* 114 */           info.modelCube.func_78785_a(f5);
/*     */           
/* 116 */           GlStateManager.func_179121_F();
/*     */         }
/* 118 */         else if (cubesToRender.contains(info)) {
/*     */           
/* 120 */           if (pass == 0)
/*     */           {
/* 122 */             if (cubesToRender.size() == 1) {
/*     */               
/* 124 */               GlStateManager.func_179131_c(0.0F, 0.0F, 0.7F, 0.8F);
/*     */             }
/*     */             else {
/*     */               
/* 128 */               int clr = Math.abs(info.identifier.hashCode()) & 0xFFFFFF;
/* 129 */               float r = (clr >> 16 & 0xFF) / 255.0F;
/* 130 */               float g = (clr >> 8 & 0xFF) / 255.0F;
/* 131 */               float b = (clr & 0xFF) / 255.0F;
/* 132 */               GlStateManager.func_179131_c(r, g, b, 0.8F);
/*     */             } 
/*     */             
/* 135 */             renderSelectedCube(info, cubesToHide, f5, zoomLevel, hasTexture, (unrendered.contains(info) || cubesToSelect.contains(info)), renderRotationPoint, renderControls);
/*     */           }
/*     */         
/* 138 */         } else if (pass == 1 && !info.hidden && !cubesToHide.contains(info)) {
/*     */           
/* 140 */           GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 0.3F * (float)(info.opacity / 100.0D));
/*     */           
/* 142 */           GlStateManager.func_179094_E();
/* 143 */           GlStateManager.func_179109_b(info.modelCube.field_82906_o, info.modelCube.field_82908_p, info.modelCube.field_82907_q);
/* 144 */           GlStateManager.func_179109_b(info.modelCube.field_78800_c * f5, info.modelCube.field_78797_d * f5, info.modelCube.field_78798_e * f5);
/* 145 */           GlStateManager.func_179139_a(info.scale[0], info.scale[1], info.scale[2]);
/* 146 */           GlStateManager.func_179109_b(-info.modelCube.field_82906_o, -info.modelCube.field_82908_p, -info.modelCube.field_82907_q);
/* 147 */           GlStateManager.func_179109_b(-info.modelCube.field_78800_c * f5, -info.modelCube.field_78797_d * f5, -info.modelCube.field_78798_e * f5);
/*     */           
/* 149 */           info.modelCube.func_78785_a(f5);
/*     */           
/* 151 */           GlStateManager.func_179121_F();
/*     */         } 
/*     */       }
/*     */     } 
/* 155 */     if (pass == 0)
/*     */     {
/* 157 */       unrendered.stream().forEach(info -> {
/*     */             if (cubesToRender.size() == 1) {
/*     */               GlStateManager.func_179131_c(0.0F, 0.0F, 0.7F, 0.8F);
/*     */             } else {
/*     */               int clr = Math.abs(info.identifier.hashCode()) & 0xFFFFFF;
/*     */               
/*     */               float r = (clr >> 16 & 0xFF) / 255.0F;
/*     */               
/*     */               float g = (clr >> 8 & 0xFF) / 255.0F;
/*     */               
/*     */               float b = (clr & 0xFF) / 255.0F;
/*     */               
/*     */               GlStateManager.func_179131_c(r, g, b, 0.8F);
/*     */             } 
/*     */             
/* 172 */             renderSelectedCube(info, cubesToHide, f5, zoomLevel, hasTexture, (unrendered.contains(info) || cubesToSelect.contains(info)), renderRotationPoint, renderControls);
/*     */           });
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderSelectedCube(CubeInfo info, ArrayList<CubeInfo> hidden, float f5, float zoomLevel, boolean hasTexture, boolean focus, boolean renderRotationPoint, boolean renderControls) {
/* 179 */     if (hasTexture)
/*     */     {
/* 181 */       GlStateManager.func_179090_x();
/*     */     }
/* 183 */     GlStateManager.func_179140_f();
/* 184 */     GlStateManager.func_179089_o();
/*     */     
/* 186 */     ArrayList<CubeInfo> parents = getParents(info);
/*     */     
/* 188 */     GlStateManager.func_179094_E();
/*     */     
/* 190 */     if (parents.isEmpty()) {
/*     */       
/* 192 */       GlStateManager.func_179109_b(info.modelCube.field_82906_o, info.modelCube.field_82908_p, info.modelCube.field_82907_q);
/* 193 */       GlStateManager.func_179109_b(info.modelCube.field_78800_c * f5, info.modelCube.field_78797_d * f5, info.modelCube.field_78798_e * f5);
/* 194 */       GlStateManager.func_179139_a(info.scale[0], info.scale[1], info.scale[2]);
/* 195 */       GlStateManager.func_179109_b(-info.modelCube.field_82906_o, -info.modelCube.field_82908_p, -info.modelCube.field_82907_q);
/* 196 */       GlStateManager.func_179109_b(-info.modelCube.field_78800_c * f5, -info.modelCube.field_78797_d * f5, -info.modelCube.field_78798_e * f5);
/*     */     } 
/*     */     int i;
/* 199 */     for (i = parents.size() - 1; i >= 0; i--) {
/*     */       
/* 201 */       CubeInfo parent = parents.get(i);
/*     */       
/* 203 */       if (i == parents.size() - 1) {
/*     */         
/* 205 */         GlStateManager.func_179109_b(parent.modelCube.field_82906_o, parent.modelCube.field_82908_p, parent.modelCube.field_82907_q);
/* 206 */         GlStateManager.func_179109_b(parent.modelCube.field_78800_c * f5, parent.modelCube.field_78797_d * f5, parent.modelCube.field_78798_e * f5);
/* 207 */         GlStateManager.func_179139_a(parent.scale[0], parent.scale[1], parent.scale[2]);
/* 208 */         GlStateManager.func_179109_b(-parent.modelCube.field_82906_o, -parent.modelCube.field_82908_p, -parent.modelCube.field_82907_q);
/* 209 */         GlStateManager.func_179109_b(-parent.modelCube.field_78800_c * f5, -parent.modelCube.field_78797_d * f5, -parent.modelCube.field_78798_e * f5);
/*     */       } 
/*     */       
/* 212 */       GlStateManager.func_179109_b(parent.modelCube.field_82906_o, parent.modelCube.field_82908_p, parent.modelCube.field_82907_q);
/* 213 */       GlStateManager.func_179109_b(parent.modelCube.field_78800_c * f5, parent.modelCube.field_78797_d * f5, parent.modelCube.field_78798_e * f5);
/*     */       
/* 215 */       if (parent.modelCube.field_78808_h != 0.0F)
/*     */       {
/* 217 */         GlStateManager.func_179114_b(parent.modelCube.field_78808_h * 57.295776F, 0.0F, 0.0F, 1.0F);
/*     */       }
/*     */       
/* 220 */       if (parent.modelCube.field_78796_g != 0.0F)
/*     */       {
/* 222 */         GlStateManager.func_179114_b(parent.modelCube.field_78796_g * 57.295776F, 0.0F, 1.0F, 0.0F);
/*     */       }
/*     */       
/* 225 */       if (parent.modelCube.field_78795_f != 0.0F)
/*     */       {
/* 227 */         GlStateManager.func_179114_b(parent.modelCube.field_78795_f * 57.295776F, 1.0F, 0.0F, 0.0F);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 232 */     GlStateManager.func_179109_b(info.modelCube.field_82906_o, info.modelCube.field_82908_p, info.modelCube.field_82907_q);
/* 233 */     GlStateManager.func_179109_b(info.modelCube.field_78800_c * f5, info.modelCube.field_78797_d * f5, info.modelCube.field_78798_e * f5);
/*     */     
/* 235 */     if (focus) {
/*     */       
/* 237 */       if (renderRotationPoint)
/*     */       {
/* 239 */         this.rotationPoint.render(f5);
/*     */       }
/* 241 */       if (renderControls) {
/*     */         
/* 243 */         GlStateManager.func_179094_E();
/*     */         
/* 245 */         if (info.modelCube.field_78808_h != 0.0F)
/*     */         {
/* 247 */           GlStateManager.func_179114_b(info.modelCube.field_78808_h * 57.295776F, 0.0F, 0.0F, 1.0F);
/*     */         }
/*     */         
/* 250 */         if (info.modelCube.field_78796_g != 0.0F)
/*     */         {
/* 252 */           GlStateManager.func_179114_b(info.modelCube.field_78796_g * 57.295776F, 0.0F, 1.0F, 0.0F);
/*     */         }
/*     */         
/* 255 */         if (info.modelCube.field_78795_f != 0.0F)
/*     */         {
/* 257 */           GlStateManager.func_179114_b(info.modelCube.field_78795_f * 57.295776F, 1.0F, 0.0F, 0.0F);
/*     */         }
/*     */         
/* 260 */         if (!GuiScreen.func_146272_n()) {
/*     */           
/* 262 */           GlStateManager.func_179094_E();
/* 263 */           float scale = 0.75F;
/* 264 */           GlStateManager.func_179152_a(scale, scale, scale);
/* 265 */           GlStateManager.func_179114_b(90.0F, 1.0F, 0.0F, 0.0F);
/* 266 */           GlStateManager.func_179114_b(90.0F, 0.0F, 0.0F, 1.0F);
/* 267 */           this.rotationControls.render(f5);
/* 268 */           GlStateManager.func_179114_b(90.0F, 0.0F, 0.0F, -1.0F);
/* 269 */           this.rotationControls.render(f5);
/* 270 */           GlStateManager.func_179114_b(90.0F, -1.0F, 0.0F, 0.0F);
/* 271 */           this.rotationControls.render(f5);
/* 272 */           GlStateManager.func_179121_F();
/*     */         }
/*     */         else {
/*     */           
/* 276 */           GlStateManager.func_179094_E();
/* 277 */           float scale1 = 0.5F;
/* 278 */           GlStateManager.func_179152_a(scale1, scale1, scale1);
/*     */           
/* 280 */           GlStateManager.func_179094_E();
/* 281 */           GlStateManager.func_179137_b(0.125D * (info.dimensions[0] / 2.0D + info.offset[0]), 0.125D * (1.0D + info.dimensions[1] + info.offset[1] + info.mcScale), 0.125D * (info.dimensions[2] / 2.0D + info.offset[2]));
/* 282 */           this.sizeControls.render(f5);
/* 283 */           GlStateManager.func_179121_F();
/*     */           
/* 285 */           GlStateManager.func_179094_E();
/* 286 */           GlStateManager.func_179137_b(0.125D * (info.dimensions[0] / 2.0D + info.offset[0]), -(0.125D * (1.0D - info.offset[1] + info.mcScale)), 0.125D * (info.dimensions[2] / 2.0D + info.offset[2]));
/* 287 */           GlStateManager.func_179114_b(180.0F, 0.0F, 0.0F, -1.0F);
/* 288 */           this.sizeControls.render(f5);
/* 289 */           GlStateManager.func_179121_F();
/*     */           
/* 291 */           GlStateManager.func_179094_E();
/* 292 */           GlStateManager.func_179137_b(0.125D * (1.0D + info.dimensions[0] + info.offset[0] + info.mcScale), 0.125D * (info.dimensions[1] / 2.0D + info.offset[1]), 0.125D * (info.dimensions[2] / 2.0D + info.offset[2]));
/* 293 */           GlStateManager.func_179114_b(90.0F, 0.0F, 0.0F, -1.0F);
/* 294 */           this.sizeControls.render(f5);
/* 295 */           GlStateManager.func_179121_F();
/*     */           
/* 297 */           GlStateManager.func_179094_E();
/* 298 */           GlStateManager.func_179137_b(-(0.125D * (1.0D - info.offset[0] + info.mcScale)), 0.125D * (info.dimensions[1] / 2.0D + info.offset[1]), 0.125D * (info.dimensions[2] / 2.0D + info.offset[2]));
/* 299 */           GlStateManager.func_179114_b(90.0F, 0.0F, 0.0F, 1.0F);
/* 300 */           this.sizeControls.render(f5);
/* 301 */           GlStateManager.func_179121_F();
/*     */           
/* 303 */           GlStateManager.func_179094_E();
/* 304 */           GlStateManager.func_179137_b(0.125D * (info.dimensions[0] / 2.0D + info.offset[0]), 0.125D * (info.dimensions[1] / 2.0D + info.offset[1]), 0.125D * (1.0D + info.dimensions[2] + info.offset[2] + info.mcScale));
/* 305 */           GlStateManager.func_179114_b(90.0F, 1.0F, 0.0F, 0.0F);
/* 306 */           this.sizeControls.render(f5);
/* 307 */           GlStateManager.func_179121_F();
/*     */           
/* 309 */           GlStateManager.func_179094_E();
/* 310 */           GlStateManager.func_179137_b(0.125D * (info.dimensions[0] / 2.0D + info.offset[0]), 0.125D * (info.dimensions[1] / 2.0D + info.offset[1]), -(0.125D * (1.0D - info.offset[2] + info.mcScale)));
/* 311 */           GlStateManager.func_179114_b(90.0F, -1.0F, 0.0F, 0.0F);
/* 312 */           this.sizeControls.render(f5);
/* 313 */           GlStateManager.func_179121_F();
/*     */           
/* 315 */           GlStateManager.func_179121_F();
/*     */         } 
/*     */         
/* 318 */         GlStateManager.func_179121_F();
/*     */       } 
/*     */     } 
/*     */     
/* 322 */     GlStateManager.func_179121_F();
/*     */     
/* 324 */     GlStateManager.func_179094_E();
/*     */     
/* 326 */     GlStateManager.func_179129_p();
/* 327 */     GlStateManager.func_179145_e();
/* 328 */     if (hasTexture)
/*     */     {
/* 330 */       GlStateManager.func_179098_w();
/*     */     }
/*     */ 
/*     */     
/* 334 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 0.9F * (float)(info.opacity / 100.0D));
/* 335 */     if (info.parentIdentifier == null && !info.hidden && !hidden.contains(info)) {
/*     */       
/* 337 */       GlStateManager.func_179109_b(info.modelCube.field_82906_o, info.modelCube.field_82908_p, info.modelCube.field_82907_q);
/* 338 */       GlStateManager.func_179109_b(info.modelCube.field_78800_c * f5, info.modelCube.field_78797_d * f5, info.modelCube.field_78798_e * f5);
/* 339 */       GlStateManager.func_179139_a(info.scale[0], info.scale[1], info.scale[2]);
/* 340 */       GlStateManager.func_179109_b(-info.modelCube.field_82906_o, -info.modelCube.field_82908_p, -info.modelCube.field_82907_q);
/* 341 */       GlStateManager.func_179109_b(-info.modelCube.field_78800_c * f5, -info.modelCube.field_78797_d * f5, -info.modelCube.field_78798_e * f5);
/* 342 */       info.modelCube.func_78785_a(f5);
/*     */     } 
/*     */     
/* 345 */     if (hasTexture)
/*     */     {
/* 347 */       GlStateManager.func_179090_x();
/*     */     }
/* 349 */     GlStateManager.func_179140_f();
/*     */     
/* 351 */     if (focus) {
/*     */       
/* 353 */       GlStateManager.func_179094_E();
/*     */       
/* 355 */       for (i = parents.size() - 1; i >= 0; i--) {
/*     */         
/* 357 */         CubeInfo parent = parents.get(i);
/*     */         
/* 359 */         if (i == parents.size() - 1) {
/*     */           
/* 361 */           GlStateManager.func_179109_b(parent.modelCube.field_82906_o, parent.modelCube.field_82908_p, parent.modelCube.field_82907_q);
/* 362 */           GlStateManager.func_179109_b(parent.modelCube.field_78800_c * f5, parent.modelCube.field_78797_d * f5, parent.modelCube.field_78798_e * f5);
/* 363 */           GlStateManager.func_179139_a(parent.scale[0], parent.scale[1], parent.scale[2]);
/* 364 */           GlStateManager.func_179109_b(-parent.modelCube.field_82906_o, -parent.modelCube.field_82908_p, -parent.modelCube.field_82907_q);
/* 365 */           GlStateManager.func_179109_b(-parent.modelCube.field_78800_c * f5, -parent.modelCube.field_78797_d * f5, -parent.modelCube.field_78798_e * f5);
/*     */         } 
/*     */         
/* 368 */         GlStateManager.func_179109_b(parent.modelCube.field_82906_o, parent.modelCube.field_82908_p, parent.modelCube.field_82907_q);
/* 369 */         GlStateManager.func_179109_b(parent.modelCube.field_78800_c * f5, parent.modelCube.field_78797_d * f5, parent.modelCube.field_78798_e * f5);
/*     */         
/* 371 */         if (parent.modelCube.field_78808_h != 0.0F)
/*     */         {
/* 373 */           GlStateManager.func_179114_b(parent.modelCube.field_78808_h * 57.295776F, 0.0F, 0.0F, 1.0F);
/*     */         }
/*     */         
/* 376 */         if (parent.modelCube.field_78796_g != 0.0F)
/*     */         {
/* 378 */           GlStateManager.func_179114_b(parent.modelCube.field_78796_g * 57.295776F, 0.0F, 1.0F, 0.0F);
/*     */         }
/*     */         
/* 381 */         if (parent.modelCube.field_78795_f != 0.0F)
/*     */         {
/* 383 */           GlStateManager.func_179114_b(parent.modelCube.field_78795_f * 57.295776F, 1.0F, 0.0F, 0.0F);
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/* 388 */       GlStateManager.func_179109_b(info.modelCube.field_82906_o, info.modelCube.field_82908_p, info.modelCube.field_82907_q);
/* 389 */       GlStateManager.func_179109_b(info.modelCube.field_78800_c * f5, info.modelCube.field_78797_d * f5, info.modelCube.field_78798_e * f5);
/*     */       
/* 391 */       if (info.modelCube.field_78808_h != 0.0F)
/*     */       {
/* 393 */         GlStateManager.func_179114_b(info.modelCube.field_78808_h * 57.295776F, 0.0F, 0.0F, 1.0F);
/*     */       }
/*     */       
/* 396 */       if (info.modelCube.field_78796_g != 0.0F)
/*     */       {
/* 398 */         GlStateManager.func_179114_b(info.modelCube.field_78796_g * 57.295776F, 0.0F, 1.0F, 0.0F);
/*     */       }
/*     */       
/* 401 */       if (info.modelCube.field_78795_f != 0.0F)
/*     */       {
/* 403 */         GlStateManager.func_179114_b(info.modelCube.field_78795_f * 57.295776F, 1.0F, 0.0F, 0.0F);
/*     */       }
/* 405 */       GlStateManager.func_179137_b(info.offset[0] * f5, info.offset[1] * f5, info.offset[2] * f5);
/*     */       
/* 407 */       float width = 4.0F * zoomLevel;
/* 408 */       float border = width * f5 * 6.25E-4F;
/* 409 */       GlStateManager.func_187441_d(width);
/* 410 */       GlStateManager.func_179131_c(0.9F, 0.9F, 0.0F, 0.6F);
/* 411 */       GlStateManager.func_187447_r(1);
/*     */       
/* 413 */       GlStateManager.func_187435_e(-border - (float)info.mcScale * f5, -((float)info.mcScale) * f5, -((float)info.mcScale) * f5);
/* 414 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5 + border, -((float)info.mcScale) * f5, -((float)info.mcScale) * f5);
/*     */       
/* 416 */       GlStateManager.func_187435_e(-border - (float)info.mcScale * f5, (float)(info.dimensions[1] + info.mcScale) * f5, -((float)info.mcScale) * f5);
/* 417 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5 + border, (float)(info.dimensions[1] + info.mcScale) * f5, -((float)info.mcScale) * f5);
/*     */       
/* 419 */       GlStateManager.func_187435_e(-border - (float)info.mcScale * f5, -((float)info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5);
/* 420 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5 + border, -((float)info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5);
/*     */       
/* 422 */       GlStateManager.func_187435_e(-border - (float)info.mcScale * f5, (float)(info.dimensions[1] + info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5);
/* 423 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5 + border, (float)(info.dimensions[1] + info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5);
/*     */       
/* 425 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, -((float)info.mcScale) * f5, -border - (float)info.mcScale * f5);
/* 426 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, -((float)info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5 + border);
/*     */       
/* 428 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5, -border - (float)info.mcScale * f5);
/* 429 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5 + border);
/*     */       
/* 431 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, -((float)info.mcScale) * f5, -border - (float)info.mcScale * f5);
/* 432 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, -((float)info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5 + border);
/*     */       
/* 434 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5, -border - (float)info.mcScale * f5);
/* 435 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5, (float)(info.dimensions[2] + info.mcScale) * f5 + border);
/*     */       
/* 437 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, -border - (float)info.mcScale * f5, -((float)info.mcScale) * f5);
/* 438 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5 + border, -((float)info.mcScale) * f5);
/*     */       
/* 440 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, -border - (float)info.mcScale * f5, -((float)info.mcScale) * f5);
/* 441 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5 + border, -((float)info.mcScale) * f5);
/*     */       
/* 443 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, -border - (float)info.mcScale * f5, (float)(info.dimensions[2] + info.mcScale) * f5);
/* 444 */       GlStateManager.func_187435_e(-((float)info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5 + border, (float)(info.dimensions[2] + info.mcScale) * f5);
/*     */       
/* 446 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, -border - (float)info.mcScale * f5, (float)(info.dimensions[2] + info.mcScale) * f5);
/* 447 */       GlStateManager.func_187435_e((float)(info.dimensions[0] + info.mcScale) * f5, (float)(info.dimensions[1] + info.mcScale) * f5 + border, (float)(info.dimensions[2] + info.mcScale) * f5);
/*     */       
/* 449 */       GlStateManager.func_187437_J();
/*     */       
/* 451 */       GlStateManager.func_179121_F();
/*     */     } 
/* 453 */     GlStateManager.func_179145_e();
/* 454 */     if (hasTexture)
/*     */     {
/* 456 */       GlStateManager.func_179098_w();
/*     */     }
/*     */     
/* 459 */     GlStateManager.func_179121_F();
/*     */   }
/*     */ 
/*     */   
/*     */   public void removeCubeInfo(CubeInfo info) {
/* 464 */     deleteModelDisplayList(info);
/* 465 */     this.cubes.remove(info);
/*     */   }
/*     */ 
/*     */   
/*     */   private void deleteModelDisplayList(CubeInfo info) {
/* 470 */     info.getChildren().forEach(this::deleteModelDisplayList);
/* 471 */     if (info.modelCube != null && info.modelCube.field_78812_q) {
/*     */       
/* 473 */       GLAllocation.func_74523_b(info.modelCube.field_78811_r);
/* 474 */       info.modelCube = null;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/tabula/model/ModelBaseDummy.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */