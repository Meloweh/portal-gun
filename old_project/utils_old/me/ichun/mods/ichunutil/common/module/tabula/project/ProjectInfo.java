/*     */ package me.ichun.mods.ichunutil.common.module.tabula.project;
/*     */ 
/*     */ import com.google.gson.Gson;
/*     */ import java.awt.image.BufferedImage;
/*     */ import java.io.File;
/*     */ import java.io.FileOutputStream;
/*     */ import java.io.InputStream;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collection;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import java.util.stream.Collectors;
/*     */ import java.util.zip.ZipEntry;
/*     */ import java.util.zip.ZipOutputStream;
/*     */ import javax.imageio.ImageIO;
/*     */ import me.ichun.mods.ichunutil.client.model.util.ModelHelper;
/*     */ import me.ichun.mods.ichunutil.client.module.tabula.model.ModelBaseDummy;
/*     */ import me.ichun.mods.ichunutil.client.module.tabula.model.ModelInfo;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.Animation;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeGroup;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeInfo;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelBox;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ import net.minecraft.client.model.PositionTextureVertex;
/*     */ import net.minecraft.client.model.TextureOffset;
/*     */ import net.minecraft.client.renderer.texture.TextureUtil;
/*     */ import net.minecraft.client.resources.IResource;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ public class ProjectInfo
/*     */ {
/*     */   public static final int IDENTIFIER_LENGTH = 20;
/*     */   public static final int PROJ_VERSION = 4;
/*     */   public transient String identifier;
/*     */   public transient File saveFile;
/*     */   public transient String saveFileMd5;
/*     */   public transient boolean saved;
/*     */   public transient boolean tampered;
/*     */   public transient int lastAutosave;
/*     */   public transient boolean autosaved;
/*  46 */   public transient float cameraFov = 30.0F;
/*  47 */   public transient float cameraZoom = 1.0F;
/*     */   
/*     */   public transient float cameraYaw;
/*     */   
/*     */   public transient float cameraPitch;
/*     */   public transient float cameraOffsetX;
/*     */   public transient float cameraOffsetY;
/*     */   public transient boolean ignoreNextImage;
/*     */   public transient File textureFile;
/*     */   public transient String textureFileMd5;
/*     */   public transient BufferedImage bufferedTexture;
/*  58 */   public transient int bufferedTextureId = -1;
/*     */   
/*     */   public transient boolean destroyed;
/*     */   
/*     */   public transient ArrayList<String> states;
/*     */   
/*     */   public transient int lastState;
/*     */   
/*     */   public transient int switchState;
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public transient ModelBaseDummy model;
/*     */   
/*     */   public transient ProjectInfo ghostModel;
/*     */   
/*     */   public String modelName;
/*     */   public String authorName;
/*     */   public int projVersion;
/*     */   public ArrayList<String> metadata;
/*  77 */   public int textureWidth = 64;
/*  78 */   public int textureHeight = 32;
/*     */   
/*  80 */   public double[] scale = new double[] { 1.0D, 1.0D, 1.0D };
/*     */   
/*     */   public ArrayList<CubeGroup> cubeGroups;
/*     */   
/*     */   public ArrayList<CubeInfo> cubes;
/*     */   
/*     */   public ArrayList<Animation> anims;
/*     */   
/*     */   public int cubeCount;
/*     */   
/*     */   public ProjectInfo() {
/*  91 */     this.modelName = "";
/*  92 */     this.authorName = "";
/*  93 */     this.metadata = new ArrayList<>();
/*  94 */     this.cameraFov = 30.0F;
/*  95 */     this.cameraZoom = 1.0F;
/*  96 */     this.cubeGroups = new ArrayList<>();
/*  97 */     this.cubes = new ArrayList<>();
/*  98 */     this.anims = new ArrayList<>();
/*     */     
/* 100 */     this.states = new ArrayList<>();
/* 101 */     this.switchState = -1;
/*     */   }
/*     */ 
/*     */   
/*     */   public ProjectInfo(String name, String author) {
/* 106 */     this();
/* 107 */     this.modelName = name;
/* 108 */     this.authorName = author;
/*     */     
/* 110 */     this.cubeGroups = new ArrayList<>();
/* 111 */     this.cubes = new ArrayList<>();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getAsJson() {
/* 117 */     Gson gson = new Gson();
/*     */     
/* 119 */     return gson.toJson(this);
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void initClient() {
/* 125 */     this.model = new ModelBaseDummy(this);
/*     */ 
/*     */     
/* 128 */     this.cubeGroups.forEach(this::createGroupCubes);
/* 129 */     this.model.cubes.addAll((Collection)this.cubes.stream().map(cube -> cube.createModel((ModelBase)this.model)).collect(Collectors.toList()));
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void destroy() {
/* 135 */     if (this.model != null && !this.destroyed) {
/*     */       
/* 137 */       this.destroyed = true;
/* 138 */       for (int i = this.model.cubes.size() - 1; i >= 0; i--)
/*     */       {
/* 140 */         this.model.removeCubeInfo(this.model.cubes.get(i));
/*     */       }
/* 142 */       this.model.rotationPoint.destroy();
/* 143 */       this.model.rotationControls.destroy();
/* 144 */       this.model.sizeControls.destroy();
/*     */       
/* 146 */       if (this.bufferedTextureId != -1)
/*     */       {
/* 148 */         TextureUtil.func_147942_a(this.bufferedTextureId);
/*     */       }
/*     */     } 
/* 151 */     if (this.ghostModel != null)
/*     */     {
/* 153 */       this.ghostModel.destroy();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public ArrayList<CubeInfo> getAllCubes() {
/* 159 */     ArrayList<CubeInfo> cubes = new ArrayList<>();
/* 160 */     addAllCubes(cubes, this.cubes);
/* 161 */     addAllCubesFromGroups(cubes, this.cubeGroups);
/* 162 */     return cubes;
/*     */   }
/*     */ 
/*     */   
/*     */   public void addAllCubes(ArrayList<CubeInfo> list, ArrayList<CubeInfo> cubes) {
/* 167 */     list.addAll(cubes);
/* 168 */     for (CubeInfo cube : cubes)
/*     */     {
/* 170 */       addAllCubes(list, cube.getChildren());
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void addAllCubesFromGroups(ArrayList<CubeInfo> list, ArrayList<CubeGroup> groups) {
/* 176 */     for (CubeGroup group : groups) {
/*     */       
/* 178 */       addAllCubes(list, group.cubes);
/* 179 */       addAllCubesFromGroups(list, group.cubeGroups);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void createNewGroup() {
/* 185 */     this.cubeGroups.add(new CubeGroup("Group"));
/*     */   }
/*     */ 
/*     */   
/*     */   public void createNewCube() {
/* 190 */     this.cubeCount++;
/* 191 */     this.cubes.add(new CubeInfo("shape" + Integer.toString(this.cubeCount)));
/*     */   }
/*     */ 
/*     */   
/*     */   public void createNewAnimation(String name, boolean loop) {
/* 196 */     Animation anim = new Animation(name);
/* 197 */     anim.loops = loop;
/*     */     
/* 199 */     this.anims.add(anim);
/*     */   }
/*     */   
/*     */   private void createGroupCubes(CubeGroup group) {
/*     */     int i;
/* 204 */     for (i = 0; i < group.cubeGroups.size(); i++)
/*     */     {
/* 206 */       createGroupCubes(group.cubeGroups.get(i));
/*     */     }
/* 208 */     for (i = 0; i < group.cubes.size(); i++)
/*     */     {
/* 210 */       this.model.cubes.add(((CubeInfo)group.cubes.get(i)).createModel((ModelBase)this.model));
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public Object getObjectByIdent(String ident) {
/* 216 */     Object obj = null;
/* 217 */     for (CubeInfo inf : this.cubes) {
/*     */       
/* 219 */       if (obj == null)
/*     */       {
/* 221 */         obj = findObjectInCube(ident, inf);
/*     */       }
/*     */     } 
/* 224 */     for (CubeGroup group1 : this.cubeGroups) {
/*     */       
/* 226 */       if (obj == null)
/*     */       {
/* 228 */         obj = findObjectInGroup(ident, group1);
/*     */       }
/*     */     } 
/* 231 */     return obj;
/*     */   }
/*     */ 
/*     */   
/*     */   public Object findObjectInCube(String ident, CubeInfo cube) {
/* 236 */     if (cube.identifier.equals(ident))
/*     */     {
/* 238 */       return cube;
/*     */     }
/* 240 */     Object obj = null;
/* 241 */     for (CubeInfo inf : cube.getChildren()) {
/*     */       
/* 243 */       if (obj == null)
/*     */       {
/* 245 */         obj = findObjectInCube(ident, inf);
/*     */       }
/*     */     } 
/* 248 */     return obj;
/*     */   }
/*     */ 
/*     */   
/*     */   public Object findObjectInGroup(String ident, CubeGroup group) {
/* 253 */     if (group.identifier.equals(ident))
/*     */     {
/* 255 */       return group;
/*     */     }
/* 257 */     Object obj = null;
/* 258 */     for (CubeInfo inf : group.cubes) {
/*     */       
/* 260 */       if (obj == null)
/*     */       {
/* 262 */         obj = findObjectInCube(ident, inf);
/*     */       }
/*     */     } 
/* 265 */     for (CubeGroup group1 : group.cubeGroups) {
/*     */       
/* 267 */       if (obj == null)
/*     */       {
/* 269 */         obj = findObjectInGroup(ident, group1);
/*     */       }
/*     */     } 
/* 272 */     return obj;
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean importModel(ModelInfo model, boolean texture) {
/* 278 */     for (Map.Entry<String, ModelRenderer> e : (Iterable<Map.Entry<String, ModelRenderer>>)model.modelList.entrySet()) {
/*     */       
/* 280 */       ModelRenderer rend = e.getValue();
/*     */       
/* 282 */       if (this.cubes.isEmpty()) {
/*     */         
/* 284 */         this.textureHeight = (int)rend.field_78799_b;
/* 285 */         this.textureWidth = (int)rend.field_78801_a;
/*     */       } 
/*     */       
/* 288 */       CubeInfo firstCreated = null;
/*     */ 
/*     */ 
/*     */       
/* 292 */       CubeInfo info = new CubeInfo(e.getKey());
/*     */       
/* 294 */       info.dimensions[2] = 0; info.dimensions[1] = 0; info.dimensions[0] = 0;
/* 295 */       info.scale[2] = 1.0D; info.scale[1] = 1.0D; info.scale[0] = 1.0D;
/*     */       
/* 297 */       this.cubeCount++;
/* 298 */       this.cubes.add(info);
/* 299 */       firstCreated = info;
/*     */ 
/*     */ 
/*     */       
/* 303 */       for (int j = 0; j < rend.field_78804_l.size(); j++) {
/*     */         
/* 305 */         ModelBox box = rend.field_78804_l.get(j);
/* 306 */         CubeInfo cubeInfo = ModelHelper.createCubeInfoFromModelBox(rend, box, (box.field_78247_g != null) ? box.field_78247_g.substring(box.field_78247_g.lastIndexOf(".") + 1) : ((String)e.getKey() + ((rend.field_78804_l.size() == 1) ? "" : (" - " + j))));
/*     */         
/* 308 */         this.cubeCount++;
/* 309 */         this.cubes.add(cubeInfo);
/* 310 */         if (firstCreated == null)
/*     */         {
/* 312 */           firstCreated = cubeInfo;
/*     */         }
/*     */       } 
/*     */       
/* 316 */       if (firstCreated != null)
/*     */       {
/* 318 */         createChildren(e.getKey(), rend, firstCreated);
/*     */       }
/*     */     } 
/* 321 */     if (texture)
/*     */     {
/* 323 */       if (model.texture != null) {
/*     */         
/* 325 */         InputStream inputstream = null;
/*     */         
/*     */         try {
/* 328 */           IResource iresource = (Minecraft.func_71410_x()).field_110451_am.func_110536_a(model.texture);
/* 329 */           inputstream = iresource.func_110527_b();
/* 330 */           this.bufferedTexture = ImageIO.read(inputstream);
/*     */           
/* 332 */           if (this.bufferedTexture != null)
/*     */           {
/* 334 */             Iterator<Map.Entry<String, ModelRenderer>> iterator = model.modelList.entrySet().iterator(); if (iterator.hasNext()) { Map.Entry<String, ModelRenderer> e = iterator.next();
/*     */               
/* 336 */               ModelRenderer rend = e.getValue();
/*     */               
/* 338 */               this.textureHeight = (int)rend.field_78799_b;
/* 339 */               this.textureWidth = (int)rend.field_78801_a; }
/*     */ 
/*     */ 
/*     */             
/* 343 */             return true;
/*     */           }
/*     */         
/* 346 */         } catch (Exception exception) {}
/*     */ 
/*     */       
/*     */       }
/*     */       else {
/*     */ 
/*     */         
/* 353 */         this.bufferedTexture = null;
/* 354 */         return true;
/*     */       } 
/*     */     }
/* 357 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void createChildren(String name, ModelRenderer rend, CubeInfo info) {
/* 363 */     if (rend.field_78805_m == null) {
/*     */       return;
/*     */     }
/*     */     
/* 367 */     for (int i = 0; i < rend.field_78805_m.size(); i++) {
/*     */       
/* 369 */       CubeInfo firstCreated = null;
/* 370 */       ModelRenderer rend1 = rend.field_78805_m.get(i);
/* 371 */       for (int j = 0; j < rend1.field_78804_l.size(); j++) {
/*     */         
/* 373 */         String fullName = name + ((rend1.field_78804_l.size() == 1) ? "Child" : ("Child - " + j));
/* 374 */         ModelBox box = rend1.field_78804_l.get(j);
/* 375 */         if (box.field_78247_g != null)
/*     */         {
/* 377 */           fullName = box.field_78247_g.substring(box.field_78247_g.lastIndexOf(".") + 1);
/*     */         }
/* 379 */         CubeInfo info1 = new CubeInfo(fullName);
/*     */         
/* 381 */         info1.dimensions[0] = (int)Math.abs(box.field_78248_d - box.field_78252_a);
/* 382 */         info1.dimensions[1] = (int)Math.abs(box.field_78249_e - box.field_78250_b);
/* 383 */         info1.dimensions[2] = (int)Math.abs(box.field_78246_f - box.field_78251_c);
/*     */         
/* 385 */         info1.position[0] = rend1.field_78800_c;
/* 386 */         info1.position[1] = rend1.field_78797_d;
/* 387 */         info1.position[2] = rend1.field_78798_e;
/*     */         
/* 389 */         info1.offset[0] = box.field_78252_a;
/* 390 */         info1.offset[1] = box.field_78250_b;
/* 391 */         info1.offset[2] = box.field_78251_c;
/*     */         
/* 393 */         info1.rotation[0] = Math.toDegrees(rend1.field_78795_f);
/* 394 */         info1.rotation[1] = Math.toDegrees(rend1.field_78796_g);
/* 395 */         info1.rotation[2] = Math.toDegrees(rend1.field_78808_h);
/*     */         
/* 397 */         info1.scale[2] = 1.0D; info1.scale[1] = 1.0D; info1.scale[0] = 1.0D;
/*     */         
/* 399 */         info1.txOffset[0] = rend1.field_78803_o;
/* 400 */         info1.txOffset[1] = rend1.field_78813_p;
/*     */         
/* 402 */         if (box.field_78247_g != null) {
/*     */           
/* 404 */           TextureOffset textureoffset = rend1.field_78810_s.func_78084_a(box.field_78247_g);
/* 405 */           if (textureoffset != null) {
/*     */             
/* 407 */             info1.txOffset[0] = textureoffset.field_78783_a;
/* 408 */             info1.txOffset[1] = textureoffset.field_78782_b;
/*     */           } 
/*     */         } 
/*     */         
/* 412 */         PositionTextureVertex[] vertices = (box.field_78254_i[1]).field_78239_a;
/* 413 */         info1.txMirror = (((vertices[info1.txMirror ? 1 : 2]).field_78243_a.field_72448_b - (vertices[info1.txMirror ? 3 : 0]).field_78243_a.field_72448_b - info1.dimensions[1]) / 2.0D < 0.0D);
/*     */         
/* 415 */         this.cubeCount++;
/* 416 */         info.addChild(info1);
/* 417 */         if (firstCreated == null)
/*     */         {
/* 419 */           firstCreated = info1;
/*     */         }
/*     */       } 
/* 422 */       if (firstCreated != null)
/*     */       {
/* 424 */         createChildren(name + "Child", rend1, firstCreated);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void cloneFrom(ProjectInfo info) {
/* 431 */     this.saveFile = info.saveFile;
/* 432 */     this.saveFileMd5 = info.saveFileMd5;
/* 433 */     this.textureFile = info.textureFile;
/* 434 */     this.ignoreNextImage = info.ignoreNextImage;
/* 435 */     this.bufferedTexture = info.bufferedTexture;
/* 436 */     this.cameraFov = info.cameraFov;
/* 437 */     this.cameraZoom = info.cameraZoom;
/* 438 */     this.cameraYaw = info.cameraYaw;
/* 439 */     this.cameraPitch = info.cameraPitch;
/* 440 */     this.cameraOffsetX = info.cameraOffsetX;
/* 441 */     this.cameraOffsetY = info.cameraOffsetY;
/* 442 */     this.lastAutosave = info.lastAutosave;
/*     */   }
/*     */ 
/*     */   
/*     */   public void inherit(ProjectInfo info) {
/* 447 */     cloneFrom(info);
/* 448 */     this.identifier = info.identifier;
/* 449 */     this.textureFileMd5 = info.textureFileMd5;
/* 450 */     this.states = info.states;
/* 451 */     this.lastState = info.lastState;
/* 452 */     this.projVersion = info.projVersion;
/* 453 */     this.textureWidth = info.textureWidth;
/* 454 */     this.textureHeight = info.textureHeight;
/* 455 */     this.switchState = info.switchState;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getMaximumSize() {
/* 460 */     ArrayList<CubeInfo> allCubes = getAllCubes();
/* 461 */     double minX = 0.0D;
/* 462 */     double minY = 0.0D;
/* 463 */     double minZ = 0.0D;
/* 464 */     double maxX = 0.0D;
/* 465 */     double maxY = 0.0D;
/* 466 */     double maxZ = 0.0D;
/* 467 */     for (CubeInfo info : allCubes) {
/*     */       
/* 469 */       if ((info.position[0] + info.offset[0]) * info.scale[0] < minX)
/*     */       {
/* 471 */         minX = (info.position[0] + info.offset[0]) * info.scale[0];
/*     */       }
/* 473 */       if ((info.dimensions[0] + info.position[0] + info.offset[0]) * info.scale[0] > maxX)
/*     */       {
/* 475 */         maxX = (info.dimensions[0] + info.position[0] + info.offset[0]) * info.scale[0];
/*     */       }
/* 477 */       if ((info.position[1] + info.offset[1]) * info.scale[1] < minY)
/*     */       {
/* 479 */         minY = (info.position[1] + info.offset[1]) * info.scale[1];
/*     */       }
/* 481 */       if ((info.dimensions[1] + info.position[1] + info.offset[1]) * info.scale[1] > maxY)
/*     */       {
/* 483 */         maxY = (info.dimensions[1] + info.position[1] + info.offset[1]) * info.scale[1];
/*     */       }
/* 485 */       if ((info.position[2] + info.offset[2]) * info.scale[2] < minZ)
/*     */       {
/* 487 */         minZ = (info.position[2] + info.offset[2]) * info.scale[2];
/*     */       }
/* 489 */       if ((info.dimensions[2] + info.position[2] + info.offset[2]) * info.scale[2] > maxZ)
/*     */       {
/* 491 */         maxZ = (info.dimensions[2] + info.position[2] + info.offset[2]) * info.scale[2];
/*     */       }
/*     */     } 
/* 494 */     return (float)Math.max((maxX - minX) / this.scale[0], Math.max((maxY - minY) / this.scale[1] * 2.0D, (maxZ - minZ) / this.scale[2]));
/*     */   }
/*     */ 
/*     */   
/*     */   public ProjectInfo repair() {
/* 499 */     while (this.projVersion < 4) {
/*     */       
/* 501 */       if (this.projVersion == 1) {
/*     */         
/* 503 */         this.scale = new double[] { 1.0D, 1.0D, 1.0D };
/*     */         
/* 505 */         for (CubeInfo info : getAllCubes())
/*     */         {
/* 507 */           info.opacity = 100.0D;
/*     */         }
/*     */       }
/* 510 */       else if (this.projVersion == 2) {
/*     */         
/* 512 */         this.metadata = new ArrayList<>();
/*     */       }
/* 514 */       else if (this.projVersion == 3) {
/*     */         
/* 516 */         for (CubeGroup group : this.cubeGroups)
/*     */         {
/* 518 */           group.metadata = new ArrayList();
/*     */         }
/* 520 */         ArrayList<CubeInfo> cubes = getAllCubes();
/* 521 */         for (CubeInfo info : cubes)
/*     */         {
/* 523 */           info.metadata = new ArrayList();
/*     */         }
/*     */       } 
/* 526 */       this.projVersion++;
/*     */     } 
/* 528 */     return this;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean saveProject(ProjectInfo info, File file) {
/*     */     try {
/* 535 */       file.getParentFile().mkdirs();
/*     */       
/* 537 */       ZipOutputStream out = new ZipOutputStream(new FileOutputStream(file));
/* 538 */       out.setLevel(9);
/* 539 */       out.putNextEntry(new ZipEntry("model.json"));
/*     */       
/* 541 */       byte[] data = (new Gson()).toJson(info).getBytes();
/* 542 */       out.write(data, 0, data.length);
/* 543 */       out.closeEntry();
/*     */       
/* 545 */       if (info.bufferedTexture != null) {
/*     */         
/* 547 */         out.putNextEntry(new ZipEntry("texture.png"));
/* 548 */         ImageIO.write(info.bufferedTexture, "png", out);
/* 549 */         out.closeEntry();
/*     */       } 
/*     */       
/* 552 */       out.close();
/*     */       
/* 554 */       info.saved = true;
/* 555 */       return true;
/*     */     }
/* 557 */     catch (Exception e) {
/*     */       
/* 559 */       iChunUtil.LOGGER.warn("Failed to save model: " + info.modelName);
/* 560 */       e.printStackTrace();
/* 561 */       return false;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/project/ProjectInfo.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */