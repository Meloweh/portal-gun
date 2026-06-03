/*     */ package me.ichun.mods.ichunutil.client.core;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.client.entity.EntityLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.client.model.ModelAngelPeriphs;
/*     */ import me.ichun.mods.ichunutil.client.module.patron.PatronEffectRenderer;
/*     */ import me.ichun.mods.ichunutil.client.render.entity.RenderLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.common.core.tracker.EntityTrackerRegistry;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EventCalendar;
/*     */ import me.ichun.mods.ichunutil.common.core.util.ResourceHelper;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.model.ModelBiped;
/*     */ import net.minecraft.client.model.ModelZombie;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.monster.EntityZombie;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraftforge.event.entity.EntityJoinWorldEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.TickEvent;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class EntityTrackerHandler
/*     */ {
/*     */   public static boolean angelZombies;
/*     */   public static ModelZombie modelZombie;
/*     */   public static ModelAngelPeriphs modelAngelPeriphs;
/*  34 */   public static ResourceLocation texModelAngel = new ResourceLocation("ichunutil", "textures/model/modelangel.png");
/*     */   
/*  36 */   protected static EntityTrackerRegistry entityTrackerRegistry = new EntityTrackerRegistry();
/*     */   
/*  38 */   protected static ArrayList<EntityLatchedRenderer> latchedRendererEntities = new ArrayList<>();
/*     */ 
/*     */   
/*     */   public static void init() {
/*  42 */     angelZombies = (Minecraft.func_71410_x().func_110432_I().func_111285_a().equalsIgnoreCase("Kleetho") || EventCalendar.isHalloween() || EventCalendar.isChristmas() || EventCalendar.isValentinesDay());
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onRenderTickStart(TickEvent.RenderTickEvent event) {
/*  47 */     for (int i = latchedRendererEntities.size() - 1; i >= 0; i--) {
/*     */       
/*  49 */       EntityLatchedRenderer latchedRenderer = latchedRendererEntities.get(i);
/*  50 */       if (latchedRenderer.latchedEnt != null && ((!latchedRenderer.latchedEnt.field_70128_L && latchedRenderer.latchedEnt.field_70175_ag) || (!latchedRenderer.latchedEnt.func_70089_S() && latchedRenderer.maxDeathPersistTime > 0 && latchedRenderer.currentDeathPersistTime < latchedRenderer.maxDeathPersistTime))) {
/*     */         
/*  52 */         if (latchedRenderer.field_70128_L || (iChunUtil.eventHandlerClient.ticks - latchedRenderer.lastUpdate > 10L && !Minecraft.func_71410_x().func_147113_T()))
/*     */         {
/*  54 */           latchedRenderer.func_70106_y();
/*  55 */           latchedRendererEntities.remove(i);
/*     */           
/*  57 */           EntityLatchedRenderer newLatchedRenderer = new EntityLatchedRenderer(latchedRenderer.latchedEnt.field_70170_p, latchedRenderer.latchedEnt);
/*  58 */           latchedRenderer.latchedEnt.field_70170_p.func_72838_d((Entity)newLatchedRenderer);
/*  59 */           latchedRendererEntities.add(newLatchedRenderer);
/*  60 */           newLatchedRenderer.maxDeathPersistTime = latchedRenderer.maxDeathPersistTime;
/*  61 */           newLatchedRenderer.currentDeathPersistTime = latchedRenderer.currentDeathPersistTime;
/*     */           
/*  63 */           latchedRenderer.latchedEnt = null;
/*     */         }
/*     */         else
/*     */         {
/*  67 */           latchedRenderer.updatePos();
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/*  72 */         latchedRenderer.func_70106_y();
/*  73 */         latchedRendererEntities.remove(i);
/*     */         
/*  75 */         latchedRenderer.latchedEnt = null;
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void tick() {
/*  82 */     entityTrackerRegistry.tick();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onClientDisconnect() {
/*  87 */     entityTrackerRegistry.trackerEntries.clear();
/*  88 */     latchedRendererEntities.clear();
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onEntitySpawn(EntityJoinWorldEvent event) {
/*  93 */     if (iChunUtil.config.enableLatchedRendererSpawn == 1 && (event.getEntity()).field_70170_p.field_72995_K && (event.getEntity() instanceof EntityPlayer || (event.getEntity() instanceof EntityZombie && angelZombies))) {
/*     */       
/*  95 */       EntityLatchedRenderer latchedRenderer = new EntityLatchedRenderer((event.getEntity()).field_70170_p, event.getEntity());
/*  96 */       (event.getEntity()).field_70170_p.func_72838_d((Entity)latchedRenderer);
/*  97 */       latchedRendererEntities.add(latchedRenderer);
/*  98 */       if (event.getEntity() instanceof EntityZombie) {
/*     */         
/* 100 */         latchedRenderer.setDeathPersistTime(110);
/* 101 */         latchedRenderer.setRenderSize(4.0F, 10.0F);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onLatchedRendererUpdate(EntityLatchedRenderer.EntityLatchedRendererUpdateEvent event) {
/* 108 */     PatronEffectRenderer.onLatchedRendererUpdate(event);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void onLatchedRendererRender(RenderLatchedRenderer.RenderLatchedRendererEvent event) {
/* 113 */     PatronEffectRenderer.onLatchedRendererRender(event);
/* 114 */     if (event.ent.latchedEnt instanceof EntityZombie) {
/*     */       
/* 116 */       if (modelZombie == null) {
/*     */         
/* 118 */         modelZombie = new ModelZombie();
/* 119 */         modelZombie.field_78091_s = false;
/*     */       } 
/* 121 */       EntityZombie zombie = (EntityZombie)event.ent.latchedEnt;
/* 122 */       GlStateManager.func_179094_E();
/*     */       
/* 124 */       GlStateManager.func_179137_b(event.x, event.y, event.z);
/*     */       
/* 126 */       renderAngelicModel((EntityLivingBase)zombie, event.ent, (ModelBiped)modelZombie, ResourceHelper.texZombie, -1.0F, event.partialTick);
/*     */       
/* 128 */       GlStateManager.func_179121_F();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static EntityTrackerRegistry getEntityTrackerRegistry() {
/* 134 */     return entityTrackerRegistry;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void renderAngelicModel(EntityLivingBase living, EntityLatchedRenderer latched, ModelBiped modelBiped, ResourceLocation modelTex, float progressOverride, float partialTick) {
/* 139 */     if (living.func_70631_g_()) {
/*     */       return;
/*     */     }
/*     */     
/* 143 */     if (modelAngelPeriphs == null)
/*     */     {
/* 145 */       modelAngelPeriphs = new ModelAngelPeriphs();
/*     */     }
/*     */ 
/*     */     
/* 149 */     Minecraft mc = Minecraft.func_71410_x();
/*     */     
/* 151 */     boolean alive = living.func_70089_S();
/*     */     
/* 153 */     float renderYaw = alive ? EntityHelper.interpolateRotation(living.field_70760_ar, living.field_70761_aq, partialTick) : living.field_70761_aq;
/*     */     
/* 155 */     GlStateManager.func_179114_b(renderYaw, 0.0F, -1.0F, 0.0F);
/*     */ 
/*     */     
/* 158 */     boolean elytraFlying = living.func_184613_cA();
/* 159 */     if (elytraFlying) {
/*     */       
/* 161 */       float f = living.func_184599_cB() + partialTick;
/* 162 */       float f1 = MathHelper.func_76131_a(f * f / 100.0F, 0.0F, 1.0F);
/* 163 */       GlStateManager.func_179114_b(f1 * (-90.0F - living.field_70125_A), -1.0F, 0.0F, 0.0F);
/* 164 */       Vec3d vec3d = living.func_70676_i(partialTick);
/* 165 */       double d0 = living.field_70159_w * living.field_70159_w + living.field_70179_y * living.field_70179_y;
/* 166 */       double d1 = vec3d.field_72450_a * vec3d.field_72450_a + vec3d.field_72449_c * vec3d.field_72449_c;
/*     */       
/* 168 */       if (d0 > 0.0D && d1 > 0.0D) {
/*     */         
/* 170 */         double d2 = (living.field_70159_w * vec3d.field_72450_a + living.field_70179_y * vec3d.field_72449_c) / Math.sqrt(d0) * Math.sqrt(d1);
/* 171 */         double d3 = living.field_70159_w * vec3d.field_72449_c - living.field_70179_y * vec3d.field_72450_a;
/* 172 */         GlStateManager.func_179114_b((float)(Math.signum(d3) * Math.acos(d2)) * 180.0F / 3.1415927F, 0.0F, 1.0F, 0.0F);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 177 */     GlStateManager.func_179152_a(1.0F, -1.0F, -1.0F);
/*     */     
/* 179 */     GlStateManager.func_179109_b(0.0F, -1.5F, 0.0F);
/*     */     
/* 181 */     if (living.func_70093_af())
/*     */     {
/* 183 */       GlStateManager.func_179109_b(0.0F, 0.2F, 0.0F);
/*     */     }
/*     */     
/* 186 */     GlStateManager.func_179092_a(516, 0.003921569F);
/*     */     
/* 188 */     GlStateManager.func_179132_a(true);
/* 189 */     GlStateManager.func_179129_p();
/*     */     
/* 191 */     float progress = MathHelper.func_76131_a(((latched.currentDeathPersistTime - 40) + partialTick) / 60.0F, 0.0F, 1.0F);
/* 192 */     float progressSin = alive ? 0.0F : (float)Math.sin(Math.toRadians((90.0F * progress)));
/*     */     
/* 194 */     float pitch = (float)Math.toRadians(alive ? EntityHelper.interpolateRotation(living.field_70127_C, living.field_70125_A, partialTick) : (-45.0F * progress));
/* 195 */     float yaw = alive ? (float)Math.toRadians((EntityHelper.interpolateRotation(living.field_70758_at, living.field_70759_as, partialTick) - renderYaw)) : 0.0F;
/*     */     
/* 197 */     GlStateManager.func_179147_l();
/*     */     
/* 199 */     if (!alive) {
/*     */       
/* 201 */       GlStateManager.func_179109_b(0.0F, -0.5F - 1.5F * progress, 0.0F);
/*     */       
/* 203 */       GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 0.5F * (float)Math.sin(Math.toRadians((MathHelper.func_76131_a(progress * 1.2F, 0.0F, 1.0F) * 180.0F))));
/*     */       
/* 205 */       mc.func_110434_K().func_110577_a(modelTex);
/* 206 */       modelBiped.field_78091_s = false;
/* 207 */       modelBiped.field_78116_c.field_78795_f = pitch;
/* 208 */       modelBiped.field_78116_c.field_78796_g = yaw;
/* 209 */       modelBiped.field_178723_h.field_78795_f = 0.0F;
/* 210 */       modelBiped.field_178724_i.field_78795_f = 0.0F;
/* 211 */       modelBiped.field_78116_c.func_78785_a(0.0625F);
/* 212 */       modelBiped.field_78115_e.func_78785_a(0.0625F);
/* 213 */       modelBiped.field_178723_h.func_78785_a(0.0625F);
/* 214 */       modelBiped.field_178724_i.func_78785_a(0.0625F);
/* 215 */       modelBiped.field_178721_j.func_78785_a(0.0625F);
/* 216 */       modelBiped.field_178722_k.func_78785_a(0.0625F);
/*     */     }
/*     */     else {
/*     */       
/* 220 */       progressSin += (living.field_184618_aE + (living.field_70721_aZ - living.field_184618_aE) * partialTick) * 0.5F;
/* 221 */       if (living.func_70093_af())
/*     */       {
/* 223 */         progressSin += 0.3F;
/*     */       }
/* 225 */       if (living instanceof EntityPlayer && ((EntityPlayer)living).field_71075_bZ.field_75100_b)
/*     */       {
/* 227 */         progressSin *= 2.0F;
/*     */       }
/* 229 */       if (elytraFlying) {
/*     */         
/* 231 */         pitch = -45.0F;
/* 232 */         progressSin = progressOverride;
/*     */       } 
/*     */     } 
/*     */     
/* 236 */     mc.func_110434_K().func_110577_a(texModelAngel);
/* 237 */     modelAngelPeriphs.haloOuter.field_78795_f = pitch;
/* 238 */     modelAngelPeriphs.haloOuter.field_78796_g = yaw;
/* 239 */     modelAngelPeriphs.setRotations(progressSin);
/*     */     
/* 241 */     GlStateManager.func_187401_a(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
/* 242 */     modelAngelPeriphs.renderHalo(0.0625F);
/*     */     
/* 244 */     GlStateManager.func_187401_a(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
/* 245 */     modelAngelPeriphs.renderWing(0.0625F);
/* 246 */     GlStateManager.func_179152_a(-1.0F, 1.0F, 1.0F);
/* 247 */     modelAngelPeriphs.renderWing(0.0625F);
/*     */     
/* 249 */     GlStateManager.func_179089_o();
/* 250 */     GlStateManager.func_179132_a(false);
/*     */     
/* 252 */     GlStateManager.func_179092_a(516, 0.1F);
/*     */     
/* 254 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/core/EntityTrackerHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */