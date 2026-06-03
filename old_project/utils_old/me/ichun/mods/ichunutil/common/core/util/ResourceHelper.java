/*    */ package me.ichun.mods.ichunutil.common.core.util;
/*    */ 
/*    */ import java.io.File;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ 
/*    */ public class ResourceHelper
/*    */ {
/* 12 */   public static final ResourceLocation texBeaconBeam = new ResourceLocation("textures/entity/beacon_beam.png");
/* 13 */   public static final ResourceLocation texEnderCrystal = new ResourceLocation("textures/entity/endercrystal/endercrystal.png");
/* 14 */   public static final ResourceLocation texPig = new ResourceLocation("textures/entity/pig/pig.png");
/* 15 */   public static final ResourceLocation texTamedWolf = new ResourceLocation("textures/entity/wolf/wolf_tame.png");
/* 16 */   public static final ResourceLocation texWolfCollar = new ResourceLocation("textures/entity/wolf/wolf_collar.png");
/* 17 */   public static final ResourceLocation texZombie = new ResourceLocation("textures/entity/zombie/zombie.png");
/*    */   
/* 19 */   public static final ResourceLocation texFont = new ResourceLocation("textures/font/ascii.png");
/*    */   
/* 21 */   public static final ResourceLocation texGlint = new ResourceLocation("textures/misc/enchanted_item_glint.png");
/*    */   
/* 23 */   public static final ResourceLocation texParticles = new ResourceLocation("textures/particle/particles.png");
/*    */   
/* 25 */   public static final ResourceLocation texGuiInventory = new ResourceLocation("textures/gui/container/inventory.png");
/*    */   
/*    */   private static File fileAssets;
/*    */   
/*    */   private static File fileMods;
/*    */   
/*    */   private static File fileConfig;
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public static void init() {
/* 35 */     fileAssets = new File((Minecraft.func_71410_x()).field_71412_D, "assets");
/* 36 */     fileMods = new File((Minecraft.func_71410_x()).field_71412_D, "mods");
/* 37 */     fileConfig = new File((Minecraft.func_71410_x()).field_71412_D, "config");
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public static File getAssetsFolder() {
/* 48 */     return fileAssets;
/*    */   }
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public static File getModsFolder() {
/* 54 */     return fileMods;
/*    */   }
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public static File getConfigFolder() {
/* 60 */     return fileConfig;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/util/ResourceHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */