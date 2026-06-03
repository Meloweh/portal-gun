/*    */ package me.ichun.mods.ichunutil.common.core.config.types;
/*    */ 
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ public class Colour
/*    */ {
/*  9 */   public int r = 0;
/* 10 */   public int g = 0;
/* 11 */   public int b = 0;
/*    */ 
/*    */   
/*    */   public Colour(int clr) {
/* 15 */     this.r = clr >> 16 & 0xFF;
/* 16 */     this.g = clr >> 8 & 0xFF;
/* 17 */     this.b = clr & 0xFF;
/*    */   }
/*    */ 
/*    */   
/*    */   public Colour(int r, int g, int b) {
/* 22 */     this.r = r;
/* 23 */     this.g = g;
/* 24 */     this.b = b;
/*    */   }
/*    */ 
/*    */   
/*    */   public int getColour() {
/* 29 */     return (this.r << 16) + (this.g << 8) + this.b;
/*    */   }
/*    */ 
/*    */   
/*    */   public String serialize() {
/* 34 */     String rS = Integer.toHexString(this.r);
/* 35 */     String gS = Integer.toHexString(this.g);
/* 36 */     String bS = Integer.toHexString(this.b);
/* 37 */     while (rS.length() < 2)
/*    */     {
/* 39 */       rS = "0" + rS;
/*    */     }
/* 41 */     while (gS.length() < 2)
/*    */     {
/* 43 */       gS = "0" + gS;
/*    */     }
/* 45 */     while (bS.length() < 2)
/*    */     {
/* 47 */       bS = "0" + bS;
/*    */     }
/* 49 */     return "#" + rS + gS + bS;
/*    */   }
/*    */ 
/*    */   
/*    */   public void deserialize(String s) {
/* 54 */     int clr = Integer.decode(s).intValue();
/* 55 */     this.r = clr >> 16 & 0xFF;
/* 56 */     this.g = clr >> 8 & 0xFF;
/* 57 */     this.b = clr & 0xFF;
/*    */   }
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public void setColourToCurrent() {
/* 63 */     setColourToCurrent(255);
/*    */   }
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public void setColourToCurrent(int alpha) {
/* 69 */     GlStateManager.func_179131_c(this.r / 255.0F, this.g / 255.0F, this.b / 255.0F, alpha / 255.0F);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/config/types/Colour.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */