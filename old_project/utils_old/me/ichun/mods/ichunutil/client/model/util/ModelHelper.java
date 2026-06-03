/*     */ package me.ichun.mods.ichunutil.client.model.util;
/*     */ import java.lang.reflect.Field;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.ichunutil.common.module.tabula.project.components.CubeInfo;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelBiped;
/*     */ import net.minecraft.client.model.ModelBox;
/*     */ import net.minecraft.client.model.ModelHorse;
/*     */ import net.minecraft.client.model.ModelRabbit;
/*     */ import net.minecraft.client.model.ModelRenderer;
/*     */ import net.minecraft.client.model.PositionTextureVertex;
/*     */ import net.minecraft.client.renderer.entity.Render;
/*     */ import net.minecraft.entity.Entity;
/*     */ 
/*     */ public class ModelHelper {
/*  18 */   public static Random rand = new Random();
/*     */ 
/*     */   
/*     */   public static ArrayList<ModelRenderer> separateChildren(ArrayList<ModelRenderer> modelList) {
/*  22 */     for (int i = 0; i < modelList.size(); i++) {
/*     */       
/*  24 */       ModelRenderer renderer = modelList.get(i);
/*  25 */       if (renderer.field_78805_m != null) {
/*     */         
/*  27 */         ArrayList<ModelRenderer> children = new ArrayList<>();
/*  28 */         while (!renderer.field_78805_m.isEmpty()) {
/*     */           
/*  30 */           children.add(renderer.field_78805_m.get(renderer.field_78805_m.size() - 1));
/*  31 */           renderer.field_78805_m.remove(renderer.field_78805_m.size() - 1);
/*     */         } 
/*  33 */         separateChildren(children);
/*     */         
/*  35 */         modelList.addAll(children);
/*     */       } 
/*     */     } 
/*  38 */     return modelList;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static ArrayList<ModelRenderer> getModelCubesCopy(ArrayList<ModelRenderer> modelList, ModelBase base, Entity ent) {
/*  44 */     if ((Minecraft.func_71410_x().func_175598_ae()).field_78724_e != null && (Minecraft.func_71410_x().func_175598_ae()).field_78734_h != null && ent != null) {
/*     */       
/*  46 */       for (int j = 0; j < modelList.size(); j++) {
/*     */         
/*  48 */         ModelRenderer cube = modelList.get(j);
/*  49 */         if (cube.field_78812_q) {
/*     */           
/*  51 */           GLAllocation.func_74523_b(cube.field_78811_r);
/*  52 */           cube.field_78812_q = false;
/*     */         } 
/*     */       } 
/*  55 */       Minecraft.func_71410_x().func_175598_ae().func_78713_a(ent).func_76986_a(ent, 0.0D, -500.0D, 0.0D, 0.0F, 1.0F);
/*     */       
/*  57 */       ArrayList<ModelRenderer> modelListCopy = new ArrayList<>(modelList);
/*  58 */       ArrayList<ModelRenderer> arrayList1 = new ArrayList<>();
/*     */       
/*  60 */       for (int k = modelListCopy.size() - 1; k >= 0; k--) {
/*     */         
/*  62 */         ModelRenderer cube = modelListCopy.get(k);
/*  63 */         if (!cube.field_78812_q)
/*     */         {
/*  65 */           modelListCopy.remove(k);
/*     */         }
/*     */       } 
/*  68 */       for (ModelRenderer cube : modelListCopy)
/*     */       {
/*  70 */         arrayList1.add(buildCopy(cube, base, 0, true, false));
/*     */       }
/*  72 */       return arrayList1;
/*     */     } 
/*     */ 
/*     */     
/*  76 */     ArrayList<ModelRenderer> list = new ArrayList<>();
/*     */     
/*  78 */     for (int i = 0; i < modelList.size(); i++) {
/*     */       
/*  80 */       ModelRenderer cube = modelList.get(i);
/*  81 */       list.add(buildCopy(cube, base, 0, true, false));
/*     */     } 
/*     */     
/*  84 */     return list;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static CubeInfo createCubeInfoFromModelBox(ModelRenderer rend, ModelBox box, String name) {
/*  91 */     CubeInfo info = new CubeInfo(name);
/*     */     
/*  93 */     info.dimensions[0] = (int)Math.abs(box.field_78248_d - box.field_78252_a);
/*  94 */     info.dimensions[1] = (int)Math.abs(box.field_78249_e - box.field_78250_b);
/*  95 */     info.dimensions[2] = (int)Math.abs(box.field_78246_f - box.field_78251_c);
/*     */     
/*  97 */     info.position[0] = rend.field_78800_c;
/*  98 */     info.position[1] = rend.field_78797_d;
/*  99 */     info.position[2] = rend.field_78798_e;
/*     */     
/* 101 */     info.offset[0] = box.field_78252_a;
/* 102 */     info.offset[1] = box.field_78250_b;
/* 103 */     info.offset[2] = box.field_78251_c;
/*     */     
/* 105 */     info.rotation[0] = Math.toDegrees(rend.field_78795_f);
/* 106 */     info.rotation[1] = Math.toDegrees(rend.field_78796_g);
/* 107 */     info.rotation[2] = Math.toDegrees(rend.field_78808_h);
/*     */     
/* 109 */     info.scale[2] = 1.0D; info.scale[1] = 1.0D; info.scale[0] = 1.0D;
/*     */     
/* 111 */     if (box.field_78254_i != null) {
/*     */       
/* 113 */       PositionTextureVertex[] vertices = (box.field_78254_i[1]).field_78239_a;
/*     */       
/* 115 */       info.txMirror = (((vertices[info.txMirror ? 1 : 2]).field_78243_a.field_72448_b - (vertices[info.txMirror ? 3 : 0]).field_78243_a.field_72448_b - info.dimensions[1]) / 2.0D < 0.0D);
/*     */       
/* 117 */       info.txOffset[0] = (int)((vertices[info.txMirror ? 2 : 1]).field_78241_b * rend.field_78801_a);
/* 118 */       info.txOffset[1] = (int)((vertices[info.txMirror ? 2 : 1]).field_78242_c * rend.field_78799_b) - info.dimensions[2];
/*     */       
/* 120 */       if ((vertices[info.txMirror ? 2 : 1]).field_78242_c > (vertices[info.txMirror ? 1 : 2]).field_78242_c) {
/*     */         
/* 122 */         info.txMirror = !info.txMirror;
/*     */         
/* 124 */         info.txOffset[0] = (int)((vertices[info.txMirror ? 2 : 1]).field_78241_b * rend.field_78801_a);
/* 125 */         info.txOffset[1] = (int)((vertices[info.txMirror ? 2 : 1]).field_78242_c * rend.field_78799_b) - info.dimensions[2];
/*     */       } 
/*     */       
/* 128 */       if (box.field_78247_g != null) {
/*     */         
/* 130 */         TextureOffset textureoffset = rend.field_78810_s.func_78084_a(box.field_78247_g);
/* 131 */         if (textureoffset != null) {
/*     */           
/* 133 */           info.txOffset[0] = textureoffset.field_78783_a;
/* 134 */           info.txOffset[1] = textureoffset.field_78782_b;
/*     */         } 
/*     */       } 
/*     */       
/* 138 */       info.mcScale = ((vertices[info.txMirror ? 1 : 2]).field_78243_a.field_72448_b - (vertices[info.txMirror ? 3 : 0]).field_78243_a.field_72448_b - info.dimensions[1]) / 2.0D;
/*     */     } 
/* 140 */     return info;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static ModelRenderer buildCopy(ModelRenderer original, ModelBase copyBase, int depth, boolean hasFullModelBox, boolean isEmpty) {
/* 146 */     int txOffsetX = original.field_78803_o;
/* 147 */     int txOffsetY = original.field_78813_p;
/*     */     
/* 149 */     ModelRenderer cubeCopy = new ModelRenderer(copyBase, txOffsetX, txOffsetY);
/* 150 */     cubeCopy.field_78799_b = original.field_78799_b;
/* 151 */     cubeCopy.field_78801_a = original.field_78801_a;
/*     */     
/* 153 */     for (int j = 0; j < original.field_78804_l.size(); j++) {
/*     */       
/* 155 */       ModelBox box = original.field_78804_l.get(j);
/* 156 */       CubeInfo info = createCubeInfoFromModelBox(original, box, (box.field_78247_g != null) ? box.field_78247_g.substring(box.field_78247_g.lastIndexOf(".") + 1) : "");
/*     */       
/* 158 */       cubeCopy.field_78809_i = info.txMirror;
/* 159 */       cubeCopy.field_78803_o = info.txOffset[0];
/* 160 */       cubeCopy.field_78813_p = info.txOffset[1];
/*     */       
/* 162 */       if (isEmpty) {
/*     */         
/* 164 */         info.dimensions[2] = 0; info.dimensions[1] = 0; info.dimensions[0] = 0; info.offset[2] = 0; info.offset[1] = 0; info.offset[0] = 0;
/*     */       } 
/* 166 */       if (hasFullModelBox) {
/*     */         
/* 168 */         cubeCopy.func_78790_a((float)info.offset[0], (float)info.offset[1], (float)info.offset[2], info.dimensions[0], info.dimensions[1], info.dimensions[2], (float)info.mcScale);
/*     */       }
/*     */       else {
/*     */         
/* 172 */         ModelBox randBox = original.field_78804_l.get(rand.nextInt(original.field_78804_l.size()));
/*     */         
/* 174 */         float x = randBox.field_78252_a + ((randBox.field_78248_d - randBox.field_78252_a > 0.0F) ? rand.nextInt(((int)(randBox.field_78248_d - randBox.field_78252_a) > 0) ? (int)(randBox.field_78248_d - randBox.field_78252_a) : 1) : 0.0F);
/* 175 */         float y = randBox.field_78250_b + ((randBox.field_78249_e - randBox.field_78250_b > 0.0F) ? rand.nextInt(((int)(randBox.field_78249_e - randBox.field_78250_b) > 0) ? (int)(randBox.field_78249_e - randBox.field_78250_b) : 1) : 0.0F);
/* 176 */         float z = randBox.field_78251_c + ((randBox.field_78246_f - randBox.field_78251_c > 0.0F) ? rand.nextInt(((int)(randBox.field_78246_f - randBox.field_78251_c) > 0) ? (int)(randBox.field_78246_f - randBox.field_78251_c) : 1) : 0.0F);
/*     */         
/* 178 */         cubeCopy.func_78790_a(x, y, z, info.dimensions[0], info.dimensions[1], info.dimensions[2], (float)info.mcScale);
/*     */       } 
/*     */     } 
/*     */     
/* 182 */     cubeCopy.field_78809_i = original.field_78809_i;
/*     */     
/* 184 */     if (original.field_78805_m != null && depth < 20)
/*     */     {
/* 186 */       for (int i = 0; i < original.field_78805_m.size(); i++) {
/*     */         
/* 188 */         ModelRenderer child = original.field_78805_m.get(i);
/* 189 */         cubeCopy.func_78792_a(buildCopy(child, copyBase, depth + 1, hasFullModelBox, isEmpty));
/*     */       } 
/*     */     }
/*     */     
/* 193 */     cubeCopy.func_78793_a(original.field_78800_c, original.field_78797_d, original.field_78798_e);
/*     */     
/* 195 */     cubeCopy.field_78795_f = original.field_78795_f;
/* 196 */     cubeCopy.field_78796_g = original.field_78796_g;
/* 197 */     cubeCopy.field_78808_h = original.field_78808_h;
/* 198 */     return cubeCopy;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static ArrayList<ModelRenderer> getModelCubes(ModelBase parent) {
/* 204 */     return new ArrayList<>(getModelCubesWithNames(parent).values());
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static HashMap<String, ModelRenderer> getModelCubesWithNames(ModelBase parent) {
/* 210 */     HashMap<String, ModelRenderer> list = new HashMap<>();
/*     */     
/* 212 */     HashMap<String, ModelRenderer[]> list1 = (HashMap)new HashMap<>();
/*     */     
/* 214 */     if (parent != null) {
/*     */       
/* 216 */       Class<?> clz = parent.getClass();
/* 217 */       while (clz != ModelBase.class && ModelBase.class.isAssignableFrom(clz)) {
/*     */ 
/*     */         
/*     */         try {
/* 221 */           Field[] fields = clz.getDeclaredFields();
/* 222 */           for (Field f : fields) {
/*     */             
/* 224 */             f.setAccessible(true);
/* 225 */             if (f.getType() == ModelRenderer.class || ModelRenderer.class.isAssignableFrom(f.getType())) {
/*     */               
/* 227 */               ModelRenderer rend = (ModelRenderer)f.get(parent);
/* 228 */               if (rend != null)
/*     */               {
/* 230 */                 String name = f.getName();
/* 231 */                 if (rend.field_78802_n != null) {
/*     */                   
/* 233 */                   name = rend.field_78802_n;
/* 234 */                   while (list.containsKey(name))
/*     */                   {
/* 236 */                     name = name + "_";
/*     */                   }
/*     */                 } 
/* 239 */                 list.put(name, rend);
/*     */               }
/*     */             
/* 242 */             } else if (f.getType() == ModelRenderer[].class || ModelRenderer[].class.isAssignableFrom(f.getType())) {
/*     */               
/* 244 */               ModelRenderer[] rend = (ModelRenderer[])f.get(parent);
/* 245 */               if (rend != null)
/*     */               {
/* 247 */                 list1.put(f.getName(), rend);
/*     */               }
/*     */             } 
/*     */           } 
/* 251 */           clz = clz.getSuperclass();
/*     */         }
/* 253 */         catch (Exception e) {
/*     */           
/* 255 */           throw new ReflectionHelper.UnableToAccessFieldException(new String[0], e);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 260 */     for (Map.Entry<String, ModelRenderer[]> e : list1.entrySet()) {
/*     */       
/* 262 */       int count = 1;
/* 263 */       for (ModelRenderer cube : (ModelRenderer[])e.getValue()) {
/*     */         
/* 265 */         if (cube != null && !list.containsValue(cube)) {
/*     */           
/* 267 */           list.put((String)e.getKey() + count, cube);
/* 268 */           count++;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 273 */     ArrayList<ModelRenderer> children = new ArrayList<>();
/*     */     
/* 275 */     for (Map.Entry<String, ModelRenderer> e : list.entrySet()) {
/*     */       
/* 277 */       ModelRenderer cube = e.getValue();
/* 278 */       for (ModelRenderer child : getChildren(cube, true, 0)) {
/*     */         
/* 280 */         if (!children.contains(child))
/*     */         {
/* 282 */           children.add(child);
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 287 */     for (ModelRenderer child : children) {
/*     */       
/* 289 */       Iterator<Map.Entry<String, ModelRenderer>> ite = list.entrySet().iterator();
/* 290 */       while (ite.hasNext()) {
/*     */         
/* 292 */         Map.Entry<String, ModelRenderer> e = ite.next();
/* 293 */         if (e.getValue() == child)
/*     */         {
/* 295 */           ite.remove();
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 300 */     return list;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static ArrayList<ModelRenderer> getMultiModelCubes(ArrayList<ModelBase> parent) {
/* 306 */     ArrayList<ModelRenderer> list = new ArrayList<>();
/* 307 */     for (ModelBase base : parent)
/*     */     {
/* 309 */       list.addAll(getModelCubes(base));
/*     */     }
/* 311 */     return list;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static ArrayList<ModelRenderer> getChildren(ModelRenderer parent, boolean recursive, int depth) {
/* 317 */     ArrayList<ModelRenderer> list = new ArrayList<>();
/* 318 */     if (parent.field_78805_m != null && depth < 20)
/*     */     {
/* 320 */       for (int i = 0; i < parent.field_78805_m.size(); i++) {
/*     */         
/* 322 */         ModelRenderer child = parent.field_78805_m.get(i);
/* 323 */         if (recursive) {
/*     */           
/* 325 */           ArrayList<ModelRenderer> children = getChildren(child, recursive, depth + 1);
/* 326 */           for (ModelRenderer child1 : children) {
/*     */             
/* 328 */             if (!list.contains(child1))
/*     */             {
/* 330 */               list.add(child1);
/*     */             }
/*     */           } 
/*     */         } 
/* 334 */         if (!list.contains(child))
/*     */         {
/* 336 */           list.add(child);
/*     */         }
/*     */       } 
/*     */     }
/* 340 */     return list;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static ModelBase getPossibleModel(Render rend) {
/* 346 */     ArrayList<ArrayList<ModelBase>> models = new ArrayList<>();
/*     */     
/* 348 */     if (rend != null) {
/*     */       
/*     */       try {
/*     */         
/* 352 */         Class<?> clz = rend.getClass();
/* 353 */         while (clz != Render.class)
/*     */         {
/* 355 */           ArrayList<ModelBase> arrayList = new ArrayList<>();
/*     */           
/* 357 */           Field[] fields = clz.getDeclaredFields();
/* 358 */           for (Field f : fields) {
/*     */             
/* 360 */             f.setAccessible(true);
/* 361 */             if (ModelBase.class.isAssignableFrom(f.getType())) {
/*     */               
/* 363 */               ModelBase base = (ModelBase)f.get(rend);
/* 364 */               if (base != null)
/*     */               {
/* 366 */                 arrayList.add(base);
/*     */               }
/*     */             }
/* 369 */             else if (ModelBase[].class.isAssignableFrom(f.getType())) {
/*     */               
/* 371 */               ModelBase[] modelBases = (ModelBase[])f.get(rend);
/* 372 */               if (modelBases != null)
/*     */               {
/* 374 */                 arrayList.addAll(Arrays.asList(modelBases));
/*     */               }
/*     */             } 
/*     */           } 
/*     */           
/* 379 */           models.add(arrayList);
/*     */           
/* 381 */           if (clz == RenderLivingBase.class) {
/*     */             
/* 383 */             ArrayList<ModelBase> topPriority = new ArrayList<>();
/* 384 */             for (Field f : fields) {
/*     */               
/* 386 */               f.setAccessible(true);
/* 387 */               if (ModelBase.class.isAssignableFrom(f.getType()) && (f.getName().equalsIgnoreCase(ObfHelper.mainModel[0]) || f.getName().equalsIgnoreCase(ObfHelper.mainModel[1]))) {
/*     */                 
/* 389 */                 ModelBase base = (ModelBase)f.get(rend);
/* 390 */                 if (base != null)
/*     */                 {
/* 392 */                   topPriority.add(base);
/*     */                 }
/*     */               } 
/*     */             } 
/* 396 */             models.add(topPriority);
/*     */           } 
/* 398 */           clz = clz.getSuperclass();
/*     */         }
/*     */       
/* 401 */       } catch (Exception e) {
/*     */         
/* 403 */         throw new ReflectionHelper.UnableToAccessFieldException(new String[0], e);
/*     */       } 
/*     */     }
/*     */     
/* 407 */     ModelBase base1 = null;
/* 408 */     int priorityLevel = -1;
/* 409 */     int size = -1;
/*     */     
/* 411 */     int currentPriority = 0;
/*     */     
/* 413 */     for (ArrayList<ModelBase> modelList : models) {
/*     */       
/* 415 */       for (ModelBase base : modelList) {
/*     */         
/* 417 */         ArrayList<ModelRenderer> mrs = getModelCubes(base);
/* 418 */         if (mrs.size() > size || (mrs.size() == size && currentPriority > priorityLevel)) {
/*     */           
/* 420 */           size = mrs.size();
/* 421 */           base1 = base;
/* 422 */           priorityLevel = currentPriority;
/*     */         } 
/*     */       } 
/* 425 */       currentPriority++;
/*     */     } 
/*     */     
/* 428 */     return base1;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean areModelsEqual(ModelBase model1, ModelBase model2) {
/* 433 */     if (model1.getClass() == model2.getClass() && model1.field_78089_u == model2.field_78089_u && model1.field_78090_t == model2.field_78090_t) {
/*     */       
/* 435 */       ArrayList<ModelRenderer> parts1 = getModelCubes(model1);
/* 436 */       ArrayList<ModelRenderer> parts2 = getModelCubes(model2);
/* 437 */       if (parts1.size() == parts2.size()) {
/*     */         
/* 439 */         for (int i = parts1.size() - 1; i >= 0; i--) {
/*     */           
/* 441 */           ModelRenderer rend1 = parts1.get(i);
/* 442 */           boolean remove = true;
/* 443 */           for (int k = rend1.field_78804_l.size() - 1; k >= 0; k--) {
/*     */             
/* 445 */             ModelBox box1 = rend1.field_78804_l.get(k);
/* 446 */             CubeInfo cube1 = createCubeInfoFromModelBox(rend1, box1, (box1.field_78247_g != null) ? box1.field_78247_g : "");
/* 447 */             boolean found = false;
/* 448 */             for (int j = parts2.size() - 1; j >= 0; j--) {
/*     */               
/* 450 */               ModelRenderer rend2 = parts2.get(j);
/* 451 */               if (rend1.field_78804_l.size() == rend2.field_78804_l.size() && ((rend1.field_78805_m == null && rend2.field_78805_m == null) || (rend1.field_78805_m != null && rend2.field_78805_m != null && rend1.field_78805_m.size() == rend2.field_78805_m.size())))
/*     */               {
/* 453 */                 for (int l = rend2.field_78804_l.size(); l >= 0; l--) {
/*     */                   
/* 455 */                   ModelBox box2 = rend2.field_78804_l.get(l);
/* 456 */                   CubeInfo cube2 = createCubeInfoFromModelBox(rend2, box2, (box2.field_78247_g != null) ? box2.field_78247_g : "");
/* 457 */                   for (int m = 0; m < 3;) {
/*     */                     
/* 459 */                     if (cube1.dimensions[m] == cube2.dimensions[m] && cube1.offset[m] == cube2.offset[m]) {
/*     */                       
/* 461 */                       if (m == 2)
/*     */                       {
/* 463 */                         found = true;
/*     */                       }
/*     */ 
/*     */                       
/*     */                       m++;
/*     */                     } 
/*     */                   } 
/*     */                   
/* 471 */                   if (found) {
/*     */                     break;
/*     */                   }
/*     */                 } 
/*     */               }
/*     */               
/* 477 */               if (found) {
/*     */                 break;
/*     */               }
/*     */             } 
/*     */             
/* 482 */             if (!found)
/*     */             {
/* 484 */               remove = false;
/*     */             }
/*     */           } 
/* 487 */           if (remove)
/*     */           {
/* 489 */             parts1.remove(i);
/*     */           }
/*     */         } 
/* 492 */         return parts1.isEmpty();
/*     */       } 
/*     */     } 
/* 495 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static int getModelHeight(ModelRenderer model) {
/* 500 */     int height = 0;
/* 501 */     for (int i = 0; i < model.field_78804_l.size(); i++) {
/*     */       
/* 503 */       ModelBox box = model.field_78804_l.get(i);
/* 504 */       if ((int)Math.abs(box.field_78249_e - box.field_78250_b) > height)
/*     */       {
/* 506 */         height = (int)Math.abs(box.field_78249_e - box.field_78250_b);
/*     */       }
/*     */     } 
/* 509 */     return height;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static ArrayList<ModelRenderer> getModelCubes(Entity entity) {
/* 515 */     return getModelCubes(Minecraft.func_71410_x().func_175598_ae().func_78713_a(entity));
/*     */   }
/*     */ 
/*     */   
/*     */   public static ArrayList<ModelRenderer> getModelCubes(Render rend) {
/* 520 */     ArrayList<ModelRenderer> map = classToModelRendererMap.get(rend.getClass());
/* 521 */     if (map == null) {
/*     */       
/* 523 */       map = getModelCubes(getPossibleModel(rend));
/* 524 */       classToModelRendererMap.put(rend.getClass(), map);
/*     */     } 
/* 526 */     return map;
/*     */   }
/*     */ 
/*     */   
/*     */   public static ModelRenderer[] getPotentialArms(ModelBase parent) {
/* 531 */     ModelRenderer[] arms = new ModelRenderer[2];
/* 532 */     if (parent != null) {
/*     */       
/* 534 */       Class<?> clz = parent.getClass();
/* 535 */       if (clz == ModelHorse.class) {
/*     */         
/* 537 */         ModelHorse dummy = new ModelHorse();
/*     */         
/* 539 */         ModelRenderer leg = new ModelRenderer((ModelBase)dummy, 60, 29);
/* 540 */         leg.func_78789_a(-1.1F, -1.0F, -2.1F, 3, 8, 4);
/* 541 */         leg.func_78793_a(-4.0F, 9.0F, -8.0F);
/*     */         
/* 543 */         ModelRenderer shin = new ModelRenderer((ModelBase)dummy, 60, 41);
/* 544 */         shin.func_78789_a(-1.1F, 0.0F, -1.6F, 3, 5, 3);
/* 545 */         shin.func_78793_a(0.0F, 7.0F, 0.0F);
/* 546 */         leg.func_78792_a(shin);
/*     */         
/* 548 */         ModelRenderer hoof = new ModelRenderer((ModelBase)dummy, 60, 51);
/* 549 */         hoof.func_78789_a(-1.6F, 5.1F, -2.1F, 4, 3, 4);
/* 550 */         hoof.func_78793_a(0.0F, 0.0F, 0.0F);
/*     */         
/* 552 */         shin.func_78792_a(hoof);
/*     */         
/* 554 */         ModelRenderer[] legs = { leg, leg };
/*     */         
/* 556 */         armMappings.put(ModelHorse.class, legs);
/*     */         
/* 558 */         return legs;
/*     */       } 
/* 560 */       if (clz == ModelPlayer.class) {
/*     */         
/* 562 */         arms[0] = ((ModelPlayer)parent).field_178723_h;
/* 563 */         arms[1] = ((ModelPlayer)parent).field_178724_i;
/*     */         
/* 565 */         armMappings.put(ModelPlayer.class, arms);
/*     */         
/* 567 */         return arms;
/*     */       } 
/*     */ 
/*     */       
/* 571 */       while (clz != ModelBase.class && ModelBase.class.isAssignableFrom(clz)) {
/*     */ 
/*     */         
/*     */         try {
/* 575 */           Field[] fields = clz.getDeclaredFields();
/* 576 */           for (Field f : fields) {
/*     */             
/* 578 */             f.setAccessible(true);
/* 579 */             if (f.getType() == ModelRenderer.class) {
/*     */ 
/*     */               
/* 582 */               if ((clz == ModelBiped.class && (f.getName().equalsIgnoreCase("field_178723_h") || f.getName().equalsIgnoreCase("bipedRightArm") || f.getName().equalsIgnoreCase("h"))) || (clz == ModelQuadruped.class && (f
/* 583 */                 .getName().equalsIgnoreCase("field_78147_e") || f.getName().equalsIgnoreCase("leg3") || f.getName().equalsIgnoreCase("e"))) || (clz == ModelCreeper.class && (f
/* 584 */                 .getName().equalsIgnoreCase("field_78129_f") || f.getName().equalsIgnoreCase("leg3") || f.getName().equalsIgnoreCase("f"))) || (clz == ModelIronGolem.class && (f
/* 585 */                 .getName().equalsIgnoreCase("field_78177_c") || f.getName().equalsIgnoreCase("ironGolemRightArm") || f.getName().equalsIgnoreCase("c"))) || (clz == ModelSpider.class && (f
/* 586 */                 .getName().equalsIgnoreCase("field_78210_j") || f.getName().equalsIgnoreCase("spiderLeg7") || f.getName().equalsIgnoreCase("j"))) || (clz == ModelWolf.class && (f
/* 587 */                 .getName().equalsIgnoreCase("field_78182_e") || f.getName().equalsIgnoreCase("wolfLeg3") || f.getName().equalsIgnoreCase("e"))) || (clz == ModelOcelot.class && (f
/* 588 */                 .getName().equalsIgnoreCase("field_78157_d") || f.getName().equalsIgnoreCase("ocelotFrontRightLeg") || f.getName().equalsIgnoreCase("d"))) || (clz == ModelRabbit.class && (f
/* 589 */                 .getName().equalsIgnoreCase("field_178693_g") || f.getName().equalsIgnoreCase("rabbitRightArm") || f.getName().equalsIgnoreCase("g"))) || (clz != ModelBiped.class && clz != ModelQuadruped.class && clz != ModelCreeper.class && clz != ModelIronGolem.class && clz != ModelSpider.class && clz != ModelWolf.class && clz != ModelOcelot.class && clz != ModelRabbit.class && f
/*     */                 
/* 591 */                 .getName().toLowerCase().contains("right") && (f.getName().toLowerCase().contains("arm") || f.getName().toLowerCase().contains("hand")))) {
/*     */                 
/* 593 */                 ModelRenderer arm = (ModelRenderer)f.get(parent);
/* 594 */                 if (arm != null && arms[0] == null) {
/*     */                   
/* 596 */                   arms[0] = arm;
/*     */                   
/* 598 */                   armMappings.put(parent.getClass(), arms);
/*     */                 } 
/*     */               } 
/*     */ 
/*     */               
/* 603 */               if ((clz == ModelBiped.class && (f.getName().equalsIgnoreCase("field_178724_i") || f.getName().equalsIgnoreCase("bipedLeftArm") || f.getName().equalsIgnoreCase("i"))) || (clz == ModelQuadruped.class && (f
/* 604 */                 .getName().equalsIgnoreCase("field_78144_f") || f.getName().equalsIgnoreCase("leg4") || f.getName().equalsIgnoreCase("f"))) || (clz == ModelCreeper.class && (f
/* 605 */                 .getName().equalsIgnoreCase("field_78130_g") || f.getName().equalsIgnoreCase("leg4") || f.getName().equalsIgnoreCase("g"))) || (clz == ModelIronGolem.class && (f
/* 606 */                 .getName().equalsIgnoreCase("field_78174_d") || f.getName().equalsIgnoreCase("ironGolemLeftArm") || f.getName().equalsIgnoreCase("d"))) || (clz == ModelSpider.class && (f
/* 607 */                 .getName().equalsIgnoreCase("field_78211_k") || f.getName().equalsIgnoreCase("spiderLeg8") || f.getName().equalsIgnoreCase("k"))) || (clz == ModelWolf.class && (f
/* 608 */                 .getName().equalsIgnoreCase("field_78179_f") || f.getName().equalsIgnoreCase("wolfLeg4") || f.getName().equalsIgnoreCase("f"))) || (clz == ModelOcelot.class && (f
/* 609 */                 .getName().equalsIgnoreCase("field_78160_c") || f.getName().equalsIgnoreCase("ocelotFrontLeftLeg") || f.getName().equalsIgnoreCase("c"))) || (clz == ModelRabbit.class && (f
/* 610 */                 .getName().equalsIgnoreCase("field_178692_f") || f.getName().equalsIgnoreCase("rabbitLeftArm") || f.getName().equalsIgnoreCase("f"))) || (clz != ModelBiped.class && clz != ModelQuadruped.class && clz != ModelCreeper.class && clz != ModelIronGolem.class && clz != ModelSpider.class && clz != ModelWolf.class && clz != ModelOcelot.class && clz != ModelRabbit.class && f
/*     */                 
/* 612 */                 .getName().toLowerCase().contains("left") && (f.getName().toLowerCase().contains("arm") || f.getName().toLowerCase().contains("hand")))) {
/*     */                 
/* 614 */                 ModelRenderer arm = (ModelRenderer)f.get(parent);
/* 615 */                 if (arm != null && arms[1] == null)
/*     */                 {
/* 617 */                   arms[1] = arm;
/*     */                   
/* 619 */                   armMappings.put(parent.getClass(), arms);
/*     */                 }
/*     */               
/*     */               } 
/* 623 */             } else if (f.getType() == ModelRenderer[].class && clz == ModelSquid.class && (f.getName().equalsIgnoreCase("squidTentacles") || f.getName().equalsIgnoreCase("b") || f.getName().equalsIgnoreCase("field_78201_b"))) {
/*     */               
/* 625 */               ModelRenderer arm = ((ModelRenderer[])f.get(parent))[0];
/* 626 */               arms[1] = arm; arms[0] = arm;
/* 627 */               armMappings.put(ModelSquid.class, arms);
/* 628 */               return arms;
/*     */             } 
/*     */           } 
/* 631 */           clz = clz.getSuperclass();
/*     */         }
/* 633 */         catch (Exception e) {
/*     */           
/* 635 */           throw new ReflectionHelper.UnableToAccessFieldException(new String[0], e);
/*     */         } 
/*     */       } 
/* 638 */       return arms;
/*     */     } 
/*     */     
/* 641 */     return arms;
/*     */   }
/*     */   
/* 644 */   public static HashMap<Class<? extends ModelBase>, ModelRenderer[]> armMappings = (HashMap)new HashMap<>();
/* 645 */   public static HashMap<Class<? extends Render>, ArrayList<ModelRenderer>> classToModelRendererMap = new HashMap<>();
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/model/util/ModelHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */