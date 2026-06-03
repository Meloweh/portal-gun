/*     */ package me.ichun.mods.ichunutil.client.entity;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.common.MinecraftForge;
/*     */ import net.minecraftforge.event.entity.EntityEvent;
/*     */ import net.minecraftforge.fml.common.eventhandler.Event;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class EntityLatchedRenderer
/*     */   extends Entity
/*     */ {
/*     */   public Entity latchedEnt;
/*     */   public long lastUpdate;
/*     */   public int maxDeathPersistTime;
/*     */   public int currentDeathPersistTime;
/*     */   
/*     */   public EntityLatchedRenderer(World par1World) {
/*  26 */     super(par1World);
/*  27 */     func_70105_a(0.1F, 0.1F);
/*  28 */     this.lastUpdate = iChunUtil.eventHandlerClient.ticks;
/*  29 */     this.maxDeathPersistTime = this.currentDeathPersistTime = 0;
/*  30 */     func_82142_c(true);
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityLatchedRenderer(World par1World, Entity ent) {
/*  35 */     super(par1World);
/*  36 */     func_70105_a(ent.field_70130_N * 0.75F, ent.field_70131_O * 0.75F);
/*  37 */     this.latchedEnt = ent;
/*  38 */     func_70012_b(this.latchedEnt.field_70165_t, this.latchedEnt.field_70163_u, this.latchedEnt.field_70161_v, this.latchedEnt.field_70177_z, this.latchedEnt.field_70125_A);
/*  39 */     this.lastUpdate = iChunUtil.eventHandlerClient.ticks;
/*  40 */     func_82142_c(true);
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityLatchedRenderer setIgnoreFrustumCheck() {
/*  45 */     this.field_70158_ak = true;
/*  46 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityLatchedRenderer setRenderSize(float width, float height) {
/*  51 */     if (!this.field_70158_ak)
/*     */     {
/*  53 */       if (width > this.field_70130_N && height > this.field_70131_O) {
/*     */         
/*  55 */         func_70105_a(width, height);
/*     */       }
/*  57 */       else if (width > this.field_70130_N) {
/*     */         
/*  59 */         func_70105_a(width, this.field_70131_O);
/*     */       }
/*  61 */       else if (height > this.field_70131_O) {
/*     */         
/*  63 */         func_70105_a(this.field_70130_N, height);
/*     */       } 
/*     */     }
/*  66 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityLatchedRenderer setDeathPersistTime(int ticks) {
/*  71 */     if (ticks > this.maxDeathPersistTime)
/*     */     {
/*  73 */       this.maxDeathPersistTime = ticks;
/*     */     }
/*  75 */     return this;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean func_70112_a(double distance) {
/*  82 */     return (this.latchedEnt != null && this.latchedEnt.func_70112_a(distance));
/*     */   }
/*     */ 
/*     */   
/*     */   public void updatePos() {
/*  87 */     if (this.latchedEnt != null) {
/*     */       
/*  89 */       if (this.latchedEnt.func_70089_S()) {
/*     */         
/*  91 */         this.field_70142_S = this.latchedEnt.field_70142_S;
/*  92 */         this.field_70137_T = this.latchedEnt.field_70137_T;
/*  93 */         this.field_70136_U = this.latchedEnt.field_70136_U;
/*     */         
/*  95 */         this.field_70169_q = this.latchedEnt.field_70169_q;
/*  96 */         this.field_70167_r = this.latchedEnt.field_70167_r;
/*  97 */         this.field_70166_s = this.latchedEnt.field_70166_s;
/*     */         
/*  99 */         this.field_70165_t = this.latchedEnt.field_70165_t;
/* 100 */         this.field_70163_u = this.latchedEnt.field_70163_u;
/* 101 */         this.field_70161_v = this.latchedEnt.field_70161_v;
/*     */       }
/*     */       else {
/*     */         
/* 105 */         this.field_70142_S = this.field_70169_q = this.field_70165_t = this.latchedEnt.field_70165_t;
/* 106 */         this.field_70137_T = this.field_70167_r = this.field_70163_u = this.latchedEnt.field_70163_u;
/* 107 */         this.field_70136_U = this.field_70166_s = this.field_70161_v = this.latchedEnt.field_70161_v;
/*     */       } 
/* 109 */       func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70071_h_() {
/* 116 */     if (this.latchedEnt == null) {
/*     */       return;
/*     */     }
/*     */ 
/*     */     
/* 121 */     this.field_70173_aa++;
/*     */     
/* 123 */     if (!this.latchedEnt.func_70089_S()) {
/*     */       
/* 125 */       this.currentDeathPersistTime++;
/* 126 */       if (this.currentDeathPersistTime > this.maxDeathPersistTime) {
/*     */         
/* 128 */         func_70106_y();
/*     */         
/*     */         return;
/*     */       } 
/*     */     } 
/* 133 */     MinecraftForge.EVENT_BUS.post((Event)new EntityLatchedRendererUpdateEvent(this));
/*     */     
/* 135 */     this.lastUpdate = iChunUtil.eventHandlerClient.ticks;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean shouldRenderInPass(int pass) {
/* 141 */     return (pass == 1);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public int func_70070_b() {
/* 148 */     if (WorldPortalRenderer.renderLevel >= 1 && this.latchedEnt == Minecraft.func_71410_x().func_175606_aa())
/*     */     {
/* 150 */       return super.func_70070_b();
/*     */     }
/* 152 */     return this.latchedEnt.func_70070_b();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70088_a() {}
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_70039_c(NBTTagCompound par1NBTTagCompound) {
/* 163 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70037_a(NBTTagCompound nbttagcompound) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70014_b(NBTTagCompound nbttagcompound) {}
/*     */ 
/*     */   
/*     */   public class EntityLatchedRendererUpdateEvent
/*     */     extends EntityEvent
/*     */   {
/*     */     public final EntityLatchedRenderer ent;
/*     */ 
/*     */     
/*     */     public EntityLatchedRendererUpdateEvent(EntityLatchedRenderer ent) {
/* 182 */       super(ent);
/* 183 */       this.ent = ent;
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/entity/EntityLatchedRenderer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */