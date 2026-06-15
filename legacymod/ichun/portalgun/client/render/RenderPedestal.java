/*     */ package portalgun.client.render;
/*     */ 
/*     */ import amj;
/*     */ import awt;
/*     */ import bao;
/*     */ import baq;
/*     */ import bbj;
/*     */ import bbk;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import lq;
/*     */ import md;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraftforge.client.ForgeHooksClient;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.client.model.ModelPedestal;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityPedestal;
/*     */ import portalgun.common.item.ItemPotato;
/*     */ import qr;
/*     */ import um;
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class RenderPedestal extends bbk {
/*  25 */   protected awt modelPedestal = (awt)new ModelPedestal();
/*  26 */   private baq renderblock = new baq();
/*     */ 
/*     */ 
/*     */   
/*     */   public void renderPedestal(EntityPedestal apg, double par2, double par4, double par6, float par8, float par9) {
/*  31 */     GL11.glPushMatrix();
/*  32 */     GL11.glTranslatef((float)par2, (float)par4 + (((Minecraft.x()).h == null) ? 0.0F : ((Minecraft.x()).h.M - (Minecraft.x()).h.e())), (float)par6);
/*  33 */     a("/portalgun/skin_apg.png");
/*  34 */     float scale = 0.8F;
/*  35 */     GL11.glScalef(-scale, -scale, scale);
/*  36 */     GL11.glTranslatef(0.0F, 0.375F, 0.0F);
/*  37 */     ((ModelPedestal)this.modelPedestal).renderTick = par9;
/*  38 */     this.modelPedestal.a((lq)apg, 0.0F, 0.0F, 0.0F, apg.z, apg.B, 0.0625F);
/*     */     
/*  40 */     GL11.glPushMatrix();
/*     */     
/*  42 */     GL11.glRotatef(180.0F + apg.z + (apg.z - apg.B) * par9, 0.0F, 1.0F, 0.0F);
/*     */     
/*  44 */     if (apg.getPortalGun() != null) {
/*     */       
/*  46 */       if (apg.getPortalGun().j() == 1 || apg.getPortalGun().j() == 2) {
/*     */         
/*  48 */         GL11.glScalef(1.8F, 1.8F, 1.8F);
/*  49 */         ForgeHooksClient.bindTexture("/portalgun/blocks.png", 0);
/*  50 */         bao tessellator = bao.a;
/*     */         
/*  52 */         GL11.glTranslatef(-0.09F, 0.0021F, -0.18F);
/*  53 */         GL11.glRotatef(270.0F, 0.0F, 0.0F, 1.0F);
/*  54 */         GL11.glRotatef(2.0F, 0.0F, 1.0F, 0.0F);
/*  55 */         float scale1 = 0.18F;
/*  56 */         GL11.glScalef(scale1, scale1, scale1);
/*     */         
/*  58 */         int renderColour = (apg.getPortalGun().j() == 1) ? 6453679 : 13341999;
/*     */         
/*  60 */         float ff = (renderColour >> 16 & 0xFF) / 255.0F;
/*  61 */         float ff1 = (renderColour >> 8 & 0xFF) / 255.0F;
/*  62 */         float ff2 = (renderColour & 0xFF) / 255.0F;
/*     */         
/*  64 */         float ff3 = 0.5F;
/*  65 */         float ff10 = ff3 * ff;
/*  66 */         float ff13 = ff3 * ff1;
/*  67 */         float ff16 = ff3 * ff2;
/*  68 */         float ff19 = 0.4F;
/*     */         
/*  70 */         GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*     */         
/*  72 */         tessellator.b();
/*  73 */         tessellator.b(1.0F, 0.0F, 0.0F);
/*  74 */         this.renderblock.a(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
/*  75 */         this.renderblock.f(amj.be, 0.0D, 0.0D, 0.0D, 15);
/*  76 */         this.renderblock.f(amj.be, 0.0D, 0.0D, -0.55D, 15);
/*  77 */         tessellator.a();
/*     */         
/*  79 */         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */         
/*  81 */         ForgeHooksClient.unbindTexture();
/*     */       } 
/*  83 */       if (apg.getPortalGun().j() == 3 || apg.getPortalGun().j() == 4) {
/*     */         
/*  85 */         GL11.glScalef(1.8F, 1.8F, 1.8F);
/*  86 */         bao tessellator = bao.a;
/*  87 */         tessellator.b(1.0F, 0.0F, 0.0F);
/*     */         
/*  89 */         if (apg.getPortalGun().j() == 3) {
/*     */           
/*  91 */           GL11.glTranslatef(-0.06F, -0.34F, 0.3F);
/*     */         }
/*     */         else {
/*     */           
/*  95 */           GL11.glTranslatef(-0.04F, -0.36F, 0.3F);
/*     */         } 
/*     */         
/*  98 */         GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
/*  99 */         GL11.glRotatef(-66.0F, 1.0F, 0.0F, 1.0F);
/*     */         
/* 101 */         float scale1 = 0.15F;
/* 102 */         GL11.glScalef(scale1, scale1, scale1);
/*     */         
/* 104 */         GL11.glRotatef(180.0F, -1.0F, 1.0F, 1.0F);
/* 105 */         if (apg.getPortalGun().j() == 3) {
/*     */           
/* 107 */           GL11.glTranslatef(-0.1F, -0.36F, 0.36F);
/*     */         }
/*     */         else {
/*     */           
/* 111 */           GL11.glTranslatef(-0.1F, -0.15F, 0.15F);
/*     */         } 
/*     */         
/* 114 */         qr zombie = new qr(apg.p);
/* 115 */         zombie.b(apg.t, apg.u, apg.v, apg.z, apg.A);
/* 116 */         if (apg.getPortalGun().j() == 3) {
/*     */           
/* 118 */           bbj.a.f.a((md)zombie, new um(PortalGun.itemBacon), 0);
/*     */         }
/*     */         else {
/*     */           
/* 122 */           ((ItemPotato)PortalGun.itemPotato).renderPass = 0;
/* 123 */           bbj.a.f.a((md)zombie, new um(PortalGun.itemPotato), 0);
/* 124 */           GL11.glTranslatef(0.07F, 0.0F, 0.0F);
/* 125 */           ((ItemPotato)PortalGun.itemPotato).renderPass = 1;
/* 126 */           bbj.a.f.a((md)zombie, new um(PortalGun.itemPotato), 1);
/* 127 */           ((ItemPotato)PortalGun.itemPotato).renderPass = -1;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 132 */     GL11.glPopMatrix();
/*     */     
/* 134 */     GL11.glPopMatrix();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(lq par1Entity, double par2, double par4, double par6, float par8, float par9) {
/* 140 */     renderPedestal((EntityPedestal)par1Entity, par2, par4, par6, par8, par9);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderPedestal.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */