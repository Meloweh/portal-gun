/*    */ package me.ichun.mods.ichunutil.common.module.worldportals.client.render.culling;
/*    */ 
/*    */ import net.minecraft.client.renderer.culling.ClippingHelper;
/*    */ import net.minecraft.client.renderer.culling.ICamera;
/*    */ import net.minecraft.util.math.AxisAlignedBB;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ @SideOnly(Side.CLIENT)
/*    */ public class Frustum
/*    */   implements ICamera
/*    */ {
/* 19 */   private ClippingHelper clippingHelper = ClippingHelperPortal.getInstance();
/*    */   
/*    */   private double xPosition;
/*    */   
/*    */   public void func_78547_a(double p_78547_1_, double p_78547_3_, double p_78547_5_) {
/* 24 */     this.xPosition = p_78547_1_;
/* 25 */     this.yPosition = p_78547_3_;
/* 26 */     this.zPosition = p_78547_5_;
/*    */   }
/*    */ 
/*    */   
/*    */   private double yPosition;
/*    */   private double zPosition;
/*    */   
/*    */   public boolean isBoxInFrustum(double p_78548_1_, double p_78548_3_, double p_78548_5_, double p_78548_7_, double p_78548_9_, double p_78548_11_) {
/* 34 */     return this.clippingHelper.func_78553_b(p_78548_1_ - this.xPosition, p_78548_3_ - this.yPosition, p_78548_5_ - this.zPosition, p_78548_7_ - this.xPosition, p_78548_9_ - this.yPosition, p_78548_11_ - this.zPosition);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean func_78546_a(AxisAlignedBB p_78546_1_) {
/* 42 */     return isBoxInFrustum(p_78546_1_.field_72340_a, p_78546_1_.field_72338_b, p_78546_1_.field_72339_c, p_78546_1_.field_72336_d, p_78546_1_.field_72337_e, p_78546_1_.field_72334_f);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/client/render/culling/Frustum.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */