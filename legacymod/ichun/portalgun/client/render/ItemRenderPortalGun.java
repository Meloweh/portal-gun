/*     */ package portalgun.client.render;
/*     */ 
/*     */ import amj;
/*     */ import awt;
/*     */ import bao;
/*     */ import baq;
/*     */ import bbj;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraftforge.client.ForgeHooksClient;
/*     */ import net.minecraftforge.client.IItemRenderer;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.client.model.ModelPortalGun;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.item.ItemPotato;
/*     */ import qx;
/*     */ import um;
/*     */ 
/*     */ public class ItemRenderPortalGun implements IItemRenderer {
/*  21 */   protected awt gunModel = (awt)new ModelPortalGun();
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean handleRenderType(um item, IItemRenderer.ItemRenderType type) {
/*  27 */     switch (type) {
/*     */ 
/*     */       
/*     */       case EQUIPPED:
/*  31 */         return (PortalGun.getSettings("portalGunModel") == 1);
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  38 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, um item, IItemRenderer.ItemRendererHelper helper) {
/*  44 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public void renderItem(IItemRenderer.ItemRenderType type, um item, Object... data) {
/*     */     boolean isFirstPerson;
/*  50 */     switch (type) {
/*     */ 
/*     */       
/*     */       case EQUIPPED:
/*  54 */         GL11.glPushMatrix();
/*  55 */         GL11.glEnable(3042);
/*  56 */         GL11.glBlendFunc(770, 771);
/*     */         
/*  58 */         ForgeHooksClient.bindTexture("/portalgun/skin_apg.png", 0);
/*     */         
/*  60 */         isFirstPerson = false;
/*     */         
/*  62 */         if (data[1] != null && data[1] instanceof qx) {
/*     */           
/*  64 */           if ((qx)data[1] != (Minecraft.x()).h || (Minecraft.x()).y.T != 0 || (((Minecraft.x()).r instanceof avs || (Minecraft.x()).r instanceof avl) && bbj.a.i == 180.0F)) {
/*     */             
/*  66 */             GL11.glTranslatef(1.03F, 0.3F, 0.017F);
/*     */           }
/*     */           else {
/*     */             
/*  70 */             isFirstPerson = true;
/*  71 */             GL11.glTranslatef(0.83F, 0.15F, 0.0F);
/*  72 */             GL11.glRotatef(2.0F, 1.0F, 0.0F, 0.0F);
/*  73 */             GL11.glRotatef(3.0F, 0.0F, 0.0F, 1.0F);
/*  74 */             GL11.glRotatef(-10.0F, 0.0F, 0.0F, 1.0F);
/*  75 */             GL11.glTranslatef(0.1F, 0.12F, 0.0F);
/*     */           } 
/*     */           
/*  78 */           ((ModelPortalGun)this.gunModel).renderColour = PortalGun.getCHex(PortalGun.getOwnerName((qx)data[1], ((qx)data[1]).bI.c) + ((item.b() instanceof portalgun.common.item.ItemPortalGunBlue) ? 1 : 2));
/*     */         }
/*     */         else {
/*     */           
/*  82 */           GL11.glTranslatef(0.15F, 1.55F, -0.045F);
/*  83 */           ((ModelPortalGun)this.gunModel).renderColour = PortalGun.getCHex("def" + ((item.b() instanceof portalgun.common.item.ItemPortalGunBlue) ? 1 : 2));
/*     */         } 
/*     */ 
/*     */         
/*  87 */         GL11.glRotatef(84.0F, 0.0F, 1.0F, 0.0F);
/*  88 */         GL11.glRotatef(-35.0F, 1.0F, 0.0F, 0.0F);
/*  89 */         GL11.glRotatef(181.0F, 0.0F, 0.0F, 1.0F);
/*     */         
/*  91 */         this.gunModel.a((lq)data[1], 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
/*  92 */         ForgeHooksClient.unbindTexture();
/*     */         
/*  94 */         if (item.j() == 1 || item.j() == 2) {
/*     */           
/*  96 */           GL11.glScalef(1.8F, 1.8F, 1.8F);
/*  97 */           ForgeHooksClient.bindTexture("/portalgun/blocks.png", 0);
/*  98 */           bao tessellator = bao.a;
/*     */           
/* 100 */           GL11.glTranslatef(-0.09F, 0.0021F, -0.18F);
/* 101 */           GL11.glRotatef(270.0F, 0.0F, 0.0F, 1.0F);
/* 102 */           GL11.glRotatef(2.0F, 0.0F, 1.0F, 0.0F);
/* 103 */           float scale = 0.18F;
/* 104 */           GL11.glScalef(scale, scale, scale);
/*     */           
/* 106 */           int renderColour = (item.j() == 1) ? 6453679 : 13341999;
/*     */           
/* 108 */           float ff = (renderColour >> 16 & 0xFF) / 255.0F;
/* 109 */           float ff1 = (renderColour >> 8 & 0xFF) / 255.0F;
/* 110 */           float ff2 = (renderColour & 0xFF) / 255.0F;
/*     */           
/* 112 */           float ff3 = 0.5F;
/* 113 */           float ff10 = ff3 * ff;
/* 114 */           float ff13 = ff3 * ff1;
/* 115 */           float ff16 = ff3 * ff2;
/* 116 */           float ff19 = 1.2F;
/*     */           
/* 118 */           GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*     */           
/* 120 */           tessellator.b();
/* 121 */           tessellator.b(1.0F, 0.0F, 0.0F);
/* 122 */           ((baq)data[0]).a(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
/* 123 */           ((baq)data[0]).f(amj.be, 0.0D, 0.0D, 0.0D, 15);
/* 124 */           ((baq)data[0]).f(amj.be, 0.0D, 0.0D, -0.55D, 15);
/* 125 */           tessellator.a();
/*     */           
/* 127 */           GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */           
/* 129 */           ForgeHooksClient.unbindTexture();
/*     */         } 
/* 131 */         if (item.j() == 3 || item.j() == 4) {
/*     */           
/* 133 */           GL11.glScalef(1.8F, 1.8F, 1.8F);
/* 134 */           bao tessellator = bao.a;
/* 135 */           tessellator.b(1.0F, 0.0F, 0.0F);
/*     */           
/* 137 */           if (item.j() == 3) {
/*     */             
/* 139 */             GL11.glTranslatef(-0.06F, -0.34F, 0.3F);
/*     */           }
/*     */           else {
/*     */             
/* 143 */             GL11.glTranslatef(-0.04F, -0.36F, 0.3F);
/*     */           } 
/*     */           
/* 146 */           GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
/* 147 */           GL11.glRotatef(-66.0F, 1.0F, 0.0F, 1.0F);
/*     */           
/* 149 */           float scale = 0.15F;
/* 150 */           GL11.glScalef(scale, scale, scale);
/*     */           
/* 152 */           if (!isFirstPerson) {
/*     */             
/* 154 */             GL11.glRotatef(180.0F, -1.0F, 1.0F, 1.0F);
/* 155 */             if (item.j() == 3) {
/*     */               
/* 157 */               GL11.glTranslatef(-0.1F, -0.36F, 0.36F);
/*     */             }
/*     */             else {
/*     */               
/* 161 */               GL11.glTranslatef(-0.1F, -0.15F, 0.15F);
/*     */             } 
/*     */           } 
/*     */ 
/*     */           
/* 166 */           if (item.j() == 3) {
/*     */             
/* 168 */             bbj.a.f.a((md)data[1], new um(PortalGun.itemBacon), 0);
/*     */           }
/*     */           else {
/*     */             
/* 172 */             boolean isPlayer = data[1] instanceof qx;
/* 173 */             ((ItemPotato)PortalGun.itemPotato).renderPass = 0;
/* 174 */             bbj.a.f.a((md)data[1], new um(PortalGun.itemPotato), 0);
/* 175 */             if (isFirstPerson) {
/*     */               
/* 177 */               GL11.glTranslatef(0.04F, 0.0F, 0.0F);
/*     */             }
/*     */             else {
/*     */               
/* 181 */               GL11.glTranslatef(0.07F, 0.0F, 0.0F);
/* 182 */               if (isPlayer)
/*     */               {
/* 184 */                 GL11.glTranslatef(0.04F, 0.0F, 0.0F);
/*     */               }
/*     */             } 
/* 187 */             ((ItemPotato)PortalGun.itemPotato).renderPass = 1;
/* 188 */             bbj.a.f.a((md)data[1], new um(PortalGun.itemPotato), 1);
/* 189 */             ((ItemPotato)PortalGun.itemPotato).renderPass = -1;
/*     */           } 
/*     */         } 
/*     */         
/* 193 */         GL11.glDisable(3042);
/*     */         
/* 195 */         GL11.glPopMatrix();
/*     */         break;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/ItemRenderPortalGun.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */