/*     */ package portalgun.common.item;
/*     */ 
/*     */ import amj;
/*     */ import java.util.List;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityTurret;
/*     */ import qx;
/*     */ import th;
/*     */ import uk;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class ItemTurret extends uk {
/*     */   public ItemTurret(int i) {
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
/*     */   public int b(int i) {
/*  31 */     if (i == 2)
/*     */     {
/*  33 */       return 15;
/*     */     }
/*  35 */     return this.ci;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String c_(um itemstack) {
/*  41 */     if (itemstack.j() == 1)
/*     */     {
/*  43 */       return "item.PortalDifferentTurret";
/*     */     }
/*  45 */     if (itemstack.j() == 2)
/*     */     {
/*  47 */       return "item.PortalDefectiveTurret";
/*     */     }
/*  49 */     return "item.PortalTurret";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public th[] getCreativeTabs() {
/*  55 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/*  61 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.TURRETS) && this.cg != uk.bs.cg && this.cg != uk.bC.cg) {
/*     */       
/*  63 */       itemList.add(new um(this, 1, 0));
/*  64 */       itemList.add(new um(this, 1, 1));
/*  65 */       itemList.add(new um(this, 1, 2));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(um is, qx par2EntityPlayer, List<String> list, boolean par4) {
/*  72 */     if (is.j() == 1)
/*     */     {
/*  74 */       list.add("\"I'm different!\"");
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(um itemstack, qx entityplayer, xv world, int i, int j, int k, int l, float f, float f1, float f2) {
/*  81 */     int ii = i;
/*  82 */     int jj = j;
/*  83 */     int kk = k;
/*  84 */     int bId = world.a(i, j, k);
/*  85 */     switch (l) {
/*     */ 
/*     */       
/*     */       case 0:
/*  89 */         j--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 1:
/*  94 */         if (bId != amj.aV.cm && bId != amj.aa.cm)
/*     */         {
/*  96 */           j++;
/*     */         }
/*     */         break;
/*     */ 
/*     */       
/*     */       case 2:
/* 102 */         k--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 3:
/* 107 */         k++;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 4:
/* 112 */         i--;
/*     */         break;
/*     */ 
/*     */       
/*     */       case 5:
/* 117 */         i++;
/*     */         break;
/*     */     } 
/*     */     
/* 121 */     int bId2 = world.a(i, j, k);
/* 122 */     float yaw = entityplayer.z % 360.0F;
/* 123 */     float yaw45 = yaw % 45.0F;
/* 124 */     if (yaw > 0.0F) {
/*     */       
/* 126 */       yaw -= yaw45;
/* 127 */       if (yaw45 > 22.5F)
/*     */       {
/* 129 */         yaw += 45.0F;
/*     */       }
/*     */     }
/*     */     else {
/*     */       
/* 134 */       yaw -= yaw45;
/* 135 */       if (yaw45 < -22.5F)
/*     */       {
/* 137 */         yaw -= 45.0F;
/*     */       }
/*     */     } 
/* 140 */     if (!world.J)
/*     */     {
/* 142 */       if (itemstack.j() == 2) {
/*     */         
/* 144 */         world.d((lq)new EntityTurret(world, i + 0.5D, j, k + 0.5D, yaw, false, true));
/*     */       }
/* 146 */       else if ((PortalGun.getSettings("differentChance") >= 0 && world.u.nextInt(PortalGun.getSettings("differentChance") + 1) == 0) || itemstack.j() == 1) {
/*     */         
/* 148 */         yaw += 180.0F;
/* 149 */         yaw %= 360.0F;
/* 150 */         world.d((lq)new EntityTurret(world, i + 0.5D, j, k + 0.5D, yaw, true, false));
/*     */       }
/*     */       else {
/*     */         
/* 154 */         world.d((lq)new EntityTurret(world, i + 0.499D, j, k + 0.5D, yaw, false, false));
/*     */       } 
/*     */     }
/* 157 */     itemstack.a--;
/* 158 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemTurret.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */