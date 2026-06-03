/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.client.render.world;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import javax.annotation.Nullable;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.chunk.IRenderChunkWorldPortal;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.factory.VboChunkFactory;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.renderer.ChunkRenderContainer;
/*     */ import net.minecraft.client.renderer.DestroyBlockProgress;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.RenderGlobal;
/*     */ import net.minecraft.client.renderer.RenderHelper;
/*     */ import net.minecraft.client.renderer.RenderList;
/*     */ import net.minecraft.client.renderer.VboRenderList;
/*     */ import net.minecraft.client.renderer.ViewFrustum;
/*     */ import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
/*     */ import net.minecraft.client.renderer.chunk.RenderChunk;
/*     */ import net.minecraft.client.renderer.culling.ICamera;
/*     */ import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.tileentity.TileEntityChest;
/*     */ import net.minecraft.util.ClassInheritanceMultiMap;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.SoundEvent;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraft.world.chunk.Chunk;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ 
/*     */ public class RenderGlobalProxy extends RenderGlobal {
/*  37 */   public HashMap<WorldPortal, ViewFrustum> usedViewFrustums = new HashMap<>();
/*  38 */   public ArrayList<ViewFrustum> freeViewFrustums = new ArrayList<>();
/*     */   
/*     */   public float playerPrevYaw;
/*     */   
/*     */   public float playerPrevPitch;
/*     */   public float playerYaw;
/*     */   public float playerPitch;
/*     */   public float playerPrevHeadYaw;
/*     */   public float playerHeadYaw;
/*     */   public double playerPosX;
/*     */   public double playerPosY;
/*     */   public double playerPosZ;
/*     */   public double playerPrevPosX;
/*     */   public double playerPrevPosY;
/*     */   public double playerPrevPosZ;
/*     */   public double playerLastTickX;
/*     */   public double playerLastTickY;
/*     */   public double playerLastTickZ;
/*     */   public boolean released;
/*     */   
/*     */   public RenderGlobalProxy(Minecraft mcIn) {
/*  59 */     super(mcIn);
/*     */     
/*  61 */     if (this.field_175005_X) {
/*     */       
/*  63 */       this.field_174996_N = (ChunkRenderContainer)new VboRenderList();
/*  64 */       this.field_175007_a = (IRenderChunkFactory)new VboChunkFactory();
/*     */     }
/*     */     else {
/*     */       
/*  68 */       this.field_174996_N = (ChunkRenderContainer)new RenderList();
/*  69 */       this.field_175007_a = (IRenderChunkFactory)new ListChunkFactory();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_72712_a() {
/*  76 */     if (this.field_72769_h != null) {
/*     */       
/*  78 */       if (this.field_174995_M == null)
/*     */       {
/*  80 */         this.field_174995_M = new ChunkRenderDispatcher();
/*     */       }
/*     */       
/*  83 */       this.field_147595_R = true;
/*  84 */       Blocks.field_150362_t.func_150122_b(this.field_72777_q.field_71474_y.field_74347_j);
/*  85 */       Blocks.field_150361_u.func_150122_b(this.field_72777_q.field_71474_y.field_74347_j);
/*  86 */       this.field_72739_F = this.field_72777_q.field_71474_y.field_151451_c;
/*  87 */       boolean flag = this.field_175005_X;
/*  88 */       this.field_175005_X = OpenGlHelper.func_176075_f();
/*     */       
/*  90 */       if (flag && !this.field_175005_X) {
/*     */         
/*  92 */         this.field_174996_N = (ChunkRenderContainer)new RenderList();
/*  93 */         this.field_175007_a = (IRenderChunkFactory)new ListChunkFactory();
/*     */       }
/*  95 */       else if (!flag && this.field_175005_X) {
/*     */         
/*  97 */         this.field_174996_N = (ChunkRenderContainer)new VboRenderList();
/*  98 */         this.field_175007_a = (IRenderChunkFactory)new VboChunkFactory();
/*     */       } 
/*     */       
/* 101 */       if (flag != this.field_175005_X) {
/*     */         
/* 103 */         func_174963_q();
/* 104 */         func_174980_p();
/* 105 */         func_174964_o();
/*     */       } 
/*     */       
/* 108 */       cleanViewFrustums();
/*     */       
/* 110 */       func_174986_e();
/*     */       
/* 112 */       synchronized (this.field_181024_n) {
/*     */         
/* 114 */         this.field_181024_n.clear();
/*     */       } 
/*     */       
/* 117 */       this.field_72740_G = 2;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void cleanViewFrustums() {
/* 123 */     for (Map.Entry<WorldPortal, ViewFrustum> e : this.usedViewFrustums.entrySet()) {
/*     */       
/* 125 */       ((ViewFrustum)e.getValue()).func_178160_a();
/* 126 */       if (e.getValue() == this.field_175008_n)
/*     */       {
/* 128 */         this.field_175008_n = null;
/*     */       }
/*     */     } 
/* 131 */     this.usedViewFrustums.clear();
/* 132 */     for (ViewFrustum frustum : this.freeViewFrustums) {
/*     */       
/* 134 */       frustum.func_178160_a();
/* 135 */       if (frustum == this.field_175008_n)
/*     */       {
/* 137 */         this.field_175008_n = null;
/*     */       }
/*     */     } 
/* 140 */     this.freeViewFrustums.clear();
/* 141 */     if (this.field_175008_n != null)
/*     */     {
/* 143 */       this.field_175008_n.func_178160_a();
/*     */     }
/* 145 */     this.freeViewFrustums.add(new ViewFrustum((World)this.field_72769_h, this.field_72777_q.field_71474_y.field_151451_c, this, this.field_175007_a));
/* 146 */     this.field_175008_n = this.freeViewFrustums.get(0);
/*     */   }
/*     */ 
/*     */   
/*     */   public void releaseViewFrustum(WorldPortal pm) {
/* 151 */     ViewFrustum vf = this.usedViewFrustums.get(pm);
/* 152 */     if (vf != null) {
/*     */       
/* 154 */       this.freeViewFrustums.add(vf);
/* 155 */       this.usedViewFrustums.remove(pm);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void bindViewFrustum(WorldPortal pm) {
/* 161 */     ViewFrustum vf = this.usedViewFrustums.get(pm);
/* 162 */     if (vf == null) {
/*     */       
/* 164 */       if (this.freeViewFrustums.isEmpty()) {
/*     */         
/* 166 */         vf = new ViewFrustum((World)this.field_72769_h, this.field_72777_q.field_71474_y.field_151451_c, this, this.field_175007_a);
/*     */       }
/*     */       else {
/*     */         
/* 170 */         vf = this.freeViewFrustums.get(0);
/* 171 */         this.freeViewFrustums.remove(0);
/*     */       } 
/* 173 */       this.usedViewFrustums.put(pm, vf);
/*     */       
/* 175 */       if (this.field_72769_h != null) {
/*     */         
/* 177 */         Entity entity = this.field_72777_q.func_175606_aa();
/*     */         
/* 179 */         if (entity != null) {
/*     */           
/* 181 */           vf.func_178163_a(entity.field_70165_t, entity.field_70161_v);
/* 182 */           for (RenderChunk renderChunk : vf.field_178164_f)
/*     */           {
/* 184 */             renderChunk.func_178575_a(false);
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/* 189 */     this.field_175008_n = vf;
/* 190 */     for (RenderChunk renderChunk : this.field_175008_n.field_178164_f) {
/*     */ 
/*     */       
/* 193 */       if (renderChunk instanceof IRenderChunkWorldPortal) {
/*     */         
/* 195 */         ((IRenderChunkWorldPortal)renderChunk).setCurrentPositionsAndFaces(pm.getPos(), pm.getFaceOn());
/* 196 */         if (pm.getPair() != null)
/*     */         {
/* 198 */           ((IRenderChunkWorldPortal)renderChunk).setNoCull(!pm.getPair().getCullRender());
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void storePlayerInfo() {
/* 206 */     this.playerPrevYaw = this.field_72777_q.field_71439_g.field_70126_B;
/* 207 */     this.playerPrevPitch = this.field_72777_q.field_71439_g.field_70127_C;
/* 208 */     this.playerYaw = this.field_72777_q.field_71439_g.field_70177_z;
/* 209 */     this.playerPitch = this.field_72777_q.field_71439_g.field_70125_A;
/* 210 */     this.playerPrevHeadYaw = this.field_72777_q.field_71439_g.field_70758_at;
/* 211 */     this.playerHeadYaw = this.field_72777_q.field_71439_g.field_70759_as;
/* 212 */     this.playerPosX = this.field_72777_q.field_71439_g.field_70165_t;
/* 213 */     this.playerPosY = this.field_72777_q.field_71439_g.field_70163_u;
/* 214 */     this.playerPosZ = this.field_72777_q.field_71439_g.field_70161_v;
/* 215 */     this.playerPrevPosX = this.field_72777_q.field_71439_g.field_70169_q;
/* 216 */     this.playerPrevPosY = this.field_72777_q.field_71439_g.field_70167_r;
/* 217 */     this.playerPrevPosZ = this.field_72777_q.field_71439_g.field_70166_s;
/* 218 */     this.playerLastTickX = this.field_72777_q.field_71439_g.field_70142_S;
/* 219 */     this.playerLastTickY = this.field_72777_q.field_71439_g.field_70137_T;
/* 220 */     this.playerLastTickZ = this.field_72777_q.field_71439_g.field_70136_U;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_180446_a(Entity renderViewEntity, ICamera camera, float partialTicks) {
/* 226 */     renderEntities(renderViewEntity, camera, partialTicks, (WorldPortal)null, (WorldPortal)null);
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderEntities(Entity renderViewEntity, ICamera camera, float partialTicks, @Nullable WorldPortal portal, @Nullable WorldPortal pair) {
/* 231 */     int pass = MinecraftForgeClient.getRenderPass();
/* 232 */     if (this.field_72740_G > 0) {
/*     */       
/* 234 */       if (pass > 0) {
/*     */         return;
/*     */       }
/*     */       
/* 238 */       this.field_72740_G--;
/*     */     }
/*     */     else {
/*     */       
/* 242 */       double d0 = renderViewEntity.field_70169_q + (renderViewEntity.field_70165_t - renderViewEntity.field_70169_q) * partialTicks;
/* 243 */       double d1 = renderViewEntity.field_70167_r + (renderViewEntity.field_70163_u - renderViewEntity.field_70167_r) * partialTicks;
/* 244 */       double d2 = renderViewEntity.field_70166_s + (renderViewEntity.field_70161_v - renderViewEntity.field_70166_s) * partialTicks;
/* 245 */       TileEntityRendererDispatcher.field_147556_a.func_190056_a((World)this.field_72769_h, this.field_72777_q.func_110434_K(), this.field_72777_q.field_71466_p, this.field_72777_q.func_175606_aa(), this.field_72777_q.field_71476_x, partialTicks);
/* 246 */       this.field_175010_j.func_180597_a((World)this.field_72769_h, this.field_72777_q.field_71466_p, this.field_72777_q.func_175606_aa(), this.field_72777_q.field_147125_j, this.field_72777_q.field_71474_y, partialTicks);
/* 247 */       if (pass == 0) {
/*     */         
/* 249 */         this.field_72748_H = 0;
/* 250 */         this.field_72749_I = 0;
/* 251 */         this.field_72750_J = 0;
/*     */       } 
/* 253 */       Entity entity = this.field_72777_q.func_175606_aa();
/* 254 */       double d3 = entity.field_70142_S + (entity.field_70165_t - entity.field_70142_S) * partialTicks;
/* 255 */       double d4 = entity.field_70137_T + (entity.field_70163_u - entity.field_70137_T) * partialTicks;
/* 256 */       double d5 = entity.field_70136_U + (entity.field_70161_v - entity.field_70136_U) * partialTicks;
/* 257 */       TileEntityRendererDispatcher.field_147554_b = d3;
/* 258 */       TileEntityRendererDispatcher.field_147555_c = d4;
/* 259 */       TileEntityRendererDispatcher.field_147552_d = d5;
/* 260 */       this.field_175010_j.func_178628_a(d3, d4, d5);
/* 261 */       this.field_72777_q.field_71460_t.func_180436_i();
/* 262 */       List<Entity> list = this.field_72769_h.func_72910_y();
/* 263 */       if (pass == 0)
/*     */       {
/* 265 */         this.field_72748_H = list.size();
/*     */       }
/*     */       
/* 268 */       for (int i = 0; i < this.field_72769_h.field_73007_j.size(); i++) {
/*     */         
/* 270 */         Entity entity1 = this.field_72769_h.field_73007_j.get(i);
/* 271 */         if ((pair == null || shouldRenderEntity(entity1, pair)) && entity1.shouldRenderInPass(pass)) {
/*     */ 
/*     */ 
/*     */           
/* 275 */           this.field_72749_I++;
/*     */           
/* 277 */           if (entity1.func_145770_h(d0, d1, d2))
/*     */           {
/* 279 */             this.field_175010_j.func_188388_a(entity1, partialTicks, false);
/*     */           }
/*     */         } 
/*     */       } 
/* 283 */       List<Entity> list1 = Lists.newArrayList();
/* 284 */       List<Entity> list2 = Lists.newArrayList();
/*     */       
/* 286 */       float prevYaw = this.field_72777_q.field_71439_g.field_70126_B;
/* 287 */       float prevPitch = this.field_72777_q.field_71439_g.field_70127_C;
/* 288 */       float yaw = this.field_72777_q.field_71439_g.field_70177_z;
/* 289 */       float pitch = this.field_72777_q.field_71439_g.field_70125_A;
/* 290 */       float prevYawHead = this.field_72777_q.field_71439_g.field_70758_at;
/* 291 */       float yawHead = this.field_72777_q.field_71439_g.field_70759_as;
/* 292 */       double posX = this.field_72777_q.field_71439_g.field_70165_t;
/* 293 */       double posY = this.field_72777_q.field_71439_g.field_70163_u;
/* 294 */       double posZ = this.field_72777_q.field_71439_g.field_70161_v;
/* 295 */       double prevPosX = this.field_72777_q.field_71439_g.field_70169_q;
/* 296 */       double prevPosY = this.field_72777_q.field_71439_g.field_70167_r;
/* 297 */       double prevPosZ = this.field_72777_q.field_71439_g.field_70166_s;
/* 298 */       double lastX = this.field_72777_q.field_71439_g.field_70142_S;
/* 299 */       double lastY = this.field_72777_q.field_71439_g.field_70137_T;
/* 300 */       double lastZ = this.field_72777_q.field_71439_g.field_70136_U;
/*     */       
/* 302 */       this.field_72777_q.field_71439_g.field_70126_B = this.playerPrevYaw;
/* 303 */       this.field_72777_q.field_71439_g.field_70127_C = this.playerPrevPitch;
/* 304 */       this.field_72777_q.field_71439_g.field_70177_z = this.playerYaw;
/* 305 */       this.field_72777_q.field_71439_g.field_70125_A = this.playerPitch;
/* 306 */       this.field_72777_q.field_71439_g.field_70758_at = this.playerPrevHeadYaw;
/* 307 */       this.field_72777_q.field_71439_g.field_70759_as = this.playerHeadYaw;
/* 308 */       this.field_72777_q.field_71439_g.field_70165_t = this.playerPosX;
/* 309 */       this.field_72777_q.field_71439_g.field_70163_u = this.playerPosY;
/* 310 */       this.field_72777_q.field_71439_g.field_70161_v = this.playerPosZ;
/* 311 */       this.field_72777_q.field_71439_g.field_70169_q = this.playerPrevPosX;
/* 312 */       this.field_72777_q.field_71439_g.field_70167_r = this.playerPrevPosY;
/* 313 */       this.field_72777_q.field_71439_g.field_70166_s = this.playerPrevPosZ;
/* 314 */       this.field_72777_q.field_71439_g.field_70142_S = this.playerLastTickX;
/* 315 */       this.field_72777_q.field_71439_g.field_70137_T = this.playerLastTickY;
/* 316 */       this.field_72777_q.field_71439_g.field_70136_U = this.playerLastTickZ;
/*     */       
/* 318 */       for (RenderGlobal.ContainerLocalRenderInformation renderglobal$containerlocalrenderinformation : this.field_72755_R) {
/*     */         
/* 320 */         Chunk chunk = this.field_72769_h.func_175726_f(renderglobal$containerlocalrenderinformation.field_178036_a.func_178568_j());
/* 321 */         ClassInheritanceMultiMap<Entity> classinheritancemultimap = chunk.func_177429_s()[renderglobal$containerlocalrenderinformation.field_178036_a.func_178568_j().func_177956_o() / 16];
/*     */         
/* 323 */         if (!classinheritancemultimap.isEmpty())
/*     */         {
/* 325 */           for (Entity entity2 : classinheritancemultimap) {
/*     */             
/* 327 */             if (portal != null && pair != null && (entity2 != this.field_72777_q.field_71439_g || this.field_72777_q.field_71474_y.field_74320_O != 0) && portal.lastScanEntities.contains(entity2) && portal.getPortalInsides(entity2).func_72326_a(entity2.func_174813_aQ())) {
/*     */               
/* 329 */               double eePosX = entity2.field_70142_S + (entity2.field_70165_t - entity2.field_70142_S) * partialTicks;
/* 330 */               double eePosY = entity2.field_70137_T + (entity2.field_70163_u - entity2.field_70137_T) * partialTicks;
/* 331 */               double eePosZ = entity2.field_70136_U + (entity2.field_70161_v - entity2.field_70136_U) * partialTicks;
/*     */               
/* 333 */               AxisAlignedBB flatPlane = portal.getFlatPlane();
/* 334 */               double centerX = (flatPlane.field_72336_d + flatPlane.field_72340_a) / 2.0D;
/* 335 */               double centerY = (flatPlane.field_72337_e + flatPlane.field_72338_b) / 2.0D;
/* 336 */               double centerZ = (flatPlane.field_72334_f + flatPlane.field_72339_c) / 2.0D;
/*     */               
/* 338 */               AxisAlignedBB pairFlatPlane = portal.getPair().getFlatPlane();
/* 339 */               double destX = (pairFlatPlane.field_72336_d + pairFlatPlane.field_72340_a) / 2.0D;
/* 340 */               double destY = (pairFlatPlane.field_72337_e + pairFlatPlane.field_72338_b) / 2.0D;
/* 341 */               double destZ = (pairFlatPlane.field_72334_f + pairFlatPlane.field_72339_c) / 2.0D;
/* 342 */               GlStateManager.func_179094_E();
/*     */               
/* 344 */               double rotX = eePosX - d3;
/* 345 */               double rotY = eePosY - d4;
/* 346 */               double rotZ = eePosZ - d5;
/*     */               
/* 348 */               float[] appliedOffset = portal.getQuaternionFormula().applyPositionalRotation(new float[] { (float)(eePosX - centerX), (float)(eePosY - centerY), (float)(eePosZ - centerZ) });
/* 349 */               float[] appliedRot = portal.getQuaternionFormula().applyRotationalRotation(new float[] { 180.0F, 0.0F, 0.0F });
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */               
/* 355 */               GlStateManager.func_179137_b(destX - eePosX + appliedOffset[0], destY - eePosY + appliedOffset[1], destZ - eePosZ + appliedOffset[2]);
/* 356 */               GlStateManager.func_179137_b(rotX, rotY, rotZ);
/*     */               
/* 358 */               GlStateManager.func_179114_b(-appliedRot[0], 0.0F, 1.0F, 0.0F);
/* 359 */               GlStateManager.func_179114_b(-appliedRot[1], 1.0F, 0.0F, 0.0F);
/* 360 */               GlStateManager.func_179114_b(-appliedRot[2], 0.0F, 0.0F, 1.0F);
/*     */               
/* 362 */               GlStateManager.func_179137_b(-rotX, -rotY, -rotZ);
/*     */               
/* 364 */               this.field_175010_j.func_188388_a(entity2, partialTicks, false);
/*     */               
/* 366 */               GlStateManager.func_179121_F();
/*     */             } 
/*     */             
/* 369 */             if ((pair != null && !shouldRenderEntity(entity2, pair)) || !entity2.shouldRenderInPass(pass)) {
/*     */               continue;
/*     */             }
/*     */             
/* 373 */             boolean flag = (this.field_175010_j.func_178635_a(entity2, camera, d0, d1, d2) || entity2 == this.field_72777_q.field_71439_g || entity2.func_184215_y((Entity)this.field_72777_q.field_71439_g));
/*     */             
/* 375 */             if (flag && (entity2.field_70163_u < 0.0D || entity2.field_70163_u >= 256.0D || this.field_72769_h.func_175667_e(new BlockPos(entity2)))) {
/*     */               
/* 377 */               this.field_72749_I++;
/* 378 */               boolean disableStencil = false;
/* 379 */               if (pair != null && pair.lastScanEntities.contains(entity2) && pair.portalInsides.func_72326_a(entity2.func_174813_aQ()))
/*     */               {
/* 381 */                 disableStencil = true;
/*     */               }
/* 383 */               if (disableStencil)
/*     */               {
/* 385 */                 GL11.glDisable(2960);
/*     */               }
/* 387 */               this.field_175010_j.func_188388_a(entity2, partialTicks, false);
/* 388 */               if (disableStencil)
/*     */               {
/* 390 */                 GL11.glEnable(2960);
/*     */               }
/*     */               
/* 393 */               if (func_184383_a(entity2, entity, camera))
/*     */               {
/* 395 */                 list1.add(entity2);
/*     */               }
/*     */               
/* 398 */               if (this.field_175010_j.func_188390_b(entity2))
/*     */               {
/* 400 */                 list2.add(entity2);
/*     */               }
/*     */             } 
/*     */           } 
/*     */         }
/*     */       } 
/*     */       
/* 407 */       if (!list2.isEmpty())
/*     */       {
/* 409 */         for (Entity entity3 : list2)
/*     */         {
/* 411 */           this.field_175010_j.func_188389_a(entity3, partialTicks);
/*     */         }
/*     */       }
/*     */       
/* 415 */       if (func_174985_d() && (!list1.isEmpty() || this.field_184386_ad)) {
/*     */         
/* 417 */         this.field_175015_z.func_147614_f();
/* 418 */         this.field_184386_ad = !list1.isEmpty();
/*     */         
/* 420 */         if (!list1.isEmpty()) {
/*     */           
/* 422 */           GlStateManager.func_179143_c(519);
/* 423 */           GlStateManager.func_179106_n();
/* 424 */           this.field_175015_z.func_147610_a(false);
/* 425 */           RenderHelper.func_74518_a();
/* 426 */           this.field_175010_j.func_178632_c(true);
/*     */           
/* 428 */           for (int j = 0; j < list1.size(); j++)
/*     */           {
/* 430 */             this.field_175010_j.func_188388_a(list1.get(j), partialTicks, false);
/*     */           }
/*     */           
/* 433 */           this.field_175010_j.func_178632_c(false);
/* 434 */           RenderHelper.func_74519_b();
/* 435 */           GlStateManager.func_179132_a(false);
/* 436 */           this.field_174991_A.func_148018_a(partialTicks);
/* 437 */           GlStateManager.func_179145_e();
/* 438 */           GlStateManager.func_179132_a(true);
/* 439 */           GlStateManager.func_179127_m();
/* 440 */           GlStateManager.func_179147_l();
/* 441 */           GlStateManager.func_179142_g();
/* 442 */           GlStateManager.func_179143_c(515);
/* 443 */           GlStateManager.func_179126_j();
/* 444 */           GlStateManager.func_179141_d();
/*     */         } 
/*     */         
/* 447 */         this.field_72777_q.func_147110_a().func_147610_a(false);
/*     */       } 
/*     */       
/* 450 */       this.field_72777_q.field_71439_g.field_70126_B = prevYaw;
/* 451 */       this.field_72777_q.field_71439_g.field_70127_C = prevPitch;
/* 452 */       this.field_72777_q.field_71439_g.field_70177_z = yaw;
/* 453 */       this.field_72777_q.field_71439_g.field_70125_A = pitch;
/* 454 */       this.field_72777_q.field_71439_g.field_70758_at = prevYawHead;
/* 455 */       this.field_72777_q.field_71439_g.field_70759_as = yawHead;
/* 456 */       this.field_72777_q.field_71439_g.field_70165_t = posX;
/* 457 */       this.field_72777_q.field_71439_g.field_70163_u = posY;
/* 458 */       this.field_72777_q.field_71439_g.field_70161_v = posZ;
/* 459 */       this.field_72777_q.field_71439_g.field_70169_q = prevPosX;
/* 460 */       this.field_72777_q.field_71439_g.field_70167_r = prevPosY;
/* 461 */       this.field_72777_q.field_71439_g.field_70166_s = prevPosZ;
/* 462 */       this.field_72777_q.field_71439_g.field_70142_S = lastX;
/* 463 */       this.field_72777_q.field_71439_g.field_70137_T = lastY;
/* 464 */       this.field_72777_q.field_71439_g.field_70136_U = lastZ;
/*     */       
/* 466 */       RenderHelper.func_74519_b();
/*     */       
/* 468 */       TileEntityRendererDispatcher.field_147556_a.preDrawBatch();
/* 469 */       for (RenderGlobal.ContainerLocalRenderInformation renderglobal$containerlocalrenderinformation1 : this.field_72755_R) {
/*     */         
/* 471 */         List<TileEntity> list3 = renderglobal$containerlocalrenderinformation1.field_178036_a.func_178571_g().func_178485_b();
/*     */         
/* 473 */         if (!list3.isEmpty())
/*     */         {
/* 475 */           for (TileEntity tileentity2 : list3) {
/*     */             
/* 477 */             if (!tileentity2.shouldRenderInPass(pass) || !camera.func_78546_a(tileentity2.getRenderBoundingBox())) {
/*     */               continue;
/*     */             }
/*     */             
/* 481 */             TileEntityRendererDispatcher.field_147556_a.func_180546_a(tileentity2, partialTicks, -1);
/*     */           } 
/*     */         }
/*     */       } 
/*     */       
/* 486 */       synchronized (this.field_181024_n) {
/*     */         
/* 488 */         for (TileEntity tileentity : this.field_181024_n) {
/*     */           
/* 490 */           if (!tileentity.shouldRenderInPass(pass) || !camera.func_78546_a(tileentity.getRenderBoundingBox())) {
/*     */             continue;
/*     */           }
/*     */           
/* 494 */           TileEntityRendererDispatcher.field_147556_a.func_180546_a(tileentity, partialTicks, -1);
/*     */         } 
/*     */       } 
/* 497 */       TileEntityRendererDispatcher.field_147556_a.drawBatch(pass);
/*     */       
/* 499 */       func_180443_s();
/*     */       
/* 501 */       for (DestroyBlockProgress destroyblockprogress : this.field_72738_E.values()) {
/*     */         
/* 503 */         BlockPos blockpos = destroyblockprogress.func_180246_b();
/* 504 */         TileEntity tileentity1 = this.field_72769_h.func_175625_s(blockpos);
/*     */         
/* 506 */         if (tileentity1 instanceof TileEntityChest) {
/*     */           
/* 508 */           TileEntityChest tileentitychest = (TileEntityChest)tileentity1;
/*     */           
/* 510 */           if (tileentitychest.field_145991_k != null) {
/*     */             
/* 512 */             blockpos = blockpos.func_177972_a(EnumFacing.WEST);
/* 513 */             tileentity1 = this.field_72769_h.func_175625_s(blockpos);
/*     */           }
/* 515 */           else if (tileentitychest.field_145992_i != null) {
/*     */             
/* 517 */             blockpos = blockpos.func_177972_a(EnumFacing.NORTH);
/* 518 */             tileentity1 = this.field_72769_h.func_175625_s(blockpos);
/*     */           } 
/*     */         } 
/*     */         
/* 522 */         Block block = this.field_72769_h.func_180495_p(blockpos).func_177230_c();
/*     */         
/* 524 */         if (tileentity1 != null && tileentity1.shouldRenderInPass(pass) && tileentity1.canRenderBreaking() && camera.func_78546_a(tileentity1.getRenderBoundingBox()))
/*     */         {
/* 526 */           TileEntityRendererDispatcher.field_147556_a.func_180546_a(tileentity1, partialTicks, destroyblockprogress.func_73106_e());
/*     */         }
/*     */       } 
/*     */       
/* 530 */       func_174969_t();
/* 531 */       this.field_72777_q.field_71460_t.func_175072_h();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean shouldRenderEntity(Entity ent, WorldPortal portal) {
/* 537 */     EnumFacing faceOn = portal.getFaceOn();
/* 538 */     return ((portal.getPair() != null && !portal.getPair().getCullRender()) || ((faceOn.func_82601_c() >= 0 || (ent.func_174813_aQ()).field_72340_a <= (portal.getFlatPlane()).field_72340_a) && (faceOn.func_82601_c() <= 0 || (ent.func_174813_aQ()).field_72336_d >= (portal.getFlatPlane()).field_72340_a) && (faceOn
/* 539 */       .func_96559_d() >= 0 || ((ent.func_174813_aQ()).field_72337_e + (ent.func_174813_aQ()).field_72338_b) / 2.0D <= (portal.getFlatPlane()).field_72338_b) && (faceOn
/* 540 */       .func_96559_d() <= 0 || ((ent.func_174813_aQ()).field_72337_e + (ent.func_174813_aQ()).field_72338_b) / 2.0D >= (portal.getFlatPlane()).field_72338_b) && (faceOn
/* 541 */       .func_82599_e() >= 0 || (ent.func_174813_aQ()).field_72339_c <= (portal.getFlatPlane()).field_72339_c) && (faceOn.func_82599_e() <= 0 || (ent.func_174813_aQ()).field_72334_f >= (portal.getFlatPlane()).field_72339_c)));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_184385_a(int p_184385_1_, int p_184385_2_, int p_184385_3_, int p_184385_4_, int p_184385_5_, int p_184385_6_, boolean p_184385_7_) {
/* 547 */     for (Map.Entry<WorldPortal, ViewFrustum> e : this.usedViewFrustums.entrySet())
/*     */     {
/* 549 */       ((ViewFrustum)e.getValue()).func_187474_a(p_184385_1_, p_184385_2_, p_184385_3_, p_184385_4_, p_184385_5_, p_184385_6_, p_184385_7_);
/*     */     }
/* 551 */     for (ViewFrustum frustum : this.freeViewFrustums)
/*     */     {
/* 553 */       frustum.func_187474_a(p_184385_1_, p_184385_2_, p_184385_3_, p_184385_4_, p_184385_5_, p_184385_6_, p_184385_7_);
/*     */     }
/*     */   }
/*     */   
/*     */   public void func_184377_a(@Nullable SoundEvent soundIn, BlockPos pos) {}
/*     */   
/*     */   public void func_184375_a(@Nullable EntityPlayer player, SoundEvent soundIn, SoundCategory category, double x, double y, double z, float volume, float pitch) {}
/*     */   
/*     */   public void func_180440_a(int soundID, BlockPos pos, int data) {}
/*     */   
/*     */   public void func_180439_a(EntityPlayer player, int type, BlockPos blockPosIn, int data) {}
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/render/world/RenderGlobalProxy.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */