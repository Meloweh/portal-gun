/*     */ package portalgun.common.block;
/*     */ import agb;
/*     */ import aju;
/*     */ import anq;
/*     */ import anw;
/*     */ import anz;
/*     */ import java.util.List;
/*     */ import java.util.Random;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityAFP;
/*     */ import portalgun.common.tileentity.TileEntityCubeDeployer;
/*     */ import portalgun.common.tileentity.TileEntityEEI;
/*     */ import portalgun.common.tileentity.TileEntityHEP;
/*     */ import pw;
/*     */ import px;
/*     */ import qx;
/*     */ import th;
/*     */ import um;
/*     */ import xv;
/*     */ import yf;
/*     */ 
/*     */ public class BlockMulti extends aju {
/*     */   public BlockMulti(int i) {
/*  25 */     super(i, 18, agb.q);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public anq a(xv var1) {
/*  31 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int a(int side, int meta) {
/*  37 */     switch (meta) {
/*     */       case 15:
/*  39 */         return 10;
/*  40 */       case 14: return 21;
/*  41 */       case 13: return 26;
/*  42 */       case 12: return 18;
/*  43 */       case 9: return 5;
/*     */     } 
/*  45 */     return this.cl;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public anw e(xv world, int i, int j, int k) {
/*  51 */     int meta = world.h(i, j, k);
/*  52 */     anq te = world.q(i, j, k);
/*  53 */     float f = 0.0625F;
/*  54 */     float f1 = 0.1875F;
/*     */     
/*  56 */     switch (meta) {
/*     */ 
/*     */       
/*     */       case 10:
/*     */       case 14:
/*  61 */         a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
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
/* 149 */         return super.e(world, i, j, k);case 12: if (te != null && te instanceof TileEntityEEI) { TileEntityEEI eei = (TileEntityEEI)te; switch (eei.type) { case 0: a(f1, f1, 1.0F - f, 1.0F - f1, 1.0F - f1, 1.0F); break;case 1: a(f1, f1, 0.0F, 1.0F - f1, 1.0F - f1, f); break;case 2: a(1.0F - f, f1, f1, 1.0F, 1.0F - f1, 1.0F - f1); break;case 3: a(0.0F, f1, f1, f, 1.0F - f1, 1.0F - f1); break; }  }  return super.e(world, i, j, k);case 13: if (te != null && te instanceof TileEntityHEP) { TileEntityHEP hep = (TileEntityHEP)te; f = 0.25F; if (hep.isCatcher) { switch (hep.sideOn) { case 0: a(0.0F, 1.0F - f, 0.0F, 1.0F, 1.0F, 1.0F); break;case 1: a(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F); break;case 2: a(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F); break;case 3: a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f); break;case 4: a(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F); break;case 5: a(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F); break; }  } else { a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F); }  }  return super.e(world, i, j, k);
/*     */     } 
/*     */     return null;
/*     */   }
/*     */   
/*     */   public void a(yf iblockaccess, int i, int j, int k) {
/* 155 */     int meta = iblockaccess.h(i, j, k);
/* 156 */     anq te = iblockaccess.q(i, j, k);
/* 157 */     float f = 0.0625F;
/* 158 */     float f1 = 0.1875F;
/* 159 */     switch (meta) {
/*     */ 
/*     */       
/*     */       case 10:
/*     */       case 14:
/* 164 */         a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */         break;
/*     */ 
/*     */       
/*     */       case 12:
/* 169 */         if (te != null && te instanceof TileEntityEEI) {
/*     */           
/* 171 */           TileEntityEEI eei = (TileEntityEEI)te;
/* 172 */           switch (eei.type) {
/*     */ 
/*     */             
/*     */             case 0:
/* 176 */               a(f1, f1, 1.0F - f, 1.0F - f1, 1.0F - f1, 1.0F);
/*     */               break;
/*     */ 
/*     */             
/*     */             case 1:
/* 181 */               a(f1, f1, 0.0F, 1.0F - f1, 1.0F - f1, f);
/*     */               break;
/*     */ 
/*     */             
/*     */             case 2:
/* 186 */               a(1.0F - f, f1, f1, 1.0F, 1.0F - f1, 1.0F - f1);
/*     */               break;
/*     */ 
/*     */             
/*     */             case 3:
/* 191 */               a(0.0F, f1, f1, f, 1.0F - f1, 1.0F - f1);
/*     */               break;
/*     */           } 
/*     */ 
/*     */         
/*     */         } 
/*     */         break;
/*     */       
/*     */       case 13:
/* 200 */         if (te != null && te instanceof TileEntityHEP) {
/*     */           
/* 202 */           TileEntityHEP hep = (TileEntityHEP)te;
/* 203 */           f = 0.25F;
/* 204 */           if (hep.isCatcher) {
/*     */             
/* 206 */             switch (hep.sideOn) {
/*     */ 
/*     */               
/*     */               case 0:
/* 210 */                 a(0.0F, 1.0F - f, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 1:
/* 215 */                 a(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 2:
/* 220 */                 a(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 3:
/* 225 */                 a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 4:
/* 230 */                 a(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 5:
/* 235 */                 a(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
/*     */                 break;
/*     */             } 
/*     */ 
/*     */             
/*     */             break;
/*     */           } 
/* 242 */           a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */         } 
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case 15:
/* 249 */         f = 0.1F;
/* 250 */         if (te != null && te instanceof TileEntityAFP) {
/*     */           
/* 252 */           TileEntityAFP afp = (TileEntityAFP)te;
/* 253 */           switch (afp.set) {
/*     */ 
/*     */             
/*     */             case 0:
/* 257 */               a(0.0F, 1.0F - f, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */               break;
/*     */ 
/*     */             
/*     */             case 1:
/* 262 */               a(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
/*     */               break;
/*     */ 
/*     */             
/*     */             case 2:
/* 267 */               switch (afp.type) {
/*     */ 
/*     */                 
/*     */                 case 1:
/* 271 */                   a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 2:
/* 276 */                   a(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 3:
/* 281 */                   a(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
/*     */                   break;
/*     */ 
/*     */                 
/*     */                 case 4:
/* 286 */                   a(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
/*     */                   break;
/*     */               } 
/*     */               break;
/*     */           } 
/*     */         } 
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public anq createNewTileEntity(xv world, int meta) {
/* 302 */     switch (meta) {
/*     */       case 15:
/* 304 */         return (anq)new TileEntityAFP();
/* 305 */       case 14: return (anq)new TileEntityCubeDeployer();
/* 306 */       case 13: return (anq)new TileEntityHEP();
/* 307 */       case 12: return (anq)new TileEntityEEI();
/*     */     } 
/* 309 */     return a(world);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean hasTileEntity(int metadata) {
/* 315 */     return (this.cs && metadata >= 10);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public um getPickBlock(anz target, xv world, int i, int j, int k) {
/* 321 */     anq te = world.q(i, j, k);
/* 322 */     int meta = world.h(i, j, k);
/* 323 */     switch (meta) {
/*     */ 
/*     */       
/*     */       case 15:
/* 327 */         return new um(PortalGun.itemAFP, 1);
/*     */ 
/*     */       
/*     */       case 14:
/* 331 */         if (te instanceof TileEntityCubeDeployer) {
/*     */           
/* 333 */           TileEntityCubeDeployer dep = (TileEntityCubeDeployer)te;
/* 334 */           return new um(PortalGun.itemMulti, 1, (dep.type <= 2) ? (dep.type + 1) : 7);
/*     */         } 
/*     */         break;
/*     */ 
/*     */       
/*     */       case 13:
/* 340 */         if (te instanceof TileEntityHEP) {
/*     */           
/* 342 */           TileEntityHEP hep = (TileEntityHEP)te;
/* 343 */           return new um(PortalGun.itemMulti, 1, hep.isCatcher ? 5 : 4);
/*     */         } 
/*     */         break;
/*     */ 
/*     */       
/*     */       case 12:
/* 349 */         return new um(PortalGun.itemMulti, 1, 13);
/*     */     } 
/*     */     
/* 352 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(xv world, int i, int j, int k, qx entityplayer, int l, float f, float f1, float f2) {
/* 358 */     int meta = world.h(i, j, k);
/* 359 */     if (meta == 15) {
/*     */       
/* 361 */       if (PortalGun.getSettings("afpCanBeEdited") == 1 && !entityplayer.ah()) {
/*     */         
/* 363 */         anq te = world.q(i, j, k);
/* 364 */         if (te != null && te instanceof TileEntityAFP)
/*     */         {
/* 366 */           TileEntityAFP afp = (TileEntityAFP)te;
/* 367 */           PortalGun.proxy.handleGUI(entityplayer, (anq)afp, 1);
/* 368 */           return true;
/*     */         }
/*     */       
/*     */       } 
/* 372 */     } else if (meta == 13) {
/*     */       
/* 374 */       if (PortalGun.getSettings("hepCanBeReleased") == 1 && entityplayer.ah()) {
/*     */         
/* 376 */         anq te = world.q(i, j, k);
/* 377 */         if (te != null && te instanceof TileEntityHEP) {
/*     */           
/* 379 */           TileEntityHEP hep = (TileEntityHEP)te;
/* 380 */           if (hep.isCatcher && hep.active) {
/*     */             
/* 382 */             hep.releaseHEP();
/* 383 */             return true;
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 388 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(xv world, int i, int j, int k, lq entity) {
/* 394 */     int meta = world.h(i, j, k);
/* 395 */     if (meta == 15)
/*     */     {
/* 397 */       if (!(entity instanceof portalgun.common.entity.EntityPedestal) && !(entity instanceof qz) && (!world.J || (world.J && !(entity instanceof aze)))) {
/*     */         
/* 399 */         TileEntityAFP afp = (TileEntityAFP)world.q(i, j, k);
/* 400 */         if (!afp.readNBT)
/*     */         {
/* 402 */           if (afp.pair == null) {
/*     */             
/* 404 */             afp.remove();
/*     */           }
/*     */           else {
/*     */             
/* 408 */             afp.launchEntity(entity);
/*     */           } 
/*     */         }
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getTextureFile() {
/* 418 */     return "/portalgun/blocks.png";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean u() {
/* 424 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int getLightValue(yf world, int x, int y, int z) {
/* 430 */     if (world.h(x, y, z) == 10) {
/*     */       
/* 432 */       if (world.a(x, y - 1, z) != 0)
/*     */       {
/* 434 */         return amj.p[world.a(x, y - 1, z)].getLightValue(world, x, y - 1, z);
/*     */       }
/* 436 */       return 0;
/*     */     } 
/* 438 */     return t[this.cm];
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void g(xv world, int i, int j, int k) {
/* 445 */     super.g(world, i, j, k);
/* 446 */     if (e(world, i, j, k) == null && (world.a(i, j + 1, k) == 12 || world.a(i, j + 1, k) == 13))
/*     */     {
/* 448 */       if (!world.J) {
/*     */         
/* 450 */         pw entityfallingsand = new pw(world, (i + 0.5F), (j + 1.0F + 0.5F), (k + 0.5F), world.a(i, j + 1, k));
/* 451 */         world.d((lq)entityfallingsand);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(xv world, int i, int j, int k, int l, int l1) {
/* 459 */     anq te = world.q(i, j, k);
/* 460 */     if (te != null)
/*     */     {
/* 462 */       if (te instanceof TileEntityCubeDeployer) {
/*     */         
/* 464 */         TileEntityCubeDeployer dep = (TileEntityCubeDeployer)te;
/* 465 */         dropSelfAsItem(world, i, j, k, new um(PortalGun.itemMulti, 1, (dep.type <= 2) ? (dep.type + 1) : 7));
/*     */         
/* 467 */         if (dep.entCubeDeployed != null)
/*     */         {
/* 469 */           dep.entCubeDeployed.x();
/*     */         }
/*     */       }
/* 472 */       else if (te instanceof TileEntityEEI) {
/*     */         
/* 474 */         dropSelfAsItem(world, i, j, k, new um(PortalGun.itemMulti, 1, 13));
/*     */       }
/* 476 */       else if (te instanceof TileEntityHEP) {
/*     */         
/* 478 */         TileEntityHEP hep = (TileEntityHEP)te;
/* 479 */         dropSelfAsItem(world, i, j, k, new um(PortalGun.itemMulti, 1, hep.isCatcher ? 5 : 4));
/* 480 */         int xTile = i;
/* 481 */         int yTile = j;
/* 482 */         int zTile = k;
/*     */         
/* 484 */         if (hep.sideOn == 0) {
/*     */           
/* 486 */           yTile++;
/*     */         }
/* 488 */         else if (hep.sideOn == 1) {
/*     */           
/* 490 */           yTile--;
/*     */         }
/* 492 */         else if (hep.sideOn == 2) {
/*     */           
/* 494 */           zTile++;
/*     */         }
/* 496 */         else if (hep.sideOn == 3) {
/*     */           
/* 498 */           zTile--;
/*     */         }
/* 500 */         else if (hep.sideOn == 4) {
/*     */           
/* 502 */           xTile++;
/*     */         }
/* 504 */         else if (hep.sideOn == 5) {
/*     */           
/* 506 */           xTile--;
/*     */         } 
/* 508 */         world.h(xTile, yTile, zTile, world.a(xTile, yTile, zTile));
/*     */       }
/* 510 */       else if (te instanceof TileEntityAFP) {
/*     */         
/* 512 */         TileEntityAFP afp = (TileEntityAFP)te;
/* 513 */         afp.remove();
/*     */       } 
/*     */     }
/* 516 */     super.a(world, i, j, k, l, l1);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(xv world, int i, int j, int k, int l) {
/* 522 */     int meta = world.h(i, j, k);
/* 523 */     anq te = world.q(i, j, k);
/* 524 */     if (e(world, i, j, k) == null && (world.a(i, j + 1, k) == 12 || world.a(i, j + 1, k) == 13))
/*     */     {
/* 526 */       if (!world.J) {
/*     */         
/* 528 */         pw entityfallingsand = new pw(world, (i + 0.5F), (j + 1.0F + 0.5F), (k + 0.5F), world.a(i, j + 1, k));
/* 529 */         world.d((lq)entityfallingsand);
/*     */       } 
/*     */     }
/* 532 */     switch (meta) {
/*     */ 
/*     */       
/*     */       case 15:
/* 536 */         if (te != null && te instanceof TileEntityAFP) {
/*     */           
/* 538 */           TileEntityAFP afp = (TileEntityAFP)te;
/* 539 */           if (!afp.readNBT) {
/*     */             
/* 541 */             if (afp.canStay()) {
/*     */               
/* 543 */               if (afp.pair != null && world.a(afp.pair.l, afp.pair.m, afp.pair.n) == this.cm) {
/*     */                 
/* 545 */                 anq te1 = world.q(afp.pair.l, afp.pair.m, afp.pair.n);
/* 546 */                 if (!te1.equals(afp.pair))
/*     */                 {
/* 548 */                   afp.remove();
/*     */                 }
/*     */                 
/*     */                 break;
/*     */               } 
/* 553 */               afp.remove();
/*     */               
/*     */               break;
/*     */             } 
/*     */             
/* 558 */             afp.remove();
/*     */           } 
/*     */         } 
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case 14:
/* 566 */         if (!world.s(i, j + 1, k)) {
/*     */           
/* 568 */           world.e(i, j, k, 0);
/*     */           return;
/*     */         } 
/*     */         break;
/*     */ 
/*     */       
/*     */       case 13:
/* 575 */         if (te != null && te instanceof TileEntityHEP) {
/*     */           
/* 577 */           TileEntityHEP hep = (TileEntityHEP)te;
/* 578 */           boolean flag = false;
/* 579 */           if (hep.sideOn == 0 && world.s(i, j + 1, k)) {
/*     */             
/* 581 */             flag = true;
/*     */           }
/* 583 */           else if (hep.sideOn == 1 && world.s(i, j - 1, k)) {
/*     */             
/* 585 */             flag = true;
/*     */           }
/* 587 */           else if (hep.sideOn == 2 && world.s(i, j, k + 1)) {
/*     */             
/* 589 */             flag = true;
/*     */           }
/* 591 */           else if (hep.sideOn == 3 && world.s(i, j, k - 1)) {
/*     */             
/* 593 */             flag = true;
/*     */           }
/* 595 */           else if (hep.sideOn == 4 && world.s(i + 1, j, k)) {
/*     */             
/* 597 */             flag = true;
/*     */           }
/* 599 */           else if (hep.sideOn == 5 && world.s(i - 1, j, k)) {
/*     */             
/* 601 */             flag = true;
/*     */           } 
/* 603 */           if (!flag) {
/*     */             
/* 605 */             world.e(i, j, k, 0);
/*     */             return;
/*     */           } 
/*     */         } 
/*     */         break;
/*     */ 
/*     */       
/*     */       case 12:
/* 613 */         if (te != null && te instanceof TileEntityEEI) {
/*     */           
/* 615 */           TileEntityEEI eei = (TileEntityEEI)te;
/* 616 */           boolean flag = false;
/* 617 */           if (eei.type == 0 && world.s(i, j, k + 1))
/*     */           {
/* 619 */             flag = true;
/*     */           }
/* 621 */           if (eei.type == 1 && world.s(i, j, k - 1))
/*     */           {
/* 623 */             flag = true;
/*     */           }
/* 625 */           if (eei.type == 2 && world.s(i + 1, j, k))
/*     */           {
/* 627 */             flag = true;
/*     */           }
/* 629 */           if (eei.type == 3 && world.s(i - 1, j, k))
/*     */           {
/* 631 */             flag = true;
/*     */           }
/* 633 */           if (!flag) {
/*     */             
/* 635 */             world.e(i, j, k, 0);
/*     */             return;
/*     */           } 
/*     */         } 
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void dropSelfAsItem(xv world, int i, int j, int k, um is) {
/* 646 */     if (world.J) {
/*     */       return;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 652 */     float f = 0.5F;
/* 653 */     double d = (world.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 654 */     double d1 = (world.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 655 */     double d2 = (world.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/* 656 */     px entityitem = new px(world, i + d, j + d1, k + d2, is);
/* 657 */     entityitem.c = 10;
/* 658 */     world.d((lq)entityitem);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean b(yf iblockaccess, int i, int j, int k, int l) {
/* 667 */     int i1 = iblockaccess.h(i, j, k);
/* 668 */     anq te = iblockaccess.q(i, j, k);
/* 669 */     if (i1 == 13)
/*     */     {
/* 671 */       if (te != null && te instanceof TileEntityHEP) {
/*     */         
/* 673 */         TileEntityHEP hep = (TileEntityHEP)te;
/* 674 */         return (hep.isCatcher && hep.active);
/*     */       } 
/*     */     }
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
/* 694 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean c(yf iblockaccess, int i, int j, int k, int l) {
/* 700 */     int i1 = iblockaccess.h(i, j, k);
/* 701 */     anq te = iblockaccess.q(i, j, k);
/* 702 */     if (i1 == 13)
/*     */     {
/* 704 */       if (te != null && te instanceof TileEntityHEP) {
/*     */         
/* 706 */         TileEntityHEP hep = (TileEntityHEP)te;
/* 707 */         return (hep.isCatcher && hep.active && l == hep.sideOn);
/*     */       } 
/*     */     }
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
/* 726 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean c() {
/* 732 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean b() {
/* 738 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int a(Random random) {
/* 744 */     return 0;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int quantityDropped(int meta, int fortune, Random random) {
/* 750 */     return 0;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float m(xv world, int i, int j, int k) {
/* 756 */     int md = world.h(i, j, k);
/* 757 */     if (md == 12)
/*     */     {
/* 759 */       return 0.3F;
/*     */     }
/* 761 */     if (md == 14 || md == 10)
/*     */     {
/* 763 */       return 0.7F;
/*     */     }
/* 765 */     return this.cn;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int n() {
/* 771 */     return 1;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int d() {
/* 777 */     return PortalGun.renderMultiBlock;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected um f_(int par1) {
/* 783 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int par1, th par2CreativeTabs, List par3List) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean i() {
/* 794 */     return true;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/block/BlockMulti.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */