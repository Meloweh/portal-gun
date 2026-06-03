/*    */ package me.ichun.mods.portalgun.client.render;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*    */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*    */ import me.ichun.mods.portalgun.client.model.ModelPortalProjectile;
/*    */ import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.client.renderer.OpenGlHelper;
/*    */ import net.minecraft.client.renderer.entity.Render;
/*    */ import net.minecraft.client.renderer.entity.RenderManager;
/*    */ import net.minecraft.client.renderer.texture.TextureMap;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.util.EnumHandSide;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraft.util.math.MathHelper;
/*    */ import net.minecraft.util.math.Vec3d;
/*    */ import net.minecraftforge.fml.client.registry.IRenderFactory;
/*    */ 
/*    */ public class RenderPortalProjectile extends Render<EntityPortalProjectile> {
/*    */   public ModelPortalProjectile modelPortalProjectile;
/*    */   
/*    */   public RenderPortalProjectile(RenderManager renderManager) {
/* 23 */     super(renderManager);
/* 24 */     this.modelPortalProjectile = new ModelPortalProjectile();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void doRender(EntityPortalProjectile entity, double x, double y, double z, float entityYaw, float partialTicks) {
/* 30 */     GlStateManager.func_179094_E();
/* 31 */     GlStateManager.func_179137_b(x, y, z);
/*    */     
/* 33 */     if (entity.shooter != null) {
/*    */       
/* 35 */       Vec3d look = entity.shooter.func_70040_Z();
/* 36 */       Vec3d pos = new Vec3d(look.field_72450_a * 0.55D - look.field_72449_c * 0.55D, 0.0D, look.field_72449_c * 0.55D + look.field_72450_a * 0.55D);
/* 37 */       float prog = 1.0F - MathHelper.func_76131_a((entity.field_70173_aa + partialTicks) / 5.0F, 0.0F, 1.0F);
/*    */       
/* 39 */       double offX = 0.0D;
/* 40 */       double offY = -0.4D * prog;
/* 41 */       double offZ = 0.0D;
/*    */       
/* 43 */       switch (ItemHandler.getHandSide(entity.shooter, ItemHandler.getUsableDualHandedItem(entity.shooter))) {
/*    */ 
/*    */         
/*    */         case RIGHT:
/* 47 */           offX = pos.field_72450_a * prog;
/* 48 */           offZ = pos.field_72449_c * prog;
/*    */           break;
/*    */ 
/*    */         
/*    */         case LEFT:
/* 53 */           offX = -pos.field_72450_a * prog;
/* 54 */           offZ = -pos.field_72449_c * prog;
/*    */           break;
/*    */       } 
/*    */       
/* 58 */       GlStateManager.func_179137_b(offX, offY, offZ);
/*    */     } 
/*    */     
/* 61 */     GlStateManager.func_179090_x();
/* 62 */     GlStateManager.func_179140_f();
/* 63 */     GlStateManager.func_179147_l();
/* 64 */     GlStateManager.func_187401_a(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
/*    */     
/* 66 */     RendererHelper.setColorFromInt(entity.getColour(), 0.2F);
/*    */     
/* 68 */     OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, 240.0F, 240.0F);
/*    */     
/* 70 */     this.modelPortalProjectile.render(entity, partialTicks, 0.0625F);
/*    */     
/* 72 */     GlStateManager.func_179145_e();
/* 73 */     GlStateManager.func_179098_w();
/* 74 */     GlStateManager.func_179084_k();
/*    */     
/* 76 */     int i = entity.func_70070_b();
/* 77 */     OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, (i % 65536) / 1.0F, (i / 65536) / 1.0F);
/*    */     
/* 79 */     GlStateManager.func_179121_F();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   protected ResourceLocation getEntityTexture(EntityPortalProjectile entity) {
/* 85 */     return TextureMap.field_110575_b;
/*    */   }
/*    */ 
/*    */   
/*    */   public static class RenderFactory
/*    */     implements IRenderFactory<EntityPortalProjectile>
/*    */   {
/*    */     public Render<EntityPortalProjectile> createRenderFor(RenderManager manager) {
/* 93 */       return new RenderPortalProjectile(manager);
/*    */     }
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/render/RenderPortalProjectile.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */