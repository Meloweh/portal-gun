/*     */ package portalgun.client.gui;
/*     */ 
/*     */ import ast;
/*     */ import aue;
/*     */ import cpw.mods.fml.common.network.PacketDispatcher;
/*     */ import eg;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.DataOutputStream;
/*     */ import java.io.IOException;
/*     */ import org.lwjgl.opengl.GL11;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityAFP;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GuiAFP
/*     */   extends aue
/*     */   implements ISlider
/*     */ {
/*     */   private TileEntityAFP afp;
/*     */   private double pHori;
/*     */   private double pVert;
/*     */   private boolean powered;
/*     */   
/*     */   public GuiAFP(TileEntityAFP AFP) {
/*  28 */     this.afp = AFP;
/*  29 */     this.pHori = this.afp.strHori;
/*  30 */     this.pVert = this.afp.strVert;
/*  31 */     this.powered = this.afp.needsPower;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void A_() {
/*  37 */     this.i.clear();
/*     */     
/*  39 */     this.i.add(new ast(0, this.g / 2 - 100, this.h / 4 + 130, "Done"));
/*  40 */     this.i.add(new GuiSlider(1, this.g / 2 - 74, this.h / 4 + 5, "Horizontal Power: ", (this.afp.set == 2) ? 1.0D : 0.0D, 5.0D, this.afp.strHori, this));
/*  41 */     this.i.add(new GuiSlider(2, this.g / 2 - 74, this.h / 4 + 45, "Vertical Power: ", (this.afp.set <= 1) ? 1.0D : 0.0D, 5.0D, this.afp.strVert, this));
/*     */     
/*  43 */     this.i.add(new ast(3, this.g / 2 - 74, this.h / 4 + 85, 150, 20, "Needs redstone: " + (this.afp.needsPower ? "Yes" : "No")));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(char c, int i) {
/*  49 */     super.a(c, i);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(ast guibutton) {
/*  55 */     if (!this.afp.k.J && this.afp.pair == null) {
/*     */       
/*  57 */       this.afp.remove();
/*  58 */       this.f.a(null);
/*     */     } 
/*  60 */     if (guibutton.f == 0) {
/*     */       
/*  62 */       this.f.a(null);
/*  63 */       if (this.afp.k.J) {
/*     */         
/*  65 */         ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/*  66 */         DataOutputStream dataStream = new DataOutputStream(bytes);
/*     */         
/*     */         try {
/*  69 */           dataStream.writeInt(this.afp.l);
/*  70 */           dataStream.writeInt(this.afp.m);
/*  71 */           dataStream.writeInt(this.afp.n);
/*     */           
/*  73 */           dataStream.writeDouble(this.pHori);
/*  74 */           dataStream.writeDouble(this.pVert);
/*  75 */           dataStream.writeBoolean(this.powered);
/*     */           
/*  77 */           PacketDispatcher.sendPacketToServer((eg)PacketDispatcher.getTinyPacket(PortalGun.instance, (short)3, bytes.toByteArray()));
/*     */         }
/*  79 */         catch (IOException e) {
/*     */           
/*  81 */           e.printStackTrace();
/*     */         } 
/*  83 */         this.f.a(null);
/*     */       } 
/*     */     } 
/*  86 */     if (guibutton.f == 3)
/*     */     {
/*  88 */       if (this.afp.k.J) {
/*     */         
/*  90 */         this.powered = !this.powered;
/*  91 */         guibutton.e = "Needs redstone: " + (this.powered ? "Yes" : "No");
/*     */       }
/*     */       else {
/*     */         
/*  95 */         this.afp.needsPower = !this.afp.needsPower;
/*  96 */         this.afp.pair.needsPower = this.afp.needsPower;
/*  97 */         this.f.e.i(this.afp.l, this.afp.m, this.afp.n);
/*  98 */         guibutton.e = "Needs redstone: " + (this.afp.needsPower ? "Yes" : "No");
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int i, int j, float f) {
/* 106 */     z_();
/* 107 */     GL11.glPushMatrix();
/* 108 */     GL11.glScalef(1.0F, 1.0F, 1.0F);
/* 109 */     a(this.l, "Edit Aerial Faith Plate:", this.g / 2, this.h / 4 - 35, 14737632);
/* 110 */     GL11.glPopMatrix();
/* 111 */     super.a(i, j, f);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean f() {
/* 117 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onChangeSliderValue(GuiSlider slider) {
/* 123 */     if (slider.f == 1)
/*     */     {
/* 125 */       this.pHori = slider.sliderValue * (slider.maxValue - slider.minValue) + slider.minValue;
/*     */     }
/* 127 */     if (slider.f == 2)
/*     */     {
/* 129 */       this.pVert = slider.sliderValue * (slider.maxValue - slider.minValue) + slider.minValue;
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/gui/GuiAFP.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */