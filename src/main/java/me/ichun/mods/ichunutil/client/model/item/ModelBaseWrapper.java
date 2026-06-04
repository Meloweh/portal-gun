package me.ichun.mods.ichunutil.client.model.item;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.iChunUtil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.MissingTextureSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeModContainer;
import org.apache.commons.lang3.tuple.Pair;


public class ModelBaseWrapper
  implements IBakedModel
{
  private static final List<BakedQuad> DUMMY_LIST = Collections.emptyList();

  @Nonnull
  private final IModelBase modelBase;
  private final Pair<IBakedModel, Matrix4f> selfPair;
  @Nonnull
  private VertexFormat defaultVertexFormat = DefaultVertexFormats.ITEM;

  private boolean isItemDualHanded = false;
  private boolean builtInRenderer = false;

  private boolean disableRender = false;

  private ItemCameraTransforms.TransformType currentPerspective;

  private ItemStack lastStack;
  private EntityLivingBase lastEntity;

  public ModelBaseWrapper(@Nonnull IModelBase renderer) {
    this.modelBase = renderer;
    this.selfPair = Pair.of(this, null);
  }


  public ModelBaseWrapper(@Nonnull IModelBase renderer, @Nonnull VertexFormat defVertexFormat) {
    this(renderer);
    this.defaultVertexFormat = defVertexFormat;
  }


  public ModelBaseWrapper setItemDualHanded() {
    this.isItemDualHanded = true;
    return this;
  }


  public ModelBaseWrapper setBuiltInRenderer() {
    this.builtInRenderer = true;
    return this;
  }


  public void setDisableRender(boolean disable) {
    this.disableRender = disable;
  }


  public void handleBlockState(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
    this.modelBase.handleBlockState(state, side, rand);
  }


  public void bindTexture(@Nonnull ResourceLocation rs) {
    Minecraft.getInstance().getTextureManager().bindTexture(rs);
  }


  protected void rebindTexture() {
    Minecraft.getInstance().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
  }


  public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, Random rand) {
    if (side != null || (!(Tessellator.getInstance().getBuffer()).isDrawing && !ForgeModContainer.allowEmissiveItems))
    {
      return DUMMY_LIST;
    }

    handleBlockState(state, side, rand.nextLong());

    if (!this.disableRender) {

      Tessellator tessellator = Tessellator.getInstance();
      boolean isDrawing = (tessellator.getBuffer()).isDrawing;
      if (isDrawing)
      {
        tessellator.draw();
      }


      GlStateManager.pushMatrix();
      GlStateManager.translated(0.5D, 0.5D, 0.5D);
      GlStateManager.scaled(-1.0F, -1.0F, 1.0F);

      bindTexture(this.modelBase.getTexture());
      this.modelBase.renderModel(iChunUtil.eventHandlerClient.renderTick);
      this.modelBase.postRender();
      rebindTexture();

      GlStateManager.popMatrix();


      this.currentPerspective = null;
      this.lastStack = null;
      this.lastEntity = null;

      if (isDrawing) {

        BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(7, this.defaultVertexFormat);
      } 
    } 

    return DUMMY_LIST;
  }


  public boolean isAmbientOcclusion() {
    return true;
  }


  public boolean isGui3d() {
    return true;
  }


  public boolean isBuiltInRenderer() {
    return this.builtInRenderer;
  }


  public TextureAtlasSprite getParticleTexture() {
    return MissingTextureSprite.getSprite();
  }


  public ItemCameraTransforms getItemCameraTransforms() {
    return this.modelBase.getCameraTransforms();
  }


  public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType cameraTransformType) {
    this.currentPerspective = cameraTransformType;

    Pair<? extends IBakedModel, Matrix4f> pair = this.modelBase.handlePerspective(cameraTransformType, this.selfPair);

    if (this.modelBase.useVanillaCameraTransform()) {

      boolean isLeft = isLeftHand(cameraTransformType);
      if (this.isItemDualHanded && isFirstPerson(this.currentPerspective) && this.lastEntity instanceof net.minecraft.entity.player.EntityPlayer && ItemRenderingHelper.dualHandedAnimationRight > 0) {

        float prog = (float)Math.sin(MathHelper.clamp((isLeft ? EntityHelper.interpolateValues(ItemRenderingHelper.prevDualHandedAnimationLeft, ItemRenderingHelper.dualHandedAnimationLeft, iChunUtil.eventHandlerClient.renderTick) : EntityHelper.interpolateValues(ItemRenderingHelper.prevDualHandedAnimationRight, ItemRenderingHelper.dualHandedAnimationRight, iChunUtil.eventHandlerClient.renderTick)) / ItemRenderingHelper.dualHandedAnimationTime, 0.0F, 1.0F) * Math.PI / 4.0D);
        GlStateManager.rotatef(30.0F * prog, -1.0F, 0.0F, 0.0F);
        GlStateManager.translated(0.0F, -0.1F * prog, 0.3F * prog);
        GlStateManager.rotatef((isLeft ? -35.0F : 35.0F) * prog, 0.0F, 1.0F, 0.0F);
      } 

      ItemCameraTransforms.applyTransformSide(getItemCameraTransforms().getTransform(cameraTransformType), isLeft);
    } 
    return pair;
  }


  public ItemOverrideList getOverrides() {
    return ItemOverrideListHandler.INSTANCE.setModelBaseWrapper(this);
  }

  private static final class ItemOverrideListHandler
    extends ItemOverrideList {
    private static final ItemOverrideListHandler INSTANCE = new ItemOverrideListHandler();
    private ModelBaseWrapper modelBaseWrapper;

    private ItemOverrideListHandler() {
      super();
    }


    private ItemOverrideListHandler setModelBaseWrapper(ModelBaseWrapper model) {
      this.modelBaseWrapper = model;
      return this;
    }


    public IBakedModel getModelWithOverrides(IBakedModel originalModel, ItemStack stack, World world, EntityLivingBase entity) {
      this.modelBaseWrapper.lastStack = stack;
      this.modelBaseWrapper.lastEntity = entity;
      this.modelBaseWrapper.modelBase.handleItemState(stack, world, entity);
      return originalModel;
    }
  }


  public static boolean isFirstPerson(ItemCameraTransforms.TransformType type) {
    return (type == ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND || type == ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND);
  }


  public static boolean isThirdPerson(ItemCameraTransforms.TransformType type) {
    return (type == ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND || type == ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
  }


  public static boolean isEntityRender(ItemCameraTransforms.TransformType type) {
    return (isFirstPerson(type) || isThirdPerson(type));
  }


  public static boolean isLeftHand(ItemCameraTransforms.TransformType type) {
    return (type == ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND || type == ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND);
  }


  public static boolean isRightHand(ItemCameraTransforms.TransformType type) {
    return (type == ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND || type == ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
  }


  public static boolean isItemRender(ItemCameraTransforms.TransformType type) {
    return (type == null || type == ItemCameraTransforms.TransformType.GUI || type == ItemCameraTransforms.TransformType.GROUND || type == ItemCameraTransforms.TransformType.NONE);
  }
}
