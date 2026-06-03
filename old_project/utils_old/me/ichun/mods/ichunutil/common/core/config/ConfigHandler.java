/*    */ package me.ichun.mods.ichunutil.common.core.config;
/*    */ 
/*    */ import com.google.common.collect.Ordering;
/*    */ import java.util.Comparator;
/*    */ import java.util.TreeSet;
/*    */ import net.minecraftforge.common.config.Configuration;
/*    */ 
/*    */ public class ConfigHandler
/*    */ {
/* 10 */   public static TreeSet<ConfigBase> configs = new TreeSet<>((Comparator<? super ConfigBase>)Ordering.natural());
/*    */   
/*    */   public static Configuration configKeybind;
/*    */ 
/*    */   
/*    */   public static <T extends ConfigBase> T registerConfig(T config) {
/* 16 */     configs.add((ConfigBase)config);
/* 17 */     config.read();
/* 18 */     config.storeSession();
/* 19 */     return config;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/config/ConfigHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */