/*    */ package me.ichun.mods.portalgun.client.core;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.portalgun.client.render.RenderPortalProjectile;
/*    */ import me.ichun.mods.portalgun.client.render.TileEntityRendererPortalMaster;
/*    */ import me.ichun.mods.portalgun.common.PortalGun;
/*    */ import me.ichun.mods.portalgun.common.core.ProxyCommon;
/*    */ import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
/*    */ import me.ichun.mods.portalgun.common.item.ItemPortalGun;
/*    */ import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
/*    */ import net.minecraftforge.common.MinecraftForge;
/*    */ import net.minecraftforge.fml.client.registry.ClientRegistry;
/*    */ import net.minecraftforge.fml.client.registry.IRenderFactory;
/*    */ import net.minecraftforge.fml.client.registry.RenderingRegistry;
/*    */ 
/*    */ public class ProxyClient
/*    */   extends ProxyCommon {
/*    */   public void preInit() {
/* 22 */     super.preInit();
/*    */     
/* 24 */     PortalGun.eventHandlerClient = new EventHandlerClient();
/* 25 */     MinecraftForge.EVENT_BUS.register(PortalGun.eventHandlerClient);
/*    */     
/* 27 */     ClientRegistry.bindTileEntitySpecialRenderer(TilePortalMaster.class, (TileEntitySpecialRenderer)new TileEntityRendererPortalMaster());
/* 28 */     RenderingRegistry.registerEntityRenderingHandler(EntityPortalProjectile.class, (IRenderFactory)new RenderPortalProjectile.RenderFactory());
/*    */     
/* 30 */     ItemRenderingHelper.registerSwingProofItem(new ItemRenderingHelper.SwingProofHandler(ItemPortalGun.class, new EquipPortalGunHandler()));
/*    */     
/* 32 */     iChunUtil.proxy.registerMinecraftKeyBind((Minecraft.func_71410_x()).field_71474_y.field_74312_F);
/* 33 */     iChunUtil.proxy.registerMinecraftKeyBind((Minecraft.func_71410_x()).field_71474_y.field_74313_G);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/core/ProxyClient.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */