/*    */ package me.ichun.mods.ichunutil.client.module.patron;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.common.core.tracker.EntityTrackerRegistry;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.module.patron.PatronInfo;
/*    */ import me.ichun.mods.morph.api.MorphApi;
/*    */ import net.minecraft.client.entity.AbstractClientPlayer;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraft.util.math.Vec3d;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class PatronTracker
/*    */   implements EntityTrackerRegistry.IAdditionalTrackerInfo
/*    */ {
/*    */   public boolean canRender;
/*    */   public float pitchChange;
/*    */   public float yawChange;
/*    */   public float elytraX;
/*    */   public float elytraZ;
/*    */   public ResourceLocation txLocation;
/*    */   
/*    */   public void track(EntityTrackerRegistry.EntityInfo info) {
/* 28 */     if (info.tracked instanceof EntityPlayer) {
/*    */       
/* 30 */       EntityPlayer player = (EntityPlayer)info.tracked;
/* 31 */       float speed = 7.5F;
/* 32 */       this.pitchChange = (player.func_130014_f_()).field_73012_v.nextFloat() * speed * 2.0F - speed;
/* 33 */       this.yawChange = (player.func_130014_f_()).field_73012_v.nextFloat() * speed * 2.0F - speed;
/*    */       
/* 35 */       this.canRender = false;
/* 36 */       for (PatronInfo info1 : PatronEffectRenderer.patrons) {
/*    */         
/* 38 */         if (info1.id.equals(player.func_146103_bH().getId().toString().replaceAll("-", "")) && info1.effectType == PatronEffectRenderer.EnumEffect.VOXEL.getId()) {
/*    */           
/* 40 */           this.canRender = true;
/*    */           break;
/*    */         } 
/*    */       } 
/* 44 */       this.txLocation = ((AbstractClientPlayer)player).func_110306_p();
/* 45 */       if (this.canRender && (player.func_82150_aj() || player.func_70608_bn()))
/*    */       {
/* 47 */         this.canRender = false;
/*    */       }
/* 49 */       if (this.canRender && iChunUtil.hasMorphMod())
/*    */       {
/* 51 */         if (MorphApi.getApiImpl().hasMorph(player.func_70005_c_(), Side.CLIENT)) {
/*    */           
/* 53 */           if (MorphApi.getApiImpl().morphProgress(player.func_70005_c_(), Side.CLIENT) < 1.0F || !(MorphApi.getApiImpl().getMorphEntity(player.func_130014_f_(), player.func_70005_c_(), Side.CLIENT) instanceof AbstractClientPlayer))
/*    */           {
/* 55 */             this.canRender = false;
/*    */           }
/* 57 */           if (MorphApi.getApiImpl().getMorphEntity(player.func_130014_f_(), player.func_70005_c_(), Side.CLIENT) instanceof AbstractClientPlayer)
/*    */           {
/* 59 */             this.txLocation = ((AbstractClientPlayer)MorphApi.getApiImpl().getMorphEntity(player.func_130014_f_(), player.func_70005_c_(), Side.CLIENT)).func_110306_p();
/*    */           }
/*    */         } 
/*    */       }
/*    */       
/* 64 */       float f = 0.2617994F;
/* 65 */       float f1 = -0.2617994F;
/*    */       
/* 67 */       if (player.func_184613_cA()) {
/*    */         
/* 69 */         float f4 = 1.0F;
/*    */         
/* 71 */         double motionX = player.field_70165_t - player.field_70169_q;
/* 72 */         double motionY = player.field_70163_u - player.field_70167_r;
/* 73 */         double motionZ = player.field_70161_v - player.field_70166_s;
/* 74 */         if (motionY < 0.0D) {
/*    */           
/* 76 */           Vec3d vec3d = (new Vec3d(motionX, motionY, motionZ)).func_72432_b();
/* 77 */           f4 = 1.0F - (float)Math.pow(-vec3d.field_72448_b, 1.5D);
/*    */         } 
/*    */         
/* 80 */         f = f4 * 0.34906584F + (1.0F - f4) * f;
/* 81 */         f1 = f4 * -1.5707964F + (1.0F - f4) * f1;
/*    */       }
/* 83 */       else if (player.func_70093_af()) {
/*    */         
/* 85 */         f = 0.69813174F;
/* 86 */         f1 = -0.7853982F;
/*    */       } 
/*    */       
/* 89 */       this.elytraX = f;
/* 90 */       this.elytraZ = f1;
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/module/patron/PatronTracker.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */