package me.ichun.mods.ichunutil.common.module.worldportals.client.render.world;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.chunk.IRenderChunkWorldPortal;
import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.factory.ListChunkFactory;
import me.ichun.mods.ichunutil.common.module.worldportals.client.render.world.factory.VboChunkFactory;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.EntityTransformationStack;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ChunkRenderContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderList;
import net.minecraft.client.renderer.VboRenderList;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

public class RenderGlobalProxy extends RenderGlobal {
  private static final int FULL_BRIGHTNESS = 15728880;

  public HashMap<WorldPortal, ViewFrustum> usedViewFrustums = new HashMap<>();
  public ArrayList<ViewFrustum> freeViewFrustums = new ArrayList<>();

  public float playerPrevYaw;

  public float playerPrevPitch;
  public float playerYaw;
  public float playerPitch;
  public float playerPrevHeadYaw;
  public float playerHeadYaw;
  public float playerPrevRenderYawOffset;
  public float playerRenderYawOffset;
  public double playerPosX;
  public double playerPosY;
  public double playerPosZ;
  public double playerPrevPosX;
  public double playerPrevPosY;
  public double playerPrevPosZ;
  public double playerLastTickX;
  public double playerLastTickY;
  public double playerLastTickZ;
  public boolean released;

  public RenderGlobalProxy(Minecraft mcIn) {
    super(mcIn);

    if (this.vboEnabled) {

      this.renderContainer = (ChunkRenderContainer)new VboRenderList();
      this.renderChunkFactory = (IRenderChunkFactory)new VboChunkFactory();
    }
    else {

      this.renderContainer = (ChunkRenderContainer)new RenderList();
      this.renderChunkFactory = (IRenderChunkFactory)new ListChunkFactory();
    } 
  }


  public void loadRenderers() {
    if (this.world != null) {

      if (this.renderDispatcher == null)
      {
        this.renderDispatcher = new ChunkRenderDispatcher();
      }

      this.displayListEntitiesDirty = true;
      Blocks.LEAVES.setGraphicsLevel(this.mc.gameSettings.fancyGraphics);
      Blocks.LEAVES2.setGraphicsLevel(this.mc.gameSettings.fancyGraphics);
      this.renderDistanceChunks = this.mc.gameSettings.renderDistanceChunks;
      boolean flag = this.vboEnabled;
      this.vboEnabled = OpenGlHelper.useVbo();

      if (flag && !this.vboEnabled) {

        this.renderContainer = (ChunkRenderContainer)new RenderList();
        this.renderChunkFactory = (IRenderChunkFactory)new ListChunkFactory();
      }
      else if (!flag && this.vboEnabled) {

        this.renderContainer = (ChunkRenderContainer)new VboRenderList();
        this.renderChunkFactory = (IRenderChunkFactory)new VboChunkFactory();
      } 

      if (flag != this.vboEnabled) {

        generateStars();
        generateSky();
        generateSky2();
      } 

      cleanViewFrustums();

      stopChunkUpdates();

      synchronized (this.setTileEntities) {

        this.setTileEntities.clear();
      } 

      this.renderEntitiesStartupCounter = 2;
    } 
  }


  public void cleanViewFrustums() {
    for (Map.Entry<WorldPortal, ViewFrustum> e : this.usedViewFrustums.entrySet()) {

      ((ViewFrustum)e.getValue()).deleteGlResources();
      if (e.getValue() == this.viewFrustum)
      {
        this.viewFrustum = null;
      }
    } 
    this.usedViewFrustums.clear();
    for (ViewFrustum frustum : this.freeViewFrustums) {

      frustum.deleteGlResources();
      if (frustum == this.viewFrustum)
      {
        this.viewFrustum = null;
      }
    } 
    this.freeViewFrustums.clear();
    if (this.viewFrustum != null)
    {
      this.viewFrustum.deleteGlResources();
    }
    this.freeViewFrustums.add(new ViewFrustum((World)this.world, this.mc.gameSettings.renderDistanceChunks, this, this.renderChunkFactory));
    this.viewFrustum = this.freeViewFrustums.get(0);
  }


  public void releaseViewFrustum(WorldPortal pm) {
    ViewFrustum vf = this.usedViewFrustums.get(pm);
    if (vf != null) {

      this.freeViewFrustums.add(vf);
      this.usedViewFrustums.remove(pm);
    } 
  }


  public void bindViewFrustum(WorldPortal pm) {
    ViewFrustum vf = this.usedViewFrustums.get(pm);
    if (vf == null) {

      if (this.freeViewFrustums.isEmpty()) {

        vf = new ViewFrustum((World)this.world, this.mc.gameSettings.renderDistanceChunks, this, this.renderChunkFactory);
      }
      else {

        vf = this.freeViewFrustums.get(0);
        this.freeViewFrustums.remove(0);
      } 
      this.usedViewFrustums.put(pm, vf);

      if (this.world != null) {

        Entity entity = this.mc.getRenderViewEntity();

        if (entity != null) {

          vf.updateChunkPositions(entity.posX, entity.posZ);
          for (RenderChunk renderChunk : vf.renderChunks)
          {
            renderChunk.setNeedsUpdate(false);
          }
        } 
      } 
    } 
    this.viewFrustum = vf;
    for (RenderChunk renderChunk : this.viewFrustum.renderChunks) {


      if (renderChunk instanceof IRenderChunkWorldPortal) {

        ((IRenderChunkWorldPortal)renderChunk).setCurrentPositionsAndFaces(pm.getPos(), pm.getFaceOn());
        if (pm.getPair() != null)
        {
          ((IRenderChunkWorldPortal)renderChunk).setNoCull(!pm.getPair().getCullRender());
        }
      } 
    } 
  }


  public void storePlayerInfo() {
    this.playerPrevYaw = this.mc.player.prevRotationYaw;
    this.playerPrevPitch = this.mc.player.prevRotationPitch;
    this.playerYaw = this.mc.player.rotationYaw;
    this.playerPitch = this.mc.player.rotationPitch;
    this.playerPrevHeadYaw = this.mc.player.prevRotationYawHead;
    this.playerHeadYaw = this.mc.player.rotationYawHead;
    this.playerPrevRenderYawOffset = this.mc.player.prevRenderYawOffset;
    this.playerRenderYawOffset = this.mc.player.renderYawOffset;
    this.playerPosX = this.mc.player.posX;
    this.playerPosY = this.mc.player.posY;
    this.playerPosZ = this.mc.player.posZ;
    this.playerPrevPosX = this.mc.player.prevPosX;
    this.playerPrevPosY = this.mc.player.prevPosY;
    this.playerPrevPosZ = this.mc.player.prevPosZ;
    this.playerLastTickX = this.mc.player.lastTickPosX;
    this.playerLastTickY = this.mc.player.lastTickPosY;
    this.playerLastTickZ = this.mc.player.lastTickPosZ;
  }


  public void renderEntities(Entity renderViewEntity, ICamera camera, float partialTicks) {
    renderEntities(renderViewEntity, camera, partialTicks, (WorldPortal)null, (WorldPortal)null);
  }


  public void renderEntities(Entity renderViewEntity, ICamera camera, float partialTicks, @Nullable WorldPortal portal, @Nullable WorldPortal pair) {
    int pass = MinecraftForgeClient.getRenderPass();
    if (this.renderEntitiesStartupCounter > 0) {

      if (pass > 0) {
        return;
      }

      this.renderEntitiesStartupCounter--;
    }
    else {

      double d0 = renderViewEntity.prevPosX + (renderViewEntity.posX - renderViewEntity.prevPosX) * partialTicks;
      double d1 = renderViewEntity.prevPosY + (renderViewEntity.posY - renderViewEntity.prevPosY) * partialTicks;
      double d2 = renderViewEntity.prevPosZ + (renderViewEntity.posZ - renderViewEntity.prevPosZ) * partialTicks;
      TileEntityRendererDispatcher.instance.prepare((World)this.world, this.mc.getTextureManager(), this.mc.fontRenderer, this.mc.getRenderViewEntity(), this.mc.objectMouseOver, partialTicks);
      this.renderManager.cacheActiveRenderInfo((World)this.world, this.mc.fontRenderer, this.mc.getRenderViewEntity(), this.mc.pointedEntity, this.mc.gameSettings, partialTicks);
      if (pass == 0) {

        this.countEntitiesTotal = 0;
        this.countEntitiesRendered = 0;
        this.countEntitiesHidden = 0;
      } 
      Entity entity = this.mc.getRenderViewEntity();
      double d3 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
      double d4 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
      double d5 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
      TileEntityRendererDispatcher.staticPlayerX = d3;
      TileEntityRendererDispatcher.staticPlayerY = d4;
      TileEntityRendererDispatcher.staticPlayerZ = d5;
      this.renderManager.setRenderPosition(d3, d4, d5);
      this.mc.entityRenderer.enableLightmap();
      List<Entity> list = this.world.getLoadedEntityList();
      if (pass == 0)
      {
        this.countEntitiesTotal = list.size();
      }

      for (int i = 0; i < this.world.weatherEffects.size(); i++) {

        Entity entity1 = this.world.weatherEffects.get(i);
        if ((pair == null || shouldRenderEntity(entity1, pair)) && entity1.shouldRenderInPass(pass)) {


          this.countEntitiesRendered++;

          if (entity1.isInRangeToRender3d(d0, d1, d2))
          {
            this.renderManager.renderEntityStatic(entity1, partialTicks, false);
          }
        } 
      } 
        List<Entity> list1 = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();
        Set<Entity> handledEntities = new HashSet<>();
        Set<Entity> portalCopyEntities = new HashSet<>();

      float prevYaw = this.mc.player.prevRotationYaw;
      float prevPitch = this.mc.player.prevRotationPitch;
      float yaw = this.mc.player.rotationYaw;
      float pitch = this.mc.player.rotationPitch;
      float prevYawHead = this.mc.player.prevRotationYawHead;
      float yawHead = this.mc.player.rotationYawHead;
      float prevRenderYawOffset = this.mc.player.prevRenderYawOffset;
      float renderYawOffset = this.mc.player.renderYawOffset;
      double posX = this.mc.player.posX;
      double posY = this.mc.player.posY;
      double posZ = this.mc.player.posZ;
      double prevPosX = this.mc.player.prevPosX;
      double prevPosY = this.mc.player.prevPosY;
      double prevPosZ = this.mc.player.prevPosZ;
      double lastX = this.mc.player.lastTickPosX;
      double lastY = this.mc.player.lastTickPosY;
      double lastZ = this.mc.player.lastTickPosZ;

      this.mc.player.prevRotationYaw = this.playerPrevYaw;
      this.mc.player.prevRotationPitch = this.playerPrevPitch;
      this.mc.player.rotationYaw = this.playerYaw;
      this.mc.player.rotationPitch = this.playerPitch;
      this.mc.player.prevRotationYawHead = this.playerPrevHeadYaw;
      this.mc.player.rotationYawHead = this.playerHeadYaw;
      this.mc.player.prevRenderYawOffset = this.playerPrevRenderYawOffset;
      this.mc.player.renderYawOffset = this.playerRenderYawOffset;
      this.mc.player.posX = this.playerPosX;
      this.mc.player.posY = this.playerPosY;
      this.mc.player.posZ = this.playerPosZ;
      this.mc.player.prevPosX = this.playerPrevPosX;
      this.mc.player.prevPosY = this.playerPrevPosY;
      this.mc.player.prevPosZ = this.playerPrevPosZ;
      this.mc.player.lastTickPosX = this.playerLastTickX;
      this.mc.player.lastTickPosY = this.playerLastTickY;
      this.mc.player.lastTickPosZ = this.playerLastTickZ;

      boolean handledThirdPersonPortalPlayer = false;
      if (portal != null && pair != null && isThirdPersonPortalPlayer(this.mc.player))
      {
        handledThirdPersonPortalPlayer = true;
        renderEntityForPortalPass(this.mc.player, entity, camera, partialTicks, pass, portal, pair, d0, d1, d2, d3, d4, d5, list1, list2, portalCopyEntities);
      }

      for (RenderGlobal.ContainerLocalRenderInformation renderglobal$containerlocalrenderinformation : this.renderInfos) {

        Chunk chunk = this.world.getChunkFromBlockCoords(renderglobal$containerlocalrenderinformation.renderChunk.getPosition());
        ClassInheritanceMultiMap<Entity> classinheritancemultimap = chunk.getEntityLists()[renderglobal$containerlocalrenderinformation.renderChunk.getPosition().getY() / 16];

        if (!classinheritancemultimap.isEmpty())
        {
            for (Entity entity2 : classinheritancemultimap) {
              if (handledThirdPersonPortalPlayer && entity2 == this.mc.player)
              {
                continue;
              }
              if (handledEntities.add(entity2))
              {
                renderEntityForPortalPass(entity2, entity, camera, partialTicks, pass, portal, pair, d0, d1, d2, d3, d4, d5, list1, list2, portalCopyEntities);
              }
            }
          }
        }
        if (portal != null && pair != null && pass == 0) {

          renderPortalScanEntityCopies(portal.lastScanEntities, portalCopyEntities, partialTicks, pass, portal, pair);
          renderPortalNearbyEntityCopies(portal, portalCopyEntities, partialTicks, pass, pair);
        }

      if (!list2.isEmpty())
      {
        for (Entity entity3 : list2)
        {
          this.renderManager.renderMultipass(entity3, partialTicks);
        }
      }

      if (isRenderEntityOutlines() && (!list1.isEmpty() || this.entityOutlinesRendered)) {

        this.entityOutlineFramebuffer.framebufferClear();
        this.entityOutlinesRendered = !list1.isEmpty();

        if (!list1.isEmpty()) {

          GlStateManager.depthFunc(519);
          GlStateManager.disableFog();
          this.entityOutlineFramebuffer.bindFramebuffer(false);
          RenderHelper.disableStandardItemLighting();
          this.renderManager.setRenderOutlines(true);

          for (int j = 0; j < list1.size(); j++)
          {
            this.renderManager.renderEntityStatic(list1.get(j), partialTicks, false);
          }

          this.renderManager.setRenderOutlines(false);
          RenderHelper.enableStandardItemLighting();
          GlStateManager.depthMask(false);
          this.entityOutlineShader.render(partialTicks);
          GlStateManager.enableLighting();
          GlStateManager.depthMask(true);
          GlStateManager.enableFog();
          GlStateManager.enableBlend();
          GlStateManager.enableColorMaterial();
          GlStateManager.depthFunc(515);
          GlStateManager.enableDepth();
          GlStateManager.enableAlpha();
        } 

        this.mc.getFramebuffer().bindFramebuffer(false);
      } 

      this.mc.player.prevRotationYaw = prevYaw;
      this.mc.player.prevRotationPitch = prevPitch;
      this.mc.player.rotationYaw = yaw;
      this.mc.player.rotationPitch = pitch;
      this.mc.player.prevRotationYawHead = prevYawHead;
      this.mc.player.rotationYawHead = yawHead;
      this.mc.player.prevRenderYawOffset = prevRenderYawOffset;
      this.mc.player.renderYawOffset = renderYawOffset;
      this.mc.player.posX = posX;
      this.mc.player.posY = posY;
      this.mc.player.posZ = posZ;
      this.mc.player.prevPosX = prevPosX;
      this.mc.player.prevPosY = prevPosY;
      this.mc.player.prevPosZ = prevPosZ;
      this.mc.player.lastTickPosX = lastX;
      this.mc.player.lastTickPosY = lastY;
      this.mc.player.lastTickPosZ = lastZ;

      RenderHelper.enableStandardItemLighting();

      TileEntityRendererDispatcher.instance.preDrawBatch();
      for (RenderGlobal.ContainerLocalRenderInformation renderglobal$containerlocalrenderinformation1 : this.renderInfos) {

        List<TileEntity> list3 = renderglobal$containerlocalrenderinformation1.renderChunk.getCompiledChunk().getTileEntities();

        if (!list3.isEmpty())
        {
          for (TileEntity tileentity2 : list3) {

            if (!tileentity2.shouldRenderInPass(pass) || !camera.isBoundingBoxInFrustum(tileentity2.getRenderBoundingBox())) {
              continue;
            }

            TileEntityRendererDispatcher.instance.render(tileentity2, partialTicks, -1);
          } 
        }
      } 

      synchronized (this.setTileEntities) {

        for (TileEntity tileentity : this.setTileEntities) {

          if (!tileentity.shouldRenderInPass(pass) || !camera.isBoundingBoxInFrustum(tileentity.getRenderBoundingBox())) {
            continue;
          }

          TileEntityRendererDispatcher.instance.render(tileentity, partialTicks, -1);
        } 
      } 
      TileEntityRendererDispatcher.instance.drawBatch(pass);

      preRenderDamagedBlocks();

      for (DestroyBlockProgress destroyblockprogress : this.damagedBlocks.values()) {

        BlockPos blockpos = destroyblockprogress.getPosition();
        TileEntity tileentity1 = this.world.getTileEntity(blockpos);

        if (tileentity1 instanceof TileEntityChest) {

          TileEntityChest tileentitychest = (TileEntityChest)tileentity1;

          if (tileentitychest.adjacentChestXNeg != null) {

            blockpos = blockpos.offset(EnumFacing.WEST);
            tileentity1 = this.world.getTileEntity(blockpos);
          }
          else if (tileentitychest.adjacentChestZNeg != null) {

            blockpos = blockpos.offset(EnumFacing.NORTH);
            tileentity1 = this.world.getTileEntity(blockpos);
          } 
        } 

        Block block = this.world.getBlockState(blockpos).getBlock();

        if (tileentity1 != null && tileentity1.shouldRenderInPass(pass) && tileentity1.canRenderBreaking() && camera.isBoundingBoxInFrustum(tileentity1.getRenderBoundingBox()))
        {
          TileEntityRendererDispatcher.instance.render(tileentity1, partialTicks, destroyblockprogress.getPartialBlockDamage());
        }
      } 

      postRenderDamagedBlocks();
      this.mc.entityRenderer.disableLightmap();
    } 
  }

    private void renderPortalScanEntityCopies(List<Entity> scanEntities, Set<Entity> portalCopyEntities, float partialTicks, int pass, @Nullable WorldPortal portal, @Nullable WorldPortal pair) {
      for (Entity entity : scanEntities) {

        if (entity != null && entity.world == this.world && !entity.isDead)
        {
          renderPortalCutEntityCopy(entity, partialTicks, pass, portal, pair, portalCopyEntities);
        }
      }
    }

    private void renderPortalNearbyEntityCopies(WorldPortal portal, Set<Entity> portalCopyEntities, float partialTicks, int pass, @Nullable WorldPortal pair) {
      for (Entity entity : this.world.getEntitiesWithinAABB(Entity.class, getPortalEntityRenderRange(portal))) {

        if (entity != null && !entity.isDead)
        {
          renderPortalCutEntityCopy(entity, partialTicks, pass, portal, pair, portalCopyEntities);
        }
      }
    }

    private AxisAlignedBB getPortalEntityRenderRange(WorldPortal portal) {
      EnumFacing faceOn = portal.getFaceOn();
      double scanDistance = Math.max(1.0D, portal.getScanDistance());
      return portal.getFlatPlane()
        .expand(faceOn.getFrontOffsetX() * scanDistance, faceOn.getFrontOffsetY() * scanDistance, faceOn.getFrontOffsetZ() * scanDistance)
        .expand(faceOn.getFrontOffsetX() * -scanDistance, faceOn.getFrontOffsetY() * -scanDistance, faceOn.getFrontOffsetZ() * -scanDistance)
        .grow(1.0D, 1.0D, 1.0D);
    }

    private AxisAlignedBB getEntityRenderBounds(Entity entity) {
      if (isThirdPersonPortalPlayer(entity) && WorldPortalRenderer.renderLevel > 0) {

        double halfWidth = entity.width / 2.0D;
        return new AxisAlignedBB(entity.posX - halfWidth, entity.posY, entity.posZ - halfWidth, entity.posX + halfWidth, entity.posY + entity.height, entity.posZ + halfWidth);
      }
      return entity.getEntityBoundingBox();
    }

    private boolean isEntityCutByPortal(Entity entity, WorldPortal portal) {
      AxisAlignedBB entityBounds = getEntityRenderBounds(entity);
      return portal.scanRange.intersects(entityBounds) && portal.getPortalInsides(entity).intersects(entityBounds);
    }

    private boolean isPortalSourceCutEntity(Entity entity, @Nullable WorldPortal portal, @Nullable WorldPortal pair) {
      return portal != null && pair != null && (entity != this.mc.player || this.mc.gameSettings.thirdPersonView != 0) && isEntityCutByPortal(entity, portal);
    }

    private boolean renderPortalCutEntityCopy(Entity entity2, float partialTicks, int pass, @Nullable WorldPortal portal, @Nullable WorldPortal pair, Set<Entity> portalCopyEntities) {
      if (!isPortalSourceCutEntity(entity2, portal, pair)) {
        return false;
      }

      if (pass != 0) {
        return true;
      }

      if (portalCopyEntities.add(entity2))
      {
        renderPortalTransformedEntityCopy(entity2, partialTicks, portal, pair);
      }
      return true;
    }

    private void renderPortalTransformedEntityCopy(Entity entity2, float partialTicks, WorldPortal portal, WorldPortal pair) {
      double eePosX = entity2.lastTickPosX + (entity2.posX - entity2.lastTickPosX) * partialTicks;
      double eePosY = entity2.lastTickPosY + (entity2.posY - entity2.lastTickPosY) * partialTicks;
      double eePosZ = entity2.lastTickPosZ + (entity2.posZ - entity2.lastTickPosZ) * partialTicks;

      float portalOffset = getPortalRenderOffset(entity2, portal);
      AxisAlignedBB flatPlane = portal.getTeleportPlane(portalOffset);
      double centerX = (flatPlane.maxX + flatPlane.minX) / 2.0D;
      double centerY = (flatPlane.maxY + flatPlane.minY) / 2.0D;
      double centerZ = (flatPlane.maxZ + flatPlane.minZ) / 2.0D;

      AxisAlignedBB pairFlatPlane = pair.getTeleportPlane(portalOffset);
      double destX = (pairFlatPlane.maxX + pairFlatPlane.minX) / 2.0D;
      double destY = (pairFlatPlane.maxY + pairFlatPlane.minY) / 2.0D;
      double destZ = (pairFlatPlane.maxZ + pairFlatPlane.minZ) / 2.0D;

      double eeEyeY = eePosY + entity2.getEyeHeight();
      float[] appliedOffset = portal.getQuaternionFormula().applyPositionalRotation(new float[] { (float)(eePosX - centerX), (float)(eeEyeY - centerY), (float)(eePosZ - centerZ) });
      float[] appliedRot = portal.getQuaternionFormula().applyRotationalRotation(new float[] { entity2.rotationYaw, entity2.rotationPitch, 0.0F });

      EntityTransformationStack ets = new EntityTransformationStack(entity2);
      ets.translate(destX - eePosX + appliedOffset[0], destY - eePosY - entity2.getEyeHeight() + appliedOffset[1], destZ - eePosZ + appliedOffset[2]);
      ets.rotate(appliedRot[0], appliedRot[1], appliedRot[2]);
      try {
        markThirdPersonPortalPlayerCopy(entity2, pair);
        renderPortalCutEntityStatic(entity2, partialTicks);
      }
      finally {
        ets.pop();
      }
    }

    private float getPortalRenderOffset(Entity entity, WorldPortal portal) {
      if (portal.isAgainstWall() && entity instanceof EntityPlayer) {

        EnumFacing faceOn = portal.getFaceOn();
        AxisAlignedBB flatPlane = portal.getFlatPlane();
        return Math.min(0.05F, (float)Math.abs((flatPlane.minX - entity.posX) * faceOn.getFrontOffsetX() + (flatPlane.minY - entity.posY) * faceOn.getFrontOffsetY() + (flatPlane.minZ - entity.posZ) * faceOn.getFrontOffsetZ()));
      }
      return 0.0F;
    }

    private void renderPortalCutEntityStatic(Entity entity, float partialTicks) {
      double renderX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - this.renderManager.renderPosX;
      double renderY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - this.renderManager.renderPosY;
      double renderZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - this.renderManager.renderPosZ;
      float renderYaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)(FULL_BRIGHTNESS % 65536), (float)(FULL_BRIGHTNESS / 65536));
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      boolean renderShadow = this.renderManager.isRenderShadow();
      this.renderManager.setRenderShadow(false);
      try {
        this.renderManager.renderEntity(entity, renderX, renderY, renderZ, renderYaw, partialTicks, false);
      }
      finally {
        this.renderManager.setRenderShadow(renderShadow);
      }
    }

    private void renderEntityForPortalPass(Entity entity2, Entity viewEntity, ICamera camera, float partialTicks, int pass, @Nullable WorldPortal portal, @Nullable WorldPortal pair, double d0, double d1, double d2, double d3, double d4, double d5, List<Entity> outlineEntities, List<Entity> multipassEntities, Set<Entity> portalCopyEntities) {
      boolean sourceCutEntity = isPortalSourceCutEntity(entity2, portal, pair);
      if (renderPortalCutEntityCopy(entity2, partialTicks, pass, portal, pair, portalCopyEntities)) {
        return;
      }
      boolean pairCutEntity = isPairCutEntity(entity2, pair);

      if ((pair != null && !sourceCutEntity && !pairCutEntity && !shouldRenderEntity(entity2, pair)) || !entity2.shouldRenderInPass(pass)) {
        return;
    }

    boolean flag = (this.renderManager.shouldRender(entity2, camera, d0, d1, d2) || entity2 == this.mc.player || entity2.isRidingOrBeingRiddenBy((Entity)this.mc.player));

    if (flag && (entity2.posY < 0.0D || entity2.posY >= 256.0D || this.world.isBlockLoaded(new BlockPos(entity2)))) {

      this.countEntitiesRendered++;
      boolean disableStencil = shouldDisableStencilForPairCutEntity(entity2, pair, pairCutEntity);
      if (disableStencil)
      {
        GL11.glDisable(2960);
      }
      if (isFirstPersonPortalPlayer(entity2, pair)) {
        renderPortalCutEntityStatic(entity2, partialTicks);
      }
      else {
        if (disableStencil)
        {
          markThirdPersonPortalPlayerCopy(entity2, pair);
        }
        this.renderManager.renderEntityStatic(entity2, partialTicks, false);
      }
      if (disableStencil)
      {
        GL11.glEnable(2960);
      }

      if (isOutlineActive(entity2, viewEntity, camera))
      {
        outlineEntities.add(entity2);
      }

      if (this.renderManager.isRenderMultipass(entity2))
      {
        multipassEntities.add(entity2);
      }
    } 
  }

    private boolean isFirstPersonPortalPlayer(Entity entity, @Nullable WorldPortal pair) {
      return pair != null && entity == this.mc.player && this.mc.gameSettings.thirdPersonView == 0;
    }

    private boolean isThirdPersonPortalPlayer(Entity entity) {
      return entity == this.mc.player && this.mc.gameSettings.thirdPersonView != 0;
    }

    private boolean shouldSkipThirdPersonPortalPlayerCopy(Entity entity, @Nullable WorldPortal destination) {
      return isThirdPersonPortalPlayer(entity) && destination != null && WorldPortalRenderer.hasParentThirdPersonPlayerCopyDestination(destination);
    }

    private void markThirdPersonPortalPlayerCopy(Entity entity, @Nullable WorldPortal destination) {
      if (isThirdPersonPortalPlayer(entity))
      {
        WorldPortalRenderer.markThirdPersonPlayerCopyDestination(destination);
      }
    }

    private boolean isPairCutEntity(Entity entity, @Nullable WorldPortal pair) {
      if (pair == null)
      {
        return false;
      }
      AxisAlignedBB entityBounds = getEntityRenderBounds(entity);
      if (isThirdPersonPortalPlayer(entity))
      {
        return pair.scanRange.intersects(entityBounds) && pair.getPortalInsides(entity).intersects(entityBounds);
      }
      return pair.lastScanEntities.contains(entity) && pair.getPortalInsides(entity).intersects(entityBounds);
    }

    private boolean shouldDisableStencilForPairCutEntity(Entity entity, @Nullable WorldPortal pair, boolean pairCutEntity) {
      return pairCutEntity && !shouldSkipThirdPersonPortalPlayerCopy(entity, pair);
    }


  public boolean shouldRenderEntity(Entity ent, WorldPortal portal) {
    EnumFacing faceOn = portal.getFaceOn();
    AxisAlignedBB entityBounds = getEntityRenderBounds(ent);
    return ((portal.getPair() != null && !portal.getPair().getCullRender()) || ((faceOn.getFrontOffsetX() >= 0 || entityBounds.minX <= (portal.getFlatPlane()).minX) && (faceOn.getFrontOffsetX() <= 0 || entityBounds.maxX >= (portal.getFlatPlane()).minX) && (faceOn
      .getFrontOffsetY() >= 0 || (entityBounds.maxY + entityBounds.minY) / 2.0D <= (portal.getFlatPlane()).minY) && (faceOn
      .getFrontOffsetY() <= 0 || (entityBounds.maxY + entityBounds.minY) / 2.0D >= (portal.getFlatPlane()).minY) && (faceOn
      .getFrontOffsetZ() >= 0 || entityBounds.minZ <= (portal.getFlatPlane()).minZ) && (faceOn.getFrontOffsetZ() <= 0 || entityBounds.maxZ >= (portal.getFlatPlane()).minZ)));
  }


  public void markBlocksForUpdate(int p_184385_1_, int p_184385_2_, int p_184385_3_, int p_184385_4_, int p_184385_5_, int p_184385_6_, boolean p_184385_7_) {
    for (Map.Entry<WorldPortal, ViewFrustum> e : this.usedViewFrustums.entrySet())
    {
      ((ViewFrustum)e.getValue()).markBlocksForUpdate(p_184385_1_, p_184385_2_, p_184385_3_, p_184385_4_, p_184385_5_, p_184385_6_, p_184385_7_);
    }
    for (ViewFrustum frustum : this.freeViewFrustums)
    {
      frustum.markBlocksForUpdate(p_184385_1_, p_184385_2_, p_184385_3_, p_184385_4_, p_184385_5_, p_184385_6_, p_184385_7_);
    }
  }

  public void playRecord(@Nullable SoundEvent soundIn, BlockPos pos) {}

  public void playSoundToAllNearExcept(@Nullable EntityPlayer player, SoundEvent soundIn, SoundCategory category, double x, double y, double z, float volume, float pitch) {}

  public void broadcastSound(int soundID, BlockPos pos, int data) {}

  public void playEvent(EntityPlayer player, int type, BlockPos blockPosIn, int data) {}
}
