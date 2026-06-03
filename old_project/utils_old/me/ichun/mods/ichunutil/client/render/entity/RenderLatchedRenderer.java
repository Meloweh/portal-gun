/*    */ package me.ichun.mods.ichunutil.client.render.entity;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.entity.EntityLatchedRenderer;
/*    */ import net.minecraft.client.renderer.entity.Render;
/*    */ import net.minecraft.client.renderer.entity.RenderManager;
/*    */ import net.minecraft.client.resources.DefaultPlayerSkin;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraftforge.common.MinecraftForge;
/*    */ import net.minecraftforge.fml.client.registry.IRenderFactory;
/*    */ import net.minecraftforge.fml.common.eventhandler.Event;
/*    */ 
/*    */ public class RenderLatchedRenderer
/*    */   extends Render<EntityLatchedRenderer> {
/*    */   public RenderLatchedRenderer(RenderManager renderManager) {
/* 16 */     super(renderManager);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   protected ResourceLocation getEntityTexture(EntityLatchedRenderer entity) {
/* 22 */     return DefaultPlayerSkin.func_177335_a();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void doRender(EntityLatchedRenderer entity, double d, double d1, double d2, float f, float f1) {
/* 28 */     MinecraftForge.EVENT_BUS.post(new RenderLatchedRendererEvent(entity, d, d1, d2, f, f1));
/*    */   }
/*    */   
/*    */   public class RenderLatchedRendererEvent
/*    */     extends Event
/*    */   {
/*    */     public final EntityLatchedRenderer ent;
/*    */     public final double x;
/*    */     public final double y;
/*    */     public final double z;
/*    */     public final float yaw;
/*    */     public final float partialTick;
/*    */     
/*    */     public RenderLatchedRendererEvent(EntityLatchedRenderer ent, double x, double y, double z, float yaw, float partialTick) {
/* 42 */       this.ent = ent;
/* 43 */       this.x = x;
/* 44 */       this.y = y;
/* 45 */       this.z = z;
/* 46 */       this.yaw = yaw;
/* 47 */       this.partialTick = partialTick;
/*    */     }
/*    */   }
/*    */ 
/*    */   
/*    */   public static class RenderFactory
/*    */     implements IRenderFactory<EntityLatchedRenderer>
/*    */   {
/*    */     public Render<EntityLatchedRenderer> createRenderFor(RenderManager manager) {
/* 56 */       return new RenderLatchedRenderer(manager);
/*    */     }
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/render/entity/RenderLatchedRenderer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */