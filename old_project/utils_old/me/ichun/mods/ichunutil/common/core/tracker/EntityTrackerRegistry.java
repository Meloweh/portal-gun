/*     */ package me.ichun.mods.ichunutil.common.core.tracker;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ 
/*     */ 
/*     */ public class EntityTrackerRegistry
/*     */ {
/*  10 */   public ArrayList<Entry> trackerEntries = new ArrayList<>();
/*     */ 
/*     */   
/*     */   public void tick() {
/*  14 */     for (int i = this.trackerEntries.size() - 1; i >= 0; i--) {
/*     */       
/*  16 */       Entry entry = this.trackerEntries.get(i);
/*  17 */       if (!entry.update())
/*     */       {
/*  19 */         this.trackerEntries.remove(i);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public Entry getOrCreateEntry(EntityLivingBase living, int maxTrack) {
/*  26 */     Entry entry = null;
/*  27 */     for (Entry ent1 : this.trackerEntries) {
/*     */       
/*  29 */       if (ent1.entityToTrack == living) {
/*     */         
/*  31 */         entry = ent1;
/*     */         break;
/*     */       } 
/*     */     } 
/*  35 */     if (entry == null) {
/*     */       
/*  37 */       entry = new Entry(living);
/*  38 */       this.trackerEntries.add(entry);
/*     */     } 
/*  40 */     entry.setMaxTrack(maxTrack);
/*     */     
/*  42 */     return entry;
/*     */   }
/*     */ 
/*     */   
/*     */   public class Entry
/*     */   {
/*     */     public final EntityLivingBase entityToTrack;
/*     */     public int age;
/*     */     public int maxTrack;
/*     */     public ArrayList<Class<? extends EntityTrackerRegistry.IAdditionalTrackerInfo>> additionalInfo;
/*     */     public ArrayList<EntityTrackerRegistry.EntityInfo> trackedInfo;
/*     */     
/*     */     public Entry(EntityLivingBase entityToTrack) {
/*  55 */       this.entityToTrack = entityToTrack;
/*  56 */       this.maxTrack = 20;
/*  57 */       this.additionalInfo = new ArrayList<>();
/*  58 */       this.trackedInfo = new ArrayList<>();
/*     */     }
/*     */ 
/*     */     
/*     */     public Entry setMaxTrack(int max) {
/*  63 */       if (max > this.maxTrack)
/*     */       {
/*  65 */         this.maxTrack = max;
/*     */       }
/*  67 */       return this;
/*     */     }
/*     */ 
/*     */     
/*     */     public Entry addAdditionalTrackerInfo(Class<? extends EntityTrackerRegistry.IAdditionalTrackerInfo> tracker) {
/*  72 */       for (Class<? extends EntityTrackerRegistry.IAdditionalTrackerInfo> trackers : this.additionalInfo) {
/*     */         
/*  74 */         if (tracker.equals(trackers))
/*     */         {
/*  76 */           return this;
/*     */         }
/*     */       } 
/*  79 */       this.additionalInfo.add(tracker);
/*  80 */       for (EntityTrackerRegistry.EntityInfo info : this.trackedInfo) {
/*     */ 
/*     */         
/*     */         try {
/*  84 */           info.addTracker(tracker.getConstructor(new Class[0]).newInstance(new Object[0]));
/*     */         }
/*  86 */         catch (Exception e) {
/*     */           
/*  88 */           iChunUtil.LOGGER.warn("Error creating tracker: " + tracker.getName());
/*  89 */           e.printStackTrace();
/*     */         } 
/*     */       } 
/*  92 */       return this;
/*     */     }
/*     */ 
/*     */     
/*     */     public boolean update() {
/*  97 */       this.age++;
/*  98 */       if (this.entityToTrack.field_70128_L)
/*     */       {
/* 100 */         return false;
/*     */       }
/*     */       
/* 103 */       EntityTrackerRegistry.EntityInfo info = new EntityTrackerRegistry.EntityInfo(this.entityToTrack);
/* 104 */       for (Class<? extends EntityTrackerRegistry.IAdditionalTrackerInfo> tracker : this.additionalInfo) {
/*     */ 
/*     */         
/*     */         try {
/* 108 */           info.addTracker(tracker.getConstructor(new Class[0]).newInstance(new Object[0]));
/*     */         }
/* 110 */         catch (Exception e) {
/*     */           
/* 112 */           iChunUtil.LOGGER.warn("Error creating trackers: " + tracker.getName());
/* 113 */           e.printStackTrace();
/*     */         } 
/*     */       } 
/*     */       
/* 117 */       info.update();
/*     */       
/* 119 */       this.trackedInfo.add(0, info);
/*     */       
/* 121 */       while (this.trackedInfo.size() > this.maxTrack)
/*     */       {
/* 123 */         this.trackedInfo.remove(this.trackedInfo.size() - 1);
/*     */       }
/*     */       
/* 126 */       return true;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public class EntityInfo
/*     */   {
/*     */     public EntityLivingBase tracked;
/*     */     
/*     */     public double posX;
/*     */     
/*     */     public double posY;
/*     */     
/*     */     public double posZ;
/*     */     
/*     */     public float renderYawOffset;
/*     */     
/*     */     public float rotationYawHead;
/*     */     
/*     */     public float rotationPitch;
/*     */     public float limbSwing;
/*     */     public float limbSwingAmount;
/*     */     public boolean sneaking;
/*     */     public boolean sleeping;
/*     */     public boolean sprinting;
/*     */     public boolean invisible;
/*     */     public boolean elytraFlying;
/*     */     public float height;
/*     */     public long lastTick;
/* 155 */     public ArrayList<EntityTrackerRegistry.IAdditionalTrackerInfo> additionalInfo = new ArrayList<>();
/*     */ 
/*     */     
/*     */     public EntityInfo(EntityLivingBase ent) {
/* 159 */       this.tracked = ent;
/*     */     }
/*     */ 
/*     */     
/*     */     public EntityInfo addTracker(EntityTrackerRegistry.IAdditionalTrackerInfo trackerInfo) {
/* 164 */       this.additionalInfo.add(trackerInfo);
/* 165 */       return this;
/*     */     }
/*     */ 
/*     */     
/*     */     public <T extends EntityTrackerRegistry.IAdditionalTrackerInfo> T getTracker(Class<T> clz) {
/* 170 */       for (EntityTrackerRegistry.IAdditionalTrackerInfo tracker : this.additionalInfo) {
/*     */         
/* 172 */         if (tracker.getClass().equals(clz))
/*     */         {
/* 174 */           return (T)tracker;
/*     */         }
/*     */       } 
/* 177 */       return null;
/*     */     }
/*     */ 
/*     */     
/*     */     public void update() {
/* 182 */       this.posX = this.tracked.field_70165_t;
/* 183 */       this.posY = this.tracked.field_70163_u;
/* 184 */       this.posZ = this.tracked.field_70161_v;
/*     */       
/* 186 */       this.renderYawOffset = this.tracked.field_70761_aq;
/* 187 */       this.rotationYawHead = this.tracked.field_70759_as;
/* 188 */       this.rotationPitch = (this.tracked.func_184599_cB() > 4) ? (float)Math.toDegrees(-0.7853981852531433D) : this.tracked.field_70125_A;
/*     */       
/* 190 */       this.limbSwing = this.tracked.field_184619_aG;
/* 191 */       this.limbSwingAmount = this.tracked.field_70721_aZ;
/*     */       
/* 193 */       this.sneaking = this.tracked.func_70093_af();
/* 194 */       this.sleeping = this.tracked.func_70608_bn();
/* 195 */       this.sprinting = this.tracked.func_70051_ag();
/* 196 */       this.invisible = this.tracked.func_82150_aj();
/* 197 */       this.elytraFlying = (this.tracked.func_184599_cB() > 4);
/*     */       
/* 199 */       this.height = this.tracked.field_70131_O;
/*     */       
/* 201 */       this.lastTick = this.tracked.field_70173_aa;
/*     */       
/* 203 */       for (EntityTrackerRegistry.IAdditionalTrackerInfo trackers : this.additionalInfo)
/*     */       {
/* 205 */         trackers.track(this);
/*     */       }
/*     */     }
/*     */ 
/*     */     
/*     */     public boolean hasSameCoords(EntityInfo info) {
/* 211 */       return (info.posX == this.posX && info.posY == this.posY && info.posZ == this.posZ);
/*     */     }
/*     */   }
/*     */   
/*     */   public static interface IAdditionalTrackerInfo {
/*     */     void track(EntityTrackerRegistry.EntityInfo param1EntityInfo);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/tracker/EntityTrackerRegistry.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */