/*     */ package me.ichun.mods.portalgun.common.portal.world;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelInfo;
/*     */ import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraft.world.storage.WorldSavedData;
/*     */ 
/*     */ public class PortalsInWorldSavedData
/*     */   extends WorldSavedData {
/*     */   public static final String DATA_ID = "PortalGunPortalData";
/*     */   public HashSet<PortalInfo> portalList;
/*     */   
/*     */   public PortalsInWorldSavedData(String id) {
/*  26 */     super(id);
/*     */     
/*  28 */     this.portalList = new HashSet<>();
/*  29 */     this.channelList = new HashMap<>();
/*     */   }
/*     */   public HashMap<String, ArrayList<ChannelInfo>> channelList; public boolean initialized;
/*     */   
/*     */   public void initialize(World world) {
/*  34 */     if (this.initialized) {
/*     */       return;
/*     */     }
/*     */     
/*  38 */     this.initialized = true;
/*     */     
/*  40 */     HashMap<String, PortalInfo> channelPortalMap = new HashMap<>(); Iterator<PortalInfo> ite;
/*  41 */     for (ite = this.portalList.iterator(); ite.hasNext(); ) {
/*     */       
/*  43 */       PortalInfo info = ite.next();
/*  44 */       TilePortalMaster pm = info.getTileEntity(world);
/*  45 */       if (pm == null) {
/*     */         
/*  47 */         ite.remove();
/*     */         continue;
/*     */       } 
/*  50 */       PortalPlacement placement = pm.getPortalPlacementFromInfo(info);
/*  51 */       if (placement != null && !placement.destroyed) {
/*     */         
/*  53 */         placement.setPortal(info);
/*     */       }
/*     */       else {
/*     */         
/*  57 */         pm.removePortal(placement);
/*  58 */         ite.remove();
/*     */         continue;
/*     */       } 
/*  61 */       String type = info.uuid + "_" + info.channelName + "_" + (info.isTypeA ? "A" : "B");
/*  62 */       if (channelPortalMap.containsKey(type)) {
/*     */         
/*  64 */         pm.removePortal(placement);
/*  65 */         ite.remove();
/*     */         
/*     */         continue;
/*     */       } 
/*     */       
/*  70 */       channelPortalMap.put(type, info);
/*     */     } 
/*     */ 
/*     */     
/*  74 */     for (ite = this.portalList.iterator(); ite.hasNext(); ) {
/*     */       
/*  76 */       PortalInfo portal = ite.next();
/*  77 */       String opposite = portal.uuid + "_" + portal.channelName + "_" + (!portal.isTypeA ? "A" : "B");
/*  78 */       PortalInfo pair = channelPortalMap.get(opposite);
/*     */       
/*  80 */       if (portal.getPair() != null && pair == null) {
/*     */         
/*  82 */         PortalPlacement p1 = portal.getPortalPlacement(world);
/*  83 */         if (p1 != null)
/*     */         {
/*  85 */           p1.remove(BlockPos.field_177992_a);
/*     */         }
/*  87 */         ite.remove();
/*     */         
/*     */         continue;
/*     */       } 
/*  91 */       if (pair != null) {
/*     */         
/*  93 */         PortalPlacement p1 = portal.getPortalPlacement(world);
/*  94 */         PortalPlacement p2 = pair.getPortalPlacement(world);
/*  95 */         if (p1 != null && p2 != null) {
/*     */           
/*  97 */           if (p1.getWidth() != p2.getWidth() || p1.getHeight() != p2.getHeight()) {
/*     */             
/*  99 */             p1.remove(BlockPos.field_177992_a);
/* 100 */             p2.remove(BlockPos.field_177992_a);
/*     */             
/*     */             continue;
/*     */           } 
/* 104 */           p1.setPortalPair(pair);
/* 105 */           p2.setPortalPair(portal);
/*     */           
/*     */           continue;
/*     */         } 
/*     */         
/* 110 */         ite.remove();
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public PortalInfo findPair(PortalInfo info) {
/* 119 */     for (PortalInfo info1 : this.portalList) {
/*     */       
/* 121 */       if (info1.isPair(info))
/*     */       {
/* 123 */         return info1;
/*     */       }
/*     */     } 
/* 126 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public void removePortal(World world, PortalInfo info) {
/* 131 */     for (PortalInfo info1 : this.portalList) {
/*     */       
/* 133 */       if (info1.isSameType(info)) {
/*     */         
/* 135 */         PortalPlacement portal = info1.getPortalPlacement(world);
/* 136 */         if (portal != null)
/*     */         {
/* 138 */           portal.remove(BlockPos.field_177992_a);
/*     */         }
/*     */         return;
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void updatePortalInfo(World world, PortalInfo info, boolean removal) {
/* 147 */     if (removal) {
/*     */       
/* 149 */       if (info.getPair() != null) {
/*     */         
/* 151 */         BlockPos pos = info.getPair().getPos();
/* 152 */         PortalPlacement pp = info.getPair().getPortalPlacement(world);
/* 153 */         if (pp != null)
/*     */         {
/* 155 */           pp.setPortalPair((PortalInfo)null);
/*     */         }
/* 157 */         IBlockState state = world.func_180495_p(pos);
/* 158 */         world.func_184138_a(pos, state, state, 3);
/*     */       } 
/* 160 */       this.portalList.remove(info);
/*     */     
/*     */     }
/*     */     else {
/*     */       
/* 165 */       PortalInfo pair = null;
/* 166 */       PortalInfo identicalType = null;
/* 167 */       for (PortalInfo info1 : this.portalList) {
/*     */         
/* 169 */         if (info1.isSameType(info) && info1 != info) {
/*     */           
/* 171 */           identicalType = info1;
/*     */         }
/* 173 */         else if (info1.isPair(info)) {
/*     */           
/* 175 */           pair = info1;
/*     */         } 
/* 177 */         if (identicalType != null && pair != null) {
/*     */           break;
/*     */         }
/*     */       } 
/*     */       
/* 182 */       if (identicalType != null) {
/*     */ 
/*     */         
/* 185 */         PortalPlacement portal = identicalType.getPortalPlacement(world);
/* 186 */         if (portal != null)
/*     */         {
/* 188 */           portal.remove(BlockPos.field_177992_a);
/*     */         }
/*     */       } 
/* 191 */       if (pair != null) {
/*     */         
/* 193 */         PortalPlacement p1 = info.getPortalPlacement(world);
/* 194 */         PortalPlacement p2 = pair.getPortalPlacement(world);
/* 195 */         boolean doPair = false;
/* 196 */         if (p1 != null && p2 != null) {
/*     */           
/* 198 */           doPair = true;
/* 199 */           if (p1.getWidth() != p2.getWidth() || p1.getHeight() != p2.getHeight()) {
/*     */             
/* 201 */             p2.remove(BlockPos.field_177992_a);
/* 202 */             doPair = PortalGunHelper.spawnPortal(world, pair.getPos().func_177967_a(p2.getFaceOn(), -1), p2.getFaceOn(), p2.getUpDir(), pair, (int)p1.getWidth(), (int)p1.getHeight(), false);
/*     */           } 
/*     */         } 
/* 205 */         if (doPair) {
/*     */           
/* 207 */           p1.setPortalPair(pair);
/* 208 */           p2.setPortalPair(info);
/* 209 */           if (pair.getPos().func_177956_o() >= 0) {
/*     */             
/* 211 */             IBlockState state = world.func_180495_p(pair.getPos());
/* 212 */             world.func_184138_a(pair.getPos(), state, state, 3);
/*     */           } 
/*     */         } 
/*     */       } 
/* 216 */       if (!this.portalList.contains(info))
/*     */       {
/* 218 */         this.portalList.add(info);
/*     */       }
/*     */     } 
/* 221 */     func_76185_a();
/*     */   }
/*     */ 
/*     */   
/*     */   public void addChannel(String uuid, ChannelInfo info) {
/* 226 */     ArrayList<ChannelInfo> channels = this.channelList.get(uuid);
/* 227 */     if (channels == null) {
/*     */       
/* 229 */       channels = new ArrayList<>();
/* 230 */       this.channelList.put(uuid, channels);
/*     */     } 
/* 232 */     if (!channels.contains(info))
/*     */     {
/* 234 */       channels.add(info);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public ChannelInfo getChannel(String uuid, String channelName) {
/* 240 */     ArrayList<ChannelInfo> channels = this.channelList.computeIfAbsent(uuid, k -> new ArrayList());
/* 241 */     ChannelInfo chan = null;
/* 242 */     for (ChannelInfo channel : channels) {
/*     */       
/* 244 */       if (channel.channelName.equals(channelName)) {
/*     */         
/* 246 */         chan = channel;
/*     */         break;
/*     */       } 
/*     */     } 
/* 250 */     if (chan == null) {
/*     */       
/* 252 */       int[] colours = PortalGunHelper.generateChannelColour(uuid, channelName);
/* 253 */       chan = (new ChannelInfo(uuid, channelName)).setColour(colours[0], colours[1]);
/* 254 */       func_76185_a();
/*     */     } 
/* 256 */     return chan;
/*     */   }
/*     */ 
/*     */   
/*     */   public ChannelIndicator getChannelIndicator(String username, String channelName, int dimension, ChannelInfo channelInfo) {
/* 261 */     ChannelIndicator indicator = new ChannelIndicator(channelInfo, dimension);
/* 262 */     for (PortalInfo portal : this.portalList) {
/*     */       
/* 264 */       if (portal.uuid.equals(username) && portal.channelName.equals(channelName)) {
/*     */         
/* 266 */         if (portal.isTypeA) {
/*     */           
/* 268 */           indicator.setPortalAStatus(true);
/*     */         }
/*     */         else {
/*     */           
/* 272 */           indicator.setPortalBStatus(true);
/*     */         } 
/* 274 */         if (indicator.portalAAvailable && indicator.portalBAvailable) {
/*     */           break;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 280 */     return indicator;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_76184_a(NBTTagCompound tag) {
/* 286 */     int size = tag.func_74762_e("portalCount");
/* 287 */     for (int i = 0; i < size; i++)
/*     */     {
/* 289 */       this.portalList.add((new PortalInfo()).readFromNBT(tag.func_74775_l("info_" + i)));
/*     */     }
/* 291 */     int channelCount = tag.func_74762_e("channelCount");
/* 292 */     for (int j = 0; j < channelCount; j++) {
/*     */       
/* 294 */       ChannelInfo info = new ChannelInfo("Unknown", "Unknown");
/* 295 */       info.readFromNBT(tag.func_74775_l("channel_" + j));
/* 296 */       if (!info.uuid.equals("Unknown"))
/*     */       {
/* 298 */         addChannel(info.uuid, info);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public NBTTagCompound func_189551_b(NBTTagCompound tag) {
/* 306 */     tag.func_74768_a("portalCount", this.portalList.size());
/* 307 */     int i = 0;
/* 308 */     for (PortalInfo info : this.portalList) {
/*     */       
/* 310 */       tag.func_74782_a("info_" + i, (NBTBase)info.writeToNBT(new NBTTagCompound()));
/* 311 */       i++;
/*     */     } 
/*     */     
/* 314 */     int channelCount = 0;
/* 315 */     for (Map.Entry<String, ArrayList<ChannelInfo>> e : this.channelList.entrySet()) {
/*     */       
/* 317 */       ArrayList<ChannelInfo> channels = e.getValue();
/* 318 */       for (ChannelInfo channel : channels) {
/*     */         
/* 320 */         tag.func_74782_a("channel_" + channelCount, (NBTBase)channel.writeToNBT(new NBTTagCompound()));
/* 321 */         channelCount++;
/*     */       } 
/*     */     } 
/* 324 */     tag.func_74768_a("channelCount", channelCount);
/*     */     
/* 326 */     return tag;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/portal/world/PortalsInWorldSavedData.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */