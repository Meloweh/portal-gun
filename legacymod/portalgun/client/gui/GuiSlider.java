/*     */ package portalgun.client.gui;
/*     */ 
/*     */ import ast;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ 
/*     */ 
/*     */ 
/*     */ @SideOnly(Side.CLIENT)
/*     */ public class GuiSlider
/*     */   extends ast
/*     */ {
/*  15 */   public double sliderValue = 1.0D;
/*     */   
/*  17 */   public String dispString = "";
/*     */ 
/*     */   
/*     */   public boolean dragging = false;
/*     */   
/*  22 */   public double minValue = 0.0D;
/*  23 */   public double maxValue = 5.0D;
/*     */   
/*  25 */   public ISlider parent = null;
/*     */ 
/*     */   
/*     */   public GuiSlider(int par1, int par2, int par3, String displayStr, double minVal, double maxVal, double par6, ISlider par) {
/*  29 */     super(par1, par2, par3, 150, 20, displayStr);
/*  30 */     this.minValue = minVal;
/*  31 */     this.maxValue = maxVal;
/*  32 */     this.sliderValue = (par6 - this.minValue) / (this.maxValue - this.minValue);
/*  33 */     this.dispString = displayStr;
/*  34 */     this.parent = par;
/*     */     
/*  36 */     String val = Double.toString(this.sliderValue * (this.maxValue - this.minValue) + this.minValue);
/*     */     
/*  38 */     if (val.length() > 4) {
/*     */       
/*  40 */       val = val.substring(0, 4);
/*     */     }
/*     */     else {
/*     */       
/*  44 */       while (val.length() < 4)
/*     */       {
/*  46 */         val = val + "0";
/*     */       }
/*     */     } 
/*     */     
/*  50 */     this.e = this.dispString + val;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected int a(boolean par1) {
/*  60 */     return 0;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void b(Minecraft par1Minecraft, int par2, int par3) {
/*  68 */     if (this.h) {
/*     */       
/*  70 */       if (this.dragging) {
/*     */         
/*  72 */         this.sliderValue = ((par2 - this.c + 4) / (this.a - 8));
/*     */         
/*  74 */         if (this.sliderValue < 0.0D)
/*     */         {
/*  76 */           this.sliderValue = 0.0D;
/*     */         }
/*     */         
/*  79 */         if (this.sliderValue > 1.0D)
/*     */         {
/*  81 */           this.sliderValue = 1.0D;
/*     */         }
/*     */         
/*  84 */         String val = Double.toString(this.sliderValue * (this.maxValue - this.minValue) + this.minValue);
/*     */         
/*  86 */         if (val.length() > 4) {
/*     */           
/*  88 */           val = val.substring(0, 4);
/*     */         }
/*     */         else {
/*     */           
/*  92 */           while (val.length() < 4)
/*     */           {
/*  94 */             val = val + "0";
/*     */           }
/*     */         } 
/*     */         
/*  98 */         this.e = this.dispString + val;
/*  99 */         this.parent.onChangeSliderValue(this);
/*     */       } 
/*     */       
/* 102 */       GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/* 103 */       b(this.c + (int)(this.sliderValue * (this.a - 8)), this.d, 0, 66, 4, 20);
/* 104 */       b(this.c + (int)(this.sliderValue * (this.a - 8)) + 4, this.d, 196, 66, 4, 20);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean c(Minecraft par1Minecraft, int par2, int par3) {
/* 114 */     if (super.c(par1Minecraft, par2, par3)) {
/*     */       
/* 116 */       this.sliderValue = ((par2 - this.c + 4) / (this.a - 8));
/*     */       
/* 118 */       if (this.sliderValue < 0.0D)
/*     */       {
/* 120 */         this.sliderValue = 0.0D;
/*     */       }
/*     */       
/* 123 */       if (this.sliderValue > 1.0D)
/*     */       {
/* 125 */         this.sliderValue = 1.0D;
/*     */       }
/*     */       
/* 128 */       String val = Double.toString(this.sliderValue * (this.maxValue - this.minValue) + this.minValue);
/*     */       
/* 130 */       if (val.length() > 4) {
/*     */         
/* 132 */         val = val.substring(0, 4);
/*     */       }
/*     */       else {
/*     */         
/* 136 */         while (val.length() < 4)
/*     */         {
/* 138 */           val = val + "0";
/*     */         }
/*     */       } 
/*     */       
/* 142 */       this.e = this.dispString + val;
/* 143 */       this.parent.onChangeSliderValue(this);
/* 144 */       this.dragging = true;
/* 145 */       return true;
/*     */     } 
/*     */ 
/*     */     
/* 149 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int par1, int par2) {
/* 158 */     this.dragging = false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/gui/GuiSlider.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */