/*     */ package me.ichun.mods.ichunutil.client.module.patron;
/*     */ 
/*     */ import java.awt.Graphics2D;
/*     */ import java.awt.image.BufferedImage;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import me.ichun.mods.ichunutil.client.core.EntityTrackerHandler;
/*     */ import me.ichun.mods.ichunutil.client.entity.EntityLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.client.render.entity.RenderLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.common.core.tracker.EntityTrackerRegistry;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.patron.PatronInfo;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
/*     */ import me.ichun.mods.morph.api.MorphApi;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.entity.AbstractClientPlayer;
/*     */ import net.minecraft.client.model.ModelBiped;
/*     */ import net.minecraft.client.model.ModelPlayer;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.OpenGlHelper;
/*     */ import net.minecraft.client.renderer.ThreadDownloadImageData;
/*     */ import net.minecraft.client.renderer.entity.Render;
/*     */ import net.minecraft.client.renderer.entity.RenderPlayer;
/*     */ import net.minecraft.client.renderer.entity.layers.LayerElytra;
/*     */ import net.minecraft.client.renderer.entity.layers.LayerRenderer;
/*     */ import net.minecraft.client.renderer.texture.ITextureObject;
/*     */ import net.minecraft.client.renderer.texture.TextureUtil;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.util.EnumBlockRenderType;
/*     */ import net.minecraft.util.EnumParticleTypes;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraftforge.client.event.RenderPlayerEvent;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PatronEffectRenderer
/*     */ {
/*     */   public enum EnumEffect
/*     */   {
/*  50 */     NONE(0), VOXEL(1), PIG_SNOUT(2), GHOST_TRAILS(3), BEE(4), FIRE_TRAILS(5), ANGELIC(6);
/*     */     
/*     */     private final int id;
/*     */ 
/*     */     
/*     */     EnumEffect(int id) {
/*  56 */       this.id = id;
/*     */     }
/*     */ 
/*     */     
/*     */     public int getId() {
/*  61 */       return this.id;
/*     */     }
/*     */ 
/*     */     
/*     */     public static EnumEffect getById(int i) {
/*  66 */       for (EnumEffect effect : values()) {
/*     */         
/*  68 */         if (effect.getId() == i)
/*     */         {
/*  70 */           return effect;
/*     */         }
/*     */       } 
/*  73 */       return NONE;
/*     */     }
/*     */   }
/*     */   
/*  77 */   public static HashSet<PatronInfo> patrons = new HashSet<>();
/*     */   
/*  79 */   public static HashMap<ResourceLocation, BufferedImage[]> patronRestitchedSkins = (HashMap)new HashMap<>();
/*  80 */   public static HashMap<ResourceLocation, int[]> patronRestitchedSkinsId = (HashMap)new HashMap<>();
/*  81 */   public static ModelVoxel patronModelVoxel = new ModelVoxel();
/*     */   
/*     */   public static LayerElytra layerElytra;
/*     */ 
/*     */   
/*     */   public static void onPlayerRenderPre(RenderPlayerEvent.Pre event) {
/*  87 */     if (layerElytra != null) {
/*     */       
/*  89 */       boolean found = false;
/*  90 */       for (LayerRenderer renderer : (event.getRenderer()).field_177097_h) {
/*     */         
/*  92 */         if (renderer instanceof LayerElytra) {
/*     */           
/*  94 */           found = true;
/*     */           break;
/*     */         } 
/*     */       } 
/*  98 */       if (!found) {
/*     */         
/* 100 */         event.getRenderer().func_177094_a((LayerRenderer)layerElytra);
/* 101 */         layerElytra = null;
/*     */       } 
/*     */     } 
/* 104 */     PatronInfo info = getPatronInfo(event.getEntityPlayer());
/* 105 */     if (info != null && info.showEffect) {
/*     */       
/* 107 */       EnumEffect effect = EnumEffect.getById(info.effectType);
/* 108 */       if (effect == EnumEffect.ANGELIC)
/*     */       {
/* 110 */         for (int i = (event.getRenderer()).field_177097_h.size() - 1; i >= 0; i--) {
/*     */           
/* 112 */           LayerRenderer renderer = (event.getRenderer()).field_177097_h.get(i);
/* 113 */           if (renderer instanceof LayerElytra) {
/*     */             
/* 115 */             layerElytra = (LayerElytra)renderer;
/* 116 */             (event.getRenderer()).field_177097_h.remove(i);
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onPlayerRenderPost(RenderPlayerEvent.Post event) {
/* 126 */     if (layerElytra != null) {
/*     */       
/* 128 */       event.getRenderer().func_177094_a((LayerRenderer)layerElytra);
/* 129 */       layerElytra = null;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onLatchedRendererRender(RenderLatchedRenderer.RenderLatchedRendererEvent event) {
/* 135 */     if (event.ent.latchedEnt instanceof AbstractClientPlayer) {
/*     */       
/* 137 */       AbstractClientPlayer parent = (AbstractClientPlayer)event.ent.latchedEnt;
/*     */       
/* 139 */       if ((!parent.func_70005_c_().equals(Minecraft.func_71410_x().func_175606_aa().func_70005_c_()) || (Minecraft.func_71410_x()).field_71474_y.field_74320_O != 0 || WorldPortalRenderer.renderLevel > 0) && !parent.func_175149_v()) {
/*     */         
/* 141 */         GlStateManager.func_179094_E();
/*     */         
/* 143 */         EntityTrackerRegistry.Entry entry = EntityTrackerHandler.getEntityTrackerRegistry().getOrCreateEntry((EntityLivingBase)parent, 100).addAdditionalTrackerInfo(PatronTracker.class);
/*     */         
/* 145 */         ArrayList<EntityTrackerRegistry.EntityInfo> loc = entry.trackedInfo;
/*     */         
/* 147 */         ResourceLocation rl = parent.func_110306_p();
/*     */         
/* 149 */         if (loc.size() > 21)
/*     */         {
/* 151 */           for (EntityTrackerRegistry.IAdditionalTrackerInfo tracker : ((EntityTrackerRegistry.EntityInfo)loc.get(20)).additionalInfo) {
/*     */             
/* 153 */             if (tracker instanceof PatronTracker && ((PatronTracker)tracker).txLocation != null)
/*     */             {
/* 155 */               rl = ((PatronTracker)tracker).txLocation;
/*     */             }
/*     */           } 
/*     */         }
/*     */         
/* 160 */         PatronInfo info = getPatronInfo((EntityPlayer)parent);
/* 161 */         if (info != null && info.showEffect) {
/*     */           BufferedImage[] skins; Render render; RenderPlayer renderPlayer; ModelPlayer biped; float scale, elyX, elyZ, prog;
/* 163 */           event.ent.setIgnoreFrustumCheck();
/* 164 */           EnumEffect effect = EnumEffect.getById(info.effectType);
/* 165 */           switch (effect) {
/*     */ 
/*     */             
/*     */             case VOXEL:
/* 169 */               skins = patronRestitchedSkins.get(rl);
/*     */               
/* 171 */               if (skins == null) {
/*     */                 
/* 173 */                 ITextureObject obj = Minecraft.func_71410_x().func_110434_K().func_110581_b(rl);
/* 174 */                 if (obj instanceof ThreadDownloadImageData) {
/*     */                   
/*     */                   try {
/*     */                     
/* 178 */                     BufferedImage img = ((ThreadDownloadImageData)obj).field_110560_d;
/* 179 */                     if (img != null)
/*     */                     {
/* 181 */                       int[] imgId = new int[4];
/* 182 */                       skins = new BufferedImage[4];
/*     */                       
/* 184 */                       int[] dimsX = { 4, 4, 8, 8 };
/* 185 */                       int[] dimsZ = { 4, 4, 4, 8 };
/* 186 */                       int[] dimsY = { 12, 12, 12, 8 };
/*     */                       
/* 188 */                       int[] startX = { 0, 40, 16, 0 };
/* 189 */                       int[] startY = { 16, 16, 16, 0 };
/*     */                       
/* 191 */                       for (int j = 0; j < dimsX.length; j++) {
/*     */                         
/* 193 */                         int[] dim = { dimsX[j], dimsY[j], dimsZ[j] };
/* 194 */                         int[] rots = { -90, 180, 0, 0, 90, 0, -90, 180, 90 };
/* 195 */                         BufferedImage tmp = new BufferedImage(48, 24, 1);
/*     */                         
/* 197 */                         Graphics2D gfx = tmp.createGraphics();
/*     */                         
/* 199 */                         int[] xSource = { dim[2], dim[2], dim[2] + dim[0] + dim[2], 0, dim[2] + dim[0], dim[2] + dim[0], dim[2] + dim[0], dim[2] + dim[0], dim[2] };
/* 200 */                         int[] ySource = { 0, 0, dim[2], dim[2], 0, 0, 0, 0, 0 };
/*     */                         
/* 202 */                         int[] xCoord = { dim[0], dim[0] + dim[2] + dim[0] + dim[2], 0, dim[0] + dim[2] + dim[0] + dim[2] + dim[0], dim[0], dim[0] + dim[2], dim[0] + dim[2] + dim[0], dim[0] + dim[2] + dim[0] + dim[2], dim[2] + dim[0] + dim[2] };
/* 203 */                         int[] yCoord = { 0, 0, dim[2], dim[2], dim[2] + dim[1], dim[2] + dim[1], dim[2] + dim[1], dim[2] + dim[1], 0 };
/*     */                         
/* 205 */                         int[] dimX = { dim[0], dim[0], dim[0], dim[2], dim[0], dim[0], dim[0], dim[0], dim[0] };
/* 206 */                         int[] dimY = { dim[2], dim[2], dim[1], dim[1], dim[2], dim[2], dim[2], dim[2], dim[2] };
/*     */                         
/* 208 */                         for (int i = 0; i < rots.length; i++) {
/*     */                           
/* 210 */                           if (i == rots.length - 1)
/*     */                           {
/* 212 */                             gfx.drawImage(img, dim[0], 0, dim[0] + dim[2] + dim[0] + dim[2] + dim[0], dim[2] + dim[1], startX[j], startY[j], startX[j] + 2 * dim[0] + 2 * dim[2], startY[j] + dim[1] + dim[2], null);
/*     */                           }
/*     */                           
/* 215 */                           BufferedImage temp = img.getSubimage(startX[j] + xSource[i], startY[j] + ySource[i], dimX[i], dimY[i]);
/*     */                           
/* 217 */                           BufferedImage temp1 = new BufferedImage(dimX[i], dimY[i], 1);
/*     */                           
/* 219 */                           Graphics2D gfx1 = temp1.createGraphics();
/* 220 */                           gfx1.rotate(Math.toRadians(rots[i]), (dimX[i] / 2), (dimY[i] / 2));
/* 221 */                           gfx1.drawImage(temp, 0, 0, dimX[i], dimY[i], 0, 0, dimX[i], dimY[i], null);
/* 222 */                           gfx1.dispose();
/*     */                           
/* 224 */                           gfx.drawImage(temp1, xCoord[i], yCoord[i], xCoord[i] + dimX[i], yCoord[i] + dimY[i], 0, 0, dimX[i], dimY[i], null);
/*     */                         } 
/*     */                         
/* 227 */                         imgId[j] = TextureUtil.func_110987_a(TextureUtil.func_110996_a(), tmp);
/* 228 */                         skins[j] = tmp;
/*     */                       } 
/*     */                       
/* 231 */                       patronRestitchedSkinsId.put(rl, imgId);
/* 232 */                       patronRestitchedSkins.put(rl, skins);
/*     */                     }
/*     */                   
/* 235 */                   } catch (Exception e) {
/*     */                     
/* 237 */                     e.printStackTrace();
/*     */                   } 
/*     */                 }
/*     */               } 
/*     */               
/* 242 */               if (parent.func_184599_cB() > 4)
/*     */               {
/* 244 */                 GlStateManager.func_179109_b(0.0F, -0.8F, 0.0F);
/*     */               }
/*     */               
/* 247 */               patronModelVoxel.renderPlayer(event.ent, 0L, parent.hashCode(), loc, event.x, event.y, event.z, 0.0625F, event.partialTick, patronRestitchedSkinsId.get(rl));
/*     */               break;
/*     */ 
/*     */ 
/*     */             
/*     */             case GHOST_TRAILS:
/* 253 */               if (loc.size() > 6) {
/*     */                 
/* 255 */                 Render render1 = Minecraft.func_71410_x().func_175598_ae().func_78713_a((Entity)parent);
/* 256 */                 RenderPlayer renderPlayer1 = (RenderPlayer)render1;
/* 257 */                 ModelPlayer modelPlayer = renderPlayer1.func_177087_b();
/*     */                 
/* 259 */                 int ii = parent.func_70070_b();
/* 260 */                 OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, (ii % 65536) / 1.0F, (ii / 65536) / 1.0F);
/*     */                 
/* 262 */                 GlStateManager.func_179147_l();
/* 263 */                 GlStateManager.func_179112_b(770, 771);
/*     */                 
/* 265 */                 for (int i = 1; i < 6; i++) {
/*     */                   
/* 267 */                   EntityTrackerRegistry.EntityInfo entInfo = loc.get(i);
/*     */                   
/* 269 */                   for (EntityTrackerRegistry.IAdditionalTrackerInfo tracker : entInfo.additionalInfo) {
/*     */                     
/* 271 */                     if (tracker instanceof PatronTracker && ((PatronTracker)tracker).txLocation != null)
/*     */                     {
/* 273 */                       rl = ((PatronTracker)tracker).txLocation;
/*     */                     }
/*     */                   } 
/*     */                   
/* 277 */                   GlStateManager.func_179094_E();
/*     */                   
/* 279 */                   double tX = event.ent.field_70169_q + (event.ent.field_70165_t - event.ent.field_70169_q) * event.partialTick;
/* 280 */                   double tY = event.ent.field_70167_r + (event.ent.field_70163_u - event.ent.field_70167_r) * event.partialTick;
/* 281 */                   double tZ = event.ent.field_70166_s + (event.ent.field_70161_v - event.ent.field_70166_s) * event.partialTick;
/* 282 */                   GlStateManager.func_179137_b(entInfo.posX - tX + event.x, entInfo.posY - tY + event.y, entInfo.posZ - tZ + event.z);
/*     */                   
/* 284 */                   GlStateManager.func_179114_b(entInfo.renderYawOffset, 0.0F, -1.0F, 0.0F);
/*     */ 
/*     */                   
/* 287 */                   if (parent.func_184613_cA()) {
/*     */                     
/* 289 */                     float f = parent.func_184599_cB() + event.partialTick;
/* 290 */                     float f1 = MathHelper.func_76131_a(f * f / 100.0F, 0.0F, 1.0F);
/* 291 */                     GlStateManager.func_179114_b(f1 * (-90.0F - parent.field_70125_A), -1.0F, 0.0F, 0.0F);
/* 292 */                     Vec3d vec3d = parent.func_70676_i(event.partialTick);
/* 293 */                     double d0 = parent.field_70159_w * parent.field_70159_w + parent.field_70179_y * parent.field_70179_y;
/* 294 */                     double d1 = vec3d.field_72450_a * vec3d.field_72450_a + vec3d.field_72449_c * vec3d.field_72449_c;
/*     */                     
/* 296 */                     if (d0 > 0.0D && d1 > 0.0D) {
/*     */                       
/* 298 */                       double d2 = (parent.field_70159_w * vec3d.field_72450_a + parent.field_70179_y * vec3d.field_72449_c) / Math.sqrt(d0) * Math.sqrt(d1);
/* 299 */                       double d3 = parent.field_70159_w * vec3d.field_72449_c - parent.field_70179_y * vec3d.field_72450_a;
/* 300 */                       GlStateManager.func_179114_b((float)(Math.signum(d3) * Math.acos(d2)) * 180.0F / 3.1415927F, 0.0F, 1.0F, 0.0F);
/*     */                     } 
/*     */                   } 
/*     */ 
/*     */                   
/* 305 */                   float scalee = 0.9375F;
/* 306 */                   GlStateManager.func_179152_a(scalee, -scalee, -scalee);
/*     */                   
/* 308 */                   GlStateManager.func_179109_b(0.0F, -1.5F, 0.0F);
/*     */                   
/* 310 */                   float alpha = 1.0F - MathHelper.func_76131_a(((i - 1) + event.partialTick) / 5.0F, 0.0F, 1.0F);
/*     */                   
/* 312 */                   GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, alpha);
/*     */                   
/* 314 */                   Minecraft.func_71410_x().func_110434_K().func_110577_a(rl);
/* 315 */                   float f2 = entInfo.renderYawOffset;
/* 316 */                   float f3 = entInfo.rotationYawHead;
/*     */                   
/* 318 */                   float f7 = entInfo.limbSwingAmount;
/*     */                   
/* 320 */                   float f8 = entInfo.limbSwing - entInfo.limbSwingAmount;
/*     */                   
/* 322 */                   if (f7 > 1.0F)
/*     */                   {
/* 324 */                     f7 = 1.0F;
/*     */                   }
/*     */                   
/* 327 */                   float f4 = parent.field_70173_aa - i + event.partialTick;
/*     */                   
/* 329 */                   float f5 = entInfo.rotationPitch;
/*     */                   
/* 331 */                   modelPlayer.func_78088_a((Entity)parent, f8, f7, f4, f3 - f2, f5, 0.0625F);
/*     */                   
/* 333 */                   GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */                   
/* 335 */                   GlStateManager.func_179121_F();
/*     */                 } 
/*     */                 
/* 338 */                 GlStateManager.func_179084_k();
/*     */               } 
/*     */               break;
/*     */ 
/*     */             
/*     */             case ANGELIC:
/* 344 */               event.ent.setDeathPersistTime(110);
/*     */               
/* 346 */               render = Minecraft.func_71410_x().func_175598_ae().func_78713_a((Entity)parent);
/* 347 */               renderPlayer = (RenderPlayer)render;
/* 348 */               biped = renderPlayer.func_177087_b();
/*     */               
/* 350 */               GlStateManager.func_179094_E();
/*     */               
/* 352 */               GlStateManager.func_179137_b(event.x, event.y, event.z);
/*     */               
/* 354 */               scale = 0.9375F;
/* 355 */               GlStateManager.func_179152_a(scale, scale, scale);
/*     */               
/* 357 */               elyX = 0.2617994F;
/* 358 */               elyZ = -0.2617994F;
/*     */               
/* 360 */               if (loc.size() > 1) {
/*     */                 
/* 362 */                 float newElyX = ((PatronTracker)((EntityTrackerRegistry.EntityInfo)loc.get(0)).getTracker(PatronTracker.class)).elytraX;
/* 363 */                 float newElyZ = ((PatronTracker)((EntityTrackerRegistry.EntityInfo)loc.get(0)).getTracker(PatronTracker.class)).elytraZ;
/* 364 */                 float oldElyX = ((PatronTracker)((EntityTrackerRegistry.EntityInfo)loc.get(1)).getTracker(PatronTracker.class)).elytraX;
/* 365 */                 float oldElyZ = ((PatronTracker)((EntityTrackerRegistry.EntityInfo)loc.get(1)).getTracker(PatronTracker.class)).elytraZ;
/*     */                 
/* 367 */                 elyX = EntityHelper.interpolateValues(oldElyX, newElyX, event.partialTick) - 0.2617994F;
/* 368 */                 elyZ = EntityHelper.interpolateValues(oldElyZ, newElyZ, event.partialTick) - -0.2617994F;
/*     */               }
/* 370 */               else if (!loc.isEmpty()) {
/*     */                 
/* 372 */                 elyX = ((PatronTracker)((EntityTrackerRegistry.EntityInfo)loc.get(0)).getTracker(PatronTracker.class)).elytraX - 0.2617994F;
/* 373 */                 elyZ = ((PatronTracker)((EntityTrackerRegistry.EntityInfo)loc.get(0)).getTracker(PatronTracker.class)).elytraZ - -0.2617994F;
/*     */               } 
/*     */               
/* 376 */               prog = MathHelper.func_76131_a(elyX / 0.08596572F * 0.5F + elyZ / -1.2894864F * 0.5F, 0.0F, 1.0F);
/*     */               
/* 378 */               EntityTrackerHandler.renderAngelicModel((EntityLivingBase)parent, event.ent, (ModelBiped)biped, rl, prog, event.partialTick);
/*     */               
/* 380 */               GlStateManager.func_179121_F();
/*     */               break;
/*     */           } 
/*     */         
/*     */         } 
/* 385 */         GlStateManager.func_179121_F();
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onLatchedRendererUpdate(EntityLatchedRenderer.EntityLatchedRendererUpdateEvent event) {
/* 392 */     if (event.ent.latchedEnt instanceof EntityPlayer) {
/*     */       
/* 394 */       EntityPlayer parent = (EntityPlayer)event.ent.latchedEnt;
/* 395 */       PatronInfo info = getPatronInfo(parent);
/* 396 */       if (info != null && info.showEffect && info.effectType == EnumEffect.FIRE_TRAILS.getId()) {
/*     */         
/* 398 */         double moX = parent.field_70165_t - parent.field_70169_q;
/* 399 */         double moZ = parent.field_70161_v - parent.field_70166_s;
/* 400 */         if (Math.sqrt(moX * moX + moZ * moZ) > 0.11D) {
/*     */           
/* 402 */           int i = MathHelper.func_76128_c(parent.field_70165_t);
/* 403 */           int j = MathHelper.func_76128_c(parent.field_70163_u - 0.20000000298023224D);
/* 404 */           int k = MathHelper.func_76128_c(parent.field_70161_v);
/* 405 */           BlockPos blockpos = new BlockPos(i, j, k);
/* 406 */           IBlockState iblockstate = event.ent.func_130014_f_().func_180495_p(blockpos);
/* 407 */           if (iblockstate.func_185901_i() != EnumBlockRenderType.INVISIBLE) {
/*     */             
/* 409 */             if (parent.func_70051_ag())
/*     */             {
/* 411 */               for (int m = 0; m < 2; m++) {
/*     */                 
/* 413 */                 event.ent.func_130014_f_().func_175688_a(EnumParticleTypes.BLOCK_DUST, parent.field_70165_t + (parent.func_70681_au().nextFloat() - 0.5D) * parent.field_70130_N, (parent.func_174813_aQ()).field_72338_b + 0.1D, parent.field_70161_v + (parent.func_70681_au().nextFloat() - 0.5D) * parent.field_70130_N, -moX * 0.8D, 0.2D + 0.3D * parent.func_70681_au().nextDouble(), -moZ * 0.8D, new int[] { Block.func_176210_f(iblockstate) });
/*     */               } 
/*     */             }
/* 416 */             for (int kk = 0; kk < 3; kk++) {
/*     */               
/* 418 */               double d0 = (event.ent.func_130014_f_()).field_73012_v.nextGaussian() * 0.1D;
/* 419 */               double d2 = (event.ent.func_130014_f_()).field_73012_v.nextGaussian() * 0.1D;
/* 420 */               event.ent.func_130014_f_().func_175688_a(EnumParticleTypes.FLAME, parent.field_70165_t + d0, parent.field_70163_u + 0.10000000149011612D, parent.field_70161_v + d2, 0.0D, parent.func_70051_ag() ? (parent.func_70681_au().nextFloat() * 0.05D) : 0.0125D, 0.0D, new int[0]);
/*     */             } 
/*     */           } 
/* 423 */           if (parent.func_184613_cA())
/*     */           {
/* 425 */             for (int kk = 0; kk < 5; kk++) {
/*     */               
/* 427 */               double d0 = (event.ent.func_130014_f_()).field_73012_v.nextGaussian() * 0.1D;
/* 428 */               double d2 = (event.ent.func_130014_f_()).field_73012_v.nextGaussian() * 0.1D;
/* 429 */               event.ent.func_130014_f_().func_175688_a(EnumParticleTypes.FLAME, parent.field_70165_t + d0 - parent.field_70159_w * 1.5D, parent.field_70163_u + 0.10000000149011612D - parent.field_70181_x * 1.5D, parent.field_70161_v + d2 - parent.field_70179_y * 1.5D, 0.0D, parent.func_70051_ag() ? (parent.func_70681_au().nextFloat() * 0.05D) : 0.0125D, 0.0D, new int[0]);
/*     */             } 
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static PatronInfo getPatronInfo(EntityPlayer player) {
/* 439 */     EntityPlayer oriPlayer = player;
/* 440 */     if (iChunUtil.hasMorphMod()) {
/*     */       
/* 442 */       EntityLivingBase ent = MorphApi.getApiImpl().getMorphEntity(player.func_130014_f_(), player.func_70005_c_(), Side.CLIENT);
/* 443 */       if (ent != null) {
/*     */         
/* 445 */         if (!(ent instanceof EntityPlayer) || MorphApi.getApiImpl().morphProgress(player.func_70005_c_(), Side.CLIENT) < 1.0F)
/*     */         {
/* 447 */           return null;
/*     */         }
/* 449 */         player = (EntityPlayer)ent;
/*     */       } 
/*     */     } 
/* 452 */     PatronInfo info = null;
/*     */     
/* 454 */     for (PatronInfo info1 : patrons) {
/*     */       
/* 456 */       if (info1.id.equals(player.func_146103_bH().getId().toString().replaceAll("-", ""))) {
/*     */         
/* 458 */         info = info1;
/*     */         break;
/*     */       } 
/*     */     } 
/* 462 */     return info;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onClientDisconnect() {
/* 467 */     patrons.clear();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/patron/PatronEffectRenderer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */