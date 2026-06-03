/*     */ package me.ichun.mods.portalgun.common.portal;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.client.sound.PortalGunGrabSound;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.core.SoundIndex;
/*     */ import me.ichun.mods.portalgun.common.packet.PacketGrabEvent;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.audio.ISound;
/*     */ import net.minecraft.client.audio.PositionedSoundRecord;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.SoundCategory;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ public class PortalGunGrabHandler extends GrabHandler {
/*  23 */   public ItemStack currentItem = ItemStack.field_190927_a;
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public PositionedSoundRecord soundLoc;
/*     */ 
/*     */   
/*     */   public PortalGunGrabHandler(EntityLivingBase grabber, Entity grabbed, float distance) {
/*  30 */     super(grabber, grabbed, distance);
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalGunGrabHandler(String identifier, int grabberId, int grabbedId, float dist) {
/*  35 */     super(identifier, grabberId, grabbedId, dist);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void update() {
/*  41 */     setup();
/*  42 */     if (this.grabber.field_70170_p.field_72995_K && this.currentItem.func_77973_b() == PortalGun.itemPortalGun)
/*     */     {
/*  44 */       handleClient();
/*     */     }
/*  46 */     super.update();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float grabToleranceTillTeleport() {
/*  52 */     setup();
/*  53 */     return 5.0F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean shouldTerminate() {
/*  59 */     setup();
/*     */     
/*  61 */     ItemStack is = ItemHandler.getUsableDualHandedItem(this.grabber);
/*  62 */     return (is.func_190926_b() || is.func_77973_b() != PortalGun.itemPortalGun || super.shouldTerminate());
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void terminate() {
/*  68 */     super.terminate();
/*  69 */     if (this.currentItem.func_77973_b() == PortalGun.itemPortalGun) {
/*     */       
/*  71 */       if (this.grabber.field_70170_p.field_72995_K)
/*     */       {
/*  73 */         terminateClient();
/*     */       }
/*  75 */       EntityHelper.playSoundAtEntity((Entity)this.grabber, SoundIndex.pg_object_use_stop, SoundCategory.PLAYERS, 0.2F, 1.0F);
/*     */     } 
/*     */     
/*  78 */     if (this.grabbed instanceof EntityBlock) {
/*     */       
/*  80 */       EntityBlock block = (EntityBlock)this.grabbed;
/*  81 */       block.setRotFacYaw(0.0F);
/*  82 */       block.setRotFacPitch(0.0F);
/*  83 */       block.setCanRotate(false);
/*     */     } 
/*  85 */     if (!this.grabber.field_70170_p.field_72995_K)
/*     */     {
/*  87 */       PortalGun.channel.sendToAll((AbstractPacket)new PacketGrabEvent(this.identifier, this.grabberId, this.grabbedId, this.grabDistance, false));
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void setup() {
/*  93 */     if (this.time == 0)
/*     */     {
/*  95 */       this.currentItem = ItemHandler.getUsableDualHandedItem(this.grabber);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void handleClient() {
/* 102 */     if (this.grabber == (Minecraft.func_71410_x()).field_71439_g) {
/*     */       
/* 104 */       if (this.time == 0) {
/*     */         
/* 106 */         this.soundLoc = new PositionedSoundRecord(SoundIndex.pg_object_use_lp_start, this.grabber.func_184176_by(), 0.2F, 1.0F, false, 0, ISound.AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
/* 107 */         Minecraft.func_71410_x().func_147118_V().func_147682_a((ISound)this.soundLoc);
/* 108 */         PortalGun.eventHandlerClient.firingTime = 0;
/*     */       }
/* 110 */       else if (this.time == 23) {
/*     */         
/* 112 */         Minecraft.func_71410_x().func_147118_V().func_147682_a((ISound)new PortalGunGrabSound(SoundIndex.pg_object_use_lp_loop, this.grabber.func_184176_by(), 0.2F, 1.0F, this));
/*     */       } 
/* 114 */       if (PortalGun.eventHandlerClient.firingTime > 4)
/*     */       {
/* 116 */         PortalGun.eventHandlerClient.firingTime = 4;
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void terminateClient() {
/* 124 */     if (this.soundLoc != null)
/*     */     {
/* 126 */       Minecraft.func_71410_x().func_147118_V().func_147683_b((ISound)this.soundLoc);
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/portal/PortalGunGrabHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */