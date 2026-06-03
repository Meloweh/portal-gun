/*    */ package me.ichun.mods.ichunutil.common.module.tabula.formats.types;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.gui.window.IWorkspace;
/*    */ import me.ichun.mods.ichunutil.client.gui.window.element.IListable;
/*    */ import me.ichun.mods.ichunutil.common.module.tabula.project.ProjectInfo;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ public abstract class Exporter
/*    */   implements IListable
/*    */ {
/*    */   public final String name;
/*    */   
/*    */   public Exporter(String name) {
/* 15 */     this.name = name;
/*    */   }
/*    */ 
/*    */   
/*    */   public abstract boolean export(ProjectInfo paramProjectInfo, Object... paramVarArgs);
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public boolean override(IWorkspace workspace) {
/* 23 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public String getName() {
/* 30 */     return this.name;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/formats/types/Exporter.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */