/*     */ package me.ichun.mods.ichunutil.common.module.tabula.formats.types;
/*     */ 
/*     */ import com.google.gson.Gson;
/*     */ import com.google.gson.JsonSyntaxException;
/*     */ import java.io.File;
/*     */ import java.io.IOException;
/*     */ import java.io.InputStream;
/*     */ import java.io.StringWriter;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Enumeration;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import java.util.zip.ZipEntry;
/*     */ import java.util.zip.ZipFile;
/*     */ import javax.imageio.ImageIO;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.ProjectInfo;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.TechneConverter;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeGroup;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeInfo;
/*     */ import me.ichun.mods.ichunutil.common.module.techne.TC1Json;
/*     */ import me.ichun.mods.ichunutil.common.module.techne.TC2Info;
/*     */ import org.apache.commons.io.IOUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ImportTabula
/*     */   extends Importer
/*     */ {
/*     */   public ProjectInfo createProjectInfo(File file) {
/*     */     try {
/*  33 */       ZipFile zipFile = new ZipFile(file);
/*  34 */       Enumeration<? extends ZipEntry> entries = zipFile.entries();
/*     */       
/*  36 */       ZipEntry modelInfo = null;
/*  37 */       HashMap<String, InputStream> images = new HashMap<>();
/*     */       
/*  39 */       boolean tampered = false;
/*     */       
/*  41 */       while (entries.hasMoreElements()) {
/*     */         
/*  43 */         ZipEntry entry = entries.nextElement();
/*  44 */         if (!entry.isDirectory()) {
/*     */           
/*  46 */           if (entry.getName().endsWith(".png") && entry.getCrc() != Long.decode("0xf970c898").longValue())
/*     */           {
/*  48 */             images.put(entry.getName(), zipFile.getInputStream(entry));
/*     */           }
/*  50 */           if (entry.getName().endsWith(".xml") || entry.getName().endsWith(".json"))
/*     */           {
/*  52 */             modelInfo = entry;
/*     */           }
/*  54 */           if (!entry.getName().endsWith(".png") && !entry.getName().endsWith(".xml") && !entry.getName().endsWith(".json"))
/*     */           {
/*  56 */             tampered = true;
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/*  61 */       ProjectInfo info = null;
/*  62 */       if (modelInfo != null)
/*     */       {
/*  64 */         if (modelInfo.getName().endsWith(".xml")) {
/*     */           
/*  66 */           info = convertTechneFile(TC2Info.convertTechneFile(zipFile.getInputStream(modelInfo), images), file.getName());
/*     */         }
/*     */         else {
/*     */           
/*  70 */           info = readModelFile(zipFile.getInputStream(modelInfo), images, file.getName());
/*     */         } 
/*     */       }
/*     */       
/*  74 */       zipFile.close();
/*     */       
/*  76 */       if (tampered) {
/*     */         
/*  78 */         info.tampered = true;
/*  79 */         iChunUtil.LOGGER.warn(file.getName() + " is a tampered model file.");
/*     */       } 
/*     */       
/*  82 */       return info;
/*     */     }
/*  84 */     catch (Exception e1) {
/*     */       
/*  86 */       e1.printStackTrace();
/*  87 */       return null;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int getProjectVersion() {
/*  94 */     return 4;
/*     */   }
/*     */ 
/*     */   
/*     */   public static ProjectInfo convertTechneFile(TC2Info tc2Info, String fileName) {
/*  99 */     if (tc2Info == null)
/*     */     {
/* 101 */       return null;
/*     */     }
/*     */     
/* 104 */     ProjectInfo project = new ProjectInfo(fileName, "TechneToTabulaImporter");
/*     */     
/* 106 */     project.projVersion = 4;
/* 107 */     if (!tc2Info.Techne.Author.equals("ZeuX") && !tc2Info.Techne.Author.equals("NotZeux"))
/*     */     {
/* 109 */       project.authorName = tc2Info.Techne.Author;
/*     */     }
/*     */     
/* 112 */     float scaleX = 1.0F;
/* 113 */     float scaleY = 1.0F;
/* 114 */     float scaleZ = 1.0F;
/*     */     
/* 116 */     for (TC2Info.Model model : tc2Info.Techne.Models) {
/*     */ 
/*     */       
/*     */       try {
/* 120 */         String[] textureSize = model.Model.TextureSize.split(",");
/* 121 */         project.textureWidth = Integer.parseInt(textureSize[0]);
/* 122 */         project.textureHeight = Integer.parseInt(textureSize[1]);
/*     */         
/* 124 */         if (project.bufferedTexture == null)
/*     */         {
/* 126 */           project.bufferedTexture = model.Model.image;
/*     */         }
/*     */         
/* 129 */         String[] scale = model.Model.GlScale.split(",");
/* 130 */         scaleX = Float.parseFloat(scale[0]);
/* 131 */         scaleY = Float.parseFloat(scale[1]);
/* 132 */         scaleZ = Float.parseFloat(scale[2]);
/*     */         
/* 134 */         boolean degrees = determineAngleType(model.Model.Geometry);
/* 135 */         project.cubeCount += exploreTC2Info(project.cubes, project.cubeGroups, model.Model.Geometry, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, scaleX, scaleY, scaleZ, degrees);
/*     */       }
/* 137 */       catch (NumberFormatException e) {
/*     */         
/* 139 */         iChunUtil.LOGGER.warn("Error parsing Techne 2 model for Tabula: Invalid number");
/* 140 */         e.printStackTrace();
/*     */       }
/* 142 */       catch (ArrayIndexOutOfBoundsException e) {
/*     */         
/* 144 */         iChunUtil.LOGGER.warn("Error parsing Techne 2 model for Tabula: Array too short");
/*     */       } 
/*     */     } 
/*     */     
/* 148 */     return project;
/*     */   }
/*     */ 
/*     */   
/*     */   private static boolean determineAngleType(TC2Info.Group geometry) {
/* 153 */     boolean degrees = false;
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
/* 185 */     return degrees;
/*     */   }
/*     */ 
/*     */   
/*     */   private static int exploreTC2Info(ArrayList<CubeInfo> cubes, ArrayList<CubeGroup> groups, TC2Info.Group geometry, double posX, double posY, double posZ, double rotX, double rotY, double rotZ, float scaleX, float scaleY, float scaleZ, boolean isDegrees) {
/* 190 */     int cubeCount = 0;
/* 191 */     if (geometry.Shape != null)
/*     */     {
/* 193 */       for (TC2Info.Shape shape : geometry.Shape) {
/*     */         TechneConverter.Rotation rotation;
/* 195 */         CubeInfo info = new CubeInfo((shape.Name == null) ? ("shape" + Integer.toString(cubeCount + 1)) : shape.Name);
/*     */         
/* 197 */         String[] textureOffset = shape.TextureOffset.split(",");
/* 198 */         info.txOffset = new int[] { Integer.parseInt(textureOffset[0]), Integer.parseInt(textureOffset[1]) };
/* 199 */         info.txMirror = !shape.IsMirrored.equals("False");
/*     */         
/* 201 */         String[] pos = shape.Position.split(",");
/* 202 */         String[] rot = shape.Rotation.split(",");
/* 203 */         String[] size = shape.Size.split(",");
/* 204 */         String[] offset = { "0", "0", "0" };
/* 205 */         if (shape.Offset != null)
/*     */         {
/* 207 */           offset = shape.Offset.split(",");
/*     */         }
/* 209 */         info.position = new double[] { Float.parseFloat(pos[0]) + posX, Float.parseFloat(pos[1]) + posY, Float.parseFloat(pos[2]) + posZ };
/* 210 */         info.offset = new double[] { Float.parseFloat(offset[0]), Float.parseFloat(offset[1]), Float.parseFloat(offset[2]) };
/* 211 */         info.dimensions = new int[] { Integer.parseInt(size[0]), Integer.parseInt(size[1]), Integer.parseInt(size[2]) };
/*     */         
/* 213 */         double rX = Float.parseFloat(rot[0]) + rotX;
/* 214 */         double rY = Float.parseFloat(rot[1]) + rotY;
/* 215 */         double rZ = Float.parseFloat(rot[2]) + rotZ;
/*     */ 
/*     */         
/* 218 */         if (isDegrees) {
/*     */           
/* 220 */           rotation = TechneConverter.fromTechne(TechneConverter.Rotation.createFromDegrees(rX, rY, rZ));
/*     */         }
/*     */         else {
/*     */           
/* 224 */           rotation = TechneConverter.fromTechne(TechneConverter.Rotation.createFromRadians(rX, rY, rZ));
/*     */         } 
/* 226 */         info.rotation = new double[] { rotation.getDegreesX(), rotation.getDegreesY(), rotation.getDegreesZ() };
/* 227 */         info.scale = new double[] { scaleX, scaleY, scaleZ };
/*     */         
/* 229 */         cubes.add(info);
/*     */         
/* 231 */         cubeCount++;
/*     */       } 
/*     */     }
/* 234 */     if (geometry.Null != null)
/*     */     {
/* 236 */       for (TC2Info.Null nul : geometry.Null) {
/*     */         
/* 238 */         CubeGroup group = new CubeGroup(nul.Name);
/* 239 */         groups.add(group);
/* 240 */         String[] pos = nul.Position.split(",");
/* 241 */         String[] rot = nul.Rotation.split(",");
/* 242 */         cubeCount += exploreTC2Info(group.cubes, group.cubeGroups, nul.Children, Float.parseFloat(pos[0]), Float.parseFloat(pos[1]), Float.parseFloat(pos[2]), Float.parseFloat(rot[0]), Float.parseFloat(rot[1]), Float.parseFloat(rot[2]), scaleX, scaleY, scaleZ, isDegrees);
/*     */       } 
/*     */     }
/* 245 */     return cubeCount;
/*     */   }
/*     */ 
/*     */   
/*     */   public static ProjectInfo readModelFile(InputStream json, HashMap<String, InputStream> images, String fileName) throws IOException {
/* 250 */     if (json == null || images == null)
/*     */     {
/* 252 */       return null;
/*     */     }
/*     */     
/* 255 */     StringWriter writer = new StringWriter();
/* 256 */     IOUtils.copy(json, writer);
/* 257 */     String jsonString = writer.toString();
/*     */     
/* 259 */     ProjectInfo project = null;
/*     */     
/* 261 */     if ((jsonString.contains("\"Techne\"") || jsonString.contains("\"\000T\000e\000c\000h\000n\000e\000\"")) && (jsonString.contains("@Version") || jsonString.contains("\000@\000V\000e\000r\000s\000i\000o\000n\000")) && !jsonString.contains("TechneToTabulaImporter")) {
/*     */       TC2Info info;
/*     */ 
/*     */ 
/*     */       
/*     */       try {
/* 267 */         info = (TC2Info)(new Gson()).fromJson(jsonString, TC2Info.class);
/*     */       }
/* 269 */       catch (JsonSyntaxException e1) {
/*     */         
/* 271 */         info = ((TC1Json)(new Gson()).fromJson(jsonString.replaceAll("\000", ""), TC1Json.class)).toTC2Info();
/*     */       } 
/* 273 */       if (info != null)
/*     */       {
/* 275 */         for (TC2Info.Model model : info.Techne.Models) {
/*     */           
/* 277 */           InputStream stream = images.get(model.Model.texture);
/* 278 */           if (stream != null) {
/*     */             
/* 280 */             model.Model.image = ImageIO.read(stream);
/* 281 */             stream.close();
/*     */           } 
/*     */         } 
/*     */         
/* 285 */         project = convertTechneFile(info, fileName);
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 290 */       project = (ProjectInfo)(new Gson()).fromJson(jsonString, ProjectInfo.class);
/*     */       
/* 292 */       InputStream stream = images.get("texture.png");
/* 293 */       if (stream != null) {
/*     */         
/* 295 */         project.bufferedTexture = ImageIO.read(stream);
/* 296 */         stream.close();
/*     */       } 
/*     */     } 
/*     */     
/* 300 */     json.close();
/*     */     
/* 302 */     for (Map.Entry<String, InputStream> img : images.entrySet())
/*     */     {
/* 304 */       ((InputStream)img.getValue()).close();
/*     */     }
/* 306 */     return project;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/formats/types/ImportTabula.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */