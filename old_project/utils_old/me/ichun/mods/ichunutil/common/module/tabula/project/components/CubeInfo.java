/*     */ package me.ichun.mods.ichunutil.common.module.tabula.project.components;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import org.apache.commons.lang3.RandomStringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class CubeInfo
/*     */ {
/*     */   public String name;
/*     */   public int[] dimensions;
/*     */   public double[] position;
/*     */   public double[] offset;
/*     */   public double[] rotation;
/*     */   public double[] scale;
/*     */   public int[] txOffset;
/*     */   public boolean txMirror;
/*     */   
/*     */   public CubeInfo(String name) {
/*  24 */     this.dimensions = new int[3];
/*     */     
/*  26 */     this.position = new double[3];
/*  27 */     this.offset = new double[3];
/*  28 */     this.rotation = new double[3];
/*     */     
/*  30 */     this.scale = new double[3];
/*     */     
/*  32 */     this.txOffset = new int[2];
/*  33 */     this.txMirror = false;
/*     */     
/*  35 */     this.mcScale = 0.0D;
/*     */     
/*  37 */     this.opacity = 100.0D;
/*     */     
/*  39 */     this.hidden = false;
/*     */     
/*  41 */     this.metadata = new ArrayList<>();
/*     */     
/*  43 */     this.children = new ArrayList<>();
/*     */     this.name = name;
/*     */     this.dimensions = new int[] { 1, 1, 1 };
/*     */     this.scale = new double[] { 1.0D, 1.0D, 1.0D };
/*     */     this.opacity = 100.0D;
/*     */     this.identifier = RandomStringUtils.randomAscii(20);
/*     */   }
/*     */   public double mcScale; public double opacity; public boolean hidden; public ArrayList<String> metadata; private ArrayList<CubeInfo> children; public String parentIdentifier; public String identifier; @SideOnly(Side.CLIENT)
/*     */   public transient ModelRenderer modelCube;
/*     */   public void addChild(CubeInfo info) {
/*  53 */     this.children.add(info);
/*  54 */     info.scale = new double[] { 1.0D, 1.0D, 1.0D };
/*  55 */     info.mcScale = 0.0D;
/*  56 */     info.opacity = this.opacity;
/*  57 */     info.parentIdentifier = this.identifier;
/*  58 */     info.hidden = false;
/*     */   }
/*     */ 
/*     */   
/*     */   public void removeChild(CubeInfo info) {
/*  63 */     this.children.remove(info);
/*  64 */     if (info.parentIdentifier != null && info.parentIdentifier.equals(this.identifier))
/*     */     {
/*  66 */       info.parentIdentifier = null;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public CubeInfo createModel(ModelBase base) {
/*  72 */     this.modelCube = new ModelRenderer(base, this.txOffset[0], this.txOffset[1]);
/*  73 */     this.modelCube.field_78809_i = this.txMirror;
/*  74 */     this.modelCube.func_78793_a((float)this.position[0], (float)this.position[1], (float)this.position[2]);
/*  75 */     this.modelCube.func_78790_a((float)this.offset[0], (float)this.offset[1], (float)this.offset[2], this.dimensions[0], this.dimensions[1], this.dimensions[2], (float)this.mcScale);
/*  76 */     this.modelCube.field_78795_f = (float)Math.toRadians(this.rotation[0]);
/*  77 */     this.modelCube.field_78796_g = (float)Math.toRadians(this.rotation[1]);
/*  78 */     this.modelCube.field_78808_h = (float)Math.toRadians(this.rotation[2]);
/*     */     
/*  80 */     createChildren(base);
/*     */     
/*  82 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public void createChildren(ModelBase base) {
/*  87 */     for (CubeInfo child : getChildren()) {
/*     */       
/*  89 */       child.modelCube = new ModelRenderer(base, child.txOffset[0], child.txOffset[1]);
/*  90 */       child.modelCube.field_78809_i = child.txMirror;
/*  91 */       child.modelCube.func_78789_a((float)child.offset[0], (float)child.offset[1], (float)child.offset[2], child.dimensions[0], child.dimensions[1], child.dimensions[2]);
/*  92 */       child.modelCube.func_78793_a((float)child.position[0], (float)child.position[1], (float)child.position[2]);
/*  93 */       child.modelCube.field_78795_f = (float)Math.toRadians(child.rotation[0]);
/*  94 */       child.modelCube.field_78796_g = (float)Math.toRadians(child.rotation[1]);
/*  95 */       child.modelCube.field_78808_h = (float)Math.toRadians(child.rotation[2]);
/*     */       
/*  97 */       this.modelCube.func_78792_a(child.modelCube);
/*     */       
/*  99 */       child.createChildren(base);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public ArrayList<CubeInfo> getChildren() {
/* 105 */     return this.children;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/project/components/CubeInfo.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */