/*     */ package portalgun.common.item;
/*     */ import anq;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import java.util.List;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import qx;
/*     */ import th;
/*     */ import uk;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class ItemPortalSpawner extends uk {
/*     */   public ItemPortalSpawner(int i) {
/*  16 */     super(i);
/*  17 */     this.ch = 64;
/*  18 */     e(0);
/*  19 */     a(true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getTextureFile() {
/*  25 */     return "/portalgun/items.png";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(um itemstack, qx entityplayer, xv world, int i, int j, int k, int l, float f, float f1, float f2) {
/*  31 */     int set = 2;
/*  32 */     int blockID = world.a(i, j, k);
/*     */     
/*  34 */     switch (l) {
/*     */ 
/*     */       
/*     */       case 0:
/*  38 */         j--;
/*  39 */         set = 0;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 1:
/*  44 */         if (blockID != amj.aV.cm && blockID != amj.aa.cm)
/*     */         {
/*  46 */           j++;
/*     */         }
/*  48 */         set = 1;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 2:
/*  53 */         k--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 3:
/*  58 */         k++;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 4:
/*  63 */         i--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 5:
/*  68 */         i++;
/*     */         break;
/*     */     } 
/*     */ 
/*     */     
/*  73 */     int blockID2 = world.a(i, j, k);
/*  74 */     int yawDir = 0;
/*     */     
/*  76 */     int ii = i;
/*  77 */     int jj = j;
/*  78 */     int kk = k;
/*     */     
/*  80 */     if (l <= 1) {
/*     */       
/*  82 */       yawDir = ke.c(((entityplayer.z + 180.0F) * 4.0F / 360.0F) - 0.5D) & 0x3;
/*  83 */       switch (yawDir) {
/*     */ 
/*     */         
/*     */         case 0:
/*  87 */           ii++;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 1:
/*  92 */           kk++;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 2:
/*  97 */           ii--;
/*     */           break;
/*     */ 
/*     */         
/*     */         case 3:
/* 102 */           kk--;
/*     */           break;
/*     */       } 
/*     */ 
/*     */ 
/*     */     
/*     */     } else {
/* 109 */       jj--;
/*     */     } 
/*     */     
/* 112 */     int canPlace = 0;
/*     */     
/* 114 */     if (canPlaceSpawner(world, i, j, k, l))
/*     */     {
/* 116 */       if (canPlaceSpawner(world, ii, jj, kk, l)) {
/*     */         
/* 118 */         canPlace = 1;
/*     */       }
/*     */       else {
/*     */         
/* 122 */         if (l <= 1) {
/*     */           
/* 124 */           switch (yawDir) {
/*     */ 
/*     */             
/*     */             case 0:
/* 128 */               ii -= 2;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 1:
/* 133 */               kk -= 2;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 2:
/* 138 */               ii += 2;
/*     */               break;
/*     */ 
/*     */             
/*     */             case 3:
/* 143 */               kk += 2;
/*     */               break;
/*     */           } 
/*     */ 
/*     */ 
/*     */         
/*     */         } else {
/* 150 */           jj += 2;
/*     */         } 
/* 152 */         if (canPlaceSpawner(world, ii, jj, kk, l))
/*     */         {
/* 154 */           canPlace = 2;
/*     */         }
/*     */       } 
/*     */     }
/* 158 */     if (canPlace > 0) {
/*     */       
/* 160 */       anq te = null;
/* 161 */       anq te1 = null;
/*     */       
/* 163 */       boolean wasPortal = false;
/* 164 */       boolean wasPortal1 = false;
/*     */       
/* 166 */       if (world.a(i, j, k) == PortalGun.blockPortal.cm) {
/*     */         
/* 168 */         te = world.q(i, j, k);
/* 169 */         if (te == null || !(te instanceof TileEntityPortalMod))
/*     */         {
/* 171 */           te = null;
/*     */         }
/*     */         else
/*     */         {
/* 175 */           wasPortal = true;
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 180 */         world.e(i, j, k, PortalGun.blockPortal.cm);
/* 181 */         te = world.q(i, j, k);
/*     */       } 
/*     */       
/* 184 */       if (world.a(ii, jj, kk) == PortalGun.blockPortal.cm) {
/*     */         
/* 186 */         te1 = world.q(ii, jj, kk);
/* 187 */         if (te1 == null || !(te instanceof TileEntityPortalMod))
/*     */         {
/* 189 */           te1 = null;
/*     */         }
/*     */         else
/*     */         {
/* 193 */           wasPortal1 = true;
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 198 */         world.e(ii, jj, kk, PortalGun.blockPortal.cm);
/* 199 */         te1 = world.q(ii, jj, kk);
/*     */       } 
/*     */       
/* 202 */       if (te != null && te1 != null)
/*     */       {
/* 204 */         if (te instanceof TileEntityPortalMod && te1 instanceof TileEntityPortalMod) {
/*     */ 
/*     */           
/* 207 */           TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 208 */           TileEntityPortalMod tep1 = (TileEntityPortalMod)te1;
/*     */           
/* 210 */           bq tag = itemstack.p();
/* 211 */           if (tag == null) {
/*     */             
/* 213 */             tag = new bq();
/* 214 */             tag.a("closeWhenNoRedstone", false);
/* 215 */             tag.a("owner", "def");
/* 216 */             tag.a("colour", 1);
/* 217 */             tag.p("tag");
/* 218 */             itemstack.d(tag);
/*     */           } 
/*     */           
/* 221 */           tep.setupSpawner(set, l, yawDir, (l <= 1) ? (!(canPlace == 1)) : ((canPlace == 1)), tep1, tag.n("closeWhenNoRedstone"), tag.i("owner"), tag.e("colour"));
/* 222 */           tep1.setupSpawner(set, l, yawDir, (l <= 1) ? ((canPlace == 1)) : (!(canPlace == 1)), tep, tag.n("closeWhenNoRedstone"), tag.i("owner"), tag.e("colour"));
/*     */           
/* 224 */           if (!world.J) {
/*     */             
/* 226 */             if (wasPortal)
/*     */             {
/* 228 */               PacketDispatcher.sendPacketToAllInDimension(tep.l(), tep.k.v.h);
/*     */             }
/* 230 */             if (wasPortal1)
/*     */             {
/* 232 */               PacketDispatcher.sendPacketToAllInDimension(tep1.l(), tep1.k.v.h);
/*     */             }
/*     */           } 
/*     */           
/* 236 */           PortalGun.proxy.handleGUI(entityplayer, (anq)tep, 0);
/* 237 */           itemstack.a--;
/*     */           
/* 239 */           return true;
/*     */         } 
/*     */       }
/*     */     } 
/* 243 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean canPlaceSpawner(xv world, int i, int j, int k, int l) {
/* 248 */     int blockID = world.a(i, j, k);
/* 249 */     if (blockID == PortalGun.blockPortal.cm) {
/*     */       
/* 251 */       anq te = world.q(i, j, k);
/* 252 */       if (te instanceof TileEntityPortalMod) {
/*     */         
/* 254 */         TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 255 */         if (tep.isSpawner)
/*     */         {
/* 257 */           return false;
/*     */         }
/*     */       } 
/*     */     } 
/* 261 */     return (world.a(PortalGun.blockPortal.cm, i, j, k, true, l, (lq)null) || blockID == PortalGun.blockPortal.cm);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public th[] getCreativeTabs() {
/* 267 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/* 273 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.PORTAL) && this.cg != uk.bs.cg && this.cg != uk.bC.cg) {
/*     */       
/* 275 */       um is = new um(this, 1, 0);
/* 276 */       bq tag = is.p();
/* 277 */       if (tag == null) {
/*     */         
/* 279 */         tag = new bq();
/* 280 */         tag.a("closeWhenNoRedstone", false);
/* 281 */         tag.a("owner", "def");
/* 282 */         tag.a("colour", 1);
/* 283 */         tag.p("tag");
/* 284 */         is.d(tag);
/*     */       } 
/*     */       
/* 287 */       itemList.add(is);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(um is, qx player, List<String> list, boolean par4) {
/* 294 */     bq tag = is.p();
/* 295 */     if (tag == null) {
/*     */       
/* 297 */       tag = new bq();
/* 298 */       tag.a("closeWhenNoRedstone", false);
/* 299 */       tag.a("owner", "def");
/* 300 */       tag.a("colour", 1);
/* 301 */       tag.p("tag");
/*     */     } 
/* 303 */     list.add("Close w/o redstone: " + (tag.n("closeWhenNoRedstone") ? "Yes" : "No"));
/* 304 */     StringBuilder sb = new StringBuilder();
/* 305 */     sb.append("Type: ");
/*     */     
/* 307 */     String s = tag.i("owner");
/* 308 */     if (s.equalsIgnoreCase(""))
/*     */     {
/* 310 */       s = "def";
/*     */     }
/*     */     
/* 313 */     if (s.equalsIgnoreCase("def")) {
/*     */       
/* 315 */       sb.append("Default Portal Gun");
/*     */     }
/* 317 */     else if (s.equalsIgnoreCase("coopA")) {
/*     */       
/* 319 */       sb.append("Atlas' Portal Gun");
/*     */     }
/* 321 */     else if (s.equalsIgnoreCase("coopB")) {
/*     */       
/* 323 */       sb.append("P-Body's Portal Gun");
/*     */     }
/*     */     else {
/*     */       
/* 327 */       sb.append(s.substring(0, s.length() - 2)).append("'s ");
/* 328 */       s = s.substring(s.length() - 2, s.length());
/* 329 */       if (s.equalsIgnoreCase("_A")) {
/*     */         
/* 331 */         sb.append("Bacon Gun");
/*     */       }
/*     */       else {
/*     */         
/* 335 */         sb.append("Potato Gun");
/*     */       } 
/*     */     } 
/* 338 */     list.add(sb.toString());
/*     */     
/* 340 */     list.add("Type: " + tag.e("colour"));
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemPortalSpawner.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */