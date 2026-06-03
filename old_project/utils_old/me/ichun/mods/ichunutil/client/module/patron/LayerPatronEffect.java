/*    */ package me.ichun.mods.ichunutil.client.module.patron;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.model.ModelBee;
/*    */ import me.ichun.mods.ichunutil.client.model.ModelSnout;
/*    */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*    */ import me.ichun.mods.ichunutil.common.core.util.EventCalendar;
/*    */ import me.ichun.mods.ichunutil.common.core.util.ResourceHelper;
/*    */ import me.ichun.mods.ichunutil.common.module.patron.PatronInfo;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.client.renderer.entity.RenderPlayer;
/*    */ import net.minecraft.client.renderer.entity.layers.LayerRenderer;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ 
/*    */ public class LayerPatronEffect implements LayerRenderer<EntityPlayer> {
/* 17 */   public ModelSnout modelSnout = new ModelSnout();
/* 18 */   public ModelBee modelBee = new ModelBee();
/*    */   
/*    */   public RenderPlayer parentRenderer;
/* 21 */   public static final ResourceLocation texBee = new ResourceLocation("ichunutil", "textures/model/bee.png");
/*    */ 
/*    */   
/*    */   public LayerPatronEffect(RenderPlayer render) {
/* 25 */     this.parentRenderer = render;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void doRenderLayer(EntityPlayer player, float f, float f1, float renderTick, float f2, float f3, float f4, float f5) {
/* 32 */     PatronInfo info = PatronEffectRenderer.getPatronInfo(player);
/*    */     
/* 34 */     if (!player.func_82150_aj() && !player.func_175149_v()) {
/*    */       
/* 36 */       if (EventCalendar.isAFDay() || (info != null && info.showEffect && info.effectType == PatronEffectRenderer.EnumEffect.PIG_SNOUT.getId())) {
/*    */         
/* 38 */         this.parentRenderer.func_110776_a(ResourceHelper.texPig);
/*    */         
/* 40 */         GlStateManager.func_179094_E();
/*    */         
/* 42 */         if (player.func_70093_af())
/*    */         {
/* 44 */           GlStateManager.func_179109_b(0.0F, 0.265F, 0.0F);
/*    */         }
/*    */         
/* 47 */         GlStateManager.func_179114_b(EntityHelper.interpolateValues(player.field_70758_at, player.field_70759_as, renderTick) - EntityHelper.interpolateValues(player.field_70760_ar, player.field_70761_aq, renderTick), 0.0F, 1.0F, 0.0F);
/* 48 */         if (player.func_184599_cB() > 4) {
/*    */           
/* 50 */           GlStateManager.func_179114_b((float)Math.toDegrees(-0.7853981852531433D), 1.0F, 0.0F, 0.0F);
/*    */         }
/*    */         else {
/*    */           
/* 54 */           GlStateManager.func_179114_b(EntityHelper.interpolateValues(player.field_70127_C, player.field_70125_A, renderTick), 1.0F, 0.0F, 0.0F);
/*    */         } 
/*    */         
/* 57 */         this.modelSnout.render(0.0625F);
/*    */         
/* 59 */         GlStateManager.func_179121_F();
/*    */       } 
/* 61 */       if (info != null && info.showEffect) {
/*    */         float sinProg1, sinProg2, pitchOffset;
/* 63 */         PatronEffectRenderer.EnumEffect effect = PatronEffectRenderer.EnumEffect.getById(info.effectType);
/* 64 */         switch (effect) {
/*    */ 
/*    */           
/*    */           case BEE:
/* 68 */             this.parentRenderer.func_110776_a(texBee);
/*    */             
/* 70 */             GlStateManager.func_179094_E();
/*    */             
/* 72 */             if (player.func_70093_af())
/*    */             {
/* 74 */               GlStateManager.func_179109_b(0.0F, 0.265F, 0.0F);
/*    */             }
/*    */             
/* 77 */             sinProg1 = (float)Math.sin(Math.toRadians((player.field_70173_aa / 30.0F * 360.0F)));
/* 78 */             sinProg2 = (float)Math.sin(Math.toRadians((player.field_70173_aa / 20.0F * 360.0F)));
/* 79 */             pitchOffset = ((player.func_184599_cB() > 4) ? 60.0F : Math.abs(EntityHelper.interpolateValues(player.field_70127_C, player.field_70125_A, renderTick))) / 90.0F;
/*    */             
/* 81 */             GlStateManager.func_179114_b((player.field_70173_aa + renderTick) / 40.0F * 360.0F, 0.0F, 1.0F, 0.0F);
/*    */             
/* 83 */             GlStateManager.func_179109_b(0.4F + pitchOffset * 0.25F + sinProg1 * 0.05F, -0.25F + pitchOffset * 0.15F + sinProg2 * 0.05F, 0.0F);
/*    */             
/* 85 */             this.modelBee.render(0.0625F);
/*    */             
/* 87 */             GlStateManager.func_179121_F();
/*    */             break;
/*    */         } 
/*    */       } 
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean func_177142_b() {
/* 99 */     return false;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/patron/LayerPatronEffect.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */