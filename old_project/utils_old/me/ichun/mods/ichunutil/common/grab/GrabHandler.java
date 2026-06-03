/*     */ package me.ichun.mods.ichunutil.common.grab;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.EnumMap;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.grab.handlers.GrabbedEntityBlockHandler;
/*     */ import me.ichun.mods.ichunutil.common.grab.handlers.GrabbedFallingBlockHandler;
/*     */ import me.ichun.mods.ichunutil.common.grab.handlers.GrabbedFireballHandler;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.multiplayer.WorldClient;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.MoverType;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import org.apache.commons.lang3.RandomStringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GrabHandler
/*     */ {
/*     */   public String identifier;
/*     */   public EntityLivingBase grabber;
/*     */   public Entity grabbed;
/*     */   public int grabberId;
/*     */   public int grabbedId;
/*     */   public float grabDistance;
/*     */   public float yawTweak;
/*     */   public float pitchTweak;
/*     */   public boolean forceTerminate;
/*     */   public boolean terminated;
/*     */   public int time;
/*     */   
/*     */   public GrabHandler(EntityLivingBase grabber, Entity grabbed, float distance) {
/*  37 */     this.identifier = RandomStringUtils.randomAscii(20);
/*  38 */     this.grabber = grabber;
/*  39 */     this.grabbed = grabbed;
/*  40 */     this.grabberId = grabber.func_145782_y();
/*  41 */     this.grabbedId = grabbed.func_145782_y();
/*  42 */     this.grabDistance = distance;
/*     */   }
/*     */ 
/*     */   
/*     */   public GrabHandler(String identifier, int grabberId, int grabbedId, float dist) {
/*  47 */     this.identifier = identifier;
/*  48 */     this.grabberId = grabberId;
/*  49 */     this.grabbedId = grabbedId;
/*  50 */     this.grabDistance = dist;
/*     */   }
/*     */ 
/*     */   
/*     */   public void update() {
/*  55 */     this.time++;
/*     */     
/*  57 */     Vec3d pos = EntityHelper.getEntityPositionEyes((Entity)this.grabber, 1.0F);
/*  58 */     this.grabber.field_70759_as += this.yawTweak;
/*  59 */     this.grabber.field_70125_A += this.pitchTweak;
/*  60 */     Vec3d look = this.grabber.func_70040_Z();
/*  61 */     this.grabber.field_70759_as -= this.yawTweak;
/*  62 */     this.grabber.field_70125_A -= this.pitchTweak;
/*  63 */     Vec3d grabPos = new Vec3d(pos.field_72450_a + look.field_72450_a * this.grabDistance, pos.field_72448_b + look.field_72448_b * this.grabDistance, pos.field_72449_c + look.field_72449_c * this.grabDistance);
/*     */     
/*  65 */     float distTolerance = grabToleranceTillTeleport();
/*  66 */     if (distTolerance > 0.0F && this.grabbed.func_70011_f(grabPos.field_72450_a, grabPos.field_72448_b, grabPos.field_72449_c) > distTolerance) {
/*     */       
/*  68 */       this.grabbed.field_70142_S = this.grabbed.field_70169_q = this.grabbed.field_70165_t = this.grabber.field_70165_t;
/*  69 */       this.grabbed.field_70137_T = this.grabbed.field_70167_r = this.grabbed.field_70163_u = this.grabber.field_70163_u;
/*  70 */       this.grabbed.field_70136_U = this.grabbed.field_70166_s = this.grabbed.field_70161_v = this.grabber.field_70161_v;
/*  71 */       this.grabbed.func_70012_b(this.grabbed.field_70165_t, this.grabbed.field_70163_u, this.grabbed.field_70161_v, this.grabbed.field_70177_z, this.grabbed.field_70125_A);
/*     */       
/*  73 */       EntityHelper.setVelocity(this.grabbed, grabPos.field_72450_a - this.grabbed.field_70165_t, grabPos.field_72448_b - ((this.grabbed.func_174813_aQ()).field_72338_b + (this.grabbed.func_174813_aQ()).field_72337_e) / 2.0D, grabPos.field_72449_c - this.grabbed.field_70161_v);
/*  74 */       this.grabbed.func_70091_d(MoverType.SELF, this.grabbed.field_70159_w, this.grabbed.field_70181_x, this.grabbed.field_70179_y);
/*  75 */       this.grabbed.func_70012_b(this.grabbed.field_70165_t, this.grabbed.field_70163_u, this.grabbed.field_70161_v, this.grabbed.field_70177_z, this.grabbed.field_70125_A);
/*     */     } 
/*  77 */     EntityHelper.setVelocity(this.grabbed, grabPos.field_72450_a - this.grabbed.field_70165_t, grabPos.field_72448_b - ((this.grabbed.func_174813_aQ()).field_72338_b + (this.grabbed.func_174813_aQ()).field_72337_e) / 2.0D, grabPos.field_72449_c - this.grabbed.field_70161_v);
/*  78 */     this.grabbed.field_70143_R = -((float)(this.grabbed.field_70181_x * this.grabbed.field_70181_x));
/*  79 */     this.grabbed.field_70122_E = false;
/*  80 */     this.grabbed.field_70160_al = true;
/*  81 */     this.grabbed.field_71088_bW = 5;
/*  82 */     for (GrabbedEntityHandler handler : entityHandlers) {
/*     */       
/*  84 */       if (handler.eligible(this.grabbed))
/*     */       {
/*  86 */         handler.handle(this);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void transfer(GrabHandler transfer) {
/*  93 */     transfer.grabDistance = this.grabDistance;
/*     */   }
/*     */ 
/*     */   
/*     */   public float grabToleranceTillTeleport() {
/*  98 */     return 5.0F;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean shouldTerminate() {
/* 103 */     return (this.forceTerminate || (this.grabber != null && this.grabbed != null && (this.grabbed.field_70128_L || !this.grabber.func_70089_S() || this.grabbed == this.grabber.func_184187_bx() || this.grabbed.field_71093_bK != this.grabber.field_71093_bK || this.grabbed.func_70032_d((Entity)this.grabber) > this.grabDistance + grabToleranceTillTeleport() * 1.25D)));
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canSendAcrossDimensions() {
/* 108 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void terminate() {
/* 113 */     this.terminated = true;
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void getIDs() {
/* 119 */     WorldClient client = (Minecraft.func_71410_x()).field_71441_e;
/* 120 */     if (this.grabber == null)
/*     */     {
/* 122 */       if (this.grabberId == -1) {
/*     */         
/* 124 */         this.grabber = (EntityLivingBase)(Minecraft.func_71410_x()).field_71439_g;
/*     */       }
/*     */       else {
/*     */         
/* 128 */         Entity ent = client.func_73045_a(this.grabberId);
/* 129 */         if (ent instanceof EntityLivingBase)
/*     */         {
/* 131 */           this.grabber = (EntityLivingBase)ent;
/*     */         }
/*     */       } 
/*     */     }
/* 135 */     if (this.grabbed == null)
/*     */     {
/* 137 */       this.grabbed = client.func_73045_a(this.grabbedId);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/* 143 */   public static EnumMap<Side, ArrayList<GrabHandler>> grabbedEntities = new EnumMap<Side, ArrayList<GrabHandler>>(Side.class)
/*     */     {
/*     */     
/*     */     };
/*     */ 
/*     */   
/* 149 */   public static ArrayList<Integer> dimensionalEntities = new ArrayList<>();
/*     */ 
/*     */   
/*     */   public static void tick(Side side) {
/* 153 */     ArrayList<GrabHandler> ents = grabbedEntities.get(side);
/* 154 */     for (int i = ents.size() - 1; i >= 0; i--) {
/*     */       
/* 156 */       GrabHandler handler = ents.get(i);
/* 157 */       if (handler.grabber != null && handler.grabbed != null) {
/*     */         
/* 159 */         if (handler.shouldTerminate())
/*     */         {
/* 161 */           handler.terminate();
/* 162 */           ents.remove(i);
/*     */         }
/*     */         else
/*     */         {
/* 166 */           handler.update();
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 171 */         handler.getIDs();
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void grab(GrabHandler base, Side side) {
/* 178 */     ArrayList<GrabHandler> ents = grabbedEntities.get(side);
/* 179 */     ents.add(base);
/*     */   }
/*     */ 
/*     */   
/*     */   public static GrabHandler release(EntityLivingBase grabber, Side side, Class<? extends GrabHandler> clz) {
/* 184 */     ArrayList<GrabHandler> ents = grabbedEntities.get(side);
/* 185 */     for (int i = ents.size() - 1; i >= 0; i--) {
/*     */       
/* 187 */       GrabHandler handler = ents.get(i);
/* 188 */       if (handler.grabber == grabber && (clz == null || clz.isInstance(handler))) {
/*     */         
/* 190 */         handler.terminate();
/* 191 */         ents.remove(i);
/* 192 */         return handler;
/*     */       } 
/*     */     } 
/* 195 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public static ArrayList<GrabHandler> getHandlers(EntityLivingBase grabber, Side side) {
/* 200 */     ArrayList<GrabHandler> handlers = new ArrayList<>();
/*     */     
/* 202 */     ArrayList<GrabHandler> ents = grabbedEntities.get(side);
/* 203 */     for (int i = ents.size() - 1; i >= 0; i--) {
/*     */       
/* 205 */       GrabHandler handler = ents.get(i);
/* 206 */       if (handler.grabber == grabber)
/*     */       {
/* 208 */         handlers.add(handler);
/*     */       }
/*     */     } 
/* 211 */     return handlers;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean hasHandlerType(EntityLivingBase grabber, Side side, Class<? extends GrabHandler> clz) {
/* 216 */     return (getFirstHandler(grabber, side, clz) != null);
/*     */   }
/*     */ 
/*     */   
/*     */   public static GrabHandler getFirstHandler(EntityLivingBase grabber, Side side, Class<? extends GrabHandler> clz) {
/* 221 */     for (GrabHandler handler : getHandlers(grabber, side)) {
/*     */       
/* 223 */       if (clz == null || clz.isInstance(handler))
/*     */       {
/* 225 */         return handler;
/*     */       }
/*     */     } 
/* 228 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isGrabbed(Entity grabbed, Side side) {
/* 233 */     ArrayList<GrabHandler> ents = grabbedEntities.get(side);
/* 234 */     for (int i = ents.size() - 1; i >= 0; i--) {
/*     */       
/* 236 */       GrabHandler handler = ents.get(i);
/* 237 */       if (handler.grabbed == grabbed)
/*     */       {
/* 239 */         return true;
/*     */       }
/*     */     } 
/* 242 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/* 247 */   private static ArrayList<GrabbedEntityHandler> entityHandlers = new ArrayList<GrabbedEntityHandler>()
/*     */     {
/*     */     
/*     */     };
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static void registerEntityHandler(GrabbedEntityHandler handler) {
/* 263 */     entityHandlers.add(handler);
/*     */   }
/*     */   
/*     */   public static interface GrabbedEntityHandler {
/*     */     boolean eligible(Entity param1Entity);
/*     */     
/*     */     void handle(GrabHandler param1GrabHandler);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/grab/GrabHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */