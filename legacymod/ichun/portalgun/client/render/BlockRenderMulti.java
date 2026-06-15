/*     */ package portalgun.client.render;
/*     */ 
/*     */ import amj;
/*     */ import anq;
/*     */ import bao;
/*     */ import baq;
/*     */ import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityAFP;
/*     */ import portalgun.common.tileentity.TileEntityCubeDeployer;
/*     */ import portalgun.common.tileentity.TileEntityEEI;
/*     */ import portalgun.common.tileentity.TileEntityHEP;
/*     */ import yf;
/*     */ 
/*     */ public class BlockRenderMulti implements ISimpleBlockRenderingHandler {
/*     */   public void renderInventoryBlock(amj block, int metadata, int modelID, baq renderer) {}
/*     */   
/*     */   public boolean renderWorldBlock(yf world, int x, int y, int z, amj block, int modelId, baq renderer) {
/*  20 */     return renderMultiBlock(renderer, world, x, y, z, block);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean renderMultiBlock(baq renderblocks, yf iblockaccess, int i, int j, int k, amj block) {
/*  25 */     int meta = iblockaccess.h(i, j, k);
/*  26 */     anq te = iblockaccess.q(i, j, k);
/*  27 */     bao tessellator = bao.a;
/*     */     
/*  29 */     switch (meta) {
/*     */ 
/*     */       
/*     */       case 15:
/*  33 */         if (te != null && te instanceof TileEntityAFP) {
/*     */           
/*  35 */           TileEntityAFP afp = (TileEntityAFP)te;
/*  36 */           double posX = afp.l;
/*  37 */           double posY = afp.m;
/*  38 */           double posZ = afp.n;
/*     */           
/*  40 */           int l = afp.top ? 11 : 10;
/*     */           
/*  42 */           if (afp.needsPower && !afp.isPowered() && afp.pair != null && !afp.pair.isPowered())
/*     */           {
/*  44 */             l += 3;
/*     */           }
/*     */           
/*  47 */           if (renderblocks.d >= 0)
/*     */           {
/*  49 */             l = renderblocks.d;
/*     */           }
/*  51 */           tessellator.c(block.e(iblockaccess, i, j, k));
/*  52 */           float f = 1.0F;
/*  53 */           tessellator.a(f, f, f);
/*  54 */           int i1 = (l & 0xF) << 4;
/*  55 */           int j1 = l & 0xF0;
/*     */           
/*  57 */           double d = (i1 / 256.0F);
/*  58 */           double d1 = ((i1 + 15.99F) / 256.0F);
/*  59 */           double d2 = (j1 / 256.0F);
/*  60 */           double d3 = ((j1 + 15.99F) / 256.0F);
/*     */           
/*  62 */           if (afp.pair != null && afp.set == 2 && ((afp.top && afp.pair.m > afp.m) || (!afp.top && afp.pair.m < afp.m))) {
/*     */             
/*  64 */             d = ((i1 + 15.99F) / 256.0F);
/*  65 */             d1 = (i1 / 256.0F);
/*  66 */             d2 = ((j1 + 15.99F) / 256.0F);
/*  67 */             d3 = (j1 / 256.0F);
/*     */           } 
/*     */           
/*  70 */           float f1 = (i + 0);
/*  71 */           float f2 = (i + 1);
/*  72 */           float f3 = (j + 0);
/*  73 */           float f4 = (j + 1);
/*  74 */           float f5 = (k + 0);
/*  75 */           float f6 = (k + 1);
/*     */           
/*  77 */           float f7 = 0.025F;
/*  78 */           float f8 = 0.975F;
/*     */           
/*  80 */           if (afp.launchingTimer > 0) {
/*     */             
/*  82 */             if (afp.top) {
/*     */               
/*  84 */               int l1 = 12;
/*  85 */               int i2 = (l1 & 0xF) << 4;
/*  86 */               int j2 = l1 & 0xF0;
/*     */               
/*  88 */               double d4 = (i2 / 256.0F);
/*  89 */               double d5 = ((i2 + 15.99F) / 256.0F);
/*  90 */               double d6 = (j2 / 256.0F);
/*  91 */               double d7 = ((j2 + 15.99F) / 256.0F);
/*     */               
/*  93 */               float f9 = 0.25F;
/*     */               
/*  95 */               if (afp.set == 0 || afp.set == 1) {
/*     */                 
/*  97 */                 float f10 = (afp.set == 0) ? 0.025F : 0.0F;
/*  98 */                 float f11 = (afp.set == 0) ? 0.0F : -0.025F;
/*     */                 
/* 100 */                 tessellator.a(f2, (f3 + f10), (f5 + f9), d5, d6);
/* 101 */                 tessellator.a(f2, (f4 + f11), (f5 + f9), d5, d7);
/* 102 */                 tessellator.a(f1, (f4 + f11), (f5 + f9), d4, d7);
/* 103 */                 tessellator.a(f1, (f3 + f10), (f5 + f9), d4, d6);
/*     */                 
/* 105 */                 tessellator.a((f1 + f9), (f3 + f10), f6, d5, d6);
/* 106 */                 tessellator.a((f1 + f9), (f4 + f11), f6, d5, d7);
/* 107 */                 tessellator.a((f1 + f9), (f4 + f11), f5, d4, d7);
/* 108 */                 tessellator.a((f1 + f9), (f3 + f10), f5, d4, d6);
/*     */                 
/* 110 */                 tessellator.a(f2, (f3 + f10), (f6 - f9), d5, d6);
/* 111 */                 tessellator.a(f2, (f4 + f11), (f6 - f9), d5, d7);
/* 112 */                 tessellator.a(f1, (f4 + f11), (f6 - f9), d4, d7);
/* 113 */                 tessellator.a(f1, (f3 + f10), (f6 - f9), d4, d6);
/*     */                 
/* 115 */                 tessellator.a((f2 - f9), (f3 + f10), f6, d5, d6);
/* 116 */                 tessellator.a((f2 - f9), (f4 + f11), f6, d5, d7);
/* 117 */                 tessellator.a((f2 - f9), (f4 + f11), f5, d4, d7);
/* 118 */                 tessellator.a((f2 - f9), (f3 + f10), f5, d4, d6);
/*     */ 
/*     */               
/*     */               }
/* 122 */               else if (afp.type == 1 || afp.type == 3) {
/*     */                 
/* 124 */                 float f10 = (afp.type == 3) ? 0.025F : 0.0F;
/* 125 */                 float f11 = (afp.type == 3) ? 0.0F : -0.025F;
/*     */                 
/* 127 */                 tessellator.a((f1 + f9), f3, (f5 + f10), d5, d6);
/* 128 */                 tessellator.a((f1 + f9), f4, (f5 + f10), d4, d6);
/* 129 */                 tessellator.a((f1 + f9), f4, (f6 + f11), d4, d7);
/* 130 */                 tessellator.a((f1 + f9), f3, (f6 + f11), d5, d7);
/*     */                 
/* 132 */                 tessellator.a(f1, (f3 + f9), (f5 + f10), d5, d6);
/* 133 */                 tessellator.a(f1, (f3 + f9), (f6 + f11), d5, d7);
/* 134 */                 tessellator.a(f2, (f3 + f9), (f6 + f11), d4, d7);
/* 135 */                 tessellator.a(f2, (f3 + f9), (f5 + f10), d4, d6);
/*     */                 
/* 137 */                 tessellator.a((f2 - f9), f3, (f5 + f10), d5, d6);
/* 138 */                 tessellator.a((f2 - f9), f4, (f5 + f10), d4, d6);
/* 139 */                 tessellator.a((f2 - f9), f4, (f6 + f11), d4, d7);
/* 140 */                 tessellator.a((f2 - f9), f3, (f6 + f11), d5, d7);
/*     */                 
/* 142 */                 tessellator.a(f1, (f4 - f9), (f5 + f10), d5, d6);
/* 143 */                 tessellator.a(f1, (f4 - f9), (f6 + f11), d5, d7);
/* 144 */                 tessellator.a(f2, (f4 - f9), (f6 + f11), d4, d7);
/* 145 */                 tessellator.a(f2, (f4 - f9), (f5 + f10), d4, d6);
/*     */               
/*     */               }
/* 148 */               else if (afp.type == 2 || afp.type == 4) {
/*     */                 
/* 150 */                 float f10 = (afp.type == 2) ? 0.025F : 0.0F;
/* 151 */                 float f11 = (afp.type == 2) ? 0.0F : -0.025F;
/*     */                 
/* 153 */                 tessellator.a((f1 + f10), f3, (f5 + f9), d5, d6);
/* 154 */                 tessellator.a((f1 + f10), f4, (f5 + f9), d4, d6);
/* 155 */                 tessellator.a((f2 + f11), f4, (f5 + f9), d4, d7);
/* 156 */                 tessellator.a((f2 + f11), f3, (f5 + f9), d5, d7);
/*     */                 
/* 158 */                 tessellator.a((f1 + f10), (f3 + f9), f5, d4, d7);
/* 159 */                 tessellator.a((f1 + f10), (f3 + f9), f6, d5, d7);
/* 160 */                 tessellator.a((f2 + f11), (f3 + f9), f6, d5, d6);
/* 161 */                 tessellator.a((f2 + f11), (f3 + f9), f5, d4, d6);
/*     */                 
/* 163 */                 tessellator.a((f1 + f10), f3, (f6 - f9), d5, d6);
/* 164 */                 tessellator.a((f1 + f10), f4, (f6 - f9), d4, d6);
/* 165 */                 tessellator.a((f2 + f11), f4, (f6 - f9), d4, d7);
/* 166 */                 tessellator.a((f2 + f11), f3, (f6 - f9), d5, d7);
/*     */                 
/* 168 */                 tessellator.a((f1 + f10), (f4 - f9), f5, d4, d7);
/* 169 */                 tessellator.a((f1 + f10), (f4 - f9), f6, d5, d7);
/* 170 */                 tessellator.a((f2 + f11), (f4 - f9), f6, d5, d6);
/* 171 */                 tessellator.a((f2 + f11), (f4 - f9), f5, d4, d6);
/*     */               } 
/*     */             } 
/*     */ 
/*     */             
/* 176 */             f7 = 0.975F;
/* 177 */             f8 = 0.025F;
/*     */           } 
/*     */           
/* 180 */           switch (afp.set) {
/*     */ 
/*     */             
/*     */             case 0:
/* 184 */               switch (afp.type) {
/*     */ 
/*     */                 
/*     */                 case 1:
/* 188 */                   tessellator.a(f2, (f3 + f8), f5, d1, d2);
/* 189 */                   tessellator.a(f2, (f3 + f8), f6, d1, d3);
/* 190 */                   tessellator.a(f1, (f3 + f8), f6, d, d3);
/* 191 */                   tessellator.a(f1, (f3 + f8), f5, d, d2);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 2:
/* 196 */                   tessellator.a(f2, (f3 + f8), f5, d, d3);
/* 197 */                   tessellator.a(f2, (f3 + f8), f6, d1, d3);
/* 198 */                   tessellator.a(f1, (f3 + f8), f6, d1, d2);
/* 199 */                   tessellator.a(f1, (f3 + f8), f5, d, d2);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 3:
/* 204 */                   tessellator.a(f2, (f3 + f8), f5, d1, d3);
/* 205 */                   tessellator.a(f2, (f3 + f8), f6, d1, d2);
/* 206 */                   tessellator.a(f1, (f3 + f8), f6, d, d2);
/* 207 */                   tessellator.a(f1, (f3 + f8), f5, d, d3);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 4:
/* 212 */                   tessellator.a(f2, (f3 + f8), f5, d, d2);
/* 213 */                   tessellator.a(f2, (f3 + f8), f6, d1, d2);
/* 214 */                   tessellator.a(f1, (f3 + f8), f6, d1, d3);
/* 215 */                   tessellator.a(f1, (f3 + f8), f5, d, d3);
/*     */                   break;
/*     */               } 
/*     */ 
/*     */               
/*     */               break;
/*     */             
/*     */             case 1:
/* 223 */               switch (afp.type) {
/*     */ 
/*     */                 
/*     */                 case 1:
/* 227 */                   tessellator.a(f1, (f3 + f7), f5, d, d2);
/* 228 */                   tessellator.a(f1, (f3 + f7), f6, d, d3);
/* 229 */                   tessellator.a(f2, (f3 + f7), f6, d1, d3);
/* 230 */                   tessellator.a(f2, (f3 + f7), f5, d1, d2);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 2:
/* 235 */                   tessellator.a(f1, (f3 + f7), f5, d, d2);
/* 236 */                   tessellator.a(f1, (f3 + f7), f6, d1, d2);
/* 237 */                   tessellator.a(f2, (f3 + f7), f6, d1, d3);
/* 238 */                   tessellator.a(f2, (f3 + f7), f5, d, d3);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 3:
/* 243 */                   tessellator.a(f1, (f3 + f7), f5, d, d3);
/* 244 */                   tessellator.a(f1, (f3 + f7), f6, d, d2);
/* 245 */                   tessellator.a(f2, (f3 + f7), f6, d1, d2);
/* 246 */                   tessellator.a(f2, (f3 + f7), f5, d1, d3);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 4:
/* 251 */                   tessellator.a(f1, (f3 + f7), f5, d, d3);
/* 252 */                   tessellator.a(f1, (f3 + f7), f6, d1, d3);
/* 253 */                   tessellator.a(f2, (f3 + f7), f6, d1, d2);
/* 254 */                   tessellator.a(f2, (f3 + f7), f5, d, d2);
/*     */                   break;
/*     */               } 
/*     */ 
/*     */               
/*     */               break;
/*     */             
/*     */             case 2:
/* 262 */               switch (afp.type) {
/*     */ 
/*     */                 
/*     */                 case 1:
/* 266 */                   tessellator.a(f1, f3, (f5 + f7), d, d3);
/* 267 */                   tessellator.a(f2, f3, (f5 + f7), d1, d3);
/* 268 */                   tessellator.a(f2, f4, (f5 + f7), d1, d2);
/* 269 */                   tessellator.a(f1, f4, (f5 + f7), d, d2);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 2:
/* 274 */                   tessellator.a((f1 + f8), f4, f5, d, d2);
/* 275 */                   tessellator.a((f1 + f8), f4, f6, d1, d2);
/* 276 */                   tessellator.a((f1 + f8), f3, f6, d1, d3);
/* 277 */                   tessellator.a((f1 + f8), f3, f5, d, d3);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 3:
/* 282 */                   tessellator.a(f1, f4, (f5 + f8), d, d2);
/* 283 */                   tessellator.a(f2, f4, (f5 + f8), d1, d2);
/* 284 */                   tessellator.a(f2, f3, (f5 + f8), d1, d3);
/* 285 */                   tessellator.a(f1, f3, (f5 + f8), d, d3);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 4:
/* 290 */                   tessellator.a((f1 + f7), f3, f5, d, d3);
/* 291 */                   tessellator.a((f1 + f7), f3, f6, d1, d3);
/* 292 */                   tessellator.a((f1 + f7), f4, f6, d1, d2);
/* 293 */                   tessellator.a((f1 + f7), f4, f5, d, d2);
/*     */                   break;
/*     */               } 
/*     */ 
/*     */               
/*     */               break;
/*     */           } 
/*     */         
/*     */         } 
/*     */         break;
/*     */       
/*     */       case 14:
/* 305 */         if (te != null && te instanceof TileEntityCubeDeployer) {
/*     */           
/* 307 */           TileEntityCubeDeployer dep = (TileEntityCubeDeployer)te;
/* 308 */           tessellator.c(block.e(iblockaccess, i, j, k));
/* 309 */           float f = 1.0F;
/* 310 */           tessellator.a(f, f, f);
/* 311 */           int top = 20;
/* 312 */           int side = (dep.deploying && dep.deployingTimer >= 0 && dep.deployingTimer < 40) ? 23 : 21;
/* 313 */           int btm = (dep.deploying && dep.deployingTimer >= 0 && dep.deployingTimer < 40) ? 24 : 22;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */           
/* 348 */           if (dep.k.J && (dep.deployingTimer < 10 || dep.deployingTimer > 40)) {
/*     */             
/* 350 */             GL11.glPushMatrix();
/* 351 */             top = (dep.type == 1) ? 16 : ((dep.type == 2) ? 17 : 34);
/*     */             
/* 353 */             renderblocks.a(block, i, j, k, top);
/* 354 */             renderblocks.b(block, i, j, k, top);
/* 355 */             renderblocks.c(block, i, j, k, top);
/* 356 */             renderblocks.d(block, i, j, k, top);
/* 357 */             renderblocks.e(block, i, j, k, top);
/* 358 */             renderblocks.f(block, i, j, k, top);
/*     */             
/* 360 */             top = 20;
/* 361 */             GL11.glPopMatrix();
/*     */           } 
/*     */           
/* 364 */           renderblocks.a(block, i, j, k, btm);
/* 365 */           renderblocks.b(block, i, j, k, top);
/* 366 */           renderblocks.c(block, i, j, k, side);
/* 367 */           renderblocks.d(block, i, j, k, side);
/* 368 */           renderblocks.e(block, i, j, k, side);
/* 369 */           renderblocks.f(block, i, j, k, side);
/*     */         } 
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case 13:
/* 376 */         if (te != null && te instanceof TileEntityHEP) {
/*     */           
/* 378 */           TileEntityHEP hep = (TileEntityHEP)te;
/* 379 */           tessellator.c(block.e(iblockaccess, i, j, k));
/* 380 */           float f = 1.0F;
/* 381 */           tessellator.a(f, f, f);
/*     */           
/* 383 */           int top = hep.isCatcher ? (hep.active ? 25 : 26) : (hep.active ? 30 : 31);
/* 384 */           int side = hep.isCatcher ? (hep.active ? 27 : 28) : 29;
/* 385 */           int btm = 26;
/*     */           
/* 387 */           if (renderblocks.d >= 0) {
/*     */             
/* 389 */             top = renderblocks.d;
/* 390 */             side = renderblocks.d;
/* 391 */             btm = renderblocks.d;
/*     */           } 
/*     */           
/* 394 */           int i1 = (top & 0xF) << 4;
/* 395 */           int j1 = top & 0xF0;
/*     */           
/* 397 */           int i2 = (side & 0xF) << 4;
/* 398 */           int j2 = side & 0xF0;
/*     */           
/* 400 */           int i3 = (btm & 0xF) << 4;
/* 401 */           int j3 = btm & 0xF0;
/*     */           
/* 403 */           double d = (i1 / 256.0F);
/* 404 */           double d1 = ((i1 + 15.99F) / 256.0F);
/* 405 */           double d2 = (j1 / 256.0F);
/* 406 */           double d3 = ((j1 + 15.99F) / 256.0F);
/*     */           
/* 408 */           double d4 = (i2 / 256.0F);
/* 409 */           double d5 = ((i2 + 15.99F) / 256.0F);
/* 410 */           double d6 = (j2 / 256.0F);
/* 411 */           double d7 = ((j2 + 15.99F) / 256.0F);
/*     */           
/* 413 */           double d8 = (i3 / 256.0F);
/* 414 */           double d9 = ((i3 + 15.99F) / 256.0F);
/* 415 */           double d10 = (j3 / 256.0F);
/* 416 */           double d11 = ((j3 + 15.99F) / 256.0F);
/*     */           
/* 418 */           float f1 = i + 0.001F;
/* 419 */           float f2 = i + 0.999F;
/* 420 */           float f3 = j + 0.001F;
/* 421 */           float f4 = j + 0.999F;
/* 422 */           float f5 = k + 0.001F;
/* 423 */           float f6 = k + 0.999F;
/*     */           
/* 425 */           float cat = 0.15F;
/*     */           
/* 427 */           if (hep.sideOn == 0) {
/*     */             
/* 429 */             if (hep.isCatcher) {
/*     */ 
/*     */               
/* 432 */               tessellator.a(f1, (f4 - cat), f6, d8, d10);
/* 433 */               tessellator.a(f1, (f4 - cat), f5, d8, d11);
/* 434 */               tessellator.a(f2, (f4 - cat), f5, d9, d11);
/* 435 */               tessellator.a(f2, (f4 - cat), f6, d9, d10);
/*     */             
/*     */             }
/*     */             else {
/*     */               
/* 440 */               tessellator.a(f1, f3, f6, d, d2);
/* 441 */               tessellator.a(f1, f3, f5, d, d3);
/* 442 */               tessellator.a(f2, f3, f5, d1, d3);
/* 443 */               tessellator.a(f2, f3, f6, d1, d2);
/*     */             } 
/*     */ 
/*     */             
/* 447 */             tessellator.a(f2, f3, f6, d5, d6);
/* 448 */             tessellator.a(f2, f3, f5, d4, d6);
/* 449 */             tessellator.a(f2, f4, f5, d4, d7);
/* 450 */             tessellator.a(f2, f4, f6, d5, d7);
/*     */             
/* 452 */             tessellator.a(f1, f3, f6, d4, d6);
/* 453 */             tessellator.a(f1, f3, f5, d5, d6);
/* 454 */             tessellator.a(f1, f4, f5, d5, d7);
/* 455 */             tessellator.a(f1, f4, f6, d4, d7);
/*     */             
/* 457 */             tessellator.a(f2, f3, f6, d4, d6);
/* 458 */             tessellator.a(f1, f3, f6, d5, d6);
/* 459 */             tessellator.a(f1, f4, f6, d5, d7);
/* 460 */             tessellator.a(f2, f4, f6, d4, d7);
/*     */             
/* 462 */             tessellator.a(f2, f3, f5, d5, d6);
/* 463 */             tessellator.a(f1, f3, f5, d4, d6);
/* 464 */             tessellator.a(f1, f4, f5, d4, d7);
/* 465 */             tessellator.a(f2, f4, f5, d5, d7); break;
/*     */           } 
/* 467 */           if (hep.sideOn == 1) {
/*     */             
/* 469 */             if (hep.isCatcher) {
/*     */ 
/*     */               
/* 472 */               tessellator.a(f1, (f3 + cat), f6, d, d2);
/* 473 */               tessellator.a(f1, (f3 + cat), f5, d, d3);
/* 474 */               tessellator.a(f2, (f3 + cat), f5, d1, d3);
/* 475 */               tessellator.a(f2, (f3 + cat), f6, d1, d2);
/*     */             
/*     */             }
/*     */             else {
/*     */               
/* 480 */               tessellator.a(f1, f4, f6, d, d2);
/* 481 */               tessellator.a(f1, f4, f5, d, d3);
/* 482 */               tessellator.a(f2, f4, f5, d1, d3);
/* 483 */               tessellator.a(f2, f4, f6, d1, d2);
/*     */             } 
/*     */ 
/*     */             
/* 487 */             tessellator.a(f2, f3, f6, d5, d7);
/* 488 */             tessellator.a(f2, f3, f5, d4, d7);
/* 489 */             tessellator.a(f2, f4, f5, d4, d6);
/* 490 */             tessellator.a(f2, f4, f6, d5, d6);
/*     */             
/* 492 */             tessellator.a(f1, f3, f6, d4, d7);
/* 493 */             tessellator.a(f1, f3, f5, d5, d7);
/* 494 */             tessellator.a(f1, f4, f5, d5, d6);
/* 495 */             tessellator.a(f1, f4, f6, d4, d6);
/*     */             
/* 497 */             tessellator.a(f2, f3, f6, d4, d7);
/* 498 */             tessellator.a(f1, f3, f6, d5, d7);
/* 499 */             tessellator.a(f1, f4, f6, d5, d6);
/* 500 */             tessellator.a(f2, f4, f6, d4, d6);
/*     */             
/* 502 */             tessellator.a(f2, f3, f5, d5, d7);
/* 503 */             tessellator.a(f1, f3, f5, d4, d7);
/* 504 */             tessellator.a(f1, f4, f5, d4, d6);
/* 505 */             tessellator.a(f2, f4, f5, d5, d6); break;
/*     */           } 
/* 507 */           if (hep.sideOn == 2) {
/*     */             
/* 509 */             if (hep.isCatcher) {
/*     */ 
/*     */               
/* 512 */               tessellator.a(f2, f3, (f6 - cat), d, d2);
/* 513 */               tessellator.a(f1, f3, (f6 - cat), d, d3);
/* 514 */               tessellator.a(f1, f4, (f6 - cat), d1, d3);
/* 515 */               tessellator.a(f2, f4, (f6 - cat), d1, d2);
/*     */             
/*     */             }
/*     */             else {
/*     */               
/* 520 */               tessellator.a(f2, f3, f5, d, d2);
/* 521 */               tessellator.a(f1, f3, f5, d, d3);
/* 522 */               tessellator.a(f1, f4, f5, d1, d3);
/* 523 */               tessellator.a(f2, f4, f5, d1, d2);
/*     */             } 
/*     */ 
/*     */ 
/*     */             
/* 528 */             tessellator.a(f1, f4, f6, d4, d7);
/* 529 */             tessellator.a(f1, f4, f5, d4, d6);
/* 530 */             tessellator.a(f2, f4, f5, d5, d6);
/* 531 */             tessellator.a(f2, f4, f6, d5, d7);
/*     */             
/* 533 */             tessellator.a(f2, f3, f6, d5, d7);
/* 534 */             tessellator.a(f2, f3, f5, d5, d6);
/* 535 */             tessellator.a(f2, f4, f5, d4, d6);
/* 536 */             tessellator.a(f2, f4, f6, d4, d7);
/*     */             
/* 538 */             tessellator.a(f1, f3, f6, d5, d7);
/* 539 */             tessellator.a(f1, f3, f5, d5, d6);
/* 540 */             tessellator.a(f1, f4, f5, d4, d6);
/* 541 */             tessellator.a(f1, f4, f6, d4, d7);
/*     */             
/* 543 */             tessellator.a(f1, f3, f6, d4, d7);
/* 544 */             tessellator.a(f1, f3, f5, d4, d6);
/* 545 */             tessellator.a(f2, f3, f5, d5, d6);
/* 546 */             tessellator.a(f2, f3, f6, d5, d7); break;
/*     */           } 
/* 548 */           if (hep.sideOn == 3) {
/*     */             
/* 550 */             if (hep.isCatcher) {
/*     */ 
/*     */               
/* 553 */               tessellator.a(f2, f3, (f5 + cat), d, d2);
/* 554 */               tessellator.a(f1, f3, (f5 + cat), d, d3);
/* 555 */               tessellator.a(f1, f4, (f5 + cat), d1, d3);
/* 556 */               tessellator.a(f2, f4, (f5 + cat), d1, d2);
/*     */             
/*     */             }
/*     */             else {
/*     */               
/* 561 */               tessellator.a(f2, f3, f6, d, d2);
/* 562 */               tessellator.a(f1, f3, f6, d, d3);
/* 563 */               tessellator.a(f1, f4, f6, d1, d3);
/* 564 */               tessellator.a(f2, f4, f6, d1, d2);
/*     */             } 
/*     */ 
/*     */             
/* 568 */             tessellator.a(f1, f4, f6, d4, d6);
/* 569 */             tessellator.a(f1, f4, f5, d4, d7);
/* 570 */             tessellator.a(f2, f4, f5, d5, d7);
/* 571 */             tessellator.a(f2, f4, f6, d5, d6);
/*     */             
/* 573 */             tessellator.a(f2, f3, f6, d5, d6);
/* 574 */             tessellator.a(f2, f3, f5, d5, d7);
/* 575 */             tessellator.a(f2, f4, f5, d4, d7);
/* 576 */             tessellator.a(f2, f4, f6, d4, d6);
/*     */             
/* 578 */             tessellator.a(f1, f3, f6, d5, d6);
/* 579 */             tessellator.a(f1, f3, f5, d5, d7);
/* 580 */             tessellator.a(f1, f4, f5, d4, d7);
/* 581 */             tessellator.a(f1, f4, f6, d4, d6);
/*     */             
/* 583 */             tessellator.a(f1, f3, f6, d4, d6);
/* 584 */             tessellator.a(f1, f3, f5, d4, d7);
/* 585 */             tessellator.a(f2, f3, f5, d5, d7);
/* 586 */             tessellator.a(f2, f3, f6, d5, d6); break;
/*     */           } 
/* 588 */           if (hep.sideOn == 4) {
/*     */             
/* 590 */             if (hep.isCatcher) {
/*     */ 
/*     */               
/* 593 */               tessellator.a((f2 - cat), f3, f6, d1, d2);
/* 594 */               tessellator.a((f2 - cat), f3, f5, d1, d3);
/* 595 */               tessellator.a((f2 - cat), f4, f5, d, d3);
/* 596 */               tessellator.a((f2 - cat), f4, f6, d, d2);
/*     */             
/*     */             }
/*     */             else {
/*     */               
/* 601 */               tessellator.a(f1, f3, f6, d1, d2);
/* 602 */               tessellator.a(f1, f3, f5, d1, d3);
/* 603 */               tessellator.a(f1, f4, f5, d, d3);
/* 604 */               tessellator.a(f1, f4, f6, d, d2);
/*     */             } 
/*     */ 
/*     */             
/* 608 */             tessellator.a(f1, f4, f6, d4, d6);
/* 609 */             tessellator.a(f1, f4, f5, d5, d6);
/* 610 */             tessellator.a(f2, f4, f5, d5, d7);
/* 611 */             tessellator.a(f2, f4, f6, d4, d7);
/*     */             
/* 613 */             tessellator.a(f2, f3, f6, d4, d7);
/* 614 */             tessellator.a(f1, f3, f6, d4, d6);
/* 615 */             tessellator.a(f1, f4, f6, d5, d6);
/* 616 */             tessellator.a(f2, f4, f6, d5, d7);
/*     */             
/* 618 */             tessellator.a(f1, f3, f6, d4, d6);
/* 619 */             tessellator.a(f1, f3, f5, d5, d6);
/* 620 */             tessellator.a(f2, f3, f5, d5, d7);
/* 621 */             tessellator.a(f2, f3, f6, d4, d7);
/*     */             
/* 623 */             tessellator.a(f2, f3, f5, d5, d7);
/* 624 */             tessellator.a(f1, f3, f5, d5, d6);
/* 625 */             tessellator.a(f1, f4, f5, d4, d6);
/* 626 */             tessellator.a(f2, f4, f5, d4, d7); break;
/*     */           } 
/* 628 */           if (hep.sideOn == 5) {
/*     */             
/* 630 */             if (hep.isCatcher) {
/*     */ 
/*     */               
/* 633 */               tessellator.a((f1 + cat), f3, f6, d1, d2);
/* 634 */               tessellator.a((f1 + cat), f3, f5, d1, d3);
/* 635 */               tessellator.a((f1 + cat), f4, f5, d, d3);
/* 636 */               tessellator.a((f1 + cat), f4, f6, d, d2);
/*     */             
/*     */             }
/*     */             else {
/*     */               
/* 641 */               tessellator.a(f2, f3, f6, d1, d2);
/* 642 */               tessellator.a(f2, f3, f5, d1, d3);
/* 643 */               tessellator.a(f2, f4, f5, d, d3);
/* 644 */               tessellator.a(f2, f4, f6, d, d2);
/*     */             } 
/*     */ 
/*     */             
/* 648 */             tessellator.a(f1, f4, f6, d4, d7);
/* 649 */             tessellator.a(f1, f4, f5, d5, d7);
/* 650 */             tessellator.a(f2, f4, f5, d5, d6);
/* 651 */             tessellator.a(f2, f4, f6, d4, d6);
/*     */             
/* 653 */             tessellator.a(f2, f3, f6, d4, d6);
/* 654 */             tessellator.a(f1, f3, f6, d4, d7);
/* 655 */             tessellator.a(f1, f4, f6, d5, d7);
/* 656 */             tessellator.a(f2, f4, f6, d5, d6);
/*     */             
/* 658 */             tessellator.a(f1, f3, f6, d4, d7);
/* 659 */             tessellator.a(f1, f3, f5, d5, d7);
/* 660 */             tessellator.a(f2, f3, f5, d5, d6);
/* 661 */             tessellator.a(f2, f3, f6, d4, d6);
/*     */             
/* 663 */             tessellator.a(f2, f3, f5, d5, d6);
/* 664 */             tessellator.a(f1, f3, f5, d5, d7);
/* 665 */             tessellator.a(f1, f4, f5, d4, d7);
/* 666 */             tessellator.a(f2, f4, f5, d4, d6);
/*     */           } 
/*     */         } 
/*     */         break;
/*     */ 
/*     */       
/*     */       case 12:
/* 673 */         if (te != null && te instanceof TileEntityEEI) {
/*     */           
/* 675 */           TileEntityEEI eei = (TileEntityEEI)te;
/* 676 */           int l = eei.powered ? 19 : 18;
/* 677 */           if (renderblocks.d >= 0)
/*     */           {
/* 679 */             l = renderblocks.d;
/*     */           }
/* 681 */           tessellator.c(block.e(iblockaccess, i, j, k));
/* 682 */           float f = 1.0F;
/* 683 */           tessellator.a(f, f, f);
/*     */           
/* 685 */           int i1 = (l & 0xF) << 4;
/* 686 */           int j1 = l & 0xF0;
/* 687 */           double d = (i1 / 256.0F);
/* 688 */           double d1 = ((i1 + 15.99F) / 256.0F);
/* 689 */           double d2 = (j1 / 256.0F);
/* 690 */           double d3 = ((j1 + 15.99F) / 256.0F);
/* 691 */           float f1 = 0.0F;
/* 692 */           float f2 = 0.025F;
/* 693 */           if (eei.type == 0) {
/*     */             
/* 695 */             tessellator.a(((i + 1) + f1), ((j + 1) + f1), ((k + 1) - f2), d, d2);
/* 696 */             tessellator.a(((i + 1) + f1), ((j + 0) - f1), ((k + 1) - f2), d, d3);
/* 697 */             tessellator.a(((i + 0) - f1), ((j + 0) - f1), ((k + 1) - f2), d1, d3);
/* 698 */             tessellator.a(((i + 0) - f1), ((j + 1) + f1), ((k + 1) - f2), d1, d2); break;
/*     */           } 
/* 700 */           if (eei.type == 1) {
/*     */             
/* 702 */             tessellator.a(((i + 1) + f1), ((j + 0) - f1), (k + f2), d1, d3);
/* 703 */             tessellator.a(((i + 1) + f1), ((j + 1) + f1), (k + f2), d1, d2);
/* 704 */             tessellator.a(((i + 0) - f1), ((j + 1) + f1), (k + f2), d, d2);
/* 705 */             tessellator.a(((i + 0) - f1), ((j + 0) - f1), (k + f2), d, d3); break;
/*     */           } 
/* 707 */           if (eei.type == 2) {
/*     */             
/* 709 */             tessellator.a(((i + 1) - f2), ((j + 0) - f1), ((k + 1) + f1), d1, d3);
/* 710 */             tessellator.a(((i + 1) - f2), ((j + 1) + f1), ((k + 1) + f1), d1, d2);
/* 711 */             tessellator.a(((i + 1) - f2), ((j + 1) + f1), ((k + 0) - f1), d, d2);
/* 712 */             tessellator.a(((i + 1) - f2), ((j + 0) - f1), ((k + 0) - f1), d, d3); break;
/*     */           } 
/* 714 */           if (eei.type == 3) {
/*     */             
/* 716 */             tessellator.a((i + f2), ((j + 1) + f1), ((k + 1) + f1), d, d2);
/* 717 */             tessellator.a((i + f2), ((j + 0) - f1), ((k + 1) + f1), d, d3);
/* 718 */             tessellator.a((i + f2), ((j + 0) - f1), ((k + 0) - f1), d1, d3);
/* 719 */             tessellator.a((i + f2), ((j + 1) + f1), ((k + 0) - f1), d1, d2);
/*     */           } 
/*     */         } 
/*     */         break;
/*     */     } 
/*     */     
/* 725 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean shouldRender3DInInventory() {
/* 731 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int getRenderId() {
/* 737 */     return PortalGun.renderMultiBlock;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/BlockRenderMulti.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */