/*     */ package portalgun.common.block;
/*     */ import agb;
/*     */ import amj;
/*     */ import anq;
/*     */ import java.util.Random;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import pw;
/*     */ import qx;
/*     */ import um;
/*     */ import xv;
/*     */ import yf;
/*     */ 
/*     */ public class BlockPortalMod extends aju {
/*     */   public BlockPortalMod(int i, int j) {
/*  17 */     super(i, j, agb.q);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public anw e(xv world, int i, int j, int k) {
/*  23 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(yf iblockaccess, int i, int j, int k) {
/*  29 */     anq te = iblockaccess.q(i, j, k);
/*  30 */     if (te != null && te instanceof TileEntityPortalMod) {
/*     */       
/*  32 */       TileEntityPortalMod tep = (TileEntityPortalMod)te;
/*  33 */       if (tep.isSpawner && !tep.isPortal) {
/*     */         
/*  35 */         float f = 0.1F;
/*  36 */         if (tep.spSet == 0)
/*     */         {
/*  38 */           a(0.0F, 1.0F - f, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */         }
/*  40 */         else if (tep.spSet == 1)
/*     */         {
/*  42 */           a(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
/*     */ 
/*     */         
/*     */         }
/*  46 */         else if (tep.spType == 1)
/*     */         {
/*  48 */           a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
/*     */         }
/*  50 */         else if (tep.spType == 2)
/*     */         {
/*  52 */           a(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */         }
/*  54 */         else if (tep.spType == 3)
/*     */         {
/*  56 */           a(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
/*     */         }
/*  58 */         else if (tep.spType == 4)
/*     */         {
/*  60 */           a(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
/*     */         }
/*     */       
/*     */       }
/*     */       else {
/*     */         
/*  66 */         a(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(xv world, int i, int j, int k, qx entityplayer, int l, float f, float f1, float f2) {
/*  74 */     anq te = world.q(i, j, k);
/*  75 */     if (te != null && te instanceof TileEntityPortalMod) {
/*     */       
/*  77 */       TileEntityPortalMod tep = (TileEntityPortalMod)te;
/*  78 */       if (tep.isSpawner && PortalGun.getSettings("canEditSpawners") == 1) {
/*     */         
/*  80 */         PortalGun.proxy.handleGUI(entityplayer, (anq)tep, 0);
/*  81 */         return true;
/*     */       } 
/*     */     } 
/*  84 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public um getPickBlock(anz target, xv world, int i, int j, int k) {
/*  90 */     anq te = world.q(i, j, k);
/*  91 */     if (te != null && te instanceof TileEntityPortalMod) {
/*     */       
/*  93 */       TileEntityPortalMod tep = (TileEntityPortalMod)te;
/*  94 */       if (tep.isSpawner)
/*     */       {
/*  96 */         return new um(PortalGun.itemPortalSpawner, 1);
/*     */       }
/*     */     } 
/*  99 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean c() {
/* 105 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean b() {
/* 111 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int a(Random random) {
/* 117 */     return 0;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public anq a(xv par1World) {
/* 123 */     return (anq)new TileEntityPortalMod();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int d() {
/* 129 */     return -1;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(xv world, int i, int j, int k, lq entity) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public String getTextureFile() {
/* 140 */     return "/portalgun/blocks.png";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean b_(xv world, int i, int j, int k, int l) {
/* 146 */     if (world.g(i, j, k) == agb.h || world.g(i, j, k) == agb.i)
/*     */     {
/* 148 */       return false;
/*     */     }
/* 150 */     if (l == 0) {
/*     */       
/* 152 */       j++;
/*     */     }
/* 154 */     else if (l == 1) {
/*     */       
/* 156 */       for (int ii = 0; ii < world.e.size(); ii++) {
/*     */         
/* 158 */         lq entity = world.e.get(ii);
/* 159 */         if (entity instanceof portalgun.common.entity.EntityPedestal && entity.S()) {
/*     */ 
/*     */ 
/*     */           
/* 163 */           float f = (float)(i + 0.5D - entity.t);
/* 164 */           float f1 = (float)(j - entity.u);
/* 165 */           float f2 = (float)(k + 0.5D - entity.v);
/* 166 */           float f3 = ke.c(f * f + f1 * f1 + f2 * f2);
/* 167 */           if (f3 < 0.4F)
/*     */           {
/* 169 */             return false; } 
/*     */         } 
/*     */       } 
/* 172 */       j--;
/*     */     }
/* 174 */     else if (l == 2) {
/*     */       
/* 176 */       k++;
/*     */     }
/* 178 */     else if (l == 3) {
/*     */       
/* 180 */       k--;
/*     */     }
/* 182 */     else if (l == 4) {
/*     */       
/* 184 */       i++;
/*     */     }
/* 186 */     else if (l == 5) {
/*     */       
/* 188 */       i--;
/*     */     } 
/* 190 */     int blockID = world.a(i, j, k);
/* 191 */     int meta = world.h(i, j, k);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 200 */     int[] metaArray = PortalGun.getBlockMetaInMap(Settings.portalBlockIds, blockID);
/* 201 */     if (metaArray != null)
/*     */     {
/* 203 */       if (PortalGun.getSettings("portalWhitelist") == 1) {
/*     */         
/* 205 */         boolean allowed = false;
/* 206 */         for (int metaList : metaArray) {
/*     */           
/* 208 */           if (meta == metaList) {
/*     */             
/* 210 */             allowed = true;
/*     */             break;
/*     */           } 
/*     */         } 
/* 214 */         if (!allowed)
/*     */         {
/* 216 */           return false;
/*     */         }
/*     */       }
/*     */       else {
/*     */         
/* 221 */         if (metaArray.length != 0 && metaArray[0] == -1)
/*     */         {
/* 223 */           return false;
/*     */         }
/* 225 */         for (int metaList : metaArray) {
/*     */           
/* 227 */           if (meta == metaList)
/*     */           {
/* 229 */             return false;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     }
/* 234 */     if (blockID == amj.N.cm)
/*     */     {
/* 236 */       return false;
/*     */     }
/* 238 */     return (world.isBlockSolidOnSide(i, j, k, ForgeDirection.getOrientation(l)) || blockID == amj.bg.cm);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isBlockReplaceable(xv world, int i, int j, int k) {
/* 245 */     anq te = world.q(i, j, k);
/* 246 */     if (te != null && te instanceof TileEntityPortalMod) {
/*     */       
/* 248 */       TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 249 */       if (tep.isSpawner && !tep.isPortal)
/*     */       {
/* 251 */         return true;
/*     */       }
/*     */     } 
/* 254 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int getLightValue(yf iba, int i, int j, int k) {
/* 260 */     anq te = iba.q(i, j, k);
/* 261 */     if (te != null && te instanceof TileEntityPortalMod) {
/*     */       
/* 263 */       TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 264 */       if (tep.isSpawner && !tep.isPortal)
/*     */       {
/* 266 */         return 0;
/*     */       }
/*     */     } 
/* 269 */     return t[this.cm];
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void g(xv world, int i, int j, int k) {
/* 276 */     super.g(world, i, j, k);
/* 277 */     if (world.a(i, j + 1, k) == 12 || world.a(i, j + 1, k) == 13)
/*     */     {
/* 279 */       if (!world.J) {
/*     */         
/* 281 */         pw entityfallingsand = new pw(world, (i + 0.5F), (j + 1.0F + 0.5F), (k + 0.5F), world.a(i, j + 1, k));
/* 282 */         world.d((lq)entityfallingsand);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(xv world, int i, int j, int k, int id, int meta) {
/* 290 */     anq te = world.q(i, j, k);
/* 291 */     if (te != null && te instanceof TileEntityPortalMod) {
/*     */       
/* 293 */       TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 294 */       if (tep.isPortal)
/*     */       {
/* 296 */         tep.removePortal();
/*     */       }
/* 298 */       if (tep.isSpawner)
/*     */       {
/* 300 */         tep.removeSpawner();
/*     */       }
/*     */     } 
/* 303 */     super.a(world, i, j, k, id, meta);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(xv world, int i, int j, int k, int l) {
/* 309 */     anq te = world.q(i, j, k);
/* 310 */     if (te != null && te instanceof TileEntityPortalMod) {
/*     */       
/* 312 */       TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 313 */       if (tep.firstUpdate || world.a(i, j, k) != this.cm) {
/*     */         return;
/*     */       }
/*     */       
/* 317 */       if (!tep.isPortal && !tep.isSpawner) {
/*     */         
/* 319 */         world.e(i, j, k, 0);
/*     */         
/*     */         return;
/*     */       } 
/* 323 */       if (tep.isPortal) {
/*     */         
/* 325 */         if (tep.tepPair != null && world.a(tep.tepPair.l, tep.tepPair.m, tep.tepPair.n) == PortalGun.blockPortal.cm) {
/*     */           
/* 327 */           anq te1 = world.q(tep.tepPair.l, tep.tepPair.m, tep.tepPair.n);
/* 328 */           if (!te1.equals(tep.tepPair))
/*     */           {
/* 330 */             tep.removePortal();
/*     */           }
/*     */         }
/*     */         else {
/*     */           
/* 335 */           tep.removePortal();
/*     */         } 
/*     */         
/* 338 */         if (!b_(world, i, j, k, tep.sideOn))
/*     */         {
/* 340 */           tep.removePortal();
/*     */         }
/*     */       } 
/* 343 */       if (tep.isSpawner) {
/*     */         
/* 345 */         if (tep.spPair != null && world.a(tep.spPair.l, tep.spPair.m, tep.spPair.n) == PortalGun.blockPortal.cm) {
/*     */           
/* 347 */           anq te1 = world.q(tep.spPair.l, tep.spPair.m, tep.spPair.n);
/* 348 */           if (!te1.equals(tep.spPair))
/*     */           {
/* 350 */             tep.removeSpawner();
/*     */           }
/*     */         }
/*     */         else {
/*     */           
/* 355 */           tep.removeSpawner();
/*     */         } 
/*     */         
/* 358 */         if (!b_(world, i, j, k, tep.spSideOn))
/*     */         {
/* 360 */           tep.removeSpawner();
/*     */         }
/*     */         
/* 363 */         if (tep.isSpawner)
/*     */         {
/* 365 */           if (!world.g.contains(tep)) {
/*     */             
/* 367 */             if (tep.k == null)
/*     */             {
/* 369 */               tep.k = world;
/*     */             }
/* 371 */             tep.g();
/*     */           } 
/*     */         }
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 378 */     if (world.a(i, j + 1, k) == 12 || world.a(i, j + 1, k) == 13)
/*     */     {
/* 380 */       if (!world.J) {
/*     */         
/* 382 */         pw entityfallingsand = new pw(world, (i + 0.5F), (j + 1.0F + 0.5F), (k + 0.5F), world.a(i, j + 1, k));
/* 383 */         world.d((lq)entityfallingsand);
/*     */       } 
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/block/BlockPortalMod.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */