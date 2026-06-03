/*    */ package me.ichun.mods.portalgun.client.sound;
/*    */ 
/*    */ import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
/*    */ import net.minecraft.client.audio.ISound;
/*    */ import net.minecraft.client.audio.MovingSound;
/*    */ import net.minecraft.util.SoundCategory;
/*    */ import net.minecraft.util.SoundEvent;
/*    */ 
/*    */ public class PortalGunGrabSound
/*    */   extends MovingSound
/*    */ {
/*    */   public final PortalGunGrabHandler handler;
/*    */   
/*    */   public PortalGunGrabSound(SoundEvent soundIn, SoundCategory categoryIn, float volume, float pitch, PortalGunGrabHandler handler) {
/* 15 */     super(soundIn, categoryIn);
/* 16 */     this.field_147662_b = volume;
/* 17 */     this.field_147663_c = pitch;
/* 18 */     this.handler = handler;
/* 19 */     this.field_147666_i = ISound.AttenuationType.NONE;
/* 20 */     this.field_147659_g = true;
/* 21 */     this.field_147665_h = 0;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void func_73660_a() {
/* 27 */     this.field_147668_j = this.handler.terminated;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/sound/PortalGunGrabSound.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */