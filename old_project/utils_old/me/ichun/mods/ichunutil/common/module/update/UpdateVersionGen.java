/*     */ package me.ichun.mods.ichunutil.common.module.update;
/*     */ 
/*     */ import com.google.common.collect.Ordering;
/*     */ import com.google.gson.Gson;
/*     */ import com.google.gson.GsonBuilder;
/*     */ import java.util.Comparator;
/*     */ import java.util.Map;
/*     */ import java.util.TreeMap;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class UpdateVersionGen
/*     */ {
/*     */   public static void generate() {
/*  15 */     Map<String, Map<String, String>> map = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*     */ 
/*     */ 
/*     */     
/*  19 */     Map<String, String> versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  20 */     map.put("Grinder", versions);
/*  21 */     versions.put("1.12.2", "7.0.0");
/*  22 */     versions.put("1.10.2", "6.0.0");
/*  23 */     versions.put("1.8.0", "5.0.0");
/*  24 */     versions.put("1.7.10", "4.0.0");
/*  25 */     versions.put("1.7", "3.0.0");
/*     */     
/*  27 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  28 */     map.put("BackTools", versions);
/*  29 */     versions.put("1.12.2", "7.0.0");
/*  30 */     versions.put("1.10.2", "6.0.0");
/*  31 */     versions.put("1.8.0", "5.1.0");
/*  32 */     versions.put("1.7.10", "4.0.0");
/*  33 */     versions.put("1.7", "3.0.1");
/*     */     
/*  35 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  36 */     map.put("BeeBarker", versions);
/*  37 */     versions.put("1.12.2", "7.0.0");
/*  38 */     versions.put("1.10.2", "6.0.1");
/*  39 */     versions.put("1.8.0", "5.0.1");
/*     */     
/*  41 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  42 */     map.put("Blocksteps", versions);
/*  43 */     versions.put("1.8.0", "5.0.0");
/*     */     
/*  45 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  46 */     map.put("Doors", versions);
/*  47 */     versions.put("1.7.10", "4.0.1");
/*     */     
/*  49 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  50 */     map.put("Hats", versions);
/*  51 */     versions.put("1.12.2", "7.0.2");
/*  52 */     versions.put("1.10.2", "6.0.0");
/*  53 */     versions.put("1.7.10", "4.0.1");
/*  54 */     versions.put("1.7", "3.0.1");
/*     */     
/*  56 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  57 */     map.put("HatStand", versions);
/*  58 */     versions.put("1.12.2", "7.0.1");
/*  59 */     versions.put("1.10.2", "6.0.0");
/*  60 */     versions.put("1.7.10", "4.0.0");
/*  61 */     versions.put("1.7", "3.0.0");
/*     */     
/*  63 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  64 */     map.put("GeneralLaymansAestheticSpyingScreen", versions);
/*  65 */     versions.put("1.12.2", "7.0.0");
/*     */     
/*  67 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  68 */     map.put("GravityGun", versions);
/*  69 */     versions.put("1.12.2", "7.0.1");
/*  70 */     versions.put("1.10.2", "6.0.1");
/*  71 */     versions.put("1.8.0", "5.0.0");
/*     */     
/*  73 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  74 */     map.put("GuiltTrip", versions);
/*  75 */     versions.put("1.12.2", "7.0.0");
/*  76 */     versions.put("1.10.2", "6.0.0");
/*  77 */     versions.put("1.8.0", "5.0.0");
/*  78 */     versions.put("1.7.10", "4.0.0");
/*     */     
/*  80 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  81 */     map.put("iChunUtil", versions);
/*  82 */     versions.put("1.12.2", "7.2.2");
/*  83 */     versions.put("1.10.2", "6.5.0");
/*  84 */     versions.put("1.8.0", "5.5.0");
/*  85 */     versions.put("1.7.10", "4.2.3");
/*  86 */     versions.put("1.7", "3.3.0");
/*     */     
/*  88 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  89 */     map.put("ItFellFromTheSky", versions);
/*  90 */     versions.put("1.7.10", "4.0.0");
/*  91 */     versions.put("1.7", "3.0.0");
/*     */     
/*  93 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  94 */     map.put("MightyEnderChicken", versions);
/*  95 */     versions.put("1.12.2", "7.3.0");
/*     */     
/*  97 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/*  98 */     map.put("MobAmputation", versions);
/*  99 */     versions.put("1.12.2", "7.0.0");
/* 100 */     versions.put("1.10.2", "6.0.0");
/* 101 */     versions.put("1.8.0", "5.0.0");
/* 102 */     versions.put("1.7.10", "4.0.1");
/* 103 */     versions.put("1.7", "3.0.1");
/*     */     
/* 105 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 106 */     map.put("MobDismemberment", versions);
/* 107 */     versions.put("1.12.2", "7.0.0");
/* 108 */     versions.put("1.10.2", "6.0.0");
/* 109 */     versions.put("1.7.10", "4.0.0");
/* 110 */     versions.put("1.7", "3.0.1");
/*     */     
/* 112 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 113 */     map.put("Morph", versions);
/* 114 */     versions.put("1.12.2", "7.1.3");
/* 115 */     versions.put("1.7.10", "0.9.3");
/* 116 */     versions.put("1.7", "0.8.1");
/*     */     
/* 118 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 119 */     map.put("PiP", versions);
/* 120 */     versions.put("1.12.2", "7.0.0");
/* 121 */     versions.put("1.10.2", "6.0.0");
/* 122 */     versions.put("1.7.10", "4.0.0");
/* 123 */     versions.put("1.7", "3.0.4");
/*     */     
/* 125 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 126 */     map.put("Photoreal", versions);
/* 127 */     versions.put("1.8.0", "5.0.0");
/* 128 */     versions.put("1.7.10", "4.0.0");
/* 129 */     versions.put("1.7", "3.0.0");
/*     */     
/* 131 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 132 */     map.put("PortalGun", versions);
/* 133 */     versions.put("1.12.2", "7.1.0");
/* 134 */     versions.put("1.10.2", "6.0.1");
/*     */     
/* 136 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 137 */     map.put("Shatter", versions);
/* 138 */     versions.put("1.12.2", "7.0.1");
/* 139 */     versions.put("1.8.0", "5.0.0");
/* 140 */     versions.put("1.7.10", "4.0.0");
/* 141 */     versions.put("1.7", "3.0.0");
/*     */     
/* 143 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 144 */     map.put("Streak", versions);
/* 145 */     versions.put("1.12.2", "7.0.0");
/* 146 */     versions.put("1.10.2", "6.0.0");
/* 147 */     versions.put("1.8.0", "5.0.1");
/* 148 */     versions.put("1.7.10", "4.0.0");
/* 149 */     versions.put("1.7", "3.0.0");
/*     */     
/* 151 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 152 */     map.put("Sync", versions);
/* 153 */     versions.put("1.12.2", "7.1.0");
/* 154 */     versions.put("1.10.2", "6.0.0");
/* 155 */     versions.put("1.7.10", "4.0.1");
/* 156 */     versions.put("1.7", "3.0.1");
/*     */     
/* 158 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 159 */     map.put("Tabula", versions);
/* 160 */     versions.put("1.12.2", "7.0.1");
/* 161 */     versions.put("1.10.2", "6.0.0");
/* 162 */     versions.put("1.8.0", "5.1.0");
/* 163 */     versions.put("1.7.10", "4.1.1");
/*     */     
/* 165 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 166 */     map.put("Torched", versions);
/* 167 */     versions.put("1.12.2", "7.0.0");
/* 168 */     versions.put("1.10.2", "6.0.1");
/* 169 */     versions.put("1.8.0", "5.0.0");
/* 170 */     versions.put("1.7.10", "4.0.0");
/* 171 */     versions.put("1.7", "3.0.1");
/*     */     
/* 173 */     versions = new TreeMap<>((Comparator<? super String>)Ordering.natural());
/* 174 */     map.put("TrailMix", versions);
/* 175 */     versions.put("1.12.2", "7.0.0");
/* 176 */     versions.put("1.10.2", "6.0.1");
/* 177 */     versions.put("1.8.0", "5.0.0");
/* 178 */     versions.put("1.7.10", "4.0.0");
/* 179 */     versions.put("1.7", "3.0.2");
/*     */     
/* 181 */     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
/* 182 */     String jsonOutput = "\n" + gson.toJson(map);
/*     */     
/* 184 */     System.out.println(jsonOutput);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/update/UpdateVersionGen.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */