/*     */ package me.ichun.mods.portalgun.client.model;
/*     */ 
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.entity.Entity;
/*     */ 
/*     */ public class ModelPortalGun
/*     */   extends ModelBase
/*     */ {
/*     */   public ModelRenderer claw2;
/*     */   public ModelRenderer claw3;
/*     */   public ModelRenderer block;
/*     */   public ModelRenderer block2;
/*     */   public ModelRenderer block3;
/*     */   public ModelRenderer block4;
/*     */   public ModelRenderer block5;
/*     */   public ModelRenderer edgeA;
/*     */   public ModelRenderer edgeB;
/*     */   public ModelRenderer edgeC;
/*     */   public ModelRenderer edgeD;
/*     */   public ModelRenderer edgeE;
/*     */   public ModelRenderer edgeF;
/*     */   public ModelRenderer edgeG;
/*     */   public ModelRenderer edgeH;
/*     */   public ModelRenderer claw1;
/*     */   public ModelRenderer claw1B;
/*     */   public ModelRenderer claw1C;
/*     */   public ModelRenderer claw1A;
/*     */   public ModelRenderer frontShell1;
/*     */   public ModelRenderer frontShell6;
/*     */   public ModelRenderer frontShell7;
/*     */   public ModelRenderer frontShell8;
/*     */   public ModelRenderer frontShell9;
/*     */   public ModelRenderer frontShell2;
/*     */   public ModelRenderer frontShell3;
/*     */   public ModelRenderer frontShell4;
/*     */   public ModelRenderer frontShell5;
/*     */   public ModelRenderer muzzle3A;
/*     */   public ModelRenderer muzzle3H;
/*     */   public ModelRenderer muzzle3G;
/*     */   public ModelRenderer muzzle3C;
/*     */   public ModelRenderer muzzle3D;
/*     */   public ModelRenderer muzzle3E;
/*     */   public ModelRenderer muzzle3F;
/*     */   public ModelRenderer muzzle3B;
/*     */   public ModelRenderer muzzle2A;
/*     */   public ModelRenderer muzzle2B;
/*     */   public ModelRenderer muzzle2C;
/*     */   public ModelRenderer muzzle2D;
/*     */   public ModelRenderer muzzle2E;
/*     */   public ModelRenderer muzzle2F;
/*     */   public ModelRenderer muzzle2G;
/*     */   public ModelRenderer muzzle2H;
/*     */   public ModelRenderer muzzle1A;
/*     */   public ModelRenderer muzzle1B;
/*     */   public ModelRenderer muzzle1C;
/*     */   public ModelRenderer muzzle1D;
/*     */   public ModelRenderer muzzle1E;
/*     */   public ModelRenderer muzzle1F;
/*     */   public ModelRenderer muzzle1G;
/*     */   public ModelRenderer muzzle1H;
/*     */   public ModelRenderer core;
/*     */   public ModelRenderer innerBlock;
/*     */   public ModelRenderer tube1;
/*     */   public ModelRenderer tube2;
/*     */   public ModelRenderer tube3;
/*     */   public ModelRenderer tube4;
/*     */   public ModelRenderer tube5;
/*     */   public ModelRenderer tube6;
/*     */   public ModelRenderer tube7;
/*     */   public ModelRenderer tube8;
/*     */   public ModelRenderer whiteBlock1;
/*     */   public ModelRenderer whiteBlock9;
/*     */   public ModelRenderer whiteBlock8;
/*     */   public ModelRenderer whiteBlock7;
/*     */   public ModelRenderer whiteBlock6;
/*     */   public ModelRenderer whiteBlock4;
/*     */   public ModelRenderer whiteBlock2;
/*     */   public ModelRenderer whiteBlock3;
/*     */   public ModelRenderer whiteBlock5;
/*     */   public ModelRenderer whiteBlock10;
/*     */   public ModelRenderer indicator;
/*     */   
/*     */   public ModelPortalGun() {
/*  86 */     this.field_78090_t = 128;
/*  87 */     this.field_78089_u = 128;
/*     */     
/*  89 */     this.claw2 = new ModelRenderer(this, 2, 16);
/*  90 */     this.claw2.func_78789_a(-0.5F, 0.0F, -1.0F, 1, 1, 2);
/*  91 */     this.claw2.func_78793_a(9.0F, 20.0F, 5.0F);
/*  92 */     setRotateAngle(this.claw2, -0.7853982F, 3.141593F, 3.141593F);
/*     */     
/*  94 */     this.claw3 = new ModelRenderer(this, 2, 16);
/*  95 */     this.claw3.func_78789_a(-0.5F, 0.0F, -1.0F, 1, 1, 2);
/*  96 */     this.claw3.func_78793_a(9.0F, 20.0F, -5.0F);
/*  97 */     setRotateAngle(this.claw3, 0.7853982F, 3.141593F, 3.141593F);
/*     */     
/*  99 */     this.block = new ModelRenderer(this, 0, 35);
/* 100 */     this.block.func_78789_a(-8.0F, -5.0F, -4.5F, 16, 10, 9);
/* 101 */     this.block.func_78793_a(-12.0F, 14.0F, 0.0F);
/*     */     
/* 103 */     this.block2 = new ModelRenderer(this, 1, 36);
/* 104 */     this.block2.func_78789_a(-8.0F, -0.5F, -4.0F, 16, 1, 8);
/* 105 */     this.block2.func_78793_a(-12.0F, 8.5F, 0.0F);
/*     */     
/* 107 */     this.block3 = new ModelRenderer(this, 2, 37);
/* 108 */     this.block3.func_78789_a(-8.0F, -0.5F, -3.5F, 16, 1, 7);
/* 109 */     this.block3.func_78793_a(-12.0F, 19.5F, 0.0F);
/*     */     
/* 111 */     this.block4 = new ModelRenderer(this, 3, 38);
/* 112 */     this.block4.func_78789_a(-8.0F, -0.5F, -3.0F, 16, 1, 6);
/* 113 */     this.block4.func_78793_a(-12.0F, 7.5F, 0.0F);
/*     */     
/* 115 */     this.block5 = new ModelRenderer(this, 3, 38);
/* 116 */     this.block5.func_78789_a(-8.0F, -0.5F, -3.0F, 16, 1, 6);
/* 117 */     this.block5.func_78793_a(-12.0F, 20.5F, 0.0F);
/*     */     
/* 119 */     this.edgeA = new ModelRenderer(this, 0, 14);
/* 120 */     this.edgeA.func_78789_a(-1.0F, 0.0F, -3.5F, 2, 1, 4);
/* 121 */     this.edgeA.func_78793_a(-3.0F, 10.15F, 1.5F);
/*     */     
/* 123 */     this.edgeB = new ModelRenderer(this, 1, 15);
/* 124 */     this.edgeB.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 125 */     this.edgeB.func_78793_a(-3.0F, 10.5F, -1.5F);
/* 126 */     setRotateAngle(this.edgeB, 0.7853982F, 0.0F, 0.0F);
/*     */     
/* 128 */     this.edgeC = new ModelRenderer(this, 1, 15);
/* 129 */     this.edgeC.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 130 */     this.edgeC.func_78793_a(-3.000002F, 12.62132F, -3.621318F);
/* 131 */     setRotateAngle(this.edgeC, 1.570796F, 0.0F, 0.0F);
/*     */     
/* 133 */     this.edgeD = new ModelRenderer(this, 1, 15);
/* 134 */     this.edgeD.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 135 */     this.edgeD.func_78793_a(-3.0F, 15.62132F, -3.621317F);
/* 136 */     setRotateAngle(this.edgeD, 0.7853983F, -3.141593F, -3.141593F);
/*     */     
/* 138 */     this.edgeE = new ModelRenderer(this, 1, 15);
/* 139 */     this.edgeE.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 140 */     this.edgeE.func_78793_a(-3.0F, 17.74264F, -1.499998F);
/* 141 */     setRotateAngle(this.edgeE, -2.642684E-7F, -3.141593F, -3.141593F);
/*     */     
/* 143 */     this.edgeF = new ModelRenderer(this, 1, 15);
/* 144 */     this.edgeF.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 145 */     this.edgeF.func_78793_a(-3.000002F, 17.74264F, 1.500001F);
/* 146 */     setRotateAngle(this.edgeF, -0.7853986F, -3.141593F, -3.141593F);
/*     */     
/* 148 */     this.edgeG = new ModelRenderer(this, 1, 15);
/* 149 */     this.edgeG.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 150 */     this.edgeG.func_78793_a(-3.0F, 15.62132F, 3.621321F);
/* 151 */     setRotateAngle(this.edgeG, -1.570796F, 0.0F, 0.0F);
/*     */     
/* 153 */     this.edgeH = new ModelRenderer(this, 1, 15);
/* 154 */     this.edgeH.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 155 */     this.edgeH.func_78793_a(-2.999998F, 12.62132F, 3.621319F);
/* 156 */     setRotateAngle(this.edgeH, -0.7853976F, 0.0F, 0.0F);
/*     */     
/* 158 */     this.claw1 = new ModelRenderer(this, 2, 16);
/* 159 */     this.claw1.func_78789_a(-0.5F, 0.0F, -2.5F, 1, 1, 2);
/* 160 */     this.claw1.func_78793_a(9.0F, 9.0F, 1.5F);
/*     */     
/* 162 */     this.claw1A = new ModelRenderer(this, 15, 10);
/* 163 */     this.claw1A.func_78789_a(-0.5F, -6.5F, -0.5F, 1, 6, 1);
/* 164 */     this.claw1A.func_78793_a(9.0F, 9.5F, 0.0F);
/* 165 */     setRotateAngle(this.claw1A, 0.0F, 0.0F, 0.6981316F);
/*     */     
/* 167 */     this.claw1B = new ModelRenderer(this, 15, 10);
/* 168 */     this.claw1B.func_78790_a(-0.5F, -7.5F, -0.5F, 1, 8, 1, 0.0F);
/* 169 */     this.claw1B.func_78793_a(0.0F, -6.5F, 0.0F);
/* 170 */     setRotateAngle(this.claw1B, 0.0F, 0.0F, 0.87266463F);
/* 171 */     this.claw1A.func_78792_a(this.claw1B);
/*     */     
/* 173 */     this.claw1C = new ModelRenderer(this, 13, 12);
/* 174 */     this.claw1C.func_78790_a(-0.5F, -2.5F, -1.0F, 1, 3, 2, 0.0F);
/* 175 */     this.claw1C.func_78793_a(0.0F, -7.5F, 0.0F);
/* 176 */     setRotateAngle(this.claw1C, 0.0F, 0.0F, 0.6981317F);
/* 177 */     this.claw1B.func_78792_a(this.claw1C);
/*     */     
/* 179 */     this.frontShell1 = new ModelRenderer(this, 0, 21);
/* 180 */     this.frontShell1.func_78789_a(-6.0F, -1.0F, -2.5F, 12, 1, 5);
/* 181 */     this.frontShell1.func_78793_a(8.0F, 20.0F, 0.0F);
/* 182 */     setRotateAngle(this.frontShell1, 0.0F, 0.0F, -3.141593F);
/*     */     
/* 184 */     this.frontShell6 = new ModelRenderer(this, 0, 21);
/* 185 */     this.frontShell6.func_78789_a(-6.0F, -1.0F, 0.0F, 12, 1, 5);
/* 186 */     this.frontShell6.func_78793_a(8.0F, 21.0F, -2.5F);
/* 187 */     setRotateAngle(this.frontShell6, 0.7853979F, 3.141593F, -1.236345E-7F);
/*     */     
/* 189 */     this.frontShell7 = new ModelRenderer(this, 2, 24);
/* 190 */     this.frontShell7.func_78789_a(-5.0F, -1.0F, 0.0F, 10, 1, 2);
/* 191 */     this.frontShell7.func_78793_a(8.0F, 17.46447F, -6.035534F);
/* 192 */     setRotateAngle(this.frontShell7, 1.570796F, 3.141593F, 0.0F);
/*     */     
/* 194 */     this.frontShell8 = new ModelRenderer(this, 3, 25);
/* 195 */     this.frontShell8.func_78789_a(-4.0F, -1.0F, 0.0F, 8, 1, 1);
/* 196 */     this.frontShell8.func_78793_a(8.0F, 15.46447F, -6.035534F);
/* 197 */     setRotateAngle(this.frontShell8, 1.570796F, 3.141593F, 0.0F);
/*     */     
/* 199 */     this.frontShell9 = new ModelRenderer(this, 3, 25);
/* 200 */     this.frontShell9.func_78789_a(-3.0F, -1.0F, 0.0F, 6, 1, 1);
/* 201 */     this.frontShell9.func_78793_a(7.999999F, 14.46447F, -6.035534F);
/* 202 */     setRotateAngle(this.frontShell9, 1.570796F, 3.141593F, 0.0F);
/*     */     
/* 204 */     this.frontShell2 = new ModelRenderer(this, 0, 27);
/* 205 */     this.frontShell2.func_78789_a(-6.0F, -1.0F, 0.0F, 12, 1, 5);
/* 206 */     this.frontShell2.func_78793_a(8.0F, 21.0F, 2.5F);
/* 207 */     setRotateAngle(this.frontShell2, -5.497787F, -4.04601E-16F, 9.741252E-16F);
/*     */     
/* 209 */     this.frontShell3 = new ModelRenderer(this, 2, 24);
/* 210 */     this.frontShell3.func_78789_a(-5.0F, -1.0F, 0.0F, 10, 1, 2);
/* 211 */     this.frontShell3.func_78793_a(8.0F, 17.46447F, 6.035533F);
/* 212 */     setRotateAngle(this.frontShell3, 1.570796F, 6.283185F, 0.0F);
/*     */     
/* 214 */     this.frontShell4 = new ModelRenderer(this, 3, 25);
/* 215 */     this.frontShell4.func_78789_a(-4.0F, -1.0F, 0.0F, 8, 1, 1);
/* 216 */     this.frontShell4.func_78793_a(8.0F, 15.46447F, 6.035533F);
/* 217 */     setRotateAngle(this.frontShell4, 1.570796F, -6.283185F, 0.0F);
/*     */     
/* 219 */     this.frontShell5 = new ModelRenderer(this, 3, 25);
/* 220 */     this.frontShell5.func_78789_a(-3.0F, -1.0F, 0.0F, 6, 1, 1);
/* 221 */     this.frontShell5.func_78793_a(8.000001F, 14.46447F, 6.035532F);
/* 222 */     setRotateAngle(this.frontShell5, 1.570796F, -6.283185F, 0.0F);
/*     */     
/* 224 */     this.muzzle3A = new ModelRenderer(this, 0, 14);
/* 225 */     this.muzzle3A.func_78789_a(-1.0F, 0.0F, -3.5F, 2, 1, 4);
/* 226 */     this.muzzle3A.func_78793_a(9.0F, 9.5F, 1.5F);
/*     */     
/* 228 */     this.muzzle3H = new ModelRenderer(this, 0, 14);
/* 229 */     this.muzzle3H.func_78789_a(-1.0F, -1.0F, -3.5F, 2, 1, 4);
/* 230 */     this.muzzle3H.func_78793_a(9.000002F, 12.62132F, 3.621319F);
/* 231 */     setRotateAngle(this.muzzle3H, -0.7853973F, 0.0F, 0.0F);
/*     */     
/* 233 */     this.muzzle3G = new ModelRenderer(this, 0, 14);
/* 234 */     this.muzzle3G.func_78789_a(-8.0F, -1.0F, -3.5F, 16, 1, 4);
/* 235 */     this.muzzle3G.func_78793_a(2.0F, 15.62132F, 3.621321F);
/* 236 */     setRotateAngle(this.muzzle3G, -1.570796F, 0.0F, 0.0F);
/*     */     
/* 238 */     this.muzzle3C = new ModelRenderer(this, 0, 14);
/* 239 */     this.muzzle3C.func_78789_a(-8.0F, -1.0F, -3.5F, 16, 1, 4);
/* 240 */     this.muzzle3C.func_78793_a(2.0F, 12.62133F, -3.621317F);
/* 241 */     setRotateAngle(this.muzzle3C, 1.570796F, 0.0F, 0.0F);
/*     */     
/* 243 */     this.muzzle3D = new ModelRenderer(this, 0, 14);
/* 244 */     this.muzzle3D.func_78789_a(-8.0F, -1.0F, -3.5F, 16, 1, 4);
/* 245 */     this.muzzle3D.func_78793_a(2.000002F, 15.62133F, -3.621318F);
/* 246 */     setRotateAngle(this.muzzle3D, 0.7853978F, -3.141593F, -3.141593F);
/*     */     
/* 248 */     this.muzzle3E = new ModelRenderer(this, 0, 14);
/* 249 */     this.muzzle3E.func_78789_a(-8.0F, -1.0F, -3.5F, 16, 1, 4);
/* 250 */     this.muzzle3E.func_78793_a(2.0F, 17.74265F, -1.5F);
/* 251 */     setRotateAngle(this.muzzle3E, -1.685874E-7F, -3.141593F, -3.141593F);
/*     */     
/* 253 */     this.muzzle3F = new ModelRenderer(this, 0, 14);
/* 254 */     this.muzzle3F.func_78789_a(-8.0F, -1.0F, -3.5F, 16, 1, 4);
/* 255 */     this.muzzle3F.func_78793_a(2.0F, 17.74265F, 1.5F);
/* 256 */     setRotateAngle(this.muzzle3F, -0.7853987F, -3.141593F, -3.141593F);
/*     */     
/* 258 */     this.muzzle3B = new ModelRenderer(this, 0, 14);
/* 259 */     this.muzzle3B.func_78789_a(-1.0F, -1.0F, -3.5F, 2, 1, 4);
/* 260 */     this.muzzle3B.func_78793_a(9.0F, 10.5F, -1.5F);
/* 261 */     setRotateAngle(this.muzzle3B, 0.7853982F, 0.0F, 0.0F);
/*     */     
/* 263 */     this.muzzle2A = new ModelRenderer(this, 1, 15);
/* 264 */     this.muzzle2A.func_78789_a(-1.0F, 0.0F, -3.0F, 2, 1, 3);
/* 265 */     this.muzzle2A.func_78793_a(11.0F, 10.0F, 1.5F);
/*     */     
/* 267 */     this.muzzle2B = new ModelRenderer(this, 1, 15);
/* 268 */     this.muzzle2B.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 269 */     this.muzzle2B.func_78793_a(11.0F, 10.5F, -1.5F);
/* 270 */     setRotateAngle(this.muzzle2B, 0.7853982F, 0.0F, 0.0F);
/*     */     
/* 272 */     this.muzzle2C = new ModelRenderer(this, 1, 15);
/* 273 */     this.muzzle2C.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 274 */     this.muzzle2C.func_78793_a(11.0F, 12.62132F, -3.621318F);
/* 275 */     setRotateAngle(this.muzzle2C, 1.570796F, 0.0F, 0.0F);
/*     */     
/* 277 */     this.muzzle2D = new ModelRenderer(this, 1, 15);
/* 278 */     this.muzzle2D.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 279 */     this.muzzle2D.func_78793_a(11.0F, 15.62132F, -3.621317F);
/* 280 */     setRotateAngle(this.muzzle2D, 0.7853983F, -3.141593F, -3.141593F);
/*     */     
/* 282 */     this.muzzle2E = new ModelRenderer(this, 1, 15);
/* 283 */     this.muzzle2E.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 284 */     this.muzzle2E.func_78793_a(11.0F, 17.74264F, -1.499998F);
/* 285 */     setRotateAngle(this.muzzle2E, -2.642684E-7F, -3.141593F, -3.141593F);
/*     */     
/* 287 */     this.muzzle2F = new ModelRenderer(this, 1, 15);
/* 288 */     this.muzzle2F.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 289 */     this.muzzle2F.func_78793_a(11.0F, 17.74264F, 1.500001F);
/* 290 */     setRotateAngle(this.muzzle2F, -0.7853986F, -3.141593F, -3.141593F);
/*     */     
/* 292 */     this.muzzle2G = new ModelRenderer(this, 1, 15);
/* 293 */     this.muzzle2G.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 294 */     this.muzzle2G.func_78793_a(11.0F, 15.62132F, 3.621321F);
/* 295 */     setRotateAngle(this.muzzle2G, -1.570796F, 0.0F, 0.0F);
/*     */     
/* 297 */     this.muzzle2H = new ModelRenderer(this, 1, 15);
/* 298 */     this.muzzle2H.func_78789_a(-1.0F, -0.5F, -3.0F, 2, 1, 3);
/* 299 */     this.muzzle2H.func_78793_a(11.0F, 12.62132F, 3.621319F);
/* 300 */     setRotateAngle(this.muzzle2H, -0.7853976F, 0.0F, 0.0F);
/*     */     
/* 302 */     this.muzzle1A = new ModelRenderer(this, 0, 10);
/* 303 */     this.muzzle1A.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 304 */     this.muzzle1A.func_78793_a(12.5F, 10.5F, 1.5F);
/*     */     
/* 306 */     this.muzzle1B = new ModelRenderer(this, 0, 10);
/* 307 */     this.muzzle1B.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 308 */     this.muzzle1B.func_78793_a(12.5F, 10.5F, -1.5F);
/* 309 */     setRotateAngle(this.muzzle1B, 0.7853982F, 0.0F, 0.0F);
/*     */     
/* 311 */     this.muzzle1C = new ModelRenderer(this, 0, 10);
/* 312 */     this.muzzle1C.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 313 */     this.muzzle1C.func_78793_a(12.5F, 12.62132F, -3.62132F);
/* 314 */     setRotateAngle(this.muzzle1C, 1.570796F, 0.0F, 0.0F);
/*     */     
/* 316 */     this.muzzle1D = new ModelRenderer(this, 0, 10);
/* 317 */     this.muzzle1D.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 318 */     this.muzzle1D.func_78793_a(12.5F, 15.62132F, -3.62132F);
/* 319 */     setRotateAngle(this.muzzle1D, 0.7853979F, -3.141593F, -3.141593F);
/*     */     
/* 321 */     this.muzzle1E = new ModelRenderer(this, 0, 10);
/* 322 */     this.muzzle1E.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 323 */     this.muzzle1E.func_78793_a(12.5F, 17.74264F, -1.499999F);
/* 324 */     setRotateAngle(this.muzzle1E, -3.20957E-7F, -3.141593F, -3.141593F);
/*     */     
/* 326 */     this.muzzle1F = new ModelRenderer(this, 0, 10);
/* 327 */     this.muzzle1F.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 328 */     this.muzzle1F.func_78793_a(12.5F, 17.74264F, 1.500001F);
/* 329 */     setRotateAngle(this.muzzle1F, -0.7853984F, -3.141593F, -3.141593F);
/*     */     
/* 331 */     this.muzzle1G = new ModelRenderer(this, 0, 10);
/* 332 */     this.muzzle1G.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 333 */     this.muzzle1G.func_78793_a(12.5F, 15.62132F, 3.62132F);
/* 334 */     setRotateAngle(this.muzzle1G, -1.570796F, -6.283185F, 0.0F);
/*     */     
/* 336 */     this.muzzle1H = new ModelRenderer(this, 0, 10);
/* 337 */     this.muzzle1H.func_78789_a(-4.5F, 0.0F, -3.0F, 9, 1, 3);
/* 338 */     this.muzzle1H.func_78793_a(12.5F, 12.62132F, 3.621318F);
/* 339 */     setRotateAngle(this.muzzle1H, -0.7853974F, 0.0F, 0.0F);
/*     */     
/* 341 */     this.core = new ModelRenderer(this, 0, 0);
/* 342 */     this.core.func_78789_a(-7.0F, -1.5F, -1.5F, 18, 3, 3);
/* 343 */     this.core.func_78793_a(1.0F, 14.0F, 0.0F);
/*     */     
/* 345 */     this.innerBlock = new ModelRenderer(this, 3, 38);
/* 346 */     this.innerBlock.func_78789_a(-4.5F, 0.0F, -3.0F, 2, 5, 6);
/* 347 */     this.innerBlock.func_78793_a(13.5F, 11.6F, 0.0F);
/*     */     
/* 349 */     this.tube1 = new ModelRenderer(this, 0, 6);
/* 350 */     this.tube1.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 351 */     this.tube1.func_78793_a(1.0F, 10.5F, 1.5F);
/*     */     
/* 353 */     this.tube2 = new ModelRenderer(this, 0, 6);
/* 354 */     this.tube2.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 355 */     this.tube2.func_78793_a(1.0F, 10.5F, -1.5F);
/* 356 */     setRotateAngle(this.tube2, 0.7853982F, 0.0F, 0.0F);
/*     */     
/* 358 */     this.tube3 = new ModelRenderer(this, 0, 6);
/* 359 */     this.tube3.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 360 */     this.tube3.func_78793_a(1.0F, 12.62132F, -3.62132F);
/* 361 */     setRotateAngle(this.tube3, 1.570796F, 0.0F, 0.0F);
/*     */     
/* 363 */     this.tube4 = new ModelRenderer(this, 0, 6);
/* 364 */     this.tube4.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 365 */     this.tube4.func_78793_a(1.0F, 15.62132F, -3.62132F);
/* 366 */     setRotateAngle(this.tube4, 0.7853979F, -3.141593F, -3.141593F);
/*     */     
/* 368 */     this.tube5 = new ModelRenderer(this, 0, 6);
/* 369 */     this.tube5.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 370 */     this.tube5.func_78793_a(1.0F, 17.74264F, -1.499999F);
/* 371 */     setRotateAngle(this.tube5, -3.20957E-7F, -3.141593F, -3.141593F);
/*     */     
/* 373 */     this.tube6 = new ModelRenderer(this, 0, 6);
/* 374 */     this.tube6.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 375 */     this.tube6.func_78793_a(1.0F, 17.74264F, 1.500001F);
/* 376 */     setRotateAngle(this.tube6, -0.7853984F, -3.141593F, -3.141593F);
/*     */     
/* 378 */     this.tube7 = new ModelRenderer(this, 0, 6);
/* 379 */     this.tube7.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 380 */     this.tube7.func_78793_a(1.0F, 15.62132F, 3.62132F);
/* 381 */     setRotateAngle(this.tube7, -1.570796F, -6.283185F, 0.0F);
/*     */     
/* 383 */     this.tube8 = new ModelRenderer(this, 0, 6);
/* 384 */     this.tube8.func_78789_a(-7.0F, 0.0F, -3.0F, 14, 1, 3);
/* 385 */     this.tube8.func_78793_a(1.0F, 12.62132F, 3.621318F);
/* 386 */     setRotateAngle(this.tube8, -0.7853974F, 0.0F, 0.0F);
/*     */     
/* 388 */     this.whiteBlock1 = new ModelRenderer(this, 44, 3);
/* 389 */     this.whiteBlock1.func_78789_a(-8.0F, -3.5F, -6.5F, 16, 7, 13);
/* 390 */     this.whiteBlock1.func_78793_a(-13.0F, 12.45F, 0.0F);
/*     */     
/* 392 */     this.whiteBlock9 = new ModelRenderer(this, 89, 1);
/* 393 */     this.whiteBlock9.func_78789_a(-0.5F, -0.5F, -4.5F, 1, 1, 9);
/* 394 */     this.whiteBlock9.func_78793_a(-21.5F, 8.45F, 0.0F);
/*     */     
/* 396 */     this.whiteBlock8 = new ModelRenderer(this, 98, 28);
/* 397 */     this.whiteBlock8.func_78789_a(-0.5F, -3.5F, -4.5F, 1, 7, 9);
/* 398 */     this.whiteBlock8.func_78793_a(-22.5F, 12.45F, 0.0F);
/*     */     
/* 400 */     this.whiteBlock7 = new ModelRenderer(this, 103, 7);
/* 401 */     this.whiteBlock7.func_78789_a(-0.5F, -4.0F, -5.5F, 1, 8, 11);
/* 402 */     this.whiteBlock7.func_78793_a(-21.5F, 12.95F, 0.0F);
/*     */     
/* 404 */     this.whiteBlock6 = new ModelRenderer(this, 50, 37);
/* 405 */     this.whiteBlock6.func_78789_a(-8.0F, -0.5F, -3.5F, 16, 1, 7);
/* 406 */     this.whiteBlock6.func_78793_a(-13.0F, 6.450001F, 0.0F);
/*     */     
/* 408 */     this.whiteBlock4 = new ModelRenderer(this, 49, 45);
/* 409 */     this.whiteBlock4.func_78789_a(-8.0F, -0.5F, -4.5F, 16, 1, 9);
/* 410 */     this.whiteBlock4.func_78793_a(-13.0F, 7.450001F, 0.0F);
/*     */     
/* 412 */     this.whiteBlock2 = new ModelRenderer(this, 46, 13);
/* 413 */     this.whiteBlock2.func_78789_a(-8.0F, -0.5F, -5.5F, 16, 1, 11);
/* 414 */     this.whiteBlock2.func_78793_a(-13.0F, 8.45F, 0.0F);
/*     */     
/* 416 */     this.whiteBlock3 = new ModelRenderer(this, 44, 3);
/* 417 */     this.whiteBlock3.func_78789_a(-7.0F, -0.5F, -6.5F, 14, 1, 13);
/* 418 */     this.whiteBlock3.func_78793_a(-14.0F, 16.45F, 0.0F);
/*     */     
/* 420 */     this.whiteBlock5 = new ModelRenderer(this, 49, 55);
/* 421 */     this.whiteBlock5.func_78789_a(-6.0F, -0.5F, -6.5F, 12, 1, 13);
/* 422 */     this.whiteBlock5.func_78793_a(-15.0F, 17.45F, 0.0F);
/*     */     
/* 424 */     this.whiteBlock10 = new ModelRenderer(this, 44, 3);
/* 425 */     this.whiteBlock10.func_78789_a(-4.5F, -0.5F, -6.5F, 9, 1, 13);
/* 426 */     this.whiteBlock10.func_78793_a(-15.0F, 18.45F, 0.0F);
/*     */     
/* 428 */     this.indicator = new ModelRenderer(this, 56, 32);
/* 429 */     this.indicator.func_78789_a(-1.0F, -0.5F, -1.0F, 2, 1, 2);
/* 430 */     this.indicator.func_78793_a(-10.84F, 6.35F, 0.0F);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_78088_a(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {}
/*     */ 
/*     */   
/*     */   public void renderBase(float f5) {
/* 439 */     this.block.func_78791_b(f5);
/* 440 */     this.block2.func_78791_b(f5);
/* 441 */     this.block3.func_78791_b(f5);
/* 442 */     this.block4.func_78791_b(f5);
/* 443 */     this.block5.func_78791_b(f5);
/*     */     
/* 445 */     this.whiteBlock1.func_78791_b(f5);
/* 446 */     this.whiteBlock9.func_78791_b(f5);
/* 447 */     this.whiteBlock8.func_78791_b(f5);
/* 448 */     this.whiteBlock7.func_78791_b(f5);
/* 449 */     this.whiteBlock6.func_78791_b(f5);
/* 450 */     this.whiteBlock4.func_78791_b(f5);
/* 451 */     this.whiteBlock2.func_78791_b(f5);
/* 452 */     this.whiteBlock3.func_78791_b(f5);
/* 453 */     this.whiteBlock5.func_78791_b(f5);
/* 454 */     this.whiteBlock10.func_78791_b(f5);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderBarrel(float f5) {
/* 460 */     this.claw2.func_78791_b(f5);
/* 461 */     this.claw3.func_78791_b(f5);
/*     */     
/* 463 */     this.edgeA.func_78791_b(f5);
/* 464 */     this.edgeB.func_78791_b(f5);
/* 465 */     this.edgeC.func_78791_b(f5);
/* 466 */     this.edgeD.func_78791_b(f5);
/* 467 */     this.edgeE.func_78791_b(f5);
/* 468 */     this.edgeF.func_78791_b(f5);
/* 469 */     this.edgeG.func_78791_b(f5);
/* 470 */     this.edgeH.func_78791_b(f5);
/*     */     
/* 472 */     this.innerBlock.func_78791_b(f5);
/*     */     
/* 474 */     this.claw1.func_78791_b(f5);
/*     */     
/* 476 */     this.frontShell1.func_78791_b(f5);
/* 477 */     this.frontShell6.func_78791_b(f5);
/* 478 */     this.frontShell7.func_78791_b(f5);
/* 479 */     this.frontShell8.func_78791_b(f5);
/* 480 */     this.frontShell9.func_78791_b(f5);
/* 481 */     this.frontShell2.func_78791_b(f5);
/* 482 */     this.frontShell3.func_78791_b(f5);
/* 483 */     this.frontShell4.func_78791_b(f5);
/* 484 */     this.frontShell5.func_78791_b(f5);
/*     */     
/* 486 */     this.muzzle3A.func_78791_b(f5);
/* 487 */     this.muzzle3H.func_78791_b(f5);
/* 488 */     this.muzzle3G.func_78791_b(f5);
/* 489 */     this.muzzle3C.func_78791_b(f5);
/* 490 */     this.muzzle3D.func_78791_b(f5);
/* 491 */     this.muzzle3E.func_78791_b(f5);
/* 492 */     this.muzzle3F.func_78791_b(f5);
/* 493 */     this.muzzle3B.func_78791_b(f5);
/* 494 */     this.muzzle2A.func_78791_b(f5);
/* 495 */     this.muzzle2B.func_78791_b(f5);
/* 496 */     this.muzzle2C.func_78791_b(f5);
/* 497 */     this.muzzle2D.func_78791_b(f5);
/* 498 */     this.muzzle2E.func_78791_b(f5);
/* 499 */     this.muzzle2F.func_78791_b(f5);
/* 500 */     this.muzzle2G.func_78791_b(f5);
/* 501 */     this.muzzle2H.func_78791_b(f5);
/* 502 */     this.muzzle1A.func_78791_b(f5);
/* 503 */     this.muzzle1B.func_78791_b(f5);
/* 504 */     this.muzzle1C.func_78791_b(f5);
/* 505 */     this.muzzle1D.func_78791_b(f5);
/* 506 */     this.muzzle1E.func_78791_b(f5);
/* 507 */     this.muzzle1F.func_78791_b(f5);
/* 508 */     this.muzzle1G.func_78791_b(f5);
/* 509 */     this.muzzle1H.func_78791_b(f5);
/*     */     
/* 511 */     this.tube3.func_78791_b(f5);
/* 512 */     this.tube4.func_78791_b(f5);
/* 513 */     this.tube5.func_78791_b(f5);
/* 514 */     this.tube6.func_78791_b(f5);
/* 515 */     this.tube7.func_78791_b(f5);
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderCore(float f5) {
/* 520 */     GlStateManager.func_179094_E();
/* 521 */     GlStateManager.func_179109_b(0.6875F, 0.875F, 0.0F);
/* 522 */     GlStateManager.func_179152_a(0.99F, 0.7F, 0.7F);
/* 523 */     GlStateManager.func_179109_b(-0.6875F, -0.875F, 0.0F);
/* 524 */     this.core.func_78791_b(f5);
/* 525 */     GlStateManager.func_179121_F();
/* 526 */     this.core.func_78791_b(f5);
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderIndicator(float f5) {
/* 531 */     GlStateManager.func_179094_E();
/* 532 */     GlStateManager.func_179109_b(-0.6775F, 0.396875F, 0.0F);
/* 533 */     GlStateManager.func_179152_a(0.8F, 0.99F, 0.8F);
/* 534 */     GlStateManager.func_179109_b(0.6775F, -0.396875F, 0.0F);
/* 535 */     this.indicator.func_78791_b(f5);
/* 536 */     GlStateManager.func_179121_F();
/* 537 */     this.indicator.func_78791_b(f5);
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderClaw(float prog, boolean firingPortal, float f5) {
/* 542 */     this.claw1A.field_78808_h = 0.6981316F + -0.3F * (firingPortal ? -prog : prog);
/* 543 */     this.claw1B.field_78808_h = 0.87266463F + -0.15F * prog;
/* 544 */     this.claw1C.field_78808_h = 0.6981317F + 0.9F * prog;
/*     */     
/* 546 */     this.claw1A.func_78785_a(f5);
/* 547 */     GlStateManager.func_179094_E();
/* 548 */     GlStateManager.func_179109_b(0.0F, 0.96875F, 0.0F);
/* 549 */     GlStateManager.func_179114_b(135.0F, 1.0F, 0.0F, 0.0F);
/* 550 */     GlStateManager.func_179109_b(0.0F, -0.96875F, 0.0F);
/* 551 */     this.claw1A.func_78785_a(f5);
/* 552 */     GlStateManager.func_179121_F();
/* 553 */     GlStateManager.func_179094_E();
/* 554 */     GlStateManager.func_179109_b(0.0F, 0.96875F, 0.0F);
/* 555 */     GlStateManager.func_179114_b(-135.0F, 1.0F, 0.0F, 0.0F);
/* 556 */     GlStateManager.func_179109_b(0.0F, -0.96875F, 0.0F);
/* 557 */     this.claw1A.func_78785_a(f5);
/* 558 */     GlStateManager.func_179121_F();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderTube(float f5) {
/* 564 */     this.tube1.func_78791_b(f5);
/* 565 */     this.tube2.func_78791_b(f5);
/* 566 */     this.tube8.func_78791_b(f5);
/*     */   }
/*     */   
/*     */   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
/* 570 */     modelRenderer.field_78795_f = x;
/* 571 */     modelRenderer.field_78796_g = y;
/* 572 */     modelRenderer.field_78808_h = z;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/model/ModelPortalGun.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */