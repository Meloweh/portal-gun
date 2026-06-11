/*     */ package portalgun.client.render;
/*     */ 
/*     */ import amj;
/*     */ import bao;
/*     */ import baq;
/*     */ import bbj;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraftforge.client.IItemRenderer;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.common.PortalGun;
/*     */ import px;
/*     */ import um;
/*     */ 
/*     */ public class ItemRenderMultiItem implements IItemRenderer {
/*     */   public boolean isBlockRender(um item) {
/*  17 */     int dmg = item.j();
/*  18 */     return (dmg != 8 && dmg != 9 && dmg != 11 && dmg != 13 && dmg != 14);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean handleRenderType(um item, IItemRenderer.ItemRenderType type) {
/*  24 */     GL11.glEnable(3042);
/*  25 */     GL11.glBlendFunc(770, 771);
/*  26 */     if (item.j() == 8) {
/*     */       
/*  28 */       PortalGun.itemMulti.c(38);
/*     */     }
/*  30 */     else if (item.j() == 9) {
/*     */       
/*  32 */       PortalGun.itemMulti.c(43);
/*     */     }
/*  34 */     else if (item.j() == 11) {
/*     */       
/*  36 */       PortalGun.itemMulti.c(46);
/*     */     }
/*  38 */     else if (item.j() == 13) {
/*     */       
/*  40 */       PortalGun.itemMulti.c(18);
/*     */     }
/*  42 */     else if (item.j() == 14) {
/*     */       
/*  44 */       PortalGun.itemMulti.c(7);
/*     */     } 
/*  46 */     return isBlockRender(item);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, um item, IItemRenderer.ItemRendererHelper helper) {
/*  52 */     switch (helper) {
/*     */ 
/*     */       
/*     */       case ENTITY:
/*  56 */         return isBlockRender(item);
/*     */ 
/*     */       
/*     */       case EQUIPPED:
/*  60 */         return true;
/*     */ 
/*     */       
/*     */       case INVENTORY:
/*  64 */         return isBlockRender(item);
/*     */ 
/*     */       
/*     */       case null:
/*  68 */         return isBlockRender(item);
/*     */     } 
/*     */ 
/*     */     
/*  72 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderItem(IItemRenderer.ItemRenderType type, um item, Object... data) {
/*  80 */     switch (type) {
/*     */ 
/*     */       
/*     */       case ENTITY:
/*  84 */         renderEntityItem((baq)data[0], (px)data[1]);
/*     */         break;
/*     */ 
/*     */       
/*     */       case EQUIPPED:
/*  89 */         renderEquippedItem((baq)data[0], (md)data[1], item);
/*     */         break;
/*     */ 
/*     */       
/*     */       case INVENTORY:
/*  94 */         renderInventoryItem((baq)data[0], item);
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderEntityItem(baq render, px item) {
/* 106 */     GL11.glPushMatrix();
/* 107 */     float scale = 0.5F;
/* 108 */     GL11.glScalef(scale, scale, scale);
/* 109 */     renderInventoryItem(render, item.a);
/* 110 */     GL11.glPopMatrix();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderEquippedItem(baq render, md entity, um item) {
/* 116 */     GL11.glPushMatrix();
/* 117 */     GL11.glTranslatef(0.5F, 0.5F, 0.5F);
/* 118 */     float scale = 0.6F;
/*     */     
/* 120 */     if (entity != (Minecraft.x()).h || (Minecraft.x()).y.T != 0 || ((Minecraft.x()).r instanceof avs && bbj.a.i == 180.0F)) {
/*     */       
/* 122 */       GL11.glScalef(scale, scale, scale);
/* 123 */       GL11.glRotatef(80.0F, 1.0F, 0.0F, 1.0F);
/* 124 */       float displacement = 0.55F;
/* 125 */       GL11.glTranslatef(displacement, 0.25F, -displacement);
/*     */     } 
/* 127 */     renderInventoryItem(render, item);
/* 128 */     GL11.glPopMatrix();
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderInventoryItem(baq render, um item) {
/* 133 */     int itemID = item.c;
/* 134 */     int meta = item.j();
/*     */     
/* 136 */     amj block = amj.bD;
/* 137 */     render.a(block, 0, 1.0F);
/*     */     
/* 139 */     bao tessellator = bao.a;
/*     */     
/* 141 */     int sideTexture = (meta == 0) ? 16 : ((meta == 1) ? 17 : ((meta == 4) ? 29 : 21));
/* 142 */     int topTexture = (meta == 0) ? 16 : ((meta == 1) ? 17 : ((meta == 4) ? 31 : 20));
/* 143 */     int btmTexture = (meta == 0) ? 16 : ((meta == 1) ? 17 : ((meta == 4) ? 26 : 22));
/*     */     
/* 145 */     if (meta == 6) {
/*     */       
/* 147 */       sideTexture = topTexture = btmTexture = 34;
/*     */     }
/* 149 */     else if (meta == 12) {
/*     */       
/* 151 */       sideTexture = topTexture = btmTexture = 47;
/*     */     } 
/* 153 */     if (meta <= 4 || meta == 6 || meta == 7 || meta == 12) {
/*     */       
/* 155 */       if (meta == 2 || meta == 3 || meta == 7) {
/*     */         
/* 157 */         int cubeTexture = (meta == 2) ? 16 : ((meta == 3) ? 17 : 34);
/* 158 */         double scale = 0.8D;
/* 159 */         GL11.glPushMatrix();
/* 160 */         GL11.glTranslatef(-0.5F * (float)scale, -0.5F * (float)scale, -0.5F * (float)scale);
/* 161 */         GL11.glScaled(scale, scale, scale);
/* 162 */         tessellator.b();
/* 163 */         tessellator.b(0.0F, -1.0F, 0.0F);
/* 164 */         render.a(block, 0.0D, 0.0D, 0.0D, cubeTexture);
/* 165 */         tessellator.a();
/* 166 */         tessellator.b();
/* 167 */         tessellator.b(0.0F, 1.0F, 0.0F);
/* 168 */         render.b(block, 0.0D, 0.0D, 0.0D, cubeTexture);
/* 169 */         tessellator.a();
/* 170 */         tessellator.b();
/* 171 */         tessellator.b(0.0F, 0.0F, -1.0F);
/* 172 */         render.c(block, 0.0D, 0.0D, 0.0D, cubeTexture);
/* 173 */         tessellator.a();
/* 174 */         tessellator.b();
/* 175 */         tessellator.b(0.0F, 0.0F, 1.0F);
/* 176 */         render.d(block, 0.0D, 0.0D, 0.0D, (meta == 7) ? 36 : cubeTexture);
/* 177 */         tessellator.a();
/* 178 */         tessellator.b();
/* 179 */         tessellator.b(-1.0F, 0.0F, 0.0F);
/* 180 */         render.e(block, 0.0D, 0.0D, 0.0D, cubeTexture);
/* 181 */         tessellator.a();
/* 182 */         tessellator.b();
/* 183 */         tessellator.b(1.0F, 0.0F, 0.0F);
/* 184 */         render.f(block, 0.0D, 0.0D, 0.0D, cubeTexture);
/* 185 */         tessellator.a();
/* 186 */         GL11.glScaled(1.0D, 1.0D, 1.0D);
/* 187 */         GL11.glTranslatef(0.5F, 0.5F, 0.5F);
/* 188 */         GL11.glPopMatrix();
/*     */       } 
/*     */       
/* 191 */       GL11.glEnable(3042);
/* 192 */       GL11.glBlendFunc(770, 771);
/*     */       
/* 194 */       GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
/* 195 */       tessellator.b();
/* 196 */       tessellator.b(0.0F, -1.0F, 0.0F);
/* 197 */       render.a(block, 0.0D, 0.0D, 0.0D, btmTexture);
/* 198 */       tessellator.a();
/* 199 */       tessellator.b();
/* 200 */       tessellator.b(0.0F, 1.0F, 0.0F);
/* 201 */       render.b(block, 0.0D, 0.0D, 0.0D, topTexture);
/* 202 */       tessellator.a();
/* 203 */       tessellator.b();
/* 204 */       tessellator.b(0.0F, 0.0F, -1.0F);
/* 205 */       render.c(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 206 */       tessellator.a();
/* 207 */       tessellator.b();
/* 208 */       tessellator.b(0.0F, 0.0F, 1.0F);
/* 209 */       render.d(block, 0.0D, 0.0D, 0.0D, (meta == 6) ? 36 : sideTexture);
/* 210 */       tessellator.a();
/* 211 */       tessellator.b();
/* 212 */       tessellator.b(-1.0F, 0.0F, 0.0F);
/* 213 */       render.e(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 214 */       tessellator.a();
/* 215 */       tessellator.b();
/* 216 */       tessellator.b(1.0F, 0.0F, 0.0F);
/* 217 */       render.f(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 218 */       tessellator.a();
/* 219 */       GL11.glTranslatef(0.5F, 0.5F, 0.5F);
/* 220 */       GL11.glDisable(3042);
/*     */     }
/* 222 */     else if (meta == 5) {
/*     */       
/* 224 */       sideTexture = 28;
/* 225 */       topTexture = 26;
/* 226 */       btmTexture = 26;
/*     */       
/* 228 */       GL11.glDisable(2896);
/*     */       
/* 230 */       GL11.glEnable(3042);
/* 231 */       GL11.glBlendFunc(770, 771);
/*     */       
/* 233 */       GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
/* 234 */       tessellator.b();
/* 235 */       tessellator.b(0.0F, 0.0F, 0.0F);
/* 236 */       render.b(block, 0.0D, -0.9D, 0.0D, topTexture);
/* 237 */       tessellator.a();
/*     */       
/* 239 */       tessellator.b();
/* 240 */       tessellator.b(0.0F, -1.0F, 0.0F);
/* 241 */       render.a(block, 0.0D, 0.1D, 0.0D, btmTexture);
/* 242 */       tessellator.a();
/*     */       
/* 244 */       tessellator.b();
/* 245 */       tessellator.b(0.0F, 0.0F, -1.0F);
/* 246 */       render.c(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 247 */       tessellator.a();
/* 248 */       tessellator.b();
/* 249 */       tessellator.b(0.0F, 0.0F, 1.0F);
/* 250 */       render.d(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 251 */       tessellator.a();
/* 252 */       tessellator.b();
/* 253 */       tessellator.b(-1.0F, 0.0F, 0.0F);
/* 254 */       render.e(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 255 */       tessellator.a();
/* 256 */       tessellator.b();
/* 257 */       tessellator.b(1.0F, 0.0F, 0.0F);
/* 258 */       render.f(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 259 */       tessellator.a();
/*     */       
/* 261 */       tessellator.b();
/* 262 */       tessellator.b(0.0F, 0.0F, -1.0F);
/* 263 */       render.c(block, 0.0D, 0.0D, 1.0D, sideTexture);
/* 264 */       tessellator.a();
/* 265 */       tessellator.b();
/* 266 */       tessellator.b(0.0F, 0.0F, 1.0F);
/* 267 */       render.d(block, 0.0D, 0.0D, -1.0D, sideTexture);
/* 268 */       tessellator.a();
/* 269 */       tessellator.b();
/* 270 */       tessellator.b(-1.0F, 0.0F, 0.0F);
/* 271 */       render.e(block, 1.0D, 0.0D, 0.0D, sideTexture);
/* 272 */       tessellator.a();
/* 273 */       tessellator.b();
/* 274 */       tessellator.b(1.0F, 0.0F, 0.0F);
/* 275 */       render.f(block, -1.0D, 0.0D, 0.0D, sideTexture);
/* 276 */       tessellator.a();
/*     */       
/* 278 */       GL11.glTranslatef(0.5F, 0.5F, 0.5F);
/* 279 */       GL11.glDisable(3042);
/* 280 */       GL11.glEnable(2896);
/*     */     
/*     */     }
/* 283 */     else if (meta == 10) {
/*     */       
/* 285 */       topTexture = 39;
/* 286 */       sideTexture = 40;
/*     */ 
/*     */       
/* 289 */       GL11.glDisable(2896);
/* 290 */       GL11.glEnable(3042);
/* 291 */       GL11.glBlendFunc(770, 771);
/*     */       
/* 293 */       GL11.glTranslatef(-0.5F, -0.25F, -0.5F);
/* 294 */       tessellator.b();
/* 295 */       tessellator.b(0.0F, 0.0F, 0.0F);
/* 296 */       render.b(block, 0.0D, -1.0D, 0.0D, topTexture);
/* 297 */       tessellator.a();
/*     */       
/* 299 */       tessellator.b();
/* 300 */       tessellator.b(0.0F, 0.0F, -1.0F);
/* 301 */       render.c(block, 0.0D, 0.0D, 0.3125D, sideTexture);
/* 302 */       tessellator.a();
/* 303 */       tessellator.b();
/* 304 */       tessellator.b(0.0F, 0.0F, 1.0F);
/* 305 */       render.d(block, 0.0D, 0.0D, -0.3125D, sideTexture);
/* 306 */       tessellator.a();
/* 307 */       tessellator.b();
/* 308 */       tessellator.b(-1.0F, 0.0F, 0.0F);
/* 309 */       render.e(block, 0.3125D, 0.0D, 0.0D, sideTexture);
/* 310 */       tessellator.a();
/* 311 */       tessellator.b();
/* 312 */       tessellator.b(1.0F, 0.0F, 0.0F);
/* 313 */       render.f(block, -0.3125D, 0.0D, 0.0D, sideTexture);
/* 314 */       tessellator.a();
/*     */       
/* 316 */       topTexture = 42;
/*     */       
/* 318 */       tessellator.b();
/* 319 */       tessellator.b(0.0F, 0.0F, 0.0F);
/* 320 */       render.b(block, 0.0D, -0.375D, 0.0D, topTexture);
/* 321 */       tessellator.a();
/*     */ 
/*     */       
/* 324 */       GL11.glTranslatef(0.5F, 0.5F, 0.5F);
/* 325 */       GL11.glDisable(3042);
/* 326 */       GL11.glEnable(2896);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/ItemRenderMultiItem.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */