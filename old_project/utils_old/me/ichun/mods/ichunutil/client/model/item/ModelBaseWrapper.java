/*     */ package me.ichun.mods.ichunutil.client.model.item;
/*     */ 
/*     */ import com.google.common.collect.ImmutableList;
/*     */ import java.util.Collections;
/*     */ import java.util.List;
/*     */ import javax.annotation.Nonnull;
/*     */ import javax.annotation.Nullable;
/*     */ import javax.vecmath.Matrix4f;
/*     */ import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.renderer.BufferBuilder;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.Tessellator;
/*     */ import net.minecraft.client.renderer.block.model.BakedQuad;
/*     */ import net.minecraft.client.renderer.block.model.IBakedModel;
/*     */ import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
/*     */ import net.minecraft.client.renderer.block.model.ItemOverrideList;
/*     */ import net.minecraft.client.renderer.texture.TextureAtlasSprite;
/*     */ import net.minecraft.client.renderer.texture.TextureMap;
/*     */ import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
/*     */ import net.minecraft.client.renderer.vertex.VertexFormat;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.common.ForgeModContainer;
/*     */ import org.apache.commons.lang3.tuple.Pair;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ModelBaseWrapper
/*     */   implements IBakedModel
/*     */ {
/*  40 */   private static final List<BakedQuad> DUMMY_LIST = Collections.emptyList();
/*     */   
/*     */   @Nonnull
/*     */   private final IModelBase modelBase;
/*     */   private final Pair<IBakedModel, Matrix4f> selfPair;
/*     */   @Nonnull
/*  46 */   private VertexFormat defaultVertexFormat = DefaultVertexFormats.field_176599_b;
/*     */   
/*     */   private boolean isItemDualHanded = false;
/*     */   
/*     */   private boolean disableRender = false;
/*     */   
/*     */   private ItemCameraTransforms.TransformType currentPerspective;
/*     */   
/*     */   private ItemStack lastStack;
/*     */   private EntityLivingBase lastEntity;
/*     */   
/*     */   public ModelBaseWrapper(@Nonnull IModelBase renderer) {
/*  58 */     this.modelBase = renderer;
/*  59 */     this.selfPair = Pair.of(this, null);
/*     */   }
/*     */ 
/*     */   
/*     */   public ModelBaseWrapper(@Nonnull IModelBase renderer, @Nonnull VertexFormat defVertexFormat) {
/*  64 */     this(renderer);
/*  65 */     this.defaultVertexFormat = defVertexFormat;
/*     */   }
/*     */ 
/*     */   
/*     */   public ModelBaseWrapper setItemDualHanded() {
/*  70 */     this.isItemDualHanded = true;
/*  71 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setDisableRender(boolean disable) {
/*  76 */     this.disableRender = disable;
/*     */   }
/*     */ 
/*     */   
/*     */   public void handleBlockState(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
/*  81 */     this.modelBase.handleBlockState(state, side, rand);
/*     */   }
/*     */ 
/*     */   
/*     */   public void bindTexture(@Nonnull ResourceLocation rs) {
/*  86 */     Minecraft.func_71410_x().func_110434_K().func_110577_a(rs);
/*     */   }
/*     */ 
/*     */   
/*     */   protected void rebindTexture() {
/*  91 */     Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110575_b);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public List<BakedQuad> func_188616_a(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
/*  97 */     if (side != null || (!(Tessellator.func_178181_a().func_178180_c()).field_179010_r && !ForgeModContainer.allowEmissiveItems))
/*     */     {
/*  99 */       return DUMMY_LIST;
/*     */     }
/*     */     
/* 102 */     handleBlockState(state, side, rand);
/*     */     
/* 104 */     if (!this.disableRender) {
/*     */       
/* 106 */       Tessellator tessellator = Tessellator.func_178181_a();
/* 107 */       boolean isDrawing = (tessellator.func_178180_c()).field_179010_r;
/* 108 */       if (isDrawing)
/*     */       {
/* 110 */         tessellator.func_78381_a();
/*     */       }
/*     */ 
/*     */       
/* 114 */       GlStateManager.func_179094_E();
/* 115 */       GlStateManager.func_179137_b(0.5D, 0.5D, 0.5D);
/* 116 */       GlStateManager.func_179152_a(-1.0F, -1.0F, 1.0F);
/*     */       
/* 118 */       bindTexture(this.modelBase.getTexture());
/* 119 */       this.modelBase.renderModel(iChunUtil.eventHandlerClient.renderTick);
/* 120 */       this.modelBase.postRender();
/* 121 */       rebindTexture();
/*     */       
/* 123 */       GlStateManager.func_179121_F();
/*     */ 
/*     */       
/* 126 */       this.currentPerspective = null;
/* 127 */       this.lastStack = null;
/* 128 */       this.lastEntity = null;
/*     */       
/* 130 */       if (isDrawing) {
/*     */         
/* 132 */         BufferBuilder bufferbuilder = tessellator.func_178180_c();
/* 133 */         bufferbuilder.func_181668_a(7, this.defaultVertexFormat);
/*     */       } 
/*     */     } 
/*     */     
/* 137 */     return DUMMY_LIST;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_177555_b() {
/* 143 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_177556_c() {
/* 149 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_188618_c() {
/* 155 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public TextureAtlasSprite func_177554_e() {
/* 161 */     return Minecraft.func_71410_x().func_147117_R().func_174944_f();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public ItemCameraTransforms func_177552_f() {
/* 167 */     return this.modelBase.getCameraTransforms();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType cameraTransformType) {
/* 173 */     this.currentPerspective = cameraTransformType;
/*     */     
/* 175 */     Pair<? extends IBakedModel, Matrix4f> pair = this.modelBase.handlePerspective(cameraTransformType, this.selfPair);
/*     */     
/* 177 */     if (this.modelBase.useVanillaCameraTransform()) {
/*     */       
/* 179 */       boolean isLeft = isLeftHand(cameraTransformType);
/* 180 */       if (this.isItemDualHanded && isFirstPerson(this.currentPerspective) && this.lastEntity instanceof net.minecraft.entity.player.EntityPlayer && ItemRenderingHelper.dualHandedAnimationRight > 0) {
/*     */         
/* 182 */         float prog = (float)Math.sin(MathHelper.func_76131_a((isLeft ? EntityHelper.interpolateValues(ItemRenderingHelper.prevDualHandedAnimationLeft, ItemRenderingHelper.dualHandedAnimationLeft, iChunUtil.eventHandlerClient.renderTick) : EntityHelper.interpolateValues(ItemRenderingHelper.prevDualHandedAnimationRight, ItemRenderingHelper.dualHandedAnimationRight, iChunUtil.eventHandlerClient.renderTick)) / ItemRenderingHelper.dualHandedAnimationTime, 0.0F, 1.0F) * Math.PI / 4.0D);
/* 183 */         GlStateManager.func_179114_b(30.0F * prog, -1.0F, 0.0F, 0.0F);
/* 184 */         GlStateManager.func_179109_b(0.0F, -0.1F * prog, 0.3F * prog);
/* 185 */         GlStateManager.func_179114_b((isLeft ? -35.0F : 35.0F) * prog, 0.0F, 1.0F, 0.0F);
/*     */       } 
/*     */       
/* 188 */       ItemCameraTransforms.func_188034_a(func_177552_f().func_181688_b(cameraTransformType), isLeft);
/*     */     } 
/* 190 */     return pair;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public ItemOverrideList func_188617_f() {
/* 196 */     return ItemOverrideListHandler.INSTANCE.setModelBaseWrapper(this);
/*     */   }
/*     */   
/*     */   private static final class ItemOverrideListHandler
/*     */     extends ItemOverrideList {
/* 201 */     private static final ItemOverrideListHandler INSTANCE = new ItemOverrideListHandler();
/*     */     private ModelBaseWrapper modelBaseWrapper;
/*     */     
/*     */     private ItemOverrideListHandler() {
/* 205 */       super((List)ImmutableList.of());
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     private ItemOverrideListHandler setModelBaseWrapper(ModelBaseWrapper model) {
/* 212 */       this.modelBaseWrapper = model;
/* 213 */       return this;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public IBakedModel handleItemState(IBakedModel originalModel, ItemStack stack, World world, EntityLivingBase entity) {
/* 219 */       this.modelBaseWrapper.lastStack = stack;
/* 220 */       this.modelBaseWrapper.lastEntity = entity;
/* 221 */       this.modelBaseWrapper.modelBase.handleItemState(stack, world, entity);
/* 222 */       return originalModel;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isFirstPerson(ItemCameraTransforms.TransformType type) {
/* 228 */     return (type == ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND || type == ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isThirdPerson(ItemCameraTransforms.TransformType type) {
/* 233 */     return (type == ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND || type == ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isEntityRender(ItemCameraTransforms.TransformType type) {
/* 238 */     return (isFirstPerson(type) || isThirdPerson(type));
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isLeftHand(ItemCameraTransforms.TransformType type) {
/* 243 */     return (type == ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND || type == ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isRightHand(ItemCameraTransforms.TransformType type) {
/* 248 */     return (type == ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND || type == ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isItemRender(ItemCameraTransforms.TransformType type) {
/* 253 */     return (type == null || type == ItemCameraTransforms.TransformType.GUI || type == ItemCameraTransforms.TransformType.GROUND || type == ItemCameraTransforms.TransformType.NONE);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/model/item/ModelBaseWrapper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */