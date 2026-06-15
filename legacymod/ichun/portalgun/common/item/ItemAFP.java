/*     */ package portalgun.common.item;
/*     */ import amj;
/*     */ import anq;
/*     */ import java.util.List;
/*     */ import ke;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityAFP;
/*     */ import qx;
/*     */ import th;
/*     */ import uk;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class ItemAFP extends uk {
/*     */   public ItemAFP(int i) {
/*  17 */     super(i);
/*  18 */     this.ch = 1;
/*  19 */     e(0);
/*  20 */     a(true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getTextureFile() {
/*  26 */     return "/portalgun/items.png";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public th[] getCreativeTabs() {
/*  32 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/*  38 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.FAITHPLATE) && this.cg != uk.bs.cg && this.cg != uk.bC.cg)
/*     */     {
/*  40 */       itemList.add(new um(this, 1));
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(um itemstack, qx entityplayer, xv world, int i, int j, int k, int l, float f, float f1, float f2) {
/*  47 */     int ii = i;
/*  48 */     int jj = j;
/*  49 */     int kk = k;
/*  50 */     int bId = world.a(i, j, k);
/*  51 */     if (bId == amj.aV.cm) {
/*     */       
/*  53 */       j--;
/*  54 */       bId = world.a(i, j, k);
/*     */     } 
/*  56 */     int ptype = 2;
/*  57 */     switch (l) {
/*     */ 
/*     */       
/*     */       case 0:
/*  61 */         j--;
/*  62 */         ptype = 0;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 1:
/*  67 */         j++;
/*  68 */         ptype = 1;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 2:
/*  73 */         k--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 3:
/*  78 */         k++;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 4:
/*  83 */         i--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 5:
/*  88 */         i++;
/*     */         break;
/*     */     } 
/*     */     
/*  92 */     if (canPlaceAFPAt(world, i, j, k, l)) {
/*     */       
/*  94 */       int yawDir = 0;
/*  95 */       if (l <= 1) {
/*     */         
/*  97 */         yawDir = ke.c(((entityplayer.z + 180.0F) * 4.0F / 360.0F) - 0.5D) & 0x3;
/*  98 */         switch (yawDir) {
/*     */ 
/*     */           
/*     */           case 0:
/* 102 */             ii++;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 1:
/* 107 */             kk++;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 2:
/* 112 */             ii--;
/*     */             break;
/*     */ 
/*     */           
/*     */           case 3:
/* 117 */             kk--;
/*     */             break;
/*     */         } 
/*     */         
/* 121 */         if (canPlaceAFPAt(world, ii, j, kk, l))
/*     */         {
/* 123 */           world.d(i, j, k, PortalGun.blockMulti.cm, 15);
/* 124 */           world.d(ii, j, kk, PortalGun.blockMulti.cm, 15);
/* 125 */           anq te = world.q(i, j, k);
/* 126 */           anq te1 = world.q(ii, j, kk);
/* 127 */           if (te != null && te1 != null && te instanceof TileEntityAFP && te1 instanceof TileEntityAFP) {
/*     */             
/* 129 */             TileEntityAFP afp = (TileEntityAFP)te;
/* 130 */             TileEntityAFP afp1 = (TileEntityAFP)te1;
/* 131 */             afp.setupType(ptype, l, yawDir, false, afp1);
/* 132 */             afp1.setupType(ptype, l, yawDir, true, afp);
/* 133 */             itemstack.a--;
/* 134 */             return true;
/*     */           } 
/*     */ 
/*     */           
/* 138 */           world.e(i, j, k, 0);
/* 139 */           world.e(ii, j, kk, 0);
/*     */         }
/*     */       
/*     */       }
/*     */       else {
/*     */         
/* 145 */         jj = j;
/* 146 */         if (entityplayer.A < 0.0F) {
/*     */           
/* 148 */           jj++;
/*     */         }
/*     */         else {
/*     */           
/* 152 */           jj--;
/*     */         } 
/* 154 */         if (canPlaceAFPAt(world, i, jj, k, l)) {
/*     */           
/* 156 */           world.d(i, j, k, PortalGun.blockMulti.cm, 15);
/* 157 */           world.d(i, jj, k, PortalGun.blockMulti.cm, 15);
/* 158 */           anq te = world.q(i, j, k);
/* 159 */           anq te1 = world.q(i, jj, k);
/* 160 */           if (te != null && te1 != null && te instanceof TileEntityAFP && te1 instanceof TileEntityAFP) {
/*     */             
/* 162 */             TileEntityAFP afp = (TileEntityAFP)te;
/* 163 */             TileEntityAFP afp1 = (TileEntityAFP)te1;
/* 164 */             afp.setupType(ptype, l, yawDir, true, afp1);
/* 165 */             afp1.setupType(ptype, l, yawDir, false, afp);
/* 166 */             itemstack.a--;
/* 167 */             return true;
/*     */           } 
/*     */ 
/*     */           
/* 171 */           world.e(i, j, k, 0);
/* 172 */           world.e(i, jj, k, 0);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 177 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canPlaceAFPAt(xv world, int i, int j, int k, int l) {
/* 182 */     int j1 = world.a(i, j, k);
/* 183 */     amj block = amj.p[j1];
/* 184 */     amj block1 = amj.p[PortalGun.blockMulti.cm];
/* 185 */     if (block == amj.D || block == amj.E || block == amj.F || block == amj.G || block == amj.au || block == amj.aV || block == amj.bx)
/*     */     {
/* 187 */       block = null;
/*     */     }
/* 189 */     if (block != null && block.isBlockReplaceable(world, i, j, k))
/*     */     {
/* 191 */       block = null;
/*     */     }
/* 193 */     return (block == null && canPlaceAFPOnSide(world, i, j, k, l));
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canPlaceAFPOnSide(xv world, int i, int j, int k, int l) {
/* 198 */     if (world.g(i, j, k) != agb.i && world.g(i, j, k) != agb.h) {
/*     */       int ii;
/* 200 */       switch (l) {
/*     */         case 0:
/* 202 */           return world.s(i, j + 1, k);
/*     */         
/*     */         case 1:
/* 205 */           for (ii = 0; ii < world.e.size(); ii++) {
/*     */             
/* 207 */             lq entity = world.e.get(ii);
/* 208 */             if (entity instanceof portalgun.common.entity.EntityPedestal && entity.S()) {
/*     */ 
/*     */ 
/*     */               
/* 212 */               float f = (float)(i + 0.5D - entity.t);
/* 213 */               float f1 = (float)(j - entity.u);
/* 214 */               float f2 = (float)(k + 0.5D - entity.v);
/* 215 */               float f3 = ke.c(f * f + f1 * f1 + f2 * f2);
/* 216 */               if (f3 < 0.4F)
/*     */               {
/* 218 */                 return false; } 
/*     */             } 
/*     */           } 
/* 221 */           return world.s(i, j - 1, k);
/*     */         case 2:
/* 223 */           return world.s(i, j, k + 1);
/* 224 */         case 3: return world.s(i, j, k - 1);
/* 225 */         case 4: return world.s(i + 1, j, k);
/* 226 */         case 5: return world.s(i - 1, j, k);
/*     */       } 
/*     */     } 
/* 229 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemAFP.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */