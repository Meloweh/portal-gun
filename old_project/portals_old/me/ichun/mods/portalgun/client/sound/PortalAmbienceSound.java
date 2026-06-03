/*    */ package me.ichun.mods.portalgun.client.sound;
/*    */ 
/*    */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*    */ import net.minecraft.client.audio.ITickableSound;
/*    */ import net.minecraft.client.audio.PositionedSound;
/*    */ import net.minecraft.util.SoundCategory;
/*    */ import net.minecraft.util.SoundEvent;
/*    */ 
/*    */ public class PortalAmbienceSound
/*    */   extends PositionedSound
/*    */   implements ITickableSound {
/*    */   public final PortalPlacement portal;
/*    */   
/*    */   public PortalAmbienceSound(SoundEvent soundIn, SoundCategory categoryIn, float volume, float pitch, PortalPlacement portal) {
/* 15 */     super(soundIn, categoryIn);
/* 16 */     this.field_147662_b = volume;
/* 17 */     this.field_147663_c = pitch;
/* 18 */     this.portal = portal;
/* 19 */     this.field_147659_g = true;
/* 20 */     this.field_147665_h = 0;
/* 21 */     this.field_147660_d = (float)(portal.getPosition()).field_72450_a;
/* 22 */     this.field_147661_e = (float)(portal.getPosition()).field_72448_b;
/* 23 */     this.field_147658_f = (float)(portal.getPosition()).field_72449_c;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void func_73660_a() {}
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean func_147667_k() {
/* 34 */     return !this.portal.isValid();
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/sound/PortalAmbienceSound.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */