/*     */ package portalgun.client.render;
/*     */ import ModLoader;
/*     */ import anq;
/*     */ import aob;
/*     */ import bao;
/*     */ import bdm;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraftforge.client.ForgeHooksClient;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import um;
/*     */ 
/*     */ public class TileRendererPortalMod extends bdm {
/*     */   public void a(anq tileentity, double posX, double posY, double posZ, float f) {
/*  18 */     TileEntityPortalMod tep = (TileEntityPortalMod)tileentity;
/*  19 */     bao tessellator = bao.a;
/*     */     
/*  21 */     Minecraft mc = ModLoader.getMinecraftInstance();
/*  22 */     md living = mc.h;
/*     */     
/*  24 */     GL11.glDisable(2896);
/*     */     
/*  26 */     GL11.glEnable(3042);
/*  27 */     GL11.glBlendFunc(770, 771);
/*     */     
/*  29 */     double d = 0.0D;
/*  30 */     double d1 = 0.66D;
/*  31 */     double d2 = ((tep.set == 0) ? !tep.top : tep.top) ? 0.66D : 0.33D;
/*  32 */     double d3 = ((tep.set == 0) ? !tep.top : tep.top) ? 0.33D : 0.0D;
/*     */     
/*  34 */     GL11.glPushMatrix();
/*     */     
/*  36 */     GL11.glTranslated(posX + 0.5D, posY + 0.5D, posZ + 0.5D);
/*     */     
/*  38 */     ForgeHooksClient.bindTexture("/portalgun/blocks.png", 0);
/*     */     
/*  40 */     GL11.glScaled(1.0D, 1.0D, 0.995D);
/*  41 */     if (tep.isSpawner) {
/*     */       
/*  43 */       GL11.glPushMatrix();
/*     */       
/*  45 */       GL11.glRotatef((90 * (tep.spType - 1)), 0.0F, -1.0F, 0.0F);
/*  46 */       int i = 0;
/*  47 */       if (tep.spSet == 0) i = 1; 
/*  48 */       if (tep.spSet == 1) i = -1; 
/*  49 */       if (tep.spSet == 2) i = 0; 
/*  50 */       GL11.glRotatef((90 * i), 1.0F, 0.0F, 0.0F);
/*     */       
/*  52 */       int l = 0;
/*  53 */       int i1 = (l & 0xF) << 4;
/*  54 */       int j1 = l & 0xF0;
/*     */       
/*  56 */       d = (i1 / 256.0F);
/*  57 */       d1 = ((i1 + 15.99F) / 256.0F);
/*  58 */       d2 = (j1 / 256.0F);
/*  59 */       d3 = ((j1 + 15.99F) / 256.0F);
/*     */       
/*  61 */       if ((!tep.spTop && tep.spSet != 0) || (tep.spTop && tep.spSet == 0)) {
/*     */         
/*  63 */         double dd1 = d1;
/*  64 */         double dd3 = d3;
/*  65 */         d1 = d;
/*  66 */         d3 = d2;
/*  67 */         d = dd1;
/*  68 */         d2 = dd3;
/*     */       } 
/*     */       
/*  71 */       tessellator.b();
/*  72 */       tessellator.a(-0.5D, 0.5D, -0.495D, d, d2);
/*  73 */       tessellator.a(-0.5D, -0.5D, -0.495D, d, d3);
/*  74 */       tessellator.a(0.5D, -0.5D, -0.495D, d1, d3);
/*  75 */       tessellator.a(0.5D, 0.5D, -0.495D, d1, d2);
/*  76 */       tessellator.a();
/*     */       
/*  78 */       GL11.glPopMatrix();
/*     */     } 
/*     */     
/*  81 */     GL11.glRotatef((90 * (tep.type - 1)), 0.0F, -1.0F, 0.0F);
/*  82 */     int rot = 0;
/*  83 */     if (tep.set == 0) rot = 1; 
/*  84 */     if (tep.set == 1) rot = -1; 
/*  85 */     if (tep.set == 2) rot = 0; 
/*  86 */     GL11.glRotatef((90 * rot), 1.0F, 0.0F, 0.0F);
/*  87 */     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */     
/*  89 */     if (tep.isPortal) {
/*     */       int l;
/*  91 */       GL11.glScaled(1.0D, 1.0D, 0.99D);
/*  92 */       if (tep.getLink() != null || tep.isLinkSpacePortal)
/*     */       {
/*  94 */         if (tep.isLinkSpacePortal) {
/*     */           
/*  96 */           int i = tep.top ? 8 : 9;
/*  97 */           int j = (i & 0xF) << 4;
/*  98 */           int k = i & 0xF0;
/*     */           
/* 100 */           d = (j / 256.0F);
/* 101 */           d1 = ((j + 15.99F) / 256.0F);
/* 102 */           d2 = (k / 256.0F);
/* 103 */           d3 = ((k + 15.99F) / 256.0F);
/*     */           
/* 105 */           tessellator.b();
/* 106 */           tessellator.a(-0.5D, 0.5D, -0.495D, d, d2);
/* 107 */           tessellator.a(-0.5D, -0.5D, -0.495D, d, d3);
/* 108 */           tessellator.a(0.5D, -0.5D, -0.495D, d1, d3);
/* 109 */           tessellator.a(0.5D, 0.5D, -0.495D, d1, d2);
/* 110 */           tessellator.a();
/*     */         
/*     */         }
/*     */         else {
/*     */           
/* 115 */           GL11.glPushMatrix();
/*     */           
/* 117 */           GL11.glDisable(3553);
/*     */           
/* 119 */           aob fogColor = tep.k.g(f);
/* 120 */           GL11.glColor4f((float)fogColor.c, (float)fogColor.d, (float)fogColor.e, 1.0F);
/*     */           
/* 122 */           int NUM_PIZZA_SLICES = 50;
/* 123 */           int SUBDIVISIONS = 50;
/*     */           
/* 125 */           GL11.glTranslated(0.0D, tep.top ? ((tep.set == 0) ? 1.5D : -0.5D) : 0.5D, 0.0D);
/* 126 */           if (tep.set == 0) GL11.glTranslated(0.0D, -1.0D, 0.0D); 
/* 127 */           GL11.glScaled(0.47D, 0.9D, 1.005D);
/*     */           
/* 129 */           GL11.glBegin(6);
/* 130 */           GL11.glVertex3d(0.0D, 0.0D, -0.496D);
/* 131 */           for (int i = 0; i <= NUM_PIZZA_SLICES; i++) {
/* 132 */             double angle = 6.283185307179586D * i / SUBDIVISIONS;
/* 133 */             GL11.glVertex3d(Math.cos(angle), Math.sin(angle), -0.496D);
/*     */           } 
/* 135 */           GL11.glEnd();
/*     */           
/* 137 */           GL11.glEnable(3553);
/*     */           
/* 139 */           GL11.glPopMatrix();
/*     */         } 
/*     */       }
/*     */       
/* 143 */       GL11.glScaled(1.0D, 1.0D, 0.995D);
/* 144 */       int ll = tep.cHex;
/* 145 */       float ff = (ll >> 16 & 0xFF) / 255.0F;
/* 146 */       float ff1 = (ll >> 8 & 0xFF) / 255.0F;
/* 147 */       float ff2 = (ll & 0xFF) / 255.0F;
/*     */       
/* 149 */       float ff3 = 0.5F;
/* 150 */       float ff10 = ff3 * ff;
/* 151 */       float ff13 = ff3 * ff1;
/* 152 */       float ff16 = ff3 * ff2;
/* 153 */       float ff19 = 1.7F;
/*     */ 
/*     */       
/* 156 */       if (tep.set == 0) {
/*     */         
/* 158 */         GL11.glRotatef((-90 * (tep.type - 1)), 0.0F, 0.0F, 1.0F);
/* 159 */         if (tep.type == 2 || tep.type == 4) {
/* 160 */           GL11.glRotatef((90 * (tep.type - 1)), 0.0F, 0.0F, -1.0F);
/*     */         } else {
/* 162 */           GL11.glRotatef((90 * (tep.type + 1)), 0.0F, 0.0F, -1.0F);
/*     */         } 
/*     */       } 
/*     */       
/* 166 */       GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*     */       
/* 168 */       if (tep.getLink() != null || tep.isLinkSpacePortal) {
/*     */         
/* 170 */         if (tep.top)
/*     */         {
/* 172 */           l = 3;
/*     */         }
/*     */         else
/*     */         {
/* 176 */           l = 4;
/*     */         
/*     */         }
/*     */       
/*     */       }
/* 181 */       else if (tep.top) {
/*     */         
/* 183 */         l = 1;
/*     */       }
/*     */       else {
/*     */         
/* 187 */         l = 2;
/*     */       } 
/*     */ 
/*     */       
/* 191 */       int i1 = (l & 0xF) << 4;
/* 192 */       int j1 = l & 0xF0;
/*     */       
/* 194 */       d = (i1 / 256.0F);
/* 195 */       d1 = ((i1 + 15.99F) / 256.0F);
/* 196 */       d2 = (j1 / 256.0F);
/* 197 */       d3 = ((j1 + 15.99F) / 256.0F);
/*     */       
/* 199 */       tessellator.b();
/* 200 */       tessellator.a(-0.5D, 0.5D, -0.495D, d, d2);
/* 201 */       tessellator.a(-0.5D, -0.5D, -0.495D, d, d3);
/* 202 */       tessellator.a(0.5D, -0.5D, -0.495D, d1, d3);
/* 203 */       tessellator.a(0.5D, 0.5D, -0.495D, d1, d2);
/* 204 */       tessellator.a();
/*     */       
/* 206 */       if (mc.h != null) {
/*     */         
/* 208 */         um is = mc.h.bD();
/* 209 */         if (is != null && is.b() instanceof portalgun.common.item.ItemPortalGun && tep.owner.equalsIgnoreCase(PortalGun.getOwnerName(is)) && tep.shouldRenderBorder((lq)mc.h)) {
/*     */           
/* 211 */           GL11.glDisable(2929);
/*     */           
/* 213 */           GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.75F);
/*     */           
/* 215 */           if (tep.top) {
/*     */             
/* 217 */             l = 32;
/*     */           }
/*     */           else {
/*     */             
/* 221 */             l = 33;
/*     */           } 
/*     */           
/* 224 */           i1 = (l & 0xF) << 4;
/* 225 */           j1 = l & 0xF0;
/*     */           
/* 227 */           d = (i1 / 256.0F);
/* 228 */           d1 = ((i1 + 15.99F) / 256.0F);
/* 229 */           d2 = (j1 / 256.0F);
/* 230 */           d3 = ((j1 + 15.99F) / 256.0F);
/*     */           
/* 232 */           tessellator.b();
/* 233 */           tessellator.a(-0.5D, 0.5D, -0.495D, d, d2);
/* 234 */           tessellator.a(-0.5D, -0.5D, -0.495D, d, d3);
/* 235 */           tessellator.a(0.5D, -0.5D, -0.495D, d1, d3);
/* 236 */           tessellator.a(0.5D, 0.5D, -0.495D, d1, d2);
/* 237 */           tessellator.a(0.5D, 0.5D, -0.495D, d1, d2);
/* 238 */           tessellator.a(0.5D, -0.5D, -0.495D, d1, d3);
/* 239 */           tessellator.a(-0.5D, -0.5D, -0.495D, d, d3);
/* 240 */           tessellator.a(-0.5D, 0.5D, -0.495D, d, d2);
/* 241 */           tessellator.a();
/*     */           
/* 243 */           GL11.glEnable(2929);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 248 */     GL11.glPopMatrix();
/*     */ 
/*     */     
/* 251 */     GL11.glDisable(3042);
/* 252 */     GL11.glEnable(2896);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/TileRendererPortalMod.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */