/*     */ package me.ichun.mods.ichunutil.common;
/*     */ 
/*     */ import com.google.common.collect.UnmodifiableIterator;
/*     */ import java.io.File;
/*     */ import java.lang.reflect.Field;
/*     */ import java.util.List;
/*     */ import me.ichun.mods.ichunutil.client.core.event.EventHandlerClient;
/*     */ import me.ichun.mods.ichunutil.common.core.Logger;
/*     */ import me.ichun.mods.ichunutil.common.core.ProxyCommon;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntBool;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntMinMax;
/*     */ import me.ichun.mods.ichunutil.common.core.event.EventHandlerServer;
/*     */ import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
/*     */ import me.ichun.mods.ichunutil.common.core.util.ObfHelper;
/*     */ import me.ichun.mods.ichunutil.common.module.update.UpdateChecker;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraftforge.fml.common.Loader;
/*     */ import net.minecraftforge.fml.common.Mod;
/*     */ import net.minecraftforge.fml.common.Mod.EventHandler;
/*     */ import net.minecraftforge.fml.common.Mod.Instance;
/*     */ import net.minecraftforge.fml.common.SidedProxy;
/*     */ import net.minecraftforge.fml.common.event.FMLFingerprintViolationEvent;
/*     */ import net.minecraftforge.fml.common.event.FMLInitializationEvent;
/*     */ import net.minecraftforge.fml.common.event.FMLInterModComms;
/*     */ import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
/*     */ import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
/*     */ import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
/*     */ import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ @Mod(modid = "ichunutil", name = "iChunUtil", version = "7.2.2", certificateFingerprint = "4db5c2bd1b556f252a5b8b54b256d381b2a0a6b8", guiFactory = "me.ichun.mods.ichunutil.common.core.config.GenericModGuiFactory", dependencies = "required-after:forge@[14.23.5.2781,99999.24.0.0)", acceptableRemoteVersions = "[7.2.0,7.3.0)", acceptedMinecraftVersions = "[1.12,1.13)")
/*     */ public class iChunUtil
/*     */ {
/*     */   public static final String VERSION_OF_MC = "1.12.2";
/*     */   public static final String MC_VERSION_RANGE = "[1.12,1.13)";
/*     */   public static final int VERSION_MAJOR = 7;
/*     */   public static final int VERSION_MINOR = 2;
/*     */   public static final String VERSION = "7.2.2";
/*     */   public static final String MOD_NAME = "iChunUtil";
/*     */   public static final String MOD_ID = "ichunutil";
/*     */   public static final String CERT_FINGERPRINT = "4db5c2bd1b556f252a5b8b54b256d381b2a0a6b8";
/*     */   public static final int REQ_FORGE_MAJOR = 14;
/*     */   public static final int REQ_FORGE_MINOR = 23;
/*     */   public static final int REQ_FORGE_REVISION = 5;
/*     */   public static final int REQ_FORGE_BUILD = 2781;
/*  57 */   public static final Logger LOGGER = Logger.createLogger("iChunUtil");
/*     */   
/*     */   public static final String GUI_CONFIG_FACTORY = "me.ichun.mods.ichunutil.common.core.config.GenericModGuiFactory";
/*     */   
/*     */   @Instance("ichunutil")
/*     */   public static iChunUtil instance;
/*     */   
/*     */   @SidedProxy(clientSide = "me.ichun.mods.ichunutil.client.core.ProxyClient", serverSide = "me.ichun.mods.ichunutil.common.core.ProxyCommon")
/*     */   public static ProxyCommon proxy;
/*     */   
/*     */   public static Config config;
/*     */   
/*     */   public static PacketChannel channel;
/*     */   
/*     */   public static EventHandlerServer eventHandlerServer;
/*     */   
/*     */   public static EventHandlerClient eventHandlerClient;
/*     */   public static Block blockCompactPorkchop;
/*     */   public static List<ItemStack> oreDictBlockCompactRawPorkchop;
/*     */   private static boolean hasPostInit;
/*     */   private static boolean hasMorphMod;
/*     */   public static boolean userIsPatron;
/*     */   
/*     */   public class Config
/*     */     extends ConfigBase
/*     */   {
/*     */     @ConfigProp(category = "clientOnly", side = Side.CLIENT, changeable = false)
/*     */     @IntBool
/*  85 */     public int enableStencils = 1;
/*     */     
/*     */     @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/*     */     @IntBool
/*  89 */     public int enableLatchedRendererSpawn = 1;
/*     */ 
/*     */ 
/*     */     
/*     */     @ConfigProp(module = "compactPorkchop", category = "block", useSession = true)
/*     */     @IntBool
/*  95 */     public int enableCompactPorkchop = 1;
/*     */ 
/*     */ 
/*     */     
/*     */     @ConfigProp(module = "eula")
/* 100 */     public String eulaAcknowledged = "";
/*     */     
/*     */     @ConfigProp(module = "patreon", side = Side.CLIENT, hidden = true)
/*     */     @IntBool
/* 104 */     public int showPatronReward = 1;
/*     */     
/*     */     @ConfigProp(module = "patreon", side = Side.CLIENT, hidden = true)
/*     */     @IntMinMax(min = 1, max = 6)
/* 108 */     public int patronRewardType = 1;
/*     */ 
/*     */     
/*     */     @ConfigProp(module = "versionCheck")
/*     */     @IntMinMax(min = 0, max = 2)
/* 113 */     public int versionNotificationTypes = 0;
/*     */     
/*     */     @ConfigProp(module = "versionCheck", side = Side.CLIENT)
/*     */     @IntMinMax(min = 0, max = 2)
/* 117 */     public int versionNotificationFrequency = 2;
/*     */     
/*     */     @ConfigProp(module = "versionCheck", side = Side.CLIENT)
/*     */     @IntMinMax(min = 0, max = 35)
/* 121 */     public int versionSave = 0;
/*     */ 
/*     */     
/*     */     @ConfigProp(module = "headTracking", side = Side.CLIENT, hidden = true)
/*     */     @IntMinMax(min = 0, max = 2)
/* 126 */     public int aggressiveHeadTracking = 0;
/*     */     
/*     */     @ConfigProp(module = "headTracking", side = Side.CLIENT, hidden = true)
/*     */     @IntBool
/* 130 */     public int horseEasterEgg = 1;
/*     */ 
/*     */     
/*     */     @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
/*     */     @IntMinMax(min = 0, max = 10)
/* 135 */     public int maxRecursion = 2;
/*     */     
/*     */     @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
/*     */     @IntMinMax(min = 1, max = 255)
/* 139 */     public int stencilValue = 47;
/*     */     
/*     */     @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
/*     */     @IntMinMax(min = 0, max = 16)
/* 143 */     public int renderDistanceChunks = 0;
/*     */     
/*     */     @ConfigProp(module = "worldPortals", side = Side.CLIENT, hidden = true)
/*     */     @IntMinMax(min = 1, max = 100)
/* 147 */     public int maxRendersPerTick = 10;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public Config(File file) {
/* 154 */       super(file);
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public String getModId() {
/* 160 */       return "ichunutil";
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public String getModName() {
/* 166 */       return "iChunUtil";
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public void onConfigChange(Field field, Object original) {
/* 172 */       if (field.getName().equals("showPatronReward") || field.getName().equals("patronRewardType"))
/*     */       {
/* 174 */         iChunUtil.eventHandlerClient.patronUpdateServerAsPatron = true;
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onPreInit(FMLPreInitializationEvent event) {
/* 182 */     ObfHelper.detectObfuscation();
/*     */     
/* 184 */     config = (Config)ConfigHandler.registerConfig(new Config(event.getSuggestedConfigurationFile()));
/*     */     
/* 186 */     proxy.preInit();
/*     */     
/* 188 */     UpdateChecker.registerMod(new UpdateChecker.ModVersionInfo("iChunUtil", "1.12.2", "7.2.2", false));
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onInit(FMLInitializationEvent event) {
/* 194 */     proxy.init();
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onPostInit(FMLPostInitializationEvent event) {
/* 200 */     hasPostInit = true;
/* 201 */     hasMorphMod = Loader.isModLoaded("morph");
/*     */     
/* 203 */     proxy.postInit();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onServerStarted(FMLServerStartedEvent event) {
/* 212 */     UpdateChecker.serverStarted();
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onServerStopping(FMLServerStoppingEvent event) {
/* 218 */     eventHandlerServer.shuttingDownServer();
/* 219 */     WorldPortals.onServerStopping();
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onIMCMessage(FMLInterModComms.IMCEvent event) {
/* 225 */     for (UnmodifiableIterator<FMLInterModComms.IMCMessage> unmodifiableIterator = event.getMessages().iterator(); unmodifiableIterator.hasNext(); ) { FMLInterModComms.IMCMessage message = unmodifiableIterator.next();
/*     */       
/* 227 */       if (message.key.equalsIgnoreCase("update") && message.isStringMessage()) {
/*     */         
/* 229 */         String[] split = message.getStringValue().split(">");
/* 230 */         if (split.length != 4) {
/*     */           
/* 232 */           LOGGER.info("Invalid update checker string " + message.getStringValue() + ". Invalid argument count!");
/*     */           
/*     */           continue;
/*     */         } 
/* 236 */         UpdateChecker.registerMod(new UpdateChecker.ModVersionInfo(split[0], split[1], split[2], split[3].equalsIgnoreCase("true")));
/*     */       }  }
/*     */   
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onFingerprintViolation(FMLFingerprintViolationEvent event) {
/* 245 */     if (event.getSource() != null && event.getSource().isFile())
/*     */     {
/* 247 */       LOGGER.warn("The file " + event.getSource().getName() + " has been modified. Support for the mod will not be provided.");
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean hasPostInit() {
/* 253 */     return hasPostInit;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean hasMorphMod() {
/* 258 */     return hasMorphMod;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/iChunUtil.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */