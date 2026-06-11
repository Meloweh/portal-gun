/*     */ package portalgun.common.item;
/*     */ import amj;
/*     */ import anq;
/*     */ import java.util.List;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityCube;
/*     */ import portalgun.common.entity.EntityRadio;
/*     */ import portalgun.common.tileentity.TileEntityCubeDeployer;
/*     */ import portalgun.common.tileentity.TileEntityEEI;
/*     */ import portalgun.common.tileentity.TileEntityHEP;
/*     */ import qx;
/*     */ import th;
/*     */ import uk;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class ItemMulti extends uk {
/*     */   public ItemMulti(int i) {
/*  20 */     super(i);
/*  21 */     this.ch = 1;
/*  22 */     e(0);
/*  23 */     a(true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getTextureFile() {
/*  29 */     return "/portalgun/blocks.png";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String c_(um is) {
/*  35 */     int dmg = is.j();
/*  36 */     switch (dmg) {
/*     */ 
/*     */       
/*     */       case 0:
/*  40 */         return "item.PortalCube";
/*     */ 
/*     */       
/*     */       case 1:
/*  44 */         return "item.PortalCCube";
/*     */ 
/*     */       
/*     */       case 2:
/*  48 */         return "item.PortalCubeD";
/*     */ 
/*     */       
/*     */       case 3:
/*  52 */         return "item.PortalCCubeD";
/*     */ 
/*     */       
/*     */       case 4:
/*  56 */         return "item.PortalHEPT";
/*     */ 
/*     */       
/*     */       case 5:
/*  60 */         return "item.PortalHEPC";
/*     */ 
/*     */       
/*     */       case 6:
/*  64 */         return "item.PortalDRC";
/*     */ 
/*     */       
/*     */       case 7:
/*  68 */         return "item.PortalDRCD";
/*     */ 
/*     */       
/*     */       case 8:
/*  72 */         return "item.PortalTDBE";
/*     */ 
/*     */       
/*     */       case 9:
/*  76 */         return "item.PortalTDBC";
/*     */ 
/*     */       
/*     */       case 10:
/*  80 */         return "item.PortalTDBS";
/*     */ 
/*     */       
/*     */       case 11:
/*  84 */         return "item.PortalRadio";
/*     */ 
/*     */       
/*     */       case 12:
/*  88 */         return "item.PortalCheckPoint";
/*     */ 
/*     */       
/*     */       case 13:
/*  92 */         return "item.PortalEEI";
/*     */ 
/*     */       
/*     */       case 14:
/*  96 */         return "item.PortalFizzler";
/*     */     } 
/*     */ 
/*     */     
/* 100 */     return a();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public th[] getCreativeTabs() {
/* 108 */     return new th[] { th.f, th.d, th.c, th.b, PortalGun.creativeTabPortalGun };
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int par1, th tab, List<um> itemList) {
/* 114 */     if (this.cg != uk.bs.cg && this.cg != uk.bC.cg) {
/*     */       
/* 116 */       boolean cube = PortalGun.isModPartEnabled(PortalGun.EnumModPart.STORAGECUBES);
/* 117 */       boolean fizzler = PortalGun.isModPartEnabled(PortalGun.EnumModPart.FIZZLER);
/* 118 */       boolean hep = PortalGun.isModPartEnabled(PortalGun.EnumModPart.HEP);
/* 119 */       boolean deco = PortalGun.isModPartEnabled(PortalGun.EnumModPart.DECORATIVE);
/* 120 */       if (cube && (tab == null || tab == PortalGun.creativeTabPortalGun || tab == th.f)) {
/*     */         
/* 122 */         itemList.add(new um(this, 1, 0));
/* 123 */         itemList.add(new um(this, 1, 1));
/* 124 */         itemList.add(new um(this, 1, 2));
/* 125 */         itemList.add(new um(this, 1, 3));
/* 126 */         itemList.add(new um(this, 1, 11));
/*     */       } 
/* 128 */       if (fizzler && (tab == null || tab == PortalGun.creativeTabPortalGun || tab == th.c))
/*     */       {
/* 130 */         itemList.add(new um(this, 1, 14));
/*     */       }
/* 132 */       if (hep && (tab == null || tab == PortalGun.creativeTabPortalGun || tab == th.d)) {
/*     */         
/* 134 */         itemList.add(new um(this, 1, 4));
/* 135 */         itemList.add(new um(this, 1, 5));
/*     */       } 
/* 137 */       if (deco)
/*     */       {
/* 139 */         if (tab == null || tab == PortalGun.creativeTabPortalGun || tab == th.c)
/*     */         {
/* 141 */           itemList.add(new um(this, 1, 13)); } 
/*     */       }
/*     */     } 
/*     */   }
/*     */   
/*     */   public boolean a(um is, qx player, xv world, int i, int j, int k, int l, float f, float f1, float f2) {
/*     */     float yaw;
/*     */     int ii;
/*     */     float yaw90;
/* 150 */     int jj, kk, blockid = world.a(i, j, k);
/* 151 */     int meta = world.h(i, j, k);
/* 152 */     int dmg = is.j();
/* 153 */     switch (dmg) {
/*     */ 
/*     */       
/*     */       case 0:
/*     */       case 1:
/*     */       case 6:
/* 159 */         switch (l) {
/*     */ 
/*     */           
/*     */           case 0:
/* 163 */             j--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 1:
/* 168 */             if (blockid != amj.aV.cm && blockid != amj.aa.cm)
/*     */             {
/* 170 */               j++;
/*     */             }
/*     */             break;
/*     */ 
/*     */           
/*     */           case 2:
/* 176 */             k--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 3:
/* 181 */             k++;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 4:
/* 186 */             i--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 5:
/* 191 */             i++;
/*     */             break;
/*     */         } 
/*     */ 
/*     */         
/* 196 */         yaw = player.z % 360.0F;
/* 197 */         yaw90 = yaw % 90.0F;
/* 198 */         if (yaw > 0.0F) {
/*     */           
/* 200 */           yaw -= yaw90;
/* 201 */           if (yaw90 > 45.0F)
/*     */           {
/* 203 */             yaw += 90.0F;
/*     */           }
/*     */         }
/*     */         else {
/*     */           
/* 208 */           yaw -= yaw90;
/* 209 */           if (yaw90 < -45.0F)
/*     */           {
/* 211 */             yaw -= 90.0F;
/*     */           }
/*     */         } 
/*     */         
/* 215 */         if (!world.J) {
/*     */           
/* 217 */           EntityCube cube = new EntityCube(world, (i + 0.5F), (j + 0.5F), (k + 0.5F), (dmg <= 1) ? (is.j() + 1) : 3);
/* 218 */           cube.z = yaw + 0.1F;
/* 219 */           world.d((lq)cube);
/*     */         } 
/* 221 */         is.a--;
/* 222 */         return true;
/*     */ 
/*     */       
/*     */       case 2:
/*     */       case 3:
/*     */       case 7:
/* 228 */         switch (l) {
/*     */ 
/*     */           
/*     */           case 0:
/* 232 */             j--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 1:
/* 237 */             return false;
/*     */ 
/*     */           
/*     */           case 2:
/* 241 */             k--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 3:
/* 246 */             k++;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 4:
/* 251 */             i--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 5:
/* 256 */             i++;
/*     */             break;
/*     */         } 
/*     */         
/* 260 */         if (world.s(i, j + 1, k) && player.a(i, j, k, l, is) && world.a(1, i, j, k, false, l, (lq)null)) {
/*     */           
/* 262 */           world.d(i, j, k, PortalGun.blockMulti.cm, 14);
/* 263 */           anq te = world.q(i, j, k);
/* 264 */           if (te != null && te instanceof TileEntityCubeDeployer) {
/*     */             
/* 266 */             TileEntityCubeDeployer dep = (TileEntityCubeDeployer)te;
/* 267 */             dep.type = (dmg <= 3) ? (is.j() - 1) : 3;
/*     */             
/* 269 */             is.a--;
/* 270 */             return true;
/*     */           } 
/*     */ 
/*     */           
/* 274 */           world.e(i, j, k, 0);
/*     */         } 
/*     */         
/* 277 */         return true;
/*     */ 
/*     */       
/*     */       case 4:
/*     */       case 5:
/* 282 */         if (world.s(i, j, k)) {
/*     */           
/* 284 */           switch (l) {
/*     */ 
/*     */             
/*     */             case 0:
/* 288 */               j--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 1:
/* 293 */               if (blockid != amj.aV.cm && blockid != amj.aa.cm)
/*     */               {
/* 295 */                 j++;
/*     */               }
/*     */               break;
/*     */ 
/*     */             
/*     */             case 2:
/* 301 */               k--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 3:
/* 306 */               k++;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 4:
/* 311 */               i--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 5:
/* 316 */               i++;
/*     */               break;
/*     */           } 
/*     */           
/* 320 */           if (player.a(i, j, k, l, is) && world.a(1, i, j, k, false, l, (lq)null)) {
/*     */             
/* 322 */             world.d(i, j, k, PortalGun.blockMulti.cm, 13);
/* 323 */             anq te = world.q(i, j, k);
/* 324 */             if (te != null && te instanceof TileEntityHEP) {
/*     */               
/* 326 */               TileEntityHEP hep = (TileEntityHEP)te;
/* 327 */               hep.setupType(l, (dmg == 5));
/*     */               
/* 329 */               is.a--;
/* 330 */               return true;
/*     */             } 
/*     */ 
/*     */             
/* 334 */             world.e(i, j, k, 0);
/*     */           } 
/*     */         } 
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case 11:
/* 342 */         if (!world.J) {
/*     */           
/* 344 */           switch (l) {
/*     */ 
/*     */             
/*     */             case 0:
/* 348 */               j--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 1:
/* 353 */               if (blockid != amj.aV.cm && blockid != amj.aa.cm)
/*     */               {
/* 355 */                 j++;
/*     */               }
/*     */               break;
/*     */ 
/*     */             
/*     */             case 2:
/* 361 */               k--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 3:
/* 366 */               k++;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 4:
/* 371 */               i--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 5:
/* 376 */               i++;
/*     */               break;
/*     */           } 
/*     */           
/* 380 */           yaw = player.z % 360.0F;
/* 381 */           float yaw45 = yaw % 45.0F;
/* 382 */           if (yaw > 0.0F) {
/*     */             
/* 384 */             yaw -= yaw45;
/* 385 */             if (yaw45 > 22.5F)
/*     */             {
/* 387 */               yaw += 45.0F;
/*     */             }
/*     */           }
/*     */           else {
/*     */             
/* 392 */             yaw -= yaw45;
/* 393 */             if (yaw45 < -22.5F)
/*     */             {
/* 395 */               yaw -= 45.0F;
/*     */             }
/*     */           } 
/* 398 */           world.d((lq)new EntityRadio(world, i + 0.5D, j, k + 0.5D, yaw));
/*     */         } 
/* 400 */         is.a--;
/* 401 */         return true;
/*     */ 
/*     */       
/*     */       case 13:
/* 405 */         ii = i;
/* 406 */         jj = j;
/* 407 */         kk = k;
/* 408 */         switch (l) {
/*     */ 
/*     */           
/*     */           case 0:
/*     */           case 1:
/* 413 */             return false;
/*     */ 
/*     */           
/*     */           case 2:
/* 417 */             k--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 3:
/* 422 */             k++;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 4:
/* 427 */             i--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 5:
/* 432 */             i++;
/*     */             break;
/*     */         } 
/*     */         
/* 436 */         if (world.s(ii, jj, kk) && player.a(i, j, k, l, is) && world.a(1, i, j, k, false, l, (lq)null)) {
/*     */           
/* 438 */           world.d(i, j, k, PortalGun.blockMulti.cm, 12);
/* 439 */           anq te = world.q(i, j, k);
/* 440 */           if (te != null && te instanceof TileEntityEEI) {
/*     */             
/* 442 */             TileEntityEEI eei = (TileEntityEEI)te;
/* 443 */             eei.type = l - 2;
/*     */             
/* 445 */             is.a--;
/* 446 */             return true;
/*     */           } 
/*     */ 
/*     */           
/* 450 */           world.e(i, j, k, 0);
/*     */         } 
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case 14:
/* 457 */         if (!world.J)
/*     */         {
/* 459 */           switch (l) {
/*     */ 
/*     */             
/*     */             case 0:
/* 463 */               j--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 1:
/* 468 */               if (blockid != amj.aV.cm && blockid != amj.aa.cm)
/*     */               {
/* 470 */                 j++;
/*     */               }
/*     */               break;
/*     */ 
/*     */             
/*     */             case 2:
/* 476 */               k--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 3:
/* 481 */               k++;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 4:
/* 486 */               i--;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 5:
/* 491 */               i++;
/*     */               break;
/*     */           } 
/*     */         
/*     */         }
/* 496 */         player.b("[PortalGun] I told you not to use it!");
/* 497 */         return world.isBlockSolidOnSide(i, j, k, ForgeDirection.getOrientation(l), false);
/*     */     } 
/*     */ 
/*     */     
/* 501 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemMulti.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */