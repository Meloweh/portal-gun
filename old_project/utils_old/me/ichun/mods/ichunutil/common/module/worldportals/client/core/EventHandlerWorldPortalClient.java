/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.client.core;
/*     */ 
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.RenderGlobalProxy;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.multiplayer.WorldClient;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraftforge.client.event.EntityViewRenderEvent;
/*     */ import net.minecraftforge.client.event.PlayerSPPushOutOfBlocksEvent;
/*     */ import net.minecraftforge.client.event.RenderBlockOverlayEvent;
/*     */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.TickEvent;
/*     */ import net.minecraftforge.fml.common.network.FMLNetworkEvent;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class EventHandlerWorldPortalClient
/*     */ {
/*     */   public float prevCameraRoll;
/*     */   public float cameraRoll;
/*     */   public WorldClient instance;
/*     */   public RenderGlobalProxy renderGlobalProxy;
/*  29 */   public HashSet<AxisAlignedBB> aabbToRender = new HashSet<>();
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onCameraSetupEvent(EntityViewRenderEvent.CameraSetup event) {
/*  34 */     if (this.cameraRoll != 0.0F && WorldPortalRenderer.renderLevel <= 0)
/*     */     {
/*  36 */       event.setRoll(EntityHelper.interpolateValues(this.prevCameraRoll, this.cameraRoll, (float)event.getRenderPartialTicks()));
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRenderBlockOverlay(RenderBlockOverlayEvent event) {
/*  43 */     if (WorldPortals.eventHandler.isInPortal((Entity)event.getPlayer()))
/*     */     {
/*  45 */       event.setCanceled(true);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onPushPlayerSPOutOfBlock(PlayerSPPushOutOfBlocksEvent event) {
/*  52 */     if (WorldPortals.eventHandler.isInPortal((Entity)event.getEntityPlayer()))
/*     */     {
/*  54 */       event.setCanceled(true);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRenderTick(TickEvent.RenderTickEvent event) {
/*  61 */     Minecraft mc = Minecraft.func_71410_x();
/*  62 */     if (event.phase == TickEvent.Phase.START) {
/*     */       
/*  64 */       if (this.instance != mc.field_71441_e) {
/*     */         
/*  66 */         this.instance = mc.field_71441_e;
/*     */         
/*  68 */         if (this.renderGlobalProxy == null) {
/*     */           
/*  70 */           this.renderGlobalProxy = new RenderGlobalProxy(mc);
/*  71 */           this.renderGlobalProxy.func_174971_n();
/*     */         } 
/*  73 */         this.renderGlobalProxy.func_72732_a(this.instance);
/*     */       } 
/*  75 */       WorldPortalRenderer.renderLevel = 0;
/*  76 */       WorldPortalRenderer.renderCount = 0;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClientTick(TickEvent.ClientTickEvent event) {
/*  83 */     if (event.phase == TickEvent.Phase.END) {
/*     */       
/*  85 */       this.prevCameraRoll = this.cameraRoll;
/*  86 */       this.cameraRoll *= 0.85F;
/*  87 */       if (Math.abs(this.cameraRoll) < 0.05F)
/*     */       {
/*  89 */         this.cameraRoll = 0.0F;
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
/*  97 */     Minecraft.func_71410_x().func_152344_a(this::disconnectFromServer);
/*     */   }
/*     */ 
/*     */   
/*     */   public void disconnectFromServer() {
/* 102 */     ((HashMap)WorldPortals.eventHandler.monitoredEntities.get(Side.CLIENT)).clear();
/* 103 */     WorldPortalRenderer.renderLevel = 0;
/* 104 */     WorldPortalRenderer.rollFactor.clear();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/core/EventHandlerWorldPortalClient.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */