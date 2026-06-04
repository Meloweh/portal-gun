package me.ichun.mods.portalgun.client.render;

import java.io.InputStream;
import java.util.Map;
import me.ichun.mods.ichunutil.client.render.RendererHelper;
import me.ichun.mods.ichunutil.client.render.ShaderHelper;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.iChunUtil;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.EntityTransformationStack;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.MinecraftForgeClient;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class TileEntityRendererPortalMaster
  extends TileEntityRenderer<TilePortalBase> {
  public static final ResourceLocation texPortalOpen = new ResourceLocation("portalgun", "textures/blocks/portalopen.png");
  public static final ResourceLocation texPortalClosed = new ResourceLocation("portalgun", "textures/blocks/portalclose.png");
  public static final ResourceLocation texPortalOutline = new ResourceLocation("portalgun", "textures/blocks/portaloutline.png");
  public static final ResourceLocation texPortalOutlineFancy = new ResourceLocation("portalgun", "textures/blocks/portaloutlinefancy.png");


  @Override
  public void render(TilePortalBase selfTe, double x, double y, double z, float partialTick, int destroyStage) {
    Minecraft mc = Minecraft.getInstance();

    int renderPass = MinecraftForgeClient.getRenderPass();

    if (mc.gameSettings.thirdPersonView == 2) {

      GlStateManager.pushMatrix();
      GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
    } 

    for (Map.Entry<EnumFacing, PortalPlacement> e : (Iterable<Map.Entry<EnumFacing, PortalPlacement>>)selfTe.portals.entrySet()) {

      PortalPlacement self = e.getValue();
      self.setWorld(selfTe.getWorld());
      if (!self.hasPair() && self.getPortal().getPair() != null) {

        PortalPlacement pair = self.getPortal().getPair().getPortalPlacement(selfTe.getWorld());
        if (pair != null)
        {
          self.setPortalPair(pair.getPortal());
        }
      }
      if (!self.getPortal().getPos().equals(selfTe.getPos()) || !self.setup) {
        continue;
      }


      boolean renderFront = (self.shouldRenderFront(mc.getRenderViewEntity(), partialTick) || renderPass == 1);

      if (renderPass == 0) {

        boolean renderOutline = false;
        if (!mc.gameSettings.hideGUI) {

          Entity renderer = mc.getRenderViewEntity();
          if (renderer instanceof EntityLivingBase) {

            EntityLivingBase living = (EntityLivingBase)renderer;
            ItemStack is = ItemHandler.getUsableDualHandedItem(living);
            if (is.getItem() == PortalGun.itemPortalGun && is.getTag() != null) {

              NBTTagCompound tag = is.getTag();
              if ((self.getPortal()).uuid.equals(tag.getString("uuid")) && (self.getPortal()).channelName.equals(tag.getString("channelName")))
              {
                renderOutline = true;
              }
            } 
          } 
        } 

        if (!renderOutline && !renderFront) {
          continue;
        }


        GlStateManager.pushMatrix();
        double offsetX = (self.getPosition()).x - selfTe.getPos().getX();
        double offsetY = (self.getPosition()).y - selfTe.getPos().getY();
        double offsetZ = (self.getPosition()).z - selfTe.getPos().getZ();
        GlStateManager.translated(x + offsetX, y + offsetY, z + offsetZ);

        if (renderFront && self.hasPair()) {

          Entity entity = mc.getRenderViewEntity();


          GlStateManager.disableTexture2D();
          GlStateManager.disableNormalize();
          GlStateManager.disableLighting();

          AxisAlignedBB flatPlane = self.getFlatPlane();
          double centerX = (flatPlane.maxX + flatPlane.minX) / 2.0D;
          double centerY = (flatPlane.maxY + flatPlane.minY) / 2.0D;
          double centerZ = (flatPlane.maxZ + flatPlane.minZ) / 2.0D;

          PortalPlacement pair = (PortalPlacement)self.getPair();
          AxisAlignedBB pairFlatPlane = pair.getFlatPlane();
          double destX = (pairFlatPlane.maxX + pairFlatPlane.minX) / 2.0D;
          double destY = (pairFlatPlane.maxY + pairFlatPlane.minY) / 2.0D;
          double destZ = (pairFlatPlane.maxZ + pairFlatPlane.minZ) / 2.0D;

          float[] appliedOffset = self.getQuaternionFormula().applyPositionalRotation(new float[] { EntityHelper.interpolateValues((float)(mc.getRenderViewEntity()).prevPosX, (float)(mc.getRenderViewEntity()).posX, partialTick) - (float)centerX, EntityHelper.interpolateValues((float)(mc.getRenderViewEntity()).prevPosY, (float)(mc.getRenderViewEntity()).posY, partialTick) + mc.getRenderViewEntity().getEyeHeight() - (float)centerY, EntityHelper.interpolateValues((float)(mc.getRenderViewEntity()).prevPosZ, (float)(mc.getRenderViewEntity()).posZ, partialTick) - (float)centerZ });
          float[] appliedRotation = self.getQuaternionFormula().applyRotationalRotation(new float[] { EntityHelper.interpolateValues((mc.getRenderViewEntity()).prevRotationYaw, (mc.getRenderViewEntity()).rotationYaw, partialTick), EntityHelper.interpolateValues((mc.getRenderViewEntity()).prevRotationPitch, (mc.getRenderViewEntity()).rotationPitch, partialTick), WorldPortalRenderer.getRollFactor(WorldPortalRenderer.renderLevel, partialTick) });

          EntityTransformationStack ets = (new EntityTransformationStack(entity)).moveEntity(destX, destY, destZ, new float[] { 0.0F, 0.0F, 0.0F }, appliedRotation, partialTick);
          mc.entityRenderer.fogRenderer.updateFogColor(partialTick);
          ets.reset();


          GlStateManager.enableCull();
          GlStateManager.color4f(mc.entityRenderer.fogRenderer.red, mc.entityRenderer.fogRenderer.green, mc.entityRenderer.fogRenderer.blue, 1.0F);
          self.drawPlane(partialTick);

          if (PortalGun.config.seeThroughPortals == 1 && RendererHelper.canUseStencils())
          {
            WorldPortalRenderer.renderWorldPortal(mc, (WorldPortal)self, entity, appliedOffset, appliedRotation, WorldPortalRenderer.getActiveThirdPersonDistance(entity, partialTick), partialTick);
          }


          GlStateManager.enableTexture2D();
        } 

        drawPortalBorderAndOutline(self, renderFront, renderOutline, partialTick, renderPass);

        GlStateManager.popMatrix(); continue;
      } 
      if (renderPass == 1 && renderFront) {

        GlStateManager.pushMatrix();
        double offsetX = (self.getPosition()).x - selfTe.getPos().getX();
        double offsetY = (self.getPosition()).y - selfTe.getPos().getY();
        double offsetZ = (self.getPosition()).z - selfTe.getPos().getZ();
        GlStateManager.translated(x + offsetX, y + offsetY, z + offsetZ);


        drawPortalBorderAndOutline(self, true, false, partialTick, renderPass);

        GlStateManager.popMatrix();
      } 
    } 
    if (mc.gameSettings.thirdPersonView == 2)
    {
      GlStateManager.popMatrix();
    }
  }


  public void drawPortalBorderAndOutline(PortalPlacement self, boolean renderFront, boolean renderOutline, float partialTick, int pass) {
    GlStateManager.pushMatrix();


    GlStateManager.enableBlend();
    GlStateManager.blendFuncSeparate(770, 771, 1, 0);
    GlStateManager.disableNormalize();
    GlStateManager.disableLighting();
    GlStateManager.alphaFunc(516, 0.005F);

    float r = ((self.getPortal()).colour >> 16 & 0xFF) / 255.0F, g = ((self.getPortal()).colour >> 8 & 0xFF) / 255.0F, b = ((self.getPortal()).colour & 0xFF) / 255.0F;
    GlStateManager.color3f(r, g, b);

    float sizeProg = MathHelper.clamp(((self.time - 1) + partialTick) / 5.0F, 0.0F, 1.0F);

    float scaleX = 1.0F * self.getWidth() * sizeProg;
    float scaleY = 1.0F * self.getHeight() * sizeProg;
    float scaleZ = 0.95F;
    double pushback = -0.49D;

    int horiOrient = ((self.getFaceOn().getAxis() == EnumFacing.Axis.Y) ? self.getUpDir() : self.getFaceOn()).getOpposite().getHorizontalIndex();
    GlStateManager.rotatef(((self.getFaceOn().getIndex() > 0) ? 180.0F : 0.0F) + -horiOrient * 90.0F, 0.0F, 1.0F, 0.0F);
    if (self.getFaceOn().getAxis() == EnumFacing.Axis.Y) {

      GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotatef((self.getFaceOn() == EnumFacing.UP) ? -90.0F : 90.0F, 1.0F, 0.0F, 0.0F);
    } 
    GlStateManager.translated(0.0D, 0.0D, pushback);
    GlStateManager.scaled(scaleX, scaleY, scaleZ);

    if (renderFront)
    {

      if (PortalGun.config.fancyPortals != 1 || !drawFrontShader(self, r, g, b, partialTick, pass)) {

        bindTexture(self.hasPair() ? texPortalOpen : texPortalClosed);
        drawTextureGradient(r, g, b);
      } 
    }
    if (WorldPortalRenderer.renderLevel == 0 && renderOutline) {

      GlStateManager.disableCull();
      GlStateManager.translated(0.0D, 0.0D, 0.0025D);
      bindTexture((PortalGun.config.fancyPortals == 1) ? texPortalOutlineFancy : texPortalOutline);
      if (RendererHelper.canUseStencils()) {


        GL11.glEnable(2960);
        GlStateManager.colorMask(false, false, false, false);
        GlStateManager.depthMask(false);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        GL11.glStencilFunc(519, iChunUtil.config.stencilValue, 255);
        GL11.glStencilOp(7680, 7681, 7680);
        GL11.glStencilMask(255);

        GL11.glClearStencil(0);
        GlStateManager.clear(1024);

        GlStateManager.disableTexture2D();
        drawPlane(1.0D);
        GlStateManager.enableTexture2D();

        GL11.glStencilMask(0);
        GL11.glStencilFunc(514, iChunUtil.config.stencilValue, 255);

        GlStateManager.colorMask(true, true, true, true);

        GlStateManager.color3f(r, g, b);

        GlStateManager.depthMask(false);
        GlStateManager.disableDepthTest();
        drawTextureGradient(r, g, b);
        GlStateManager.enableDepthTest();
        GlStateManager.depthMask(true);

        GL11.glDisable(2960);
      }
      else if (!renderFront) {

        GlStateManager.depthMask(false);
        GlStateManager.disableDepthTest();
        drawTextureGradient(r, g, b);
        GlStateManager.enableDepthTest();
        GlStateManager.depthMask(true);
      } 
      GlStateManager.enableCull();
    } 

    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);

    GlStateManager.alphaFunc(516, 0.1F);
    GlStateManager.enableLighting();
    GlStateManager.enableNormalize();
    GlStateManager.disableBlend();

    GlStateManager.popMatrix();
  }

  private int shader = -1;
  private PortalShaderCallback shaderCallback;

  private class PortalShaderCallback
    implements ShaderHelper.IShaderCallback {
    private int indexCloseAlpha = -1;
    private int indexColorR = -1;
    private int indexColorG = -1;
    private int indexColorB = -1;
    private int indexTime = -1;
    private int indexPass = -1;

    private float time = 0.0F;
    private float r = 1.0F;
    private float g = 1.0F;
    private float b = 1.0F;
    private float closeAlpha = 1.0F;
    private int pass = 0;


    private void set(float time, float r, float g, float b, float closeAlpha, int pass) {
      this.time = time;
      this.r = r;
      this.g = g;
      this.b = b;
      this.closeAlpha = closeAlpha;
      this.pass = pass;
    }


    public void init(int shader) {
      this.indexCloseAlpha = ARBShaderObjects.glGetUniformLocationARB(shader, "closeAlpha");
      this.indexColorR = ARBShaderObjects.glGetUniformLocationARB(shader, "theColorR");
      this.indexColorG = ARBShaderObjects.glGetUniformLocationARB(shader, "theColorG");
      this.indexColorB = ARBShaderObjects.glGetUniformLocationARB(shader, "theColorB");
      this.indexTime = ARBShaderObjects.glGetUniformLocationARB(shader, "time");
      this.indexPass = ARBShaderObjects.glGetUniformLocationARB(shader, "pass");
    }


    public void call(int shader, boolean newFrame) {
      GL20.glUniform1f(this.indexCloseAlpha, this.closeAlpha);
      GL20.glUniform1f(this.indexColorR, this.r);
      GL20.glUniform1f(this.indexColorG, this.g);
      GL20.glUniform1f(this.indexColorB, this.b);
      GL20.glUniform1f(this.indexTime, this.time);
      GL20.glUniform1i(this.indexPass, this.pass);
    }

    private PortalShaderCallback() {} }

  private boolean drawFrontShader(PortalPlacement self, float r, float g, float b, float partialTick, int pass) {
    boolean shadersSupported = ShaderHelper.supportsShaders();
    if (shadersSupported)
    {
      if (this.shader < 0)
      {
        if (this.shader == -1) {


          try {
            InputStream stream = PortalGun.class.getResourceAsStream("/assets/portalgun/shaders/portal.fsh");
            String shaderString = IOUtils.toString(stream, "UTF-8");
            stream.close();
            this.shader = ShaderHelper.createProgram(null, shaderString);


            if (this.shader == -1 || this.shader == 0)
            {
              this.shader = -2;
              shadersSupported = false;
            }
            else
            {
              this.shaderCallback = new PortalShaderCallback();
              this.shaderCallback.init(this.shader);
            }

          } catch (Exception e) {

            shadersSupported = false;
          }

        } else {

          shadersSupported = false;
        } 
      }
    }
    if (shadersSupported) {

      this.shaderCallback.set(((self.time + self.getPos().getX() + self.getPos().getY() + self.getPos().getZ() + self.getFaceOn().getIndex()) + iChunUtil.eventHandlerClient.renderTick) / 20.0F % 3600.0F, r, g, b, 


          self.hasPair() ? MathHelper.clamp(1.0F - (self.pairTime + partialTick) / 5.0F, 0.0F, 1.0F) : 1.0F, pass);

      if (pass == 1)
      {
        GlStateManager.disableCull();
      }
      ShaderHelper.useShader(this.shader, this.shaderCallback);
      drawPlane(2.45D);
      ShaderHelper.releaseShader();
      if (pass == 1)
      {
        GlStateManager.enableCull();
      }
    } 
    return shadersSupported;
  }


  public void drawPlane(double mult) {
    Tessellator tessellator = Tessellator.getInstance();
    BufferBuilder bufferbuilder = tessellator.getBuffer();
    bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX);
    bufferbuilder.pos(-0.5D * mult, -0.5D * mult, 0.0D).tex(0.0D, 0.0D).endVertex();
    bufferbuilder.pos(0.5D * mult, -0.5D * mult, 0.0D).tex(1.0D, 0.0D).endVertex();
    bufferbuilder.pos(0.5D * mult, 0.5D * mult, 0.0D).tex(1.0D, 1.0D).endVertex();
    bufferbuilder.pos(-0.5D * mult, 0.5D * mult, 0.0D).tex(0.0D, 1.0D).endVertex();
    tessellator.draw();
  }


  public void drawTextureGradient(float r, float g, float b) {
    GlStateManager.shadeModel(7425);
    Tessellator tessellator = Tessellator.getInstance();
    BufferBuilder bufferbuilder = tessellator.getBuffer();
    bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
    float brightness = 1.6F;
    float r1 = MathHelper.clamp(r * brightness, 0.0F, 1.0F);
    float g1 = MathHelper.clamp(g * brightness, 0.0F, 1.0F);
    float b1 = MathHelper.clamp(b * brightness, 0.0F, 1.0F);
    bufferbuilder.pos(-0.5D, -0.5D, 0.0D).tex(0.0D, 0.0D).color(r1, g1, b1, 1.0F).endVertex();
    bufferbuilder.pos(0.5D, -0.5D, 0.0D).tex(1.0D, 0.0D).color(r1, g1, b1, 1.0F).endVertex();
    bufferbuilder.pos(0.5D, 0.5D, 0.0D).tex(1.0D, 1.0D).color(r, g, b, 1.0F).endVertex();
    bufferbuilder.pos(-0.5D, 0.5D, 0.0D).tex(0.0D, 1.0D).color(r, g, b, 1.0F).endVertex();
    tessellator.draw();
    GlStateManager.shadeModel(7424);
  }
}
