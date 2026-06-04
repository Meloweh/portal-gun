package me.ichun.mods.portalgun.client.render;

import me.ichun.mods.ichunutil.client.model.item.IModelBase;
import me.ichun.mods.ichunutil.client.model.item.ModelBaseWrapper;
import me.ichun.mods.ichunutil.common.iChunUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class PortalGunItemStackRenderer extends TileEntityItemStackRenderer {
  public static final ItemRenderPortalGun RENDERER = new ItemRenderPortalGun();

  public static ModelBaseWrapper createModel() {
    return (new ModelBaseWrapper((IModelBase)RENDERER)).setItemDualHanded().setBuiltInRenderer();
  }

  public void renderByItem(ItemStack stack) {
    EntityLivingBase entity = RENDERER.lastEntity;
    Minecraft mc = Minecraft.getInstance();
    if (entity == null)
    {
      entity = mc.player;
    }
    RENDERER.handleItemState(stack, mc.world, entity);

    GlStateManager.pushMatrix();
    mc.getTextureManager().bindTexture(RENDERER.getTexture());
    GlStateManager.translated(0.5D, 0.5D, 0.5D);
    GlStateManager.scaled(-1.0D, -1.0D, 1.0D);
    RENDERER.renderModel(iChunUtil.eventHandlerClient != null ? iChunUtil.eventHandlerClient.renderTick : 0.0F);
    GlStateManager.popMatrix();
    mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

    RENDERER.postRender();
  }
}
