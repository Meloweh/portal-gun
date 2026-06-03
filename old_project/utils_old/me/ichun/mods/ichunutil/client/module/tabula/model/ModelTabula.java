/*     */ package me.ichun.mods.ichunutil.client.module.tabula.model;
/*     */ 
/*     */ import java.awt.image.BufferedImage;
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.ProjectInfo;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeGroup;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeInfo;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.texture.TextureUtil;
/*     */ import net.minecraft.entity.Entity;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ModelTabula
/*     */   extends ModelBase
/*     */ {
/*     */   public final ProjectInfo projectInfo;
/*     */   public ArrayList<CubeInfo> cubes;
/*     */   
/*     */   public ModelTabula(ProjectInfo info) {
/*  26 */     this.projectInfo = info;
/*  27 */     this.field_78089_u = this.projectInfo.textureHeight;
/*  28 */     this.field_78090_t = this.projectInfo.textureWidth;
/*     */     
/*  30 */     this.cubes = new ArrayList<>();
/*     */     int i;
/*  32 */     for (i = 0; i < this.projectInfo.cubeGroups.size(); i++)
/*     */     {
/*  34 */       createGroupCubes(this.projectInfo.cubeGroups.get(i));
/*     */     }
/*  36 */     for (i = 0; i < this.projectInfo.cubes.size(); i++) {
/*     */       
/*  38 */       ((CubeInfo)this.projectInfo.cubes.get(i)).createModel(this);
/*  39 */       this.cubes.add(this.projectInfo.cubes.get(i));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_78088_a(Entity ent, float f, float f1, float f2, float f3, float f4, float f5) {
/*  46 */     render(f5, false, false, 1.0F, 1.0F, 1.0F, 1.0F);
/*     */   }
/*     */ 
/*     */   
/*     */   public void render(float f5, boolean useTexture, boolean useOpacity) {
/*  51 */     render(f5, useTexture, useOpacity, 1.0F, 1.0F, 1.0F, 1.0F);
/*     */   }
/*     */ 
/*     */   
/*     */   public void render(float f5, boolean useTexture, boolean useOpacity, float r, float g, float b, float alpha) {
/*  56 */     if (useTexture && this.projectInfo.bufferedTexture != null) {
/*     */       
/*  58 */       if (this.projectInfo.bufferedTextureId == -1)
/*     */       {
/*  60 */         this.projectInfo.bufferedTextureId = TextureUtil.func_110987_a(TextureUtil.func_110996_a(), this.projectInfo.bufferedTexture);
/*     */       }
/*  62 */       GlStateManager.func_179144_i(this.projectInfo.bufferedTextureId);
/*     */     } 
/*     */     
/*  65 */     GlStateManager.func_179094_E();
/*     */     
/*  67 */     GlStateManager.func_179139_a(1.0D / this.projectInfo.scale[0], 1.0D / this.projectInfo.scale[1], 1.0D / this.projectInfo.scale[2]);
/*     */     
/*  69 */     this.cubes.stream().filter(info -> (info.modelCube != null && !info.hidden)).forEach(info -> {
/*     */           GlStateManager.func_179094_E();
/*     */           
/*     */           if (useOpacity) {
/*     */             GlStateManager.func_179131_c(r, g, b, alpha * (float)(info.opacity / 100.0D));
/*     */           }
/*     */           
/*     */           if (info.scale[0] != 1.0D || info.scale[1] != 1.0D || info.scale[2] != 1.0D) {
/*     */             GlStateManager.func_179109_b(info.modelCube.field_82906_o, info.modelCube.field_82908_p, info.modelCube.field_82907_q);
/*     */             
/*     */             GlStateManager.func_179109_b(info.modelCube.field_78800_c * f5, info.modelCube.field_78797_d * f5, info.modelCube.field_78798_e * f5);
/*     */             
/*     */             GlStateManager.func_179139_a(info.scale[0], info.scale[1], info.scale[2]);
/*     */             
/*     */             GlStateManager.func_179109_b(-info.modelCube.field_82906_o, -info.modelCube.field_82908_p, -info.modelCube.field_82907_q);
/*     */             
/*     */             GlStateManager.func_179109_b(-info.modelCube.field_78800_c * f5, -info.modelCube.field_78797_d * f5, -info.modelCube.field_78798_e * f5);
/*     */           } 
/*     */           
/*     */           info.modelCube.func_78785_a(f5);
/*     */           GlStateManager.func_179121_F();
/*     */         });
/*  91 */     GlStateManager.func_179121_F();
/*     */   }
/*     */ 
/*     */   
/*     */   public void bindTexture(BufferedImage image) {
/*  96 */     this.projectInfo.bufferedTexture = image;
/*  97 */     this.projectInfo.bufferedTextureId = TextureUtil.func_110987_a(TextureUtil.func_110996_a(), this.projectInfo.bufferedTexture);
/*     */   }
/*     */   
/*     */   private void createGroupCubes(CubeGroup group) {
/*     */     int i;
/* 102 */     for (i = 0; i < group.cubeGroups.size(); i++)
/*     */     {
/* 104 */       createGroupCubes(group.cubeGroups.get(i));
/*     */     }
/* 106 */     for (i = 0; i < group.cubes.size(); i++) {
/*     */       
/* 108 */       ((CubeInfo)group.cubes.get(i)).createModel(this);
/* 109 */       this.cubes.add(group.cubes.get(i));
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/tabula/model/ModelTabula.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */