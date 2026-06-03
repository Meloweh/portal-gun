/*     */ package me.ichun.mods.portalgun.client.core;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import me.ichun.mods.ichunutil.client.keybind.KeyEvent;
/*     */ import me.ichun.mods.ichunutil.client.model.item.IModelBase;
/*     */ import me.ichun.mods.ichunutil.client.model.item.ModelBaseWrapper;
/*     */ import me.ichun.mods.ichunutil.client.model.item.ModelEmpty;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.client.render.ItemRenderPortalGun;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.packet.PacketKeyEvent;
/*     */ import me.ichun.mods.portalgun.common.packet.PacketRequestPortalChannelIndicator;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelInfo;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.ScaledResolution;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.block.model.ModelResourceLocation;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraftforge.client.event.EntityViewRenderEvent;
/*     */ import net.minecraftforge.client.event.ModelBakeEvent;
/*     */ import net.minecraftforge.client.event.ModelRegistryEvent;
/*     */ import net.minecraftforge.client.event.RenderHandEvent;
/*     */ import net.minecraftforge.client.model.ModelLoader;
/*     */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*     */ import net.minecraftforge.fml.common.gameevent.TickEvent;
/*     */ import net.minecraftforge.fml.common.network.FMLNetworkEvent;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ public class EventHandlerClient
/*     */ {
/*  41 */   public final ResourceLocation texEmptyL = new ResourceLocation("portalgun", "textures/overlay/lempty.png");
/*  42 */   public final ResourceLocation texEmptyR = new ResourceLocation("portalgun", "textures/overlay/rempty.png");
/*  43 */   public final ResourceLocation texFullL = new ResourceLocation("portalgun", "textures/overlay/lfull.png");
/*  44 */   public final ResourceLocation texFullR = new ResourceLocation("portalgun", "textures/overlay/rfull.png");
/*     */   
/*  46 */   public HashMap<String, HashMap<String, ChannelIndicator>> portalChannels = new HashMap<>();
/*     */   
/*  48 */   public ArrayList<ChannelIndicator> requestedChannels = new ArrayList<>();
/*     */   
/*  50 */   public int lastCurrentItem = -1;
/*  51 */   public ItemStack lastPortalGun = ItemStack.field_190927_a;
/*     */   
/*     */   public boolean zoom;
/*     */   
/*  55 */   public int zoomCounter = -1;
/*  56 */   public float zoomOriFov = -1.0F;
/*  57 */   public float zoomOriMouse = -1.0F;
/*     */   
/*     */   public boolean handHack;
/*     */   
/*     */   public boolean holdingResetKey;
/*     */   
/*     */   public boolean hasResetPortal;
/*     */   
/*     */   public int firingTime;
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onModelRegistry(ModelRegistryEvent event) {
/*  70 */     ModelLoader.setCustomModelResourceLocation(PortalGun.itemEnderPearlDust, 0, new ModelResourceLocation("portalgun:item_dust_ender_pearl", "inventory"));
/*  71 */     ModelLoader.setCustomModelResourceLocation(PortalGun.itemMiniatureBlackHole, 0, new ModelResourceLocation("portalgun:item_miniature_black_hole", "inventory"));
/*  72 */     ModelLoader.setCustomModelResourceLocation(PortalGun.itemPortalGun, 0, new ModelResourceLocation("portalgun:item_portalgun", "inventory"));
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onModelBake(ModelBakeEvent event) {
/*  78 */     event.getModelRegistry().func_82595_a(new ModelResourceLocation("portalgun:item_portalgun", "inventory"), (new ModelBaseWrapper((IModelBase)new ItemRenderPortalGun())).setItemDualHanded());
/*  79 */     event.getModelRegistry().func_82595_a(new ModelResourceLocation("portalgun:block_portal", "master=true"), ModelEmpty.INSTANCE);
/*  80 */     event.getModelRegistry().func_82595_a(new ModelResourceLocation("portalgun:block_portal", "master=false"), ModelEmpty.INSTANCE);
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onKeyEvent(KeyEvent event) {
/*  86 */     Minecraft mc = Minecraft.func_71410_x();
/*  87 */     if (mc.field_71439_g != null && mc.field_71462_r == null && !iChunUtil.eventHandlerClient.hasScreen) {
/*     */       
/*  89 */       ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.field_71439_g);
/*  90 */       boolean isHoldingPortalGun = (is.func_77973_b() == PortalGun.itemPortalGun);
/*  91 */       if (event.keyBind.isPressed()) {
/*     */         
/*  93 */         if (event.keyBind.equals(PortalGun.config.keyZoom)) {
/*     */           
/*  95 */           if (!isHoldingPortalGun && this.lastCurrentItem >= 0 && this.lastCurrentItem < 9 && this.lastPortalGun != null && this.lastPortalGun.func_77973_b() == PortalGun.itemPortalGun && (ItemStack.func_77989_b((ItemStack)mc.field_71439_g.field_71071_by.field_70462_a.get(this.lastCurrentItem), this.lastPortalGun) || ItemStack.func_77989_b((ItemStack)mc.field_71439_g.field_71071_by.field_184439_c.get(0), this.lastPortalGun))) {
/*     */             
/*  97 */             mc.field_71439_g.field_71071_by.field_70461_c = this.lastCurrentItem;
/*  98 */             isHoldingPortalGun = true;
/*     */           } 
/* 100 */           if (isHoldingPortalGun) {
/*     */             
/* 102 */             this.zoom = !this.zoom;
/* 103 */             if (this.zoom && this.zoomOriFov == -1.0F)
/*     */             {
/* 105 */               this.zoomOriFov = mc.field_71474_y.field_74334_X;
/* 106 */               this.zoomOriMouse = mc.field_71474_y.field_74341_c;
/*     */             }
/*     */           
/*     */           } 
/* 110 */         } else if (event.keyBind.equals(PortalGun.config.keyReset)) {
/*     */           
/* 112 */           this.holdingResetKey = isHoldingPortalGun;
/*     */         }
/* 114 */         else if (event.keyBind.equals(PortalGun.config.keyGrab)) {
/*     */           
/* 116 */           if (isHoldingPortalGun)
/*     */           {
/* 118 */             iChunUtil.proxy.nudgeHand(-15.0F);
/*     */           }
/* 120 */           PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(5));
/*     */         }
/* 122 */         else if (isHoldingPortalGun) {
/*     */           
/* 124 */           if (event.keyBind.keyIndex == mc.field_71474_y.field_74312_F.func_151463_i()) {
/*     */             
/* 126 */             if (this.holdingResetKey)
/*     */             {
/* 128 */               this.hasResetPortal = true;
/* 129 */               PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(1));
/* 130 */               iChunUtil.proxy.nudgeHand(-15.0F);
/*     */             }
/*     */             else
/*     */             {
/* 134 */               this.firingTime = 0;
/* 135 */               PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(3));
/* 136 */               iChunUtil.proxy.nudgeHand(50.0F);
/*     */             }
/*     */           
/* 139 */           } else if (event.keyBind.keyIndex == mc.field_71474_y.field_74313_G.func_151463_i()) {
/*     */             
/* 141 */             if (this.holdingResetKey)
/*     */             {
/* 143 */               this.hasResetPortal = true;
/* 144 */               PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(2));
/* 145 */               iChunUtil.proxy.nudgeHand(-15.0F);
/*     */             }
/*     */             else
/*     */             {
/* 149 */               this.firingTime = 0;
/* 150 */               PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(4));
/* 151 */               iChunUtil.proxy.nudgeHand(50.0F);
/*     */             }
/*     */           
/*     */           } 
/*     */         } 
/* 156 */       } else if (event.keyBind.equals(PortalGun.config.keyReset) && isHoldingPortalGun) {
/*     */         
/* 158 */         if (this.holdingResetKey && !this.hasResetPortal) {
/*     */           
/* 160 */           PortalGun.channel.sendToServer((AbstractPacket)new PacketKeyEvent(0));
/* 161 */           iChunUtil.proxy.nudgeHand(-15.0F);
/*     */         } 
/* 163 */         this.holdingResetKey = false;
/* 164 */         this.hasResetPortal = false;
/*     */       } 
/*     */     } 
/*     */   }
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onRenderTick(TickEvent.RenderTickEvent event) {
/* 245 */     Minecraft mc = Minecraft.func_71410_x();
/* 246 */     if (event.phase == TickEvent.Phase.START) {
/*     */       
/* 248 */       if (this.zoomCounter > -1)
/*     */       {
/* 250 */         if (this.zoom)
/*     */         {
/* 252 */           mc.field_71474_y.field_74334_X = this.zoomOriFov * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.func_76131_a((this.zoomCounter + event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
/* 253 */           mc.field_71474_y.field_74341_c = this.zoomOriMouse * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.func_76131_a((this.zoomCounter + event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
/*     */         }
/*     */         else
/*     */         {
/* 257 */           if (this.zoomCounter == 0) {
/*     */             
/* 259 */             mc.field_71474_y.field_74334_X = this.zoomOriFov;
/* 260 */             mc.field_71474_y.field_74341_c = this.zoomOriMouse;
/*     */           }
/*     */           else {
/*     */             
/* 264 */             mc.field_71474_y.field_74334_X = this.zoomOriFov * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.func_76131_a((this.zoomCounter - event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
/* 265 */             mc.field_71474_y.field_74341_c = this.zoomOriMouse * (0.1F + 0.9F * (1.0F - (float)Math.sin(Math.toRadians((90.0F * MathHelper.func_76131_a((this.zoomCounter - event.renderTickTime) / 5.0F, 0.0F, 1.0F))))));
/*     */           } 
/* 267 */           mc.field_71438_f.field_174994_L -= 10.0D;
/*     */         
/*     */         }
/*     */       
/*     */       }
/*     */     }
/* 273 */     else if (mc.field_71439_g != null && mc.field_71462_r == null && PortalGun.config.portalgunIndicatorSize > 0 && !mc.field_71474_y.field_74319_N) {
/*     */       
/* 275 */       ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.field_71439_g);
/* 276 */       boolean isHoldingPortalGun = (is.func_77973_b() == PortalGun.itemPortalGun);
/* 277 */       if (isHoldingPortalGun && is.func_77978_p() != null && !GrabHandler.hasHandlerType((EntityLivingBase)mc.field_71439_g, Side.CLIENT, null)) {
/*     */         
/* 279 */         NBTTagCompound tag = is.func_77978_p();
/* 280 */         ChannelIndicator indicator = getPortalChannelIndicator(tag.func_74779_i("uuid"), tag.func_74779_i("channelName"), (mc.field_71439_g.func_130014_f_()).field_73011_w.getDimension());
/* 281 */         if (indicator.info.colourA != -1) {
/*     */           
/* 283 */           GlStateManager.func_179147_l();
/* 284 */           GlStateManager.func_179112_b(770, 771);
/* 285 */           GlStateManager.func_179092_a(516, 0.005F);
/* 286 */           ScaledResolution reso = new ScaledResolution(mc);
/* 287 */           double width = reso.func_78327_c();
/* 288 */           double height = reso.func_78324_d();
/* 289 */           double size = Math.min(width, height) * PortalGun.config.portalgunIndicatorSize / 100.0D;
/* 290 */           double posX = (width + (5 * PortalGun.config.portalgunIndicatorSize) / 100.0D - size) / 2.0D;
/* 291 */           double posY = (height + (5 * PortalGun.config.portalgunIndicatorSize) / 100.0D - size) / 2.0D;
/* 292 */           RendererHelper.setColorFromInt(indicator.info.colourA);
/* 293 */           RendererHelper.drawTextureOnScreen(indicator.portalAAvailable ? this.texFullL : this.texEmptyL, posX, indicator.portalAAvailable ? (posY - 0.5D) : posY, size, size, 0.0D);
/* 294 */           RendererHelper.setColorFromInt(indicator.info.colourB);
/* 295 */           RendererHelper.drawTextureOnScreen(indicator.portalBAvailable ? this.texFullR : this.texEmptyR, posX, posY, size, size, 0.0D);
/* 296 */           RendererHelper.setColorFromInt(16777215);
/* 297 */           GlStateManager.func_179092_a(516, 0.1F);
/* 298 */           GlStateManager.func_179084_k();
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClientTick(TickEvent.ClientTickEvent event) {
/* 308 */     if (event.phase == TickEvent.Phase.END) {
/*     */       
/* 310 */       Minecraft mc = Minecraft.func_71410_x();
/* 311 */       if (mc.field_71439_g != null) {
/*     */         
/* 313 */         ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.field_71439_g);
/* 314 */         boolean isHoldingPortalGun = (is.func_77973_b() == PortalGun.itemPortalGun);
/* 315 */         if (this.zoom) {
/*     */           
/* 317 */           if (this.zoomCounter < 5 && !mc.func_147113_T())
/*     */           {
/* 319 */             this.zoomCounter++;
/*     */           }
/* 321 */           if (!isHoldingPortalGun)
/*     */           {
/* 323 */             this.zoom = false;
/* 324 */             this.zoomCounter--;
/*     */           
/*     */           }
/*     */         
/*     */         }
/* 329 */         else if (this.zoomCounter > -1) {
/*     */           
/* 331 */           this.zoomCounter--;
/* 332 */           if (this.zoomCounter == -1) {
/*     */             
/* 334 */             this.zoomOriFov = -1.0F;
/* 335 */             this.zoomOriMouse = -1.0F;
/*     */           } 
/*     */         } 
/*     */         
/* 339 */         this.lastCurrentItem = mc.field_71439_g.field_71071_by.field_70461_c;
/* 340 */         this.lastPortalGun = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.field_71439_g);
/* 341 */         this.firingTime++;
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
/* 349 */     Minecraft.func_71410_x().func_152344_a(this::disconnectFromServer);
/*     */   }
/*     */ 
/*     */   
/*     */   public void disconnectFromServer() {
/* 354 */     this.portalChannels.clear();
/* 355 */     this.requestedChannels.clear();
/* 356 */     this.lastCurrentItem = -1;
/* 357 */     this.lastPortalGun = null;
/* 358 */     this.zoom = false;
/* 359 */     this.zoomCounter = -1;
/* 360 */     if (this.zoomOriFov > 0.0F) {
/*     */       
/* 362 */       (Minecraft.func_71410_x()).field_71474_y.field_74334_X = this.zoomOriFov;
/* 363 */       (Minecraft.func_71410_x()).field_71474_y.field_74341_c = this.zoomOriMouse;
/*     */     } 
/* 365 */     this.zoomOriFov = -1.0F;
/* 366 */     this.zoomOriMouse = -1.0F;
/* 367 */     this.holdingResetKey = false;
/* 368 */     this.hasResetPortal = false;
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onHandRender(RenderHandEvent event) {
/* 374 */     Minecraft mc = Minecraft.func_71410_x();
/* 375 */     ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)mc.field_71439_g);
/* 376 */     boolean isHoldingPortalGun = (is.func_77973_b() == PortalGun.itemPortalGun);
/* 377 */     if (isHoldingPortalGun && this.zoomCounter >= 0)
/*     */     {
/* 379 */       this.handHack = true;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onFovModifierEvent(EntityViewRenderEvent.FOVModifier event) {
/* 386 */     if (this.handHack && event.getFOV() == 70.0F) {
/*     */       
/* 388 */       this.handHack = false;
/* 389 */       event.setFOV((Minecraft.func_71410_x()).field_71474_y.field_74334_X);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public ChannelIndicator getPortalChannelIndicator(String uuid, String channel, int dimension) {
/* 395 */     boolean request = false;
/* 396 */     HashMap<String, ChannelIndicator> channels = this.portalChannels.get(uuid);
/* 397 */     if (channels == null) {
/*     */       
/* 399 */       request = true;
/* 400 */       channels = new HashMap<>();
/* 401 */       this.portalChannels.put(uuid, channels);
/*     */     } 
/* 403 */     ChannelIndicator indicator = channels.get(channel);
/* 404 */     if (indicator == null) {
/*     */       
/* 406 */       request = true;
/* 407 */       indicator = new ChannelIndicator(new ChannelInfo(uuid, channel), dimension);
/* 408 */       channels.put(channel, indicator);
/*     */     } 
/* 410 */     if (request && !this.requestedChannels.contains(indicator)) {
/*     */       
/* 412 */       this.requestedChannels.add(indicator);
/* 413 */       PortalGun.channel.sendToServer((AbstractPacket)new PacketRequestPortalChannelIndicator(uuid, channel, dimension));
/*     */     } 
/* 415 */     return indicator;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/core/EventHandlerClient.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */