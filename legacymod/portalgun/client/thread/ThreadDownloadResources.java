/*     */ package portalgun.client.thread;
/*     */ 
/*     */ import arf;
/*     */ import cpw.mods.fml.common.ObfuscationReflectionHelper;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import java.io.DataInputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.File;
/*     */ import java.io.FileOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.net.URL;
/*     */ import java.net.URLConnection;
/*     */ import javax.xml.parsers.DocumentBuilder;
/*     */ import javax.xml.parsers.DocumentBuilderFactory;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import org.w3c.dom.Document;
/*     */ import org.w3c.dom.Element;
/*     */ import org.w3c.dom.Node;
/*     */ import org.w3c.dom.NodeList;
/*     */ import portalgun.common.PortalGun;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class ThreadDownloadResources
/*     */   extends Thread
/*     */ {
/*     */   public File resourcesFolder;
/*     */   private Minecraft mc;
/*     */   
/*     */   public ThreadDownloadResources(File par1File, Minecraft par2Minecraft) {
/*  35 */     this.mc = par2Minecraft;
/*  36 */     setName("Portal Gun Resource download thread");
/*  37 */     setDaemon(true);
/*  38 */     this.resourcesFolder = new File(par1File, "/resources/portalgun");
/*     */     
/*  40 */     if (!this.resourcesFolder.exists() && !this.resourcesFolder.mkdirs())
/*     */     {
/*  42 */       throw new RuntimeException("The working directory could not be created: " + this.resourcesFolder);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void run() {
/*     */     try {
/*  50 */       URL var1 = new URL("http://repo.creeperhost.net/static/ichun/portalgun.xml");
/*  51 */       DocumentBuilderFactory var2 = DocumentBuilderFactory.newInstance();
/*  52 */       DocumentBuilder var3 = var2.newDocumentBuilder();
/*     */       
/*  54 */       URLConnection con = var1.openConnection();
/*  55 */       con.setConnectTimeout(60000);
/*  56 */       con.setReadTimeout(60000);
/*  57 */       Document var4 = var3.parse(con.getInputStream());
/*  58 */       NodeList var5 = var4.getElementsByTagName("File");
/*     */       
/*  60 */       for (int var6 = 0; var6 < 2; var6++) {
/*     */         
/*  62 */         for (int var7 = 0; var7 < var5.getLength(); var7++) {
/*     */           
/*  64 */           Node var8 = var5.item(var7);
/*     */           
/*  66 */           if (var8.getNodeType() == 1)
/*     */           {
/*  68 */             Element var9 = (Element)var8;
/*  69 */             String var10 = var9.getElementsByTagName("Path").item(0).getChildNodes().item(0).getNodeValue();
/*  70 */             long var11 = Long.parseLong(var9.getElementsByTagName("Size").item(0).getChildNodes().item(0).getNodeValue());
/*  71 */             String url = var9.getElementsByTagName("URL").item(0).getChildNodes().item(0).getNodeValue();
/*     */             
/*  73 */             if (var10.startsWith("version")) {
/*     */               
/*  75 */               if (var10.contains("1.4.5"))
/*     */               {
/*  77 */                 int build = 2;
/*     */                 
/*     */                 try {
/*  80 */                   build = Integer.parseInt(var9.getElementsByTagName("Name").item(0).getChildNodes().item(0).getNodeValue());
/*     */                 }
/*  82 */                 catch (NumberFormatException e) {}
/*     */ 
/*     */ 
/*     */                 
/*  86 */                 if (build > 2)
/*     */                 {
/*  88 */                   PortalGun.proxy.tickHandlerClient.informUpdate = true;
/*     */                 }
/*     */               }
/*     */             
/*  92 */             } else if (var11 > 0L) {
/*     */               
/*  94 */               downloadAndInstallResource(new URL(url), var10, var11, var6);
/*     */               
/*  96 */               if (getIsClosing()) {
/*     */                 return;
/*     */               }
/*     */             }
/*     */           
/*     */           }
/*     */         
/*     */         } 
/*     */       } 
/* 105 */     } catch (Exception var13) {
/*     */       
/* 107 */       loadResource(this.resourcesFolder, "");
/* 108 */       var13.printStackTrace();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void reloadResources() {
/* 117 */     loadResource(this.resourcesFolder, "");
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void loadResource(File par1File, String par2Str) {
/* 125 */     File[] var3 = par1File.listFiles();
/* 126 */     File[] var4 = var3;
/* 127 */     int var5 = var3.length;
/*     */     
/* 129 */     for (int var6 = 0; var6 < var5; var6++) {
/*     */       
/* 131 */       File var7 = var4[var6];
/*     */       
/* 133 */       if (var7.isDirectory()) {
/*     */         
/* 135 */         loadResource(var7, par2Str + var7.getName() + "/");
/*     */       } else {
/*     */ 
/*     */         
/*     */         try {
/*     */           
/* 141 */           par2Str = par2Str.replaceFirst("portalgun", "pg");
/*     */           
/* 143 */           if (par2Str.startsWith("sound") && !par2Str.startsWith("sound3"))
/*     */           {
/* 145 */             par2Str = par2Str.replaceFirst("sound", "sound3");
/*     */           }
/* 147 */           this.mc.a(par2Str + var7.getName(), var7);
/*     */         }
/* 149 */         catch (Exception var9) {
/*     */           
/* 151 */           System.out.println("Failed to add " + par2Str + var7.getName());
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void downloadAndInstallResource(URL par1URL, String par2Str, long par3, int par5) {
/*     */     try {
/* 164 */       int var6 = par2Str.indexOf("/");
/* 165 */       String var7 = par2Str.substring(0, var6);
/*     */       
/* 167 */       if (!var7.equals("sound") && !var7.equals("newsound")) {
/*     */         
/* 169 */         if (par5 != 1)
/*     */         {
/*     */           return;
/*     */         }
/*     */       }
/* 174 */       else if (par5 != 0) {
/*     */         return;
/*     */       } 
/*     */ 
/*     */       
/* 179 */       File var8 = new File(this.resourcesFolder, par2Str);
/*     */       
/* 181 */       if (!var8.exists() || var8.length() != par3) {
/*     */         
/* 183 */         var8.getParentFile().mkdirs();
/* 184 */         String var9 = par2Str.replaceAll(" ", "%20");
/* 185 */         downloadResource(par1URL, var8, par3);
/*     */         
/* 187 */         if (getIsClosing()) {
/*     */           return;
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/* 193 */       par2Str = par2Str.replaceFirst("portalgun", "pg");
/*     */       
/* 195 */       if (par2Str.startsWith("sound") && !par2Str.startsWith("sound3"))
/*     */       {
/* 197 */         par2Str = par2Str.replaceFirst("sound", "sound3");
/*     */       }
/* 199 */       this.mc.a(par2Str, var8);
/*     */     }
/* 201 */     catch (Exception var10) {
/*     */       
/* 203 */       var10.printStackTrace();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void downloadResource(URL par1URL, File par2File, long par3) throws IOException {
/* 212 */     byte[] var5 = new byte[4096];
/*     */     
/* 214 */     URLConnection con = par1URL.openConnection();
/* 215 */     con.setConnectTimeout(60000);
/* 216 */     con.setReadTimeout(60000);
/* 217 */     DataInputStream var6 = new DataInputStream(con.getInputStream());
/* 218 */     DataOutputStream var7 = new DataOutputStream(new FileOutputStream(par2File));
/* 219 */     boolean var8 = false;
/*     */ 
/*     */     
/*     */     do {
/*     */       int var9;
/*     */       
/* 225 */       if ((var9 = var6.read(var5)) < 0) {
/*     */         
/* 227 */         var6.close();
/* 228 */         var7.close();
/*     */         
/*     */         return;
/*     */       } 
/* 232 */       var7.write(var5, 0, var9);
/*     */     }
/* 234 */     while (!getIsClosing());
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean getIsClosing() {
/* 239 */     boolean closing = false;
/* 240 */     arf thread = null;
/*     */     
/*     */     try {
/* 243 */       thread = (arf)ObfuscationReflectionHelper.getPrivateValue(Minecraft.class, this.mc, new String[] { "V", "downloadResourcesThread" });
/* 244 */       if (thread != null)
/*     */       {
/* 246 */         closing = ((Boolean)ObfuscationReflectionHelper.getPrivateValue(arf.class, thread, new String[] { "c", "closing" })).booleanValue();
/*     */       }
/*     */     }
/* 249 */     catch (Exception e) {
/*     */       
/* 251 */       PortalGun.console("Forgot to update obfuscation!");
/* 252 */       e.printStackTrace();
/*     */     } 
/* 254 */     return closing;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/thread/ThreadDownloadResources.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */