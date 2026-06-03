/*    */ package me.ichun.mods.ichunutil.common.module.worldportals.common;
/*    */ 
/*    */ import java.util.HashMap;
/*    */ import me.ichun.mods.ichunutil.api.worldportals.IApi;
/*    */ import me.ichun.mods.ichunutil.api.worldportals.WorldPortalsApi;
/*    */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*    */ import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.module.worldportals.client.core.EventHandlerWorldPortalClient;
/*    */ import me.ichun.mods.ichunutil.common.module.worldportals.common.core.ApiImpl;
/*    */ import me.ichun.mods.ichunutil.common.module.worldportals.common.core.EventHandlerWorldPortal;
/*    */ import me.ichun.mods.ichunutil.common.module.worldportals.common.packet.PacketEntityLocation;
/*    */ import net.minecraftforge.common.MinecraftForge;
/*    */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ public class WorldPortals
/*    */ {
/*    */   private static boolean init = false;
/*    */   public static EventHandlerWorldPortalClient eventHandlerClient;
/*    */   public static EventHandlerWorldPortal eventHandler;
/*    */   public static PacketChannel channel;
/*    */   
/*    */   public static void init() {
/* 26 */     if (init) {
/*    */       return;
/*    */     }
/*    */     
/* 30 */     init = true;
/*    */     
/* 32 */     iChunUtil.config.reveal(new String[] { "maxRecursion", "stencilValue", "renderDistanceChunks", "maxRendersPerTick" });
/*    */     
/* 34 */     eventHandler = new EventHandlerWorldPortal();
/* 35 */     MinecraftForge.EVENT_BUS.register(eventHandler);
/*    */     
/* 37 */     WorldPortalsApi.setApiImpl((IApi)new ApiImpl());
/*    */     
/* 39 */     channel = new PacketChannel("iChun_WorldPortals", new Class[] { PacketEntityLocation.class });
/*    */     
/* 41 */     if (FMLCommonHandler.instance().getSide().isClient())
/*    */     {
/* 43 */       initClient();
/*    */     }
/*    */   }
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   private static void initClient() {
/* 50 */     eventHandlerClient = new EventHandlerWorldPortalClient();
/* 51 */     MinecraftForge.EVENT_BUS.register(eventHandlerClient);
/*    */     
/* 53 */     if (!RendererHelper.canUseStencils())
/*    */     {
/* 55 */       iChunUtil.LOGGER.error("[WorldPortals] Stencils aren't enabled. We won't be able to render a world portal!");
/*    */     }
/*    */   }
/*    */ 
/*    */   
/*    */   public static void onServerStopping() {
/* 61 */     if (init)
/*    */     {
/* 63 */       ((HashMap)eventHandler.monitoredEntities.get(Side.SERVER)).clear();
/*    */     }
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/WorldPortals.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */