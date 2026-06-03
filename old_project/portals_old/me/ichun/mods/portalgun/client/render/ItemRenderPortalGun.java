/*     */ package me.ichun.mods.portalgun.client.render;
/*     */ 
/*     */ import java.util.Random;
/*     */ import javax.annotation.Nullable;
/*     */ import javax.vecmath.Matrix4f;
/*     */ import me.ichun.mods.ichunutil.client.model.item.IModelBase;
/*     */ import me.ichun.mods.ichunutil.client.model.item.ModelBaseWrapper;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.client.model.ModelPortalGun;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.OpenGlHelper;
/*     */ import net.minecraft.client.renderer.block.model.IBakedModel;
/*     */ import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
/*     */ import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.EnumHandSide;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import org.apache.commons.lang3.tuple.Pair;
/*     */ import org.lwjgl.util.vector.Vector3f;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ItemRenderPortalGun
/*     */   implements IModelBase
/*     */ {
/*  48 */   private static final ResourceLocation texPG = new ResourceLocation("portalgun", "textures/model/pg.png");
/*  49 */   private static final ResourceLocation texPGGlow = new ResourceLocation("portalgun", "textures/model/pg_glow.png");
/*     */   
/*  51 */   private static final ItemCameraTransforms cameraTransforms = new ItemCameraTransforms(new ItemTransformVec3f(new Vector3f(0.0F, 90.0F, 0.0F), new Vector3f(0.0F, 0.23F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)), new ItemTransformVec3f(new Vector3f(0.0F, -90.0F, 0.0F), new Vector3f(0.0F, 0.23F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)), new ItemTransformVec3f(new Vector3f(17.6F, 92.9F, -8.0F), new Vector3f(-0.07F, 0.48F, 0.06F), new Vector3f(0.32F, 0.5F, 0.5F)), new ItemTransformVec3f(new Vector3f(3.8F, -95.9F, -7.0F), new Vector3f(-0.03F, 0.46F, 0.06F), new Vector3f(0.32F, 0.5F, 0.5F)), new ItemTransformVec3f(new Vector3f(0.0F, 0.0F, -30.0F), new Vector3f(0.08F, 0.28F, 0.0F), new Vector3f(0.13F, 0.13F, 0.13F)), new ItemTransformVec3f(new Vector3f(37.0F, -56.0F, 1.0F), new Vector3f(0.0F, 0.2F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)), new ItemTransformVec3f(new Vector3f(0.0F, 0.0F, -30.0F), new Vector3f(0.08F, 0.28F, 0.0F), new Vector3f(0.13F, 0.13F, 0.13F)), new ItemTransformVec3f(new Vector3f(37.0F, -56.0F, 1.0F), new Vector3f(0.0F, 0.2F, -0.25F), new Vector3f(0.35F, 0.35F, 0.35F)));
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*  66 */   private ModelPortalGun modelPortalGun = new ModelPortalGun();
/*     */   
/*  68 */   private Random rand = new Random();
/*     */   private ItemStack heldStack;
/*     */   private ItemCameraTransforms.TransformType currentPerspective;
/*     */   public EntityLivingBase lastEntity;
/*     */   
/*     */   public ResourceLocation getTexture() {
/*  74 */     return texPG;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderModel(float renderTick) {
/*  80 */     if (this.heldStack != null) {
/*     */       
/*  82 */       Minecraft mc = Minecraft.func_71410_x();
/*  83 */       GlStateManager.func_179094_E();
/*  84 */       GlStateManager.func_179147_l();
/*  85 */       GlStateManager.func_187401_a(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
/*  86 */       GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */ 
/*     */       
/*  89 */       boolean firstPerson = ModelBaseWrapper.isFirstPerson(this.currentPerspective);
/*  90 */       float prog = 1.0F;
/*  91 */       float firingProgress = 1.0F;
/*  92 */       float firingOffset = 0.0F;
/*  93 */       boolean hasItem = (ModelBaseWrapper.isEntityRender(this.currentPerspective) && GrabHandler.hasHandlerType(this.lastEntity, Side.CLIENT, PortalGunGrabHandler.class));
/*     */       
/*  95 */       if (firstPerson) {
/*     */         
/*  97 */         prog = (float)Math.pow(((PortalGun.eventHandlerClient.firingTime + renderTick) / 8.0F), 0.800000011920929D);
/*  98 */         firingProgress = MathHelper.func_76131_a(prog, 0.0F, 1.0F);
/*  99 */         if (firingProgress > 0.5F && hasItem)
/*     */         {
/* 101 */           firingProgress = 0.5F;
/*     */         }
/* 103 */         firingOffset = (float)Math.sin(Math.toRadians((firingProgress * 180.0F)));
/*     */         
/* 105 */         if (hasItem)
/*     */         {
/* 107 */           GlStateManager.func_179109_b(-0.2F * firingOffset, 0.0F, 0.0F);
/*     */         }
/*     */         
/* 110 */         GlStateManager.func_179114_b(-5.0F * ((ItemHandler.getHandSide(this.lastEntity, ItemHandler.getUsableDualHandedItem(this.lastEntity)) == EnumHandSide.LEFT) ? -firingOffset : firingOffset), 0.0F, 1.0F, 0.0F);
/* 111 */         GlStateManager.func_179114_b(-10.0F * firingOffset, 0.0F, 0.0F, 1.0F);
/*     */       } 
/*     */       
/* 114 */       this.modelPortalGun.renderBase(0.0625F);
/*     */ 
/*     */       
/* 117 */       GlStateManager.func_179094_E();
/*     */       
/* 119 */       if (firstPerson)
/*     */       {
/* 121 */         GlStateManager.func_179109_b(-0.6F * firingOffset, -0.1F * firingOffset, 0.0F);
/*     */       }
/*     */       
/* 124 */       this.modelPortalGun.renderBarrel(0.0625F);
/*     */       
/* 126 */       this.modelPortalGun.renderClaw(firingOffset, !hasItem, 0.0625F);
/*     */       
/* 128 */       mc.func_110434_K().func_110577_a(texPGGlow);
/*     */       
/* 130 */       GlStateManager.func_179140_f();
/*     */       
/* 132 */       OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, 240.0F, 240.0F);
/* 133 */       GlStateManager.func_187401_a(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
/*     */ 
/*     */       
/* 136 */       int clr = 0;
/* 137 */       if (this.heldStack.func_77978_p() != null) {
/*     */         
/* 139 */         NBTTagCompound tag = this.heldStack.func_77978_p();
/* 140 */         ChannelIndicator indicator = PortalGun.eventHandlerClient.getPortalChannelIndicator(tag.func_74779_i("uuid"), tag.func_74779_i("channelName"), mc.field_71441_e.field_73011_w.getDimension());
/* 141 */         if (indicator.info.colourA != -1)
/*     */         {
/* 143 */           clr = tag.func_74767_n("lastFired") ? indicator.info.colourA : indicator.info.colourB;
/*     */         }
/*     */       } 
/* 146 */       RendererHelper.setColorFromInt(clr);
/*     */       
/* 148 */       this.modelPortalGun.renderCore(0.0625F);
/*     */ 
/*     */       
/* 151 */       GlStateManager.func_179121_F();
/*     */       
/* 153 */       this.modelPortalGun.renderIndicator(0.0625F);
/*     */       
/* 155 */       if (hasItem) {
/*     */         
/* 157 */         GlStateManager.func_179094_E();
/* 158 */         int bends = 8;
/* 159 */         int spread = 1;
/* 160 */         int heightOfBend = 2;
/* 161 */         int layerCount = 6;
/* 162 */         double layerSize = 0.2D;
/* 163 */         float intensity = 0.4F;
/*     */         
/* 165 */         double x = 0.0D;
/* 166 */         double y = 0.0D;
/* 167 */         double z = 0.0D;
/*     */         
/* 169 */         clr = 14284031;
/*     */         
/* 171 */         float scale = 0.034F;
/* 172 */         if (firstPerson)
/*     */         {
/* 174 */           scale = 0.0455F;
/*     */         }
/*     */         
/* 177 */         GlStateManager.func_179109_b(3.8F, 1.32F, 0.0F);
/* 178 */         GlStateManager.func_179152_a(scale, scale, scale);
/*     */         
/* 180 */         GlStateManager.func_179094_E();
/* 181 */         GlStateManager.func_179137_b(-71.5D, 1.5D, -10.75D);
/* 182 */         GlStateManager.func_179114_b(135.0F, 1.0F, 0.0F, 0.0F);
/* 183 */         RendererHelper.renderLighting(x, y, z, this.lastEntity.field_70173_aa * 1000, bends, spread, heightOfBend, layerCount, layerSize, intensity, clr);
/* 184 */         RendererHelper.renderLighting(x, y - 2.0D, z, this.lastEntity.field_70173_aa * 3000, 1, 0, 2.0D, layerCount - 1, 0.699999988079071D, intensity * 2.0F, clr);
/* 185 */         GlStateManager.func_179121_F();
/* 186 */         GlStateManager.func_179094_E();
/* 187 */         GlStateManager.func_179137_b(-73.0D, -26.0D, -0.5D);
/* 188 */         RendererHelper.renderLighting(x, y, z, this.lastEntity.field_70173_aa * 3000, bends, spread, heightOfBend, layerCount, layerSize, intensity, clr);
/* 189 */         RendererHelper.renderLighting(x + 1.0D, y - 2.0D, z, this.lastEntity.field_70173_aa * 3000, 1, 0, 2.0D, layerCount - 1, 0.699999988079071D, intensity * 2.0F, clr);
/* 190 */         GlStateManager.func_179121_F();
/* 191 */         GlStateManager.func_179094_E();
/* 192 */         GlStateManager.func_179137_b(-70.0D, 0.5D, 12.0D);
/* 193 */         GlStateManager.func_179114_b(-135.0F, 1.0F, 0.0F, 0.0F);
/* 194 */         RendererHelper.renderLighting(x, y, z, this.lastEntity.field_70173_aa * 3000, bends, spread, heightOfBend, layerCount, layerSize, intensity, clr);
/* 195 */         RendererHelper.renderLighting(x, y - 2.0D, z, this.lastEntity.field_70173_aa * 3000, 1, 0, 2.0D, layerCount - 1, 0.699999988079071D, intensity * 2.0F, clr);
/* 196 */         GlStateManager.func_179121_F();
/* 197 */         GlStateManager.func_179094_E();
/* 198 */         GlStateManager.func_179137_b(-71.5D, -9.0D, -0.5D);
/* 199 */         GlStateManager.func_179114_b(-90.0F, 0.0F, 0.0F, 1.0F);
/* 200 */         RendererHelper.renderLighting(x, y - 2.0D, z, this.lastEntity.field_70173_aa * 3000, 1, 0, 2.0D, layerCount - 1, 1.0D, intensity * 4.0F, clr);
/* 201 */         GlStateManager.func_179121_F();
/*     */         
/* 203 */         GlStateManager.func_179121_F();
/*     */       } 
/*     */       
/* 206 */       if (this.lastEntity != null) {
/*     */         
/* 208 */         int ii = this.lastEntity.func_70070_b();
/* 209 */         OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, (ii % 65536) / 1.0F, (ii / 65536) / 1.0F);
/*     */       } 
/*     */       
/* 212 */       GlStateManager.func_179147_l();
/* 213 */       GlStateManager.func_187401_a(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
/* 214 */       GlStateManager.func_179145_e();
/*     */       
/* 216 */       GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */       
/* 218 */       this.modelPortalGun.renderTube(0.0625F);
/*     */       
/* 220 */       GlStateManager.func_179121_F();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void postRender() {
/* 227 */     this.heldStack = null;
/* 228 */     this.lastEntity = null;
/* 229 */     this.currentPerspective = null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public ModelBase getModel() {
/* 235 */     return (ModelBase)this.modelPortalGun;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public ItemCameraTransforms getCameraTransforms() {
/* 241 */     return cameraTransforms;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void handleBlockState(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {}
/*     */ 
/*     */   
/*     */   public void handleItemState(ItemStack stack, World world, EntityLivingBase entity) {
/* 250 */     this.lastEntity = entity;
/* 251 */     this.heldStack = stack;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType cameraTransformType, Pair<? extends IBakedModel, Matrix4f> pair) {
/* 257 */     this.currentPerspective = cameraTransformType;
/* 258 */     return pair;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean useVanillaCameraTransform() {
/* 264 */     return true;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/render/ItemRenderPortalGun.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */