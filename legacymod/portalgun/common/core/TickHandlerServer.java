/*     */ package portalgun.common.core;
/*     */ import amj;
/*     */ import anz;
/*     */ import bq;
/*     */ import ca;
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.ITickHandler;
/*     */ import cpw.mods.fml.common.TickType;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import dj;
/*     */ import eg;
/*     */ import in;
/*     */ import iq;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.EOFException;
/*     */ import java.io.File;
/*     */ import java.io.FileInputStream;
/*     */ import java.io.FileOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.EnumSet;
/*     */ import java.util.HashMap;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import lq;
/*     */ import md;
/*     */ import mg;
/*     */ import oz;
/*     */ import pd;
/*     */ import pe;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import qr;
/*     */ import qx;
/*     */ import qz;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class TickHandlerServer implements ITickHandler {
/*     */   public void tickEnd(EnumSet type, Object... tickData) {
/*  41 */     if (type.equals(EnumSet.of(TickType.WORLD))) {
/*     */       
/*  43 */       worldTick((xv)tickData[0]);
/*     */     }
/*  45 */     else if (type.equals(EnumSet.of(TickType.PLAYER))) {
/*     */       
/*  47 */       playerTick(((qx)tickData[0]).p, (iq)tickData[0]);
/*     */     } 
/*     */   }
/*     */   
/*     */   public void tickStart(EnumSet type, Object... tickData) {}
/*     */   
/*     */   public EnumSet ticks() {
/*  54 */     return EnumSet.of(TickType.WORLD, TickType.PLAYER);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getLabel() {
/*  60 */     return "TickHandlerServerPortalGun";
/*     */   }
/*     */ 
/*     */   
/*     */   public void worldTick(xv world) {
/*  65 */     for (int i = 0; i < world.e.size(); i++) {
/*     */       
/*  67 */       lq ent = world.e.get(i);
/*  68 */       if (ent instanceof qr)
/*     */       {
/*  70 */         zombieTick(world, (qr)ent);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void zombieTick(xv world, qr zombie) {
/*  77 */     boolean currentItemIsPortalGun = (zombie.bD() != null && zombie.bD().b() instanceof portalgun.common.item.ItemPortalGun);
/*  78 */     if (currentItemIsPortalGun)
/*     */     {
/*  80 */       if (zombie.aB().nextFloat() < 0.008F)
/*     */       {
/*  82 */         if (zombie.aB().nextFloat() < 0.4F) {
/*     */           
/*  84 */           lq grabbed = PortalGun.proxy.tickHandlerServer.getGrabbed((md)zombie);
/*  85 */           if (grabbed != null)
/*     */           {
/*  87 */             zombie.p.a((lq)zombie, "pg.object_use_stop_", 0.3F, 1.0F);
/*     */           }
/*     */           else
/*     */           {
/*  91 */             EntityHelper.tryGrab((md)zombie, true);
/*     */           }
/*     */         
/*     */         } else {
/*     */           
/*  96 */           zombie.z += 5.0F * zombie.aB().nextFloat() * (zombie.aB().nextBoolean() ? 1.0F : -1.0F);
/*  97 */           zombie.A += 20.0F * zombie.aB().nextFloat() * (zombie.aB().nextBoolean() ? 1.0F : -1.0F);
/*  98 */           EntityHelper.shootPortal((md)zombie, zombie.bD(), zombie.aB().nextInt(2) + 1);
/*     */         } 
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void playerTick(xv world, iq player) {
/* 106 */     if ((FMLCommonHandler.instance().getMinecraftServerInstance().ad()).b.size() > 0 && player == (FMLCommonHandler.instance().getMinecraftServerInstance().ad()).b.get(0)) {
/*     */       
/* 108 */       for (Map.Entry e : this.grabMap.entrySet())
/*     */       {
/* 110 */         updateGrabbing(((md)e.getKey()).p, (md)e.getKey(), (lq)e.getValue());
/*     */       }
/* 112 */       Iterator<Map.Entry> moonPortalsIterator = this.moonPortals.entrySet().iterator();
/* 113 */       while (moonPortalsIterator.hasNext()) {
/*     */         
/* 115 */         Map.Entry e = moonPortalsIterator.next();
/* 116 */         e.setValue(Integer.valueOf(((Integer)e.getValue()).intValue() + 1));
/* 117 */         if (((Integer)e.getValue()).intValue() > 60) {
/*     */           
/* 119 */           PortalGun.addPortalToList((TileEntityPortalMod)e.getKey());
/* 120 */           ((TileEntityPortalMod)e.getKey()).findLink();
/* 121 */           moonPortalsIterator.remove();
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 126 */     int singleSlotBlue = -1;
/* 127 */     int singleSlotOrange = -1;
/*     */     
/* 129 */     if (PortalGun.getSettings("autoMergeGuns") == 1) {
/*     */       
/* 131 */       for (int i1 = 0; i1 < player.bI.a.length; i1++) {
/*     */         
/* 133 */         um is2 = player.bI.a[i1];
/* 134 */         if (is2 != null)
/*     */         {
/* 136 */           if (is2.c == PortalGun.itemPGBlue.cg && is2.j() == 5) {
/*     */             
/* 138 */             if (singleSlotBlue == -1)
/*     */             {
/* 140 */               singleSlotBlue = i1;
/*     */             }
/*     */           }
/* 143 */           else if (is2.c == PortalGun.itemPGOrange.cg && is2.j() == 5) {
/*     */             
/* 145 */             if (singleSlotOrange == -1)
/*     */             {
/* 147 */               singleSlotOrange = i1;
/*     */             }
/*     */           } 
/*     */         }
/*     */       } 
/* 152 */       if (singleSlotBlue != -1 && singleSlotOrange != -1) {
/*     */         
/* 154 */         um is = new um(PortalGun.itemPGBlue, 1, 0);
/* 155 */         is.d(player.bI.a[(singleSlotBlue < singleSlotOrange) ? singleSlotBlue : singleSlotOrange].p());
/* 156 */         player.bI.a[(singleSlotBlue < singleSlotOrange) ? singleSlotBlue : singleSlotOrange] = is;
/* 157 */         player.bI.a[(singleSlotBlue < singleSlotOrange) ? singleSlotOrange : singleSlotBlue] = null;
/*     */       } 
/*     */     } 
/*     */     
/* 161 */     if (PortalGun.getSettings("potatosSpeech") == 1) {
/*     */       
/* 163 */       um is = player.bT();
/* 164 */       boolean holdingPotatogun = (is != null && is.b() instanceof portalgun.common.item.ItemPortalGun && is.j() == 4);
/* 165 */       boolean holdingPotatOS = (is != null && is.b() instanceof portalgun.common.item.ItemPotato);
/* 166 */       int[] prog = getProgression((qx)player);
/* 167 */       if (prog[0] <= 3) {
/*     */         
/* 169 */         if (prog[0] <= 0 || prog[0] == 2) {
/*     */           
/* 171 */           if (holdingPotatogun && prog[1] < 20)
/*     */           {
/* 173 */             prog[0] = 2;
/*     */           }
/* 175 */           if (holdingPotatogun || holdingPotatOS) {
/*     */             
/* 177 */             prog[1] = prog[1] + 1;
/* 178 */             if (prog[1] == 20)
/*     */             {
/* 180 */               world.a((lq)player, "pg.potatos.introa", 0.15F, 1.0F);
/*     */             }
/* 182 */             if (prog[1] == 50)
/*     */             {
/* 184 */               world.a((lq)player, "pg.potatos.introb", 0.15F, 1.0F);
/*     */             }
/* 186 */             if (prog[1] == 105)
/*     */             {
/* 188 */               world.a((lq)player, "pg.potatos.introc", 0.15F, 1.0F);
/*     */             }
/* 190 */             if ((holdingPotatOS && prog[1] > 110) || (holdingPotatogun && prog[1] > 510))
/*     */             {
/* 192 */               prog[0] = holdingPotatOS ? 1 : 3;
/* 193 */               prog[1] = 0;
/*     */             }
/*     */           
/*     */           } 
/* 197 */         } else if (holdingPotatogun) {
/*     */           
/* 199 */           if (prog[0] == 1) {
/*     */             
/* 201 */             prog[1] = prog[1] + 1;
/* 202 */             if (prog[1] == 1)
/*     */             {
/* 204 */               world.a((lq)player, "pg.potatos.stabbed", 0.15F, 1.0F);
/*     */             }
/* 206 */             if (prog[1] > 500)
/*     */             {
/* 208 */               prog[0] = 3;
/* 209 */               prog[1] = 0;
/*     */             }
/*     */           
/* 212 */           } else if (prog[0] == 3) {
/*     */             
/* 214 */             prog[1] = prog[1] + 1;
/* 215 */             if (prog[1] == 1)
/*     */             {
/* 217 */               world.a((lq)player, "pg.potatos.wakeup", 0.15F, 1.0F);
/*     */             }
/* 219 */             if (prog[1] > 200)
/*     */             {
/* 221 */               prog[0] = 4;
/* 222 */               prog[1] = 0;
/*     */             }
/*     */           
/*     */           } 
/*     */         } 
/* 227 */       } else if (holdingPotatogun) {
/*     */         
/* 229 */         if (prog[0] == 4) {
/*     */           
/* 231 */           if (prog[1] == 0) {
/*     */             
/* 233 */             anz mop = EntityHelper.getEntityLook((md)player, 15.0D);
/* 234 */             if (mop != null)
/*     */             {
/* 236 */               if (mop.g != null) {
/*     */                 
/* 238 */                 if (mop.g != this.lastSeenEntity.get(player.bQ))
/*     */                 {
/* 240 */                   if (mop.g instanceof oy) {
/*     */                     
/* 242 */                     world.a((lq)player, "pg.potatos.see_chicken", 0.15F, 1.0F);
/* 243 */                     this.lastSeenEntity.put(player.bQ, mop.g);
/* 244 */                     prog[1] = prog[1] + 1;
/*     */                   }
/* 246 */                   else if (mop.g.d((lq)player) <= 10.0D && mop.g instanceof mg) {
/*     */                     
/* 248 */                     mg painting = (mg)mop.g;
/* 249 */                     if (painting.e.B.equalsIgnoreCase("Fighters") || painting.e.B.equalsIgnoreCase("Pointer") || painting.e.B.equalsIgnoreCase("Pigscene"))
/*     */                     {
/* 251 */                       this.lastSeenEntity.put(player.bQ, mop.g);
/* 252 */                       prog[0] = 7;
/*     */                     }
/*     */                   
/*     */                   } 
/*     */                 }
/*     */               } else {
/*     */                 
/* 259 */                 int blockID = player.p.a(mop.b, mop.c, mop.d);
/* 260 */                 double dist = player.f(mop.b, mop.c, mop.d);
/* 261 */                 if (blockID == amj.av.cm && dist <= 10.0D) {
/*     */                   
/* 263 */                   if (!(this.lastSeenEntity.get(player.bQ) instanceof oz))
/*     */                   {
/* 265 */                     world.a((lq)player, "pg.potatos.see_mobspawner", 0.15F, 1.0F);
/* 266 */                     this.lastSeenEntity.put(player.bQ, new oz(player.p));
/* 267 */                     prog[1] = prog[1] + 1;
/*     */                   }
/*     */                 
/* 270 */                 } else if ((blockID == amj.aU.cm || blockID == amj.ci.cm) && dist <= 5.0D) {
/*     */                   
/* 272 */                   world.a((lq)player, "pg.potatos.pressbutton", 0.15F, 1.0F);
/* 273 */                   prog[1] = PortalGun.getSettings("potatosSpeechCooldown") * 8 / 9 + player.aB().nextInt(60);
/*     */                 }
/* 275 */                 else if (blockID == amj.bj.cm && dist <= 5.0D) {
/*     */                   
/* 277 */                   if (!(this.lastSeenEntity.get(player.bQ) instanceof qz)) {
/*     */                     
/* 279 */                     world.a((lq)player, "pg.potatos.cake", 0.15F, 1.0F);
/* 280 */                     this.lastSeenEntity.put(player.bQ, new qz(player.p));
/* 281 */                     prog[1] = prog[1] + 1;
/*     */                   } 
/*     */                 } 
/*     */               } 
/*     */             }
/* 286 */             if (player.aU() < 6) {
/*     */               
/* 288 */               if (!(this.lastSeenEntity.get(player.bQ) instanceof pd))
/*     */               {
/* 290 */                 prog[0] = 6;
/*     */               }
/*     */             }
/* 293 */             else if (player.aB().nextFloat() < 2.5E-5F) {
/*     */               
/* 295 */               if (!(this.lastSeenEntity.get(player.bQ) instanceof pe))
/*     */               {
/* 297 */                 world.a((lq)player, "pg.potatos.paradox", 0.15F, 1.0F);
/* 298 */                 this.lastSeenEntity.put(player.bQ, new pe(player.p));
/* 299 */                 prog[1] = prog[1] + 1;
/*     */               }
/*     */             
/*     */             } 
/*     */           } else {
/*     */             
/* 305 */             prog[1] = prog[1] + 1;
/* 306 */             if (prog[1] > PortalGun.getSettings("potatosSpeechCooldown"))
/*     */             {
/*     */               
/* 309 */               prog[1] = 0;
/*     */             }
/*     */           }
/*     */         
/* 313 */         } else if (prog[0] == 5) {
/*     */ 
/*     */           
/* 316 */           prog[1] = prog[1] + 1;
/* 317 */           if (prog[1] == 5)
/*     */           {
/* 319 */             world.a((lq)player, "pg.potatos.slowclap", 0.15F, 1.0F);
/*     */           }
/* 321 */           if (prog[1] >= 65)
/*     */           {
/* 323 */             if (!getHasFallen((qx)player)) {
/*     */               
/* 325 */               world.a((lq)player, "pg.potatos.slowclapa", 0.15F, 1.0F);
/* 326 */               this.hasFallen.put(player.bQ, Boolean.valueOf(true));
/*     */             }
/* 328 */             else if (player.S()) {
/*     */               
/* 330 */               world.a((lq)player, "pg.potatos.slowclapb", 0.15F, 1.0F);
/*     */             }
/*     */             else {
/*     */               
/* 334 */               world.a((lq)player, "pg.potatos.insult", 0.15F, 1.0F);
/*     */             } 
/* 336 */             prog[0] = 4;
/* 337 */             prog[1] = PortalGun.getSettings("potatosSpeechCooldown") * 6 / 9 + player.aB().nextInt(60);
/*     */           }
/*     */         
/* 340 */         } else if (prog[0] == 6) {
/*     */ 
/*     */           
/* 343 */           prog[1] = prog[1] + 1;
/* 344 */           if (prog[1] == 5)
/*     */           {
/* 346 */             world.a((lq)player, "pg.potatos.dying", 0.15F, 1.0F);
/* 347 */             this.lastSeenEntity.put(player.bQ, new pd(player.p));
/*     */           }
/* 349 */           else if (prog[1] >= 90)
/*     */           {
/* 351 */             anz mop = EntityHelper.getEntityLook((md)player, 15.0D);
/* 352 */             if (mop != null && mop.g != null && mop.g instanceof qc)
/*     */             {
/* 354 */               world.a((lq)player, "pg.potatos.dying_seecreeper", 0.15F, 1.0F);
/*     */             }
/* 356 */             prog[0] = 4;
/*     */           }
/*     */         
/* 359 */         } else if (prog[0] == 7) {
/*     */ 
/*     */           
/* 362 */           prog[1] = prog[1] + 1;
/* 363 */           anz mop = null;
/* 364 */           if (prog[1] == 5) {
/*     */             
/* 366 */             world.a((lq)player, "pg.potatos.pic_gosee", 0.15F, 1.0F);
/*     */           }
/* 368 */           else if (prog[1] == 105) {
/*     */             
/* 370 */             mop = EntityHelper.getEntityLook((md)player, 10.0D);
/* 371 */             if (mop != null && mop.g != null && mop.g == this.lastSeenEntity.get(player.bQ)) {
/*     */               
/* 373 */               prog[1] = 205;
/*     */             }
/*     */             else {
/*     */               
/* 377 */               world.a((lq)player, "pg.potatos.pic_nowait", 0.15F, 1.0F);
/*     */             } 
/*     */           } 
/* 380 */           if (prog[1] == 205)
/*     */           {
/* 382 */             if (mop == null)
/*     */             {
/* 384 */               mop = EntityHelper.getEntityLook((md)player, 10.0D);
/*     */             }
/* 386 */             if (mop != null && mop.g != null && mop.g == this.lastSeenEntity.get(player.bQ))
/*     */             {
/* 388 */               world.a((lq)player, "pg.potatos.pic_see", 0.15F, 1.0F);
/*     */             }
/* 390 */             prog[0] = 4;
/*     */           }
/*     */         
/*     */         } 
/* 394 */       } else if (prog[0] > 4) {
/*     */         
/* 396 */         prog[0] = 4;
/*     */       } 
/*     */     } 
/*     */   }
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
/*     */   public void updateGrabbing(xv world, md ent, lq grabbed) {
/*     */     // Byte code:
/*     */     //   0: aload_2
/*     */     //   1: instanceof qx
/*     */     //   4: ifeq -> 41
/*     */     //   7: aload_2
/*     */     //   8: checkcast qx
/*     */     //   11: invokevirtual bT : ()Lum;
/*     */     //   14: ifnull -> 37
/*     */     //   17: aload_2
/*     */     //   18: checkcast qx
/*     */     //   21: invokevirtual bT : ()Lum;
/*     */     //   24: invokevirtual b : ()Luk;
/*     */     //   27: instanceof portalgun/common/item/ItemPortalGun
/*     */     //   30: ifeq -> 37
/*     */     //   33: iconst_1
/*     */     //   34: goto -> 72
/*     */     //   37: iconst_0
/*     */     //   38: goto -> 72
/*     */     //   41: aload_2
/*     */     //   42: checkcast qr
/*     */     //   45: invokevirtual bD : ()Lum;
/*     */     //   48: ifnull -> 71
/*     */     //   51: aload_2
/*     */     //   52: checkcast qr
/*     */     //   55: invokevirtual bD : ()Lum;
/*     */     //   58: invokevirtual b : ()Luk;
/*     */     //   61: instanceof portalgun/common/item/ItemPortalGun
/*     */     //   64: ifeq -> 71
/*     */     //   67: iconst_1
/*     */     //   68: goto -> 72
/*     */     //   71: iconst_0
/*     */     //   72: istore #4
/*     */     //   74: iconst_0
/*     */     //   75: istore #5
/*     */     //   77: ldc 'gravigun.common.item.ItemGraviGun'
/*     */     //   79: invokestatic forName : (Ljava/lang/String;)Ljava/lang/Class;
/*     */     //   82: astore #6
/*     */     //   84: aload_2
/*     */     //   85: instanceof qx
/*     */     //   88: ifeq -> 127
/*     */     //   91: aload_2
/*     */     //   92: checkcast qx
/*     */     //   95: invokevirtual bT : ()Lum;
/*     */     //   98: ifnull -> 123
/*     */     //   101: aload #6
/*     */     //   103: aload_2
/*     */     //   104: checkcast qx
/*     */     //   107: invokevirtual bT : ()Lum;
/*     */     //   110: invokevirtual b : ()Luk;
/*     */     //   113: invokevirtual isInstance : (Ljava/lang/Object;)Z
/*     */     //   116: ifeq -> 123
/*     */     //   119: iconst_1
/*     */     //   120: goto -> 160
/*     */     //   123: iconst_0
/*     */     //   124: goto -> 160
/*     */     //   127: aload_2
/*     */     //   128: checkcast qr
/*     */     //   131: invokevirtual bD : ()Lum;
/*     */     //   134: ifnull -> 159
/*     */     //   137: aload #6
/*     */     //   139: aload_2
/*     */     //   140: checkcast qr
/*     */     //   143: invokevirtual bD : ()Lum;
/*     */     //   146: invokevirtual b : ()Luk;
/*     */     //   149: invokevirtual isInstance : (Ljava/lang/Object;)Z
/*     */     //   152: ifeq -> 159
/*     */     //   155: iconst_1
/*     */     //   156: goto -> 160
/*     */     //   159: iconst_0
/*     */     //   160: istore #5
/*     */     //   162: goto -> 167
/*     */     //   165: astore #6
/*     */     //   167: iload #5
/*     */     //   169: ifeq -> 187
/*     */     //   172: getstatic gravigun/common/GraviGun.proxy : Lgravigun/common/core/CommonProxy;
/*     */     //   175: getfield tickHandlerServer : Lgravigun/common/core/TickHandlerServer;
/*     */     //   178: aload_1
/*     */     //   179: aload_2
/*     */     //   180: aload_3
/*     */     //   181: invokevirtual updateGrabbing : (Lxv;Lmd;Llq;)V
/*     */     //   184: goto -> 1234
/*     */     //   187: aload_3
/*     */     //   188: ifnull -> 1234
/*     */     //   191: aload_3
/*     */     //   192: getfield L : Z
/*     */     //   195: ifne -> 243
/*     */     //   198: aload_3
/*     */     //   199: aload_2
/*     */     //   200: getfield o : Llq;
/*     */     //   203: if_acmpeq -> 243
/*     */     //   206: iload #4
/*     */     //   208: ifne -> 225
/*     */     //   211: aload_3
/*     */     //   212: instanceof portalgun/common/entity/EntityCube
/*     */     //   215: ifne -> 225
/*     */     //   218: aload_3
/*     */     //   219: instanceof portalgun/common/entity/EntityRadio
/*     */     //   222: ifeq -> 243
/*     */     //   225: aload_2
/*     */     //   226: invokevirtual S : ()Z
/*     */     //   229: ifeq -> 243
/*     */     //   232: aload_2
/*     */     //   233: getfield ap : I
/*     */     //   236: aload_3
/*     */     //   237: getfield ap : I
/*     */     //   240: if_icmpeq -> 267
/*     */     //   243: aload_0
/*     */     //   244: aload_2
/*     */     //   245: aconst_null
/*     */     //   246: invokevirtual setGrabbed : (Lmd;Llq;)V
/*     */     //   249: iload #4
/*     */     //   251: ifeq -> 1234
/*     */     //   254: aload_1
/*     */     //   255: aload_2
/*     */     //   256: ldc 'pg.object_use_stop_'
/*     */     //   258: ldc 0.3
/*     */     //   260: fconst_1
/*     */     //   261: invokevirtual a : (Llq;Ljava/lang/String;FF)V
/*     */     //   264: goto -> 1234
/*     */     //   267: aload_2
/*     */     //   268: getfield t : D
/*     */     //   271: ldc2_w 3.5
/*     */     //   274: aload_2
/*     */     //   275: getfield z : F
/*     */     //   278: f2d
/*     */     //   279: invokestatic toRadians : (D)D
/*     */     //   282: invokestatic sin : (D)D
/*     */     //   285: dmul
/*     */     //   286: aload_2
/*     */     //   287: getfield A : F
/*     */     //   290: f2d
/*     */     //   291: invokestatic toRadians : (D)D
/*     */     //   294: invokestatic cos : (D)D
/*     */     //   297: dmul
/*     */     //   298: dsub
/*     */     //   299: dstore #6
/*     */     //   301: aload_2
/*     */     //   302: getfield u : D
/*     */     //   305: aload_2
/*     */     //   306: invokevirtual e : ()F
/*     */     //   309: f2d
/*     */     //   310: dadd
/*     */     //   311: ldc2_w 3.5
/*     */     //   314: aload_2
/*     */     //   315: getfield A : F
/*     */     //   318: f2d
/*     */     //   319: invokestatic toRadians : (D)D
/*     */     //   322: invokestatic sin : (D)D
/*     */     //   325: dmul
/*     */     //   326: dsub
/*     */     //   327: dstore #8
/*     */     //   329: aload_2
/*     */     //   330: getfield v : D
/*     */     //   333: ldc2_w 3.5
/*     */     //   336: aload_2
/*     */     //   337: getfield z : F
/*     */     //   340: f2d
/*     */     //   341: invokestatic toRadians : (D)D
/*     */     //   344: invokestatic cos : (D)D
/*     */     //   347: dmul
/*     */     //   348: aload_2
/*     */     //   349: getfield A : F
/*     */     //   352: f2d
/*     */     //   353: invokestatic toRadians : (D)D
/*     */     //   356: invokestatic cos : (D)D
/*     */     //   359: dmul
/*     */     //   360: dadd
/*     */     //   361: dstore #10
/*     */     //   363: aload_2
/*     */     //   364: ldc2_w 3.5
/*     */     //   367: iconst_1
/*     */     //   368: invokestatic getEntityLook : (Lmd;DZ)Lanz;
/*     */     //   371: astore #12
/*     */     //   373: aload #12
/*     */     //   375: ifnull -> 934
/*     */     //   378: aload #12
/*     */     //   380: getfield g : Llq;
/*     */     //   383: ifnonnull -> 934
/*     */     //   386: aload_1
/*     */     //   387: aload #12
/*     */     //   389: getfield e : I
/*     */     //   392: iconst_4
/*     */     //   393: if_icmpne -> 406
/*     */     //   396: aload #12
/*     */     //   398: getfield b : I
/*     */     //   401: iconst_1
/*     */     //   402: isub
/*     */     //   403: goto -> 430
/*     */     //   406: aload #12
/*     */     //   408: getfield e : I
/*     */     //   411: iconst_5
/*     */     //   412: if_icmpne -> 425
/*     */     //   415: aload #12
/*     */     //   417: getfield b : I
/*     */     //   420: iconst_1
/*     */     //   421: iadd
/*     */     //   422: goto -> 430
/*     */     //   425: aload #12
/*     */     //   427: getfield b : I
/*     */     //   430: aload #12
/*     */     //   432: getfield e : I
/*     */     //   435: ifne -> 448
/*     */     //   438: aload #12
/*     */     //   440: getfield c : I
/*     */     //   443: iconst_1
/*     */     //   444: isub
/*     */     //   445: goto -> 472
/*     */     //   448: aload #12
/*     */     //   450: getfield e : I
/*     */     //   453: iconst_1
/*     */     //   454: if_icmpne -> 467
/*     */     //   457: aload #12
/*     */     //   459: getfield c : I
/*     */     //   462: iconst_1
/*     */     //   463: iadd
/*     */     //   464: goto -> 472
/*     */     //   467: aload #12
/*     */     //   469: getfield c : I
/*     */     //   472: aload #12
/*     */     //   474: getfield e : I
/*     */     //   477: iconst_2
/*     */     //   478: if_icmpne -> 491
/*     */     //   481: aload #12
/*     */     //   483: getfield d : I
/*     */     //   486: iconst_1
/*     */     //   487: isub
/*     */     //   488: goto -> 515
/*     */     //   491: aload #12
/*     */     //   493: getfield e : I
/*     */     //   496: iconst_3
/*     */     //   497: if_icmpne -> 510
/*     */     //   500: aload #12
/*     */     //   502: getfield d : I
/*     */     //   505: iconst_1
/*     */     //   506: iadd
/*     */     //   507: goto -> 515
/*     */     //   510: aload #12
/*     */     //   512: getfield d : I
/*     */     //   515: invokevirtual a : (III)I
/*     */     //   518: getstatic portalgun/common/PortalGun.blockPortal : Lamj;
/*     */     //   521: getfield cm : I
/*     */     //   524: if_icmpne -> 934
/*     */     //   527: aload_1
/*     */     //   528: aload #12
/*     */     //   530: getfield e : I
/*     */     //   533: iconst_4
/*     */     //   534: if_icmpne -> 547
/*     */     //   537: aload #12
/*     */     //   539: getfield b : I
/*     */     //   542: iconst_1
/*     */     //   543: isub
/*     */     //   544: goto -> 571
/*     */     //   547: aload #12
/*     */     //   549: getfield e : I
/*     */     //   552: iconst_5
/*     */     //   553: if_icmpne -> 566
/*     */     //   556: aload #12
/*     */     //   558: getfield b : I
/*     */     //   561: iconst_1
/*     */     //   562: iadd
/*     */     //   563: goto -> 571
/*     */     //   566: aload #12
/*     */     //   568: getfield b : I
/*     */     //   571: aload #12
/*     */     //   573: getfield e : I
/*     */     //   576: ifne -> 589
/*     */     //   579: aload #12
/*     */     //   581: getfield c : I
/*     */     //   584: iconst_1
/*     */     //   585: isub
/*     */     //   586: goto -> 613
/*     */     //   589: aload #12
/*     */     //   591: getfield e : I
/*     */     //   594: iconst_1
/*     */     //   595: if_icmpne -> 608
/*     */     //   598: aload #12
/*     */     //   600: getfield c : I
/*     */     //   603: iconst_1
/*     */     //   604: iadd
/*     */     //   605: goto -> 613
/*     */     //   608: aload #12
/*     */     //   610: getfield c : I
/*     */     //   613: aload #12
/*     */     //   615: getfield e : I
/*     */     //   618: iconst_2
/*     */     //   619: if_icmpne -> 632
/*     */     //   622: aload #12
/*     */     //   624: getfield d : I
/*     */     //   627: iconst_1
/*     */     //   628: isub
/*     */     //   629: goto -> 656
/*     */     //   632: aload #12
/*     */     //   634: getfield e : I
/*     */     //   637: iconst_3
/*     */     //   638: if_icmpne -> 651
/*     */     //   641: aload #12
/*     */     //   643: getfield d : I
/*     */     //   646: iconst_1
/*     */     //   647: iadd
/*     */     //   648: goto -> 656
/*     */     //   651: aload #12
/*     */     //   653: getfield d : I
/*     */     //   656: invokevirtual q : (III)Lanq;
/*     */     //   659: astore #13
/*     */     //   661: aload #13
/*     */     //   663: ifnull -> 931
/*     */     //   666: aload #13
/*     */     //   668: instanceof portalgun/common/tileentity/TileEntityPortalMod
/*     */     //   671: ifeq -> 931
/*     */     //   674: aload #13
/*     */     //   676: checkcast portalgun/common/tileentity/TileEntityPortalMod
/*     */     //   679: astore #14
/*     */     //   681: aload #14
/*     */     //   683: invokevirtual getLink : ()Lportalgun/common/tileentity/TileEntityPortalMod;
/*     */     //   686: ifnull -> 931
/*     */     //   689: aload #14
/*     */     //   691: getfield top : Z
/*     */     //   694: ifeq -> 708
/*     */     //   697: aload #14
/*     */     //   699: invokevirtual getLink : ()Lportalgun/common/tileentity/TileEntityPortalMod;
/*     */     //   702: getfield tepPair : Lportalgun/common/tileentity/TileEntityPortalMod;
/*     */     //   705: goto -> 713
/*     */     //   708: aload #14
/*     */     //   710: invokevirtual getLink : ()Lportalgun/common/tileentity/TileEntityPortalMod;
/*     */     //   713: astore #15
/*     */     //   715: aload #15
/*     */     //   717: ifnull -> 931
/*     */     //   720: ldc2_w 3.5
/*     */     //   723: aload_2
/*     */     //   724: aload #14
/*     */     //   726: getfield l : I
/*     */     //   729: i2d
/*     */     //   730: aload #14
/*     */     //   732: invokevirtual getXCenter : ()D
/*     */     //   735: dadd
/*     */     //   736: aload #14
/*     */     //   738: getfield m : I
/*     */     //   741: i2d
/*     */     //   742: aload #14
/*     */     //   744: invokevirtual getYCenter : ()D
/*     */     //   747: dadd
/*     */     //   748: aload #14
/*     */     //   750: getfield n : I
/*     */     //   753: i2d
/*     */     //   754: aload #14
/*     */     //   756: invokevirtual getZCenter : ()D
/*     */     //   759: dadd
/*     */     //   760: invokevirtual f : (DDD)D
/*     */     //   763: dsub
/*     */     //   764: dstore #16
/*     */     //   766: aload #15
/*     */     //   768: getfield l : I
/*     */     //   771: i2d
/*     */     //   772: ldc2_w 0.5
/*     */     //   775: dadd
/*     */     //   776: dstore #6
/*     */     //   778: aload #15
/*     */     //   780: getfield m : I
/*     */     //   783: i2d
/*     */     //   784: ldc2_w 0.5
/*     */     //   787: dadd
/*     */     //   788: dstore #8
/*     */     //   790: aload #15
/*     */     //   792: getfield n : I
/*     */     //   795: i2d
/*     */     //   796: ldc2_w 0.5
/*     */     //   799: dadd
/*     */     //   800: dstore #10
/*     */     //   802: aload #15
/*     */     //   804: getfield set : I
/*     */     //   807: ifne -> 820
/*     */     //   810: dload #8
/*     */     //   812: dload #16
/*     */     //   814: dsub
/*     */     //   815: dstore #8
/*     */     //   817: goto -> 921
/*     */     //   820: aload #15
/*     */     //   822: getfield set : I
/*     */     //   825: iconst_1
/*     */     //   826: if_icmpne -> 839
/*     */     //   829: dload #8
/*     */     //   831: dload #16
/*     */     //   833: dadd
/*     */     //   834: dstore #8
/*     */     //   836: goto -> 921
/*     */     //   839: aload #15
/*     */     //   841: getfield set : I
/*     */     //   844: iconst_2
/*     */     //   845: if_icmpne -> 921
/*     */     //   848: aload #15
/*     */     //   850: getfield type : I
/*     */     //   853: tableswitch default -> 921, 1 -> 884, 2 -> 894, 3 -> 904, 4 -> 914
/*     */     //   884: dload #10
/*     */     //   886: dload #16
/*     */     //   888: dadd
/*     */     //   889: dstore #10
/*     */     //   891: goto -> 921
/*     */     //   894: dload #6
/*     */     //   896: dload #16
/*     */     //   898: dsub
/*     */     //   899: dstore #6
/*     */     //   901: goto -> 921
/*     */     //   904: dload #10
/*     */     //   906: dload #16
/*     */     //   908: dsub
/*     */     //   909: dstore #10
/*     */     //   911: goto -> 921
/*     */     //   914: dload #6
/*     */     //   916: dload #16
/*     */     //   918: dadd
/*     */     //   919: dstore #6
/*     */     //   921: aload_3
/*     */     //   922: dload #6
/*     */     //   924: dload #8
/*     */     //   926: dload #10
/*     */     //   928: invokevirtual b : (DDD)V
/*     */     //   931: goto -> 1039
/*     */     //   934: aload_3
/*     */     //   935: dload #6
/*     */     //   937: dload #8
/*     */     //   939: dload #10
/*     */     //   941: invokevirtual f : (DDD)D
/*     */     //   944: ldc2_w 4.0
/*     */     //   947: dcmpl
/*     */     //   948: ifle -> 1039
/*     */     //   951: aload_3
/*     */     //   952: instanceof qd
/*     */     //   955: ifeq -> 999
/*     */     //   958: aload_3
/*     */     //   959: dload #6
/*     */     //   961: dload #8
/*     */     //   963: dload #10
/*     */     //   965: invokevirtual f : (DDD)D
/*     */     //   968: ldc2_w 6.0
/*     */     //   971: dcmpl
/*     */     //   972: ifle -> 999
/*     */     //   975: aload_0
/*     */     //   976: aload_2
/*     */     //   977: aconst_null
/*     */     //   978: invokevirtual setGrabbed : (Lmd;Llq;)V
/*     */     //   981: iload #4
/*     */     //   983: ifeq -> 1039
/*     */     //   986: aload_1
/*     */     //   987: aload_2
/*     */     //   988: ldc 'pg.object_use_stop_'
/*     */     //   990: ldc 0.3
/*     */     //   992: fconst_1
/*     */     //   993: invokevirtual a : (Llq;Ljava/lang/String;FF)V
/*     */     //   996: goto -> 1039
/*     */     //   999: aload_3
/*     */     //   1000: aload_2
/*     */     //   1001: getfield t : D
/*     */     //   1004: putfield q : D
/*     */     //   1007: aload_3
/*     */     //   1008: aload_2
/*     */     //   1009: getfield u : D
/*     */     //   1012: putfield r : D
/*     */     //   1015: aload_3
/*     */     //   1016: aload_2
/*     */     //   1017: getfield v : D
/*     */     //   1020: putfield s : D
/*     */     //   1023: aload_3
/*     */     //   1024: aload_2
/*     */     //   1025: getfield t : D
/*     */     //   1028: aload_2
/*     */     //   1029: getfield u : D
/*     */     //   1032: aload_2
/*     */     //   1033: getfield v : D
/*     */     //   1036: invokevirtual b : (DDD)V
/*     */     //   1039: aload_3
/*     */     //   1040: instanceof rb
/*     */     //   1043: ifeq -> 1070
/*     */     //   1046: aload_3
/*     */     //   1047: checkcast rb
/*     */     //   1050: astore #13
/*     */     //   1052: aload #13
/*     */     //   1054: dconst_0
/*     */     //   1055: putfield b : D
/*     */     //   1058: aload #13
/*     */     //   1060: dconst_0
/*     */     //   1061: putfield c : D
/*     */     //   1064: aload #13
/*     */     //   1066: dconst_0
/*     */     //   1067: putfield d : D
/*     */     //   1070: aload_0
/*     */     //   1071: aload_3
/*     */     //   1072: dload #6
/*     */     //   1074: aload_3
/*     */     //   1075: getfield t : D
/*     */     //   1078: dsub
/*     */     //   1079: dload #8
/*     */     //   1081: aload_3
/*     */     //   1082: getfield D : Lanw;
/*     */     //   1085: getfield e : D
/*     */     //   1088: aload_3
/*     */     //   1089: getfield D : Lanw;
/*     */     //   1092: getfield b : D
/*     */     //   1095: dadd
/*     */     //   1096: ldc2_w 2.0
/*     */     //   1099: ddiv
/*     */     //   1100: dsub
/*     */     //   1101: dload #10
/*     */     //   1103: aload_3
/*     */     //   1104: getfield v : D
/*     */     //   1107: dsub
/*     */     //   1108: invokevirtual setVelocity : (Llq;DDD)V
/*     */     //   1111: aload_3
/*     */     //   1112: fconst_0
/*     */     //   1113: putfield S : F
/*     */     //   1116: aload_3
/*     */     //   1117: iconst_0
/*     */     //   1118: putfield E : Z
/*     */     //   1121: aload_3
/*     */     //   1122: iconst_1
/*     */     //   1123: putfield am : Z
/*     */     //   1126: aload_3
/*     */     //   1127: iconst_5
/*     */     //   1128: putfield an : I
/*     */     //   1131: aload_3
/*     */     //   1132: instanceof portalgun/common/entity/EntityTurret
/*     */     //   1135: ifeq -> 1155
/*     */     //   1138: aload_3
/*     */     //   1139: checkcast portalgun/common/entity/EntityTurret
/*     */     //   1142: aload_2
/*     */     //   1143: getfield z : F
/*     */     //   1146: ldc 360.0
/*     */     //   1148: frem
/*     */     //   1149: invokevirtual updateRenderYaw : (F)V
/*     */     //   1152: goto -> 1234
/*     */     //   1155: aload_3
/*     */     //   1156: instanceof portalgun/common/entity/EntityCube
/*     */     //   1159: ifeq -> 1198
/*     */     //   1162: aload_3
/*     */     //   1163: checkcast portalgun/common/entity/EntityCube
/*     */     //   1166: astore #13
/*     */     //   1168: aload #13
/*     */     //   1170: aload_2
/*     */     //   1171: getfield z : F
/*     */     //   1174: putfield z : F
/*     */     //   1177: aload #13
/*     */     //   1179: fconst_0
/*     */     //   1180: putfield A : F
/*     */     //   1183: aload #13
/*     */     //   1185: fconst_0
/*     */     //   1186: putfield rotationChangeFactor : F
/*     */     //   1189: aload #13
/*     */     //   1191: fconst_0
/*     */     //   1192: putfield rotationChangeFactor2 : F
/*     */     //   1195: goto -> 1234
/*     */     //   1198: aload_3
/*     */     //   1199: instanceof portalgun/common/entity/EntityRadio
/*     */     //   1202: ifeq -> 1219
/*     */     //   1205: aload_3
/*     */     //   1206: aload_2
/*     */     //   1207: getfield z : F
/*     */     //   1210: ldc 180.0
/*     */     //   1212: fsub
/*     */     //   1213: putfield z : F
/*     */     //   1216: goto -> 1234
/*     */     //   1219: aload_3
/*     */     //   1220: instanceof pw
/*     */     //   1223: ifeq -> 1234
/*     */     //   1226: aload_3
/*     */     //   1227: checkcast pw
/*     */     //   1230: iconst_2
/*     */     //   1231: putfield c : I
/*     */     //   1234: return
/*     */     // Line number table:
/*     */     //   Java source line number -> byte code offset
/*     */     //   #404	-> 0
/*     */     //   #405	-> 74
/*     */     //   #408	-> 77
/*     */     //   #409	-> 84
/*     */     //   #414	-> 162
/*     */     //   #411	-> 165
/*     */     //   #415	-> 167
/*     */     //   #417	-> 172
/*     */     //   #421	-> 187
/*     */     //   #423	-> 191
/*     */     //   #425	-> 243
/*     */     //   #426	-> 249
/*     */     //   #428	-> 254
/*     */     //   #433	-> 267
/*     */     //   #434	-> 301
/*     */     //   #435	-> 329
/*     */     //   #436	-> 363
/*     */     //   #437	-> 373
/*     */     //   #439	-> 527
/*     */     //   #440	-> 661
/*     */     //   #442	-> 674
/*     */     //   #443	-> 681
/*     */     //   #445	-> 689
/*     */     //   #446	-> 715
/*     */     //   #448	-> 720
/*     */     //   #449	-> 766
/*     */     //   #450	-> 778
/*     */     //   #451	-> 790
/*     */     //   #453	-> 802
/*     */     //   #455	-> 810
/*     */     //   #457	-> 820
/*     */     //   #459	-> 829
/*     */     //   #461	-> 839
/*     */     //   #463	-> 848
/*     */     //   #467	-> 884
/*     */     //   #468	-> 891
/*     */     //   #472	-> 894
/*     */     //   #473	-> 901
/*     */     //   #477	-> 904
/*     */     //   #478	-> 911
/*     */     //   #482	-> 914
/*     */     //   #487	-> 921
/*     */     //   #491	-> 931
/*     */     //   #492	-> 934
/*     */     //   #494	-> 951
/*     */     //   #496	-> 975
/*     */     //   #497	-> 981
/*     */     //   #499	-> 986
/*     */     //   #504	-> 999
/*     */     //   #505	-> 1007
/*     */     //   #506	-> 1015
/*     */     //   #507	-> 1023
/*     */     //   #510	-> 1039
/*     */     //   #512	-> 1046
/*     */     //   #513	-> 1052
/*     */     //   #514	-> 1058
/*     */     //   #515	-> 1064
/*     */     //   #517	-> 1070
/*     */     //   #518	-> 1111
/*     */     //   #519	-> 1116
/*     */     //   #520	-> 1121
/*     */     //   #521	-> 1126
/*     */     //   #522	-> 1131
/*     */     //   #524	-> 1138
/*     */     //   #526	-> 1155
/*     */     //   #528	-> 1162
/*     */     //   #529	-> 1168
/*     */     //   #530	-> 1177
/*     */     //   #531	-> 1183
/*     */     //   #532	-> 1189
/*     */     //   #533	-> 1195
/*     */     //   #534	-> 1198
/*     */     //   #536	-> 1205
/*     */     //   #538	-> 1219
/*     */     //   #540	-> 1226
/*     */     //   #545	-> 1234
/*     */     // Local variable table:
/*     */     //   start	length	slot	name	descriptor
/*     */     //   84	78	6	clz	Ljava/lang/Class;
/*     */     //   167	0	6	e	Ljava/lang/Exception;
/*     */     //   766	165	16	dist	D
/*     */     //   715	216	15	tep1	Lportalgun/common/tileentity/TileEntityPortalMod;
/*     */     //   681	250	14	tep	Lportalgun/common/tileentity/TileEntityPortalMod;
/*     */     //   661	270	13	te	Lanq;
/*     */     //   1052	18	13	fireball	Lrb;
/*     */     //   1168	27	13	cube	Lportalgun/common/entity/EntityCube;
/*     */     //   301	933	6	pX	D
/*     */     //   329	905	8	pY	D
/*     */     //   363	871	10	pZ	D
/*     */     //   373	861	12	mop	Lanz;
/*     */     //   0	1235	0	this	Lportalgun/common/core/TickHandlerServer;
/*     */     //   0	1235	1	world	Lxv;
/*     */     //   0	1235	2	ent	Lmd;
/*     */     //   0	1235	3	grabbed	Llq;
/*     */     //   74	1161	4	currentItemIsPortalGun	Z
/*     */     //   77	1158	5	currentItemIsGraviGun	Z
/*     */     // Exception table:
/*     */     //   from	to	target	type
/*     */     //   77	162	165	java/lang/Exception
/*     */   }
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
/*     */   public void setGrabbed(md living, lq ent) {
/* 549 */     if (living.p instanceof in) {
/*     */       
/* 551 */       for (Map.Entry e : this.grabMap.entrySet()) {
/*     */         
/* 553 */         if (e.getValue() == ent && e.getKey() != living) {
/*     */           
/* 555 */           setGrabbed((md)e.getKey(), null);
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/* 560 */       if (ent == null) {
/*     */         
/* 562 */         lq ent1 = (lq)this.grabMap.get(living);
/* 563 */         if (ent1 != null)
/*     */         {
/* 565 */           ent1.an = 0;
/*     */         }
/* 567 */         this.grabMap.remove(living);
/*     */       }
/*     */       else {
/*     */         
/* 571 */         this.grabMap.put(living, ent);
/*     */       } 
/*     */       
/*     */       try {
/* 575 */         ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 576 */         DataOutputStream stream = new DataOutputStream(bytes);
/*     */         
/* 578 */         stream.writeByte(2);
/* 579 */         stream.writeInt(1);
/*     */         
/* 581 */         stream.writeInt(living.k);
/* 582 */         stream.writeInt((ent == null) ? -1 : ent.k);
/*     */         
/* 584 */         PacketDispatcher.sendPacketToAllPlayers((eg)new dj("PortalGun", bytes.toByteArray()));
/*     */       }
/* 586 */       catch (IOException e) {}
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public lq getGrabbed(md living) {
/* 593 */     return (lq)this.grabMap.get(living);
/*     */   }
/*     */ 
/*     */   
/*     */   public int[] getProgression(qx player) {
/* 598 */     int[] prog = (int[])this.potatosProgression.get(player.bQ);
/* 599 */     if (prog == null) {
/*     */       
/* 601 */       prog = new int[] { 0, 0 };
/* 602 */       this.potatosProgression.put(player.bQ, prog);
/*     */     } 
/* 604 */     return prog;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean getHasFallen(qx player) {
/*     */     try {
/* 611 */       return ((Boolean)this.hasFallen.get(player.bQ)).booleanValue();
/*     */     }
/* 613 */     catch (NullPointerException e) {
/*     */       
/* 615 */       return false;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void setVelocity(lq entity, double d, double d1, double d2) {
/* 621 */     if (entity == null) {
/*     */       return;
/*     */     }
/*     */     
/* 625 */     entity.w = d;
/* 626 */     entity.x = d1;
/* 627 */     entity.y = d2;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void loadData(in world) {
/*     */     try {
/* 634 */       File file = new File(world.getChunkSaveLocation(), "portalgun.dat");
/* 635 */       if (!file.exists()) {
/*     */         
/* 637 */         this.data = new bq();
/* 638 */         PortalGun.console("Save data does not exist!");
/*     */         return;
/*     */       } 
/* 641 */       this.data = ca.a(new FileInputStream(file));
/*     */     }
/* 643 */     catch (EOFException e) {
/*     */       
/* 645 */       PortalGun.console("Save data is corrupted! Attempting to read from backup.");
/*     */       
/*     */       try {
/* 648 */         File file = new File(world.getChunkSaveLocation(), "portalgun_backup.dat");
/* 649 */         if (!file.exists()) {
/*     */           
/* 651 */           this.data = new bq();
/* 652 */           PortalGun.console("No backup detected!");
/*     */           return;
/*     */         } 
/* 655 */         this.data = ca.a(new FileInputStream(file));
/*     */         
/* 657 */         File file1 = new File(world.getChunkSaveLocation(), "portalgun.dat");
/* 658 */         file1.delete();
/* 659 */         file.renameTo(file1);
/* 660 */         PortalGun.console("Restoring data from backup.");
/*     */       }
/* 662 */       catch (Exception e1) {
/*     */         
/* 664 */         this.data = new bq();
/* 665 */         PortalGun.console("Even your backup data is corrupted. What have you been doing?!", true);
/*     */       }
/*     */     
/* 668 */     } catch (IOException e) {
/*     */       
/* 670 */       this.data = new bq();
/* 671 */       PortalGun.console("Failed to read save data!");
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void saveData(in world) {
/* 677 */     if (this.data != null) {
/*     */       
/* 679 */       for (Map.Entry e : this.potatosProgression.entrySet())
/*     */       {
/* 681 */         this.data.a((String)e.getKey() + "_SP", (((int[])e.getValue())[0] <= 3) ? ((int[])e.getValue())[0] : 4);
/*     */       }
/* 683 */       for (Map.Entry e : this.hasFallen.entrySet())
/*     */       {
/* 685 */         this.data.a((String)e.getKey() + "_Fallen", ((Boolean)e.getValue()).booleanValue());
/*     */       }
/*     */       
/* 688 */       for (Map.Entry e : PortalGun.cHex.entrySet()) {
/*     */         
/* 690 */         String name = (String)e.getKey();
/* 691 */         if (!name.equalsIgnoreCase("def1") && !name.equalsIgnoreCase("def2") && !name.equalsIgnoreCase("coopA1") && !name.equalsIgnoreCase("coopA2") && !name.equalsIgnoreCase("coopB1") && !name.equalsIgnoreCase("coopB2"))
/*     */         {
/* 693 */           this.data.a("chex_" + (String)e.getKey(), ((Integer)e.getValue()).intValue());
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/*     */       try {
/* 699 */         File file = new File(world.getChunkSaveLocation(), "portalgun.dat");
/* 700 */         if (file.exists()) {
/*     */           
/* 702 */           File file1 = new File(world.getChunkSaveLocation(), "portalgun_backup.dat");
/* 703 */           file.renameTo(file1);
/*     */         } 
/* 705 */         ca.a(this.data, new FileOutputStream(file));
/*     */       }
/* 707 */       catch (IOException ioexception) {
/*     */         
/* 709 */         ioexception.printStackTrace();
/* 710 */         throw new RuntimeException("Failed to save portalgun data");
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 715 */       PortalGun.console("Mod data is null! This is a problem!", true);
/*     */     } 
/*     */   }
/*     */   
/* 719 */   public HashMap grabMap = new HashMap<Object, Object>();
/*     */   
/* 721 */   public HashMap portals = new HashMap<Object, Object>();
/* 722 */   public HashMap moonPortals = new HashMap<Object, Object>();
/*     */   
/* 724 */   public HashMap potatosProgression = new HashMap<Object, Object>();
/* 725 */   public HashMap lastSeenEntity = new HashMap<Object, Object>();
/* 726 */   public HashMap hasFallen = new HashMap<Object, Object>();
/*     */   
/* 728 */   public bq data = null;
/*     */   
/* 730 */   public md watchingSpawnFor = null;
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/TickHandlerServer.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */