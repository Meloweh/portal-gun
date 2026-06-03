/*     */ package me.ichun.mods.ichunutil.common.module.techne;
/*     */ 
/*     */ import com.google.gson.annotations.SerializedName;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class TC1Json
/*     */ {
/*  11 */   public Techne Techne = new Techne();
/*     */   
/*     */   public class Techne {
/*     */     @SerializedName("@Version")
/*  15 */     public String Version = "2.2";
/*     */     
/*  17 */     public String Author = "NotZeuX";
/*  18 */     public String Name = "";
/*  19 */     public String PreviewImage = "";
/*  20 */     public String ProjectName = "";
/*  21 */     public String ProjectType = "";
/*  22 */     public String Description = "";
/*  23 */     public String DateCreated = "";
/*  24 */     public TC1Json.Model[] Models = new TC1Json.Model[0];
/*     */   }
/*     */   
/*     */   public class Model
/*     */   {
/*  29 */     public TC1Json.ModelInfo Model = new TC1Json.ModelInfo();
/*     */   }
/*     */   
/*     */   public class ModelInfo
/*     */   {
/*  34 */     public String GlScale = "1,1,1";
/*  35 */     public String Name = "";
/*  36 */     public String TextureSize = "64,32"; @SerializedName("@texture")
/*  37 */     public String texture = "texture.png";
/*     */     
/*  39 */     public String BaseClass = "ModelBase";
/*  40 */     public TC1Json.Group Geometry = new TC1Json.Group();
/*     */   }
/*     */   
/*     */   public class Group
/*     */   {
/*  45 */     public TC1Json.Shape[] Shape = new TC1Json.Shape[0];
/*  46 */     public TC1Json.Null[] Folder = new TC1Json.Null[0];
/*     */   }
/*     */   
/*     */   public class Shape {
/*     */     @SerializedName("@type")
/*  51 */     public String Type = "d9e621f7-957f-4b77-b1ae-20dcd0da7751";
/*     */     @SerializedName("@name")
/*  53 */     public String Name = "new cube";
/*     */     
/*  55 */     public TC1Json.Animation Animation = new TC1Json.Animation();
/*  56 */     public String IsDecorative = "False";
/*  57 */     public String IsFixed = "False";
/*  58 */     public String IsMirrored = "False";
/*  59 */     public String Position = "0,0,0";
/*  60 */     public String Offset = "0,0,0";
/*  61 */     public String Rotation = "0,0,0";
/*  62 */     public String Size = "1,1,1";
/*  63 */     public String TextureOffset = "0,0";
/*     */   }
/*     */   
/*     */   public class Animation
/*     */   {
/*  68 */     public String AnimationAngles = "0,0,0";
/*  69 */     public String AnimationDuration = "0,0,0";
/*  70 */     public String AnimationType = "0,0,0";
/*     */   }
/*     */   
/*     */   public class Null {
/*     */     @SerializedName("@type")
/*  75 */     public String Type = "3b3bb6e5-2f8b-4bbd-8dbb-478b67762fd0";
/*     */     @SerializedName("@Name")
/*  77 */     public String Name = "null element";
/*     */ 
/*     */     
/*  80 */     public TC1Json.Shape[] Shape = new TC1Json.Shape[0];
/*  81 */     public Null[] Folder = new Null[0];
/*     */   }
/*     */ 
/*     */   
/*     */   public TC2Info toTC2Info() {
/*  86 */     TC2Info info = new TC2Info();
/*     */     
/*  88 */     info.Techne.Version = this.Techne.Version;
/*  89 */     info.Techne.Author = this.Techne.Author.equals("ZeuX") ? "NotZeuX" : this.Techne.Author;
/*  90 */     info.Techne.Name = this.Techne.Name;
/*  91 */     info.Techne.PreviewImage = this.Techne.PreviewImage;
/*  92 */     info.Techne.ProjectName = this.Techne.ProjectName;
/*  93 */     info.Techne.ProjectType = this.Techne.ProjectType;
/*  94 */     info.Techne.Description = this.Techne.Description;
/*  95 */     info.Techne.DateCreated = this.Techne.DateCreated;
/*     */     
/*  97 */     info.Techne.createNewModelArray(this.Techne.Models.length);
/*     */     
/*  99 */     int id = 0;
/*     */     
/* 101 */     for (int i = 0; i < this.Techne.Models.length; i++) {
/*     */       
/* 103 */       (info.Techne.Models[i]).Model.GlScale = (this.Techne.Models[i]).Model.GlScale;
/*     */       
/* 105 */       (info.Techne.Models[i]).Model.Name = (this.Techne.Models[i]).Model.Name;
/* 106 */       (info.Techne.Models[i]).Model.TextureSize = (this.Techne.Models[i]).Model.TextureSize;
/* 107 */       (info.Techne.Models[i]).Model.texture = "texture.png";
/* 108 */       (info.Techne.Models[i]).Model.BaseClass = (this.Techne.Models[i]).Model.BaseClass;
/*     */       
/* 110 */       (info.Techne.Models[i]).Model.Geometry.createNewShapeArray((this.Techne.Models[i]).Model.Geometry.Shape.length);
/*     */       int j;
/* 112 */       for (j = 0; j < (this.Techne.Models[i]).Model.Geometry.Shape.length; j++) {
/*     */         
/* 114 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).Id = id++;
/*     */         
/* 116 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).Name = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).Name;
/* 117 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).IsDecorative = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).IsDecorative;
/* 118 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).IsFixed = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).IsFixed;
/* 119 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).IsMirrored = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).IsMirrored;
/* 120 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).Position = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).Position;
/* 121 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).Offset = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).Offset;
/*     */         
/* 123 */         String[] rotation = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).Rotation.split(",");
/* 124 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).Rotation = (rotation[0].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[0])))) + "," + (rotation[1].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[1])))) + "," + (rotation[2].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[2]))));
/*     */         
/* 126 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).Size = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).Size;
/* 127 */         ((info.Techne.Models[i]).Model.Geometry.Shape[j]).TextureOffset = ((this.Techne.Models[i]).Model.Geometry.Shape[j]).TextureOffset;
/*     */       } 
/*     */       
/* 130 */       if ((this.Techne.Models[i]).Model.Geometry.Folder != null)
/*     */       {
/* 132 */         for (j = 0; j < (this.Techne.Models[i]).Model.Geometry.Folder.length; j++) {
/*     */           
/* 134 */           (info.Techne.Models[i]).Model.Geometry.extendNullArray();
/* 135 */           id = populateNull(id, (info.Techne.Models[i]).Model.Geometry.Null[j], (this.Techne.Models[i]).Model.Geometry.Folder[j]);
/*     */         } 
/*     */       }
/*     */     } 
/*     */     
/* 140 */     return info;
/*     */   }
/*     */ 
/*     */   
/*     */   public int populateNull(int id, TC2Info.Null tc2Null, Null tc1Null) {
/* 145 */     if (tc1Null.Folder != null)
/*     */     {
/* 147 */       for (int i = 0; i < tc1Null.Folder.length; i++) {
/*     */         
/* 149 */         tc2Null.Children.extendNullArray();
/* 150 */         id = populateNull(id, tc2Null.Children.Null[i], tc1Null.Folder[i]);
/*     */       } 
/*     */     }
/*     */     
/* 154 */     tc2Null.Children.createNewShapeArray(tc1Null.Shape.length);
/*     */     
/* 156 */     for (int j = 0; j < tc1Null.Shape.length; j++) {
/*     */       
/* 158 */       (tc2Null.Children.Shape[j]).Id = id++;
/*     */       
/* 160 */       (tc2Null.Children.Shape[j]).Name = (tc1Null.Shape[j]).Name;
/* 161 */       (tc2Null.Children.Shape[j]).IsDecorative = (tc1Null.Shape[j]).IsDecorative;
/* 162 */       (tc2Null.Children.Shape[j]).IsFixed = (tc1Null.Shape[j]).IsFixed;
/* 163 */       (tc2Null.Children.Shape[j]).IsMirrored = (tc1Null.Shape[j]).IsMirrored;
/* 164 */       (tc2Null.Children.Shape[j]).Position = (tc1Null.Shape[j]).Position;
/* 165 */       (tc2Null.Children.Shape[j]).Offset = (tc1Null.Shape[j]).Offset;
/*     */       
/* 167 */       String[] rotation = (tc1Null.Shape[j]).Rotation.split(",");
/* 168 */       (tc2Null.Children.Shape[j]).Rotation = (rotation[0].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[0])))) + "," + (rotation[1].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[1])))) + "," + (rotation[2].equals("0") ? "0" : Float.toString((float)Math.toRadians(Float.parseFloat(rotation[2]))));
/*     */       
/* 170 */       (tc2Null.Children.Shape[j]).Size = (tc1Null.Shape[j]).Size;
/* 171 */       (tc2Null.Children.Shape[j]).TextureOffset = (tc1Null.Shape[j]).TextureOffset;
/*     */     } 
/* 173 */     return id;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/techne/TC1Json.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */