/*     */ package portalgun.common.core;
/*     */ 
/*     */ import anq;
/*     */ import java.util.HashMap;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import net.minecraftforge.common.ForgeChunkManager;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityPortalBall;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import xo;
/*     */ import xv;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ChunkLoadHandler
/*     */   implements ForgeChunkManager.LoadingCallback
/*     */ {
/*  24 */   public static HashMap entTickets = new HashMap<Object, Object>();
/*  25 */   public static HashMap portalTickets = new HashMap<Object, Object>();
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void ticketsLoaded(List ticketList, xv world) {
/*  34 */     for (ForgeChunkManager.Ticket ticket : ticketList) {
/*     */       
/*  36 */       anq te = world.q(ticket.getModData().e("portalX"), ticket.getModData().e("portalY"), ticket.getModData().e("portalZ"));
/*  37 */       if (te != null && te instanceof TileEntityPortalMod) {
/*     */         
/*  39 */         TileEntityPortalMod tep = (TileEntityPortalMod)te;
/*  40 */         ForgeChunkManager.Ticket ticket1 = (ForgeChunkManager.Ticket)portalTickets.get(tep);
/*  41 */         if (ticket1 != null)
/*     */         {
/*  43 */           ForgeChunkManager.releaseTicket(ticket1);
/*     */         }
/*  45 */         portalTickets.put(tep, ticket);
/*  46 */         ForgeChunkManager.forceChunk(ticket, new xo(tep.l >> 4, tep.n >> 4));
/*     */         
/*     */         continue;
/*     */       } 
/*  50 */       ForgeChunkManager.releaseTicket(ticket);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void removePortalAsChunkLoader(TileEntityPortalMod ent) {
/*  57 */     ForgeChunkManager.Ticket ticket = (ForgeChunkManager.Ticket)portalTickets.get(ent);
/*  58 */     if (ticket != null)
/*     */     {
/*  60 */       ForgeChunkManager.releaseTicket(ticket);
/*     */     }
/*  62 */     portalTickets.remove(ent);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void addPortalAsChunkLoader(TileEntityPortalMod tep) {
/*  67 */     if (tep != null && !tep.isSpacePortal) {
/*     */       
/*  69 */       ForgeChunkManager.Ticket ticket = (ForgeChunkManager.Ticket)portalTickets.get(tep);
/*  70 */       if (ticket == null) {
/*     */         
/*  72 */         ticket = ForgeChunkManager.requestTicket(PortalGun.instance, tep.k, ForgeChunkManager.Type.NORMAL);
/*  73 */         portalTickets.put(tep, ticket);
/*     */       } 
/*  75 */       ticket.getModData().a("portalX", tep.l);
/*  76 */       ticket.getModData().a("portalY", tep.l);
/*  77 */       ticket.getModData().a("portalZ", tep.l);
/*  78 */       ForgeChunkManager.forceChunk(ticket, new xo(tep.l >> 4, tep.n >> 4));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void removeTicket(EntityPortalBall ent) {
/*  84 */     ForgeChunkManager.Ticket ticket = (ForgeChunkManager.Ticket)entTickets.get(ent);
/*  85 */     if (ticket != null)
/*     */     {
/*  87 */       ForgeChunkManager.releaseTicket(ticket);
/*     */     }
/*  89 */     entTickets.remove(ent);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void addTicket(EntityPortalBall ent, ForgeChunkManager.Ticket ticket) {
/*  94 */     if (ent != null) {
/*     */       
/*  96 */       if (entTickets.get(ent) != null)
/*     */       {
/*  98 */         removeTicket(ent);
/*     */       }
/* 100 */       entTickets.put(ent, ticket);
/* 101 */       if (entTickets.size() > 20) {
/*     */         
/* 103 */         EntityPortalBall ball = null;
/* 104 */         Iterator<Map.Entry> iterator = entTickets.entrySet().iterator();
/* 105 */         while (iterator.hasNext()) {
/*     */           
/* 107 */           Map.Entry e = iterator.next();
/* 108 */           EntityPortalBall ent1 = (EntityPortalBall)e.getKey();
/* 109 */           if ((ball != null && ent1.age > ball.age) || ent1.age > ent.age)
/*     */           {
/* 111 */             ball = ent1;
/*     */           }
/*     */         } 
/* 114 */         if (ball != null)
/*     */         {
/* 116 */           removeTicket(ball);
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/ChunkLoadHandler.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */