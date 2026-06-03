package me.ichun.mods.portalgun.client.render;

import me.ichun.mods.ichunutil.client.render.RendererHelper;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.client.model.ModelPortalProjectile;
import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.client.registry.IRenderFactory;

public class RenderPortalProjectile extends Render<EntityPortalProjectile> {
  public ModelPortalProjectile modelPortalProjectile;

  public RenderPortalProjectile(RenderManager renderManager) {
    super(renderManager);
    this.modelPortalProjectile = new ModelPortalProjectile();
  }


  public void doRender(EntityPortalProjectile entity, double x, double y, double z, float entityYaw, float partialTicks) {
    GlStateManager.pushMatrix();
    GlStateManager.translate(x, y, z);

    if (entity.shooter != null) {

      Vec3d look = entity.shooter.getLookVec();
      Vec3d pos = new Vec3d(look.x * 0.55D - look.z * 0.55D, 0.0D, look.z * 0.55D + look.x * 0.55D);
      float prog = 1.0F - MathHelper.clamp((entity.ticksExisted + partialTicks) / 5.0F, 0.0F, 1.0F);

      double offX = 0.0D;
      double offY = -0.4D * prog;
      double offZ = 0.0D;

      switch (ItemHandler.getHandSide(entity.shooter, ItemHandler.getUsableDualHandedItem(entity.shooter))) {


        case RIGHT:
          offX = pos.x * prog;
          offZ = pos.z * prog;
          break;


        case LEFT:
          offX = -pos.x * prog;
          offZ = -pos.z * prog;
          break;
      } 

      GlStateManager.translate(offX, offY, offZ);
    } 

    GlStateManager.disableTexture2D();
    GlStateManager.disableLighting();
    GlStateManager.enableBlend();
    GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);

    RendererHelper.setColorFromInt(entity.getColour(), 0.2F);

    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

    this.modelPortalProjectile.render(entity, partialTicks, 0.0625F);

    GlStateManager.enableLighting();
    GlStateManager.enableTexture2D();
    GlStateManager.disableBlend();

    int i = entity.getBrightnessForRender();
    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (i % 65536) / 1.0F, (i / 65536) / 1.0F);

    GlStateManager.popMatrix();
  }


  protected ResourceLocation getEntityTexture(EntityPortalProjectile entity) {
    return TextureMap.LOCATION_BLOCKS_TEXTURE;
  }


  public static class RenderFactory
    implements IRenderFactory<EntityPortalProjectile>
  {
    public Render<EntityPortalProjectile> createRenderFor(RenderManager manager) {
      return new RenderPortalProjectile(manager);
    }
  }
}
