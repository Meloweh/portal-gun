/*    */ package me.ichun.mods.portalgun.common.core;
/*    */ 
/*    */ import java.io.File;
/*    */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*    */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*    */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*    */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntBool;
/*    */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntMinMax;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ public class Config
/*    */   extends ConfigBase
/*    */ {
/*    */   @ConfigProp(category = "portalgun")
/*    */   @IntMinMax(min = 0)
/* 16 */   public int entityGrabWeightBase = 100;
/*    */   
/*    */   @ConfigProp(category = "portalgun", useSession = true)
/*    */   @IntMinMax(min = 1)
/* 20 */   public int maxShootDistance = 10000;
/*    */   
/*    */   @ConfigProp(category = "portalgun", useSession = true)
/*    */   @IntBool
/* 24 */   public int canFireThroughGlass = 0;
/*    */   
/*    */   @ConfigProp(category = "portalgun", useSession = true)
/*    */   @IntBool
/* 28 */   public int canFireThroughLiquid = 0;
/*    */   
/*    */   @ConfigProp(category = "portalgun")
/*    */   @IntBool
/* 32 */   public int canPortalsResizeWhenCreated = 1;
/*    */   
/*    */   @ConfigProp(category = "portalgun", changeable = false)
/*    */   @IntBool
/* 36 */   public int canPortalProjectilesChunkload = 1;
/*    */   
/*    */   @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/*    */   @IntBool
/* 40 */   public int equipItemSound = 1;
/*    */   
/*    */   @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/*    */   @IntMinMax(min = 0, max = 100)
/* 44 */   public int portalgunIndicatorSize = 30;
/*    */   
/*    */   @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/*    */   @IntBool
/* 48 */   public int seeThroughPortals = 1;
/*    */   
/*    */   @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/*    */   @IntBool
/* 52 */   public int fancyPortals = 1;
/*    */ 
/*    */   
/*    */   @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/* 56 */   public KeyBind keyGrab = new KeyBind(34);
/*    */   
/*    */   @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/* 59 */   public KeyBind keyReset = new KeyBind(19);
/*    */   
/*    */   @ConfigProp(category = "clientOnly", side = Side.CLIENT)
/* 62 */   public KeyBind keyZoom = new KeyBind(-98);
/*    */ 
/*    */ 
/*    */   
/*    */   public Config(File file) {
/* 67 */     super(file);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String getModId() {
/* 73 */     return "PortalGun".toLowerCase();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String getModName() {
/* 79 */     return "PortalGun";
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/core/Config.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */