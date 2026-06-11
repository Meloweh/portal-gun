/*     */ package portalgun.client.core;
/*     */ import anq;
/*     */ import anz;
/*     */ import auf;
/*     */ import ayh;
/*     */ import azt;
/*     */ import bac;
/*     */ import baj;
/*     */ import bao;
/*     */ import cpw.mods.fml.common.ITickHandler;
/*     */ import cpw.mods.fml.common.ObfuscationReflectionHelper;
/*     */ import cpw.mods.fml.common.TickType;
/*     */ import gravigun.common.GraviGun;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.EnumSet;
/*     */ import java.util.HashMap;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import oy;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.core.EntityHelper;
/*     */ import portalgun.common.entity.EntityCube;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import qr;
/*     */ import qx;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class TickHandlerClient implements ITickHandler {
/*     */   public boolean bluePortalKeyDown;
/*     */   public boolean orangePortalKeyDown;
/*     */   
/*     */   public void tickStart(EnumSet type, Object... tickData) {
/*  40 */     if (type.equals(EnumSet.of(TickType.RENDER)))
/*     */     {
/*  42 */       if ((Minecraft.x()).e != null)
/*     */       {
/*  44 */         preRenderTick(Minecraft.x(), (xv)(Minecraft.x()).e, ((Float)tickData[0]).floatValue()); }  } 
/*     */   }
/*     */   public boolean zoomKeyDown; public boolean resetKeyDown; public boolean grabKeyDown; public boolean currentItemIsPortalGun; public boolean hasResetPortal; public boolean hasScreen;
/*     */   public boolean informUpdate;
/*     */   public boolean AFPed;
/*     */   public azt playerInput;
/*     */   
/*     */   public void tickEnd(EnumSet type, Object... tickData) {
/*  52 */     if (type.equals(EnumSet.of(TickType.CLIENT))) {
/*     */       
/*  54 */       if ((Minecraft.x()).e != null)
/*     */       {
/*  56 */         worldTick(Minecraft.x(), (Minecraft.x()).e);
/*     */       }
/*     */     }
/*  59 */     else if (type.equals(EnumSet.of(TickType.PLAYER))) {
/*     */       
/*  61 */       playerTick(((qx)tickData[0]).p, (qx)tickData[0]);
/*     */     }
/*  63 */     else if (type.equals(EnumSet.of(TickType.RENDER))) {
/*     */       
/*  65 */       if ((Minecraft.x()).e != null)
/*     */       {
/*  67 */         renderTick(Minecraft.x(), (xv)(Minecraft.x()).e, ((Float)tickData[0]).floatValue());
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public EnumSet ticks() {
/*  75 */     return EnumSet.of(TickType.CLIENT, TickType.PLAYER, TickType.RENDER);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getLabel() {
/*  81 */     return "TickHandlerClientPortalGun";
/*     */   }
/*     */ 
/*     */   
/*     */   public void worldTick(Minecraft mc, ayh world) {
/*  86 */     for (Map.Entry e : this.grabMap.entrySet()) {
/*     */       
/*  88 */       lq entGrabber = world.a(((Integer)e.getKey()).intValue());
/*  89 */       if (entGrabber != null && entGrabber instanceof md) {
/*     */         
/*  91 */         md grabber = (md)entGrabber;
/*  92 */         lq grabbed = world.a(((Integer)e.getValue()).intValue());
/*  93 */         if (grabbed != null) {
/*     */           
/*  95 */           if (entGrabber instanceof qr) {
/*     */             
/*  97 */             ((qr)entGrabber).aw().a(grabbed, 180.0F, 5.0F);
/*  98 */             ((qr)entGrabber).aw().a();
/*  99 */             ((qr)entGrabber).aw = entGrabber.z;
/*     */           } 
/*     */           
/* 102 */           double pX = grabber.t - 3.5D * Math.sin(Math.toRadians(grabber.z)) * Math.cos(Math.toRadians(grabber.A));
/* 103 */           double pY = grabber.u + ((grabber instanceof ayk) ? 0.0D : 1.62D) - 3.5D * Math.sin(Math.toRadians(grabber.A));
/* 104 */           double pZ = grabber.v + 3.5D * Math.cos(Math.toRadians(grabber.z)) * Math.cos(Math.toRadians(grabber.A));
/* 105 */           anz mop = EntityHelper.getEntityLook(grabber, 3.5D);
/* 106 */           if (mop != null && mop.g == null) if (world.a((mop.e == 4) ? (mop.b - 1) : ((mop.e == 5) ? (mop.b + 1) : mop.b), (mop.e == 0) ? (mop.c - 1) : ((mop.e == 1) ? (mop.c + 1) : mop.c), (mop.e == 2) ? (mop.d - 1) : ((mop.e == 3) ? (mop.d + 1) : mop.d)) == PortalGun.blockPortal.cm) {
/*     */               
/* 108 */               anq te = world.q((mop.e == 4) ? (mop.b - 1) : ((mop.e == 5) ? (mop.b + 1) : mop.b), (mop.e == 0) ? (mop.c - 1) : ((mop.e == 1) ? (mop.c + 1) : mop.c), (mop.e == 2) ? (mop.d - 1) : ((mop.e == 3) ? (mop.d + 1) : mop.d));
/* 109 */               if (te != null && te instanceof TileEntityPortalMod) {
/*     */                 
/* 111 */                 TileEntityPortalMod tep = (TileEntityPortalMod)te;
/* 112 */                 if (tep.getLink() != null) {
/*     */                   
/* 114 */                   TileEntityPortalMod tep1 = tep.top ? (tep.getLink()).tepPair : tep.getLink();
/* 115 */                   if (tep1 != null) {
/*     */                     
/* 117 */                     double dist = 3.5D - grabber.f(tep.l + tep.getXCenter(), tep.m + tep.getYCenter(), tep.n + tep.getZCenter());
/* 118 */                     pX = tep1.l + 0.5D;
/* 119 */                     pY = tep1.m + 0.5D;
/* 120 */                     pZ = tep1.n + 0.5D;
/*     */                     
/* 122 */                     if (tep1.set == 0) {
/*     */                       
/* 124 */                       pY -= dist;
/*     */                     }
/* 126 */                     else if (tep1.set == 1) {
/*     */                       
/* 128 */                       pY += dist;
/*     */                     }
/* 130 */                     else if (tep1.set == 2) {
/*     */                       
/* 132 */                       switch (tep1.type) {
/*     */ 
/*     */                         
/*     */                         case 1:
/* 136 */                           pZ += dist;
/*     */                           break;
/*     */ 
/*     */                         
/*     */                         case 2:
/* 141 */                           pX -= dist;
/*     */                           break;
/*     */ 
/*     */                         
/*     */                         case 3:
/* 146 */                           pZ -= dist;
/*     */                           break;
/*     */ 
/*     */                         
/*     */                         case 4:
/* 151 */                           pX += dist;
/*     */                           break;
/*     */                       } 
/*     */                     
/*     */                     } 
/* 156 */                     grabbed.b(pX, pY, pZ);
/*     */                   } 
/*     */                 } 
/*     */               } 
/*     */             }  
/* 161 */           grabbed.h(pX - grabbed.t, pY - (grabbed.D.e + grabbed.D.b) / 2.0D, pZ - grabbed.v);
/* 162 */           grabbed.S = 0.0F;
/* 163 */           grabbed.E = false;
/* 164 */           grabbed.am = true;
/* 165 */           grabbed.an = 5;
/* 166 */           if (grabbed instanceof EntityTurret) {
/*     */             
/* 168 */             ((EntityTurret)grabbed).updateRenderYaw(grabber.z % 360.0F);
/*     */           }
/* 170 */           else if (grabbed instanceof EntityCube) {
/*     */             
/* 172 */             EntityCube cube = (EntityCube)grabbed;
/* 173 */             cube.z = grabber.z;
/* 174 */             cube.A = 0.0F;
/* 175 */             cube.rotationChangeFactor = 0.0F;
/* 176 */             cube.rotationChangeFactor2 = 0.0F;
/*     */           }
/* 178 */           else if (grabbed instanceof portalgun.common.entity.EntityRadio) {
/*     */             
/* 180 */             grabbed.z = grabber.z - 180.0F;
/*     */           }
/* 182 */           else if (grabbed instanceof pw) {
/*     */             
/* 184 */             ((pw)grabbed).c = 2;
/*     */           } 
/*     */           
/*     */           try {
/* 188 */             if (this.isChristmas && grabbed instanceof qp && !GraviGun.proxy.tickHandlerClient.spinList.contains(grabbed))
/*     */             {
/* 190 */               GraviGun.proxy.tickHandlerClient.spinList.add((qp)grabbed);
/*     */             }
/*     */           }
/* 193 */           catch (Exception e1) {}
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 200 */     Iterator<Map.Entry> portalsIterator = this.portals.entrySet().iterator();
/* 201 */     while (portalsIterator.hasNext()) {
/*     */       
/* 203 */       Map.Entry e = portalsIterator.next();
/* 204 */       TileEntityPortalMod tep = (TileEntityPortalMod)e.getValue();
/* 205 */       if (tep != null) {
/*     */         
/* 207 */         if (tep.k.v.h != mc.g.ap || tep.k.a(tep.l, tep.m, tep.n) != PortalGun.blockPortal.cm)
/*     */         {
/* 209 */           portalsIterator.remove();
/*     */         }
/*     */         
/*     */         continue;
/*     */       } 
/* 214 */       portalsIterator.remove();
/*     */     } 
/*     */ 
/*     */     
/* 218 */     if (this.informUpdate) {
/*     */       
/* 220 */       this.informUpdate = false;
/* 221 */       mc.g.b("There is a new version of PortalGun available.");
/*     */     } 
/*     */     
/* 224 */     if (this.AFPed)
/*     */     {
/* 226 */       if (mc.g.H || !mc.g.S() || mc.g.cc.b) {
/*     */         
/* 228 */         this.AFPed = false;
/* 229 */         mc.g.b = (this.playerInput == null) ? (azt)new azu(mc.y) : this.playerInput;
/*     */       } 
/*     */     }
/*     */     
/* 233 */     if (!this.zoomComplete)
/*     */     {
/* 235 */       this.zoomTimer++;
/*     */     }
/*     */     
/* 238 */     if (this.zoom) {
/*     */       
/* 240 */       this.currentItemIsPortalGun = (mc.g.bT() != null && mc.g.bT().b() instanceof portalgun.common.item.ItemPortalGun);
/* 241 */       if (!mc.g.S() || !this.currentItemIsPortalGun) {
/*     */         
/* 243 */         this.zoom = false;
/* 244 */         this.zoomComplete = false;
/* 245 */         if (this.zoomTimer > 0)
/*     */         {
/* 247 */           this.zoomTimer = 10 - this.zoomTimer;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 252 */     if (this.clock != world.G()) {
/*     */       
/* 254 */       this.clock = world.G();
/* 255 */       if (this.potatosCooldown > 0) {
/*     */         
/* 257 */         if (this.potatosCooldown == 580)
/*     */         {
/* 259 */           mc.A.a("pg.potatos.classicalmusic", (float)mc.g.t, (float)(mc.g.u - mc.g.M), (float)mc.g.v, 0.3F, 1.0F);
/*     */         }
/* 261 */         this.potatosCooldown--;
/*     */       } 
/* 263 */       if (this.isChristmas && PortalGun.getSettings("easterEgg") == 1) {
/*     */         
/* 265 */         for (int i = this.chickens.size() - 1; i >= 0; i--) {
/*     */           
/* 267 */           oy chicken = this.chickens.get(i);
/* 268 */           if (chicken.L)
/*     */           {
/* 270 */             this.chickens.remove(i);
/*     */           }
/* 272 */           if (chicken.E || chicken.H) {
/*     */             
/* 274 */             world.a((lq)chicken, chicken.t, chicken.u, chicken.v, 0.0F, false);
/* 275 */             chicken.x();
/* 276 */             this.chickens.remove(i);
/*     */           } 
/*     */         } 
/*     */         
/* 280 */         if (this.clock % 5L == 0L) {
/*     */           
/* 282 */           double posX = mc.g.t + mc.g.aB().nextDouble() * 100.0D * (mc.g.aB().nextBoolean() ? 1.0D : -1.0D);
/* 283 */           double posY = 128.0D;
/* 284 */           double posZ = mc.g.v + mc.g.aB().nextDouble() * 100.0D * (mc.g.aB().nextBoolean() ? 1.0D : -1.0D);
/*     */           
/* 286 */           oy chick = new oy((xv)world);
/* 287 */           chick.b(posX, posY, posZ, mc.g.aB().nextFloat() * 360.0F, 0.0F);
/* 288 */           chick.ay = chick.z;
/* 289 */           chick.l = 10.0D;
/*     */           
/* 291 */           this.chickens.add(chick);
/*     */           
/* 293 */           world.d((lq)chick);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 298 */     if (mc.r == null && !this.hasScreen) {
/*     */       
/* 300 */       um currentInv = mc.g.bI.g();
/* 301 */       if (currentInv != null) {
/*     */         
/* 303 */         int currentInvDmg = currentInv.j();
/* 304 */         if (currentInv.b() instanceof portalgun.common.item.ItemPortalGun) {
/*     */           
/* 306 */           if (isPressed(PortalGun.getSettings("shootBluePortalKey")) && !this.bluePortalKeyDown)
/*     */           {
/* 308 */             if (isPressed(PortalGun.getSettings("resetPortalsKey")) && this.resetKeyDown) {
/*     */               
/* 310 */               sendKeybind(4, 1);
/* 311 */               this.hasResetPortal = true;
/*     */               
/* 313 */               mc.g.g += 50.0F;
/* 314 */               mc.A.a("pg.wpn_portal_reset_", (float)mc.g.t, (float)(mc.g.u - mc.g.M), (float)mc.g.v, 0.3F, 1.0F);
/*     */             }
/*     */             else {
/*     */               
/* 318 */               if (this.grabMap.containsKey(Integer.valueOf(mc.g.k)))
/*     */               {
/* 320 */                 mc.g.g -= 100.0F;
/*     */               }
/* 322 */               if (currentInvDmg < 5 || (currentInvDmg == 5 && !(currentInv.b() instanceof portalgun.common.item.ItemPortalGunOrange))) {
/*     */                 
/* 324 */                 anz mop = EntityHelper.getEntityLook((md)mc.g, 4.0D);
/* 325 */                 if (mop == null || mop.g == null || !(mop.g instanceof portalgun.common.entity.EntityPedestal)) {
/*     */                   
/* 327 */                   sendKeybind(1);
/* 328 */                   if (!this.grabMap.containsKey(Integer.valueOf(mc.g.k)))
/*     */                   {
/* 330 */                     mc.g.g += 100.0F;
/*     */                   }
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */           }
/* 336 */           if (isPressed(PortalGun.getSettings("shootOrangePortalKey")) && !this.orangePortalKeyDown)
/*     */           {
/* 338 */             if (isPressed(PortalGun.getSettings("resetPortalsKey")) && this.resetKeyDown) {
/*     */               
/* 340 */               sendKeybind(4, 2);
/* 341 */               this.hasResetPortal = true;
/*     */               
/* 343 */               mc.g.g += 50.0F;
/* 344 */               mc.A.a("pg.wpn_portal_reset_", (float)mc.g.t, (float)(mc.g.u - mc.g.M), (float)mc.g.v, 0.3F, 1.0F);
/*     */ 
/*     */             
/*     */             }
/* 348 */             else if (currentInvDmg < 5 || (currentInvDmg == 5 && !(currentInv.b() instanceof portalgun.common.item.ItemPortalGunBlue))) {
/*     */               
/* 350 */               anz mop = EntityHelper.getEntityLook((md)mc.g, 4.0D);
/* 351 */               if (mop == null || mop.g == null || !(mop.g instanceof portalgun.common.entity.EntityPedestal)) {
/*     */                 
/* 353 */                 sendKeybind(2);
/* 354 */                 if (!this.grabMap.containsKey(Integer.valueOf(mc.g.k)))
/*     */                 {
/* 356 */                   mc.g.g += 100.0F;
/*     */                 }
/*     */               } 
/*     */             } 
/*     */           }
/*     */           
/* 362 */           if (isPressed(PortalGun.getSettings("zoomKey")) && !this.zoomKeyDown) {
/*     */             
/* 364 */             this.zoom = !this.zoom;
/* 365 */             this.zoomComplete = false;
/* 366 */             if (this.zoomTimer > 0)
/*     */             {
/* 368 */               this.zoomTimer = 10 - this.zoomTimer;
/*     */             }
/* 370 */             if (this.zoom)
/*     */             {
/* 372 */               this.defaultSens = mc.y.c;
/*     */             }
/*     */           } 
/* 375 */           if (!isPressed(PortalGun.getSettings("resetPortalsKey")) && this.resetKeyDown) {
/*     */             
/* 377 */             if (!this.hasResetPortal) {
/*     */               
/* 379 */               sendKeybind(4, 0);
/*     */               
/* 381 */               mc.g.g += 50.0F;
/* 382 */               mc.A.a("pg.wpn_portal_reset_", (float)mc.g.t, (float)(mc.g.u - mc.g.M), (float)mc.g.v, 0.3F, 1.0F);
/*     */             } 
/* 384 */             this.hasResetPortal = false;
/*     */           } 
/*     */         } 
/*     */       } 
/* 388 */       if (isPressed(PortalGun.getSettings("grabKey")) && !this.grabKeyDown) {
/*     */         
/* 390 */         sendKeybind(5);
/* 391 */         if (!this.grabMap.containsKey(Integer.valueOf(mc.g.k)) && currentInv != null && currentInv.b() instanceof portalgun.common.item.ItemPortalGun)
/*     */         {
/* 393 */           mc.g.g += 100.0F;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 398 */     this.hasScreen = (mc.r != null);
/*     */     
/* 400 */     this.bluePortalKeyDown = isPressed(PortalGun.getSettings("shootBluePortalKey"));
/* 401 */     this.orangePortalKeyDown = isPressed(PortalGun.getSettings("shootOrangePortalKey"));
/* 402 */     this.zoomKeyDown = isPressed(PortalGun.getSettings("zoomKey"));
/*     */     
/* 404 */     this.resetKeyDown = isPressed(PortalGun.getSettings("resetPortalsKey"));
/* 405 */     this.grabKeyDown = isPressed(PortalGun.getSettings("grabKey"));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void playerTick(xv world, qx player) {}
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void preRenderTick(Minecraft mc, xv world, float renderTick) {
/* 423 */     um currentInv = mc.g.bT();
/* 424 */     if (currentInv != null)
/*     */     {
/* 426 */       if (currentInv.b() instanceof portalgun.common.item.ItemPortalGun) {
/*     */         
/* 428 */         mc.b.c();
/* 429 */         if (this.prevCurItem == mc.g.bI.c) {
/*     */ 
/*     */           
/*     */           try {
/* 433 */             ObfuscationReflectionHelper.setPrivateValue(baj.class, mc.t.c, Float.valueOf(1.0F), new String[] { "d", "equippedProgress" });
/* 434 */             ObfuscationReflectionHelper.setPrivateValue(baj.class, mc.t.c, Float.valueOf(1.0F), new String[] { "e", "prevEquippedProgress" });
/* 435 */             ObfuscationReflectionHelper.setPrivateValue(baj.class, mc.t.c, mc.g.bI.g(), new String[] { "c", "itemToRender" });
/* 436 */             ReflectionHelper.setPrivateValue(baj.class, mc.t.c, Integer.valueOf(mc.g.bI.c), new String[] { "g", "equippedItemSlot" });
/*     */           }
/* 438 */           catch (Exception e) {
/*     */             
/* 440 */             PortalGun.console("Forgot to update obfuscation!");
/* 441 */             e.printStackTrace();
/*     */           } 
/* 443 */           if (!this.currentItemIsPortalGun && PortalGun.getSettings("equipPortalGunSound") == 1)
/*     */           {
/* 445 */             mc.A.a("pg.wpn_portalgun_active_", (float)mc.g.t, (float)(mc.g.u - mc.g.M), (float)mc.g.v, 0.3F, 1.0F);
/*     */           }
/*     */         } 
/* 448 */         mc.g.bp = false;
/* 449 */         mc.g.bq = 0;
/* 450 */         mc.g.aP = 0.0F;
/*     */       } 
/*     */     }
/* 453 */     this.currentItemIsPortalGun = (currentInv != null && currentInv.b() instanceof portalgun.common.item.ItemPortalGun);
/* 454 */     if (this.prevCurItem != mc.g.bI.c) {
/*     */       
/* 456 */       if (mc.g.bI.c >= 0 && mc.g.bI.c <= 9) {
/*     */         
/*     */         try {
/*     */           
/* 460 */           if (((Float)ObfuscationReflectionHelper.getPrivateValue(baj.class, mc.t.c, new String[] { "d", "equippedProgress" })).floatValue() >= 1.0F)
/*     */           {
/* 462 */             this.prevCurItem = mc.g.bI.c;
/*     */           }
/*     */         }
/* 465 */         catch (Exception e) {
/*     */           
/* 467 */           PortalGun.console("Forgot to update obfuscation!");
/* 468 */           e.printStackTrace();
/*     */         } 
/*     */       }
/* 471 */       this.currentItemIsPortalGun = false;
/*     */     } 
/*     */     
/* 474 */     if (!this.zoomComplete) {
/*     */       
/* 476 */       if (this.zoom) {
/*     */         
/* 478 */         this.zoomValue = 1.0D + 0.4D * this.zoomTimer + 0.4D * renderTick;
/* 479 */         float defSense = this.defaultSens;
/* 480 */         mc.y.c = defSense - (float)((this.zoomValue - 1.0D) / 4.0D * 0.84D * defSense);
/* 481 */         if (this.zoomValue > 5.0D)
/*     */         {
/* 483 */           this.zoomValue = 5.0D;
/* 484 */           this.zoomComplete = true;
/* 485 */           this.zoomTimer = 0;
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 490 */         this.zoomValue = 5.0D - 0.4D * this.zoomTimer - 0.4D * renderTick;
/* 491 */         float defSense = this.defaultSens;
/* 492 */         mc.y.c = defSense - (float)((this.zoomValue - 1.0D) / 4.0D * 0.84D * defSense);
/* 493 */         if (this.zoomValue < 1.0D) {
/*     */           
/* 495 */           this.zoomValue = 1.0D;
/* 496 */           this.zoomComplete = true;
/* 497 */           this.zoomTimer = 0;
/* 498 */           mc.y.c = this.defaultSens;
/*     */         } 
/*     */       } 
/*     */       
/*     */       try {
/* 503 */         ObfuscationReflectionHelper.setPrivateValue(bac.class, mc.t, Double.valueOf(this.zoomValue), new String[] { "X", "cameraZoom" });
/*     */       }
/* 505 */       catch (Exception e) {
/*     */         
/* 507 */         PortalGun.console("Forgot to update obfuscation!");
/* 508 */         e.printStackTrace();
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderTick(Minecraft mc, xv world, float renderTick) {
/* 518 */     um currentInv = mc.g.bI.g();
/* 519 */     if (mc.r == null)
/*     */     {
/* 521 */       if (currentInv != null)
/*     */       {
/* 523 */         if (currentInv.b() instanceof portalgun.common.item.ItemPortalGun)
/*     */         {
/* 525 */           if (!this.grabMap.containsKey(Integer.valueOf(mc.g.k)))
/*     */           {
/* 527 */             updatePortalOverlay(mc, currentInv);
/*     */           }
/*     */         }
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isPressed(int key) {
/* 536 */     if (key < 0)
/*     */     {
/* 538 */       return Mouse.isButtonDown(key + 100);
/*     */     }
/* 540 */     return Keyboard.isKeyDown(key);
/*     */   }
/*     */ 
/*     */   
/*     */   public void resetOverlayMap() {
/* 545 */     this.overlayMap.put("def1", Boolean.valueOf(false));
/* 546 */     this.overlayMap.put("def2", Boolean.valueOf(false));
/* 547 */     this.overlayMap.put("coopA1", Boolean.valueOf(false));
/* 548 */     this.overlayMap.put("coopA2", Boolean.valueOf(false));
/* 549 */     this.overlayMap.put("coopB1", Boolean.valueOf(false));
/* 550 */     this.overlayMap.put("coopB2", Boolean.valueOf(false));
/* 551 */     this.overlayMap.put((Minecraft.x()).j.b + "_A1", Boolean.valueOf(false));
/* 552 */     this.overlayMap.put((Minecraft.x()).j.b + "_A1", Boolean.valueOf(false));
/* 553 */     this.overlayMap.put((Minecraft.x()).j.b + "_B1", Boolean.valueOf(false));
/* 554 */     this.overlayMap.put((Minecraft.x()).j.b + "_B1", Boolean.valueOf(false));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean getOverlayMap(String s) {
/*     */     try {
/* 561 */       return ((Boolean)this.overlayMap.get(s)).booleanValue();
/*     */     }
/* 563 */     catch (Exception e) {
/*     */       
/* 565 */       return false;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void updatePortalOverlay(Minecraft mc, um is) {
/* 571 */     boolean found1 = getOverlayMap(PortalGun.getOwnerName(is) + "1");
/* 572 */     boolean found2 = getOverlayMap(PortalGun.getOwnerName(is) + "2");
/* 573 */     if (is.j() != 5) {
/*     */       
/* 575 */       if (found1) {
/*     */         
/* 577 */         renderPortalOverlay(mc, "%blur%/portalgun/overlay/lfull.png", 0.8F, is);
/*     */       }
/*     */       else {
/*     */         
/* 581 */         renderPortalOverlay(mc, "%blur%/portalgun/overlay/lempty.png", 0.8F, is);
/*     */       } 
/* 583 */       if (found2)
/*     */       {
/* 585 */         renderPortalOverlay(mc, "%blur%/portalgun/overlay/rfull.png", 0.8F, is);
/*     */       }
/*     */       else
/*     */       {
/* 589 */         renderPortalOverlay(mc, "%blur%/portalgun/overlay/rempty.png", 0.8F, is);
/*     */       
/*     */       }
/*     */     
/*     */     }
/* 594 */     else if ((is.b() instanceof portalgun.common.item.ItemPortalGunBlue) ? found1 : found2) {
/*     */       
/* 596 */       renderPortalOverlay(mc, "%blur%/portalgun/overlay/lfull.png", 0.8F, is);
/* 597 */       renderPortalOverlay(mc, "%blur%/portalgun/overlay/rfull.png", 0.8F, is);
/*     */     }
/*     */     else {
/*     */       
/* 601 */       renderPortalOverlay(mc, "%blur%/portalgun/overlay/lempty.png", 0.8F, is);
/* 602 */       renderPortalOverlay(mc, "%blur%/portalgun/overlay/rempty.png", 0.8F, is);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void renderPortalOverlay(Minecraft mc, String file, float a, um is) {
/* 609 */     auf scaledresolution = new auf(mc.y, mc.c, mc.d);
/* 610 */     int width = scaledresolution.a();
/* 611 */     int height = scaledresolution.b();
/* 612 */     int shrink = 77;
/* 613 */     double width1 = ((width - 256) / 2) + 1.0D + shrink;
/* 614 */     double width2 = ((width - 256) / 2) + 257.0D - shrink;
/* 615 */     double height1 = ((height - 256) / 2) + 1.0D + shrink;
/* 616 */     double height2 = ((height - 256) / 2) + 257.0D - shrink;
/*     */ 
/*     */     
/* 619 */     int ll = 6666239;
/* 620 */     if (is.j() == 0) {
/*     */       
/* 622 */       if (file.startsWith("%blur%/portalgun/overlay/r"))
/*     */       {
/* 624 */         ll = 16366420;
/*     */       }
/*     */     }
/* 627 */     else if (is.j() == 5) {
/*     */       
/* 629 */       if (is.b() instanceof portalgun.common.item.ItemPortalGunOrange)
/*     */       {
/* 631 */         ll = 16366420;
/*     */       
/*     */       }
/*     */     
/*     */     }
/* 636 */     else if (file.startsWith("%blur%/portalgun/overlay/r")) {
/*     */       
/* 638 */       ll = PortalGun.getCHex(PortalGun.getOwnerName(is) + '\002');
/*     */     }
/*     */     else {
/*     */       
/* 642 */       ll = PortalGun.getCHex(PortalGun.getOwnerName(is) + '\001');
/*     */     } 
/*     */     
/* 645 */     float ff = (ll >> 16 & 0xFF) / 255.0F;
/* 646 */     float ff1 = (ll >> 8 & 0xFF) / 255.0F;
/* 647 */     float ff2 = (ll & 0xFF) / 255.0F;
/* 648 */     float ff3 = 0.5F;
/* 649 */     float ff10 = ff3 * ff;
/* 650 */     float ff13 = ff3 * ff1;
/* 651 */     float ff16 = ff3 * ff2;
/* 652 */     float ff19 = 1.8F;
/*     */     
/* 654 */     GL11.glPushMatrix();
/* 655 */     GL11.glEnable(3042);
/* 656 */     GL11.glDisable(2929);
/* 657 */     GL11.glDepthMask(false);
/* 658 */     GL11.glBlendFunc(770, 771);
/*     */     
/* 660 */     GL11.glColor4f(1.0F, 1.0F, 1.0F, a);
/* 661 */     GL11.glDisable(3008);
/* 662 */     GL11.glBindTexture(3553, mc.o.b(file));
/* 663 */     bao tessellator = bao.a;
/* 664 */     tessellator.b();
/* 665 */     tessellator.a(ff10 * ff19, ff13 * ff19, ff16 * ff19);
/* 666 */     tessellator.a(width1, height2, -90.0D, 0.0D, 1.0D);
/* 667 */     tessellator.a(width2, height2, -90.0D, 1.0D, 1.0D);
/* 668 */     tessellator.a(width2, height1, -90.0D, 1.0D, 0.0D);
/* 669 */     tessellator.a(width1, height1, -90.0D, 0.0D, 0.0D);
/* 670 */     tessellator.a();
/* 671 */     GL11.glDepthMask(true);
/* 672 */     GL11.glEnable(2929);
/* 673 */     GL11.glEnable(3008);
/* 674 */     GL11.glDisable(3042);
/* 675 */     GL11.glColor4f(1.0F, 1.0F, 1.0F, a);
/* 676 */     GL11.glPopMatrix();
/*     */   }
/*     */ 
/*     */   
/*     */   public void sendKeybind(int i) {
/* 681 */     sendKeybind(i, 0);
/*     */   }
/*     */ 
/*     */   
/*     */   public void sendKeybind(int i, int num) {
/* 686 */     ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 687 */     DataOutputStream stream = new DataOutputStream(bytes);
/*     */     
/*     */     try {
/* 690 */       stream.writeByte(i);
/* 691 */       stream.writeByte(num);
/*     */       
/* 693 */       PacketDispatcher.sendPacketToServer((eg)new da((short)PortalGun.getNetId(), (short)0, bytes.toByteArray()));
/*     */     }
/* 695 */     catch (IOException e) {
/*     */       
/* 697 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isChristmas = false;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean zoom = false;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean zoomComplete = true;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public int zoomTimer;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/* 726 */   public double zoomValue = 1.0D;
/*     */   
/* 728 */   public float defaultSens = 0.5F;
/*     */ 
/*     */   
/*     */   public int prevCurItem;
/*     */   
/* 733 */   public int potatosCooldown = 0;
/*     */   
/*     */   public long clock;
/*     */   
/* 737 */   public List chickens = new ArrayList();
/*     */   
/* 739 */   public HashMap overlayMap = new HashMap<Object, Object>();
/*     */   
/* 741 */   public HashMap grabMap = new HashMap<Object, Object>();
/*     */   
/* 743 */   public HashMap portals = new HashMap<Object, Object>();
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/core/TickHandlerClient.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */