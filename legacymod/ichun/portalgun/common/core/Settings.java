/*     */ package portalgun.common.core;
/*     */ 
/*     */ import dj;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.File;
/*     */ import java.io.IOException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Calendar;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import md;
/*     */ import net.minecraftforge.common.Configuration;
/*     */ import net.minecraftforge.common.Property;
/*     */ import portalgun.common.PortalGun;
/*     */ import uk;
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
/*     */ public class Settings
/*     */ {
/*  30 */   public static Map map = new HashMap<Object, Object>();
/*     */   
/*  32 */   public static Map mapInfo = new HashMap<Object, Object>();
/*     */   
/*  34 */   public static Map modBlockIds = new HashMap<Object, Object>();
/*  35 */   public static Map grabBlockIds = new HashMap<Object, Object>();
/*  36 */   public static Map portalBlockIds = new HashMap<Object, Object>();
/*     */   
/*     */   public static String[] clientOnly;
/*     */   
/*     */   public static String[] settingsGlobal;
/*     */   public static String[] settingsMap;
/*  42 */   public static List turretExceptions = new ArrayList();
/*     */ 
/*     */   
/*     */   public static void setInt(String s, int i) {
/*  46 */     map.put(s, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public static void setBlockIdsToMap(Map<Integer, int[]> map, String s, boolean clear) {
/*  51 */     if (clear)
/*     */     {
/*  53 */       map.clear();
/*     */     }
/*  55 */     if (s.equalsIgnoreCase("")) {
/*     */       return;
/*     */     }
/*     */     
/*  59 */     String[] split = s.split(", *");
/*  60 */     if (split.length > 0 && !split[0].equalsIgnoreCase("")) {
/*     */       
/*  62 */       int[] list = new int[split.length];
/*  63 */       for (int i1 = 0; i1 < split.length; i1++) {
/*     */         
/*  65 */         String[] split1 = split[i1].split(": *");
/*  66 */         if (split1.length > 0 && !split1[0].equalsIgnoreCase(""))
/*     */         {
/*  68 */           if (split1.length == 1) {
/*     */             
/*     */             try
/*     */             {
/*  72 */               if (Integer.parseInt(split1[0].trim()) != 0)
/*     */               {
/*  74 */                 map.put(Integer.valueOf(Integer.parseInt(split1[0].trim())), new int[] { -1 });
/*     */               }
/*     */             }
/*  77 */             catch (NumberFormatException e1)
/*     */             {
/*  79 */               e1.printStackTrace();
/*     */             
/*     */             }
/*     */           
/*     */           }
/*  84 */           else if (split1[1].equalsIgnoreCase("null")) {
/*     */             
/*     */             try
/*     */             {
/*  88 */               if (Integer.parseInt(split1[0].trim()) != 0)
/*     */               {
/*  90 */                 map.remove(Integer.valueOf(Integer.parseInt(split1[0].trim())));
/*     */               }
/*     */             }
/*  93 */             catch (NumberFormatException e1)
/*     */             {
/*  95 */               e1.printStackTrace();
/*     */             }
/*     */           
/*     */           } else {
/*     */             
/* 100 */             int[] list1 = new int[split1.length - 1];
/* 101 */             for (int j = 1; j < split1.length; j++) {
/*     */ 
/*     */               
/*     */               try {
/* 105 */                 list1[j - 1] = Integer.parseInt(split1[j].trim());
/*     */               }
/* 107 */               catch (NumberFormatException e1) {
/*     */                 
/* 109 */                 e1.printStackTrace();
/*     */               } 
/*     */             } 
/*     */             
/*     */             try {
/* 114 */               map.put(Integer.valueOf(Integer.parseInt(split1[0].trim())), list1);
/*     */             }
/* 116 */             catch (NumberFormatException e1) {
/*     */               
/* 118 */               e1.printStackTrace();
/*     */             } 
/*     */           } 
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void setTurretExceptions(String s1) {
/* 129 */     turretExceptions.clear();
/* 130 */     String[] split = s1.split(", *");
/* 131 */     if (split.length > 0 && !split[0].equalsIgnoreCase(""))
/*     */     {
/* 133 */       for (int i = 0; i < split.length; i++) {
/*     */ 
/*     */         
/*     */         try {
/* 137 */           if (!turretExceptions.contains(Class.forName(split[i])))
/*     */           {
/* 139 */             turretExceptions.add(Class.forName(split[i]));
/* 140 */             PortalGun.console("Added " + split[i] + " to turret exceptions.");
/*     */           }
/*     */         
/* 143 */         } catch (Exception e) {
/*     */           
/* 145 */           PortalGun.console("Failed to add " + split[i] + " to turret exceptions.");
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static void setDisabledModParts(String s) {
/* 153 */     String[] split = s.split(", *");
/* 154 */     if (split.length > 0 && !split[0].equalsIgnoreCase("")) {
/*     */       
/* 156 */       int[] list = new int[split.length];
/* 157 */       for (int i1 = 0; i1 < split.length; i1++) {
/*     */ 
/*     */         
/*     */         try {
/* 161 */           list[i1] = Integer.parseInt(split[i1].trim());
/*     */         }
/* 163 */         catch (NumberFormatException e1) {
/*     */           
/* 165 */           PortalGun.console("Error parsing disabled mod part: " + split[i1], true);
/* 166 */           e1.printStackTrace();
/* 167 */           list[i1] = 0;
/*     */         } 
/*     */       } 
/* 170 */       map.put("modPartsDisabled", list);
/*     */     }
/*     */     else {
/*     */       
/* 174 */       map.put("modPartsDisabled", new int[] { -1 });
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static int getSettings(String s) {
/*     */     try {
/* 182 */       return Integer.parseInt(map.get(s.trim()).toString());
/*     */     }
/* 184 */     catch (NumberFormatException e) {
/*     */       
/* 186 */       PortalGun.console("Failed to read settings [NaN]: " + s);
/* 187 */       return -2;
/*     */     }
/* 189 */     catch (NullPointerException e) {
/*     */       
/* 191 */       PortalGun.console("Failed to read settings [Null]: " + s);
/* 192 */       return -2;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static int[] getSettingsInt(String s) {
/*     */     try {
/* 200 */       int[] setting = (int[])map.get(s);
/* 201 */       if (setting == null) {
/*     */         
/* 203 */         PortalGun.console("Failed to read settings: " + s);
/* 204 */         setting = new int[0];
/*     */       } 
/* 206 */       return setting;
/*     */     }
/* 208 */     catch (NullPointerException e) {
/*     */       
/* 210 */       PortalGun.console("Failed to read settings: " + s);
/* 211 */       int[] empty = new int[0];
/* 212 */       return empty;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static int[] getBlockMetaInMap(Map map, int i) {
/* 218 */     return (int[])map.get(Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isModPartEnabled(int i1) {
/* 223 */     int[] list1 = getSettingsInt("modPartsDisabled");
/* 224 */     for (int i = 0; i < list1.length; i++) {
/*     */       
/* 226 */       if (list1[i] == i1 && i1 != -1)
/*     */       {
/* 228 */         return false;
/*     */       }
/*     */     } 
/* 231 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isEntityTurretException(md ent) {
/* 236 */     for (int i = 0; i < turretExceptions.size(); i++) {
/*     */       
/* 238 */       if (((Class)turretExceptions.get(i)).isInstance(ent))
/*     */       {
/* 240 */         return true;
/*     */       }
/*     */     } 
/* 243 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static String intArrayToString(int[] list) {
/* 248 */     StringBuilder sb = new StringBuilder();
/* 249 */     for (int i1 = 0; i1 < list.length; i1++) {
/*     */       
/* 251 */       sb.append(list[i1]);
/* 252 */       if (i1 != list.length - 1)
/*     */       {
/* 254 */         sb.append(", ");
/*     */       }
/*     */     } 
/* 257 */     return sb.toString();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static String getSettingsInfo(String s) {
/*     */     try {
/* 264 */       return ((String)mapInfo.get(s)).trim();
/*     */     }
/* 266 */     catch (NullPointerException e) {
/*     */       
/* 268 */       PortalGun.console("Settings has no info mapped: " + s);
/* 269 */       return "";
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getTurretExceptionsString() {
/* 275 */     StringBuilder sb = new StringBuilder();
/* 276 */     for (int i = 0; i < turretExceptions.size(); i++) {
/*     */       
/* 278 */       sb.append(((Class)turretExceptions.get(i)).getName());
/* 279 */       if (i < turretExceptions.size() - 1)
/*     */       {
/* 281 */         sb.append(", ");
/*     */       }
/*     */     } 
/* 284 */     return sb.toString();
/*     */   }
/*     */ 
/*     */   
/*     */   public static String mapToString(Map map) {
/* 289 */     StringBuilder sb = new StringBuilder();
/* 290 */     if (!map.isEmpty()) {
/*     */       
/* 292 */       for (Map.Entry e : map.entrySet())
/*     */       {
/* 294 */         if (!sb.toString().equalsIgnoreCase(""))
/*     */         {
/* 296 */           sb.append(", ");
/*     */         }
/* 298 */         sb.append(e.getKey());
/* 299 */         int[] metaList = (int[])e.getValue();
/* 300 */         if (metaList.length != 0 && metaList[0] == -1) {
/*     */           continue;
/*     */         }
/*     */         
/* 304 */         for (int j = 0; j < metaList.length; j++)
/*     */         {
/* 306 */           sb.append(": ").append(metaList[j]);
/*     */         }
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 312 */       sb.append(0);
/*     */     } 
/* 314 */     return sb.toString();
/*     */   }
/*     */ 
/*     */   
/*     */   public static dj getWorldPropsAsPacket() {
/* 319 */     ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/* 320 */     DataOutputStream stream = new DataOutputStream(bytes);
/*     */     
/*     */     try {
/* 323 */       stream.writeByte(0);
/* 324 */       for (int i = 0; i < settingsMap.length; i++)
/*     */       {
/* 326 */         stream.writeInt(getSettings(settingsMap[i]));
/*     */       }
/* 328 */       stream.writeUTF(mapToString(grabBlockIds));
/* 329 */       stream.writeUTF(mapToString(portalBlockIds));
/*     */       
/* 331 */       stream.writeUTF(getTurretExceptionsString());
/*     */       
/* 333 */       stream.writeInt(getSettings("portalGunFuel"));
/*     */       
/* 335 */       return new dj("PortalGun", bytes.toByteArray());
/*     */     }
/* 337 */     catch (IOException e) {
/*     */       
/* 339 */       e.printStackTrace();
/*     */       
/* 341 */       return null;
/*     */     } 
/*     */   }
/*     */   
/*     */   public static int addCommentAndReturnInt(Configuration config, String cat, String s, int i) {
/* 346 */     String comment = getSettingsInfo(s);
/* 347 */     Property prop = config.get(cat, s, i);
/* 348 */     if (!comment.equalsIgnoreCase(""))
/*     */     {
/* 350 */       prop.comment = comment;
/*     */     }
/* 352 */     return prop.getInt();
/*     */   }
/*     */ 
/*     */   
/*     */   public static int addCommentAndReturnInt(Configuration config, String cat, String s, String value) {
/* 357 */     String comment = getSettingsInfo(s);
/* 358 */     Property prop = config.get(cat, s, value);
/* 359 */     if (!comment.equalsIgnoreCase(""))
/*     */     {
/* 361 */       prop.comment = comment;
/*     */     }
/* 363 */     int val = 16777215;
/*     */     
/*     */     try {
/* 366 */       val = Integer.decode(prop.value).intValue();
/*     */     }
/* 368 */     catch (NumberFormatException e) {
/*     */       
/* 370 */       PortalGun.console("Cannot decode colour index: " + s);
/* 371 */       e.printStackTrace();
/*     */     } 
/* 373 */     return val;
/*     */   }
/*     */ 
/*     */   
/*     */   public static int addCommentAndReturnBlockID(Configuration config, String cat, String s, int i) {
/* 378 */     String comment = getSettingsInfo(s);
/* 379 */     Property prop = config.getBlock(cat, s, i);
/* 380 */     if (!comment.equalsIgnoreCase(""))
/*     */     {
/* 382 */       prop.comment = comment;
/*     */     }
/* 384 */     return prop.getInt();
/*     */   }
/*     */ 
/*     */   
/*     */   public static String addCommentAndReturnString(Configuration config, String cat, String s, String value) {
/* 389 */     String comment = getSettingsInfo(s);
/* 390 */     Property prop = config.get(cat, s, value);
/* 391 */     if (!comment.equalsIgnoreCase(""))
/*     */     {
/* 393 */       prop.comment = comment;
/*     */     }
/* 395 */     return prop.value;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void loadProperties(boolean isClient, boolean isMap, File dir) {
/* 400 */     File file = new File(dir, isMap ? "PortalGun_world.cfg" : "PortalGun.cfg");
/* 401 */     if (file.exists()) {
/*     */       
/* 403 */       PortalGun.console("Loading " + (isMap ? "world " : "") + "properties.");
/*     */     }
/*     */     else {
/*     */       
/* 407 */       PortalGun.console((isMap ? "World c" : "C") + "onfig does not exist, generating.");
/*     */     } 
/* 409 */     Configuration config = new Configuration(file);
/* 410 */     config.load();
/*     */ 
/*     */ 
/*     */     
/* 414 */     settingsMap = new String[] { "canShootPortalsThroughGlass", "autoMergeGuns", "canEditSpawners", "portalWhitelist", "enableMoonPortals", "moonPortalGrabsPlayers", "moonPortalGrabsBlocks", "moonPortalUsesGrabList", "moonPortalRange", "grabablePlayers", "grabBlockMode", "grabEntityMode", "grabBlockWhitelist", "customFuel", "customFuelId", "customFuelMetadata", "customFuelAmount", "potatosSpeech", "potatosSpeechCooldown", "apgSingleUse", "apgDrops", "apgIsInvincible", "apgGiveMode", "cubeIsInvincible", "cubeBreaksGlassPanes", "radioIsInvincible", "radioCanBeTurnedOff", "differentChance", "turretRange", "turretDamage", "turretIsInvincible", "turretExplosionMag", "turretSeesThroughPortals", "turretSeesThroughGlass", "turretMode", "turretDrops", "turretBulletsBreakGlass", "serenadeWhenSeen", "serenadeRange", "hepMode", "hepCanBeReleased", "afpCanBeEdited", "afpLocksKeys" };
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
/* 427 */     if (isMap) {
/*     */ 
/*     */       
/* 430 */       String cat = "portalgun";
/* 431 */       config.addCustomCategoryComment(cat, "Portalgun options.\nCan be changed in-game.\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 432 */       setInt("canShootPortalsThroughGlass", addCommentAndReturnInt(config, cat, "canShootPortalsThroughGlass", 0));
/* 433 */       setInt("autoMergeGuns", addCommentAndReturnInt(config, cat, "autoMergeGuns", 2));
/* 434 */       setInt("canEditSpawners", addCommentAndReturnInt(config, cat, "canEditSpawners", 1));
/* 435 */       setInt("canResetPortals", addCommentAndReturnInt(config, cat, "canResetPortals", 1));
/* 436 */       setInt("portalWhitelist", addCommentAndReturnInt(config, cat, "portalWhitelist", 0));
/*     */       
/* 438 */       setBlockIdsToMap(portalBlockIds, addCommentAndReturnString(config, cat, "portalListIDs", ""), true);
/*     */       
/* 440 */       cat = "portalgun.moonportals";
/* 441 */       config.addCustomCategoryComment(cat, "Moon Portal options.\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 442 */       setInt("enableMoonPortals", addCommentAndReturnInt(config, cat, "enableMoonPortals", 1));
/* 443 */       setInt("moonPortalGrabsPlayers", addCommentAndReturnInt(config, cat, "moonPortalGrabsPlayers", 2));
/* 444 */       setInt("moonPortalGrabsBlocks", addCommentAndReturnInt(config, cat, "moonPortalGrabsBlocks", 1));
/* 445 */       setInt("moonPortalUsesGrabList", addCommentAndReturnInt(config, cat, "moonPortalUsesGrabList", 0));
/* 446 */       setInt("moonPortalRange", addCommentAndReturnInt(config, cat, "moonPortalRange", 8));
/*     */       
/* 448 */       cat = "portalgun.graboptions";
/* 449 */       config.addCustomCategoryComment(cat, "Portalgun grabbing options.\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 450 */       setInt("grabablePlayers", addCommentAndReturnInt(config, cat, "grabablePlayers", 0));
/* 451 */       setInt("grabBlockMode", addCommentAndReturnInt(config, cat, "grabBlockMode", 1));
/* 452 */       setInt("grabEntityMode", addCommentAndReturnInt(config, cat, "grabEntityMode", 1));
/* 453 */       setInt("grabBlockWhitelist", addCommentAndReturnInt(config, cat, "grabBlockWhitelist", 0));
/*     */       
/* 455 */       setBlockIdsToMap(grabBlockIds, addCommentAndReturnString(config, cat, "grabBlockListIDs", ""), true);
/*     */       
/* 457 */       cat = "portalgun.fuel";
/* 458 */       config.addCustomCategoryComment(cat, "Portalgun fuel options (If enabled).\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 459 */       setInt("customFuel", addCommentAndReturnInt(config, cat, "customFuel", 0));
/* 460 */       setInt("customFuelId", addCommentAndReturnInt(config, cat, "customFuelId", uk.aC.cg));
/* 461 */       setInt("customFuelMetadata", addCommentAndReturnInt(config, cat, "customFuelMetadata", 0));
/* 462 */       setInt("customFuelAmount", addCommentAndReturnInt(config, cat, "customFuelAmount", 1));
/*     */       
/* 464 */       cat = "portalgun.potatogun";
/* 465 */       config.addCustomCategoryComment(cat, "Potatogun options.\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 466 */       setInt("potatosSpeech", addCommentAndReturnInt(config, cat, "potatosSpeech", 1));
/* 467 */       setInt("potatosSpeechCooldown", addCommentAndReturnInt(config, cat, "potatosSpeechCooldown", 900));
/*     */       
/* 469 */       cat = "portalgun.pedestal";
/* 470 */       config.addCustomCategoryComment(cat, "PortalGun pedestal options\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 471 */       setInt("apgSingleUse", addCommentAndReturnInt(config, cat, "apgSingleUse", 0));
/* 472 */       setInt("apgDrops", addCommentAndReturnInt(config, cat, "apgDrops", 1));
/* 473 */       setInt("apgIsInvincible", addCommentAndReturnInt(config, cat, "apgIsInvincible", 0));
/* 474 */       setInt("apgGiveMode", addCommentAndReturnInt(config, cat, "apgGiveMode", 2));
/*     */       
/* 476 */       cat = "weightedcubes";
/* 477 */       config.addCustomCategoryComment(cat, "Weighted cube Mod Part options.\nThis also includes the redirection cube from TDBs\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 478 */       setInt("cubeIsInvincible", addCommentAndReturnInt(config, cat, "cubeIsInvincible", 0));
/* 479 */       setInt("cubeBreaksGlassPanes", addCommentAndReturnInt(config, cat, "cubeBreaksGlassPanes", 1));
/* 480 */       setInt("radioIsInvincible", addCommentAndReturnInt(config, cat, "radioIsInvincible", 0));
/* 481 */       setInt("radioCanBeTurnedOff", addCommentAndReturnInt(config, cat, "radioCanBeTurnedOff", 1));
/*     */       
/* 483 */       cat = "turrets";
/* 484 */       config.addCustomCategoryComment(cat, "Sentry Turret options\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 485 */       setInt("differentChance", addCommentAndReturnInt(config, cat, "differentChance", 20));
/* 486 */       setInt("turretRange", addCommentAndReturnInt(config, cat, "turretRange", 20));
/* 487 */       setInt("turretDamage", addCommentAndReturnInt(config, cat, "turretDamage", 2));
/* 488 */       setInt("turretIsInvincible", addCommentAndReturnInt(config, cat, "turretIsInvincible", 0));
/* 489 */       setInt("turretExplosionMag", addCommentAndReturnInt(config, cat, "turretExplosionMag", 15));
/* 490 */       setInt("turretSeesThroughPortals", addCommentAndReturnInt(config, cat, "turretSeesThroughPortals", 1));
/* 491 */       setInt("turretSeesThroughGlass", addCommentAndReturnInt(config, cat, "turretSeesThroughGlass", 0));
/* 492 */       setInt("turretMode", addCommentAndReturnInt(config, cat, "turretMode", 1));
/* 493 */       setInt("turretDrops", addCommentAndReturnInt(config, cat, "turretDrops", 1));
/* 494 */       setInt("turretBulletsBreakGlass", addCommentAndReturnInt(config, cat, "turretBulletsBreakGlass", 1));
/* 495 */       setInt("serenadeWhenSeen", addCommentAndReturnInt(config, cat, "serenadeWhenSeen", 1));
/* 496 */       setInt("serenadeRange", addCommentAndReturnInt(config, cat, "serenadeRange", 64));
/*     */       
/* 498 */       setTurretExceptions(addCommentAndReturnString(config, cat, "turretExceptions", ""));
/*     */       
/* 500 */       cat = "highenergypellet";
/* 501 */       config.addCustomCategoryComment(cat, "High Energy Pellet options\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 502 */       setInt("hepMode", addCommentAndReturnInt(config, cat, "hepMode", 1));
/* 503 */       setInt("hepCanBeReleased", addCommentAndReturnInt(config, cat, "hepCanBeReleased", 1));
/*     */       
/* 505 */       cat = "aerialfaithplates";
/* 506 */       config.addCustomCategoryComment(cat, "Aerial Faith Plate options\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 507 */       setInt("afpCanBeEdited", addCommentAndReturnInt(config, cat, "afpCanBeEdited", 1));
/* 508 */       setInt("afpLocksKeys", addCommentAndReturnInt(config, cat, "afpLocksKeys", 0));
/*     */     
/*     */     }
/*     */     else {
/*     */       
/* 513 */       Calendar calendar = Calendar.getInstance();
/* 514 */       calendar.setTimeInMillis(System.currentTimeMillis());
/*     */       
/* 516 */       map.put("modPartsDisabled", new int[] { -1 });
/*     */       
/* 518 */       if (isClient) {
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 523 */         String str = "client.clientspecific";
/* 524 */         config.addCustomCategoryComment(str, "These settings only affect the client which loads it.\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 525 */         setInt("enableSounds", addCommentAndReturnInt(config, str, "enableSounds", 1));
/* 526 */         setInt("portalGunModel", addCommentAndReturnInt(config, str, "portalGunModel", 1));
/* 527 */         setInt("equipPortalGunSound", addCommentAndReturnInt(config, str, "equipPortalGunSound", 1));
/* 528 */         setInt("christmasPotatOS", addCommentAndReturnInt(config, str, "christmasPotatOS", (calendar.get(2) + 1 == 12) ? 1 : 0));
/*     */         
/* 530 */         setInt("customBaconGunColour", addCommentAndReturnInt(config, str, "customBaconGunColour", 0));
/* 531 */         setInt("customPotatoGunColour", addCommentAndReturnInt(config, str, "customPotatoGunColour", 0));
/*     */         
/* 533 */         setInt("colourBaconGun1", addCommentAndReturnInt(config, str, "colourBaconGun1", "#ffffff"));
/* 534 */         setInt("colourBaconGun2", addCommentAndReturnInt(config, str, "colourBaconGun2", "#ffffff"));
/* 535 */         setInt("colourPotatoGun1", addCommentAndReturnInt(config, str, "colourPotatoGun1", "#ffffff"));
/* 536 */         setInt("colourPotatoGun2", addCommentAndReturnInt(config, str, "colourPotatoGun2", "#ffffff"));
/*     */         
/* 538 */         setInt("renderTurretLaser", addCommentAndReturnInt(config, str, "renderTurretLaser", 1));
/*     */         
/* 540 */         str = "client.keybinds";
/* 541 */         config.addCustomCategoryComment(str, "These settings are keybindings for the mod.\nMouse binds are possible, starting from -100 and higher.\nFor info on Key codes, check here: http://www.minecraftwiki.net/wiki/Key_codes");
/* 542 */         setInt("shootBluePortalKey", addCommentAndReturnInt(config, str, "shootBluePortalKey", -100));
/* 543 */         setInt("shootOrangePortalKey", addCommentAndReturnInt(config, str, "shootOrangePortalKey", -99));
/* 544 */         setInt("zoomKey", addCommentAndReturnInt(config, str, "zoomKey", -98));
/* 545 */         setInt("resetPortalsKey", addCommentAndReturnInt(config, str, "resetPortalsKey", 19));
/* 546 */         setInt("grabKey", addCommentAndReturnInt(config, str, "grabKey", 34));
/*     */         
/* 548 */         str = "client.others";
/* 549 */         if (calendar.get(2) + 1 == 12 && calendar.get(5) == 25)
/*     */         {
/* 551 */           setInt("easterEgg", addCommentAndReturnInt(config, str, "easterEgg", 1));
/*     */         }
/*     */       } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 559 */       String cat = "general";
/* 560 */       config.addCustomCategoryComment(cat, "General settings for the mod.");
/* 561 */       setDisabledModParts(addCommentAndReturnString(config, cat, "modPartsDisabled", "-1"));
/*     */       
/* 563 */       cat = "block.ids";
/* 564 */       config.addCustomCategoryComment(cat, "Block Ids.\nBlocks will use these IDs. If there is a conflict on first generation there will be autoresolve.");
/* 565 */       setInt("idPortal", addCommentAndReturnBlockID(config, cat, "idPortal", 1100));
/* 566 */       setInt("idMulti", addCommentAndReturnBlockID(config, cat, "idMulti", 1101));
/*     */       
/* 568 */       cat = "item.ids";
/* 569 */       config.addCustomCategoryComment(cat, "Base Item Ids.\nItems will start using these IDs and increment.\nItems do not have autoresolve.");
/* 570 */       setInt("itemIdIndex", addCommentAndReturnInt(config, cat, "itemIdIndex", 13200));
/* 571 */       setInt("recordIdIndex", addCommentAndReturnInt(config, cat, "recordIdIndex", 13400));
/*     */       
/* 573 */       cat = "portalgun";
/* 574 */       config.addCustomCategoryComment(cat, "Portalgun options.\nThese cannot be changed in-game. Look in the world folder for many more options.\n\nFor Booleans\n   1 means Yes\n   0 means No");
/* 575 */       setInt("portalGunFuel", addCommentAndReturnInt(config, cat, "portalGunFuel", 0));
/* 576 */       setInt("portalRange", addCommentAndReturnInt(config, cat, "portalRange", 10000));
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 585 */     config.save();
/*     */   }
/*     */ 
/*     */   
/*     */   static {
/* 590 */     mapInfo();
/*     */   }
/*     */ 
/*     */   
/*     */   private static void mapInfo() {
/* 595 */     mapInfo.put("grabablePlayers", "Boolean:\nCan players be grabbed by the portalgun?");
/* 596 */     mapInfo.put("grabBlockMode", "Block grabbing mode (How a grabbed block turns into a block again)\n1 = Blocks snap to surroundings\n2 = Blocks fall to the ground\n3 = Blocks float when released");
/* 597 */     mapInfo.put("grabEntityMode", "Entity grabbing mode\n1 = Most entities\n2 = Living entities and Portal entities only\n3 = Portal entities only");
/* 598 */     mapInfo.put("grabBlockWhitelist", "Boolean:\nBlock grabbing whitelist enabled?");
/* 599 */     mapInfo.put("grabBlockListIDs", "Block grabbing black/whitelist IDs + metadata\nFormat: id: meta: meta, id: meta, id, id ...\nExample: You don't want ID 1, 2, 3 and 4 to be grabbed, but only metadata 5 and 7 for ID 1, and only metadata 9 for ID 2.\nExample: grabBlockListIDs = 1: 5: 7, 2: 9, 3, 4\nIf you need a more proper explanation visit: http://www.minecraftforum.net/topic/199391-/page__view__findpost__p__13392100");
/*     */     
/* 601 */     mapInfo.put("portalListIDs", "Portal placement black/whitelist IDs\nFormat: Refer block grabbing black/whitelist IDs + metadata above.");
/* 602 */     mapInfo.put("portalRange", "Range of which you can shoot portals.\nRounded off to nearest 5.");
/*     */     
/* 604 */     mapInfo.put("enableSounds", "Boolean:\nEnable mod sounds?");
/* 605 */     mapInfo.put("portalGunModel", "Boolean:\nUse the 3D model for the portalgun?");
/* 606 */     mapInfo.put("equipPortalGunSound", "Boolean:\nDoes the a sound play when you equip the portal gun?");
/* 607 */     mapInfo.put("customBaconGunColour", "Boolean:\nDoes the bacon gun's portals have a custom colour?");
/* 608 */     mapInfo.put("customPotatoGunColour", "Boolean:\nDoes the potato gun's portals have a custom colour?");
/* 609 */     mapInfo.put("colourBaconGun1", "colour(Bacon/Potato)GunX\nCustom bacon gun colour indexes (Google \"hex color codes\" if you don't understand)\nFormat: #<colour index> or 0x<colour index>\nEg: #ffffff or 0xffffff for white");
/* 610 */     mapInfo.put("colourBaconGun2", "");
/* 611 */     mapInfo.put("colourPotatoGun1", "");
/* 612 */     mapInfo.put("colourPotatoGun2", "");
/* 613 */     mapInfo.put("christmasPotatOS", "Boolean:\n'Tis the season to be jolly!");
/*     */     
/* 615 */     mapInfo.put("shootBluePortalKey", "Key to shoot your left portal.\nDef: -100");
/* 616 */     mapInfo.put("shootOrangePortalKey", "Key to shoot your right portal.\nDef: -99");
/* 617 */     mapInfo.put("zoomKey", "Key to zoom in the camera.\nDef: -98");
/* 618 */     mapInfo.put("resetPortalsKey", "Key to reset portals.\nDef: 19");
/* 619 */     mapInfo.put("grabKey", "Key to grab stuff.\nDef: 34");
/*     */     
/* 621 */     mapInfo.put("modPartsDisabled", "Disabled mod parts.\nMod parts in this mod can be disabled to free up Block/Item IDs, etc.\nMore info can be found here:\nhttp://ichun.us/mods/portalgun/mod-content/\n\nBy default, all mod parts are enabled, so this setting is set to -1.\nTo disable parts, list them as so, with letters A, B, C, D representing a number of a mod part:\nEG: A, B, C, D.\nAt this moment, not all of the previous mod content have been added. They will be in the future.\n\n0 = Portals (Including the pedestal)\n1 = Long fall boots\n2 = Weighted Storage Cubes, including the records and the radio.\n3Material Emancipation Grid(Not yet implemented)\n4 = Turrets\n5 = Aerial Faith Plates\n6 = High Energy Pellets\n7 = Thermal Discouragement Beams(Not yet implemented)\n8 = Checkpoint Blocks(Not yet implemented)\n9 = Decorative items.");
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 627 */     mapInfo.put("idPortal", "Portals");
/* 628 */     mapInfo.put("idMulti", "Almost every other block in the mod.");
/*     */     
/* 630 */     mapInfo.put("itemIdIndex", "Item ID base\nMod items (Excluding records) will start using this ID and increment.\nDefault: 13200");
/* 631 */     mapInfo.put("recordIdIndex", "Record ID base\nMod records will start using this ID and increment.\nDefault: 13400");
/* 632 */     mapInfo.put("portalGunFuel", "Boolean:\nEnable Fuel (ender pearl dust) for the portalgun?\nCustom fuel is possible in the WORLD config.");
/* 633 */     mapInfo.put("portalWhitelist", "Boolean:\nPortal placement whitelist enabled?");
/* 634 */     mapInfo.put("canResetPortals", "Boolean:\nCan the reset key of portal guns be used?");
/*     */     
/* 636 */     mapInfo.put("enableMoonPortals", "Boolean:\nEnable moon portals?");
/* 637 */     mapInfo.put("moonPortalGrabsPlayers", "Can moon portals grab players?\n0 = No.\n1 = Yes.\n2 = Yes, but non-creative players only.");
/* 638 */     mapInfo.put("moonPortalGrabsBlocks", "Boolean:\nCan moon portals grab blocks?");
/* 639 */     mapInfo.put("moonPortalUsesGrabList", "Boolean:\nDo moon portals use the block grabbing black/whitelist when grabbing blocks?");
/* 640 */     mapInfo.put("moonPortalRange", "Range (in blocks) of moon portals?");
/*     */     
/* 642 */     mapInfo.put("apgSingleUse", "Boolean:\nCan Pedestals be used only once?");
/* 643 */     mapInfo.put("apgDrops", "Boolean:\nDo Pedestals drop as an items if broken?");
/* 644 */     mapInfo.put("apgIsInvincible", "Boolean:\nAre Pedestals invincible? (Cannot change to item form.)");
/* 645 */     mapInfo.put("apgGiveMode", "How do Pedestals give players portalguns?\n0 = Disabled\n1 = Collision and right clicking\n2 = Right clicking\n3 = Collision");
/*     */     
/* 647 */     mapInfo.put("cubeIsInvincible", "Boolean:\nAre Weighted Cubes invincible? (Cannot change to item form. Cubes from deployers are intentionally invincible)");
/* 648 */     mapInfo.put("cubeBreaksGlassPanes", "Boolean:\nCan Weighted Cubes break glass panes on collision?");
/* 649 */     mapInfo.put("radioIsInvincible", "Boolean:\nCan the radio take damage?");
/* 650 */     mapInfo.put("radioCanBeTurnedOff", "Boolean:\nCan the radio be turned off?");
/*     */     
/* 652 */     mapInfo.put("differentChance", "Chance of a sentry turret to change into an oracle turret.\n0 = Every time.\n1 = 50% chance\n2 = 33% chance... etc\nSet to -1 to disable.");
/* 653 */     mapInfo.put("turretRange", "Turret's range of fire (in blocks)");
/* 654 */     mapInfo.put("turretDamage", "Turret's Damage\nDefault: 2");
/* 655 */     mapInfo.put("turretIsInvincible", "Boolean:\nAre turrets invincible?");
/* 656 */     mapInfo.put("turretExplosionMag", "Turret's explosion magnitude when on fire\nDefault: 15");
/* 657 */     mapInfo.put("turretSeesThroughGlass", "Can turrets see through glass?\n0 = No.\n1 = Yes, but it doesn't fire.\n2 = Yes, and it fires at target.");
/* 658 */     mapInfo.put("turretMode", "Turret Exception modes. (Larger number = more exceptions)\nTurrets will not attack players on peaceful.\n1 = Attacks everything\n2 = Ignores players and tamed pets\n3 = Ignores animals and villagers\n4 = Ignores mobs");
/* 659 */     mapInfo.put("turretDrops", "Boolean:\nDoes a turret drop an item when it dies?");
/* 660 */     mapInfo.put("turretSeesThroughPortals", "Boolean:\nCan turrets see through (only) wall portals?");
/* 661 */     mapInfo.put("turretBulletsBreakGlass", "Can turret bullets break glass?\n0 = No.\n1 = Yes, glass panes only\n2 = Yes, glass panes and blocks");
/* 662 */     mapInfo.put("serenadeWhenSeen", "Boolean:\nDo oracle turrets only serenade when they see the player?");
/* 663 */     mapInfo.put("serenadeRange", "What is the range of the turret's serenade? (in blocks)");
/*     */     
/* 665 */     mapInfo.put("turretExceptions", "Additional turret exceptions\nWritten in string form of the class (including package).\nNote that using net.minecraft.src will not actually work.\nFormat: <classname>, <classname>, <classname>\nEg: thaumcraft.world.EntityThaumSlime, thaumcraft.world.EntityWisp, net.minecraft.src.gb_EntityGibs");
/*     */     
/* 667 */     mapInfo.put("renderTurretLaser", "Boolean:\nRender turret lasers?");
/*     */     
/* 669 */     mapInfo.put("hepMode", "HEP Collision modes.\n1 = Kill every living thing.\n2 = Kill every living thing except players.\n3 = Knockback every living thing.\n4 = Knockback every living thing except players.");
/* 670 */     mapInfo.put("hepCanBeReleased", "Boolean:\nCan the High Energy Pellet be released from its catcher (For use in maps)");
/*     */     
/* 672 */     mapInfo.put("afpCanBeEdited", "Boolean:\nCan the Aerial Faith Plate's power be modified when you right click it? (For use in maps)");
/* 673 */     mapInfo.put("afpLocksKeys", "Boolean:\nDoes getting launched by an Aerial Faith Plate lock your keys? (Until you hit something)");
/*     */     
/* 675 */     mapInfo.put("customFuel", "Boolean:\nEnable custom portal gun fuel?");
/* 676 */     mapInfo.put("customFuelId", "Block/Item ID (after shifting) to use as fuel.");
/* 677 */     mapInfo.put("customFuelMetadata", "Damage/Metadata to use for the fuel.");
/* 678 */     mapInfo.put("customFuelAmount", "Amount of items used.");
/*     */     
/* 680 */     mapInfo.put("potatosSpeech", "Boolean:\nAllow the PotatOS to speak?");
/* 681 */     mapInfo.put("potatosSpeechCooldown", "Cooldown time for PotatoOS speech (in ticks)");
/*     */     
/* 683 */     mapInfo.put("autoMergeGuns", "Do two single coloured portal guns automatically merge into a dual portal gun?\n0 = No.\n1 = Yes.\n2= Yes, but from the pedestal only.");
/*     */     
/* 685 */     mapInfo.put("canShootPortalsThroughGlass", "Boolean:\nCan you shoot portals through glass?");
/* 686 */     mapInfo.put("canEditSpawners", "Boolean:\nCan you edit placed spawners?");
/*     */     
/* 688 */     mapInfo.put("easterEgg", "Oh wouldn't you like to know?");
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/Settings.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */