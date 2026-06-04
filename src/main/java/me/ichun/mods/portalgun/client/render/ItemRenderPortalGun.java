package me.ichun.mods.portalgun.client.render;

import java.util.Random;
import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import me.ichun.mods.ichunutil.client.model.item.IModelBase;
import me.ichun.mods.ichunutil.client.model.item.ModelBaseWrapper;
import me.ichun.mods.ichunutil.client.render.RendererHelper;
import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.client.core.EventHandlerClient;
import me.ichun.mods.portalgun.client.model.ModelPortalGun;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.util.vector.Vector3f;


public class ItemRenderPortalGun
  implements IModelBase
{
  private static final ResourceLocation texPG = new ResourceLocation("portalgun", "textures/model/pg.png");
  private static final ResourceLocation texPGGlow = new ResourceLocation("portalgun", "textures/model/pg_glow.png");

  private static final ItemCameraTransforms cameraTransforms = new ItemCameraTransforms(new ItemTransformVec3f(new Vector3f(0.0F, 90.0F, 0.0F), new Vector3f(0.0F, 0.23F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)), new ItemTransformVec3f(new Vector3f(0.0F, -90.0F, 0.0F), new Vector3f(0.0F, 0.23F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)), new ItemTransformVec3f(new Vector3f(17.6F, 92.9F, -8.0F), new Vector3f(-0.07F, 0.48F, 0.06F), new Vector3f(0.32F, 0.5F, 0.5F)), new ItemTransformVec3f(new Vector3f(3.8F, -95.9F, -7.0F), new Vector3f(-0.03F, 0.46F, 0.06F), new Vector3f(0.32F, 0.5F, 0.5F)), new ItemTransformVec3f(new Vector3f(0.0F, 0.0F, -30.0F), new Vector3f(0.08F, 0.28F, 0.0F), new Vector3f(0.13F, 0.13F, 0.13F)), new ItemTransformVec3f(new Vector3f(37.0F, -56.0F, 1.0F), new Vector3f(0.0F, 0.2F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)), new ItemTransformVec3f(new Vector3f(0.0F, 0.0F, -30.0F), new Vector3f(0.08F, 0.28F, 0.0F), new Vector3f(0.13F, 0.13F, 0.13F)), new ItemTransformVec3f(new Vector3f(37.0F, -56.0F, 1.0F), new Vector3f(0.0F, 0.2F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)));


  private ModelPortalGun modelPortalGun = new ModelPortalGun();

  private Random rand = new Random();
  private ItemStack heldStack;
  private ItemCameraTransforms.TransformType currentPerspective;
  public EntityLivingBase lastEntity;

  public ResourceLocation getTexture() {
    return texPG;
  }


  public void renderModel(float renderTick) {
    if (this.heldStack != null) {

      Minecraft mc = Minecraft.getMinecraft();
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);


      boolean firstPerson = ModelBaseWrapper.isFirstPerson(this.currentPerspective);
      float prog = 1.0F;
      float firingProgress = 1.0F;
      float firingOffset = 0.0F;
      boolean hasItem = (ModelBaseWrapper.isEntityRender(this.currentPerspective) && GrabHandler.hasHandlerType(this.lastEntity, Side.CLIENT, PortalGunGrabHandler.class));

      if (firstPerson) {

        prog = (float)Math.pow(((PortalGun.eventHandlerClient.firingTime + renderTick) / 8.0F), 0.800000011920929D);
        firingProgress = MathHelper.clamp(prog, 0.0F, 1.0F);
        if (firingProgress > 0.5F && hasItem)
        {
          firingProgress = 0.5F;
        }
        firingOffset = (float)Math.sin(Math.toRadians((firingProgress * 180.0F)));

        if (hasItem)
        {
          GlStateManager.translate(-0.2F * firingOffset, 0.0F, 0.0F);
        }

        EnumHandSide handSide = ItemHandler.getHandSide(this.lastEntity, ItemHandler.getUsableDualHandedItem(this.lastEntity));
        float side = (handSide == EnumHandSide.LEFT) ? -1.0F : 1.0F;
        GlStateManager.rotate(-5.0F * side * firingOffset, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-10.0F * firingOffset, 0.0F, 0.0F, 1.0F);

        float grabFailShake = PortalGun.eventHandlerClient.getGrabFailShakeProgress(renderTick);
        if (grabFailShake > 0.0F)
        {
          float elapsed = (1.0F - grabFailShake) * EventHandlerClient.GRAB_FAIL_SHAKE_DURATION;
          float wave = (float)Math.sin(elapsed * 3.2F);
          float bounce = (float)Math.sin(elapsed * 5.4F);
          float fade = grabFailShake * grabFailShake;
          GlStateManager.translate(0.018F * side * wave * fade, 0.006F * bounce * fade, -0.012F * fade);
          GlStateManager.rotate(1.8F * side * wave * fade, 0.0F, 1.0F, 0.0F);
          GlStateManager.rotate(1.2F * bounce * fade, 1.0F, 0.0F, 0.0F);
          GlStateManager.rotate(-1.3F * side * wave * fade, 0.0F, 0.0F, 1.0F);
        }
      } 

      this.modelPortalGun.renderBase(0.0625F);


      GlStateManager.pushMatrix();

      if (firstPerson)
      {
        GlStateManager.translate(-0.6F * firingOffset, -0.1F * firingOffset, 0.0F);
      }

      this.modelPortalGun.renderBarrel(0.0625F);

      this.modelPortalGun.renderClaw(firingOffset, !hasItem, 0.0625F);

      mc.getTextureManager().bindTexture(texPGGlow);

      GlStateManager.disableLighting();

      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);


      int clr = 0;
      if (this.heldStack.getTagCompound() != null) {

        NBTTagCompound tag = this.heldStack.getTagCompound();
        ChannelIndicator indicator = PortalGun.eventHandlerClient.getPortalChannelIndicator(tag.getString("uuid"), tag.getString("channelName"), mc.world.provider.getDimension());
        if (indicator.info.colourA != -1)
        {
          clr = tag.getBoolean("lastFired") ? indicator.info.colourA : indicator.info.colourB;
        }
      } 
      RendererHelper.setColorFromInt(clr);

      this.modelPortalGun.renderCore(0.0625F);


      GlStateManager.popMatrix();

      this.modelPortalGun.renderIndicator(0.0625F);

      if (hasItem) {

        GlStateManager.pushMatrix();
        int bends = 8;
        int spread = 1;
        int heightOfBend = 2;
        int layerCount = 6;
        double layerSize = 0.2D;
        float intensity = 0.4F;

        double x = 0.0D;
        double y = 0.0D;
        double z = 0.0D;

        clr = 14284031;

        float scale = 0.034F;
        if (firstPerson)
        {
          scale = 0.0455F;
        }

        GlStateManager.translate(3.8F, 1.32F, 0.0F);
        GlStateManager.scale(scale, scale, scale);

        GlStateManager.pushMatrix();
        GlStateManager.translate(-71.5D, 1.5D, -10.75D);
        GlStateManager.rotate(135.0F, 1.0F, 0.0F, 0.0F);
        RendererHelper.renderLighting(x, y, z, this.lastEntity.ticksExisted * 1000, bends, spread, heightOfBend, layerCount, layerSize, intensity, clr);
        RendererHelper.renderLighting(x, y - 2.0D, z, this.lastEntity.ticksExisted * 3000, 1, 0, 2.0D, layerCount - 1, 0.699999988079071D, intensity * 2.0F, clr);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(-73.0D, -26.0D, -0.5D);
        RendererHelper.renderLighting(x, y, z, this.lastEntity.ticksExisted * 3000, bends, spread, heightOfBend, layerCount, layerSize, intensity, clr);
        RendererHelper.renderLighting(x + 1.0D, y - 2.0D, z, this.lastEntity.ticksExisted * 3000, 1, 0, 2.0D, layerCount - 1, 0.699999988079071D, intensity * 2.0F, clr);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(-70.0D, 0.5D, 12.0D);
        GlStateManager.rotate(-135.0F, 1.0F, 0.0F, 0.0F);
        RendererHelper.renderLighting(x, y, z, this.lastEntity.ticksExisted * 3000, bends, spread, heightOfBend, layerCount, layerSize, intensity, clr);
        RendererHelper.renderLighting(x, y - 2.0D, z, this.lastEntity.ticksExisted * 3000, 1, 0, 2.0D, layerCount - 1, 0.699999988079071D, intensity * 2.0F, clr);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(-71.5D, -9.0D, -0.5D);
        GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
        RendererHelper.renderLighting(x, y - 2.0D, z, this.lastEntity.ticksExisted * 3000, 1, 0, 2.0D, layerCount - 1, 1.0D, intensity * 4.0F, clr);
        GlStateManager.popMatrix();

        GlStateManager.popMatrix();
      } 

      if (this.lastEntity != null) {

        int ii = this.lastEntity.getBrightnessForRender();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (ii % 65536) / 1.0F, (ii / 65536) / 1.0F);
      } 

      GlStateManager.enableBlend();
      GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
      GlStateManager.enableLighting();

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

      this.modelPortalGun.renderTube(0.0625F);

      GlStateManager.popMatrix();
    } 
  }


  public void postRender() {
    this.heldStack = null;
    this.lastEntity = null;
    this.currentPerspective = null;
  }


  public ModelBase getModel() {
    return (ModelBase)this.modelPortalGun;
  }


  public ItemCameraTransforms getCameraTransforms() {
    return cameraTransforms;
  }


  public void handleBlockState(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {}


  public void handleItemState(ItemStack stack, World world, EntityLivingBase entity) {
    this.lastEntity = entity;
    this.heldStack = stack;
  }


  public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType cameraTransformType, Pair<? extends IBakedModel, Matrix4f> pair) {
    this.currentPerspective = cameraTransformType;
    return pair;
  }


  public boolean useVanillaCameraTransform() {
    return true;
  }
}
