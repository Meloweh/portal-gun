/*     */ package me.ichun.mods.ichunutil.client.core.event;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.ichunutil.client.core.EntityTrackerHandler;
/*     */ import me.ichun.mods.ichunutil.client.entity.EntityLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*     */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*     */ import me.ichun.mods.ichunutil.client.module.eula.GuiEulaNotifier;
/*     */ import me.ichun.mods.ichunutil.client.module.patron.LayerPatronEffect;
/*     */ import me.ichun.mods.ichunutil.client.module.patron.PatronEffectRenderer;
/*     */ import me.ichun.mods.ichunutil.client.module.update.GuiUpdateNotifier;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.client.render.entity.RenderLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
/*     */ import me.ichun.mods.ichunutil.client.render.world.RenderGlobalProxy;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.core.tracker.EntityTrackerRegistry;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.util.ObfHelper;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketPatronInfo;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.audio.ISound;
/*     */ import net.minecraft.client.audio.PositionedSoundRecord;
/*     */ import net.minecraft.client.gui.GuiIngameMenu;
/*     */ import net.minecraft.client.gui.GuiMainMenu;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.client.gui.ScaledResolution;
/*     */ import net.minecraft.client.multiplayer.WorldClient;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.block.model.ModelResourceLocation;
/*     */ import net.minecraft.client.renderer.entity.RenderPlayer;
/*     */ import net.minecraft.client.renderer.entity.layers.LayerRenderer;
/*     */ import net.minecraft.client.settings.KeyBinding;
/*     */ import net.minecraft.client.shader.Framebuffer;
/*     */ import net.minecraft.init.SoundEvents;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import net.minecraftforge.client.event.GuiScreenEvent;
/*     */ import net.minecraftforge.client.event.ModelRegistryEvent;
/*     */ import net.minecraftforge.client.event.RenderPlayerEvent;
/*     */ import net.minecraftforge.client.event.RenderSpecificHandEvent;
/*     */ import net.minecraftforge.client.model.ModelLoader;
/*     */ import net.minecraftforge.common.MinecraftForge;
/*     */ import net.minecraftforge.event.entity.EntityJoinWorldEvent;
/*     */ import net.minecraftforge.event.world.WorldEvent;
/*     */ import net.minecraftforge.fml.client.FMLClientHandler;
/*     */ import net.minecraftforge.fml.common.eventhandler.EventPriority;
/*     */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.TickEvent;
/*     */ import net.minecraftforge.fml.common.network.FMLNetworkEvent;
/*     */ import net.minecraftforge.fml.common.registry.ForgeRegistries;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.registries.ForgeRegistry;
/*     */ import org.lwjgl.input.Mouse;
/*     */ 
/*     */ public class EventHandlerClient {
/*     */   public boolean hasShownFirstGui;
/*     */   public boolean connectingToServer;
/*     */   public int ticks;
/*     */   public float renderTick;
/*     */   public boolean hasScreen;
/*     */   public int screenWidth;
/*     */   public int screenHeight;
/*     */   public boolean mouseLeftDown;
/*  72 */   public ArrayList<KeyBind> keyBindList = new ArrayList<>();
/*  73 */   public HashMap<KeyBinding, KeyBind> mcKeyBindList = new HashMap<>();
/*     */ 
/*     */ 
/*     */   
/*     */   protected WorldClient renderGlobalWorldInstance;
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean patronUpdateServerAsPatron;
/*     */ 
/*     */ 
/*     */   
/*     */   public EventHandlerClient() {
/*  86 */     Minecraft mc = Minecraft.func_71410_x();
/*  87 */     this.screenWidth = mc.field_71443_c;
/*  88 */     this.screenHeight = mc.field_71440_d;
/*     */     
/*  90 */     EntityTrackerHandler.init();
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRendererSafeCompatibility(RendererSafeCompatibilityEvent event) {
/*  96 */     for (Map.Entry<String, RenderPlayer> e : (Iterable<Map.Entry<String, RenderPlayer>>)(Minecraft.func_71410_x().func_175598_ae()).field_178636_l.entrySet())
/*     */     {
/*  98 */       ((RenderPlayer)e.getValue()).func_177094_a((LayerRenderer)new LayerPatronEffect(e.getValue()));
/*     */     }
/* 100 */     GuiEulaNotifier.createIfRequired();
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onModelRegistry(ModelRegistryEvent event) {
/* 106 */     ModelLoader.setCustomModelResourceLocation(Item.func_150898_a(iChunUtil.blockCompactPorkchop), 0, new ModelResourceLocation("ichunutil:compact_porkchop", "inventory"));
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent(priority = EventPriority.LOWEST)
/*     */   public void onPlayerRenderPre(RenderPlayerEvent.Pre event) {
/* 112 */     PatronEffectRenderer.onPlayerRenderPre(event);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent(priority = EventPriority.HIGHEST)
/*     */   public void onPlayerRenderPost(RenderPlayerEvent.Post event) {
/* 118 */     PatronEffectRenderer.onPlayerRenderPost(event);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRenderSpecificHand(RenderSpecificHandEvent event) {
/* 124 */     ItemRenderingHelper.onRenderSpecificHand(event);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRenderTick(TickEvent.RenderTickEvent event) {
/* 130 */     Minecraft mc = Minecraft.func_71410_x();
/* 131 */     this.renderTick = event.renderTickTime;
/* 132 */     if (event.phase == TickEvent.Phase.START) {
/*     */       
/* 134 */       if (this.screenWidth != mc.field_71443_c || this.screenHeight != mc.field_71440_d) {
/*     */         
/* 136 */         this.screenWidth = mc.field_71443_c;
/* 137 */         this.screenHeight = mc.field_71440_d;
/*     */         
/* 139 */         for (Framebuffer buffer : RendererHelper.frameBuffers)
/*     */         {
/* 141 */           buffer.func_147613_a(this.screenWidth, this.screenHeight);
/*     */         }
/*     */       } 
/*     */       
/* 145 */       if (this.renderGlobalWorldInstance != mc.field_71438_f.field_72769_h) {
/*     */         
/* 147 */         this.renderGlobalWorldInstance = mc.field_71438_f.field_72769_h;
/*     */         
/* 149 */         for (RenderGlobalProxy proxy : RendererHelper.renderGlobalProxies) {
/*     */           
/* 151 */           if (!proxy.released)
/*     */           {
/* 153 */             proxy.func_72732_a(this.renderGlobalWorldInstance);
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/* 158 */       ItemRenderingHelper.handlePreRender(mc);
/*     */       
/* 160 */       EntityTrackerHandler.onRenderTickStart(event);
/*     */     }
/*     */     else {
/*     */       
/* 164 */       ScaledResolution reso = new ScaledResolution(mc);
/* 165 */       GuiUpdateNotifier.update();
/* 166 */       GuiEulaNotifier.update();
/*     */       
/* 168 */       if (mc.field_71462_r instanceof net.minecraft.client.gui.GuiControls && !this.keyBindList.isEmpty()) {
/*     */         
/* 170 */         String s = I18n.func_74838_a("ichunutil.config.controls.moreKeys");
/* 171 */         int width = Math.round(mc.field_71466_p.func_78256_a(s) / 2.0F);
/* 172 */         GlStateManager.func_179094_E();
/* 173 */         GlStateManager.func_179137_b((reso.func_78326_a() - width - 2), reso.func_78328_b() - mc.field_71466_p.field_78288_b / 2.0D - 2.0D, 0.0D);
/* 174 */         GlStateManager.func_179152_a(0.5F, 0.5F, 0.5F);
/* 175 */         mc.field_71466_p.func_175065_a(s, 0.0F, 0.0F, 16777215, true);
/* 176 */         GlStateManager.func_179121_F();
/*     */         
/* 178 */         int i = Mouse.getX() * reso.func_78326_a() / mc.field_71443_c;
/* 179 */         int j = reso.func_78328_b() - Mouse.getY() * reso.func_78328_b() / mc.field_71440_d - 1;
/*     */         
/* 181 */         if (!this.mouseLeftDown && Mouse.isButtonDown(0) && i >= reso.func_78326_a() - width - 2 && i <= reso.func_78326_a() && j >= reso.func_78328_b() - mc.field_71466_p.field_78288_b - 2 && j <= reso.func_78328_b()) {
/*     */           
/* 183 */           mc.func_147118_V().func_147682_a((ISound)PositionedSoundRecord.func_184371_a(SoundEvents.field_187909_gi, 1.0F));
/* 184 */           FMLClientHandler.instance().showGuiScreen(new GuiConfigs(mc.field_71462_r));
/*     */         } 
/*     */         
/* 187 */         this.mouseLeftDown = Mouse.isButtonDown(0);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClientTick(TickEvent.ClientTickEvent event) {
/* 195 */     Minecraft mc = Minecraft.func_71410_x();
/* 196 */     if (event.phase.equals(TickEvent.Phase.END)) {
/*     */       
/* 198 */       if (mc.field_71441_e != null) {
/*     */         
/* 200 */         if (this.connectingToServer) {
/*     */           
/* 202 */           this.connectingToServer = false;
/* 203 */           if (((ForgeRegistry)ForgeRegistries.RECIPES).getID(new ResourceLocation("ichunutil", "compact_porkchop")) == -1)
/*     */           {
/* 205 */             iChunUtil.config.enableCompactPorkchop = 0;
/*     */           }
/* 207 */           MinecraftForge.EVENT_BUS.post(new ServerPacketableEvent());
/*     */         } 
/* 209 */         if (this.patronUpdateServerAsPatron) {
/*     */           
/* 211 */           this.patronUpdateServerAsPatron = false;
/* 212 */           iChunUtil.channel.sendToServer((AbstractPacket)new PacketPatronInfo(iChunUtil.proxy.getPlayerId(), iChunUtil.config.patronRewardType, (iChunUtil.config.showPatronReward == 1)));
/*     */         } 
/* 214 */         for (KeyBind bind : this.keyBindList)
/*     */         {
/* 216 */           bind.tick();
/*     */         }
/* 218 */         for (Map.Entry<KeyBinding, KeyBind> e : this.mcKeyBindList.entrySet()) {
/*     */           
/* 220 */           if (((KeyBind)e.getValue()).keyIndex != ((KeyBinding)e.getKey()).func_151463_i())
/*     */           {
/* 222 */             e.setValue(new KeyBind(((KeyBinding)e.getKey()).func_151463_i()));
/*     */           }
/* 224 */           ((KeyBind)e.getValue()).tick();
/*     */         } 
/* 226 */         this.hasScreen = (mc.field_71462_r != null);
/*     */         
/* 228 */         if (!mc.func_147113_T()) {
/*     */           
/* 230 */           EntityTrackerHandler.tick();
/*     */           
/* 232 */           GrabHandler.tick(Side.CLIENT);
/*     */           
/* 234 */           if (!ObfHelper.obfuscated() && Minecraft.func_71410_x().func_110432_I().func_148256_e().getName().equals("iChun") && mc.field_71439_g.func_184613_cA() && mc.field_71474_y.field_74314_A.func_151470_d())
/*     */           {
/* 236 */             mc.field_71439_g.field_70181_x += 0.05000000074505806D;
/*     */           }
/*     */         } 
/*     */       } 
/* 240 */       this.ticks++;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onPlayerTick(TickEvent.PlayerTickEvent event) {
/* 247 */     if (event.side.isClient() && event.phase == TickEvent.Phase.END) {
/*     */       
/* 249 */       Minecraft mc = Minecraft.func_71410_x();
/*     */       
/* 251 */       ItemRenderingHelper.handlePlayerTick(mc, event.player);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClientConnection(FMLNetworkEvent.ClientConnectedToServerEvent event) {
/* 258 */     this.connectingToServer = true;
/*     */     
/* 260 */     if (iChunUtil.userIsPatron)
/*     */     {
/* 262 */       this.patronUpdateServerAsPatron = true;
/*     */     }
/*     */     
/* 265 */     for (ConfigBase conf : ConfigHandler.configs)
/*     */     {
/* 267 */       conf.storeSession();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
/* 274 */     Minecraft minecraft = Minecraft.func_71410_x();
/* 275 */     if (minecraft.func_152345_ab()) {
/*     */       
/* 277 */       onClientDisconnect();
/*     */     }
/*     */     else {
/*     */       
/* 281 */       minecraft.func_152344_a(this::onClientDisconnect);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void onClientDisconnect() {
/* 287 */     EntityTrackerHandler.onClientDisconnect();
/* 288 */     PatronEffectRenderer.onClientDisconnect();
/*     */     
/* 290 */     ((ArrayList)GrabHandler.grabbedEntities.get(Side.CLIENT)).clear();
/*     */     
/* 292 */     for (ConfigBase conf : ConfigHandler.configs)
/*     */     {
/* 294 */       conf.resetSession();
/*     */     }
/*     */     
/* 297 */     EntityHelper.profileCache = null;
/* 298 */     EntityHelper.sessionService = null;
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent(priority = EventPriority.HIGHEST)
/*     */   public void onInitGuiPost(GuiScreenEvent.InitGuiEvent.Post event) {
/* 304 */     if (iChunUtil.hasPostInit() && !this.hasShownFirstGui) {
/*     */       
/* 306 */       this.hasShownFirstGui = true;
/* 307 */       MinecraftForge.EVENT_BUS.post(new RendererSafeCompatibilityEvent());
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onWorldLoad(WorldEvent.Load event) {
/* 314 */     if ((event.getWorld()).field_72995_K)
/*     */     {
/* 316 */       for (GrabHandler handler : GrabHandler.grabbedEntities.get(Side.CLIENT)) {
/*     */         
/* 318 */         handler.grabber = null;
/* 319 */         handler.grabbed = null;
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent(priority = EventPriority.LOWEST)
/*     */   public void onEntitySpawn(EntityJoinWorldEvent event) {
/* 327 */     EntityTrackerHandler.onEntitySpawn(event);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onLatchedRendererUpdate(EntityLatchedRenderer.EntityLatchedRendererUpdateEvent event) {
/* 333 */     EntityTrackerHandler.onLatchedRendererUpdate(event);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onLatchedRendererRender(RenderLatchedRenderer.RenderLatchedRendererEvent event) {
/* 339 */     EntityTrackerHandler.onLatchedRendererRender(event);
/*     */   }
/*     */ 
/*     */   
/*     */   @Deprecated
/*     */   public EntityTrackerRegistry getEntityTrackerRegistry() {
/* 345 */     return EntityTrackerHandler.getEntityTrackerRegistry();
/*     */   }
/*     */ 
/*     */   
/*     */   public WorldClient getRenderGlobalWorldInstance() {
/* 350 */     return this.renderGlobalWorldInstance;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onGuiActionPerformed(GuiScreenEvent.ActionPerformedEvent.Pre event) {
/* 357 */     if (!ObfHelper.obfuscated() && Minecraft.func_71410_x().func_110432_I().func_148256_e().getName().equals("iChun") && ((event.getGui().getClass() == GuiIngameMenu.class && (event.getButton()).field_146127_k == 12) || (event.getGui().getClass() == GuiMainMenu.class && (event.getButton()).field_146127_k == 6)) && !GuiScreen.func_146272_n()) {
/*     */       
/* 359 */       event.setCanceled(true);
/*     */       
/* 361 */       Minecraft.func_71410_x().func_147108_a((GuiScreen)new GuiConfigs((Minecraft.func_71410_x()).field_71462_r));
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/core/event/EventHandlerClient.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */