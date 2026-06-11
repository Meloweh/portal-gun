/*     */ package portalgun.common.core;
/*     */ 
/*     */ import aa;
/*     */ import av;
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import eg;
/*     */ import java.util.Arrays;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import net.minecraftforge.common.DimensionManager;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityPortalMod;
/*     */ import w;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class CommandPortalGun
/*     */   extends w
/*     */ {
/*     */   public String c() {
/*  26 */     return "pg";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String a(aa par1ICommandSender) {
/*  32 */     return "/" + c() + "           type /pg for full list.";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public List b() {
/*  38 */     return Arrays.asList(new String[] { "portalgun" });
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void b(aa var1, String[] var2) {
/*  44 */     if (var2.length > 0) {
/*     */       
/*  46 */       String s = var2[0];
/*  47 */       StringBuilder sb = new StringBuilder();
/*     */       
/*  49 */       if (var2.length == 1) {
/*     */         
/*  51 */         boolean found = false;
/*  52 */         for (String s1 : Settings.settingsMap) {
/*     */           
/*  54 */           if (s1.toLowerCase().startsWith(s.toLowerCase())) {
/*     */             
/*  56 */             found = true;
/*  57 */             sb.append(Settings.getSettingsInfo(s1) + "\n");
/*  58 */             sb.append(s1).append(" is currently set to ").append(Settings.getSettings(s1));
/*     */             break;
/*     */           } 
/*     */         } 
/*  62 */         if (!found)
/*     */         {
/*  64 */           if ("grabBlockListIDs".toLowerCase().startsWith(s.toLowerCase())) {
/*     */             
/*  66 */             sb.append(Settings.getSettingsInfo("grabBlockListIDs") + "\n");
/*  67 */             sb.append("grabBlockListIDs is currently set to ").append(Settings.mapToString(Settings.grabBlockIds));
/*     */           }
/*  69 */           else if ("portalListIDs".toLowerCase().startsWith(s.toLowerCase())) {
/*     */             
/*  71 */             sb.append(Settings.getSettingsInfo("portalListIDs") + "\n");
/*  72 */             sb.append("portalListIDs is currently set to ").append(Settings.mapToString(Settings.portalBlockIds));
/*     */           }
/*  74 */           else if ("turretExceptions".toLowerCase().startsWith(s.toLowerCase())) {
/*     */             
/*  76 */             sb.append(Settings.getSettingsInfo("turretExceptions") + "\n");
/*  77 */             if (Settings.getTurretExceptionsString().equalsIgnoreCase(""))
/*     */             {
/*  79 */               sb.append("No turretExceptions have been set.");
/*     */             }
/*     */             else
/*     */             {
/*  83 */               sb.append("turretExceptions is currently set to ").append(Settings.getTurretExceptionsString());
/*     */             }
/*     */           
/*  86 */           } else if ("clearPortals".toLowerCase().startsWith(s.toLowerCase())) {
/*     */             
/*  88 */             sb.append("Clear Portals:\nall = Remove all portals. \n<number> = Remove portals in Dimension number. \noffline = Remove portals of offline players.");
/*     */           }
/*     */           else {
/*     */             
/*  92 */             sb.append("Setting not found. Do '/pg' for args or '/pg list' for settings list.");
/*     */           } 
/*     */         }
/*  95 */         if ("list".toLowerCase().startsWith(s.toLowerCase())) {
/*     */           
/*  97 */           int lines = 3;
/*  98 */           for (int i = 0; i < Math.ceil(Settings.settingsMap.length / lines); i++) {
/*     */             
/* 100 */             StringBuilder sb2 = new StringBuilder();
/* 101 */             for (int k = 0; k < lines; k++) {
/*     */               
/* 103 */               if (i * lines + k < Settings.settingsMap.length) {
/*     */                 
/* 105 */                 sb2.append(Settings.settingsMap[i * lines + k].toString().trim());
/* 106 */                 sb2.append(", ");
/*     */               } 
/*     */             } 
/* 109 */             var1.a(sb2.toString().trim());
/*     */           } 
/* 111 */           var1.a("grabBlockListIDs, portalListIDs, turretExceptions");
/*     */         }
/*     */         else {
/*     */           
/* 115 */           var1.a(sb.toString().trim());
/*     */         } 
/*     */         
/*     */         return;
/*     */       } 
/*     */       
/* 121 */       StringBuilder sb1 = new StringBuilder();
/* 122 */       if ("grabBlockListIDs".toLowerCase().startsWith(s.toLowerCase())) {
/*     */         
/* 124 */         for (int i = 1; i < var2.length; i++) {
/*     */           
/* 126 */           sb.append(var2[i]);
/* 127 */           if (i != var2.length - 1)
/*     */           {
/* 129 */             sb.append(" ");
/*     */           }
/*     */         } 
/* 132 */         Settings.setBlockIdsToMap(Settings.grabBlockIds, sb.toString(), true);
/* 133 */         sb1.append("PG: Setting grabBlockListIDs to ").append(sb.toString());
/*     */       }
/* 135 */       else if ("portalListIDs".toLowerCase().startsWith(s.toLowerCase())) {
/*     */         
/* 137 */         for (int i = 1; i < var2.length; i++) {
/*     */           
/* 139 */           sb.append(var2[i]);
/* 140 */           if (i != var2.length - 1)
/*     */           {
/* 142 */             sb.append(" ");
/*     */           }
/*     */         } 
/* 145 */         Settings.setBlockIdsToMap(Settings.portalBlockIds, sb.toString(), true);
/* 146 */         sb1.append("PG: Setting portalListIDs to ").append(sb.toString());
/*     */       }
/* 148 */       else if ("turretExceptions".toLowerCase().startsWith(s.toLowerCase())) {
/*     */         
/* 150 */         for (int i = 1; i < var2.length; i++) {
/*     */           
/* 152 */           sb.append(var2);
/* 153 */           if (i != var2.length - 1)
/*     */           {
/* 155 */             sb.append(" ");
/*     */           }
/*     */         } 
/* 158 */         Settings.setTurretExceptions(sb.toString());
/* 159 */         sb1.append("PG: Setting turretExceptions to ").append(sb.toString());
/*     */       }
/* 161 */       else if (var2.length == 2) {
/*     */         
/* 163 */         boolean found = false;
/* 164 */         for (int i = 0; i < Settings.settingsMap.length; i++) {
/*     */           
/* 166 */           if (Settings.settingsMap[i].toLowerCase().startsWith(s.toLowerCase())) {
/*     */             
/* 168 */             s = Settings.settingsMap[i];
/* 169 */             found = true;
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/* 174 */         if (found) {
/*     */ 
/*     */           
/*     */           try {
/* 178 */             int val = Integer.parseInt(var2[1].trim());
/* 179 */             if (Settings.getSettings(s) == val) {
/*     */               
/* 181 */               sb1.append("PG: ").append(s).append(" is already set to ").append(val);
/* 182 */               var1.a(sb1.toString());
/*     */               
/*     */               return;
/*     */             } 
/*     */             
/* 187 */             Settings.map.put(s, Integer.valueOf(val));
/* 188 */             sb1.append("PG: Setting ").append(s).append(" to ").append(val);
/*     */           
/*     */           }
/* 191 */           catch (NumberFormatException e1) {
/*     */             
/* 193 */             var1.a("Value needs to be a number!");
/*     */ 
/*     */             
/*     */             return;
/*     */           } 
/*     */         } else {
/* 199 */           if ("clearPortals".toLowerCase().startsWith(s.toLowerCase())) {
/*     */             
/* 201 */             String s1 = var2[1].trim();
/* 202 */             if (s1.equalsIgnoreCase("all")) {
/*     */               
/* 204 */               Iterator<Map.Entry> portals = PortalGun.proxy.tickHandlerServer.portals.entrySet().iterator();
/* 205 */               while (portals.hasNext()) {
/*     */                 
/* 207 */                 Map.Entry e = portals.next();
/* 208 */                 portals.remove();
/* 209 */                 ((TileEntityPortalMod)e.getValue()).removePortal();
/* 210 */                 PortalGun.updateOverlay(((TileEntityPortalMod)e.getValue()).getBase(), null);
/*     */               } 
/* 212 */               var1.a("Removed all portals");
/*     */               return;
/*     */             } 
/* 215 */             if (s1.equalsIgnoreCase("offline")) {
/*     */               
/* 217 */               Iterator<Map.Entry> portals = PortalGun.proxy.tickHandlerServer.portals.entrySet().iterator();
/* 218 */               while (portals.hasNext()) {
/*     */                 
/* 220 */                 Map.Entry e = portals.next();
/* 221 */                 if (!((TileEntityPortalMod)e.getValue()).owner.equalsIgnoreCase("def") && !((TileEntityPortalMod)e.getValue()).owner.equalsIgnoreCase("coopA") && !((TileEntityPortalMod)e.getValue()).owner.equalsIgnoreCase("coopB")) {
/*     */                   
/* 223 */                   String owner = ((TileEntityPortalMod)e.getValue()).owner.substring(0, ((TileEntityPortalMod)e.getValue()).owner.length() - 2);
/* 224 */                   if (FMLCommonHandler.instance().getMinecraftServerInstance().ad().f(owner) == null) {
/*     */                     
/* 226 */                     portals.remove();
/* 227 */                     ((TileEntityPortalMod)e.getValue()).removePortal();
/* 228 */                     PortalGun.updateOverlay(((TileEntityPortalMod)e.getValue()).getBase(), null);
/*     */                   } 
/*     */                 } 
/*     */               } 
/* 232 */               var1.a("Removed portals of offline players");
/*     */ 
/*     */               
/*     */               return;
/*     */             } 
/*     */             
/*     */             try {
/* 239 */               int dim = Integer.parseInt(s1);
/* 240 */               Iterator<Map.Entry> portals = PortalGun.proxy.tickHandlerServer.portals.entrySet().iterator();
/* 241 */               while (portals.hasNext()) {
/*     */                 
/* 243 */                 Map.Entry e = portals.next();
/* 244 */                 if (((String)e.getKey()).startsWith(Integer.toString(dim))) {
/*     */                   
/* 246 */                   portals.remove();
/* 247 */                   ((TileEntityPortalMod)e.getValue()).removePortal();
/* 248 */                   PortalGun.updateOverlay(((TileEntityPortalMod)e.getValue()).getBase(), null);
/*     */                 } 
/*     */               } 
/* 251 */               var1.a("Removed portals in dimension " + dim);
/*     */               
/*     */               return;
/* 254 */             } catch (NumberFormatException e1) {
/*     */               
/* 256 */               Iterator<Map.Entry> portals = PortalGun.proxy.tickHandlerServer.portals.entrySet().iterator();
/* 257 */               String owner = "";
/* 258 */               String owner1 = "";
/* 259 */               while (portals.hasNext()) {
/*     */                 
/* 261 */                 Map.Entry e = portals.next();
/* 262 */                 owner = ((TileEntityPortalMod)e.getValue()).owner;
/* 263 */                 if (!((TileEntityPortalMod)e.getValue()).owner.equalsIgnoreCase("def") && !((TileEntityPortalMod)e.getValue()).owner.equalsIgnoreCase("coopA") && !((TileEntityPortalMod)e.getValue()).owner.equalsIgnoreCase("coopB"))
/*     */                 {
/* 265 */                   owner = ((TileEntityPortalMod)e.getValue()).owner.substring(0, ((TileEntityPortalMod)e.getValue()).owner.length() - 2);
/*     */                 }
/* 267 */                 if (owner.equalsIgnoreCase(s1)) {
/*     */                   
/* 269 */                   owner1 = owner;
/* 270 */                   portals.remove();
/* 271 */                   ((TileEntityPortalMod)e.getValue()).removePortal();
/* 272 */                   PortalGun.updateOverlay(((TileEntityPortalMod)e.getValue()).getBase(), null);
/*     */                 } 
/*     */               } 
/* 275 */               if (owner1.equalsIgnoreCase("")) {
/*     */                 
/* 277 */                 var1.a(s1 + " has no portals");
/*     */               }
/*     */               else {
/*     */                 
/* 281 */                 var1.a("Removed " + s1 + "'s portals");
/*     */               } 
/*     */ 
/*     */               
/*     */               return;
/*     */             } 
/*     */           } 
/*     */           
/* 289 */           var1.a("Setting not found. Do '/pg' for args or '/pg list' for settings list.");
/*     */ 
/*     */ 
/*     */           
/*     */           return;
/*     */         } 
/*     */       } else {
/* 296 */         var1.a("Setting not found. Do '/pg' for args or '/pg list' for settings list.");
/*     */         return;
/*     */       } 
/* 299 */       PortalGun.console(var1.c_() + ": " + sb1.toString());
/* 300 */       a(var1, sb1.toString(), new Object[0]);
/* 301 */       Settings.loadProperties(!FMLCommonHandler.instance().getMinecraftServerInstance().T(), true, DimensionManager.getWorld(0).getChunkSaveLocation());
/* 302 */       PortalGun.console("Sending new world props to players.");
/* 303 */       PacketDispatcher.sendPacketToAllPlayers((eg)Settings.getWorldPropsAsPacket());
/*     */ 
/*     */       
/*     */       return;
/*     */     } 
/*     */     
/* 309 */     throw new av(getUsageString(), new Object[0]);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getUsageString() {
/* 315 */     return " Portalgun commands\n/pg list                   lists changable options.\n/pg <varname> <value>      changes a option from the props. \n                           Omit <value> to get the current set value\n/pg clearPortals <arg>     clears portals based on argument.\n                           Omit <arg> for possible arguments";
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/core/CommandPortalGun.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */