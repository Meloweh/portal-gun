/*    */ package me.ichun.mods.ichunutil.client.render;
/*    */ 
/*    */ import java.awt.image.BufferedImage;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.renderer.texture.TextureAtlasSprite;
/*    */ import net.minecraft.client.resources.IResourceManager;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ 
/*    */ public class TextureAtlasSpriteBufferedImage
/*    */   extends TextureAtlasSprite
/*    */ {
/*    */   public BufferedImage image;
/*    */   
/*    */   public TextureAtlasSpriteBufferedImage(ResourceLocation rl, BufferedImage image) {
/* 15 */     super(rl.toString());
/* 16 */     this.image = image;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
/* 21 */     return true;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean load(IResourceManager manager, ResourceLocation location) {
/* 26 */     this.field_130223_c = this.image.getWidth();
/* 27 */     this.field_130224_d = this.image.getHeight();
/*    */     
/* 29 */     int[][] aint = new int[Minecraft.func_71410_x().func_147117_R().getMipmapLevels() + 1][];
/* 30 */     aint[0] = new int[this.image.getWidth() * this.image.getHeight()];
/* 31 */     this.image.getRGB(0, 0, this.image.getWidth(), this.image.getHeight(), aint[0], 0, this.image.getWidth());
/*    */     
/* 33 */     this.field_110976_a.add(aint);
/*    */     
/* 35 */     func_110971_a(this.field_130223_c, this.field_130224_d, 0, 0, false);
/*    */     
/* 37 */     return false;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/render/TextureAtlasSpriteBufferedImage.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */