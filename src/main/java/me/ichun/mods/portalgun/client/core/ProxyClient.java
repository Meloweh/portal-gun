package me.ichun.mods.portalgun.client.core;

import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
import me.ichun.mods.ichunutil.common.iChunUtil;
import me.ichun.mods.portalgun.client.render.RenderPortalProjectile;
import me.ichun.mods.portalgun.client.render.TileEntityRendererPortalMaster;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.core.ProxyCommon;
import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
import me.ichun.mods.portalgun.common.item.ItemPortalGun;
import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class ProxyClient
  extends ProxyCommon {
  public void preInit() {
    super.preInit();

    PortalGun.eventHandlerClient = new EventHandlerClient();
    MinecraftForge.EVENT_BUS.register(PortalGun.eventHandlerClient);
    FMLJavaModLoadingContext.get().getModEventBus().register(PortalGun.eventHandlerClient);

    ClientRegistry.bindTileEntitySpecialRenderer(TilePortalMaster.class, (TileEntityRenderer)new TileEntityRendererPortalMaster());
    RenderingRegistry.registerEntityRenderingHandler(EntityPortalProjectile.class, (IRenderFactory)new RenderPortalProjectile.RenderFactory());

    ItemRenderingHelper.registerSwingProofItem(new ItemRenderingHelper.SwingProofHandler(ItemPortalGun.class, new EquipPortalGunHandler()));

    iChunUtil.proxy.registerMinecraftKeyBind((Minecraft.getInstance()).gameSettings.keyBindAttack);
    iChunUtil.proxy.registerMinecraftKeyBind((Minecraft.getInstance()).gameSettings.keyBindUseItem);
  }
}
