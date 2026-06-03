/*     */ package me.ichun.mods.ichunutil.common.core;
/*     */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import me.ichun.mods.ichunutil.common.core.event.EventHandlerServer;
/*     */ import me.ichun.mods.ichunutil.common.core.network.PacketChannel;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EventCalendar;
/*     */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketBlockEntityData;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketNewGrabbedEntityId;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketPatronInfo;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketPatrons;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketRequestBlockEntityData;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketUserShouldShowUpdates;
/*     */ import me.ichun.mods.ichunutil.common.thread.ThreadGetResources;
/*     */ import net.minecraft.client.settings.KeyBinding;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.server.MinecraftServer;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import net.minecraftforge.common.MinecraftForge;
/*     */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import net.minecraftforge.oredict.OreDictionary;
/*     */ 
/*     */ public class ProxyCommon {
/*     */   public void preInit() {
/*  31 */     EventCalendar.checkDate();
/*     */     
/*  33 */     iChunUtil.eventHandlerServer = new EventHandlerServer();
/*  34 */     MinecraftForge.EVENT_BUS.register(iChunUtil.eventHandlerServer);
/*     */     
/*  36 */     EntityRegistry.registerModEntity(new ResourceLocation("ichunutil", "entity_block"), EntityBlock.class, "EntityBlock", 500, iChunUtil.instance, 160, 20, true);
/*     */     
/*  38 */     iChunUtil.channel = new PacketChannel("ichunutil", new Class[] { PacketSession.class, PacketPatronInfo.class, PacketPatrons.class, PacketUserShouldShowUpdates.class, PacketBlockEntityData.class, PacketNewGrabbedEntityId.class, PacketRequestBlockEntityData.class });
/*     */   }
/*     */ 
/*     */   
/*     */   public void init() {
/*  43 */     OreDictionary.registerOre("blockCompactRawPorkchop", iChunUtil.blockCompactPorkchop);
/*     */     
/*  45 */     (new ThreadGetResources(FMLCommonHandler.instance().getSide())).start();
/*     */   }
/*     */ 
/*     */   
/*     */   public void postInit() {
/*  50 */     iChunUtil.oreDictBlockCompactRawPorkchop = (List)OreDictionary.getOres("blockCompactRawPorkchop");
/*     */     
/*  52 */     for (ConfigBase cfg : ConfigHandler.configs)
/*     */     {
/*  54 */       cfg.setup();
/*     */     }
/*     */     
/*  57 */     if (!iChunUtil.config.eulaAcknowledged.equalsIgnoreCase("true") && !iChunUtil.config.eulaAcknowledged.equalsIgnoreCase(getPlayerName())) {
/*     */       
/*  59 */       iChunUtil.LOGGER.info("=============================================================");
/*  60 */       iChunUtil.LOGGER.info(I18n.func_74838_a("ichunutil.eula.message"));
/*  61 */       iChunUtil.LOGGER.info(I18n.func_74838_a("ichunutil.eula.messageServer"));
/*  62 */       iChunUtil.LOGGER.info("=============================================================");
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public String getPlayerId() {
/*  68 */     return EntityHelper.uuidExample.toString().replaceAll("-", "");
/*     */   }
/*     */ 
/*     */   
/*     */   public String getPlayerName() {
/*  73 */     return "Server";
/*     */   }
/*     */ 
/*     */   
/*     */   public void setGameProfileLookupService() {
/*  78 */     MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
/*  79 */     EntityHelper.sessionService = server.func_147130_as();
/*  80 */     EntityHelper.profileCache = server.func_152358_ax();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void nudgeHand(float mag) {}
/*     */ 
/*     */   
/*     */   public void adjustRotation(Entity entity, float yawChange, float pitchChange) {
/*  89 */     entity.field_70126_B += yawChange;
/*  90 */     entity.field_70177_z += yawChange;
/*  91 */     entity.field_70127_C += pitchChange;
/*  92 */     entity.field_70125_A += pitchChange;
/*  93 */     entity.field_70126_B %= 360.0F;
/*  94 */     entity.field_70177_z %= 360.0F;
/*     */     
/*  96 */     for (; entity.field_70126_B < 0.0F; entity.field_70126_B += 360.0F);
/*     */ 
/*     */ 
/*     */     
/* 100 */     for (; entity.field_70177_z < 0.0F; entity.field_70177_z += 360.0F);
/*     */ 
/*     */ 
/*     */     
/* 104 */     entity.field_70127_C %= 90.05F;
/* 105 */     entity.field_70125_A %= 90.05F;
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityPlayer getMcPlayer() {
/* 110 */     return null;
/*     */   }
/*     */   public void rebuildRecipeTable() {}
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public KeyBind registerKeyBind(KeyBind bind, KeyBind replacing) {
/* 116 */     return bind;
/*     */   }
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void registerMinecraftKeyBind(KeyBinding bind) {}
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/ProxyCommon.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */