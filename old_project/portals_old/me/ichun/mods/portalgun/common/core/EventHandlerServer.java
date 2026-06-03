/*     */ package me.ichun.mods.portalgun.common.core;
/*     */ import com.mojang.util.UUIDTypeAdapter;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import java.util.UUID;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemGeneric;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.block.BlockPortal;
/*     */ import me.ichun.mods.portalgun.common.item.ItemPortalGun;
/*     */ import me.ichun.mods.portalgun.common.packet.PacketPortalChannelIndicator;
/*     */ import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelInfo;
/*     */ import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalsInWorldSavedData;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.creativetab.CreativeTabs;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.monster.EntityZombie;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.entity.player.EntityPlayerMP;
/*     */ import net.minecraft.init.Items;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.item.crafting.FurnaceRecipes;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.SoundEvent;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraft.world.WorldServer;
/*     */ import net.minecraftforge.common.DimensionManager;
/*     */ import net.minecraftforge.event.RegistryEvent;
/*     */ import net.minecraftforge.event.entity.EntityEvent;
/*     */ import net.minecraftforge.event.entity.living.LivingEvent;
/*     */ import net.minecraftforge.event.entity.player.PlayerInteractEvent;
/*     */ import net.minecraftforge.event.world.BlockEvent;
/*     */ import net.minecraftforge.event.world.WorldEvent;
/*     */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*     */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.PlayerEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.TickEvent;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import net.minecraftforge.oredict.OreDictionary;
/*     */ import net.minecraftforge.registries.IForgeRegistryEntry;
/*     */ 
/*     */ public class EventHandlerServer {
/*  51 */   public ArrayList<ChannelIndicator> portalChannelsToUpdate = new ArrayList<>();
/*     */   
/*  53 */   public HashMap<String, ArrayList<ChannelIndicator>> portalChannelListeners = new HashMap<>();
/*     */   
/*  55 */   public HashMap<Integer, PortalsInWorldSavedData> portalInfoByDimension = new HashMap<>();
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onBlockBreak(BlockEvent.BreakEvent event) {
/*  60 */     ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)event.getPlayer());
/*  61 */     if (is.func_77973_b() == PortalGun.itemPortalGun)
/*     */     {
/*  63 */       event.setCanceled(true);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClickBlock(PlayerInteractEvent.LeftClickBlock event) {
/*  70 */     ItemStack is = event.getEntityPlayer().func_184586_b(EnumHand.MAIN_HAND);
/*  71 */     if (is.func_77973_b() == PortalGun.itemPortalGun)
/*     */     {
/*  73 */       event.setCanceled(true);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
/*  80 */     ItemStack is = event.crafting;
/*  81 */     if (is.func_77969_a(PortalGun.itemPortalGunISInstance))
/*     */     {
/*  83 */       ItemPortalGun.setRandomNBTTags(is, event.player);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
/*  90 */     if (!(event.getEntityLiving().func_130014_f_()).field_72995_K && event.getEntityLiving() instanceof EntityZombie) {
/*     */       
/*  92 */       EntityZombie zombie = (EntityZombie)event.getEntityLiving();
/*  93 */       if (zombie.func_184586_b(EnumHand.MAIN_HAND).func_77973_b() == PortalGun.itemPortalGun && zombie.func_70681_au().nextFloat() < 0.008F)
/*     */       {
/*  95 */         PortalGunHelper.shootPortal((EntityLivingBase)zombie, zombie.func_184586_b(EnumHand.MAIN_HAND), zombie.func_70681_au().nextBoolean());
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onServerTick(TickEvent.ServerTickEvent event) {
/* 103 */     if (event.phase == TickEvent.Phase.END) {
/*     */       
/* 105 */       this.portalChannelsToUpdate.forEach(this::updatePortalChannelListeners);
/* 106 */       this.portalChannelsToUpdate.clear();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void updatePortalInfo(World world, PortalInfo info, boolean removal) {
/* 112 */     PortalsInWorldSavedData data = getWorldSaveData(world.field_73011_w.getDimension());
/* 113 */     data.updatePortalInfo(world, info, removal);
/* 114 */     ChannelIndicator indicator = data.getChannelIndicator(info.uuid, info.channelName, world.field_73011_w.getDimension(), getWorldSaveData(0).getChannel(info.uuid, info.channelName));
/* 115 */     if (info.isTypeA) {
/*     */       
/* 117 */       indicator.portalAAvailable = !removal;
/*     */     }
/*     */     else {
/*     */       
/* 121 */       indicator.portalBAvailable = !removal;
/*     */     } 
/* 123 */     if (this.portalChannelsToUpdate.contains(indicator))
/*     */     {
/* 125 */       this.portalChannelsToUpdate.remove(indicator);
/*     */     }
/* 127 */     this.portalChannelsToUpdate.add(indicator);
/*     */   }
/*     */ 
/*     */   
/*     */   public ChannelIndicator getPortalChannelIndicator(EntityPlayer player, String uuid, String channel, int dimension) {
/* 132 */     String playerUuid = UUIDTypeAdapter.fromUUID(player.func_146103_bH().getId());
/* 133 */     ArrayList<ChannelIndicator> listeningChannels = this.portalChannelListeners.computeIfAbsent(playerUuid, k -> new ArrayList());
/* 134 */     ChannelIndicator indicatorToReturn = null;
/* 135 */     for (ChannelIndicator indicator : listeningChannels) {
/*     */       
/* 137 */       if (indicator.info.uuid.equals(uuid) && indicator.info.channelName.equals(channel)) {
/*     */         
/* 139 */         indicatorToReturn = indicator;
/*     */         break;
/*     */       } 
/*     */     } 
/* 143 */     if (indicatorToReturn == null) {
/*     */       
/* 145 */       indicatorToReturn = getWorldSaveData((player.func_130014_f_()).field_73011_w.getDimension()).getChannelIndicator(uuid, channel, dimension, getWorldSaveData(0).getChannel(uuid, channel));
/* 146 */       listeningChannels.add(indicatorToReturn);
/*     */     } 
/* 148 */     return indicatorToReturn;
/*     */   }
/*     */ 
/*     */   
/*     */   public void updatePortalChannelListeners(ChannelIndicator indicator) {
/* 153 */     for (Map.Entry<String, ArrayList<ChannelIndicator>> e : this.portalChannelListeners.entrySet()) {
/*     */       
/* 155 */       for (ChannelIndicator listenedIndicator : e.getValue()) {
/*     */         
/* 157 */         if (listenedIndicator.equals(indicator)) {
/*     */           UUID uuid;
/*     */ 
/*     */           
/*     */           try {
/* 162 */             uuid = UUIDTypeAdapter.fromString(e.getKey());
/*     */           }
/* 164 */           catch (IllegalArgumentException ex) {
/*     */             
/* 166 */             uuid = EntityHelper.uuidExample;
/* 167 */             PortalGun.LOGGER.error("This UUID wasn't valid. Game no likey: " + (String)e.getKey());
/* 168 */             ex.printStackTrace();
/*     */           } 
/*     */           
/* 171 */           EntityPlayerMP player = FMLCommonHandler.instance().getMinecraftServerInstance().func_184103_al().func_177451_a(uuid);
/* 172 */           if (player != null) {
/*     */             
/* 174 */             PortalGun.channel.sendTo((AbstractPacket)new PacketPortalChannelIndicator(indicator.info.uuid, indicator.info.channelName, indicator.dimension, indicator.info.colourA, indicator.portalAAvailable, indicator.info.colourB, indicator.portalBAvailable), (EntityPlayer)player);
/*     */             
/*     */             break;
/*     */           } 
/*     */           
/* 179 */           PortalGun.LOGGER.error("Uh oh, this shouldn't be happening! We can't find a player we're trying to updatePortalChannelListeners! We're telling EVERYONE then.");
/* 180 */           PortalGun.channel.sendToAll((AbstractPacket)new PacketPortalChannelIndicator(indicator.info.uuid, indicator.info.channelName, indicator.dimension, indicator.info.colourA, indicator.portalAAvailable, indicator.info.colourB, indicator.portalBAvailable));
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public PortalsInWorldSavedData getWorldSaveData(int i) {
/* 189 */     PortalsInWorldSavedData data = this.portalInfoByDimension.get(Integer.valueOf(i));
/* 190 */     if (data == null) {
/*     */       
/* 192 */       WorldServer world = DimensionManager.getWorld(i);
/* 193 */       data = (world != null) ? PortalGunHelper.getSaveDataForWorld((World)world) : new PortalsInWorldSavedData("PortalGunPortalData_somethingBroke");
/*     */     } 
/* 195 */     return data;
/*     */   }
/*     */ 
/*     */   
/*     */   public ChannelInfo lookupChannel(String uuid, String channelName) {
/* 200 */     PortalsInWorldSavedData data = getWorldSaveData(0);
/* 201 */     return data.getChannel(uuid, channelName);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onWorldUnload(WorldEvent.Unload event) {
/* 207 */     if (!(event.getWorld()).field_72995_K)
/*     */     {
/* 209 */       this.portalInfoByDimension.remove(Integer.valueOf((event.getWorld()).field_73011_w.getDimension()));
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
/* 216 */     this.portalChannelListeners.remove(UUIDTypeAdapter.fromUUID(event.player.func_146103_bH().getId()));
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onEntityEnterChunk(EntityEvent.EnteringChunk event) {
/* 222 */     if (PortalGun.config.canPortalProjectilesChunkload == 1)
/*     */     {
/* 224 */       ChunkLoadHandler.checkAndCreateTicket(event);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRegisterBlock(RegistryEvent.Register<Block> event) {
/* 231 */     PortalGun.blockPortal = ((Block)(new BlockPortal()).setRegistryName("portalgun", "block_portal")).func_149663_c("portalgun.block.portal").func_149711_c(0.0F).func_149715_a(0.675F).func_149752_b(10000.0F);
/*     */     
/* 233 */     event.getRegistry().register((IForgeRegistryEntry)PortalGun.blockPortal);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRegisterItem(RegistryEvent.Register<Item> event) {
/* 239 */     PortalGun.itemEnderPearlDust = ((Item)(new ItemGeneric()).setRegistryName("portalgun", "item_dust_ender_pearl")).func_77655_b("portalgun.item.dustEnderPearl").func_77637_a(CreativeTabs.field_78035_l);
/* 240 */     PortalGun.itemMiniatureBlackHole = ((Item)(new ItemGeneric() { @SideOnly(Side.CLIENT) public boolean func_77636_d(ItemStack stack) { return true; } }).func_77625_d(1).setRegistryName("portalgun", "item_miniature_black_hole")).func_77655_b("portalgun.item.miniatureBlackHole").func_77637_a(CreativeTabs.field_78035_l);
/* 241 */     PortalGun.itemPortalGun = ((Item)(new ItemPortalGun()).func_77664_n().setRegistryName("portalgun", "item_portalgun")).func_77655_b("portalgun.item.portalgun").func_77637_a(CreativeTabs.field_78040_i);
/*     */     
/* 243 */     event.getRegistry().register((IForgeRegistryEntry)PortalGun.itemEnderPearlDust);
/* 244 */     event.getRegistry().register((IForgeRegistryEntry)PortalGun.itemMiniatureBlackHole);
/* 245 */     event.getRegistry().register((IForgeRegistryEntry)PortalGun.itemPortalGun);
/*     */     
/* 247 */     FurnaceRecipes.func_77602_a().func_151396_a(Items.field_151079_bi, new ItemStack(PortalGun.itemEnderPearlDust, 1), 0.15F);
/* 248 */     OreDictionary.registerOre("dustEnderPearl", PortalGun.itemEnderPearlDust);
/*     */     
/* 250 */     PortalGun.itemPortalGunISInstance = new ItemStack(PortalGun.itemPortalGun, 1, 0);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRegisterSoundEvent(RegistryEvent.Register<SoundEvent> event) {
/* 256 */     SoundIndex.init(event.getRegistry());
/*     */   }
/*     */ 
/*     */   
/*     */   public void onServerStopping() {
/* 261 */     this.portalChannelListeners.clear();
/* 262 */     this.portalInfoByDimension.clear();
/* 263 */     ChunkLoadHandler.entToTicketMap.clear();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/core/EventHandlerServer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */