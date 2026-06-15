/*      */ package portalgun.common.tileentity;
/*      */ 
/*      */ import amj;
/*      */ import anq;
/*      */ import anw;
/*      */ import anz;
/*      */ import aob;
/*      */ import bn;
/*      */ import bq;
/*      */ import ce;
/*      */ import cpw.mods.fml.common.ObfuscationReflectionHelper;
/*      */ import cpw.mods.fml.common.Side;
/*      */ import cpw.mods.fml.common.asm.SideOnly;
/*      */ import cpw.mods.fml.common.network.PacketDispatcher;
/*      */ import da;
/*      */ import eg;
/*      */ import ev;
/*      */ import fh;
/*      */ import iq;
/*      */ import java.io.ByteArrayOutputStream;
/*      */ import java.io.DataOutputStream;
/*      */ import java.io.IOException;
/*      */ import java.util.ArrayList;
/*      */ import java.util.List;
/*      */ import ke;
/*      */ import lh;
/*      */ import lq;
/*      */ import md;
/*      */ import net.minecraft.client.Minecraft;
/*      */ import net.minecraftforge.common.MinecraftForge;
/*      */ import net.minecraftforge.event.Event;
/*      */ import portalgun.api.SendEntityToTheMoonEvent;
/*      */ import portalgun.common.PortalGun;
/*      */ import portalgun.common.core.EntityHelper;
/*      */ import portalgun.common.entity.EntityBlock;
/*      */ import portalgun.common.entity.EntityHEP;
/*      */ import portalgun.common.entity.EntityTurret;
/*      */ import pw;
/*      */ import px;
/*      */ import qx;
/*      */ import qz;
/*      */ import s;
/*      */ import um;
/*      */ import zp;
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ public class TileEntityPortalMod
/*      */   extends anq
/*      */ {
/*   68 */   public int set = 1;
/*   69 */   public int type = 0;
/*   70 */   public int colour = 1;
/*   71 */   public int sideOn = 1;
/*      */   
/*   73 */   public int cHex = 16777215;
/*      */   
/*   75 */   public int spSet = 1;
/*   76 */   public int spType = 0;
/*   77 */   public int spColour = 1;
/*   78 */   public int spSideOn = 1;
/*      */   
/*      */   public boolean isPortal = false;
/*      */   
/*      */   public boolean isSpawner = false;
/*      */   
/*      */   public boolean top = false;
/*      */   
/*      */   public boolean spTop = false;
/*      */   
/*      */   public boolean isPowered = false;
/*      */   
/*      */   public boolean isSpacePortal = false;
/*      */   
/*      */   public boolean isLinkSpacePortal = false;
/*      */   public boolean spawnerPowered = false;
/*      */   public boolean firstUpdate = true;
/*   95 */   public String owner = "def";
/*   96 */   public String spOwner = "def";
/*      */   
/*   98 */   public TileEntityPortalMod tepPair = null;
/*   99 */   public TileEntityPortalMod tepLink = null;
/*  100 */   public TileEntityPortalMod spPair = null;
/*      */   
/*  102 */   private bq nbt = null;
/*      */   
/*      */   private boolean readNBT = true;
/*  105 */   public List portalledEntities = new ArrayList();
/*  106 */   public List suckedEntities = new ArrayList();
/*      */   
/*  108 */   public List playerRequestsSent = new ArrayList();
/*      */ 
/*      */ 
/*      */   
/*      */   public void setRotation(lq entity, float f, float f1) {
/*  113 */     if (entity == null) {
/*      */       return;
/*      */     }
/*      */     
/*  117 */     if (entity instanceof EntityTurret) {
/*      */       
/*  119 */       EntityTurret turret = (EntityTurret)entity;
/*  120 */       float f2 = turret.aw - entity.z;
/*  121 */       turret.updateRenderYaw(f);
/*  122 */       turret.ax = f;
/*  123 */       entity.z = turret.aw - f2;
/*  124 */       entity.B = turret.aw - f2;
/*      */     } 
/*  126 */     if (entity.n != null) {
/*      */       
/*  128 */       float mountYawDiff = entity.n.z - entity.z;
/*  129 */       entity.n.B = (f + mountYawDiff) % 360.0F;
/*  130 */       entity.n.z = (f + mountYawDiff) % 360.0F;
/*      */     } 
/*  132 */     entity.B = f % 360.0F;
/*  133 */     entity.C = f1 % 360.0F;
/*  134 */     entity.z = f % 360.0F;
/*  135 */     entity.A = f1 % 360.0F;
/*      */   }
/*      */ 
/*      */   
/*      */   public void setPosition(lq entity, double d, double d1, double d2) {
/*  140 */     if (entity == null) {
/*      */       return;
/*      */     }
/*      */     
/*  144 */     if (entity.n != null) {
/*      */       
/*  146 */       entity.n.T = entity.n.q = entity.n.t = entity.n.t - entity.t + d;
/*  147 */       entity.n.U = entity.n.r = entity.n.u = entity.n.u - entity.u + d1;
/*  148 */       entity.n.V = entity.n.s = entity.n.v = entity.n.v - entity.v + d2;
/*  149 */       entity.n.b(entity.n.t, entity.n.u, entity.n.v);
/*      */     } 
/*  151 */     entity.T = entity.q = entity.t = d;
/*  152 */     entity.U = entity.r = entity.u = d1;
/*  153 */     entity.V = entity.s = entity.v = d2;
/*  154 */     entity.b(d, d1, d2);
/*      */   }
/*      */ 
/*      */   
/*      */   public void removePortal() {
/*  159 */     if (this.isPortal)
/*      */     {
/*  161 */       if (getBase() == null) {
/*      */         
/*  163 */         this.isPortal = false;
/*  164 */         if (!this.isSpawner)
/*      */         {
/*  166 */           this.k.e(this.l, this.m, this.n, 0);
/*      */         }
/*      */         else
/*      */         {
/*  170 */           this.k.i(this.l, this.m, this.n);
/*      */         }
/*      */       
/*      */       } else {
/*      */         
/*  175 */         (getBase()).isPortal = false;
/*      */         
/*  177 */         if ((getBase()).tepPair != null) {
/*      */           
/*  179 */           (getBase()).tepPair.isPortal = false;
/*  180 */           if (this.k.a((getBase()).tepPair.l, (getBase()).tepPair.m, (getBase()).tepPair.n) == PortalGun.blockPortal.cm && this.k.q((getBase()).tepPair.l, (getBase()).tepPair.m, (getBase()).tepPair.n) == (getBase()).tepPair)
/*      */           {
/*  182 */             if (!(getBase()).tepPair.isSpawner) {
/*      */               
/*  184 */               this.k.e((getBase()).tepPair.l, (getBase()).tepPair.m, (getBase()).tepPair.n, 0);
/*      */             }
/*      */             else {
/*      */               
/*  188 */               this.k.i((getBase()).tepPair.l, (getBase()).tepPair.m, (getBase()).tepPair.n);
/*      */             } 
/*      */           }
/*  191 */           for (int j = (getBase()).tepPair.suckedEntities.size() - 1; j >= 0; j--) {
/*      */             
/*  193 */             if ((getBase()).tepPair.suckedEntities.get(j) instanceof EntityBlock) {
/*      */               
/*  195 */               EntityBlock block = (getBase()).tepPair.suckedEntities.get(j);
/*  196 */               block.dummy = false;
/*      */             } 
/*  198 */             (getBase()).tepPair.suckedEntities.remove(j);
/*      */           } 
/*      */         } 
/*      */         
/*  202 */         if (!this.isSpacePortal && this.k.a((getBase()).l, (getBase()).m, (getBase()).n) == PortalGun.blockPortal.cm && this.k.q((getBase()).l, (getBase()).m, (getBase()).n) == getBase())
/*      */         {
/*  204 */           if (!(getBase()).isSpawner) {
/*      */             
/*  206 */             this.k.e((getBase()).l, (getBase()).m, (getBase()).n, 0);
/*      */           }
/*      */           else {
/*      */             
/*  210 */             this.k.i((getBase()).l, (getBase()).m, (getBase()).n);
/*      */           } 
/*      */         }
/*      */         
/*  214 */         for (int i = (getBase()).suckedEntities.size() - 1; i >= 0; i--) {
/*      */           
/*  216 */           if ((getBase()).suckedEntities.get(i) instanceof EntityBlock) {
/*      */             
/*  218 */             EntityBlock block = (getBase()).suckedEntities.get(i);
/*  219 */             block.dummy = false;
/*      */           } 
/*  221 */           (getBase()).suckedEntities.remove(i);
/*      */         } 
/*      */         
/*  224 */         this.k.a(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D, "pg.portal_fizzle_", 0.15F, 1.0F);
/*      */         
/*  226 */         PortalGun.removePortalFromList(getBase());
/*      */       } 
/*      */     }
/*      */   }
/*      */ 
/*      */   
/*      */   public void removeSpawner() {
/*  233 */     if (this.isSpawner)
/*      */     {
/*  235 */       if (getSpBase() == null) {
/*      */         
/*  237 */         this.isPortal = false;
/*  238 */         if (!this.isSpawner)
/*      */         {
/*  240 */           this.k.e(this.l, this.m, this.n, 0);
/*      */         }
/*      */         else
/*      */         {
/*  244 */           this.k.i(this.l, this.m, this.n);
/*      */         }
/*      */       
/*      */       } else {
/*      */         
/*  249 */         (getSpBase()).isSpawner = false;
/*      */         
/*  251 */         if ((getSpBase()).spPair != null) {
/*      */           
/*  253 */           (getSpBase()).spPair.isSpawner = false;
/*  254 */           if (this.k.a((getSpBase()).spPair.l, (getSpBase()).spPair.m, (getSpBase()).spPair.n) == PortalGun.blockPortal.cm && this.k.q((getSpBase()).spPair.l, (getSpBase()).spPair.m, (getSpBase()).spPair.n) == (getSpBase()).spPair)
/*      */           {
/*  256 */             if (!(getSpBase()).spPair.isPortal) {
/*      */               
/*  258 */               this.k.e((getSpBase()).spPair.l, (getSpBase()).spPair.m, (getSpBase()).spPair.n, 0);
/*      */             }
/*      */             else {
/*      */               
/*  262 */               this.k.i((getSpBase()).spPair.l, (getSpBase()).spPair.m, (getSpBase()).spPair.n);
/*      */             } 
/*      */           }
/*      */           
/*  266 */           if (!this.k.J) {
/*      */             
/*  268 */             float f = 0.5F;
/*  269 */             double d = (this.k.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/*  270 */             double d1 = (this.k.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/*  271 */             double d2 = (this.k.u.nextFloat() * f) + (1.0F - f) * 0.5D;
/*  272 */             um is = new um(PortalGun.itemPortalSpawner, 1);
/*  273 */             bq tag = is.p();
/*  274 */             if (tag == null) {
/*      */               
/*  276 */               tag = new bq();
/*  277 */               is.d(tag);
/*      */             } 
/*  279 */             tag.a("closeWhenNoRedstone", this.spawnerPowered);
/*  280 */             tag.a("owner", this.spOwner);
/*  281 */             tag.a("colour", this.spColour);
/*  282 */             tag.p("tag");
/*      */             
/*  284 */             px entityitem = new px(this.k, (getSpBase()).spPair.l + d, (getSpBase()).spPair.m + d1, (getSpBase()).spPair.n + d2, is);
/*  285 */             entityitem.c = 10;
/*  286 */             this.k.d((lq)entityitem);
/*      */           } 
/*      */         } 
/*      */         
/*  290 */         if (this.k.a((getSpBase()).l, (getSpBase()).m, (getSpBase()).n) == PortalGun.blockPortal.cm && this.k.q((getSpBase()).l, (getSpBase()).m, (getSpBase()).n) == getSpBase())
/*      */         {
/*  292 */           if (!(getSpBase()).isPortal) {
/*      */             
/*  294 */             this.k.e((getSpBase()).l, (getSpBase()).m, (getSpBase()).n, 0);
/*      */           }
/*      */           else {
/*      */             
/*  298 */             this.k.i((getSpBase()).l, (getSpBase()).m, (getSpBase()).n);
/*      */           } 
/*      */         }
/*      */       } 
/*      */     }
/*      */   }
/*      */ 
/*      */   
/*      */   public void setupPortal(int pset, int side, int yawDir, int clr, boolean isTop, TileEntityPortalMod tep, boolean bySpawner, String Owner) {
/*  307 */     this.set = pset;
/*  308 */     this.colour = clr;
/*  309 */     this.top = isTop;
/*  310 */     this.sideOn = side;
/*  311 */     this.owner = Owner;
/*  312 */     this.cHex = getCHex(this.owner, this.colour);
/*  313 */     this.tepPair = tep;
/*  314 */     if (bySpawner) {
/*      */       
/*  316 */       this.type = yawDir;
/*      */ 
/*      */     
/*      */     }
/*  320 */     else if (side <= 1) {
/*      */       
/*  322 */       if (yawDir == 0)
/*      */       {
/*  324 */         this.type = 4;
/*      */       }
/*  326 */       else if (yawDir == 1)
/*      */       {
/*  328 */         this.type = 3;
/*      */       }
/*  330 */       else if (yawDir == 2)
/*      */       {
/*  332 */         this.type = 2;
/*      */       }
/*  334 */       else if (yawDir == 3)
/*      */       {
/*  336 */         this.type = 1;
/*      */       
/*      */       }
/*      */     
/*      */     }
/*  341 */     else if (side == 2) {
/*      */       
/*  343 */       this.type = 3;
/*      */     }
/*  345 */     else if (side == 3) {
/*      */       
/*  347 */       this.type = 1;
/*      */     }
/*  349 */     else if (side == 4) {
/*      */       
/*  351 */       this.type = 2;
/*      */     }
/*  353 */     else if (side == 5) {
/*      */       
/*  355 */       this.type = 4;
/*      */     } 
/*      */ 
/*      */     
/*  359 */     if (!this.top && !this.isSpacePortal)
/*      */     {
/*  361 */       PortalGun.addPortalToList(this);
/*      */     }
/*      */     
/*  364 */     this.readNBT = false;
/*  365 */     this.isPortal = true;
/*      */ 
/*      */     
/*  368 */     if (!this.isSpacePortal)
/*      */     {
/*  370 */       this.k.i(this.l, this.m, this.n);
/*      */     }
/*      */   }
/*      */ 
/*      */   
/*      */   public void setupSpawner(int pset, int side, int yawDir, boolean isTop, TileEntityPortalMod tep, boolean rsPw, String Owner, int colourType) {
/*  376 */     this.spSet = pset;
/*  377 */     this.spTop = isTop;
/*  378 */     this.spSideOn = side;
/*      */     
/*  380 */     this.spawnerPowered = rsPw;
/*  381 */     this.spOwner = Owner;
/*  382 */     this.spColour = colourType;
/*      */     
/*  384 */     if (side <= 1) {
/*      */       
/*  386 */       if (yawDir == 0)
/*      */       {
/*  388 */         this.spType = 2;
/*      */       }
/*  390 */       else if (yawDir == 1)
/*      */       {
/*  392 */         this.spType = 3;
/*      */       }
/*  394 */       else if (yawDir == 2)
/*      */       {
/*  396 */         this.spType = 4;
/*      */       }
/*  398 */       else if (yawDir == 3)
/*      */       {
/*  400 */         this.spType = 1;
/*      */       
/*      */       }
/*      */     
/*      */     }
/*  405 */     else if (side == 2) {
/*      */       
/*  407 */       this.spType = 3;
/*      */     }
/*  409 */     else if (side == 3) {
/*      */       
/*  411 */       this.spType = 1;
/*      */     }
/*  413 */     else if (side == 4) {
/*      */       
/*  415 */       this.spType = 2;
/*      */     }
/*  417 */     else if (side == 5) {
/*      */       
/*  419 */       this.spType = 4;
/*      */     } 
/*      */     
/*  422 */     this.spPair = tep;
/*  423 */     this.readNBT = false;
/*  424 */     this.isSpawner = true;
/*      */     
/*  426 */     this.k.i(this.l, this.m, this.n);
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void g() {
/*  432 */     if (!this.isPortal && !this.isSpawner && !this.k.J) {
/*      */       
/*  434 */       this.k.e(this.l, this.m, this.n, 0);
/*      */       return;
/*      */     } 
/*  437 */     if (this.firstUpdate)
/*      */     {
/*  439 */       this.firstUpdate = false;
/*      */     }
/*  441 */     if (this.readNBT) {
/*      */       
/*  443 */       this.readNBT = false;
/*  444 */       if (this.nbt != null) {
/*      */         
/*  446 */         if (this.isPortal && !this.top) {
/*      */           
/*  448 */           anq te = this.k.q(this.nbt.e("tepPairX"), this.nbt.e("tepPairY"), this.nbt.e("tepPairZ"));
/*  449 */           if (te != null && te instanceof TileEntityPortalMod) {
/*      */             
/*  451 */             this.tepPair = (TileEntityPortalMod)te;
/*  452 */             this.tepPair.tepPair = this;
/*      */           }
/*      */           else {
/*      */             
/*  456 */             removePortal();
/*      */           } 
/*      */           
/*  459 */           if (this.nbt.e("tepLinkY") != -1) {
/*      */             
/*  461 */             anq te1 = this.k.q(this.nbt.e("tepLinkX"), this.nbt.e("tepLinkY"), this.nbt.e("tepLinkZ"));
/*  462 */             if (te1 != null && te1 instanceof TileEntityPortalMod) {
/*      */               
/*  464 */               TileEntityPortalMod tep = (TileEntityPortalMod)te1;
/*  465 */               if (tep.owner.equalsIgnoreCase(this.owner) && tep.isPortal)
/*      */               {
/*  467 */                 this.tepLink = tep;
/*  468 */                 this.tepLink.tepLink = this;
/*      */               }
/*      */               else
/*      */               {
/*  472 */                 findLink();
/*      */               }
/*      */             
/*      */             } 
/*  476 */           } else if (!this.isLinkSpacePortal) {
/*      */             
/*  478 */             this.tepLink = null;
/*      */           } 
/*      */         } 
/*  481 */         if (this.isSpawner) {
/*      */           
/*  483 */           anq te2 = this.k.q(this.nbt.e("spPairX"), this.nbt.e("spPairY"), this.nbt.e("spPairZ"));
/*  484 */           if (te2 != null && te2 instanceof TileEntityPortalMod) {
/*      */             
/*  486 */             this.spPair = (TileEntityPortalMod)te2;
/*  487 */             this.spPair.spPair = this;
/*      */           } 
/*      */         } 
/*      */       } 
/*      */       
/*  492 */       this.playerRequestsSent.clear();
/*  493 */       if (this.isPortal && !this.top)
/*      */       {
/*  495 */         PortalGun.addPortalToList(this);
/*      */       }
/*      */       
/*  498 */       if (!this.k.J && this.isLinkSpacePortal && !this.top)
/*      */       {
/*  500 */         EntityHelper.spawnMoonPortal(this.k, (this.colour == 1) ? 2 : 1, true, this.owner);
/*      */       }
/*      */     } 
/*      */     
/*  504 */     if (this.isPortal) {
/*      */       
/*  506 */       List list = this.k.b(null, anw.a().a(getBB(0, true), getBB(1, true), getBB(2, true), getBB(0, false), getBB(1, false), getBB(2, false))); int i;
/*  507 */       for (i = this.playerRequestsSent.size() - 1; i >= 0; i--) {
/*      */         
/*  509 */         boolean keep = false;
/*  510 */         for (Object obj : list) {
/*      */           
/*  512 */           if (this.playerRequestsSent.get(i) == obj && isSuitable((lq)obj))
/*      */           {
/*  514 */             keep = true;
/*      */           }
/*      */         } 
/*  517 */         if (!keep)
/*      */         {
/*  519 */           this.playerRequestsSent.remove(i);
/*      */         }
/*      */       } 
/*  522 */       for (i = list.size() - 1; i >= 0; i--) {
/*      */         
/*  524 */         if (((lq)list.get(i)).o != null) {
/*      */           
/*  526 */           list.remove(i);
/*      */         }
/*  528 */         else if (!this.k.J) {
/*      */           
/*  530 */           if (list.get(i) instanceof qx && !this.isLinkSpacePortal)
/*      */           {
/*  532 */             list.remove(i);
/*      */           }
/*      */         } 
/*      */       } 
/*  536 */       if (this.isLinkSpacePortal) {
/*      */         
/*  538 */         int range = PortalGun.getSettings("moonPortalRange");
/*      */         
/*  540 */         for (int xx = 0; xx < 15; xx++) {
/*      */           
/*  542 */           int m = this.k.u.nextInt(range + 1);
/*  543 */           int j = this.k.u.nextInt(range + 1);
/*  544 */           int k = this.k.u.nextInt(range + 1);
/*  545 */           m = ((this.k.u.nextInt(2) == 0 && ((this.set == 2 && this.type != 2) || this.set <= 1)) || (this.set == 2 && this.type == 4)) ? m : -m;
/*  546 */           j = ((this.k.u.nextInt(2) == 0 && this.set != 0) || this.set == 1) ? j : -j;
/*  547 */           k = ((this.k.u.nextInt(2) == 0 && ((this.set == 2 && this.type != 3) || this.set <= 1)) || (this.set == 2 && this.type == 1)) ? k : -k;
/*  548 */           m = this.l + m;
/*  549 */           j = this.m + j;
/*  550 */           k = this.n + k;
/*      */           
/*  552 */           if ((m != this.l || j != this.m || k != this.n) && this.tepPair != null && (m != this.tepPair.l || j != this.tepPair.m || k != this.tepPair.n))
/*      */           {
/*  554 */             if (ke.a(a(m + 0.5D, j + 0.5D, k + 0.5D)) <= range - 0.5D) {
/*      */               
/*  556 */               int bId = this.k.a(m, j, k);
/*      */               
/*  558 */               if (bId != 0 && bId != amj.C.cm) {
/*      */                 
/*  560 */                 if (!this.k.J && PortalGun.getSettings("moonPortalGrabsBlocks") == 1) {
/*      */                   
/*  562 */                   aob vec3d = this.k.S().a(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D);
/*  563 */                   aob vec3d1 = this.k.S().a(m + 0.5D, j + 0.5D, k + 0.5D);
/*  564 */                   anz movingobjectposition = this.k.a(vec3d, vec3d1, false, true);
/*  565 */                   vec3d = this.k.S().a(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D);
/*  566 */                   vec3d1 = this.k.S().a(m + 0.5D, j + 0.5D, k + 0.5D);
/*  567 */                   if (movingobjectposition != null)
/*      */                   {
/*  569 */                     vec3d1 = this.k.S().a(movingobjectposition.f.c, movingobjectposition.f.d, movingobjectposition.f.e);
/*      */                   }
/*  571 */                   if (movingobjectposition != null)
/*      */                   {
/*  573 */                     if (movingobjectposition.g == null) {
/*      */                       
/*  575 */                       int xTile = movingobjectposition.b;
/*  576 */                       int yTile = movingobjectposition.c;
/*  577 */                       int zTile = movingobjectposition.d;
/*  578 */                       int inTile = this.k.a(xTile, yTile, zTile);
/*      */                       
/*  580 */                       if (inTile != 0 && inTile != amj.C.cm) {
/*      */                         
/*  582 */                         boolean grabable = EntityHelper.canGrab(inTile, this.k.h(xTile, yTile, zTile));
/*  583 */                         if (grabable) {
/*      */                           
/*  585 */                           EntityBlock entBlock = new EntityBlock(this.k, xTile, yTile, zTile, true);
/*  586 */                           this.k.d((lq)entBlock);
/*  587 */                           this.suckedEntities.add(entBlock);
/*      */                         } 
/*      */                       } 
/*      */                       
/*      */                       break;
/*      */                     } 
/*      */                   }
/*      */                 } 
/*  595 */               } else if (this.k.J && this.k.u.nextInt(30) == 0) {
/*      */                 
/*  597 */                 float f = 0.1F;
/*  598 */                 if (this.k.u.nextInt(8) == 0) {
/*      */                   
/*  600 */                   this.k.a("largesmoke", m + this.k.u.nextDouble(), j + this.k.u.nextDouble(), k + this.k.u.nextDouble(), ((this.l - m) * f), ((this.m - j) * f), ((this.n - k) * f));
/*      */                 }
/*      */                 else {
/*      */                   
/*  604 */                   this.k.a("smoke", m + this.k.u.nextDouble(), j + this.k.u.nextDouble(), k + this.k.u.nextDouble(), ((this.l - m) * f), ((this.m - j) * f), ((this.n - k) * f));
/*      */                 } 
/*      */               } 
/*      */             } 
/*      */           }
/*      */         } 
/*  610 */         if (!this.k.J && this.k.G() % 5L == 0L)
/*      */         {
/*  612 */           for (int j = 0; j < this.k.e.size(); j++) {
/*      */             
/*  614 */             lq ent = this.k.e.get(j);
/*  615 */             if (!(ent instanceof portalgun.common.entity.EntityPortalBall) && (!(ent instanceof qx) || PortalGun.getSettings("moonPortalGrabsPlayers") != 0) && (!(ent instanceof qx) || !((qx)ent).cc.d || PortalGun.getSettings("moonPortalGrabsPlayers") > 1))
/*      */             {
/*      */ 
/*      */               
/*  619 */               if (ent.f(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D) <= range - 0.5D)
/*      */               {
/*  621 */                 if ((this.set == 0 && ent.u <= this.m + 1.01D) || (this.set == 1 && ent.u >= this.m - 0.01D) || (this.set == 2 && ((this.type == 1 && ent.v >= this.n - 0.01D) || (this.type == 3 && ent.v <= this.n + 1.01D) || (this.type == 2 && ent.t <= this.l + 1.01D) || (this.type == 4 && ent.t >= this.l - 0.01D))))
/*      */                 {
/*  623 */                   if (canEntityBeSeen(ent))
/*      */                   {
/*  625 */                     if (!this.suckedEntities.contains(ent) && this.tepPair != null && this.tepPair.isLinkSpacePortal && !this.tepPair.suckedEntities.contains(ent)) {
/*      */                       
/*  627 */                       if (ent instanceof md && !(ent instanceof qx))
/*      */                       {
/*  629 */                         if (this.k.u.nextInt(25) == 0) {
/*      */                           
/*  631 */                           md living = (md)ent;
/*  632 */                           living.aT = 1000;
/*      */                         } 
/*      */                       }
/*  635 */                       this.suckedEntities.add(ent);
/*      */                     }  } 
/*      */                 }
/*      */               }
/*      */             }
/*      */           } 
/*      */         }
/*      */       } 
/*  643 */       for (Object obj : list)
/*      */       {
/*  645 */         portalEntity((lq)obj);
/*      */       }
/*      */     } 
/*  648 */     if (!this.suckedEntities.isEmpty()) {
/*      */       
/*  650 */       int range = PortalGun.getSettings("moonPortalRange");
/*  651 */       for (int i = this.suckedEntities.size() - 1; i >= 0; i--) {
/*      */         
/*  653 */         lq ent = this.suckedEntities.get(i);
/*  654 */         if (ent == null || ent.L || (this.tepPair != null && this.tepPair.suckedEntities.contains(ent)) || ent.f(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D) > range - 0.5D) {
/*      */           
/*  656 */           if (ent instanceof EntityBlock) {
/*      */             
/*  658 */             EntityBlock block = (EntityBlock)ent;
/*  659 */             block.dummy = false;
/*      */           } 
/*  661 */           this.suckedEntities.remove(i);
/*      */ 
/*      */         
/*      */         }
/*  665 */         else if (this.isPortal && this.isLinkSpacePortal) {
/*      */           
/*  667 */           double d = (ent.f(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D) == 0.0D) ? 0.01D : ent.f(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D);
/*  668 */           d *= d;
/*  669 */           d = (range - 0.5D) * (range - 0.5D) / d;
/*  670 */           d *= 0.01D;
/*  671 */           ent.g((this.l + 0.5D - ent.t - ent.w) * d, (this.m + 0.5D - (ent.D.e + ent.D.b) / 2.0D - ent.x) * d, (this.n + 0.5D - ent.v - ent.y) * d);
/*  672 */           if (!this.k.J && ent instanceof iq)
/*      */           {
/*  674 */             iq player = (iq)ent;
/*  675 */             player.a.b((eg)new ev(player.k, player.w, player.x, player.y));
/*      */           }
/*      */         
/*      */         } else {
/*      */           
/*  680 */           if (ent instanceof EntityBlock) {
/*      */             
/*  682 */             EntityBlock block = (EntityBlock)ent;
/*  683 */             block.dummy = false;
/*      */           } 
/*  685 */           this.suckedEntities.remove(ent);
/*      */         } 
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/*  691 */     if (this.isSpawner && this.spPair != null)
/*      */     {
/*  693 */       if (!this.isPowered) {
/*      */         
/*  695 */         if (isPowered() || this.spPair.isPowered())
/*      */         {
/*  697 */           if (!this.k.J)
/*      */           {
/*  699 */             this.isPowered = true;
/*  700 */             this.spPair.isPowered = true;
/*      */             
/*  702 */             if (this.isPortal && (this.top != this.spTop || this.colour != this.spColour || !this.owner.equalsIgnoreCase(this.spOwner)))
/*      */             {
/*  704 */               removePortal();
/*      */             }
/*  706 */             if (this.spPair.isPortal && (this.spPair.top != this.spPair.spTop || this.spPair.colour != this.spPair.spColour || !this.spPair.owner.equalsIgnoreCase(this.spPair.spOwner)))
/*      */             {
/*  708 */               this.spPair.removePortal();
/*      */             }
/*  710 */             if (!this.isPortal)
/*      */             {
/*  712 */               setupPortal(this.spSet, this.spSideOn, this.spType, this.spColour, this.spTop, this.spPair, true, this.spOwner);
/*  713 */               this.spPair.setupPortal(this.spPair.spSet, this.spPair.spSideOn, this.spPair.spType, this.spPair.spColour, this.spPair.spTop, this.spPair.spPair, true, this.spOwner);
/*  714 */               findLink();
/*      */               
/*  716 */               if (this.colour == 1) {
/*      */                 
/*  718 */                 this.k.a(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D, "pg.portal_open_blue_", 0.3F, 1.0F);
/*      */               }
/*  720 */               else if (this.colour == 2) {
/*      */                 
/*  722 */                 this.k.a(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D, "pg.portal_open_red_", 0.3F, 1.0F);
/*      */               } 
/*  724 */               this.k.i(this.l, this.m, this.n);
/*  725 */               this.k.i(this.spPair.l, this.spPair.m, this.spPair.n);
/*      */             
/*      */             }
/*      */ 
/*      */           
/*      */           }
/*      */ 
/*      */         
/*      */         }
/*      */       
/*      */       }
/*  736 */       else if (!isPowered() && !this.spPair.isPowered() && !this.k.J) {
/*      */         
/*  738 */         this.isPowered = false;
/*  739 */         this.spPair.isPowered = false;
/*  740 */         if (this.spawnerPowered)
/*      */         {
/*  742 */           if (this.isPortal && this.spPair.isPortal && this.spColour == this.colour && this.spPair == this.tepPair && this.spOwner.equalsIgnoreCase(this.owner))
/*      */           {
/*  744 */             removePortal();
/*      */           }
/*      */         }
/*      */       } 
/*      */     }
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void portalEntity(lq entity) {
/*  754 */     if (entity instanceof portalgun.common.entity.EntityPortalBall || entity instanceof portalgun.common.entity.EntityPedestal || entity instanceof mg || entity instanceof mc) {
/*      */       return;
/*      */     }
/*      */     
/*  758 */     if (getBase() == null || (!this.k.J && (getLink() == null || !(getLink()).isPortal)) || (this.k.J && !this.isLinkSpacePortal && (((getBase()).nbt != null && (getBase()).nbt.e("tepLinkY") == -1) || (getBase()).nbt == null)) || ((this.k.J || (!this.k.J && !(entity instanceof qx))) && !isSuitable(entity) && !this.isLinkSpacePortal)) {
/*      */       return;
/*      */     }
/*      */     
/*  762 */     if (this.k.J && (getBase()).nbt != null && (getBase()).nbt.e("tepLinkY") != -1 && entity instanceof qx && isSuitable(entity) && !this.isLinkSpacePortal) {
/*      */       
/*  764 */       teleportPlayer((qx)entity);
/*      */       
/*      */       return;
/*      */     } 
/*  768 */     int i = this.l;
/*  769 */     int j = this.m;
/*  770 */     int k = this.n;
/*      */     
/*  772 */     double moX = entity.w;
/*  773 */     double moY = entity.x;
/*  774 */     double moZ = entity.y;
/*      */     
/*  776 */     TileEntityPortalMod tep = (this.isLinkSpacePortal && this.k.J) ? null : (this.top ? (this.isLinkSpacePortal ? getLink() : ((getLink() != null) ? (getLink()).tepPair : getLink())) : getLink());
/*  777 */     if (tep == null) {
/*      */       
/*  779 */       if (entity instanceof iq)
/*      */       {
/*  781 */         this.k.i(this.l, this.m, this.n);
/*      */       }
/*      */ 
/*      */       
/*      */       return;
/*      */     } 
/*      */     
/*  788 */     if (this.isLinkSpacePortal && entity.f(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D) > 1.0D) {
/*      */       return;
/*      */     }
/*      */ 
/*      */     
/*  793 */     if ((!this.k.J || !(entity instanceof aze)) && !(entity instanceof portalgun.common.entity.EntityBullet) && !(entity instanceof EntityHEP))
/*      */     {
/*  795 */       this.k.a(entity, "pg.portal_enter_", 0.1F, 1.0F);
/*      */     }
/*      */     
/*  798 */     if (this.isLinkSpacePortal) {
/*      */       
/*  800 */       if (!this.k.J) {
/*      */         
/*  802 */         SendEntityToTheMoonEvent event = new SendEntityToTheMoonEvent(entity, this.l, this.m, this.n);
/*  803 */         if (!MinecraftForge.EVENT_BUS.post((Event)event)) {
/*      */           
/*  805 */           if (!(entity instanceof iq)) {
/*  806 */             entity.x();
/*      */           } else {
/*      */             
/*  809 */             iq player = (iq)entity;
/*  810 */             if (player.S())
/*      */             {
/*  812 */               player.j(1);
/*      */             }
/*  814 */             if (bn.a().c().equalsIgnoreCase("en_US")) {
/*      */               
/*  816 */               String s = lh.g.q;
/*  817 */               lh.g.q = "moon";
/*  818 */               player.a(lh.g, 100);
/*  819 */               lh.g.q = s;
/*      */             }
/*      */             else {
/*      */               
/*  823 */               player.a(lh.j, 100);
/*      */             } 
/*  825 */             player.b(player.t, player.u + 400.0D, player.v);
/*  826 */             player.x = 1.0D;
/*  827 */             player.S = -250.0F;
/*      */             
/*  829 */             float f = this.k.c(1.0F);
/*  830 */             float f3 = (player.z > 0.0F) ? 270.0F : -90.0F;
/*  831 */             f3 = (f > 0.5F) ? ((player.z > 0.0F) ? 90.0F : -270.0F) : f3;
/*      */             
/*  833 */             float ff = this.k.c(1.0F);
/*  834 */             ff = (ff > 0.5F) ? (1.0F - ff) : ff;
/*  835 */             ff -= 0.26F;
/*  836 */             ff = ff / 0.26F * -94.0F - 4.0F;
/*      */             
/*  838 */             player.a.a(player.t, player.u, player.v, f3, ff);
/*  839 */             player.a.b((eg)new ev(player.k, player.w, player.x, player.y));
/*  840 */             if (player.aU() <= 0) {
/*      */               
/*  842 */               s cCoord = player.ca();
/*  843 */               if (cCoord == null)
/*      */               {
/*  845 */                 cCoord = this.k.H();
/*      */               }
/*  847 */               if (cCoord != null) {
/*      */                 
/*  849 */                 zp ichunkprovider = this.k.I();
/*  850 */                 ichunkprovider.c(cCoord.a - 3 >> 4, cCoord.c - 3 >> 4);
/*  851 */                 ichunkprovider.c(cCoord.a + 3 >> 4, cCoord.c - 3 >> 4);
/*  852 */                 ichunkprovider.c(cCoord.a - 3 >> 4, cCoord.c + 3 >> 4);
/*  853 */                 ichunkprovider.c(cCoord.a + 3 >> 4, cCoord.c + 3 >> 4);
/*  854 */                 if (ke.a(a(cCoord.a, cCoord.b, cCoord.c)) <= PortalGun.getSettings("moonPortalRange") - 1.0D)
/*      */                 {
/*      */                   
/*  857 */                   if (getLink() != null && (getLink()).isSpacePortal && (getLink()).isPortal)
/*      */                   {
/*  859 */                     getLink().removePortal();
/*      */                   }
/*      */                 }
/*      */               } 
/*      */             } 
/*      */           } 
/*  865 */           if (this.suckedEntities.contains(entity))
/*      */           {
/*  867 */             this.suckedEntities.remove(entity);
/*      */           }
/*  869 */           if (this.tepPair != null && this.tepPair.suckedEntities.contains(entity))
/*      */           {
/*  871 */             this.tepPair.suckedEntities.remove(entity);
/*      */           }
/*      */         } 
/*      */       } 
/*      */       
/*      */       return;
/*      */     } 
/*  878 */     int typeDiff = tep.type - this.type;
/*      */     
/*  880 */     if (this.set <= 1) {
/*      */       
/*  882 */       if (tep.set <= 1) {
/*      */         
/*  884 */         float rotYaw = 0.0F;
/*  885 */         rotYaw += typeDiff * 90.0F;
/*  886 */         setRotation(entity, entity.z + rotYaw, entity.A);
/*      */       } 
/*  888 */       if (this.set == 0) {
/*      */         
/*  890 */         if (tep.set == 0) {
/*      */           
/*  892 */           entity.x *= -1.0D;
/*  893 */           setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? 0.5D : (entity.u - this.m - 0.2D)), tep.n + 0.5D);
/*  894 */           if (typeDiff == -3 || typeDiff == 1)
/*      */           {
/*  896 */             entity.w = -moZ;
/*  897 */             entity.y = moX;
/*      */           }
/*  899 */           else if (typeDiff == -2 || typeDiff == 2)
/*      */           {
/*  901 */             entity.w *= -1.0D;
/*  902 */             entity.y *= -1.0D;
/*      */           }
/*  904 */           else if (typeDiff == -1 || typeDiff == 3)
/*      */           {
/*  906 */             entity.w = moZ;
/*  907 */             entity.y = -moX;
/*      */           }
/*      */         
/*  910 */         } else if (tep.set == 1) {
/*      */           
/*  912 */           setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? 0.5D : (entity.u - this.m + 0.1D)), tep.n + 0.5D);
/*  913 */           if (typeDiff == -3 || typeDiff == 1) {
/*      */             
/*  915 */             entity.w = -moZ;
/*  916 */             entity.y = moX;
/*      */           }
/*  918 */           else if (typeDiff == -2 || typeDiff == 2) {
/*      */             
/*  920 */             entity.w *= -1.0D;
/*  921 */             entity.y *= -1.0D;
/*      */           }
/*  923 */           else if (typeDiff == -1 || typeDiff == 3) {
/*      */             
/*  925 */             entity.w = moZ;
/*  926 */             entity.y = -moX;
/*      */           } 
/*  928 */           if (entity.x <= 0.1D && !(entity instanceof EntityHEP))
/*      */           {
/*  930 */             if (entity instanceof md)
/*      */             {
/*  932 */               EntityHelper.forceJump((md)entity);
/*      */             }
/*      */             else
/*      */             {
/*  936 */               entity.x += 0.11D;
/*      */             }
/*      */           
/*      */           }
/*      */         } else {
/*      */           
/*  942 */           if (this.top && entity.O >= 0.9D)
/*      */           {
/*  944 */             tep = getLink();
/*      */           }
/*  946 */           setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? (this.top ? 1.5D : 0.5D) : (0.1D + entity.M)), tep.n + 0.5D);
/*  947 */           entity.w = 0.0D;
/*  948 */           entity.y = 0.0D;
/*  949 */           if (entity.x < 0.17D && !(entity instanceof EntityHEP))
/*      */           {
/*  951 */             entity.x = 0.17D;
/*      */           }
/*  953 */           if (tep.type == 1) {
/*      */             
/*  955 */             entity.y = entity.x;
/*  956 */             entity.z = 0.0F;
/*      */           }
/*  958 */           else if (tep.type == 2) {
/*      */             
/*  960 */             entity.w = -entity.x;
/*  961 */             entity.z = 90.0F;
/*      */           }
/*  963 */           else if (tep.type == 3) {
/*      */             
/*  965 */             entity.y = -entity.x;
/*  966 */             entity.z = 180.0F;
/*      */           }
/*  968 */           else if (tep.type == 4) {
/*      */             
/*  970 */             entity.w = entity.x;
/*  971 */             entity.z = 270.0F;
/*      */           } 
/*  973 */           setRotation(entity, entity.z, entity.A);
/*  974 */           entity.S = 0.0F;
/*  975 */           entity.x = 0.0D;
/*      */         }
/*      */       
/*  978 */       } else if (this.set == 1) {
/*      */         
/*  980 */         if (tep.set == 0) {
/*      */           
/*  982 */           setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? 0.5D : (1.0D - entity.D.e - entity.u - 0.1D)), tep.n + 0.5D);
/*  983 */           if (typeDiff == -3 || typeDiff == 1)
/*      */           {
/*  985 */             entity.w = -moZ;
/*  986 */             entity.y = moX;
/*      */           }
/*  988 */           else if (typeDiff == -2 || typeDiff == 2)
/*      */           {
/*  990 */             entity.w *= -1.0D;
/*  991 */             entity.y *= -1.0D;
/*      */           }
/*  993 */           else if (typeDiff == -1 || typeDiff == 3)
/*      */           {
/*  995 */             entity.w = moZ;
/*  996 */             entity.y = -moX;
/*      */           }
/*      */         
/*  999 */         } else if (tep.set == 1) {
/*      */           
/* 1001 */           setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? 0.5D : (entity.u - this.m + 0.1D)), tep.n + 0.5D);
/* 1002 */           if (typeDiff == -3 || typeDiff == 1) {
/*      */             
/* 1004 */             entity.w = -moZ;
/* 1005 */             entity.y = moX;
/*      */           }
/* 1007 */           else if (typeDiff == -2 || typeDiff == 2) {
/*      */             
/* 1009 */             entity.w *= -1.0D;
/* 1010 */             entity.y *= -1.0D;
/*      */           }
/* 1012 */           else if (typeDiff == -1 || typeDiff == 3) {
/*      */             
/* 1014 */             entity.w = moZ;
/* 1015 */             entity.y = -moX;
/*      */           } 
/* 1017 */           entity.x *= -1.0D;
/* 1018 */           entity.x += 0.0D;
/* 1019 */           if (entity instanceof md) {
/*      */             
/* 1021 */             md el = (md)entity;
/* 1022 */             if (entity.x < 0.7D)
/*      */             {
/* 1024 */               entity.x -= entity.x / 20.0D;
/*      */             }
/*      */             else
/*      */             {
/* 1028 */               entity.x += entity.x / 12.0D;
/*      */             }
/*      */           
/* 1031 */           } else if (!(entity instanceof EntityHEP)) {
/*      */             
/* 1033 */             entity.x += entity.x / 3.0D;
/*      */           } 
/* 1035 */           if ((entity.x <= 0.1D && !(entity instanceof EntityHEP)) || (entity.E && !(entity instanceof EntityHEP)))
/*      */           {
/* 1037 */             if (entity instanceof md)
/*      */             {
/* 1039 */               EntityHelper.forceJump((md)entity);
/*      */             }
/*      */             else
/*      */             {
/* 1043 */               entity.x += 0.2D;
/*      */             }
/*      */           
/*      */           }
/*      */         } else {
/*      */           
/* 1049 */           if (this.top && entity.O >= 0.9D)
/*      */           {
/* 1051 */             tep = getLink();
/*      */           }
/* 1053 */           setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? (this.top ? 1.5D : 0.5D) : (entity.M + 0.1D)), tep.n + 0.5D);
/* 1054 */           entity.w = 0.0D;
/* 1055 */           entity.y = 0.0D;
/* 1056 */           if (entity.x > -0.17D)
/*      */           {
/* 1058 */             entity.x = -0.17D;
/*      */           }
/* 1060 */           if (!(entity instanceof EntityHEP))
/*      */           {
/* 1062 */             entity.x *= 1.2D;
/*      */           }
/* 1064 */           if (tep.type == 1) {
/*      */             
/* 1066 */             entity.y = -entity.x;
/* 1067 */             entity.z = 0.0F;
/*      */           }
/* 1069 */           else if (tep.type == 2) {
/*      */             
/* 1071 */             entity.w = entity.x;
/* 1072 */             entity.z = 90.0F;
/*      */           }
/* 1074 */           else if (tep.type == 3) {
/*      */             
/* 1076 */             entity.y = entity.x;
/* 1077 */             entity.z = 180.0F;
/*      */           }
/* 1079 */           else if (tep.type == 4) {
/*      */             
/* 1081 */             entity.w = -entity.x;
/* 1082 */             entity.z = 270.0F;
/*      */           } 
/* 1084 */           setRotation(entity, entity.z, entity.A);
/* 1085 */           entity.S = 0.0F;
/* 1086 */           entity.x = 0.0D;
/*      */         }
/*      */       
/*      */       }
/*      */     
/*      */     }
/* 1092 */     else if (tep.set <= 1) {
/*      */       
/* 1094 */       if (entity instanceof md) {
/*      */         
/* 1096 */         if (!entity.E) {
/*      */           
/* 1098 */           moX *= 0.587167162D;
/* 1099 */           moZ *= 0.587167162D;
/*      */         } 
/* 1101 */         moX *= 4.0D;
/* 1102 */         moZ *= 4.0D;
/*      */       } 
/* 1104 */       float rotYaw = 0.0F;
/* 1105 */       rotYaw += typeDiff * 90.0F;
/* 1106 */       setRotation(entity, entity.z + rotYaw, entity.A);
/* 1107 */       if (tep.set == 0)
/*      */       {
/* 1109 */         setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? 0.5D : (1.0D - entity.D.e - this.m - entity.e())), tep.n + 0.5D);
/* 1110 */         if (this.type == 1) {
/*      */           
/* 1112 */           entity.x = moZ;
/*      */         }
/* 1114 */         else if (this.type == 2) {
/*      */           
/* 1116 */           entity.x = -moX;
/*      */         }
/* 1118 */         else if (this.type == 3) {
/*      */           
/* 1120 */           entity.x = -moZ;
/*      */         }
/* 1122 */         else if (this.type == 4) {
/*      */           
/* 1124 */           entity.x = moX;
/*      */         } 
/* 1126 */         entity.w = 0.0D;
/* 1127 */         entity.y = 0.0D;
/*      */       }
/* 1129 */       else if (tep.set == 1)
/*      */       {
/* 1131 */         setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? 0.5D : (0.1D + entity.M)), tep.n + 0.5D);
/* 1132 */         if (this.type == 1) {
/*      */           
/* 1134 */           entity.x = -moZ;
/*      */         }
/* 1136 */         else if (this.type == 2) {
/*      */           
/* 1138 */           entity.x = moX;
/*      */         }
/* 1140 */         else if (this.type == 3) {
/*      */           
/* 1142 */           entity.x = moZ;
/*      */         }
/* 1144 */         else if (this.type == 4) {
/*      */           
/* 1146 */           entity.x = -moX;
/*      */         } 
/* 1148 */         if (entity.x <= 0.2D && !(entity instanceof EntityHEP))
/*      */         {
/* 1150 */           if (entity instanceof md) {
/*      */             
/* 1152 */             EntityHelper.forceJump((md)entity);
/*      */           }
/*      */           else {
/*      */             
/* 1156 */             entity.x += 0.1D;
/*      */           } 
/*      */         }
/* 1159 */         entity.w = 0.0D;
/* 1160 */         entity.y = 0.0D;
/*      */       }
/*      */     
/* 1163 */     } else if (tep.set == 2) {
/*      */       
/* 1165 */       float rotYaw = -180.0F;
/* 1166 */       rotYaw += typeDiff * 90.0F;
/* 1167 */       setRotation(entity, entity.z + rotYaw, entity.A);
/* 1168 */       setPosition(entity, tep.l + 0.5D, tep.m + ((entity instanceof EntityHEP) ? 0.5D : (entity.u - entity.e() - this.m + 0.1D)), tep.n + 0.5D);
/* 1169 */       if (typeDiff == -3 || typeDiff == 1) {
/*      */         
/* 1171 */         entity.w = moZ;
/* 1172 */         entity.y = -moX;
/*      */       }
/* 1174 */       else if (typeDiff == -1 || typeDiff == 3) {
/*      */         
/* 1176 */         entity.w = -moZ;
/* 1177 */         entity.y = moX;
/*      */       }
/* 1179 */       else if (typeDiff == 0) {
/*      */         
/* 1181 */         entity.w = -moX;
/* 1182 */         entity.y = -moZ;
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/* 1187 */     if (entity instanceof EntityHEP) {
/*      */       
/* 1189 */       EntityHEP hep = (EntityHEP)entity;
/* 1190 */       hep.setBounced(0);
/*      */     }
/* 1192 */     else if (entity instanceof qz) {
/*      */       
/* 1194 */       qz arrow = (qz)entity;
/*      */       
/*      */       try {
/* 1197 */         ObfuscationReflectionHelper.setPrivateValue(qz.class, arrow, Boolean.valueOf(false), new String[] { "i", "inGround" });
/*      */       }
/* 1199 */       catch (Exception e) {
/*      */         
/* 1201 */         PortalGun.console("Forgot to update obfuscation!");
/*      */       } 
/* 1203 */       arrow.b = 0;
/*      */     }
/* 1205 */     else if (entity instanceof pw) {
/*      */       
/* 1207 */       ((pw)entity).c = 2;
/*      */     }
/* 1209 */     else if (entity instanceof iq) {
/*      */       
/* 1211 */       if (!this.k.J)
/*      */       {
/* 1213 */         iq player = (iq)entity;
/* 1214 */         player.a.a(player.t, player.u, player.v, player.z, player.A);
/* 1215 */         player.a.b((eg)new ev(player.k, player.w, player.x, player.y));
/*      */       }
/*      */     
/* 1218 */     } else if (entity.x >= 0.0D) {
/*      */       
/* 1220 */       tep.portalledEntities.add(entity);
/*      */     } 
/* 1222 */     if (!(entity instanceof md) || !(entity instanceof qx));
/*      */ 
/*      */ 
/*      */ 
/*      */     
/* 1227 */     if ((!this.k.J || !(entity instanceof aze)) && !(entity instanceof portalgun.common.entity.EntityBullet) && !(entity instanceof EntityHEP))
/*      */     {
/* 1229 */       this.k.a(entity, "pg.portal_exit_", 0.1F, 1.0F);
/*      */     }
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public boolean findLink() {
/* 1236 */     if (this.k.J || getBase() == null)
/*      */     {
/* 1238 */       return false;
/*      */     }
/* 1240 */     StringBuilder sb = (new StringBuilder()).append(this.k.v.h).append(":").append(getBase().getOwnerType(false));
/* 1241 */     TileEntityPortalMod tep = (TileEntityPortalMod)PortalGun.proxy.tickHandlerServer.portals.get(sb.toString());
/* 1242 */     if (tep != null && tep.isPortal) {
/*      */       
/* 1244 */       tep.tepLink = getBase();
/* 1245 */       (getBase()).tepLink = tep.getBase();
/*      */       
/* 1247 */       if ((getBase()).isSpacePortal) {
/*      */         
/* 1249 */         tep.isLinkSpacePortal = true;
/* 1250 */         if (tep.tepPair != null && tep.k.a(tep.tepPair.l, tep.tepPair.m, tep.tepPair.n) == PortalGun.blockPortal.cm)
/*      */         {
/* 1252 */           anq te = tep.k.q(tep.tepPair.l, tep.tepPair.m, tep.tepPair.n);
/* 1253 */           if (te != null && te instanceof TileEntityPortalMod)
/*      */           {
/* 1255 */             TileEntityPortalMod tep1 = (TileEntityPortalMod)te;
/* 1256 */             if (tep1 == tep.tepPair)
/*      */             {
/* 1258 */               tep1.isLinkSpacePortal = true;
/* 1259 */               this.k.i(tep1.l, tep1.m, tep1.n);
/*      */             }
/*      */           
/*      */           }
/*      */         
/*      */         }
/*      */       
/*      */       }
/* 1267 */       else if (tep.isLinkSpacePortal) {
/*      */         
/* 1269 */         tep.isLinkSpacePortal = false;
/* 1270 */         if (tep.tepPair != null && tep.k.a(tep.tepPair.l, tep.tepPair.m, tep.tepPair.n) == PortalGun.blockPortal.cm) {
/*      */           
/* 1272 */           anq te = tep.k.q(tep.tepPair.l, tep.tepPair.m, tep.tepPair.n);
/* 1273 */           if (te != null && te instanceof TileEntityPortalMod) {
/*      */             
/* 1275 */             TileEntityPortalMod tep1 = (TileEntityPortalMod)te;
/* 1276 */             if (tep1 == tep.tepPair) {
/*      */               
/* 1278 */               tep1.isLinkSpacePortal = false;
/* 1279 */               this.k.i(tep1.l, tep1.m, tep1.n);
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/*      */       
/* 1285 */       if (tep.isSpacePortal) {
/*      */         
/* 1287 */         (getBase()).isLinkSpacePortal = true;
/* 1288 */         if ((getBase()).tepPair != null && this.k.a((getBase()).tepPair.l, (getBase()).tepPair.m, (getBase()).tepPair.n) == PortalGun.blockPortal.cm) {
/*      */           
/* 1290 */           anq te = this.k.q((getBase()).tepPair.l, (getBase()).tepPair.m, (getBase()).tepPair.n);
/* 1291 */           if (te != null && te instanceof TileEntityPortalMod) {
/*      */             
/* 1293 */             TileEntityPortalMod tep1 = (TileEntityPortalMod)te;
/* 1294 */             if (tep1 == (getBase()).tepPair) {
/*      */               
/* 1296 */               tep1.isLinkSpacePortal = true;
/* 1297 */               this.k.i(tep1.l, tep1.m, tep1.n);
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/* 1302 */       this.k.i((getBase()).l, (getBase()).m, (getBase()).n);
/* 1303 */       this.k.i(tep.l, tep.m, tep.n);
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */       
/* 1310 */       return true;
/*      */     } 
/* 1312 */     return false;
/*      */   }
/*      */ 
/*      */   
/*      */   public TileEntityPortalMod getBase() {
/* 1317 */     if (this.top) {
/*      */       
/* 1319 */       if (this.tepPair == null) {
/*      */         
/* 1321 */         if (this.k.J) {
/*      */           
/* 1323 */           this.tepPair = (TileEntityPortalMod)PortalGun.proxy.tickHandlerClient.portals.get(getOwnerType(false));
/*      */         }
/*      */         else {
/*      */           
/* 1327 */           this.tepPair = (TileEntityPortalMod)PortalGun.proxy.tickHandlerServer.portals.get(getOwnerType(false));
/*      */         } 
/* 1329 */         this.k.i(this.l, this.m, this.n);
/*      */       } 
/* 1331 */       return this.tepPair;
/*      */     } 
/* 1333 */     return this;
/*      */   }
/*      */ 
/*      */   
/*      */   public TileEntityPortalMod getSpBase() {
/* 1338 */     if (this.top)
/*      */     {
/* 1340 */       return this.tepPair;
/*      */     }
/* 1342 */     return this;
/*      */   }
/*      */ 
/*      */   
/*      */   public TileEntityPortalMod getLink() {
/* 1347 */     if (getBase() == null)
/*      */     {
/* 1349 */       return null;
/*      */     }
/* 1351 */     return (getBase()).tepLink;
/*      */   }
/*      */ 
/*      */   
/*      */   public int getCHex(String owner, int colour) {
/* 1356 */     return PortalGun.getCHex(getOwnerType(true));
/*      */   }
/*      */ 
/*      */   
/*      */   public String getOwnerType(boolean self) {
/* 1361 */     StringBuilder sb = new StringBuilder();
/* 1362 */     sb.append(this.owner).append(self ? this.colour : ((this.colour == 1) ? 2 : 1));
/* 1363 */     return sb.toString();
/*      */   }
/*      */ 
/*      */   
/*      */   public double getXCenter() {
/* 1368 */     if (this.set == 2) {
/*      */       
/* 1370 */       if (this.type == 2)
/*      */       {
/* 1372 */         return 0.95D;
/*      */       }
/* 1374 */       if (this.type == 4)
/*      */       {
/* 1376 */         return 0.05D;
/*      */       }
/*      */     } 
/* 1379 */     return 0.5D;
/*      */   }
/*      */ 
/*      */   
/*      */   public double getYCenter() {
/* 1384 */     if (this.set == 0)
/*      */     {
/* 1386 */       return 0.95D;
/*      */     }
/* 1388 */     if (this.set == 1)
/*      */     {
/* 1390 */       return 0.05D;
/*      */     }
/* 1392 */     return 0.5D;
/*      */   }
/*      */ 
/*      */   
/*      */   public double getZCenter() {
/* 1397 */     if (this.set == 2) {
/*      */       
/* 1399 */       if (this.type == 1)
/*      */       {
/* 1401 */         return 0.05D;
/*      */       }
/* 1403 */       if (this.type == 3)
/*      */       {
/* 1405 */         return 0.95D;
/*      */       }
/*      */     } 
/* 1408 */     return 0.5D;
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean isSuitable(lq entity) {
/* 1413 */     double distX = (entity.D.a + entity.D.d) / 2.0D - this.l + 0.5D;
/* 1414 */     double distZ = (entity.D.c + entity.D.f) / 2.0D - this.n + 0.5D;
/* 1415 */     double centerX = Math.abs(distX);
/* 1416 */     double centerZ = Math.abs(distZ);
/* 1417 */     double centerXZ = (centerX + centerZ) / 2.0D;
/*      */     
/* 1419 */     if (this.set == 0) {
/*      */       
/* 1421 */       if ((centerXZ < 0.45D && getBB(1, false) - entity.D.e == 0.0D) || (centerXZ < 0.45D && ((entity instanceof qx) ? (entity.x * 2.0D) : entity.x) > getBB(1, false) - entity.D.e && entity.x > 0.0D))
/*      */       {
/* 1423 */         return true;
/*      */       }
/*      */     }
/* 1426 */     else if (this.set == 1) {
/*      */       
/* 1428 */       if ((centerXZ < 0.45D && entity.D.b - this.m == 0.0D) || (centerXZ < 0.45D && ((entity instanceof qx) ? (entity.x * 2.0D) : entity.x) < this.m - entity.D.b && entity.x < 0.0D))
/*      */       {
/* 1430 */         return true;
/*      */       }
/*      */     }
/* 1433 */     else if (this.set == 2) {
/*      */       
/* 1435 */       if (this.type == 1) {
/*      */         
/* 1437 */         if ((centerX < 0.45D && this.n - entity.D.c == 0.0D) || (centerX < 0.45D && ((entity instanceof qx) ? 3 : 2) * entity.y < this.n - entity.D.c))
/*      */         {
/* 1439 */           if ((this.top && entity.D.e - getBB(1, false) < 0.15D) || (!this.top && entity.D.b - getBB(1, true) > -0.15D))
/*      */           {
/* 1441 */             return true;
/*      */           }
/*      */         }
/*      */       }
/* 1445 */       else if (this.type == 2) {
/*      */         
/* 1447 */         if ((centerZ < 0.45D && getBB(0, false) - entity.D.d == 0.0D) || (centerZ < 0.45D && ((entity instanceof qx) ? 3 : 2) * entity.w > getBB(0, false) - entity.D.d))
/*      */         {
/* 1449 */           if ((this.top && entity.D.e - getBB(1, false) < 0.15D) || (!this.top && entity.D.b - getBB(1, true) > -0.15D))
/*      */           {
/* 1451 */             return true;
/*      */           }
/*      */         }
/*      */       }
/* 1455 */       else if (this.type == 3) {
/*      */         
/* 1457 */         if ((centerX < 0.45D && getBB(2, false) - entity.D.f == 0.0D) || (centerX < 0.45D && ((entity instanceof qx) ? 3 : 2) * entity.y > getBB(2, false) - entity.D.f))
/*      */         {
/* 1459 */           if ((this.top && entity.D.e - getBB(1, false) < 0.15D) || (!this.top && entity.D.b - getBB(1, true) > -0.15D))
/*      */           {
/* 1461 */             return true;
/*      */           }
/*      */         }
/*      */       }
/* 1465 */       else if (this.type == 4) {
/*      */         
/* 1467 */         if ((centerZ < 0.45D && this.l - entity.D.a == 0.0D) || (centerZ < 0.45D && ((entity instanceof qx) ? 3 : 2) * entity.w < this.l - entity.D.a))
/*      */         {
/* 1469 */           if ((this.top && entity.D.e - getBB(1, false) < 0.15D) || (!this.top && entity.D.b - getBB(1, true) > -0.15D))
/*      */           {
/* 1471 */             return true;
/*      */           }
/*      */         }
/*      */       } 
/*      */     } 
/* 1476 */     return false;
/*      */   }
/*      */ 
/*      */   
/*      */   public int getBB(int i, boolean start) {
/* 1481 */     if (start) {
/*      */       
/* 1483 */       switch (this.set) {
/*      */ 
/*      */         
/*      */         case 0:
/* 1487 */           switch (i) {
/*      */             case 0:
/* 1489 */               return this.l;
/* 1490 */             case 1: return this.m - 4;
/* 1491 */             case 2: return this.n;
/*      */           } 
/*      */         
/*      */         
/*      */         case 1:
/* 1496 */           switch (i) {
/*      */             case 0:
/* 1498 */               return this.l;
/* 1499 */             case 1: return this.m;
/* 1500 */             case 2: return this.n;
/*      */           } 
/*      */         
/*      */         
/*      */         case 2:
/* 1505 */           if (i == 1) return this.m; 
/* 1506 */           switch (this.type) {
/*      */             case 1:
/* 1508 */               return (i == 0) ? this.l : this.n;
/* 1509 */             case 2: return (i == 0) ? (this.l - 4) : this.n;
/* 1510 */             case 3: return (i == 0) ? this.l : (this.n - 4);
/* 1511 */             case 4: return (i == 0) ? this.l : this.n;
/*      */           } 
/*      */           
/*      */           break;
/*      */       } 
/*      */     
/*      */     } else {
/* 1518 */       switch (this.set) {
/*      */ 
/*      */         
/*      */         case 0:
/* 1522 */           switch (i) {
/*      */             case 0:
/* 1524 */               return this.l + 1;
/* 1525 */             case 1: return this.m + 1;
/* 1526 */             case 2: return this.n + 1;
/*      */           } 
/*      */         
/*      */         
/*      */         case 1:
/* 1531 */           switch (i) {
/*      */             case 0:
/* 1533 */               return this.l + 1;
/* 1534 */             case 1: return this.m + 5;
/* 1535 */             case 2: return this.n + 1;
/*      */           } 
/*      */         
/*      */         
/*      */         case 2:
/* 1540 */           if (i == 1) return this.m + 1; 
/* 1541 */           switch (this.type) {
/*      */             case 1:
/* 1543 */               return (i == 0) ? (this.l + 1) : (this.n + 5);
/* 1544 */             case 2: return (i == 0) ? (this.l + 1) : (this.n + 1);
/* 1545 */             case 3: return (i == 0) ? (this.l + 1) : (this.n + 1);
/* 1546 */             case 4: return (i == 0) ? (this.l + 5) : (this.n + 1);
/*      */           } 
/*      */           break;
/*      */       } 
/*      */     } 
/* 1551 */     return this.l;
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean isPowered() {
/* 1556 */     return this.k.B(this.l, this.m, this.n);
/*      */   }
/*      */ 
/*      */   
/*      */   public void setVelocity(lq entity, double d, double d1, double d2) {
/* 1561 */     if (entity == null) {
/*      */       return;
/*      */     }
/*      */     
/* 1565 */     entity.w = d;
/* 1566 */     entity.x = d1;
/* 1567 */     entity.y = d2;
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean canEntityBeSeen(lq entity) {
/* 1572 */     return (this.k.a(this.k.S().a(((this.tepPair == null) ? this.l : ((this.l + this.tepPair.l) / 2)) + getXCenter(), ((this.tepPair == null) ? this.m : ((this.m + this.tepPair.m) / 2)) + getYCenter(), ((this.tepPair == null) ? this.n : ((this.n + this.tepPair.n) / 2)) + getZCenter()), this.k.S().a(entity.t, (entity.D.e + entity.D.b) / 2.0D, entity.v)) == null);
/*      */   }
/*      */ 
/*      */   
/*      */   public double a(double par1, double par3, double par5) {
/* 1577 */     double var7 = this.l + 0.5D - par1;
/* 1578 */     double var9 = this.m + 0.5D - par3;
/* 1579 */     double var11 = this.n + 0.5D - par5;
/* 1580 */     return var7 * var7 + var9 * var9 + var11 * var11;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   @SideOnly(Side.CLIENT)
/*      */   public boolean shouldRenderBorder(lq entity) {
/*      */     // Byte code:
/*      */     //   0: aload_0
/*      */     //   1: getfield k : Lxv;
/*      */     //   4: aload_0
/*      */     //   5: getfield k : Lxv;
/*      */     //   8: invokevirtual S : ()Laoc;
/*      */     //   11: aload_1
/*      */     //   12: getfield t : D
/*      */     //   15: aload_1
/*      */     //   16: getfield u : D
/*      */     //   19: aload_1
/*      */     //   20: invokevirtual e : ()F
/*      */     //   23: f2d
/*      */     //   24: dadd
/*      */     //   25: aload_1
/*      */     //   26: getfield v : D
/*      */     //   29: invokevirtual a : (DDD)Laob;
/*      */     //   32: aload_0
/*      */     //   33: getfield k : Lxv;
/*      */     //   36: invokevirtual S : ()Laoc;
/*      */     //   39: aload_0
/*      */     //   40: getfield tepPair : Lportalgun/common/tileentity/TileEntityPortalMod;
/*      */     //   43: ifnonnull -> 53
/*      */     //   46: aload_0
/*      */     //   47: getfield l : I
/*      */     //   50: goto -> 67
/*      */     //   53: aload_0
/*      */     //   54: getfield l : I
/*      */     //   57: aload_0
/*      */     //   58: getfield tepPair : Lportalgun/common/tileentity/TileEntityPortalMod;
/*      */     //   61: getfield l : I
/*      */     //   64: iadd
/*      */     //   65: iconst_2
/*      */     //   66: idiv
/*      */     //   67: i2d
/*      */     //   68: aload_0
/*      */     //   69: invokevirtual getXCenter : ()D
/*      */     //   72: dadd
/*      */     //   73: aload_0
/*      */     //   74: getfield tepPair : Lportalgun/common/tileentity/TileEntityPortalMod;
/*      */     //   77: ifnonnull -> 87
/*      */     //   80: aload_0
/*      */     //   81: getfield m : I
/*      */     //   84: goto -> 101
/*      */     //   87: aload_0
/*      */     //   88: getfield m : I
/*      */     //   91: aload_0
/*      */     //   92: getfield tepPair : Lportalgun/common/tileentity/TileEntityPortalMod;
/*      */     //   95: getfield m : I
/*      */     //   98: iadd
/*      */     //   99: iconst_2
/*      */     //   100: idiv
/*      */     //   101: i2d
/*      */     //   102: aload_0
/*      */     //   103: invokevirtual getYCenter : ()D
/*      */     //   106: dadd
/*      */     //   107: aload_0
/*      */     //   108: getfield tepPair : Lportalgun/common/tileentity/TileEntityPortalMod;
/*      */     //   111: ifnonnull -> 121
/*      */     //   114: aload_0
/*      */     //   115: getfield n : I
/*      */     //   118: goto -> 135
/*      */     //   121: aload_0
/*      */     //   122: getfield n : I
/*      */     //   125: aload_0
/*      */     //   126: getfield tepPair : Lportalgun/common/tileentity/TileEntityPortalMod;
/*      */     //   129: getfield n : I
/*      */     //   132: iadd
/*      */     //   133: iconst_2
/*      */     //   134: idiv
/*      */     //   135: i2d
/*      */     //   136: aload_0
/*      */     //   137: invokevirtual getZCenter : ()D
/*      */     //   140: dadd
/*      */     //   141: invokevirtual a : (DDD)Laob;
/*      */     //   144: invokevirtual a : (Laob;Laob;)Lanz;
/*      */     //   147: astore_2
/*      */     //   148: aload_2
/*      */     //   149: ifnull -> 292
/*      */     //   152: aload_2
/*      */     //   153: getfield g : Llq;
/*      */     //   156: ifnonnull -> 288
/*      */     //   159: aload_0
/*      */     //   160: getfield k : Lxv;
/*      */     //   163: aload_2
/*      */     //   164: getfield e : I
/*      */     //   167: iconst_4
/*      */     //   168: if_icmpne -> 180
/*      */     //   171: aload_2
/*      */     //   172: getfield b : I
/*      */     //   175: iconst_1
/*      */     //   176: isub
/*      */     //   177: goto -> 201
/*      */     //   180: aload_2
/*      */     //   181: getfield e : I
/*      */     //   184: iconst_5
/*      */     //   185: if_icmpne -> 197
/*      */     //   188: aload_2
/*      */     //   189: getfield b : I
/*      */     //   192: iconst_1
/*      */     //   193: iadd
/*      */     //   194: goto -> 201
/*      */     //   197: aload_2
/*      */     //   198: getfield b : I
/*      */     //   201: aload_2
/*      */     //   202: getfield e : I
/*      */     //   205: ifne -> 217
/*      */     //   208: aload_2
/*      */     //   209: getfield c : I
/*      */     //   212: iconst_1
/*      */     //   213: isub
/*      */     //   214: goto -> 238
/*      */     //   217: aload_2
/*      */     //   218: getfield e : I
/*      */     //   221: iconst_1
/*      */     //   222: if_icmpne -> 234
/*      */     //   225: aload_2
/*      */     //   226: getfield c : I
/*      */     //   229: iconst_1
/*      */     //   230: iadd
/*      */     //   231: goto -> 238
/*      */     //   234: aload_2
/*      */     //   235: getfield c : I
/*      */     //   238: aload_2
/*      */     //   239: getfield e : I
/*      */     //   242: iconst_2
/*      */     //   243: if_icmpne -> 255
/*      */     //   246: aload_2
/*      */     //   247: getfield d : I
/*      */     //   250: iconst_1
/*      */     //   251: isub
/*      */     //   252: goto -> 276
/*      */     //   255: aload_2
/*      */     //   256: getfield e : I
/*      */     //   259: iconst_3
/*      */     //   260: if_icmpne -> 272
/*      */     //   263: aload_2
/*      */     //   264: getfield d : I
/*      */     //   267: iconst_1
/*      */     //   268: iadd
/*      */     //   269: goto -> 276
/*      */     //   272: aload_2
/*      */     //   273: getfield d : I
/*      */     //   276: invokevirtual a : (III)I
/*      */     //   279: getstatic portalgun/common/PortalGun.blockPortal : Lamj;
/*      */     //   282: getfield cm : I
/*      */     //   285: if_icmpeq -> 292
/*      */     //   288: iconst_1
/*      */     //   289: goto -> 293
/*      */     //   292: iconst_0
/*      */     //   293: ireturn
/*      */     // Line number table:
/*      */     //   Java source line number -> byte code offset
/*      */     //   #1586	-> 0
/*      */     //   #1587	-> 148
/*      */     // Local variable table:
/*      */     //   start	length	slot	name	descriptor
/*      */     //   0	294	0	this	Lportalgun/common/tileentity/TileEntityPortalMod;
/*      */     //   0	294	1	entity	Llq;
/*      */     //   148	146	2	mop	Lanz;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void b(bq tag) {
/* 1593 */     super.b(tag);
/* 1594 */     tag.a("set", this.set);
/* 1595 */     tag.a("type", this.type);
/* 1596 */     tag.a("colour", this.colour);
/* 1597 */     tag.a("sideOn", this.sideOn);
/*      */     
/* 1599 */     tag.a("cHex", this.cHex);
/*      */     
/* 1601 */     tag.a("spSet", this.spSet);
/* 1602 */     tag.a("spType", this.spType);
/* 1603 */     tag.a("spColour", this.spColour);
/* 1604 */     tag.a("spSideOn", this.spSideOn);
/*      */     
/* 1606 */     tag.a("isPortal", this.isPortal);
/* 1607 */     tag.a("isSpawner", this.isSpawner);
/*      */     
/* 1609 */     tag.a("top", this.top);
/* 1610 */     tag.a("spTop", this.spTop);
/*      */     
/* 1612 */     tag.a("isPowered", this.isPowered);
/* 1613 */     tag.a("isSpacePortal", this.isSpacePortal);
/*      */     
/* 1615 */     tag.a("isLinkSpacePortal", this.isLinkSpacePortal);
/*      */     
/* 1617 */     tag.a("spawnerPowered", this.spawnerPowered);
/*      */ 
/*      */     
/* 1620 */     tag.a("owner", this.owner);
/* 1621 */     tag.a("spOwner", this.spOwner);
/*      */     
/* 1623 */     if (this.tepPair != null && this.tepPair instanceof TileEntityPortalMod) {
/*      */       
/* 1625 */       tag.a("tepPairX", this.tepPair.l);
/* 1626 */       tag.a("tepPairY", this.tepPair.m);
/* 1627 */       tag.a("tepPairZ", this.tepPair.n);
/*      */     } 
/*      */     
/* 1630 */     if (this.tepLink != null && this.tepLink instanceof TileEntityPortalMod && !this.tepLink.isSpacePortal) {
/*      */       
/* 1632 */       tag.a("tepLinkX", this.tepLink.l);
/* 1633 */       tag.a("tepLinkY", this.tepLink.m);
/* 1634 */       tag.a("tepLinkZ", this.tepLink.n);
/*      */     }
/*      */     else {
/*      */       
/* 1638 */       tag.a("tepLinkY", -1);
/*      */     } 
/*      */     
/* 1641 */     if (this.spPair != null && this.spPair instanceof TileEntityPortalMod) {
/*      */       
/* 1643 */       tag.a("spPairX", this.spPair.l);
/* 1644 */       tag.a("spPairY", this.spPair.m);
/* 1645 */       tag.a("spPairZ", this.spPair.n);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void a(bq tag) {
/* 1652 */     super.a(tag);
/* 1653 */     this.set = tag.e("set");
/* 1654 */     this.type = tag.e("type");
/* 1655 */     this.colour = tag.e("colour");
/* 1656 */     this.sideOn = tag.e("sideOn");
/*      */     
/* 1658 */     this.cHex = tag.e("cHex");
/*      */     
/* 1660 */     this.spSet = tag.e("spSet");
/* 1661 */     this.spType = tag.e("spType");
/* 1662 */     this.spColour = tag.e("spColour");
/* 1663 */     this.spSideOn = tag.e("spSideOn");
/*      */     
/* 1665 */     this.isPortal = tag.n("isPortal");
/* 1666 */     this.isSpawner = tag.n("isSpawner");
/*      */     
/* 1668 */     this.top = tag.n("top");
/* 1669 */     this.spTop = tag.n("spTop");
/*      */     
/* 1671 */     this.isPowered = tag.n("isPowered");
/* 1672 */     this.isSpacePortal = tag.n("isSpacePortal");
/*      */     
/* 1674 */     this.isLinkSpacePortal = tag.n("isLinkSpacePortal");
/*      */     
/* 1676 */     this.spawnerPowered = tag.n("spawnerPowered");
/*      */     
/* 1678 */     this.owner = tag.i("owner");
/* 1679 */     this.spOwner = tag.i("spOwner");
/*      */     
/* 1681 */     if (this.owner.equalsIgnoreCase("") || this.spOwner.equalsIgnoreCase("")) {
/*      */       
/* 1683 */       this.owner = "def";
/* 1684 */       this.spOwner = "def";
/*      */     } 
/*      */     
/* 1687 */     this.nbt = tag;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void onDataPacket(ce net, fh pkt) {
/* 1693 */     a(pkt.e);
/* 1694 */     this.readNBT = true;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   public eg l() {
/* 1701 */     bq tag = new bq();
/* 1702 */     b(tag);
/* 1703 */     return (eg)new fh(this.l, this.m, this.n, 0, tag);
/*      */   }
/*      */ 
/*      */   
/*      */   @SideOnly(Side.CLIENT)
/*      */   public void teleportPlayer(qx player) {
/* 1709 */     if (player != (Minecraft.x()).g) {
/*      */       return;
/*      */     }
/*      */     
/* 1713 */     if (this.tepPair != null && !this.tepPair.playerRequestsSent.contains(player) && !this.playerRequestsSent.contains(player)) {
/*      */       
/* 1715 */       ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 1716 */       DataOutputStream stream = new DataOutputStream(bytes);
/*      */       
/*      */       try {
/* 1719 */         stream.writeInt(this.l);
/* 1720 */         stream.writeInt(this.m);
/* 1721 */         stream.writeInt(this.n);
/*      */         
/* 1723 */         stream.writeDouble(player.t);
/* 1724 */         stream.writeDouble(player.u);
/* 1725 */         stream.writeDouble(player.v);
/*      */         
/* 1727 */         stream.writeFloat(player.z);
/* 1728 */         stream.writeFloat(player.A);
/*      */         
/* 1730 */         stream.writeDouble(player.w);
/* 1731 */         stream.writeDouble(player.x);
/* 1732 */         stream.writeDouble(player.y);
/*      */         
/* 1734 */         PacketDispatcher.sendPacketToServer((eg)new da((short)PortalGun.getNetId(), (short)2, bytes.toByteArray()));
/*      */       }
/* 1736 */       catch (IOException e) {
/*      */         
/* 1738 */         e.printStackTrace();
/*      */       } 
/*      */       
/* 1741 */       this.playerRequestsSent.add(player);
/*      */     } 
/*      */   }
/*      */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/tileentity/TileEntityPortalMod.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */