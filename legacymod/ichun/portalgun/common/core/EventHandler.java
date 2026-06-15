/*     */ package portalgun.common.core;
/*     */ 
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import in;
/*     */ import iq;
/*     */ import java.util.Map;
/*     */ import lh;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraftforge.client.event.sound.PlayStreamingEvent;
/*     */ import net.minecraftforge.common.ForgeChunkManager;
/*     */ import net.minecraftforge.event.ForgeSubscribe;
/*     */ import net.minecraftforge.event.entity.EntityEvent;
/*     */ import net.minecraftforge.event.entity.EntityJoinWorldEvent;
/*     */ import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
/*     */ import net.minecraftforge.event.entity.living.LivingAttackEvent;
/*     */ import net.minecraftforge.event.entity.living.LivingDeathEvent;
/*     */ import net.minecraftforge.event.entity.living.LivingFallEvent;
/*     */ import net.minecraftforge.event.entity.player.EntityInteractEvent;
/*     */ import net.minecraftforge.event.world.WorldEvent;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityPortalBall;
/*     */ import qx;
/*     */ import xo;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class EventHandler
/*     */ {
/*     */   @ForgeSubscribe
/*     */   public void onEntitySpawned(EntityJoinWorldEvent event) {
/*  36 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER) {
/*     */       
/*  38 */       md grabber = PortalGun.proxy.tickHandlerServer.watchingSpawnFor;
/*  39 */       if (grabber != null && grabber.ap == event.entity.ap && event.entity.getEntityData().e("portalGunGrabber") == grabber.k)
/*     */       {
/*  41 */         PortalGun.proxy.tickHandlerServer.setGrabbed(PortalGun.proxy.tickHandlerServer.watchingSpawnFor, event.entity);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @ForgeSubscribe
/*     */   public void onLivingFall(LivingFallEvent event) {
/*  49 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER)
/*     */     {
/*  51 */       if (EntityHelper.isEntityWearingLFB((lq)event.entityLiving))
/*     */       {
/*  53 */         event.distance = 0.0F;
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @ForgeSubscribe
/*     */   public void onLivingHurt(LivingAttackEvent event) {
/*  61 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER)
/*     */     {
/*  63 */       if (event.entityLiving instanceof qx) {
/*     */         
/*  65 */         qx player = (qx)event.entityLiving;
/*  66 */         if (EntityHelper.holdingPotatoGun(player)) {
/*     */           
/*  68 */           int[] prog = PortalGun.proxy.tickHandlerServer.getProgression(player);
/*  69 */           if (prog[0] == 4)
/*     */           {
/*  71 */             if (prog[1] == 0)
/*     */             {
/*  73 */               if (event.source == lh.k) {
/*     */                 
/*  75 */                 player.p.a((lq)player, "pg.potatos.ow", 0.15F, 1.0F);
/*     */               }
/*  77 */               else if (event.source == lh.h) {
/*     */                 
/*  79 */                 prog[0] = 5;
/*     */               } 
/*     */             }
/*     */           }
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @ForgeSubscribe
/*     */   public void onLivingDeath(LivingDeathEvent event) {
/*  91 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER)
/*     */     {
/*  93 */       if (event.entityLiving instanceof oy)
/*     */       {
/*  95 */         if (PortalGun.proxy.tickHandlerServer.lastSeenEntity.containsValue(event.entityLiving))
/*     */         {
/*  97 */           for (Map.Entry e : PortalGun.proxy.tickHandlerServer.lastSeenEntity.entrySet()) {
/*     */             
/*  99 */             if (e.getValue() == event.entityLiving) {
/*     */               
/* 101 */               iq iq = FMLCommonHandler.instance().getMinecraftServerInstance().ad().f((String)e.getKey());
/* 102 */               if (iq != null && EntityHelper.holdingPotatoGun((qx)iq))
/*     */               {
/* 104 */                 ((qx)iq).p.a((lq)iq, "pg.potatos.thanks", 0.15F, 1.0F);
/*     */               }
/*     */             } 
/*     */           } 
/*     */         }
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @ForgeSubscribe
/*     */   public void onInteract(EntityInteractEvent event) {
/* 116 */     if (EntityHelper.holdingPortalGun(event.entityPlayer))
/*     */     {
/* 118 */       if (!(event.target instanceof portalgun.common.entity.EntityPedestal))
/*     */       {
/* 120 */         event.setCanceled(true);
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   @ForgeSubscribe
/*     */   public void onPlayStreaming(PlayStreamingEvent event) {
/* 129 */     if (event.name.equalsIgnoreCase("cat") && (Minecraft.x()).g != null)
/*     */     {
/* 131 */       if (EntityHelper.holdingPotatoGun((qx)(Minecraft.x()).g) && PortalGun.proxy.tickHandlerClient.potatosCooldown <= 0)
/*     */       {
/* 133 */         PortalGun.proxy.tickHandlerClient.potatosCooldown = 600;
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   @ForgeSubscribe
/*     */   public void onPlaySoundAtEntity(PlaySoundAtEntityEvent event) {
/* 142 */     if (event == null || event.name == null || event.entity == null) {
/*     */       return;
/*     */     }
/*     */     
/* 146 */     if (event.name.equals("random.fuse") && event.entity instanceof qc) {
/*     */       
/* 148 */       Minecraft mc = Minecraft.x();
/* 149 */       if (EntityHelper.holdingPotatoGun((qx)mc.g))
/*     */       {
/* 151 */         if (event.entity.d((lq)mc.g) <= 3.0D && PortalGun.proxy.tickHandlerClient.potatosCooldown <= 0) {
/*     */           
/* 153 */           mc.A.a("pg.potatos.creeper", (float)mc.g.t, (float)(mc.g.u - mc.g.M), (float)mc.g.v, 0.3F, 1.0F);
/* 154 */           PortalGun.proxy.tickHandlerClient.potatosCooldown = 400;
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @ForgeSubscribe
/*     */   public void onWorldLoad(WorldEvent.Load event) {
/* 163 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER && event.world.v.h == 0)
/*     */     {
/* 165 */       PortalGun.proxy.tickHandlerServer.loadData((in)event.world);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @ForgeSubscribe
/*     */   public void onEnterChunk(EntityEvent.EnteringChunk event) {
/* 172 */     if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER && event.entity instanceof EntityPortalBall && !event.entity.L) {
/*     */       
/* 174 */       ForgeChunkManager.Ticket ticket = (ForgeChunkManager.Ticket)ChunkLoadHandler.entTickets.get(event.entity);
/* 175 */       if (ticket == null) {
/*     */         
/* 177 */         ticket = ForgeChunkManager.requestTicket(PortalGun.instance, event.entity.p, ForgeChunkManager.Type.ENTITY);
/* 178 */         ticket.bindEntity(event.entity);
/* 179 */         ChunkLoadHandler.addTicket((EntityPortalBall)event.entity, ticket);
/*     */       } 
/* 181 */       if (event.oldChunkX != 0 && event.oldChunkZ != 0)
/*     */       {
/* 183 */         ForgeChunkManager.unforceChunk(ticket, new xo(event.oldChunkX, event.oldChunkZ));
/*     */       }
/* 185 */       ForgeChunkManager.forceChunk(ticket, new xo(event.newChunkX, event.newChunkZ));
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/EventHandler.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */