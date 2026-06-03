/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.client.render;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Queue;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.culling.Frustum;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.RenderGlobalProxy;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.EntityTransformationStack;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.particle.Particle;
/*     */ import net.minecraft.client.particle.ParticleManager;
/*     */ import net.minecraft.client.renderer.ActiveRenderInfo;
/*     */ import net.minecraft.client.renderer.BufferBuilder;
/*     */ import net.minecraft.client.renderer.EntityRenderer;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.RenderGlobal;
/*     */ import net.minecraft.client.renderer.RenderHelper;
/*     */ import net.minecraft.client.renderer.Tessellator;
/*     */ import net.minecraft.client.renderer.culling.ICamera;
/*     */ import net.minecraft.client.renderer.texture.TextureMap;
/*     */ import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.passive.EntityAnimal;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.BlockRenderLayer;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.client.ForgeHooksClient;
/*     */ import net.minecraftforge.client.event.EntityViewRenderEvent;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import org.lwjgl.util.glu.Project;
/*     */ 
/*     */ public class WorldPortalRenderer {
/*  41 */   public static int renderLevel = 0;
/*  42 */   public static int renderCount = 0;
/*     */   public static int frameCount;
/*  44 */   public static ArrayList<Float> rollFactor = new ArrayList<>();
/*     */ 
/*     */   
/*     */   public static float getRollFactor(int level, float partialTick) {
/*  48 */     if (level <= 0)
/*     */     {
/*  50 */       return EntityHelper.interpolateValues(WorldPortals.eventHandlerClient.prevCameraRoll, WorldPortals.eventHandlerClient.cameraRoll, partialTick);
/*     */     }
/*  52 */     if (level <= rollFactor.size()) {
/*     */       
/*  54 */       float roll = EntityHelper.interpolateValues(WorldPortals.eventHandlerClient.prevCameraRoll, WorldPortals.eventHandlerClient.cameraRoll, partialTick);
/*  55 */       for (int i = level - 1; i >= 0; i--)
/*     */       {
/*  57 */         roll += ((Float)rollFactor.get(i)).floatValue();
/*     */       }
/*  59 */       return roll;
/*     */     } 
/*  61 */     return 0.0F;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static void renderWorldPortal(Minecraft mc, WorldPortal portal, Entity ent, float[] appliedOffset, float[] appliedRotation, float partialTick) {
/*  71 */     if (RendererHelper.canUseStencils() && renderLevel <= iChunUtil.config.maxRecursion - 1 && renderCount < iChunUtil.config.maxRendersPerTick && portal.hasPair()) {
/*     */       
/*  73 */       renderLevel++;
/*  74 */       renderCount++;
/*     */ 
/*     */       
/*  77 */       GL11.glEnable(2960);
/*  78 */       GlStateManager.func_179135_a(false, false, false, false);
/*  79 */       GlStateManager.func_179132_a(true);
/*  80 */       GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */       
/*  82 */       GL11.glStencilFunc(519, iChunUtil.config.stencilValue + renderLevel, 255);
/*  83 */       if (renderLevel == 1) { GL11.glStencilOp(7680, 7680, 7681); }
/*  84 */       else { GL11.glStencilOp(7680, 7680, 7682); }
/*  85 */        GL11.glStencilMask(255);
/*     */       
/*  87 */       GL11.glClearStencil(0);
/*  88 */       if (renderLevel == 1) GlStateManager.func_179086_m(1024);
/*     */       
/*  90 */       GlStateManager.func_179090_x();
/*     */       
/*  92 */       portal.drawPlane(partialTick);
/*     */       
/*  94 */       GL11.glStencilMask(0);
/*  95 */       GL11.glStencilFunc(514, iChunUtil.config.stencilValue + renderLevel, 255);
/*     */ 
/*     */ 
/*     */       
/*  99 */       GlStateManager.func_179143_c(519);
/* 100 */       GlStateManager.func_179094_E();
/* 101 */       GlStateManager.func_179096_D();
/* 102 */       GlStateManager.func_179128_n(5889);
/* 103 */       GlStateManager.func_179094_E();
/* 104 */       GlStateManager.func_179096_D();
/* 105 */       GL11.glBegin(7);
/* 106 */       GL11.glVertex3d(1.0D, -1.0D, 1.0D);
/* 107 */       GL11.glVertex3d(1.0D, 1.0D, 1.0D);
/* 108 */       GL11.glVertex3d(-1.0D, 1.0D, 1.0D);
/* 109 */       GL11.glVertex3d(-1.0D, -1.0D, 1.0D);
/* 110 */       GL11.glEnd();
/* 111 */       GlStateManager.func_179121_F();
/* 112 */       GlStateManager.func_179128_n(5888);
/* 113 */       GlStateManager.func_179121_F();
/* 114 */       GlStateManager.func_179143_c(515);
/*     */ 
/*     */       
/* 117 */       GlStateManager.func_179135_a(true, true, true, true);
/* 118 */       GlStateManager.func_179108_z();
/* 119 */       GlStateManager.func_179098_w();
/* 120 */       GlStateManager.func_179145_e();
/*     */ 
/*     */ 
/*     */       
/* 124 */       rollFactor.add(Float.valueOf(appliedRotation[2]));
/*     */ 
/*     */       
/* 127 */       drawWorld(mc, portal, ent, appliedOffset, appliedRotation, partialTick);
/*     */ 
/*     */ 
/*     */       
/* 131 */       if (!rollFactor.isEmpty())
/*     */       {
/* 133 */         rollFactor.remove(rollFactor.size() - 1);
/*     */       }
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 139 */       GlStateManager.func_179090_x();
/* 140 */       GL11.glColorMask(false, false, false, false);
/* 141 */       if (renderLevel > 1) {
/*     */         
/* 143 */         GL11.glStencilFunc(519, iChunUtil.config.stencilValue + renderLevel - 1, 255);
/* 144 */         GL11.glStencilOp(7680, 7680, 7683);
/* 145 */         GL11.glStencilMask(255);
/*     */       } 
/* 147 */       portal.drawPlane(partialTick);
/* 148 */       if (renderLevel > 1) {
/*     */         
/* 150 */         GL11.glStencilMask(0);
/* 151 */         GL11.glStencilFunc(514, iChunUtil.config.stencilValue + renderLevel - 1, 255);
/*     */       } 
/* 153 */       GL11.glColorMask(true, true, true, true);
/* 154 */       GlStateManager.func_179098_w();
/*     */       
/* 156 */       if (renderLevel == 1) GL11.glDisable(2960);
/*     */       
/* 158 */       renderLevel--;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private static void drawWorld(Minecraft mc, WorldPortal worldPortal, Entity renderer, float[] posOffset, float[] rotOffset, float partialTick) {
/* 164 */     WorldPortal pair = worldPortal.getPair();
/*     */     
/* 166 */     TileEntityRendererDispatcher.field_147556_a.drawBatch(MinecraftForgeClient.getRenderPass());
/*     */     
/* 168 */     GlStateManager.func_179094_E();
/* 169 */     GlStateManager.func_179096_D();
/* 170 */     GlStateManager.func_179124_c(1.0F, 1.0F, 1.0F);
/* 171 */     boolean hideGui = mc.field_71474_y.field_74319_N;
/* 172 */     mc.field_71474_y.field_74319_N = true;
/*     */     
/* 174 */     double cameraZoom = mc.field_71460_t.field_78503_V;
/* 175 */     mc.field_71460_t.field_78503_V = 1.0125000476837158D;
/*     */     
/* 177 */     int renderDist = mc.field_71474_y.field_151451_c;
/* 178 */     mc.field_71474_y.field_151451_c = worldPortal.getRenderDistanceChunks();
/*     */     
/* 180 */     RenderGlobal global = mc.field_71438_f;
/* 181 */     mc.field_71438_f = (RenderGlobal)WorldPortals.eventHandlerClient.renderGlobalProxy;
/* 182 */     WorldPortals.eventHandlerClient.renderGlobalProxy.field_72773_u = global.field_72773_u;
/* 183 */     WorldPortals.eventHandlerClient.renderGlobalProxy.bindViewFrustum(pair);
/* 184 */     WorldPortals.eventHandlerClient.renderGlobalProxy.field_147595_R = true;
/* 185 */     WorldPortals.eventHandlerClient.renderGlobalProxy.storePlayerInfo();
/*     */     
/* 187 */     AxisAlignedBB pairFlatPlane = pair.getFlatPlane();
/* 188 */     double destX = (pairFlatPlane.field_72336_d + pairFlatPlane.field_72340_a) / 2.0D;
/* 189 */     double destY = (pairFlatPlane.field_72337_e + pairFlatPlane.field_72338_b) / 2.0D;
/* 190 */     double destZ = (pairFlatPlane.field_72334_f + pairFlatPlane.field_72339_c) / 2.0D;
/*     */     
/* 192 */     if (mc.field_71474_y.field_74320_O == 0) {
/*     */       
/* 194 */       ItemStack usable = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.field_71439_g);
/* 195 */       if (!usable.func_190926_b())
/*     */       {
/* 197 */         mc.field_71439_g.func_184598_c(usable.equals(mc.field_71439_g.func_184586_b(EnumHand.MAIN_HAND)) ? EnumHand.MAIN_HAND : EnumHand.OFF_HAND);
/*     */       }
/*     */     } 
/*     */     
/* 201 */     EntityTransformationStack ets = (new EntityTransformationStack(renderer)).moveEntity(destX, destY, destZ, posOffset, rotOffset, partialTick);
/* 202 */     drawWorld(WorldPortals.eventHandlerClient.renderGlobalProxy, renderer, worldPortal, pair, partialTick);
/* 203 */     ets.pop();
/*     */     
/* 205 */     if (mc.field_71474_y.field_74320_O == 0)
/*     */     {
/* 207 */       if (!ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.field_71439_g).func_190926_b())
/*     */       {
/* 209 */         mc.field_71439_g.func_184602_cy();
/*     */       }
/*     */     }
/*     */     
/* 213 */     mc.field_71474_y.field_151451_c = renderDist;
/* 214 */     mc.field_71438_f = global;
/*     */     
/* 216 */     mc.field_71460_t.field_78503_V = cameraZoom;
/* 217 */     mc.field_71474_y.field_74319_N = hideGui;
/*     */     
/* 219 */     ForgeHooksClient.setRenderPass(0);
/*     */     
/* 221 */     double d0 = renderer.field_70142_S + (renderer.field_70165_t - renderer.field_70142_S) * partialTick;
/* 222 */     double d1 = renderer.field_70137_T + (renderer.field_70163_u - renderer.field_70137_T) * partialTick;
/* 223 */     double d2 = renderer.field_70136_U + (renderer.field_70161_v - renderer.field_70136_U) * partialTick;
/*     */ 
/*     */ 
/*     */     
/* 227 */     if (renderLevel > 1) {
/*     */       
/* 229 */       WorldPortals.eventHandlerClient.renderGlobalProxy.bindViewFrustum(pair);
/* 230 */       WorldPortals.eventHandlerClient.renderGlobalProxy.field_174996_N.func_178004_a(d0, d1, d2);
/*     */       
/* 232 */       WorldPortals.eventHandlerClient.renderGlobalProxy.field_174997_H = renderer.field_70165_t;
/* 233 */       WorldPortals.eventHandlerClient.renderGlobalProxy.field_174998_I = renderer.field_70163_u;
/* 234 */       WorldPortals.eventHandlerClient.renderGlobalProxy.field_174999_J = renderer.field_70161_v;
/* 235 */       WorldPortals.eventHandlerClient.renderGlobalProxy.field_175000_K = renderer.field_70125_A;
/* 236 */       WorldPortals.eventHandlerClient.renderGlobalProxy.field_174994_L = renderer.field_70177_z;
/*     */     } 
/*     */ 
/*     */     
/* 240 */     TileEntityRendererDispatcher.field_147556_a.func_190056_a((World)mc.field_71441_e, mc.func_110434_K(), mc.field_71466_p, renderer, mc.field_71476_x, partialTick);
/* 241 */     mc.func_175598_ae().func_180597_a((World)mc.field_71441_e, mc.field_71466_p, renderer, mc.field_147125_j, mc.field_71474_y, partialTick);
/* 242 */     (mc.func_175598_ae()).field_78725_b = d0;
/* 243 */     (mc.func_175598_ae()).field_78726_c = d1;
/* 244 */     (mc.func_175598_ae()).field_78723_d = d2;
/* 245 */     TileEntityRendererDispatcher.field_147554_b = d0;
/* 246 */     TileEntityRendererDispatcher.field_147555_c = d1;
/* 247 */     TileEntityRendererDispatcher.field_147552_d = d2;
/* 248 */     ActiveRenderInfo.func_74583_a((EntityPlayer)mc.field_71439_g, false);
/* 249 */     ClippingHelperPortal.getInstance();
/* 250 */     Particle.field_70556_an = d0;
/* 251 */     Particle.field_70554_ao = d1;
/* 252 */     Particle.field_70555_ap = d2;
/* 253 */     Particle.field_190016_K = renderer.func_70676_i(partialTick);
/*     */     
/* 255 */     GlStateManager.func_179121_F();
/*     */     
/* 257 */     TileEntityRendererDispatcher.field_147556_a.preDrawBatch();
/*     */   }
/*     */ 
/*     */   
/*     */   private static void drawWorld(RenderGlobalProxy renderglobal, Entity entity, WorldPortal portal, WorldPortal pair, float partialTick) {
/* 262 */     Minecraft mc = Minecraft.func_71410_x();
/* 263 */     ParticleManager particlemanager = mc.field_71452_i;
/* 264 */     GlStateManager.func_179089_o();
/* 265 */     GlStateManager.func_179083_b(0, 0, mc.field_71443_c, mc.field_71440_d);
/* 266 */     GlStateManager.func_179082_a(0.0F, 0.0F, 0.0F, 0.0F);
/*     */     
/* 268 */     GlStateManager.func_179098_w();
/* 269 */     GlStateManager.func_179135_a(true, true, true, true);
/* 270 */     GlStateManager.func_179145_e();
/* 271 */     GlStateManager.func_179106_n();
/* 272 */     GlStateManager.func_179141_d();
/* 273 */     GlStateManager.func_179092_a(516, 0.1F);
/*     */     
/* 275 */     double d0 = entity.field_70142_S + (entity.field_70165_t - entity.field_70142_S) * partialTick;
/* 276 */     double d1 = entity.field_70137_T + (entity.field_70163_u - entity.field_70137_T) * partialTick;
/* 277 */     double d2 = entity.field_70136_U + (entity.field_70161_v - entity.field_70136_U) * partialTick;
/*     */     
/* 279 */     setupCameraTransform(mc, mc.field_71460_t, entity, partialTick, 2);
/*     */     
/* 281 */     ActiveRenderInfo.func_74583_a((EntityPlayer)mc.field_71439_g, false);
/* 282 */     ClippingHelperPortal.getInstance();
/*     */     
/* 284 */     Frustum frustum = new Frustum();
/* 285 */     frustum.func_78547_a(d0, d1, d2);
/*     */     
/* 287 */     RenderHelper.func_74518_a();
/*     */     
/* 289 */     if (mc.field_71474_y.field_151451_c >= 4) {
/*     */       
/* 291 */       mc.field_71460_t.func_78468_a(-1, partialTick);
/* 292 */       GlStateManager.func_179128_n(5889);
/* 293 */       GlStateManager.func_179096_D();
/* 294 */       Project.gluPerspective(mc.field_71460_t.func_78481_a(partialTick, true), mc.field_71443_c / mc.field_71440_d, 0.05F, mc.field_71460_t.field_78530_s * 2.0F);
/* 295 */       GlStateManager.func_179128_n(5888);
/* 296 */       renderglobal.func_174976_a(partialTick, 2);
/* 297 */       GlStateManager.func_179128_n(5889);
/* 298 */       GlStateManager.func_179096_D();
/* 299 */       Project.gluPerspective(mc.field_71460_t.func_78481_a(partialTick, true), mc.field_71443_c / mc.field_71440_d, 0.05F, mc.field_71460_t.field_78530_s * MathHelper.field_180189_a);
/* 300 */       GlStateManager.func_179128_n(5888);
/*     */     } 
/*     */     
/* 303 */     mc.field_71460_t.func_78468_a(0, partialTick);
/* 304 */     GlStateManager.func_179103_j(7425);
/*     */     
/* 306 */     if (entity.field_70163_u + entity.func_70047_e() < 128.0D)
/*     */     {
/* 308 */       mc.field_71460_t.func_180437_a((RenderGlobal)renderglobal, partialTick, 2, d0, d1, d2);
/*     */     }
/*     */     
/* 311 */     mc.field_71460_t.func_78468_a(0, partialTick);
/* 312 */     mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
/* 313 */     RenderHelper.func_74518_a();
/* 314 */     renderglobal.func_174970_a(entity, partialTick, (ICamera)frustum, frameCount++, mc.field_71439_g.func_175149_v());
/*     */     
/* 316 */     int j = Math.min(Minecraft.func_175610_ah(), mc.field_71474_y.field_74350_i);
/* 317 */     j = Math.max(j, 60);
/* 318 */     long l = Math.max((1000000000 / j / 4), 0L);
/* 319 */     mc.field_71438_f.func_174967_a(System.nanoTime() + l);
/*     */     
/* 321 */     GlStateManager.func_179128_n(5888);
/* 322 */     GlStateManager.func_179094_E();
/* 323 */     GlStateManager.func_179118_c();
/* 324 */     renderglobal.func_174977_a(BlockRenderLayer.SOLID, partialTick, 2, entity);
/* 325 */     GlStateManager.func_179141_d();
/* 326 */     renderglobal.func_174977_a(BlockRenderLayer.CUTOUT_MIPPED, partialTick, 2, entity);
/* 327 */     mc.func_110434_K().func_110581_b(TextureMap.field_110575_b).func_174936_b(false, false);
/* 328 */     renderglobal.func_174977_a(BlockRenderLayer.CUTOUT, partialTick, 2, entity);
/* 329 */     mc.func_110434_K().func_110581_b(TextureMap.field_110575_b).func_174935_a();
/* 330 */     GlStateManager.func_179103_j(7424);
/* 331 */     GlStateManager.func_179092_a(516, 0.1F);
/*     */     
/* 333 */     GlStateManager.func_179128_n(5888);
/* 334 */     GlStateManager.func_179121_F();
/* 335 */     GlStateManager.func_179094_E();
/* 336 */     RenderHelper.func_74519_b();
/* 337 */     ForgeHooksClient.setRenderPass(0);
/* 338 */     renderglobal.renderEntities(entity, (ICamera)frustum, partialTick, portal, pair);
/* 339 */     ForgeHooksClient.setRenderPass(0);
/* 340 */     RenderHelper.func_74518_a();
/* 341 */     mc.field_71460_t.func_175072_h();
/* 342 */     GlStateManager.func_179128_n(5888);
/* 343 */     GlStateManager.func_179121_F();
/* 344 */     GlStateManager.func_179094_E();
/*     */     
/* 346 */     GlStateManager.func_179128_n(5888);
/* 347 */     GlStateManager.func_179121_F();
/*     */     
/* 349 */     GlStateManager.func_179147_l();
/* 350 */     GlStateManager.func_187428_a(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
/* 351 */     mc.func_110434_K().func_110581_b(TextureMap.field_110575_b).func_174936_b(false, false);
/* 352 */     renderglobal.func_174981_a(Tessellator.func_178181_a(), Tessellator.func_178181_a().func_178180_c(), entity, partialTick);
/* 353 */     mc.func_110434_K().func_110581_b(TextureMap.field_110575_b).func_174935_a();
/* 354 */     GlStateManager.func_179084_k();
/*     */     
/* 356 */     mc.field_71460_t.func_180436_i();
/* 357 */     Particle.field_70556_an = d0;
/* 358 */     Particle.field_70554_ao = d1;
/* 359 */     Particle.field_70555_ap = d2;
/* 360 */     Particle.field_190016_K = entity.func_70676_i(partialTick);
/* 361 */     float f = 0.017453292F;
/* 362 */     float f1 = MathHelper.func_76134_b(entity.field_70177_z * 0.017453292F);
/* 363 */     float f2 = MathHelper.func_76126_a(entity.field_70177_z * 0.017453292F);
/* 364 */     float f3 = -f2 * MathHelper.func_76126_a(entity.field_70125_A * 0.017453292F);
/* 365 */     float f4 = f1 * MathHelper.func_76126_a(entity.field_70125_A * 0.017453292F);
/* 366 */     float f5 = MathHelper.func_76134_b(entity.field_70125_A * 0.017453292F);
/*     */     
/* 368 */     for (int i = 0; i < 2; i++) {
/*     */       
/* 370 */       Queue<Particle> queue = particlemanager.field_78876_b[3][i];
/*     */       
/* 372 */       if (!queue.isEmpty()) {
/*     */         
/* 374 */         Tessellator tessellator = Tessellator.func_178181_a();
/* 375 */         BufferBuilder bufferbuilder = tessellator.func_178180_c();
/*     */         
/* 377 */         for (Particle particle : queue) {
/*     */           
/* 379 */           if (!portal.getCullRender() || canDrawParticle(particle, pair.getFaceOn(), pair.getPos()))
/*     */           {
/* 381 */             particle.func_180434_a(bufferbuilder, entity, partialTick, f1, f5, f2, f3, f4);
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/* 386 */     RenderHelper.func_74518_a();
/* 387 */     mc.field_71460_t.func_78468_a(0, partialTick);
/*     */     
/* 389 */     float ff = ActiveRenderInfo.func_178808_b();
/* 390 */     float ff1 = ActiveRenderInfo.func_178803_d();
/* 391 */     float ff2 = ActiveRenderInfo.func_178805_e();
/* 392 */     float ff3 = ActiveRenderInfo.func_178807_f();
/* 393 */     float ff4 = ActiveRenderInfo.func_178809_c();
/* 394 */     GlStateManager.func_179147_l();
/* 395 */     GlStateManager.func_187401_a(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
/* 396 */     GlStateManager.func_179092_a(516, 0.003921569F);
/*     */     
/* 398 */     for (int i_nf = 0; i_nf < 3; i_nf++) {
/*     */       
/* 400 */       int k = i_nf;
/*     */       
/* 402 */       for (int jj = 0; jj < 2; jj++) {
/*     */         
/* 404 */         if (!particlemanager.field_78876_b[k][jj].isEmpty()) {
/*     */           
/* 406 */           switch (jj) {
/*     */             
/*     */             case 0:
/* 409 */               GlStateManager.func_179132_a(false);
/*     */               break;
/*     */             case 1:
/* 412 */               GlStateManager.func_179132_a(true);
/*     */               break;
/*     */           } 
/* 415 */           switch (k) {
/*     */ 
/*     */             
/*     */             default:
/* 419 */               mc.func_110434_K().func_110577_a(ParticleManager.field_110737_b);
/*     */               break;
/*     */             case 1:
/* 422 */               mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
/*     */               break;
/*     */           } 
/* 425 */           GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 426 */           Tessellator tessellator = Tessellator.func_178181_a();
/* 427 */           BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 428 */           bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_181704_d);
/*     */           
/* 430 */           for (Particle particle : particlemanager.field_78876_b[k][jj]) {
/*     */             
/* 432 */             if (!portal.getCullRender() || canDrawParticle(particle, pair.getFaceOn(), pair.getPos()))
/*     */             {
/* 434 */               particle.func_180434_a(bufferbuilder, entity, partialTick, ff, ff4, ff1, ff2, ff3);
/*     */             }
/*     */           } 
/*     */           
/* 438 */           tessellator.func_78381_a();
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 443 */     GlStateManager.func_179132_a(true);
/* 444 */     GlStateManager.func_179084_k();
/* 445 */     GlStateManager.func_179092_a(516, 0.1F);
/*     */     
/* 447 */     mc.field_71460_t.func_175072_h();
/*     */     
/* 449 */     GlStateManager.func_179132_a(false);
/* 450 */     GlStateManager.func_179089_o();
/* 451 */     mc.field_71460_t.func_78474_d(partialTick);
/* 452 */     GlStateManager.func_179132_a(true);
/* 453 */     renderglobal.func_180449_a(entity, partialTick);
/* 454 */     GlStateManager.func_179084_k();
/* 455 */     GlStateManager.func_179089_o();
/* 456 */     GlStateManager.func_179120_a(770, 771, 1, 0);
/* 457 */     GlStateManager.func_179092_a(516, 0.1F);
/* 458 */     mc.field_71460_t.func_78468_a(0, partialTick);
/* 459 */     GlStateManager.func_179147_l();
/* 460 */     GlStateManager.func_179132_a(false);
/* 461 */     mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
/* 462 */     GlStateManager.func_179103_j(7425);
/* 463 */     renderglobal.func_174977_a(BlockRenderLayer.TRANSLUCENT, partialTick, 2, entity);
/* 464 */     RenderHelper.func_74519_b();
/* 465 */     ForgeHooksClient.setRenderPass(1);
/* 466 */     renderglobal.renderEntities(entity, (ICamera)frustum, partialTick, portal, pair);
/* 467 */     ForgeHooksClient.setRenderPass(-1);
/* 468 */     RenderHelper.func_74518_a();
/* 469 */     GlStateManager.func_179103_j(7424);
/* 470 */     GlStateManager.func_179132_a(true);
/* 471 */     GlStateManager.func_179089_o();
/* 472 */     GlStateManager.func_179084_k();
/* 473 */     GlStateManager.func_179106_n();
/*     */     
/* 475 */     if (entity.field_70163_u + entity.func_70047_e() >= 128.0D)
/*     */     {
/* 477 */       mc.field_71460_t.func_180437_a((RenderGlobal)renderglobal, partialTick, 2, d0, d1, d2);
/*     */     }
/*     */     
/* 480 */     ForgeHooksClient.dispatchRenderLast((RenderGlobal)renderglobal, partialTick);
/*     */     
/* 482 */     RenderHelper.func_74519_b();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private static void setupCameraTransform(Minecraft mc, EntityRenderer entityRenderer, Entity entity, float partialTicks, int pass) {
/* 488 */     entityRenderer.field_78530_s = (mc.field_71474_y.field_151451_c * 16);
/* 489 */     GlStateManager.func_179128_n(5889);
/* 490 */     GlStateManager.func_179096_D();
/* 491 */     float f = 0.07F;
/*     */     
/* 493 */     if (mc.field_71474_y.field_74337_g)
/*     */     {
/* 495 */       GlStateManager.func_179109_b(-(pass * 2 - 1) * f, 0.0F, 0.0F);
/*     */     }
/*     */     
/* 498 */     if (entityRenderer.field_78503_V != 1.0D) {
/*     */       
/* 500 */       GlStateManager.func_179109_b((float)entityRenderer.field_78502_W, (float)-entityRenderer.field_78509_X, 0.0F);
/* 501 */       GlStateManager.func_179139_a(entityRenderer.field_78503_V, entityRenderer.field_78503_V, 1.0D);
/*     */     } 
/*     */     
/* 504 */     Project.gluPerspective(entityRenderer.func_78481_a(partialTicks, true), mc.field_71443_c / mc.field_71440_d, 0.05F, entityRenderer.field_78530_s * MathHelper.field_180189_a);
/* 505 */     GlStateManager.func_179128_n(5888);
/* 506 */     GlStateManager.func_179096_D();
/*     */     
/* 508 */     if (mc.field_71474_y.field_74337_g)
/*     */     {
/* 510 */       GlStateManager.func_179109_b((pass * 2 - 1) * 0.1F, 0.0F, 0.0F);
/*     */     }
/*     */     
/* 513 */     entityRenderer.func_78482_e(partialTicks);
/*     */     
/* 515 */     if (mc.field_71474_y.field_74336_f)
/*     */     {
/* 517 */       entityRenderer.func_78475_f(partialTicks);
/*     */     }
/*     */     
/* 520 */     float eyeHeight = entity.func_70047_e();
/*     */     
/* 522 */     if (entity instanceof EntityLivingBase && ((EntityLivingBase)entity).func_70608_bn()) {
/*     */       
/* 524 */       eyeHeight = (float)(eyeHeight + 1.0D);
/* 525 */       GlStateManager.func_179109_b(0.0F, 0.3F, 0.0F);
/*     */       
/* 527 */       if (!mc.field_71474_y.field_74325_U)
/*     */       {
/* 529 */         BlockPos blockpos = new BlockPos(entity);
/* 530 */         IBlockState iblockstate = mc.field_71441_e.func_180495_p(blockpos);
/* 531 */         ForgeHooksClient.orientBedCamera((IBlockAccess)mc.field_71441_e, blockpos, iblockstate, entity);
/*     */ 
/*     */         
/* 534 */         GlStateManager.func_179114_b(entity.field_70126_B + (entity.field_70177_z - entity.field_70126_B) * partialTicks + 180.0F, 0.0F, -1.0F, 0.0F);
/* 535 */         GlStateManager.func_179114_b(entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks, -1.0F, 0.0F, 0.0F);
/*     */       }
/*     */     
/* 538 */     } else if (mc.field_71474_y.field_74320_O > 0) {
/*     */       
/* 540 */       entityRenderer.getClass(); double d3 = (entityRenderer.field_78491_C + (4.0F - entityRenderer.field_78491_C) * partialTicks);
/*     */       
/* 542 */       if (mc.field_71474_y.field_74325_U)
/*     */       {
/* 544 */         GlStateManager.func_179109_b(0.0F, 0.0F, (float)-d3);
/*     */       }
/*     */       else
/*     */       {
/* 548 */         float f1 = entity.field_70177_z;
/* 549 */         float f2 = entity.field_70125_A;
/*     */         
/* 551 */         if (mc.field_71474_y.field_74320_O == 2)
/*     */         {
/* 553 */           f2 += 180.0F;
/*     */         }
/*     */         
/* 556 */         if (entityRenderer.field_78531_r.field_71474_y.field_74320_O == 2)
/*     */         {
/* 558 */           GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/*     */         }
/*     */         
/* 561 */         GlStateManager.func_179114_b(entity.field_70125_A - f2, 1.0F, 0.0F, 0.0F);
/* 562 */         GlStateManager.func_179114_b(entity.field_70177_z - f1, 0.0F, 1.0F, 0.0F);
/* 563 */         GlStateManager.func_179109_b(0.0F, 0.0F, (float)-d3);
/* 564 */         GlStateManager.func_179114_b(f1 - entity.field_70177_z, 0.0F, 1.0F, 0.0F);
/* 565 */         GlStateManager.func_179114_b(f2 - entity.field_70125_A, 1.0F, 0.0F, 0.0F);
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 570 */       GlStateManager.func_179109_b(0.0F, 0.0F, 0.05F);
/*     */     } 
/*     */     
/* 573 */     if (!mc.field_71474_y.field_74325_U) {
/*     */       
/* 575 */       float yaw = entity.field_70126_B + (entity.field_70177_z - entity.field_70126_B) * partialTicks + 180.0F;
/* 576 */       float pitch = entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks;
/* 577 */       float roll = getRollFactor(renderLevel, partialTicks);
/* 578 */       if (entity instanceof EntityAnimal) {
/*     */         
/* 580 */         EntityAnimal entityanimal = (EntityAnimal)entity;
/* 581 */         yaw = entityanimal.field_70758_at + (entityanimal.field_70759_as - entityanimal.field_70758_at) * partialTicks + 180.0F;
/*     */       } 
/* 583 */       IBlockState state = ActiveRenderInfo.func_186703_a((World)entityRenderer.field_78531_r.field_71441_e, entity, partialTicks);
/* 584 */       EntityViewRenderEvent.CameraSetup event = new EntityViewRenderEvent.CameraSetup(entityRenderer, entity, state, partialTicks, yaw, pitch, roll);
/* 585 */       MinecraftForge.EVENT_BUS.post((Event)event);
/* 586 */       GlStateManager.func_179114_b(event.getRoll(), 0.0F, 0.0F, 1.0F);
/* 587 */       GlStateManager.func_179114_b(event.getPitch(), 1.0F, 0.0F, 0.0F);
/* 588 */       GlStateManager.func_179114_b(event.getYaw(), 0.0F, 1.0F, 0.0F);
/*     */     } 
/*     */     
/* 591 */     GlStateManager.func_179109_b(0.0F, -eyeHeight, 0.0F);
/* 592 */     double d0 = entity.field_70169_q + (entity.field_70165_t - entity.field_70169_q) * partialTicks;
/* 593 */     double d1 = entity.field_70167_r + (entity.field_70163_u - entity.field_70167_r) * partialTicks + eyeHeight;
/* 594 */     double d2 = entity.field_70166_s + (entity.field_70161_v - entity.field_70166_s) * partialTicks;
/* 595 */     entityRenderer.field_78500_U = mc.field_71438_f.func_72721_a(d0, d1, d2, partialTicks);
/*     */     
/* 597 */     if (entityRenderer.field_175078_W)
/*     */     {
/* 599 */       switch (entityRenderer.field_175079_V) {
/*     */         
/*     */         case 0:
/* 602 */           GlStateManager.func_179114_b(90.0F, 0.0F, 1.0F, 0.0F);
/*     */           break;
/*     */         case 1:
/* 605 */           GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/*     */           break;
/*     */         case 2:
/* 608 */           GlStateManager.func_179114_b(-90.0F, 0.0F, 1.0F, 0.0F);
/*     */           break;
/*     */         case 3:
/* 611 */           GlStateManager.func_179114_b(90.0F, 1.0F, 0.0F, 0.0F);
/*     */           break;
/*     */         case 4:
/* 614 */           GlStateManager.func_179114_b(-90.0F, 1.0F, 0.0F, 0.0F);
/*     */           break;
/*     */       } 
/*     */     }
/*     */   }
/*     */   
/*     */   private static boolean canDrawParticle(Particle ent, EnumFacing face, BlockPos pos) {
/* 621 */     return ((face.func_82601_c() >= 0 || ent.field_187126_f <= (pos.func_177958_n() + 2)) && (face.func_82601_c() <= 0 || ent.field_187126_f >= (pos.func_177958_n() - 1)) && (face.func_96559_d() >= 0 || ((ent.func_187116_l()).field_72337_e + (ent.func_187116_l()).field_72338_b) / 2.0D <= (pos.func_177956_o() + 2)) && (face.func_96559_d() <= 0 || ((ent.func_187116_l()).field_72337_e + (ent.func_187116_l()).field_72338_b) / 2.0D >= (pos.func_177956_o() - 1)) && (face.func_82599_e() >= 0 || ent.field_187128_h <= (pos.func_177952_p() + 2)) && (face.func_82599_e() <= 0 || ent.field_187128_h >= (pos.func_177952_p() - 1)));
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/render/WorldPortalRenderer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */