/*     */ package me.ichun.mods.ichunutil.common.core.event;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashSet;
/*     */ import me.ichun.mods.ichunutil.common.block.BlockCompactPorkchop;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.core.tracker.EntityTrackerRegistry;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EventCalendar;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.patron.PatronInfo;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketNewGrabbedEntityId;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketPatrons;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketUserShouldShowUpdates;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayerMP;
/*     */ import net.minecraft.init.SoundEvents;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemBlock;
/*     */ import net.minecraft.util.SoundCategory;
/*     */ import net.minecraftforge.event.RegistryEvent;
/*     */ import net.minecraftforge.event.entity.EntityJoinWorldEvent;
/*     */ import net.minecraftforge.fml.common.eventhandler.EventPriority;
/*     */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.PlayerEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.TickEvent;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.registries.IForgeRegistryEntry;
/*     */ 
/*     */ public class EventHandlerServer {
/*     */   public int ticks;
/*  35 */   public HashSet<PatronInfo> patrons = new HashSet<>();
/*  36 */   public EntityTrackerRegistry entityTrackerRegistry = new EntityTrackerRegistry();
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onServerTick(TickEvent.ServerTickEvent event) {
/*  41 */     if (event.phase == TickEvent.Phase.END) {
/*     */       
/*  43 */       this.entityTrackerRegistry.tick();
/*     */       
/*  45 */       GrabHandler.tick(Side.SERVER);
/*     */       
/*  47 */       this.ticks++;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onPlayerTick(TickEvent.PlayerTickEvent event) {
/*  54 */     if (event.side.isServer() && event.phase == TickEvent.Phase.END)
/*     */     {
/*  56 */       if (EventCalendar.isAFDay())
/*     */       {
/*  58 */         if ((event.player.func_70608_bn() && event.player.func_70681_au().nextFloat() < 0.025F) || event.player.func_70681_au().nextFloat() < 0.005F)
/*     */         {
/*  60 */           event.player.func_130014_f_().func_184148_a(null, event.player.field_70165_t, event.player.field_70163_u + event.player.func_70047_e(), event.player.field_70161_v, SoundEvents.field_187697_dL, SoundCategory.PLAYERS, event.player.func_70608_bn() ? 0.2F : 1.0F, (event.player.func_70681_au().nextFloat() - event.player.func_70681_au().nextFloat()) * 0.2F + 1.0F);
/*     */         }
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent(priority = EventPriority.HIGHEST)
/*     */   public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
/*  69 */     for (ConfigBase conf : ConfigHandler.configs) {
/*     */       
/*  71 */       if (!conf.sessionProp.isEmpty())
/*     */       {
/*  73 */         conf.sendPlayerSession(event.player);
/*     */       }
/*     */     } 
/*  76 */     iChunUtil.channel.sendTo((AbstractPacket)new PacketPatrons(null), event.player);
/*  77 */     iChunUtil.channel.sendTo((AbstractPacket)new PacketUserShouldShowUpdates((iChunUtil.config.versionNotificationTypes == 0 || (iChunUtil.config.versionNotificationTypes == 1 && ((EntityPlayerMP)event.player).field_71133_b.func_184103_al().func_152596_g(event.player.func_146103_bH())))), event.player);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent(priority = EventPriority.HIGHEST)
/*     */   public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
/*  83 */     ArrayList<GrabHandler> handlers = GrabHandler.getHandlers((EntityLivingBase)event.player, Side.SERVER);
/*  84 */     for (int i = handlers.size() - 1; i >= 0; i--) {
/*     */       
/*  86 */       GrabHandler handler = handlers.get(i);
/*  87 */       if (handler.canSendAcrossDimensions()) {
/*     */         
/*  89 */         GrabHandler.dimensionalEntities.add(Integer.valueOf(handler.grabbed.func_145782_y()));
/*  90 */         handler.grabbed.getEntityData().func_74768_a("Grabbed-ID", handler.grabbed.func_145782_y());
/*  91 */         handler.grabbed.func_184204_a(event.player.field_71093_bK);
/*  92 */         handler.update();
/*     */       }
/*     */       else {
/*     */         
/*  96 */         handler.terminate();
/*  97 */         handlers.remove(i);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent(priority = EventPriority.HIGHEST)
/*     */   public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
/* 105 */     this.patrons.remove(new PatronInfo(event.player.func_146103_bH().getId().toString().replaceAll("-", ""), 1, false));
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onEntitySpawn(EntityJoinWorldEvent event) {
/* 111 */     if (!(event.getEntity()).field_70170_p.field_72995_K && event.getEntity().getEntityData().func_74764_b("Grabbed-ID")) {
/*     */       
/* 113 */       Integer x = Integer.valueOf(event.getEntity().getEntityData().func_74762_e("Grabbed-ID"));
/* 114 */       if (event.getEntity().func_145782_y() != x.intValue())
/*     */       {
/* 116 */         for (int i = GrabHandler.dimensionalEntities.size() - 1; i >= 0; i--) {
/*     */           
/* 118 */           if (((Integer)GrabHandler.dimensionalEntities.get(i)).equals(x)) {
/*     */             
/* 120 */             GrabHandler.dimensionalEntities.remove(i);
/* 121 */             for (GrabHandler handler : GrabHandler.grabbedEntities.get(Side.SERVER)) {
/*     */               
/* 123 */               if (handler.grabbed.func_145782_y() == x.intValue()) {
/*     */                 
/* 125 */                 handler.grabbed = event.getEntity();
/* 126 */                 iChunUtil.channel.sendToAll((AbstractPacket)new PacketNewGrabbedEntityId(true, x.intValue(), event.getEntity().func_145782_y()));
/*     */               } 
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRegisterBlock(RegistryEvent.Register<Block> event) {
/* 138 */     iChunUtil.blockCompactPorkchop = (Block)new BlockCompactPorkchop();
/* 139 */     event.getRegistry().register((IForgeRegistryEntry)iChunUtil.blockCompactPorkchop);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRegisterItem(RegistryEvent.Register<Item> event) {
/* 145 */     event.getRegistry().register((new ItemBlock(iChunUtil.blockCompactPorkchop)).setRegistryName(iChunUtil.blockCompactPorkchop.getRegistryName()));
/*     */   }
/*     */ 
/*     */   
/*     */   public void shuttingDownServer() {
/* 150 */     this.patrons.clear();
/* 151 */     this.entityTrackerRegistry.trackerEntries.clear();
/*     */     
/* 153 */     ((ArrayList)GrabHandler.grabbedEntities.get(Side.SERVER)).clear();
/* 154 */     GrabHandler.dimensionalEntities.clear();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/event/EventHandlerServer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */