/*     */ package me.ichun.mods.ichunutil.client.render;
/*     */ 
/*     */ import java.awt.Color;
/*     */ import java.util.HashSet;
/*     */ import java.util.List;
/*     */ import java.util.Random;
/*     */ import me.ichun.mods.ichunutil.client.render.world.RenderGlobalProxy;
/*     */ import me.ichun.mods.ichunutil.common.core.util.ResourceHelper;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.ScaledResolution;
/*     */ import net.minecraft.client.particle.Particle;
/*     */ import net.minecraft.client.renderer.BufferBuilder;
/*     */ import net.minecraft.client.renderer.EntityRenderer;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.Tessellator;
/*     */ import net.minecraft.client.renderer.block.model.BakedQuad;
/*     */ import net.minecraft.client.renderer.block.model.IBakedModel;
/*     */ import net.minecraft.client.renderer.texture.TextureMap;
/*     */ import net.minecraft.client.renderer.texture.TextureUtil;
/*     */ import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
/*     */ import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
/*     */ import net.minecraft.client.shader.Framebuffer;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.math.RayTraceResult;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraftforge.client.model.pipeline.LightUtil;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ 
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class RendererHelper
/*     */ {
/*     */   private static boolean canUseStencils;
/*     */   private static Random lightningRand;
/*     */   
/*     */   public static void init() {
/*  45 */     canUseStencils = Minecraft.func_71410_x().func_147110_a().isStencilEnabled();
/*  46 */     if (iChunUtil.config.enableStencils == 1 && !canUseStencils)
/*     */     {
/*  48 */       canUseStencils = Minecraft.func_71410_x().func_147110_a().enableStencil();
/*     */     }
/*  50 */     lightningRand = new Random();
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean canUseStencils() {
/*  55 */     return canUseStencils;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void spawnParticle(Particle particle) {
/*  60 */     (Minecraft.func_71410_x()).field_71452_i.func_78873_a(particle);
/*     */   }
/*     */ 
/*     */   
/*     */   public static Vec3d getCameraPosition(Entity viewer, float partialTicks) {
/*  65 */     Vec3d position = new Vec3d(viewer.field_70165_t, viewer.field_70163_u + viewer.func_70047_e(), viewer.field_70161_v);
/*  66 */     Minecraft mc = Minecraft.func_71410_x();
/*  67 */     if (mc.field_71474_y.field_74320_O > 0) {
/*     */       
/*  69 */       double d3 = (mc.field_71460_t.field_78491_C + (4.0F - mc.field_71460_t.field_78491_C) * partialTicks);
/*  70 */       if (!mc.field_71474_y.field_74325_U) {
/*     */         
/*  72 */         double d0 = viewer.field_70169_q + (viewer.field_70165_t - viewer.field_70169_q) * partialTicks;
/*  73 */         double d1 = viewer.field_70167_r + (viewer.field_70163_u - viewer.field_70167_r) * partialTicks;
/*  74 */         double d2 = viewer.field_70166_s + (viewer.field_70161_v - viewer.field_70166_s) * partialTicks;
/*     */         
/*  76 */         float f1 = viewer.field_70177_z;
/*  77 */         float f2 = viewer.field_70125_A;
/*     */         
/*  79 */         if (mc.field_71474_y.field_74320_O == 2)
/*     */         {
/*  81 */           f2 += 180.0F;
/*     */         }
/*     */         
/*  84 */         double d4 = (-MathHelper.func_76126_a(f1 * 0.017453292F) * MathHelper.func_76134_b(f2 * 0.017453292F)) * d3;
/*  85 */         double d5 = (MathHelper.func_76134_b(f1 * 0.017453292F) * MathHelper.func_76134_b(f2 * 0.017453292F)) * d3;
/*  86 */         double d6 = -MathHelper.func_76126_a(f2 * 0.017453292F) * d3;
/*     */         
/*  88 */         for (int i = 0; i < 8; i++) {
/*     */           
/*  90 */           float f3 = ((i & 0x1) * 2 - 1);
/*  91 */           float f4 = ((i >> 1 & 0x1) * 2 - 1);
/*  92 */           float f5 = ((i >> 2 & 0x1) * 2 - 1);
/*  93 */           f3 *= 0.1F;
/*  94 */           f4 *= 0.1F;
/*  95 */           f5 *= 0.1F;
/*  96 */           RayTraceResult raytraceresult = mc.field_71441_e.func_72933_a(new Vec3d(d0 + f3, d1 + f4, d2 + f5), new Vec3d(d0 - d4 + f3 + f5, d1 - d6 + f4, d2 - d5 + f5));
/*     */           
/*  98 */           if (raytraceresult != null) {
/*     */             
/* 100 */             double d7 = raytraceresult.field_72307_f.func_72438_d(new Vec3d(d0, d1, d2));
/*     */             
/* 102 */             if (d7 < d3)
/*     */             {
/* 104 */               d3 = d7;
/*     */             }
/*     */           } 
/*     */         } 
/*     */         
/* 109 */         if (mc.field_71474_y.field_74320_O == 2)
/*     */         {
/* 111 */           GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/*     */         }
/* 113 */         position = position.func_72441_c(-d4, -d6, -d5);
/*     */       } 
/*     */     } 
/* 116 */     return position;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void renderBakedModel(IBakedModel model, int color, ItemStack stack) {
/* 121 */     Minecraft mc = Minecraft.func_71410_x();
/*     */     
/* 123 */     GlStateManager.func_179094_E();
/* 124 */     mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
/* 125 */     mc.func_110434_K().func_110581_b(TextureMap.field_110575_b).func_174936_b(false, false);
/* 126 */     GlStateManager.func_179091_B();
/* 127 */     GlStateManager.func_179141_d();
/* 128 */     GlStateManager.func_179092_a(516, 0.1F);
/* 129 */     GlStateManager.func_179147_l();
/* 130 */     GlStateManager.func_187401_a(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
/* 131 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */ 
/*     */ 
/*     */     
/* 135 */     GlStateManager.func_179094_E();
/* 136 */     GlStateManager.func_179109_b(-0.5F, -0.5F, -0.5F);
/*     */     
/* 138 */     if (model.func_188618_c()) {
/*     */       
/* 140 */       GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 141 */       GlStateManager.func_179091_B();
/* 142 */       TileEntityItemStackRenderer.field_147719_a.func_179022_a(stack);
/*     */     }
/*     */     else {
/*     */       
/* 146 */       renderModel(model, color, stack);
/*     */       
/* 148 */       if (stack.func_77962_s()) {
/*     */         
/* 150 */         GlStateManager.func_179132_a(false);
/* 151 */         GlStateManager.func_179143_c(514);
/* 152 */         GlStateManager.func_179140_f();
/* 153 */         GlStateManager.func_187401_a(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
/* 154 */         mc.func_110434_K().func_110577_a(ResourceHelper.texGlint);
/* 155 */         GlStateManager.func_179128_n(5890);
/* 156 */         GlStateManager.func_179094_E();
/* 157 */         GlStateManager.func_179152_a(8.0F, 8.0F, 8.0F);
/* 158 */         float f = (float)(Minecraft.func_71386_F() % 3000L) / 3000.0F / 8.0F;
/* 159 */         GlStateManager.func_179109_b(f, 0.0F, 0.0F);
/* 160 */         GlStateManager.func_179114_b(-50.0F, 0.0F, 0.0F, 1.0F);
/* 161 */         renderModel(model, -8372020, null);
/* 162 */         GlStateManager.func_179121_F();
/* 163 */         GlStateManager.func_179094_E();
/* 164 */         GlStateManager.func_179152_a(8.0F, 8.0F, 8.0F);
/* 165 */         float f1 = (float)(Minecraft.func_71386_F() % 4873L) / 4873.0F / 8.0F;
/* 166 */         GlStateManager.func_179109_b(-f1, 0.0F, 0.0F);
/* 167 */         GlStateManager.func_179114_b(10.0F, 0.0F, 0.0F, 1.0F);
/* 168 */         renderModel(model, -8372020, null);
/* 169 */         GlStateManager.func_179121_F();
/* 170 */         GlStateManager.func_179128_n(5888);
/* 171 */         GlStateManager.func_187401_a(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
/* 172 */         GlStateManager.func_179145_e();
/* 173 */         GlStateManager.func_179143_c(515);
/* 174 */         GlStateManager.func_179132_a(true);
/* 175 */         mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
/*     */       } 
/*     */     } 
/*     */     
/* 179 */     GlStateManager.func_179121_F();
/*     */ 
/*     */ 
/*     */     
/* 183 */     GlStateManager.func_179118_c();
/* 184 */     GlStateManager.func_179101_C();
/* 185 */     GlStateManager.func_179140_f();
/* 186 */     GlStateManager.func_179121_F();
/* 187 */     mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
/* 188 */     mc.func_110434_K().func_110581_b(TextureMap.field_110575_b).func_174935_a();
/*     */   }
/*     */ 
/*     */   
/*     */   private static void renderModel(IBakedModel model, int color, ItemStack stack) {
/* 193 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 194 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 195 */     bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_176599_b);
/*     */     
/* 197 */     for (EnumFacing enumfacing : EnumFacing.values())
/*     */     {
/* 199 */       renderQuads(bufferbuilder, model.func_188616_a((IBlockState)null, enumfacing, 0L), color, stack);
/*     */     }
/*     */     
/* 202 */     renderQuads(bufferbuilder, model.func_188616_a((IBlockState)null, (EnumFacing)null, 0L), color, stack);
/* 203 */     tessellator.func_78381_a();
/*     */   }
/*     */ 
/*     */   
/*     */   private static void renderQuads(BufferBuilder renderer, List<BakedQuad> quads, int color, ItemStack stack) {
/* 208 */     boolean flag = (color == -1 && stack != null);
/* 209 */     int i = 0;
/*     */     
/* 211 */     for (int j = quads.size(); i < j; i++) {
/*     */       
/* 213 */       BakedQuad bakedquad = quads.get(i);
/* 214 */       int k = color;
/*     */       
/* 216 */       if (flag && bakedquad.func_178212_b()) {
/*     */         
/* 218 */         k = Minecraft.func_71410_x().getItemColors().func_186728_a(stack, bakedquad.func_178211_c());
/*     */         
/* 220 */         if (EntityRenderer.field_78517_a)
/*     */         {
/* 222 */           k = TextureUtil.func_177054_c(k);
/*     */         }
/*     */         
/* 225 */         k |= 0xFF000000;
/*     */       } 
/*     */       
/* 228 */       LightUtil.renderQuadColor(renderer, bakedquad, k);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void renderSinLight(double distance, double size, double startAngle, double angleFactor, boolean droppingIntensity, int clr) {
/* 234 */     float r = (clr >> 16 & 0xFF) / 255.0F;
/* 235 */     float g = (clr >> 8 & 0xFF) / 255.0F;
/* 236 */     float b = (clr & 0xFF) / 255.0F;
/*     */     
/* 238 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 239 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 240 */     GlStateManager.func_179090_x();
/* 241 */     GlStateManager.func_179140_f();
/* 242 */     GlStateManager.func_179147_l();
/* 243 */     GlStateManager.func_179112_b(770, 1);
/*     */     
/* 245 */     bufferbuilder.func_181668_a(4, DefaultVertexFormats.field_181706_f);
/* 246 */     float max = (float)distance * 10.0F;
/* 247 */     double halfSize = size / 2.0D; float f;
/* 248 */     for (f = 0.0F; f < max; f++) {
/*     */       
/* 250 */       bufferbuilder.func_181662_b(-halfSize, distance * (f / max), 0.0D).func_181666_a(r, g, b, 1.0F).func_181675_d();
/* 251 */       bufferbuilder.func_181662_b(halfSize, distance * (f / max), 0.0D).func_181666_a(r, g, b, 1.0F).func_181675_d();
/*     */     } 
/* 253 */     tessellator.func_78381_a();
/*     */     
/* 255 */     GlStateManager.func_179084_k();
/* 256 */     GlStateManager.func_179145_e();
/* 257 */     GlStateManager.func_179098_w();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void renderLighting(double x, double y, double z, int randSeed, int bends, int spread, double heightOfBend, int layerCount, double layerSize, float intensity, int clr) {
/* 262 */     float r = (clr >> 16 & 0xFF) / 255.0F;
/* 263 */     float g = (clr >> 8 & 0xFF) / 255.0F;
/* 264 */     float b = (clr & 0xFF) / 255.0F;
/*     */     
/* 266 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 267 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 268 */     GlStateManager.func_179090_x();
/* 269 */     GlStateManager.func_179140_f();
/* 270 */     GlStateManager.func_179147_l();
/* 271 */     GlStateManager.func_179112_b(770, 1);
/* 272 */     double[] adouble = new double[bends];
/* 273 */     double[] adouble1 = new double[bends];
/* 274 */     double d3 = 0.0D;
/* 275 */     double d4 = 0.0D;
/* 276 */     lightningRand.setSeed(randSeed);
/*     */     
/* 278 */     for (int i = bends - 1; i >= 0; i--) {
/*     */       
/* 280 */       adouble[i] = d3;
/* 281 */       adouble1[i] = d4;
/* 282 */       d3 += (lightningRand.nextInt(spread * 2 + 1) - spread);
/* 283 */       d4 += (lightningRand.nextInt(spread * 2 + 1) - spread);
/*     */     } 
/*     */     
/* 286 */     for (int layers = 0; layers < layerCount; layers++) {
/*     */       
/* 288 */       Random random1 = new Random(randSeed);
/*     */       
/* 290 */       int k = bends - 1;
/* 291 */       int l = 0;
/*     */       
/* 293 */       double d5 = 0.0D;
/* 294 */       double d6 = 0.0D;
/*     */       
/* 296 */       for (int i1 = k; i1 >= l; i1--) {
/*     */         
/* 298 */         double d7 = d5;
/* 299 */         double d8 = d6;
/*     */         
/* 301 */         d5 += (random1.nextInt(spread * 2 + 1) - spread);
/* 302 */         d6 += (random1.nextInt(spread * 2 + 1) - spread);
/*     */         
/* 304 */         if (i1 == l) {
/*     */           
/* 306 */           d5 = 0.0D;
/* 307 */           d6 = 0.0D;
/*     */         } 
/*     */         
/* 310 */         bufferbuilder.func_181668_a(5, DefaultVertexFormats.field_181706_f);
/* 311 */         double d9 = 0.1D + layers * layerSize;
/*     */         
/* 313 */         d9 *= i1 * 0.1D + 0.5D;
/*     */         
/* 315 */         double d10 = 0.1D + layers * layerSize;
/*     */         
/* 317 */         d10 *= (i1 - 1) * 0.1D + 0.5D;
/*     */         
/* 319 */         for (int j1 = 0; j1 < 5; j1++) {
/*     */           
/* 321 */           double d11 = x + 0.5D - d9;
/* 322 */           double d12 = z + 0.5D - d9;
/*     */           
/* 324 */           if (j1 == 1 || j1 == 2)
/*     */           {
/* 326 */             d11 += d9 * 2.0D;
/*     */           }
/*     */           
/* 329 */           if (j1 == 2 || j1 == 3)
/*     */           {
/* 331 */             d12 += d9 * 2.0D;
/*     */           }
/*     */           
/* 334 */           double d13 = x + 0.5D - d10;
/* 335 */           double d14 = z + 0.5D - d10;
/*     */           
/* 337 */           if (j1 == 1 || j1 == 2)
/*     */           {
/* 339 */             d13 += d10 * 2.0D;
/*     */           }
/*     */           
/* 342 */           if (j1 == 2 || j1 == 3)
/*     */           {
/* 344 */             d14 += d10 * 2.0D;
/*     */           }
/*     */           
/* 347 */           bufferbuilder.func_181662_b(d13 + d5, y + i1 * heightOfBend, d14 + d6).func_181666_a(r * intensity, g * intensity, b * intensity, 0.3F).func_181675_d();
/* 348 */           bufferbuilder.func_181662_b(d11 + d7, y + (i1 + 1) * heightOfBend, d12 + d8).func_181666_a(r * intensity, g * intensity, b * intensity, 0.3F).func_181675_d();
/*     */         } 
/*     */         
/* 351 */         tessellator.func_78381_a();
/*     */       } 
/*     */     } 
/*     */     
/* 355 */     GlStateManager.func_179084_k();
/* 356 */     GlStateManager.func_179145_e();
/* 357 */     GlStateManager.func_179098_w();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void setColorFromInt(int color) {
/* 362 */     float r = (color >> 16 & 0xFF) / 255.0F;
/* 363 */     float g = (color >> 8 & 0xFF) / 255.0F;
/* 364 */     float b = (color & 0xFF) / 255.0F;
/* 365 */     GlStateManager.func_179131_c(r, g, b, 1.0F);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void setColorFromInt(int color, float alpha) {
/* 370 */     float r = (color >> 16 & 0xFF) / 255.0F;
/* 371 */     float g = (color >> 8 & 0xFF) / 255.0F;
/* 372 */     float b = (color & 0xFF) / 255.0F;
/* 373 */     GlStateManager.func_179131_c(r, g, b, alpha);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void drawTextureOnScreen(ResourceLocation resource, double posX, double posY, double width, double height, double zLevel) {
/* 378 */     Minecraft.func_71410_x().func_110434_K().func_110577_a(resource);
/* 379 */     drawOnScreen(posX, posY, width, height, zLevel);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void drawOnScreen(double posX, double posY, double width, double height, double zLevel) {
/* 384 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 385 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 386 */     bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_181707_g);
/* 387 */     bufferbuilder.func_181662_b(posX, posY + height, zLevel).func_187315_a(0.0D, 1.0D).func_181675_d();
/* 388 */     bufferbuilder.func_181662_b(posX + width, posY + height, zLevel).func_187315_a(1.0D, 1.0D).func_181675_d();
/* 389 */     bufferbuilder.func_181662_b(posX + width, posY, zLevel).func_187315_a(1.0D, 0.0D).func_181675_d();
/* 390 */     bufferbuilder.func_181662_b(posX, posY, zLevel).func_187315_a(0.0D, 0.0D).func_181675_d();
/* 391 */     tessellator.func_78381_a();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void drawColourOnScreen(int colour, int alpha, double posX, double posY, double width, double height, double zLevel) {
/* 396 */     int r = colour >> 16 & 0xFF;
/* 397 */     int g = colour >> 8 & 0xFF;
/* 398 */     int b = colour & 0xFF;
/* 399 */     drawColourOnScreen(r, g, b, alpha, posX, posY, width, height, zLevel);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void drawColourOnScreen(int r, int g, int b, int alpha, double posX, double posY, double width, double height, double zLevel) {
/* 404 */     if (width <= 0.0D || height <= 0.0D) {
/*     */       return;
/*     */     }
/*     */     
/* 408 */     GlStateManager.func_179090_x();
/* 409 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 410 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 411 */     bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_181706_f);
/* 412 */     bufferbuilder.func_181662_b(posX, posY + height, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/* 413 */     bufferbuilder.func_181662_b(posX + width, posY + height, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/* 414 */     bufferbuilder.func_181662_b(posX + width, posY, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/* 415 */     bufferbuilder.func_181662_b(posX, posY, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/* 416 */     tessellator.func_78381_a();
/* 417 */     GlStateManager.func_179098_w();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void drawGradientOnScreen(int downLeft, int downRight, int upLeft, int upRight, double posX, double posY, double width, double height, double zLevel) {
/* 422 */     if (width <= 0.0D || height <= 0.0D) {
/*     */       return;
/*     */     }
/*     */     
/* 426 */     GlStateManager.func_179090_x();
/* 427 */     GlStateManager.func_179147_l();
/* 428 */     GlStateManager.func_179118_c();
/* 429 */     GlStateManager.func_179120_a(770, 771, 1, 0);
/* 430 */     GlStateManager.func_179103_j(7425);
/*     */     
/* 432 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 433 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 434 */     bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_181706_f);
/*     */     
/* 436 */     int alpha = downLeft >> 24 & 0xFF;
/* 437 */     int r = downLeft >> 16 & 0xFF;
/* 438 */     int g = downLeft >> 8 & 0xFF;
/* 439 */     int b = downLeft & 0xFF;
/* 440 */     bufferbuilder.func_181662_b(posX, posY + height, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/*     */     
/* 442 */     alpha = downRight >> 24 & 0xFF;
/* 443 */     r = downRight >> 16 & 0xFF;
/* 444 */     g = downRight >> 8 & 0xFF;
/* 445 */     b = downRight & 0xFF;
/* 446 */     bufferbuilder.func_181662_b(posX + width, posY + height, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/*     */     
/* 448 */     alpha = upRight >> 24 & 0xFF;
/* 449 */     r = upRight >> 16 & 0xFF;
/* 450 */     g = upRight >> 8 & 0xFF;
/* 451 */     b = upRight & 0xFF;
/* 452 */     bufferbuilder.func_181662_b(posX + width, posY, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/*     */     
/* 454 */     alpha = upLeft >> 24 & 0xFF;
/* 455 */     r = upLeft >> 16 & 0xFF;
/* 456 */     g = upLeft >> 8 & 0xFF;
/* 457 */     b = upLeft & 0xFF;
/* 458 */     bufferbuilder.func_181662_b(posX, posY, zLevel).func_181669_b(r, g, b, alpha).func_181675_d();
/*     */     
/* 460 */     tessellator.func_78381_a();
/*     */     
/* 462 */     GlStateManager.func_179103_j(7424);
/* 463 */     GlStateManager.func_179084_k();
/* 464 */     GlStateManager.func_179141_d();
/* 465 */     GlStateManager.func_179098_w();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void drawHueStripOnScreen(int alpha, double posX, double posY, double width, double height, double zLevel) {
/* 470 */     if (width <= 0.0D || height <= 0.0D) {
/*     */       return;
/*     */     }
/*     */     
/* 474 */     GlStateManager.func_179090_x();
/* 475 */     GlStateManager.func_179147_l();
/* 476 */     GlStateManager.func_179118_c();
/* 477 */     GlStateManager.func_179120_a(770, 771, 1, 0);
/* 478 */     GlStateManager.func_179103_j(7425);
/*     */     
/* 480 */     double sHeight = height / 6.0D;
/* 481 */     int[][] colourArray = { { 255, 0, 0 }, { 255, 0, 255 }, { 0, 0, 255 }, { 0, 255, 255 }, { 0, 255, 0 }, { 255, 255, 0 }, { 255, 0, 0 } };
/* 482 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 483 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/*     */     
/* 485 */     for (int i = 0; i < 6; i++) {
/*     */       
/* 487 */       bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_181706_f);
/* 488 */       bufferbuilder.func_181662_b(posX, posY + sHeight * (i + 1), zLevel).func_181669_b(colourArray[i + 1][0], colourArray[i + 1][1], colourArray[i + 1][2], alpha).func_181675_d();
/* 489 */       bufferbuilder.func_181662_b(posX + width, posY + sHeight * (i + 1), zLevel).func_181669_b(colourArray[i + 1][0], colourArray[i + 1][1], colourArray[i + 1][2], alpha).func_181675_d();
/* 490 */       bufferbuilder.func_181662_b(posX + width, posY + sHeight * i, zLevel).func_181669_b(colourArray[i][0], colourArray[i][1], colourArray[i][2], alpha).func_181675_d();
/* 491 */       bufferbuilder.func_181662_b(posX, posY + sHeight * i, zLevel).func_181669_b(colourArray[i][0], colourArray[i][1], colourArray[i][2], alpha).func_181675_d();
/* 492 */       tessellator.func_78381_a();
/*     */     } 
/*     */     
/* 495 */     GlStateManager.func_179103_j(7424);
/* 496 */     GlStateManager.func_179084_k();
/* 497 */     GlStateManager.func_179141_d();
/* 498 */     GlStateManager.func_179098_w();
/*     */   }
/*     */ 
/*     */   
/*     */   public static int getRandomColourFromString(String s) {
/* 503 */     Random rand = new Random();
/* 504 */     rand.setSeed(Math.abs(s.hashCode() * 1000));
/* 505 */     int clr = Math.round(1.6777215E7F * rand.nextFloat());
/* 506 */     float[] hsb = new float[3];
/* 507 */     Color.RGBtoHSB(clr >> 16 & 0xFF, clr >> 8 & 0xFF, clr & 0xFF, hsb);
/* 508 */     hsb[2] = 0.65F + 0.25F * hsb[2];
/* 509 */     clr = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
/* 510 */     return clr;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void startGlScissor(int x, int y, int width, int height) {
/* 515 */     Minecraft mc = Minecraft.func_71410_x();
/*     */     
/* 517 */     ScaledResolution reso = new ScaledResolution(mc);
/*     */     
/* 519 */     double scaleW = mc.field_71443_c / reso.func_78327_c();
/* 520 */     double scaleH = mc.field_71440_d / reso.func_78324_d();
/*     */     
/* 522 */     if (width <= 0 || height <= 0) {
/*     */       return;
/*     */     }
/*     */     
/* 526 */     if (x < 0)
/*     */     {
/* 528 */       x = 0;
/*     */     }
/* 530 */     if (y < 0)
/*     */     {
/* 532 */       y = 0;
/*     */     }
/*     */     
/* 535 */     GL11.glEnable(3089);
/*     */     
/* 537 */     GL11.glScissor((int)Math.floor(x * scaleW), (int)Math.floor(mc.field_71440_d - (y + height) * scaleH), (int)Math.floor((x + width) * scaleW) - (int)Math.floor(x * scaleW), (int)Math.floor(mc.field_71440_d - y * scaleH) - (int)Math.floor(mc.field_71440_d - (y + height) * scaleH));
/*     */   }
/*     */ 
/*     */   
/*     */   public static void endGlScissor() {
/* 542 */     GL11.glDisable(3089);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void renderTestStencil() {
/* 548 */     Minecraft mc = Minecraft.func_71410_x();
/* 549 */     ScaledResolution reso = new ScaledResolution(mc);
/*     */     
/* 551 */     GL11.glEnable(2960);
/*     */     
/* 553 */     GlStateManager.func_179135_a(false, false, false, false);
/* 554 */     GlStateManager.func_179132_a(false);
/*     */     
/* 556 */     GL11.glStencilFunc(512, 1, 255);
/* 557 */     GL11.glStencilOp(7681, 7680, 7680);
/*     */     
/* 559 */     GL11.glStencilMask(255);
/* 560 */     GlStateManager.func_179086_m(1024);
/*     */     
/* 562 */     drawColourOnScreen(16777215, 255, 0.0D, 0.0D, 60.0D, 60.0D, 0.0D);
/*     */     
/* 564 */     GlStateManager.func_179135_a(true, true, true, true);
/* 565 */     GlStateManager.func_179132_a(true);
/*     */     
/* 567 */     GL11.glStencilMask(0);
/*     */     
/* 569 */     GL11.glStencilFunc(514, 0, 255);
/*     */     
/* 571 */     GL11.glStencilFunc(514, 1, 255);
/*     */     
/* 573 */     drawColourOnScreen(16777215, 255, 0.0D, 0.0D, reso.func_78327_c(), reso.func_78324_d(), 0.0D);
/*     */     
/* 575 */     GL11.glDisable(2960);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void renderTestScissor() {
/* 581 */     Minecraft mc = Minecraft.func_71410_x();
/* 582 */     ScaledResolution reso1 = new ScaledResolution(mc);
/*     */     
/* 584 */     startGlScissor(reso1.func_78326_a() / 2 - 50, reso1.func_78328_b() / 2 - 50, 100, 100);
/*     */     
/* 586 */     GlStateManager.func_179094_E();
/*     */     
/* 588 */     GlStateManager.func_179109_b(-15.0F, 15.0F, 0.0F);
/*     */     
/* 590 */     drawColourOnScreen(16777215, 255, 0.0D, 0.0D, reso1.func_78327_c(), reso1.func_78324_d(), 0.0D);
/*     */     
/* 592 */     GlStateManager.func_179121_F();
/*     */     
/* 594 */     endGlScissor();
/*     */   }
/*     */   
/* 597 */   public static HashSet<Framebuffer> frameBuffers = new HashSet<>();
/*     */ 
/*     */   
/*     */   public static Framebuffer createFrameBuffer(boolean useDepth, boolean useStencil) {
/* 601 */     Framebuffer render = new Framebuffer((Minecraft.func_71410_x()).field_71443_c, (Minecraft.func_71410_x()).field_71440_d, useDepth);
/* 602 */     if (useStencil && canUseStencils())
/*     */     {
/* 604 */       render.enableStencil();
/*     */     }
/* 606 */     frameBuffers.add(render);
/* 607 */     return render;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void deleteFrameBuffer(Framebuffer buffer) {
/* 612 */     if (buffer.field_147616_f >= 0)
/*     */     {
/* 614 */       buffer.func_147608_a();
/*     */     }
/* 616 */     frameBuffers.remove(buffer);
/*     */   }
/*     */ 
/*     */   
/* 620 */   public static HashSet<RenderGlobalProxy> renderGlobalProxies = new HashSet<>();
/*     */ 
/*     */   
/*     */   public static RenderGlobalProxy requestRenderGlobalProxy() {
/* 624 */     RenderGlobalProxy proxy = null;
/* 625 */     for (RenderGlobalProxy pooledProxy : renderGlobalProxies) {
/*     */       
/* 627 */       if (pooledProxy.released) {
/*     */         
/* 629 */         proxy = pooledProxy;
/* 630 */         proxy.released = false;
/*     */         break;
/*     */       } 
/*     */     } 
/* 634 */     if (proxy == null) {
/*     */       
/* 636 */       proxy = new RenderGlobalProxy(Minecraft.func_71410_x());
/* 637 */       renderGlobalProxies.add(proxy);
/*     */     } 
/* 639 */     if (iChunUtil.eventHandlerClient.getRenderGlobalWorldInstance() != null)
/*     */     {
/* 641 */       proxy.func_72732_a(iChunUtil.eventHandlerClient.getRenderGlobalWorldInstance());
/*     */     }
/* 643 */     return proxy;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void releaseRenderGlobalProxy(RenderGlobalProxy proxy) {
/* 648 */     proxy.released = true;
/* 649 */     proxy.func_72732_a(null);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/render/RendererHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */