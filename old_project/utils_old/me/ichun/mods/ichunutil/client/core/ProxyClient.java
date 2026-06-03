/*     */ package me.ichun.mods.ichunutil.client.core;
/*     */ 
/*     */ import com.google.common.base.Splitter;
/*     */ import com.mojang.authlib.GameProfileRepository;
/*     */ import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
/*     */ import java.io.File;
/*     */ import java.util.List;
/*     */ import java.util.UUID;
/*     */ import me.ichun.mods.ichunutil.client.core.event.EventHandlerClient;
/*     */ import me.ichun.mods.ichunutil.client.entity.EntityLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.client.render.entity.RenderBlock;
/*     */ import me.ichun.mods.ichunutil.client.render.entity.RenderLatchedRenderer;
/*     */ import me.ichun.mods.ichunutil.common.core.ProxyCommon;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.util.ResourceHelper;
/*     */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.entity.EntityPlayerSP;
/*     */ import net.minecraft.client.settings.KeyBinding;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.server.MinecraftServer;
/*     */ import net.minecraft.server.management.PlayerProfileCache;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import net.minecraftforge.common.MinecraftForge;
/*     */ import net.minecraftforge.common.config.Configuration;
/*     */ import net.minecraftforge.fml.client.registry.IRenderFactory;
/*     */ import net.minecraftforge.fml.client.registry.RenderingRegistry;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ public class ProxyClient
/*     */   extends ProxyCommon
/*     */ {
/*     */   public void preInit() {
/*  41 */     super.preInit();
/*  42 */     ResourceHelper.init();
/*  43 */     RendererHelper.init();
/*     */     
/*  45 */     File file = new File(ResourceHelper.getConfigFolder(), "ichunutil_keybinds.cfg");
/*  46 */     ConfigHandler.configKeybind = new Configuration(file);
/*  47 */     ConfigHandler.configKeybind.load();
/*     */     
/*  49 */     List<String> cms = Splitter.on("\\n").splitToList(I18n.func_74838_a("ichunutil.config.cat.keybind.comment"));
/*  50 */     String cm = "";
/*  51 */     for (int ll = 0; ll < cms.size(); ll++) {
/*     */       
/*  53 */       cm = cm + cms.get(ll);
/*  54 */       if (ll != cms.size() - 1)
/*     */       {
/*  56 */         cm = cm + "\n";
/*     */       }
/*     */     } 
/*  59 */     ConfigHandler.configKeybind.addCustomCategoryComment("keybinds", cm);
/*     */     
/*  61 */     EntityHelper.injectMinecraftPlayerGameProfile();
/*     */     
/*  63 */     iChunUtil.eventHandlerClient = new EventHandlerClient();
/*  64 */     MinecraftForge.EVENT_BUS.register(iChunUtil.eventHandlerClient);
/*     */     
/*  66 */     RenderingRegistry.registerEntityRenderingHandler(EntityLatchedRenderer.class, (IRenderFactory)new RenderLatchedRenderer.RenderFactory());
/*  67 */     RenderingRegistry.registerEntityRenderingHandler(EntityBlock.class, (IRenderFactory)new RenderBlock.RenderFactory());
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void postInit() {
/*  73 */     super.postInit();
/*  74 */     if (ConfigHandler.configKeybind.hasChanged())
/*     */     {
/*  76 */       ConfigHandler.configKeybind.save();
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getPlayerId() {
/*  83 */     return Minecraft.func_71410_x().func_110432_I().func_148255_b().replaceAll("-", "");
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getPlayerName() {
/*  89 */     return Minecraft.func_71410_x().func_110432_I().func_111285_a();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void setGameProfileLookupService() {
/*  95 */     YggdrasilAuthenticationService yggdrasilauthenticationservice = new YggdrasilAuthenticationService(Minecraft.func_71410_x().func_110437_J(), UUID.randomUUID().toString());
/*  96 */     EntityHelper.sessionService = yggdrasilauthenticationservice.createMinecraftSessionService();
/*  97 */     GameProfileRepository gameprofilerepository = yggdrasilauthenticationservice.createProfileRepository();
/*  98 */     EntityHelper.profileCache = new PlayerProfileCache(gameprofilerepository, new File((Minecraft.func_71410_x()).field_71412_D, MinecraftServer.field_152367_a.getName()));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void adjustRotation(Entity ent, float yawChange, float pitchChange) {
/* 104 */     float prevYaw = 0.0F;
/* 105 */     float yaw = 0.0F;
/* 106 */     float prevPitch = 0.0F;
/* 107 */     float pitch = 0.0F;
/*     */     
/* 109 */     if (ent instanceof EntityPlayerSP) {
/*     */       
/* 111 */       EntityPlayerSP player = (EntityPlayerSP)ent;
/* 112 */       prevYaw = player.field_70126_B - player.field_71163_h;
/* 113 */       yaw = player.field_70177_z - player.field_71154_f;
/* 114 */       prevPitch = player.field_70127_C - player.field_71164_i;
/* 115 */       pitch = player.field_70125_A - player.field_71155_g;
/*     */     } 
/*     */     
/* 118 */     super.adjustRotation(ent, yawChange, pitchChange);
/*     */     
/* 120 */     if (ent instanceof EntityPlayerSP) {
/*     */       
/* 122 */       EntityPlayerSP player = (EntityPlayerSP)ent;
/* 123 */       player.field_71163_h = player.field_70126_B;
/* 124 */       player.field_71154_f = player.field_70177_z;
/* 125 */       player.field_71164_i = player.field_70127_C;
/* 126 */       player.field_71155_g = player.field_70125_A;
/* 127 */       player.field_71163_h -= prevYaw;
/* 128 */       player.field_71154_f -= yaw;
/* 129 */       player.field_71164_i -= prevPitch;
/* 130 */       player.field_71155_g -= pitch;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void nudgeHand(float mag) {
/* 137 */     (Minecraft.func_71410_x()).field_71439_g.field_71155_g += mag;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public EntityPlayer getMcPlayer() {
/* 143 */     return (EntityPlayer)(Minecraft.func_71410_x()).field_71439_g;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public KeyBind registerKeyBind(KeyBind bind, KeyBind replacing) {
/* 150 */     if (replacing != null) {
/*     */       
/* 152 */       if (bind.equals(replacing))
/*     */       {
/* 154 */         return replacing;
/*     */       }
/* 156 */       for (int i = iChunUtil.eventHandlerClient.keyBindList.size() - 1; i >= 0; i--) {
/*     */         
/* 158 */         KeyBind keybind = iChunUtil.eventHandlerClient.keyBindList.get(i);
/* 159 */         if (keybind.equals(replacing)) {
/*     */           
/* 161 */           keybind.usages--;
/* 162 */           if (keybind.usages <= 0)
/*     */           {
/* 164 */             iChunUtil.eventHandlerClient.keyBindList.remove(i);
/*     */           }
/* 166 */           bind.ignoreHold = keybind.ignoreHold;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 171 */     for (KeyBind keybind : iChunUtil.eventHandlerClient.keyBindList) {
/*     */       
/* 173 */       if (keybind.equals(bind)) {
/*     */         
/* 175 */         keybind.usages++;
/* 176 */         return keybind;
/*     */       } 
/*     */     } 
/* 179 */     bind.usages++;
/* 180 */     iChunUtil.eventHandlerClient.keyBindList.add(bind);
/* 181 */     return bind;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void registerMinecraftKeyBind(KeyBinding bind) {
/* 188 */     iChunUtil.eventHandlerClient.mcKeyBindList.put(bind, (new KeyBind(bind.func_151463_i(), false, false, false, true)).setIsMinecraftBind());
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/core/ProxyClient.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */