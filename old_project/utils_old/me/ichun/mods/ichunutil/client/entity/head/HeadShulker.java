/*    */ package me.ichun.mods.ichunutil.client.entity.head;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.api.client.head.HeadBase;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.monster.EntityShulker;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class HeadShulker
/*    */   extends HeadBase<EntityShulker>
/*    */ {
/*    */   public float getEyeScale(EntityShulker living, float partialTick, int eye) {
/* 19 */     if (living.func_184688_a(partialTick) <= 0.0F)
/*    */     {
/* 21 */       return 0.0F;
/*    */     }
/* 23 */     return this.eyeScale;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public float[] getHeadJointOffset(EntityShulker living, float partialTick, int eye) {
/* 29 */     switch (living.func_184696_cZ())
/*    */     
/*    */     { 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */       
/*    */       default:
/* 59 */         return super.getHeadJointOffset((EntityLivingBase)living, partialTick, eye);
/*    */       case EAST: GlStateManager.func_179114_b(90.0F, 0.0F, 0.0F, 1.0F); GlStateManager.func_179114_b(90.0F, 1.0F, 0.0F, 0.0F); GlStateManager.func_179109_b(1.0F, -1.0F, 0.0F); GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/*    */       case WEST: GlStateManager.func_179114_b(-90.0F, 0.0F, 0.0F, 1.0F); GlStateManager.func_179114_b(90.0F, 1.0F, 0.0F, 0.0F); GlStateManager.func_179109_b(-1.0F, -1.0F, 0.0F); GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
/*    */       case NORTH: GlStateManager.func_179114_b(90.0F, 1.0F, 0.0F, 0.0F); GlStateManager.func_179109_b(0.0F, -1.0F, -1.0F);
/*    */       case SOUTH: GlStateManager.func_179114_b(180.0F, 0.0F, 0.0F, 1.0F); GlStateManager.func_179114_b(90.0F, 1.0F, 0.0F, 0.0F); GlStateManager.func_179109_b(0.0F, -1.0F, 1.0F);
/*    */       case UP:
/* 65 */         break; }  GlStateManager.func_179114_b(180.0F, 1.0F, 0.0F, 0.0F); GlStateManager.func_179109_b(0.0F, -2.0F, 0.0F); } public float getHeadPitch(EntityShulker living, float partialTick, int eye) { return 0.0F; }
/*    */ 
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/head/HeadShulker.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */