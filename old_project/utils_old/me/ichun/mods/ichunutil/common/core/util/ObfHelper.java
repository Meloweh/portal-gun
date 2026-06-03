/*     */ package me.ichun.mods.ichunutil.common.core.util;
/*     */ 
/*     */ import java.lang.reflect.Field;
/*     */ import java.lang.reflect.Method;
/*     */ import javax.annotation.Nullable;
/*     */ import me.ichun.mods.ichunutil.common.block.BlockCompactPorkchop;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.client.renderer.entity.Render;
/*     */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ObfHelper
/*     */ {
/*     */   private static final String OBF_VERSION = "1.12.2";
/*     */   private static boolean isObfuscated;
/*  23 */   public static final String[] gameProfile = new String[] { "field_146106_i", "gameProfile" };
/*  24 */   public static final String[] mainModel = new String[] { "field_77045_g", "mainModel" };
/*  25 */   public static final String[] resourceDomain = new String[] { "field_110626_a", "namespace" };
/*  26 */   public static final String[] resourcePath = new String[] { "field_110625_b", "path" };
/*     */ 
/*     */   
/*     */   public static final String getHurtSoundObf = "func_184601_bQ";
/*     */   
/*     */   public static final String getHurtSoundDeobf = "getHurtSound";
/*     */   
/*     */   public static final String getDeathSoundObf = "func_188593_c";
/*     */   
/*     */   public static final String getDeathSoundDeobf = "getDeathSound";
/*     */   
/*     */   public static final String setSizeObf = "func_70105_a";
/*     */   
/*     */   public static final String setSizeDeobf = "setSize";
/*     */   
/*     */   public static final String preRenderCallbackObf = "func_77041_b";
/*     */   
/*     */   public static final String preRenderCallbackDeobf = "preRenderCallback";
/*     */   
/*     */   public static final String getEntityTextureObf = "func_110775_a";
/*     */   
/*     */   public static final String getEntityTextureDeobf = "getEntityTexture";
/*     */ 
/*     */   
/*     */   public static void obfWarning() {
/*  51 */     iChunUtil.LOGGER.warn("Error with some obfuscation!");
/*     */   }
/*     */ 
/*     */   
/*     */   public static void detectObfuscation() {
/*  56 */     isObfuscated = true;
/*     */     
/*     */     try {
/*  59 */       Field[] fields = Class.forName("net.minecraft.item.ItemBlock").getDeclaredFields();
/*  60 */       for (Field f : fields) {
/*     */         
/*  62 */         f.setAccessible(true);
/*  63 */         if (f.getName().equalsIgnoreCase("block")) {
/*     */           
/*  65 */           isObfuscated = false;
/*  66 */           if (!"1.12.2".equals("1.12.2")) {
/*     */             
/*  68 */             iChunUtil.LOGGER.warn("ObfHelper strings are not updated!");
/*  69 */             throw new RuntimeException("Bad iChun! Update obfuscation strings!");
/*     */           } 
/*     */           
/*     */           return;
/*     */         } 
/*     */       } 
/*  75 */       BlockCompactPorkchop.class.getDeclaredMethod("func_149722_s", new Class[0]);
/*     */     }
/*  77 */     catch (NoSuchMethodException e) {
/*     */       
/*  79 */       throw new RuntimeException("You're running the deobf version of iChunUtil in an obfuscated environment! Don't do this!");
/*     */     }
/*  81 */     catch (Exception exception) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean obfuscated() {
/*  88 */     return isObfuscated;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public static <T extends RenderLivingBase<V>, V extends EntityLivingBase> void invokePreRenderCallback(T rend, Class<RenderLivingBase> clz, V ent, float rendTick) {
/*     */     try {
/*  96 */       Method m = clz.getDeclaredMethod(isObfuscated ? "func_77041_b" : "preRenderCallback", new Class[] { EntityLivingBase.class, float.class });
/*  97 */       m.setAccessible(true);
/*  98 */       m.invoke(rend, new Object[] { ent, Float.valueOf(rendTick) });
/*     */     }
/* 100 */     catch (NoSuchMethodException e) {
/*     */       
/* 102 */       if (clz != RenderLivingBase.class)
/*     */       {
/* 104 */         invokePreRenderCallback(rend, clz.getSuperclass(), ent, rendTick);
/*     */       }
/*     */     }
/* 107 */     catch (Exception e) {
/*     */       
/* 109 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   @Nullable
/*     */   public static <T extends Render<V>, V extends Entity> ResourceLocation getEntityTexture(T rend, Class<Render> clz, V ent) {
/*     */     try {
/* 119 */       Method m = clz.getDeclaredMethod(isObfuscated ? "func_110775_a" : "getEntityTexture", new Class[] { Entity.class });
/* 120 */       m.setAccessible(true);
/* 121 */       return (ResourceLocation)m.invoke(rend, new Object[] { ent });
/*     */     }
/* 123 */     catch (NoSuchMethodException e) {
/*     */       
/* 125 */       if (clz != Render.class)
/*     */       {
/* 127 */         return getEntityTexture(rend, clz.getSuperclass(), ent);
/*     */       }
/*     */     }
/* 130 */     catch (Exception e) {
/*     */       
/* 132 */       e.printStackTrace();
/*     */     } 
/* 134 */     return null;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/util/ObfHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */