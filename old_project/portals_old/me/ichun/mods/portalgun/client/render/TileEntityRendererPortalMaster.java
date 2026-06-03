/*     */ package me.ichun.mods.portalgun.client.render;
/*     */ 
/*     */ import java.io.InputStream;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.client.render.ShaderHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.EntityTransformationStack;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.renderer.BufferBuilder;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.Tessellator;
/*     */ import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
/*     */ import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraftforge.client.MinecraftForgeClient;
/*     */ import org.apache.commons.io.IOUtils;
/*     */ import org.lwjgl.opengl.ARBShaderObjects;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import org.lwjgl.opengl.GL20;
/*     */ 
/*     */ public class TileEntityRendererPortalMaster
/*     */   extends TileEntitySpecialRenderer<TilePortalMaster> {
/*  39 */   public static final ResourceLocation texPortalOpen = new ResourceLocation("portalgun", "textures/blocks/portalopen.png");
/*  40 */   public static final ResourceLocation texPortalClosed = new ResourceLocation("portalgun", "textures/blocks/portalclose.png");
/*  41 */   public static final ResourceLocation texPortalOutline = new ResourceLocation("portalgun", "textures/blocks/portaloutline.png");
/*  42 */   public static final ResourceLocation texPortalOutlineFancy = new ResourceLocation("portalgun", "textures/blocks/portaloutlinefancy.png");
/*     */ 
/*     */ 
/*     */   
/*     */   public void render(TilePortalMaster selfTe, double x, double y, double z, float partialTick, int destroyStage, float alpha) {
/*  47 */     Minecraft mc = Minecraft.func_71410_x();
/*     */     
/*  49 */     int renderPass = MinecraftForgeClient.getRenderPass();
/*     */     
/*  51 */     if (mc.field_71474_y.field_74320_O == 2) {
/*     */       
/*  53 */       GlStateManager.func_179094_E();
/*  54 */       GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/*     */     } 
/*     */     
/*  57 */     for (Map.Entry<EnumFacing, PortalPlacement> e : (Iterable<Map.Entry<EnumFacing, PortalPlacement>>)selfTe.portals.entrySet()) {
/*     */       
/*  59 */       PortalPlacement self = e.getValue();
/*  60 */       if (!self.getPortal().getPos().equals(selfTe.func_174877_v()) || !self.setup) {
/*     */         continue;
/*     */       }
/*     */ 
/*     */       
/*  65 */       boolean renderFront = (self.shouldRenderFront(mc.func_175606_aa(), partialTick) || renderPass == 1);
/*     */       
/*  67 */       if (renderPass == 0) {
/*     */         
/*  69 */         boolean renderOutline = false;
/*  70 */         if (!mc.field_71474_y.field_74319_N) {
/*     */           
/*  72 */           Entity renderer = mc.func_175606_aa();
/*  73 */           if (renderer instanceof EntityLivingBase) {
/*     */             
/*  75 */             EntityLivingBase living = (EntityLivingBase)renderer;
/*  76 */             ItemStack is = ItemHandler.getUsableDualHandedItem(living);
/*  77 */             if (is.func_77973_b() == PortalGun.itemPortalGun && is.func_77978_p() != null) {
/*     */               
/*  79 */               NBTTagCompound tag = is.func_77978_p();
/*  80 */               if ((self.getPortal()).uuid.equals(tag.func_74779_i("uuid")) && (self.getPortal()).channelName.equals(tag.func_74779_i("channelName")))
/*     */               {
/*  82 */                 renderOutline = true;
/*     */               }
/*     */             } 
/*     */           } 
/*     */         } 
/*     */         
/*  88 */         if (!renderOutline && !renderFront) {
/*     */           continue;
/*     */         }
/*     */ 
/*     */         
/*  93 */         GlStateManager.func_179094_E();
/*  94 */         double offsetX = (self.getPosition()).field_72450_a - selfTe.func_174877_v().func_177958_n();
/*  95 */         double offsetY = (self.getPosition()).field_72448_b - selfTe.func_174877_v().func_177956_o();
/*  96 */         double offsetZ = (self.getPosition()).field_72449_c - selfTe.func_174877_v().func_177952_p();
/*  97 */         GlStateManager.func_179137_b(x + offsetX, y + offsetY, z + offsetZ);
/*     */         
/*  99 */         if (renderFront && self.hasPair()) {
/*     */           
/* 101 */           Entity entity = mc.func_175606_aa();
/*     */ 
/*     */ 
/*     */           
/* 105 */           GlStateManager.func_179090_x();
/* 106 */           GlStateManager.func_179133_A();
/* 107 */           GlStateManager.func_179140_f();
/*     */           
/* 109 */           AxisAlignedBB flatPlane = self.getFlatPlane();
/* 110 */           double centerX = (flatPlane.field_72336_d + flatPlane.field_72340_a) / 2.0D;
/* 111 */           double centerY = (flatPlane.field_72337_e + flatPlane.field_72338_b) / 2.0D;
/* 112 */           double centerZ = (flatPlane.field_72334_f + flatPlane.field_72339_c) / 2.0D;
/*     */           
/* 114 */           PortalPlacement pair = (PortalPlacement)self.getPair();
/* 115 */           AxisAlignedBB pairFlatPlane = pair.getFlatPlane();
/* 116 */           double destX = (pairFlatPlane.field_72336_d + pairFlatPlane.field_72340_a) / 2.0D;
/* 117 */           double destY = (pairFlatPlane.field_72337_e + pairFlatPlane.field_72338_b) / 2.0D;
/* 118 */           double destZ = (pairFlatPlane.field_72334_f + pairFlatPlane.field_72339_c) / 2.0D;
/*     */           
/* 120 */           float[] appliedOffset = self.getQuaternionFormula().applyPositionalRotation(new float[] { EntityHelper.interpolateValues((float)(mc.func_175606_aa()).field_70169_q, (float)(mc.func_175606_aa()).field_70165_t, partialTick) - (float)centerX, EntityHelper.interpolateValues((float)(mc.func_175606_aa()).field_70167_r, (float)(mc.func_175606_aa()).field_70163_u, partialTick) + mc.func_175606_aa().func_70047_e() - (float)centerY, EntityHelper.interpolateValues((float)(mc.func_175606_aa()).field_70166_s, (float)(mc.func_175606_aa()).field_70161_v, partialTick) - (float)centerZ });
/* 121 */           float[] appliedRotation = self.getQuaternionFormula().applyRotationalRotation(new float[] { EntityHelper.interpolateValues((mc.func_175606_aa()).field_70126_B, (mc.func_175606_aa()).field_70177_z, partialTick), EntityHelper.interpolateValues((mc.func_175606_aa()).field_70127_C, (mc.func_175606_aa()).field_70125_A, partialTick), WorldPortalRenderer.getRollFactor(WorldPortalRenderer.renderLevel, partialTick) });
/*     */           
/* 123 */           EntityTransformationStack ets = (new EntityTransformationStack(entity)).moveEntity(destX, destY, destZ, new float[] { 0.0F, 0.0F, 0.0F }, appliedRotation, partialTick);
/* 124 */           mc.field_71460_t.func_78466_h(partialTick);
/* 125 */           ets.reset();
/*     */ 
/*     */           
/* 128 */           GlStateManager.func_179089_o();
/* 129 */           GlStateManager.func_179131_c(mc.field_71460_t.field_175080_Q, mc.field_71460_t.field_175082_R, mc.field_71460_t.field_175081_S, 1.0F);
/* 130 */           self.drawPlane(partialTick);
/*     */           
/* 132 */           if (PortalGun.config.seeThroughPortals == 1 && RendererHelper.canUseStencils())
/*     */           {
/* 134 */             WorldPortalRenderer.renderWorldPortal(mc, (WorldPortal)self, entity, appliedOffset, appliedRotation, partialTick);
/*     */           }
/*     */ 
/*     */           
/* 138 */           GlStateManager.func_179098_w();
/*     */         } 
/*     */         
/* 141 */         drawPortalBorderAndOutline(self, renderFront, renderOutline, partialTick, renderPass);
/*     */         
/* 143 */         GlStateManager.func_179121_F(); continue;
/*     */       } 
/* 145 */       if (renderPass == 1 && renderFront) {
/*     */         
/* 147 */         GlStateManager.func_179094_E();
/* 148 */         double offsetX = (self.getPosition()).field_72450_a - selfTe.func_174877_v().func_177958_n();
/* 149 */         double offsetY = (self.getPosition()).field_72448_b - selfTe.func_174877_v().func_177956_o();
/* 150 */         double offsetZ = (self.getPosition()).field_72449_c - selfTe.func_174877_v().func_177952_p();
/* 151 */         GlStateManager.func_179137_b(x + offsetX, y + offsetY, z + offsetZ);
/*     */ 
/*     */         
/* 154 */         drawPortalBorderAndOutline(self, true, false, partialTick, renderPass);
/*     */         
/* 156 */         GlStateManager.func_179121_F();
/*     */       } 
/*     */     } 
/* 159 */     if (mc.field_71474_y.field_74320_O == 2)
/*     */     {
/* 161 */       GlStateManager.func_179121_F();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void drawPortalBorderAndOutline(PortalPlacement self, boolean renderFront, boolean renderOutline, float partialTick, int pass) {
/* 167 */     GlStateManager.func_179094_E();
/*     */ 
/*     */     
/* 170 */     GlStateManager.func_179147_l();
/* 171 */     GlStateManager.func_179120_a(770, 771, 1, 0);
/* 172 */     GlStateManager.func_179133_A();
/* 173 */     GlStateManager.func_179140_f();
/* 174 */     GlStateManager.func_179092_a(516, 0.005F);
/*     */     
/* 176 */     float r = ((self.getPortal()).colour >> 16 & 0xFF) / 255.0F, g = ((self.getPortal()).colour >> 8 & 0xFF) / 255.0F, b = ((self.getPortal()).colour & 0xFF) / 255.0F;
/* 177 */     GlStateManager.func_179124_c(r, g, b);
/*     */     
/* 179 */     float sizeProg = MathHelper.func_76131_a(((self.time - 1) + partialTick) / 5.0F, 0.0F, 1.0F);
/*     */     
/* 181 */     float scaleX = 1.0F * self.getWidth() * sizeProg;
/* 182 */     float scaleY = 1.0F * self.getHeight() * sizeProg;
/* 183 */     float scaleZ = 0.95F;
/* 184 */     double pushback = -0.49D;
/*     */     
/* 186 */     int horiOrient = ((self.getFaceOn().func_176740_k() == EnumFacing.Axis.Y) ? self.getUpDir() : self.getFaceOn()).func_176734_d().func_176736_b();
/* 187 */     GlStateManager.func_179114_b(((self.getFaceOn().func_176745_a() > 0) ? 180.0F : 0.0F) + -horiOrient * 90.0F, 0.0F, 1.0F, 0.0F);
/* 188 */     if (self.getFaceOn().func_176740_k() == EnumFacing.Axis.Y) {
/*     */       
/* 190 */       GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/* 191 */       GlStateManager.func_179114_b((self.getFaceOn() == EnumFacing.UP) ? -90.0F : 90.0F, 1.0F, 0.0F, 0.0F);
/*     */     } 
/* 193 */     GlStateManager.func_179137_b(0.0D, 0.0D, pushback);
/* 194 */     GlStateManager.func_179152_a(scaleX, scaleY, scaleZ);
/*     */     
/* 196 */     if (renderFront)
/*     */     {
/*     */       
/* 199 */       if (PortalGun.config.fancyPortals != 1 || !drawFrontShader(self, r, g, b, partialTick, pass)) {
/*     */         
/* 201 */         func_147499_a(self.hasPair() ? texPortalOpen : texPortalClosed);
/* 202 */         drawTextureGradient(r, g, b);
/*     */       } 
/*     */     }
/* 205 */     if (WorldPortalRenderer.renderLevel == 0 && renderOutline) {
/*     */       
/* 207 */       GlStateManager.func_179129_p();
/* 208 */       GlStateManager.func_179137_b(0.0D, 0.0D, 0.0025D);
/* 209 */       func_147499_a((PortalGun.config.fancyPortals == 1) ? texPortalOutlineFancy : texPortalOutline);
/* 210 */       if (RendererHelper.canUseStencils()) {
/*     */ 
/*     */         
/* 213 */         GL11.glEnable(2960);
/* 214 */         GlStateManager.func_179135_a(false, false, false, false);
/* 215 */         GlStateManager.func_179132_a(false);
/* 216 */         GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */         
/* 218 */         GL11.glStencilFunc(519, iChunUtil.config.stencilValue, 255);
/* 219 */         GL11.glStencilOp(7680, 7681, 7680);
/* 220 */         GL11.glStencilMask(255);
/*     */         
/* 222 */         GL11.glClearStencil(0);
/* 223 */         GlStateManager.func_179086_m(1024);
/*     */         
/* 225 */         GlStateManager.func_179090_x();
/* 226 */         drawPlane(1.0D);
/* 227 */         GlStateManager.func_179098_w();
/*     */         
/* 229 */         GL11.glStencilMask(0);
/* 230 */         GL11.glStencilFunc(514, iChunUtil.config.stencilValue, 255);
/*     */         
/* 232 */         GlStateManager.func_179135_a(true, true, true, true);
/*     */         
/* 234 */         GlStateManager.func_179124_c(r, g, b);
/*     */         
/* 236 */         GlStateManager.func_179132_a(false);
/* 237 */         GlStateManager.func_179097_i();
/* 238 */         drawTextureGradient(r, g, b);
/* 239 */         GlStateManager.func_179126_j();
/* 240 */         GlStateManager.func_179132_a(true);
/*     */         
/* 242 */         GL11.glDisable(2960);
/*     */       }
/* 244 */       else if (!renderFront) {
/*     */         
/* 246 */         GlStateManager.func_179132_a(false);
/* 247 */         GlStateManager.func_179097_i();
/* 248 */         drawTextureGradient(r, g, b);
/* 249 */         GlStateManager.func_179126_j();
/* 250 */         GlStateManager.func_179132_a(true);
/*     */       } 
/* 252 */       GlStateManager.func_179089_o();
/*     */     } 
/*     */     
/* 255 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */     
/* 257 */     GlStateManager.func_179092_a(516, 0.1F);
/* 258 */     GlStateManager.func_179145_e();
/* 259 */     GlStateManager.func_179108_z();
/* 260 */     GlStateManager.func_179084_k();
/*     */     
/* 262 */     GlStateManager.func_179121_F();
/*     */   }
/*     */   
/* 265 */   private int shader = -1;
/*     */   private PortalShaderCallback shaderCallback;
/*     */   
/*     */   private class PortalShaderCallback
/*     */     implements ShaderHelper.IShaderCallback {
/* 270 */     private int indexCloseAlpha = -1;
/* 271 */     private int indexColorR = -1;
/* 272 */     private int indexColorG = -1;
/* 273 */     private int indexColorB = -1;
/* 274 */     private int indexTime = -1;
/* 275 */     private int indexPass = -1;
/*     */     
/* 277 */     private float time = 0.0F;
/* 278 */     private float r = 1.0F;
/* 279 */     private float g = 1.0F;
/* 280 */     private float b = 1.0F;
/* 281 */     private float closeAlpha = 1.0F;
/* 282 */     private int pass = 0;
/*     */ 
/*     */     
/*     */     private void set(float time, float r, float g, float b, float closeAlpha, int pass) {
/* 286 */       this.time = time;
/* 287 */       this.r = r;
/* 288 */       this.g = g;
/* 289 */       this.b = b;
/* 290 */       this.closeAlpha = closeAlpha;
/* 291 */       this.pass = pass;
/*     */     }
/*     */ 
/*     */     
/*     */     public void init(int shader) {
/* 296 */       this.indexCloseAlpha = ARBShaderObjects.glGetUniformLocationARB(shader, "closeAlpha");
/* 297 */       this.indexColorR = ARBShaderObjects.glGetUniformLocationARB(shader, "theColorR");
/* 298 */       this.indexColorG = ARBShaderObjects.glGetUniformLocationARB(shader, "theColorG");
/* 299 */       this.indexColorB = ARBShaderObjects.glGetUniformLocationARB(shader, "theColorB");
/* 300 */       this.indexTime = ARBShaderObjects.glGetUniformLocationARB(shader, "time");
/* 301 */       this.indexPass = ARBShaderObjects.glGetUniformLocationARB(shader, "pass");
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public void call(int shader, boolean newFrame) {
/* 307 */       GL20.glUniform1f(this.indexCloseAlpha, this.closeAlpha);
/* 308 */       GL20.glUniform1f(this.indexColorR, this.r);
/* 309 */       GL20.glUniform1f(this.indexColorG, this.g);
/* 310 */       GL20.glUniform1f(this.indexColorB, this.b);
/* 311 */       GL20.glUniform1f(this.indexTime, this.time);
/* 312 */       GL20.glUniform1i(this.indexPass, this.pass);
/*     */     }
/*     */     
/*     */     private PortalShaderCallback() {} }
/*     */   
/*     */   private boolean drawFrontShader(PortalPlacement self, float r, float g, float b, float partialTick, int pass) {
/* 318 */     boolean shadersSupported = ShaderHelper.supportsShaders();
/* 319 */     if (shadersSupported)
/*     */     {
/* 321 */       if (this.shader < 0)
/*     */       {
/* 323 */         if (this.shader == -1) {
/*     */ 
/*     */           
/*     */           try {
/* 327 */             InputStream stream = PortalGun.class.getResourceAsStream("/assets/portalgun/shaders/portal.fsh");
/* 328 */             String shaderString = IOUtils.toString(stream, "UTF-8");
/* 329 */             stream.close();
/* 330 */             this.shader = ShaderHelper.createProgram(null, shaderString);
/*     */ 
/*     */             
/* 333 */             if (this.shader == -1 || this.shader == 0)
/*     */             {
/* 335 */               this.shader = -2;
/* 336 */               shadersSupported = false;
/*     */             }
/*     */             else
/*     */             {
/* 340 */               this.shaderCallback = new PortalShaderCallback();
/* 341 */               this.shaderCallback.init(this.shader);
/*     */             }
/*     */           
/* 344 */           } catch (Exception e) {
/*     */             
/* 346 */             shadersSupported = false;
/*     */           }
/*     */         
/*     */         } else {
/*     */           
/* 351 */           shadersSupported = false;
/*     */         } 
/*     */       }
/*     */     }
/* 355 */     if (shadersSupported) {
/*     */       
/* 357 */       this.shaderCallback.set(((self.time + self.getPos().func_177958_n() + self.getPos().func_177956_o() + self.getPos().func_177952_p() + self.getFaceOn().func_176745_a()) + iChunUtil.eventHandlerClient.renderTick) / 20.0F % 3600.0F, r, g, b, 
/*     */ 
/*     */ 
/*     */           
/* 361 */           self.hasPair() ? MathHelper.func_76131_a(1.0F - (self.pairTime + partialTick) / 5.0F, 0.0F, 1.0F) : 1.0F, pass);
/*     */       
/* 363 */       if (pass == 1)
/*     */       {
/* 365 */         GlStateManager.func_179129_p();
/*     */       }
/* 367 */       ShaderHelper.useShader(this.shader, this.shaderCallback);
/* 368 */       drawPlane(2.45D);
/* 369 */       ShaderHelper.releaseShader();
/* 370 */       if (pass == 1)
/*     */       {
/* 372 */         GlStateManager.func_179089_o();
/*     */       }
/*     */     } 
/* 375 */     return shadersSupported;
/*     */   }
/*     */ 
/*     */   
/*     */   public void drawPlane(double mult) {
/* 380 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 381 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 382 */     bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_181707_g);
/* 383 */     bufferbuilder.func_181662_b(-0.5D * mult, -0.5D * mult, 0.0D).func_187315_a(0.0D, 0.0D).func_181675_d();
/* 384 */     bufferbuilder.func_181662_b(0.5D * mult, -0.5D * mult, 0.0D).func_187315_a(1.0D, 0.0D).func_181675_d();
/* 385 */     bufferbuilder.func_181662_b(0.5D * mult, 0.5D * mult, 0.0D).func_187315_a(1.0D, 1.0D).func_181675_d();
/* 386 */     bufferbuilder.func_181662_b(-0.5D * mult, 0.5D * mult, 0.0D).func_187315_a(0.0D, 1.0D).func_181675_d();
/* 387 */     tessellator.func_78381_a();
/*     */   }
/*     */ 
/*     */   
/*     */   public void drawTextureGradient(float r, float g, float b) {
/* 392 */     GlStateManager.func_179103_j(7425);
/* 393 */     Tessellator tessellator = Tessellator.func_178181_a();
/* 394 */     BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 395 */     bufferbuilder.func_181668_a(7, DefaultVertexFormats.field_181709_i);
/* 396 */     float brightness = 1.6F;
/* 397 */     float r1 = MathHelper.func_76131_a(r * brightness, 0.0F, 1.0F);
/* 398 */     float g1 = MathHelper.func_76131_a(g * brightness, 0.0F, 1.0F);
/* 399 */     float b1 = MathHelper.func_76131_a(b * brightness, 0.0F, 1.0F);
/* 400 */     bufferbuilder.func_181662_b(-0.5D, -0.5D, 0.0D).func_187315_a(0.0D, 0.0D).func_181666_a(r1, g1, b1, 1.0F).func_181675_d();
/* 401 */     bufferbuilder.func_181662_b(0.5D, -0.5D, 0.0D).func_187315_a(1.0D, 0.0D).func_181666_a(r1, g1, b1, 1.0F).func_181675_d();
/* 402 */     bufferbuilder.func_181662_b(0.5D, 0.5D, 0.0D).func_187315_a(1.0D, 1.0D).func_181666_a(r, g, b, 1.0F).func_181675_d();
/* 403 */     bufferbuilder.func_181662_b(-0.5D, 0.5D, 0.0D).func_187315_a(0.0D, 1.0D).func_181666_a(r, g, b, 1.0F).func_181675_d();
/* 404 */     tessellator.func_78381_a();
/* 405 */     GlStateManager.func_179103_j(7424);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/render/TileEntityRendererPortalMaster.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */