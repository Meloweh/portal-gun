/*     */ package me.ichun.mods.ichunutil.client.gui;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.Window;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.Element;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementButton;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.ElementNumberInput;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.GuiTextField;
/*     */ import net.minecraft.client.gui.ScaledResolution;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
/*     */ import org.lwjgl.input.Keyboard;
/*     */ import org.lwjgl.input.Mouse;
/*     */ import org.lwjgl.util.vector.Vector3f;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GuiItemRendererSetter
/*     */   extends IWorkspace
/*     */ {
/*     */   public int oriScale;
/*     */   public WindowItemRendererSetter windowItemRendererSetter;
/*  25 */   public static ItemTransformVec3f itemTransformVec3f = ItemTransformVec3f.field_178366_a;
/*     */ 
/*     */   
/*     */   public GuiItemRendererSetter(int scale) {
/*  29 */     this.VARIABLE_LEVEL = 0;
/*     */     
/*  31 */     this.oriScale = scale;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73866_w_() {
/*  37 */     super.func_73866_w_();
/*     */     
/*  39 */     this.levels.clear();
/*     */     
/*  41 */     ArrayList<Window> level = new ArrayList<>();
/*     */     
/*  43 */     this.windowItemRendererSetter = new WindowItemRendererSetter(this, 0, 0, 160, 110);
/*     */     
/*  45 */     level.add(this.windowItemRendererSetter);
/*     */     
/*  47 */     this.levels.add(level);
/*  48 */     this.levels.add(new ArrayList());
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_146281_b() {
/*  54 */     Keyboard.enableRepeatEvents(false);
/*     */     
/*  56 */     (Minecraft.func_71410_x()).field_71474_y.field_74335_Z = this.oriScale;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_73868_f() {
/*  62 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canClickOnElement(Window window, Element element) {
/*  68 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73863_a(int mouseX, int mouseY, float renderTick) {
/*  74 */     if (this.field_146297_k == null) {
/*     */       return;
/*     */     }
/*     */     
/*  78 */     Minecraft mc = Minecraft.func_71410_x();
/*     */     
/*  80 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/*     */     
/*  82 */     ScaledResolution resolution = new ScaledResolution(mc);
/*  83 */     GlStateManager.func_179128_n(5889);
/*  84 */     GlStateManager.func_179096_D();
/*  85 */     GlStateManager.func_179130_a(0.0D, resolution.func_78327_c(), resolution.func_78324_d(), 0.0D, -5000.0D, 5000.0D);
/*  86 */     GlStateManager.func_179128_n(5888);
/*  87 */     GlStateManager.func_179096_D();
/*     */     
/*  89 */     GlStateManager.func_179094_E();
/*     */     
/*  91 */     boolean onWindow = drawWindows(mouseX, mouseY);
/*     */     
/*  93 */     int scroll = Mouse.getDWheel();
/*     */     
/*  95 */     updateElementHovered(mouseX, mouseY, scroll);
/*     */     
/*  97 */     GlStateManager.func_179121_F();
/*     */     
/*  99 */     updateKeyStates();
/*     */     
/* 101 */     updateWindowDragged(mouseX, mouseY);
/*     */     
/* 103 */     updateElementDragged(mouseX, mouseY);
/*     */     
/* 105 */     GlStateManager.func_179128_n(5889);
/* 106 */     GlStateManager.func_179096_D();
/* 107 */     GlStateManager.func_179130_a(0.0D, resolution.func_78327_c(), resolution.func_78324_d(), 0.0D, 1000.0D, 3000.0D);
/* 108 */     GlStateManager.func_179128_n(5888);
/* 109 */     GlStateManager.func_179096_D();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_73869_a(char c, int key) {
/* 115 */     if (key == 1) {
/*     */       
/* 117 */       this.field_146297_k.func_147108_a(null);
/*     */       
/* 119 */       if (this.field_146297_k.field_71462_r == null)
/*     */       {
/* 121 */         this.field_146297_k.func_71381_h();
/*     */       }
/*     */     }
/* 124 */     else if (this.elementSelected != null) {
/*     */       
/* 126 */       this.elementSelected.keyInput(c, key);
/*     */     } 
/*     */   }
/*     */   
/*     */   public class WindowItemRendererSetter
/*     */     extends Window
/*     */   {
/*     */     public ElementNumberInput rotation;
/*     */     public ElementNumberInput position;
/*     */     public ElementNumberInput scale;
/*     */     public ElementButton printout;
/*     */     
/*     */     public WindowItemRendererSetter(IWorkspace parent, int x, int y, int w, int h) {
/* 139 */       super(parent, x, y, w, h, 40, 40, "Item Renderer", true);
/* 140 */       this.rotation = new ElementNumberInput(this, 10, 20, 140, 12, 0, "Rotation", 3, true, -360.0D, 360.0D, new double[] { GuiItemRendererSetter.itemTransformVec3f.field_178364_b.getX(), GuiItemRendererSetter.itemTransformVec3f.field_178364_b.getY(), GuiItemRendererSetter.itemTransformVec3f.field_178364_b.getZ() });
/* 141 */       this.position = new ElementNumberInput(this, 10, 40, 140, 12, 1, "Position", 3, true, -2.147483648E9D, 2.147483647E9D, new double[] { GuiItemRendererSetter.itemTransformVec3f.field_178365_c.getX(), GuiItemRendererSetter.itemTransformVec3f.field_178365_c.getY(), GuiItemRendererSetter.itemTransformVec3f.field_178365_c.getZ() });
/* 142 */       this.scale = new ElementNumberInput(this, 10, 60, 140, 12, 2, "Scale", 3, true, -2.147483648E9D, 2.147483647E9D, new double[] { GuiItemRendererSetter.itemTransformVec3f.field_178363_d.getX(), GuiItemRendererSetter.itemTransformVec3f.field_178363_d.getY(), GuiItemRendererSetter.itemTransformVec3f.field_178363_d.getZ() });
/* 143 */       this.printout = new ElementButton(this, 10, 80, 80, 16, -1, false, 0, 0, "PrintOut");
/*     */       
/* 145 */       this.elements.add(this.rotation);
/* 146 */       this.elements.add(this.position);
/* 147 */       this.elements.add(this.scale);
/* 148 */       this.elements.add(this.printout);
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public void elementTriggered(Element element) {
/* 154 */       super.elementTriggered(element);
/* 155 */       if (element.id == -1) {
/*     */         
/*     */         try {
/*     */           
/* 159 */           System.out.println(String.format("new ItemTransformVec3f(new Vector3f(%.2fF, %.2fF, %.2fF), new Vector3f(%.2fF, %.2fF, %.2fF), new Vector3f(%.2fF, %.2fF, %.2fF))", new Object[] {
/* 160 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.rotation.textFields.get(0)).func_146179_b())), 
/* 161 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.rotation.textFields.get(1)).func_146179_b())), 
/* 162 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.rotation.textFields.get(2)).func_146179_b())), 
/* 163 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.position.textFields.get(0)).func_146179_b())), 
/* 164 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.position.textFields.get(1)).func_146179_b())), 
/* 165 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.position.textFields.get(2)).func_146179_b())), 
/* 166 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.scale.textFields.get(0)).func_146179_b())), 
/* 167 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.scale.textFields.get(1)).func_146179_b())), 
/* 168 */                   Double.valueOf(Double.parseDouble(((GuiTextField)this.scale.textFields.get(2)).func_146179_b()))
/*     */                 }));
/*     */         }
/* 171 */         catch (Exception exception) {}
/*     */       }
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public void update() {
/* 178 */       super.update();
/*     */       
/*     */       try {
/* 181 */         ItemTransformVec3f vec = new ItemTransformVec3f(new Vector3f((float)Double.parseDouble(((GuiTextField)this.rotation.textFields.get(0)).func_146179_b()), (float)Double.parseDouble(((GuiTextField)this.rotation.textFields.get(1)).func_146179_b()), (float)Double.parseDouble(((GuiTextField)this.rotation.textFields.get(2)).func_146179_b())), new Vector3f((float)Double.parseDouble(((GuiTextField)this.position.textFields.get(0)).func_146179_b()), (float)Double.parseDouble(((GuiTextField)this.position.textFields.get(1)).func_146179_b()), (float)Double.parseDouble(((GuiTextField)this.position.textFields.get(2)).func_146179_b())), new Vector3f((float)Double.parseDouble(((GuiTextField)this.scale.textFields.get(0)).func_146179_b()), (float)Double.parseDouble(((GuiTextField)this.scale.textFields.get(1)).func_146179_b()), (float)Double.parseDouble(((GuiTextField)this.scale.textFields.get(2)).func_146179_b())));
/* 182 */         GuiItemRendererSetter.itemTransformVec3f = vec;
/*     */       }
/* 184 */       catch (Exception exception) {}
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/gui/GuiItemRendererSetter.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */