/*     */ package me.ichun.mods.ichunutil.common.module.techne;
/*     */ 
/*     */ import com.google.gson.Gson;
/*     */ import com.google.gson.JsonSyntaxException;
/*     */ import com.google.gson.annotations.SerializedName;
/*     */ import java.awt.image.BufferedImage;
/*     */ import java.io.ByteArrayInputStream;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.File;
/*     */ import java.io.FileOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.io.InputStream;
/*     */ import java.io.StringWriter;
/*     */ import java.util.Enumeration;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import java.util.zip.ZipEntry;
/*     */ import java.util.zip.ZipFile;
/*     */ import java.util.zip.ZipInputStream;
/*     */ import java.util.zip.ZipOutputStream;
/*     */ import javax.imageio.ImageIO;
/*     */ import javax.xml.parsers.DocumentBuilder;
/*     */ import javax.xml.parsers.DocumentBuilderFactory;
/*     */ import javax.xml.parsers.ParserConfigurationException;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import org.apache.commons.io.IOUtils;
/*     */ import org.w3c.dom.Document;
/*     */ import org.w3c.dom.Node;
/*     */ import org.w3c.dom.NodeList;
/*     */ import org.xml.sax.SAXException;
/*     */ 
/*     */ public class TC2Info {
/*  33 */   public Techne Techne = new Techne();
/*     */   public transient boolean tampered;
/*     */   
/*     */   public class Techne
/*     */   {
/*     */     @SerializedName("@Version")
/*  39 */     public String Version = "2.2";
/*     */     
/*  41 */     public String Author = "NotZeuX";
/*  42 */     public String Name = "";
/*  43 */     public String PreviewImage = "";
/*  44 */     public String ProjectName = "";
/*  45 */     public String ProjectType = "";
/*  46 */     public String Description = "";
/*  47 */     public String DateCreated = "";
/*  48 */     public TC2Info.Model[] Models = new TC2Info.Model[0];
/*     */     
/*  50 */     private String _comment = "Generated using iChunUtil";
/*     */ 
/*     */     
/*     */     public void createNewModelArray(int size) {
/*  54 */       this.Models = new TC2Info.Model[size];
/*  55 */       for (int i = 0; i < this.Models.length; i++)
/*     */       {
/*  57 */         this.Models[i] = new TC2Info.Model();
/*     */       }
/*     */     }
/*     */   }
/*     */   
/*     */   public class Model
/*     */   {
/*  64 */     public TC2Info.ModelInfo Model = new TC2Info.ModelInfo();
/*     */   }
/*     */   
/*     */   public class ModelInfo
/*     */   {
/*  69 */     public String GlScale = "1,1,1";
/*  70 */     public String Name = "";
/*  71 */     public String TextureSize = "64,32"; @SerializedName("@texture")
/*  72 */     public String texture = "texture.png";
/*     */     
/*  74 */     public String BaseClass = "ModelBase";
/*  75 */     public TC2Info.Group Geometry = new TC2Info.Group();
/*     */     
/*     */     public transient BufferedImage image;
/*     */   }
/*     */   
/*     */   public class Group
/*     */   {
/*  82 */     public TC2Info.Circular[] Circular = new TC2Info.Circular[0];
/*  83 */     public TC2Info.Shape[] Shape = new TC2Info.Shape[0];
/*  84 */     public TC2Info.Linear[] Linear = new TC2Info.Linear[0];
/*  85 */     public TC2Info.Null[] Null = new TC2Info.Null[0];
/*     */ 
/*     */     
/*     */     public void createNewShapeArray(int size) {
/*  89 */       this.Shape = new TC2Info.Shape[size];
/*  90 */       for (int i = 0; i < this.Shape.length; i++)
/*     */       {
/*  92 */         this.Shape[i] = new TC2Info.Shape();
/*     */       }
/*     */     }
/*     */ 
/*     */     
/*     */     public void extendNullArray() {
/*  98 */       TC2Info.Null[] nulls = new TC2Info.Null[this.Null.length + 1];
/*  99 */       for (int i = 0; i < this.Null.length; i++)
/*     */       {
/* 101 */         nulls[i] = this.Null[i];
/*     */       }
/* 103 */       nulls[this.Null.length] = new TC2Info.Null();
/* 104 */       this.Null = nulls;
/*     */     } }
/*     */   
/*     */   public class Circular extends Null { public int Count;
/*     */     public int Radius;
/*     */     
/*     */     public Circular() {
/* 111 */       this.Type = "16932820-ef7c-4b4b-bf05-b72063b3d23c";
/* 112 */       this.Name = "Circular Array";
/*     */       
/* 114 */       this.Count = 5;
/* 115 */       this.Radius = 16;
/*     */     } }
/*     */ 
/*     */   
/*     */   public class Shape {
/* 120 */     public int Id = 1; @SerializedName("@Type")
/* 121 */     public String Type = "d9e621f7-957f-4b77-b1ae-20dcd0da7751";
/*     */     @SerializedName("@Name")
/* 123 */     public String Name = "new cube";
/*     */     
/* 125 */     public String IsDecorative = "False";
/* 126 */     public String IsFixed = "False";
/* 127 */     public String IsMirrored = "False";
/* 128 */     public String Position = "0,0,0";
/* 129 */     public String Offset = "0,0,0";
/* 130 */     public String Rotation = "0,0,0";
/* 131 */     public String Size = "1,1,1";
/* 132 */     public String TextureOffset = "0,0"; }
/*     */   
/*     */   public class Linear extends Null { public String Count;
/*     */     public String Spacing;
/*     */     
/*     */     public Linear() {
/* 138 */       this.Type = "fc4f63c9-8296-4c97-abd8-414f20e49bd5";
/* 139 */       this.Name = "Linear Array";
/*     */       
/* 141 */       this.Count = "0,0,0";
/* 142 */       this.Spacing = "0,0,0";
/*     */     } }
/*     */   
/*     */   public class Null {
/*     */     @SerializedName("@Type")
/* 147 */     public String Type = "3b3bb6e5-2f8b-4bbd-8dbb-478b67762fd0";
/*     */     @SerializedName("@Name")
/* 149 */     public String Name = "null element";
/*     */     
/* 151 */     public String Position = "0,0,0";
/* 152 */     public String Rotation = "0,0,0";
/* 153 */     public TC2Info.Group Children = new TC2Info.Group();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static TC2Info readTechneFile(File file) {
/*     */     try {
/* 165 */       ZipFile zipFile = new ZipFile(file);
/* 166 */       Enumeration<? extends ZipEntry> entries = zipFile.entries();
/*     */       
/* 168 */       ZipEntry modelInfo = null;
/* 169 */       HashMap<String, InputStream> images = new HashMap<>();
/*     */       
/* 171 */       boolean tampered = false;
/*     */       
/* 173 */       while (entries.hasMoreElements()) {
/*     */         
/* 175 */         ZipEntry entry = entries.nextElement();
/* 176 */         if (!entry.isDirectory()) {
/*     */           
/* 178 */           if (entry.getName().endsWith(".png") && entry.getCrc() != Long.decode("0xf970c898").longValue())
/*     */           {
/* 180 */             images.put(entry.getName(), zipFile.getInputStream(entry));
/*     */           }
/* 182 */           if (entry.getName().endsWith(".xml") || entry.getName().endsWith(".json"))
/*     */           {
/* 184 */             modelInfo = entry;
/*     */           }
/* 186 */           if (!entry.getName().endsWith(".png") && !entry.getName().endsWith(".xml") && !entry.getName().endsWith(".json"))
/*     */           {
/* 188 */             tampered = true;
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/* 193 */       TC2Info info = null;
/* 194 */       if (modelInfo != null)
/*     */       {
/* 196 */         if (modelInfo.getName().endsWith(".xml")) {
/*     */           
/* 198 */           info = convertTechneFile(zipFile.getInputStream(modelInfo), images);
/*     */         }
/*     */         else {
/*     */           
/* 202 */           info = readTechne2File(zipFile.getInputStream(modelInfo), images);
/*     */         } 
/*     */       }
/*     */       
/* 206 */       zipFile.close();
/*     */       
/* 208 */       if (info != null)
/*     */       {
/* 210 */         info.tampered = tampered;
/*     */       }
/*     */       
/* 213 */       return info;
/*     */     }
/* 215 */     catch (Exception e1) {
/*     */       
/* 217 */       e1.printStackTrace();
/* 218 */       return null;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static TC2Info readTechneFile(InputStream stream) {
/*     */     try {
/* 231 */       ByteArrayOutputStream baos = new ByteArrayOutputStream();
/*     */       
/* 233 */       IOUtils.copy(stream, baos);
/* 234 */       baos.flush();
/*     */       
/* 236 */       ZipInputStream cloneXML = new ZipInputStream(new ByteArrayInputStream(baos.toByteArray()));
/*     */       
/* 238 */       ZipEntry entry = null;
/*     */       
/* 240 */       boolean hasXML = false;
/* 241 */       boolean hasJSON = false;
/* 242 */       while ((entry = cloneXML.getNextEntry()) != null) {
/*     */         
/* 244 */         if (!entry.isDirectory()) {
/*     */           
/* 246 */           if (entry.getName().endsWith(".xml")) {
/*     */             
/* 248 */             hasXML = true;
/*     */             break;
/*     */           } 
/* 251 */           if (entry.getName().endsWith(".json")) {
/*     */             
/* 253 */             hasJSON = true;
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       } 
/* 259 */       entry = null;
/*     */       
/* 261 */       ZipInputStream clonePNG = new ZipInputStream(new ByteArrayInputStream(baos.toByteArray()));
/*     */       
/* 263 */       HashMap<String, InputStream> images = new HashMap<>();
/*     */       
/* 265 */       boolean tampered = false;
/*     */       
/* 267 */       while ((entry = clonePNG.getNextEntry()) != null) {
/*     */         
/* 269 */         if (!entry.isDirectory()) {
/*     */           
/* 271 */           if (entry.getName().endsWith(".png") && !images.containsKey(entry.getName()) && entry.getCrc() != Long.decode("0xf970c898").longValue()) {
/*     */             
/* 273 */             images.put(entry.getName(), clonePNG);
/* 274 */             clonePNG = new ZipInputStream(new ByteArrayInputStream(baos.toByteArray())); continue;
/*     */           } 
/* 276 */           if (!entry.getName().endsWith(".png") && !entry.getName().endsWith(".xml") && !entry.getName().endsWith(".json"))
/*     */           {
/* 278 */             tampered = true;
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/* 283 */       stream.close();
/*     */       
/* 285 */       if (!images.isEmpty()) {
/*     */         
/* 287 */         if (hasXML) {
/*     */           
/* 289 */           TC2Info info = convertTechneFile(cloneXML, images);
/* 290 */           if (info != null)
/*     */           {
/* 292 */             info.tampered = tampered;
/*     */           }
/* 294 */           return info;
/*     */         } 
/* 296 */         if (hasJSON) {
/*     */           
/* 298 */           TC2Info info = readTechne2File(cloneXML, images);
/* 299 */           if (info != null)
/*     */           {
/* 301 */             info.tampered = tampered;
/*     */           }
/* 303 */           return info;
/*     */         } 
/*     */       } 
/* 306 */       return null;
/*     */     }
/* 308 */     catch (Exception e1) {
/*     */       
/* 310 */       return null;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static TC2Info convertTechneFile(InputStream xml, HashMap<String, InputStream> images) throws IOException, ParserConfigurationException, SAXException {
/* 319 */     if (xml == null || images == null)
/*     */     {
/* 321 */       return null;
/*     */     }
/*     */     
/* 324 */     TC2Info info = new TC2Info();
/*     */     
/* 326 */     DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
/*     */     
/* 328 */     Document doc = builder.parse(xml);
/*     */     
/* 330 */     info.Techne.Version = doc.getElementsByTagName("Techne").item(0).getAttributes().item(0).getNodeValue();
/* 331 */     info.Techne.Author = doc.getElementsByTagName("Author").item(0).getTextContent().equals("ZeuX") ? "NotZeux" : doc.getElementsByTagName("Techne").item(0).getTextContent();
/* 332 */     info.Techne.Name = doc.getElementsByTagName("Name").item(0).getTextContent();
/* 333 */     info.Techne.PreviewImage = doc.getElementsByTagName("PreviewImage").item(0).getTextContent();
/* 334 */     info.Techne.ProjectName = doc.getElementsByTagName("ProjectName").item(0).getTextContent();
/* 335 */     info.Techne.ProjectType = doc.getElementsByTagName("ProjectType").item(0).getTextContent();
/* 336 */     info.Techne.Description = doc.getElementsByTagName("Description").item(0).getTextContent();
/* 337 */     info.Techne.DateCreated = doc.getElementsByTagName("DateCreated").item(0).getTextContent();
/*     */     
/* 339 */     NodeList list = doc.getElementsByTagName("Model");
/*     */     
/* 341 */     info.Techne.createNewModelArray(list.getLength());
/*     */     
/* 343 */     int id = 1;
/*     */     
/* 345 */     for (int i = 0; i < list.getLength(); i++) {
/*     */       
/* 347 */       Model model = info.Techne.Models[i];
/*     */       
/* 349 */       Node node = list.item(i);
/*     */       
/* 351 */       for (int j = 0; j < node.getAttributes().getLength(); j++) {
/*     */         
/* 353 */         Node attribute = node.getAttributes().item(j);
/*     */         
/* 355 */         if (attribute.getNodeName().equals("texture")) {
/*     */           
/* 357 */           model.Model.texture = attribute.getNodeValue();
/*     */           
/* 359 */           InputStream stream = images.get(model.Model.texture);
/* 360 */           if (stream != null)
/*     */           {
/* 362 */             model.Model.image = ImageIO.read(stream);
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/* 367 */       Node Geometry = null;
/* 368 */       int shapeCount = 0;
/* 369 */       for (int k = 0; k < node.getChildNodes().getLength(); k++) {
/*     */         
/* 371 */         Node child = node.getChildNodes().item(k);
/* 372 */         if (child.getNodeName().equals("GlScale")) {
/*     */           
/* 374 */           model.Model.GlScale = child.getTextContent();
/*     */         }
/* 376 */         else if (child.getNodeName().equals("Name")) {
/*     */           
/* 378 */           model.Model.Name = child.getTextContent();
/*     */         }
/* 380 */         else if (child.getNodeName().equals("TextureSize")) {
/*     */           
/* 382 */           model.Model.TextureSize = child.getTextContent();
/*     */         }
/* 384 */         else if (child.getNodeName().equals("BaseClass")) {
/*     */           
/* 386 */           model.Model.BaseClass = child.getTextContent();
/*     */         }
/* 388 */         else if (child.getNodeName().equals("Geometry")) {
/*     */           
/* 390 */           id = createShapesFromNode(id, child, model.Model.Geometry);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 395 */     xml.close();
/*     */     
/* 397 */     for (Map.Entry<String, InputStream> img : images.entrySet())
/*     */     {
/* 399 */       ((InputStream)img.getValue()).close();
/*     */     }
/*     */     
/* 402 */     return info;
/*     */   }
/*     */ 
/*     */   
/*     */   private static int createShapesFromNode(int id, Node node, Group group) {
/* 407 */     int shapeCount = 0;
/* 408 */     for (int l = 0; l < node.getChildNodes().getLength(); l++) {
/*     */       
/* 410 */       Node child = node.getChildNodes().item(l);
/* 411 */       if (child.getNodeName().equals("Shape")) {
/*     */         
/* 413 */         for (int j = 0; j < child.getAttributes().getLength(); j++)
/*     */         {
/* 415 */           Node attribute = child.getAttributes().item(j);
/* 416 */           if (attribute.getNodeName().equalsIgnoreCase("type") && (attribute.getNodeValue().equalsIgnoreCase("d9e621f7-957f-4b77-b1ae-20dcd0da7751") || attribute.getNodeValue().equalsIgnoreCase("de81aa14-bd60-4228-8d8d-5238bcd3caaa")))
/*     */           {
/* 418 */             shapeCount++;
/*     */           }
/*     */         }
/*     */       
/* 422 */       } else if (child.getNodeName().equals("Folder") || child.getNodeName().equals("Piece")) {
/*     */         
/* 424 */         group.extendNullArray();
/* 425 */         for (int j = 0; j < child.getAttributes().getLength(); j++) {
/*     */           
/* 427 */           Node attribute = child.getAttributes().item(j);
/* 428 */           if (attribute.getNodeName().equals("Name"))
/*     */           {
/* 430 */             (group.Null[group.Null.length - 1]).Name = attribute.getNodeValue();
/*     */           }
/*     */         } 
/* 433 */         if (child.getNodeName().equals("Piece"))
/*     */         {
/* 435 */           for (int i = 0; i < child.getChildNodes().getLength(); i++) {
/*     */             
/* 437 */             if (child.getChildNodes().item(i).equals("Position"))
/*     */             {
/* 439 */               (group.Null[group.Null.length - 1]).Position = child.getChildNodes().item(i).getTextContent();
/*     */             }
/*     */           } 
/*     */         }
/* 443 */         createShapesFromNode(id, child, (group.Null[group.Null.length - 1]).Children);
/*     */       } 
/*     */     } 
/*     */     
/* 447 */     group.createNewShapeArray(shapeCount);
/*     */     
/* 449 */     int shapeNum = 0;
/* 450 */     for (int k = 0; k < node.getChildNodes().getLength(); k++) {
/*     */       
/* 452 */       Node child = node.getChildNodes().item(k);
/* 453 */       if (child.getNodeName().equals("Shape"))
/*     */       {
/* 455 */         for (int j = 0; j < child.getAttributes().getLength(); j++) {
/*     */           
/* 457 */           Node attribute = child.getAttributes().item(j);
/* 458 */           if (attribute.getNodeName().equals("type") && (attribute.getNodeValue().equalsIgnoreCase("d9e621f7-957f-4b77-b1ae-20dcd0da7751") || attribute.getNodeValue().equalsIgnoreCase("de81aa14-bd60-4228-8d8d-5238bcd3caaa")) && shapeNum < shapeCount) {
/*     */             
/* 460 */             Shape shape = group.Shape[shapeNum];
/* 461 */             shape.Id = id++;
/*     */             
/* 463 */             for (int jj = 0; jj < child.getAttributes().getLength(); jj++) {
/*     */               
/* 465 */               Node attribute1 = child.getAttributes().item(jj);
/* 466 */               if (attribute1.getNodeName().equals("name")) {
/*     */                 
/* 468 */                 shape.Name = attribute1.getNodeValue();
/*     */                 
/*     */                 break;
/*     */               } 
/*     */             } 
/* 473 */             for (int kk = 0; kk < child.getChildNodes().getLength(); kk++) {
/*     */               
/* 475 */               Node child1 = child.getChildNodes().item(kk);
/* 476 */               if (child1.getNodeName().equals("IsDecorative")) {
/*     */                 
/* 478 */                 shape.IsDecorative = child1.getTextContent();
/*     */               }
/* 480 */               else if (child1.getNodeName().equals("IsFixed")) {
/*     */                 
/* 482 */                 shape.IsFixed = child1.getTextContent();
/*     */               }
/* 484 */               else if (child1.getNodeName().equals("IsMirrored")) {
/*     */                 
/* 486 */                 shape.IsMirrored = child1.getTextContent();
/*     */               }
/* 488 */               else if (child1.getNodeName().equals("Offset")) {
/*     */                 
/* 490 */                 shape.Offset = child1.getTextContent();
/*     */               }
/* 492 */               else if (child1.getNodeName().equals("Position")) {
/*     */                 
/* 494 */                 shape.Position = child1.getTextContent();
/*     */               }
/* 496 */               else if (child1.getNodeName().equals("Rotation")) {
/*     */                 
/* 498 */                 String[] rotation = child1.getTextContent().split(",");
/* 499 */                 shape.Rotation = (rotation[0].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[0])))) + "," + (rotation[1].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[1])))) + "," + (rotation[2].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[2]))));
/*     */               }
/* 501 */               else if (child1.getNodeName().equals("Size")) {
/*     */                 
/* 503 */                 shape.Size = child1.getTextContent();
/*     */               }
/* 505 */               else if (child1.getNodeName().equals("TextureOffset")) {
/*     */                 
/* 507 */                 shape.TextureOffset = child1.getTextContent();
/*     */               } 
/*     */             } 
/* 510 */             shapeNum++;
/*     */           } 
/*     */         } 
/*     */       }
/*     */     } 
/* 515 */     return id;
/*     */   }
/*     */   
/*     */   public static TC2Info readTechne2File(InputStream json, HashMap<String, InputStream> images) throws IOException {
/*     */     TC2Info info;
/* 520 */     if (json == null || images == null)
/*     */     {
/* 522 */       return null;
/*     */     }
/*     */     
/* 525 */     StringWriter writer = new StringWriter();
/* 526 */     IOUtils.copy(json, writer);
/* 527 */     String jsonString = writer.toString();
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     try {
/* 533 */       info = (TC2Info)(new Gson()).fromJson(jsonString, TC2Info.class);
/*     */     }
/* 535 */     catch (JsonSyntaxException e) {
/*     */       
/* 537 */       info = ((TC1Json)(new Gson()).fromJson(jsonString.replaceAll("\000", ""), TC1Json.class)).toTC2Info();
/*     */     } 
/*     */     
/* 540 */     if (info != null)
/*     */     {
/* 542 */       for (Model model : info.Techne.Models) {
/*     */         
/* 544 */         InputStream stream = images.get(model.Model.texture);
/* 545 */         if (stream != null) {
/*     */           
/* 547 */           model.Model.image = ImageIO.read(stream);
/* 548 */           stream.close();
/*     */         } 
/*     */       } 
/*     */     }
/*     */     
/* 553 */     json.close();
/*     */     
/* 555 */     for (Map.Entry<String, InputStream> img : images.entrySet())
/*     */     {
/* 557 */       ((InputStream)img.getValue()).close();
/*     */     }
/* 559 */     return info;
/*     */   }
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
/*     */   public boolean saveAsFile(File file, boolean overwrite) {
/*     */     try {
/* 575 */       if (!overwrite && file.exists())
/*     */       {
/* 577 */         return false;
/*     */       }
/*     */       
/* 580 */       file.getParentFile().mkdirs();
/*     */       
/* 582 */       ZipOutputStream out = new ZipOutputStream(new FileOutputStream(file));
/* 583 */       out.setLevel(0);
/* 584 */       ZipEntry entry = new ZipEntry("model.json");
/*     */       
/* 586 */       out.putNextEntry(entry);
/*     */       
/* 588 */       byte[] data = (new Gson()).toJson(this).getBytes();
/* 589 */       out.write(data, 0, data.length);
/* 590 */       out.closeEntry();
/*     */       
/* 592 */       for (Model model : this.Techne.Models) {
/*     */         
/* 594 */         if (model.Model.image != null) {
/*     */           
/* 596 */           entry = new ZipEntry(model.Model.texture);
/* 597 */           out.putNextEntry(entry);
/*     */           
/* 599 */           ImageIO.write(model.Model.image, "png", out);
/*     */           
/* 601 */           out.closeEntry();
/*     */         } 
/*     */       } 
/*     */       
/* 605 */       out.close();
/* 606 */       return true;
/*     */     }
/* 608 */     catch (Exception e) {
/*     */       
/* 610 */       iChunUtil.LOGGER.warn("Failed to save Techne 2 Model.");
/* 611 */       e.printStackTrace();
/* 612 */       return false;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/techne/TC2Info.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */