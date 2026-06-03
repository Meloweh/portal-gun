/*     */ package me.ichun.mods.ichunutil.common.module.tabula.project.components;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.math.PolynomialFunctionLagrangeForm;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import org.apache.commons.lang3.RandomStringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class AnimationComponent
/*     */   implements Comparable
/*     */ {
/*  13 */   public double[] posChange = new double[3];
/*  14 */   public double[] rotChange = new double[3];
/*  15 */   public double[] scaleChange = new double[3];
/*  16 */   public double opacityChange = 0.0D;
/*     */   
/*  18 */   public double[] posOffset = new double[3];
/*  19 */   public double[] rotOffset = new double[3];
/*  20 */   public double[] scaleOffset = new double[3];
/*  21 */   public double opacityOffset = 0.0D;
/*     */   
/*     */   public ArrayList<double[]> progressionCoords;
/*     */   
/*     */   public transient PolynomialFunctionLagrangeForm progressionCurve;
/*     */   
/*     */   public String name;
/*     */   
/*     */   public int length;
/*     */   
/*     */   public int startKey;
/*     */   
/*     */   public boolean hidden;
/*     */   
/*     */   public String identifier;
/*     */   
/*     */   public AnimationComponent(String name, int length, int startKey) {
/*  38 */     this.name = name;
/*  39 */     this.length = length;
/*  40 */     this.startKey = startKey;
/*  41 */     this.identifier = RandomStringUtils.randomAscii(20);
/*     */   }
/*     */ 
/*     */   
/*     */   public void animate(CubeInfo info, float time) {
/*  46 */     float prog = MathHelper.func_76131_a((time - this.startKey) / this.length, 0.0F, 1.0F);
/*  47 */     float mag = prog;
/*  48 */     if (getProgressionCurve() != null)
/*     */     {
/*  50 */       mag = MathHelper.func_76131_a((float)getProgressionCurve().value(prog), 0.0F, 1.0F);
/*     */     }
/*  52 */     if (time >= this.startKey) {
/*     */       
/*  54 */       for (int j = 0; j < 3; j++) {
/*     */         
/*  56 */         info.position[j] = info.position[j] + this.posOffset[j];
/*  57 */         info.rotation[j] = info.rotation[j] + this.rotOffset[j];
/*  58 */         info.scale[j] = info.scale[j] + this.scaleOffset[j];
/*     */       } 
/*  60 */       info.opacity += this.opacityOffset;
/*     */     } 
/*  62 */     for (int i = 0; i < 3; i++) {
/*     */       
/*  64 */       info.position[i] = info.position[i] + this.posChange[i] * mag;
/*  65 */       info.rotation[i] = info.rotation[i] + this.rotChange[i] * mag;
/*  66 */       info.scale[i] = info.scale[i] + this.scaleChange[i] * mag;
/*     */     } 
/*  68 */     info.opacity += this.opacityChange * mag;
/*     */     
/*  70 */     if (info.modelCube != null) {
/*     */       
/*  72 */       info.modelCube.func_78793_a((float)info.position[0], (float)info.position[1], (float)info.position[2]);
/*  73 */       info.modelCube.field_78795_f = (float)Math.toRadians(info.rotation[0]);
/*  74 */       info.modelCube.field_78796_g = (float)Math.toRadians(info.rotation[1]);
/*  75 */       info.modelCube.field_78808_h = (float)Math.toRadians(info.rotation[2]);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void reset(CubeInfo info, float time) {
/*  81 */     float prog = MathHelper.func_76131_a((time - this.startKey) / this.length, 0.0F, 1.0F);
/*  82 */     float mag = prog;
/*  83 */     if (getProgressionCurve() != null)
/*     */     {
/*  85 */       mag = MathHelper.func_76131_a((float)getProgressionCurve().value(prog), 0.0F, 1.0F);
/*     */     }
/*  87 */     if (time >= this.startKey) {
/*     */       
/*  89 */       for (int j = 0; j < 3; j++) {
/*     */         
/*  91 */         info.position[j] = info.position[j] - this.posOffset[j];
/*  92 */         info.rotation[j] = info.rotation[j] - this.rotOffset[j];
/*  93 */         info.scale[j] = info.scale[j] - this.scaleOffset[j];
/*     */       } 
/*  95 */       info.opacity -= this.opacityOffset;
/*     */     } 
/*  97 */     for (int i = 0; i < 3; i++) {
/*     */       
/*  99 */       info.position[i] = info.position[i] - this.posChange[i] * mag;
/* 100 */       info.rotation[i] = info.rotation[i] - this.rotChange[i] * mag;
/* 101 */       info.scale[i] = info.scale[i] - this.scaleChange[i] * mag;
/*     */     } 
/* 103 */     info.opacity -= this.opacityChange * mag;
/*     */     
/* 105 */     if (info.modelCube != null) {
/*     */       
/* 107 */       info.modelCube.func_78793_a((float)info.position[0], (float)info.position[1], (float)info.position[2]);
/* 108 */       info.modelCube.field_78795_f = (float)Math.toRadians(info.rotation[0]);
/* 109 */       info.modelCube.field_78796_g = (float)Math.toRadians(info.rotation[1]);
/* 110 */       info.modelCube.field_78808_h = (float)Math.toRadians(info.rotation[2]);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public double getProgressionFactor(double progression) {
/* 116 */     if (this.progressionCurve == null)
/*     */     {
/* 118 */       return progression;
/*     */     }
/* 120 */     return this.progressionCurve.value(progression);
/*     */   }
/*     */ 
/*     */   
/*     */   public void addProgressionCoords(double x, double y) {
/* 125 */     if (this.progressionCoords == null)
/*     */     {
/* 127 */       this.progressionCoords = (ArrayList)new ArrayList<>();
/*     */     }
/* 129 */     this.progressionCoords.add(new double[] { x, y });
/*     */     
/* 131 */     createProgressionCurve();
/*     */   }
/*     */ 
/*     */   
/*     */   public void removeProgressionCoords(double x, double y) {
/* 136 */     for (int i = this.progressionCoords.size() - 1; i >= 0; i--) {
/*     */       
/* 138 */       double[] coord = this.progressionCoords.get(i);
/* 139 */       if (coord[0] == x && coord[1] == y)
/*     */       {
/* 141 */         this.progressionCoords.remove(i);
/*     */       }
/*     */     } 
/*     */     
/* 145 */     if (this.progressionCoords.isEmpty()) {
/*     */       
/* 147 */       this.progressionCoords = null;
/* 148 */       this.progressionCurve = null;
/*     */     }
/*     */     else {
/*     */       
/* 152 */       createProgressionCurve();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void moveProgressionCoords(double x, double y, double newX, double newY) {
/* 158 */     for (int i = this.progressionCoords.size() - 1; i >= 0; i--) {
/*     */       
/* 160 */       double[] coord = this.progressionCoords.get(i);
/* 161 */       if (coord[0] == x && coord[1] == y) {
/*     */         
/* 163 */         coord[0] = newX;
/* 164 */         coord[1] = newY;
/*     */       } 
/*     */     } 
/*     */     
/* 168 */     createProgressionCurve();
/*     */   }
/*     */ 
/*     */   
/*     */   public void createProgressionCurve() {
/* 173 */     if (this.progressionCoords != null) {
/*     */       
/* 175 */       double[] xes = new double[this.progressionCoords.size() + 2];
/* 176 */       double[] yes = new double[this.progressionCoords.size() + 2];
/*     */       
/* 178 */       yes[0] = 0.0D; xes[0] = 0.0D;
/* 179 */       yes[1] = 1.0D; xes[1] = 1.0D;
/*     */       
/* 181 */       for (int i = 0; i < this.progressionCoords.size(); i++) {
/*     */         
/* 183 */         xes[2 + i] = ((double[])this.progressionCoords.get(i))[0];
/* 184 */         yes[2 + i] = ((double[])this.progressionCoords.get(i))[1];
/*     */       } 
/*     */       
/* 187 */       this.progressionCurve = new PolynomialFunctionLagrangeForm(xes, yes);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public PolynomialFunctionLagrangeForm getProgressionCurve() {
/* 193 */     if (this.progressionCoords != null && this.progressionCurve == null)
/*     */     {
/* 195 */       createProgressionCurve();
/*     */     }
/* 197 */     return this.progressionCurve;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int compareTo(Object arg0) {
/* 203 */     if (arg0 instanceof AnimationComponent) {
/*     */       
/* 205 */       AnimationComponent comp = (AnimationComponent)arg0;
/* 206 */       return Integer.valueOf(this.startKey).compareTo(Integer.valueOf(comp.startKey));
/*     */     } 
/* 208 */     return 0;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/project/components/AnimationComponent.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */