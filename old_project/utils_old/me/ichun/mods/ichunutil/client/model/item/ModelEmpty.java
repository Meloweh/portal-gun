/*    */ package me.ichun.mods.ichunutil.client.model.item;
/*    */ 
/*    */ import java.util.Collections;
/*    */ import java.util.List;
/*    */ import javax.annotation.Nullable;
/*    */ import net.minecraft.block.state.IBlockState;
/*    */ import net.minecraft.client.renderer.block.model.BakedQuad;
/*    */ import net.minecraft.client.renderer.block.model.IBakedModel;
/*    */ import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
/*    */ import net.minecraft.client.renderer.block.model.ItemOverrideList;
/*    */ import net.minecraft.client.renderer.texture.TextureAtlasSprite;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ 
/*    */ 
/*    */ public class ModelEmpty
/*    */   implements IBakedModel
/*    */ {
/* 18 */   public static final ModelEmpty INSTANCE = new ModelEmpty();
/*    */   
/* 20 */   private static final List<BakedQuad> DUMMY_LIST = Collections.emptyList();
/*    */   
/*    */   private TextureAtlasSprite particleTexture;
/*    */ 
/*    */   
/*    */   private ModelEmpty() {
/* 26 */     this.particleTexture = null;
/*    */   }
/*    */ 
/*    */   
/*    */   public ModelEmpty(TextureAtlasSprite particleTexture) {
/* 31 */     this.particleTexture = particleTexture;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public List<BakedQuad> func_188616_a(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
/* 37 */     return DUMMY_LIST;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean func_177555_b() {
/* 43 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean func_177556_c() {
/* 49 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean func_188618_c() {
/* 55 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public TextureAtlasSprite func_177554_e() {
/* 61 */     return this.particleTexture;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public ItemCameraTransforms func_177552_f() {
/* 67 */     return ItemCameraTransforms.field_178357_a;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public ItemOverrideList func_188617_f() {
/* 73 */     return ItemOverrideList.field_188022_a;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/model/item/ModelEmpty.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */