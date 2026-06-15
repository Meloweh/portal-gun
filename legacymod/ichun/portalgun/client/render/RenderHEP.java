/*     */ package portalgun.client.render;
/*     */ 
/*     */ import amj;
/*     */ import bao;
/*     */ import baq;
/*     */ import bbj;
/*     */ import bbk;
/*     */ import lq;
/*     */ import net.minecraftforge.client.ForgeHooksClient;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.common.entity.EntityHEP;
/*     */ 
/*     */ public class RenderHEP
/*     */   extends bbk {
/*  15 */   private baq c = new baq();
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderHEP(EntityHEP hep, double d, double d1, double d2, float f, float f1) {
/*  21 */     bao tessellator = bao.a;
/*     */     
/*  23 */     GL11.glPushMatrix();
/*  24 */     GL11.glEnable(32826);
/*     */     
/*  26 */     GL11.glEnable(3042);
/*  27 */     GL11.glBlendFunc(770, 771);
/*     */     
/*  29 */     GL11.glPushMatrix();
/*  30 */     int burnMark = 45;
/*  31 */     ForgeHooksClient.bindTexture("/portalgun/blocks.png", 0);
/*  32 */     this.c.a(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
/*  33 */     GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
/*  34 */     for (int i = 0; i < hep.hitList.size(); i++) {
/*     */       
/*  36 */       int[] hit = hep.hitList.get(i);
/*     */       
/*  38 */       if (hit[3] == 0) {
/*     */         
/*  40 */         tessellator.b();
/*  41 */         tessellator.b(0.0F, -1.0F, 0.0F);
/*  42 */         this.c.a(amj.C, hit[0] - bbj.b, hit[1] - bbj.c - 0.005D, hit[2] - bbj.d, burnMark);
/*  43 */         tessellator.a();
/*     */       }
/*  45 */       else if (hit[3] == 1) {
/*     */         
/*  47 */         tessellator.b();
/*  48 */         tessellator.b(0.0F, 1.0F, 0.0F);
/*  49 */         this.c.b(amj.C, hit[0] - bbj.b, hit[1] - bbj.c + 0.005D, hit[2] - bbj.d, burnMark);
/*  50 */         tessellator.a();
/*     */       }
/*  52 */       else if (hit[3] == 2) {
/*     */         
/*  54 */         tessellator.b();
/*  55 */         tessellator.b(0.0F, 0.0F, -1.0F);
/*  56 */         this.c.c(amj.C, hit[0] - bbj.b, hit[1] - bbj.c, hit[2] - bbj.d - 0.005D, burnMark);
/*  57 */         tessellator.a();
/*     */       }
/*  59 */       else if (hit[3] == 3) {
/*     */         
/*  61 */         tessellator.b();
/*  62 */         tessellator.b(0.0F, 0.0F, 1.0F);
/*  63 */         this.c.d(amj.C, hit[0] - bbj.b, hit[1] - bbj.c, hit[2] - bbj.d + 0.005D, burnMark);
/*  64 */         tessellator.a();
/*     */       }
/*  66 */       else if (hit[3] == 4) {
/*     */         
/*  68 */         tessellator.b();
/*  69 */         tessellator.b(-1.0F, 0.0F, 0.0F);
/*  70 */         this.c.e(amj.C, hit[0] - bbj.b - 0.005D, hit[1] - bbj.c, hit[2] - bbj.d, burnMark);
/*  71 */         tessellator.a();
/*     */       }
/*  73 */       else if (hit[3] == 5) {
/*     */         
/*  75 */         tessellator.b();
/*  76 */         tessellator.b(1.0F, 0.0F, 0.0F);
/*  77 */         this.c.f(amj.C, hit[0] - bbj.b + 0.005D, hit[1] - bbj.c, hit[2] - bbj.d, burnMark);
/*  78 */         tessellator.a();
/*     */       } 
/*     */     } 
/*  81 */     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */     
/*  83 */     ForgeHooksClient.unbindTexture();
/*  84 */     GL11.glPopMatrix();
/*     */     
/*  86 */     GL11.glTranslatef((float)d, (float)d1, (float)d2);
/*     */     
/*  88 */     float scale = 0.7F;
/*  89 */     GL11.glScalef(scale, scale, scale);
/*  90 */     a("/portalgun/pellet.png");
/*  91 */     float f2 = 0.0F;
/*  92 */     float f3 = 1.0F;
/*  93 */     float f4 = 0.0F;
/*  94 */     float f5 = 1.0F;
/*  95 */     float f6 = 1.0F;
/*  96 */     float f7 = 0.5F;
/*  97 */     float f8 = 0.5F;
/*  98 */     GL11.glRotatef(180.0F - this.b.i, 0.0F, 1.0F, 0.0F);
/*  99 */     GL11.glRotatef(-this.b.j, 1.0F, 0.0F, 0.0F);
/* 100 */     tessellator.b();
/* 101 */     tessellator.b(0.0F, 1.0F, 0.0F);
/* 102 */     tessellator.a(1.0F, 1.0F, 1.0F, 1.0F - 0.030000001F * hep.getBounced());
/* 103 */     tessellator.a((0.0F - f7), (0.0F - f8), 0.0D, f2, f5);
/* 104 */     tessellator.a((f6 - f7), (0.0F - f8), 0.0D, f3, f5);
/* 105 */     tessellator.a((f6 - f7), (1.0F - f8), 0.0D, f3, f4);
/* 106 */     tessellator.a((0.0F - f7), (1.0F - f8), 0.0D, f2, f4);
/* 107 */     tessellator.a();
/*     */     
/* 109 */     GL11.glDisable(3042);
/*     */     
/* 111 */     GL11.glDisable(32826);
/* 112 */     GL11.glPopMatrix();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(lq entity, double d, double d1, double d2, float f, float f1) {
/* 118 */     renderHEP((EntityHEP)entity, d, d1, d2, f, f1);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderHEP.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */