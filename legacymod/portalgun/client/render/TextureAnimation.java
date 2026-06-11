/*    */ package portalgun.client.render;
/*    */ 
/*    */ import bap;
/*    */ import bcv;
/*    */ import java.awt.Graphics2D;
/*    */ import java.awt.image.BufferedImage;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraftforge.client.ForgeHooksClient;
/*    */ import org.lwjgl.opengl.GL11;
/*    */ 
/*    */ 
/*    */ public class TextureAnimation
/*    */   extends bcv
/*    */ {
/*    */   private final int tickRate;
/*    */   private final byte[][] images;
/*    */   private int index;
/*    */   private int ticks;
/*    */   
/*    */   public TextureAnimation(int i, int j, BufferedImage bufferedimage, int k, String sprite) {
/* 21 */     this(i, 1, j, bufferedimage, k, sprite);
/*    */   }
/*    */ 
/*    */   
/*    */   public TextureAnimation(int i, int j, int k, BufferedImage bufferedimage, int l, String sprite) {
/* 26 */     super(i);
/* 27 */     this.index = 0;
/* 28 */     this.ticks = 0;
/* 29 */     this.h = j;
/* 30 */     this.i = (Minecraft.x()).o.b(sprite);
/* 31 */     this.tickRate = l;
/* 32 */     this.ticks = l;
/* 33 */     ForgeHooksClient.bindTexture(sprite, 0);
/* 34 */     int i1 = GL11.glGetTexLevelParameteri(3553, 0, 4096) / 16;
/* 35 */     int j1 = GL11.glGetTexLevelParameteri(3553, 0, 4097) / 16;
/* 36 */     int k1 = bufferedimage.getWidth();
/* 37 */     int l1 = bufferedimage.getHeight();
/* 38 */     int i2 = (int)Math.floor((l1 / k1));
/* 39 */     if (i2 <= 0)
/*    */     {
/* 41 */       throw new IllegalArgumentException("source has no complete images");
/*    */     }
/* 43 */     this.images = new byte[i2][];
/* 44 */     if (k1 != i1) {
/*    */       
/* 46 */       BufferedImage bufferedimage1 = new BufferedImage(i1, j1 * i2, 6);
/* 47 */       Graphics2D graphics2d = bufferedimage1.createGraphics();
/* 48 */       graphics2d.drawImage(bufferedimage, 0, 0, i1, j1 * i2, 0, 0, k1, l1, null);
/* 49 */       graphics2d.dispose();
/* 50 */       bufferedimage = bufferedimage1;
/*    */     } 
/* 52 */     for (int j2 = 0; j2 < i2; j2++) {
/*    */       
/* 54 */       int[] ai = new int[i1 * j1];
/* 55 */       bufferedimage.getRGB(0, j1 * j2, i1, j1, ai, 0, i1);
/* 56 */       this.images[j2] = new byte[i1 * j1 * 4];
/* 57 */       for (int k2 = 0; k2 < ai.length; k2++) {
/*    */         
/* 59 */         int l2 = ai[k2] >> 24 & 0xFF;
/* 60 */         int i3 = ai[k2] >> 16 & 0xFF;
/* 61 */         int j3 = ai[k2] >> 8 & 0xFF;
/* 62 */         int k3 = ai[k2] >> 0 & 0xFF;
/* 63 */         this.images[j2][k2 * 4 + 0] = (byte)i3;
/* 64 */         this.images[j2][k2 * 4 + 1] = (byte)j3;
/* 65 */         this.images[j2][k2 * 4 + 2] = (byte)k3;
/* 66 */         this.images[j2][k2 * 4 + 3] = (byte)l2;
/*    */       } 
/*    */     } 
/* 69 */     ForgeHooksClient.unbindTexture();
/*    */   }
/*    */ 
/*    */   
/*    */   public void a() {
/* 74 */     if (this.ticks >= this.tickRate) {
/*    */       
/* 76 */       this.index++;
/* 77 */       if (this.index >= this.images.length)
/*    */       {
/* 79 */         this.index = 0;
/*    */       }
/* 81 */       this.d = this.images[this.index];
/* 82 */       this.ticks = 0;
/*    */     } 
/* 84 */     this.ticks++;
/*    */   }
/*    */ 
/*    */   
/*    */   public void a(bap par1RenderEngine) {
/* 89 */     GL11.glBindTexture(3553, this.i);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/TextureAnimation.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */