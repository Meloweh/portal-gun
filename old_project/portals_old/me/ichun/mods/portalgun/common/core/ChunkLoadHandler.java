/*    */ package me.ichun.mods.portalgun.common.core;
/*    */ 
/*    */ import java.util.Iterator;
/*    */ import java.util.LinkedHashMap;
/*    */ import java.util.List;
/*    */ import java.util.Map;
/*    */ import me.ichun.mods.portalgun.common.PortalGun;
/*    */ import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.util.math.ChunkPos;
/*    */ import net.minecraft.world.World;
/*    */ import net.minecraftforge.common.ForgeChunkManager;
/*    */ import net.minecraftforge.event.entity.EntityEvent;
/*    */ 
/*    */ public class ChunkLoadHandler
/*    */   implements ForgeChunkManager.LoadingCallback
/*    */ {
/* 18 */   public static LinkedHashMap<EntityPortalProjectile, ForgeChunkManager.Ticket> entToTicketMap = new LinkedHashMap<>();
/*    */ 
/*    */ 
/*    */   
/*    */   public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
/* 23 */     if (PortalGun.config.canPortalProjectilesChunkload == 1)
/*    */     {
/* 25 */       for (ForgeChunkManager.Ticket ticket : tickets) {
/*    */         
/* 27 */         if (ticket.getEntity() instanceof EntityPortalProjectile) {
/*    */           
/* 29 */           EntityPortalProjectile epp = (EntityPortalProjectile)ticket.getEntity();
/* 30 */           ForgeChunkManager.forceChunk(ticket, new ChunkPos(epp.func_180425_c()));
/* 31 */           entToTicketMap.put(epp, ticket);
/* 32 */           while (entToTicketMap.size() > 20) {
/*    */             
/* 34 */             Iterator<Map.Entry<EntityPortalProjectile, ForgeChunkManager.Ticket>> ite = entToTicketMap.entrySet().iterator();
/* 35 */             if (ite.hasNext()) {
/*    */               
/* 37 */               ForgeChunkManager.releaseTicket((ForgeChunkManager.Ticket)((Map.Entry)ite.next()).getValue());
/* 38 */               ite.remove();
/*    */             } 
/*    */           } 
/*    */           
/*    */           continue;
/*    */         } 
/* 44 */         ForgeChunkManager.releaseTicket(ticket);
/*    */       } 
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public static void checkAndCreateTicket(EntityEvent.EnteringChunk event) {
/* 52 */     if (!(event.getEntity().func_130014_f_()).field_72995_K && event.getEntity() instanceof EntityPortalProjectile && !(event.getEntity()).field_70128_L) {
/*    */       
/* 54 */       EntityPortalProjectile epp = (EntityPortalProjectile)event.getEntity();
/* 55 */       ForgeChunkManager.Ticket ticket = entToTicketMap.get(epp);
/* 56 */       if (ticket == null) {
/*    */         
/* 58 */         ticket = ForgeChunkManager.requestTicket(PortalGun.instance, epp.func_130014_f_(), ForgeChunkManager.Type.ENTITY);
/* 59 */         if (ticket != null) {
/*    */           
/* 61 */           ticket.bindEntity((Entity)epp);
/* 62 */           entToTicketMap.put(epp, ticket);
/*    */         } 
/*    */       } 
/* 65 */       if (ticket != null) {
/*    */         
/* 67 */         if (event.getOldChunkX() != 0 && event.getOldChunkZ() != 0)
/*    */         {
/* 69 */           ForgeChunkManager.unforceChunk(ticket, new ChunkPos(event.getOldChunkX(), event.getOldChunkZ()));
/*    */         }
/* 71 */         ForgeChunkManager.forceChunk(ticket, new ChunkPos(event.getNewChunkX(), event.getNewChunkZ()));
/*    */       } 
/*    */     } 
/*    */   }
/*    */ 
/*    */   
/*    */   public static void removeTicket(EntityPortalProjectile epp) {
/* 78 */     if (PortalGun.config.canPortalProjectilesChunkload == 1) {
/*    */       
/* 80 */       ForgeChunkManager.Ticket ticket = entToTicketMap.get(epp);
/* 81 */       if (ticket != null)
/*    */       {
/* 83 */         ForgeChunkManager.releaseTicket(ticket);
/*    */       }
/* 85 */       entToTicketMap.remove(epp);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/core/ChunkLoadHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */