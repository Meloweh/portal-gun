package me.ichun.mods.ichunutil.client.model.item;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.Pair;

public interface IModelBase {
  @Nonnull
  ResourceLocation getTexture();
  
  void renderModel(float paramFloat);
  
  void postRender();
  
  @Nonnull
  ModelBase getModel();
  
  ItemCameraTransforms getCameraTransforms();
  
  Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType paramTransformType, Pair<? extends IBakedModel, Matrix4f> paramPair);
  
  boolean useVanillaCameraTransform();
  
  void handleBlockState(@Nullable IBlockState paramIBlockState, @Nullable EnumFacing paramEnumFacing, long paramLong);
  
  void handleItemState(ItemStack paramItemStack, World paramWorld, EntityLivingBase paramEntityLivingBase);
}


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/model/item/IModelBase.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */