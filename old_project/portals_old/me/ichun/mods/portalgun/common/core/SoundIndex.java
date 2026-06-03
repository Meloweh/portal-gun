/*    */ package me.ichun.mods.portalgun.common.core;
/*    */ 
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraft.util.SoundEvent;
/*    */ import net.minecraftforge.registries.IForgeRegistry;
/*    */ import net.minecraftforge.registries.IForgeRegistryEntry;
/*    */ 
/*    */ 
/*    */ public class SoundIndex
/*    */ {
/*    */   public static SoundEvent p_portal_enter;
/*    */   public static SoundEvent p_portal_exit;
/*    */   public static SoundEvent p_portal_fizzle;
/*    */   public static SoundEvent p_portal_invalid_surface;
/*    */   public static SoundEvent p_portal_open_blue;
/*    */   public static SoundEvent p_portal_open_red;
/*    */   public static SoundEvent p_wpn_portal_ambient_lp;
/*    */   public static SoundEvent pg_object_use_failure;
/*    */   public static SoundEvent pg_object_use_lp_loop;
/*    */   public static SoundEvent pg_object_use_lp_start;
/*    */   public static SoundEvent pg_object_use_stop;
/*    */   public static SoundEvent pg_portal_invalid_surface_swt;
/*    */   public static SoundEvent pg_wpn_portal_fizzler_shimmy;
/*    */   public static SoundEvent pg_wpn_portal_gun_fire_blue;
/*    */   public static SoundEvent pg_wpn_portal_gun_fire_red;
/*    */   public static SoundEvent pg_wpn_portalgun_activation;
/*    */   
/*    */   public static void init(IForgeRegistry<SoundEvent> registry) {
/* 29 */     p_portal_enter = register(registry, "portal.portal_enter");
/* 30 */     p_portal_exit = register(registry, "portal.portal_exit");
/* 31 */     p_portal_fizzle = register(registry, "portal.portal_fizzle");
/* 32 */     p_portal_invalid_surface = register(registry, "portal.portal_invalid_surface");
/* 33 */     p_portal_open_blue = register(registry, "portal.portal_open_blue");
/* 34 */     p_portal_open_red = register(registry, "portal.portal_open_red");
/* 35 */     p_wpn_portal_ambient_lp = register(registry, "portal.wpn_portal_ambient_lp");
/*    */     
/* 37 */     pg_object_use_failure = register(registry, "portalgun.object_use_failure");
/* 38 */     pg_object_use_lp_loop = register(registry, "portalgun.object_use_lp_loop");
/* 39 */     pg_object_use_lp_start = register(registry, "portalgun.object_use_lp_start");
/* 40 */     pg_object_use_stop = register(registry, "portalgun.object_use_stop");
/* 41 */     pg_portal_invalid_surface_swt = register(registry, "portalgun.portal_invalid_surface_swt");
/* 42 */     pg_wpn_portal_fizzler_shimmy = register(registry, "portalgun.wpn_portal_fizzler_shimmy");
/* 43 */     pg_wpn_portal_gun_fire_blue = register(registry, "portalgun.wpn_portal_gun_fire_blue");
/* 44 */     pg_wpn_portal_gun_fire_red = register(registry, "portalgun.wpn_portal_gun_fire_red");
/* 45 */     pg_wpn_portalgun_activation = register(registry, "portalgun.wpn_portalgun_activation");
/*    */   }
/*    */ 
/*    */   
/*    */   private static SoundEvent register(IForgeRegistry<SoundEvent> registry, String name) {
/* 50 */     ResourceLocation rs = new ResourceLocation("portalgun", name);
/* 51 */     SoundEvent event = (SoundEvent)(new SoundEvent(rs)).setRegistryName(rs);
/* 52 */     registry.register((IForgeRegistryEntry)event);
/* 53 */     return event;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/core/SoundIndex.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */