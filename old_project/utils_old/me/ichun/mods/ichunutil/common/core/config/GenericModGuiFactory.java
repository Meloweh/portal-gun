/*    */ package me.ichun.mods.ichunutil.common.core.config;
/*    */ 
/*    */ import java.util.Set;
/*    */ import me.ichun.mods.ichunutil.client.gui.config.GuiConfigs;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.gui.GuiScreen;
/*    */ import net.minecraftforge.fml.client.IModGuiFactory;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenericModGuiFactory
/*    */   implements IModGuiFactory
/*    */ {
/*    */   public void initialize(Minecraft mc) {}
/*    */   
/*    */   public boolean hasConfigGui() {
/* 20 */     return true;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public GuiScreen createConfigGui(GuiScreen parentScreen) {
/* 26 */     return (GuiScreen)new GuiConfigs(parentScreen);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public Set<IModGuiFactory.RuntimeOptionCategoryElement> runtimeGuiCategories() {
/* 32 */     return null;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/config/GenericModGuiFactory.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */