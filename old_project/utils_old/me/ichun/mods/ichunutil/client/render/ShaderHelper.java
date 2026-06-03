/*     */ package me.ichun.mods.ichunutil.client.render;
/*     */ 
/*     */ import gnu.trove.map.hash.TIntFloatHashMap;
/*     */ import gnu.trove.map.hash.TIntIntHashMap;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.client.renderer.OpenGlHelper;
/*     */ import org.lwjgl.opengl.ARBShaderObjects;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public final class ShaderHelper
/*     */ {
/*     */   private static final int VERT = 35633;
/*     */   private static final int FRAG = 35632;
/*  21 */   private static TIntFloatHashMap prevTime = new TIntFloatHashMap();
/*  22 */   private static TIntIntHashMap timeUniformLocation = new TIntIntHashMap();
/*     */ 
/*     */   
/*     */   public static void useShader(int shader, IShaderCallback callback) {
/*  26 */     if (!supportsShaders()) {
/*     */       return;
/*     */     }
/*     */ 
/*     */     
/*  31 */     ARBShaderObjects.glUseProgramObjectARB(shader);
/*     */     
/*  33 */     if (shader != 0) {
/*     */       
/*  35 */       float frameTime = iChunUtil.eventHandlerClient.ticks + iChunUtil.eventHandlerClient.renderTick;
/*  36 */       boolean newFrame = (frameTime != prevTime.get(shader));
/*     */       
/*  38 */       if (!timeUniformLocation.containsKey(shader))
/*     */       {
/*  40 */         timeUniformLocation.put(shader, ARBShaderObjects.glGetUniformLocationARB(shader, "time"));
/*     */       }
/*     */       
/*  43 */       if (newFrame && timeUniformLocation.get(shader) >= 0) {
/*     */         
/*  45 */         ARBShaderObjects.glUniform1fARB(timeUniformLocation.get(shader), frameTime);
/*  46 */         prevTime.put(shader, frameTime);
/*     */       } 
/*     */       
/*  49 */       if (callback != null)
/*     */       {
/*  51 */         callback.call(shader, newFrame);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void useShader(int shader) {
/*  58 */     useShader(shader, null);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void releaseShader() {
/*  63 */     useShader(0);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean supportsShaders() {
/*  68 */     return OpenGlHelper.field_148824_g;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static int createProgram(String vert, String frag) {
/*  75 */     if (!supportsShaders())
/*     */     {
/*  77 */       return -1;
/*     */     }
/*     */     
/*  80 */     int vertId = 0, fragId = 0, program = 0;
/*  81 */     if (vert != null)
/*     */     {
/*  83 */       vertId = createShader(vert, 35633);
/*     */     }
/*  85 */     if (frag != null)
/*     */     {
/*  87 */       fragId = createShader(frag, 35632);
/*     */     }
/*     */     
/*  90 */     program = ARBShaderObjects.glCreateProgramObjectARB();
/*  91 */     if (program == 0)
/*     */     {
/*  93 */       return 0;
/*     */     }
/*     */     
/*  96 */     if (vert != null)
/*     */     {
/*  98 */       ARBShaderObjects.glAttachObjectARB(program, vertId);
/*     */     }
/* 100 */     if (frag != null)
/*     */     {
/* 102 */       ARBShaderObjects.glAttachObjectARB(program, fragId);
/*     */     }
/*     */     
/* 105 */     ARBShaderObjects.glLinkProgramARB(program);
/* 106 */     if (ARBShaderObjects.glGetObjectParameteriARB(program, 35714) == 0) {
/*     */       
/* 108 */       iChunUtil.LOGGER.error(getLogInfo(program));
/* 109 */       ARBShaderObjects.glDeleteObjectARB(program);
/* 110 */       return 0;
/*     */     } 
/*     */     
/* 113 */     ARBShaderObjects.glValidateProgramARB(program);
/* 114 */     if (ARBShaderObjects.glGetObjectParameteriARB(program, 35715) == 0) {
/*     */       
/* 116 */       iChunUtil.LOGGER.error(getLogInfo(program));
/* 117 */       ARBShaderObjects.glDeleteObjectARB(program);
/* 118 */       return 0;
/*     */     } 
/*     */     
/* 121 */     prevTime.put(program, -1.0F);
/*     */     
/* 123 */     return program;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private static int createShader(String shaderString, int shaderType) {
/* 129 */     int shader = 0;
/*     */ 
/*     */     
/*     */     try {
/* 133 */       shader = ARBShaderObjects.glCreateShaderObjectARB(shaderType);
/*     */       
/* 135 */       if (shader == 0)
/*     */       {
/* 137 */         return 0;
/*     */       }
/*     */       
/* 140 */       ARBShaderObjects.glShaderSourceARB(shader, shaderString);
/* 141 */       ARBShaderObjects.glCompileShaderARB(shader);
/*     */       
/* 143 */       if (ARBShaderObjects.glGetObjectParameteriARB(shader, 35713) == 0)
/*     */       {
/* 145 */         throw new RuntimeException("Error creating shader: " + getLogInfo(shader));
/*     */       }
/*     */       
/* 148 */       return shader;
/*     */     }
/* 150 */     catch (Exception e) {
/*     */       
/* 152 */       ARBShaderObjects.glDeleteObjectARB(shader);
/* 153 */       e.printStackTrace();
/* 154 */       return -1;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private static String getLogInfo(int obj) {
/* 161 */     return ARBShaderObjects.glGetInfoLogARB(obj, ARBShaderObjects.glGetObjectParameteriARB(obj, 35716));
/*     */   }
/*     */   
/*     */   public static interface IShaderCallback {
/*     */     void call(int param1Int, boolean param1Boolean);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/render/ShaderHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */