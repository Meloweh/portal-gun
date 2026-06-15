/*    */ package portalgun.client.render;
/*    */ 
/*    */ import net.minecraftforge.client.IItemRenderer;
/*    */ import um;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ItemRenderItemMulti
/*    */   implements IItemRenderer
/*    */ {
/*    */   public boolean isBlockRender(um item) {
/* 12 */     return (item.j() != 8 && item.j() != 9 && item.j() != 11 && item.j() != 13);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean handleRenderType(um item, IItemRenderer.ItemRenderType type) {
/* 19 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, um item, IItemRenderer.ItemRendererHelper helper) {
/* 26 */     return false;
/*    */   }
/*    */   
/*    */   public void renderItem(IItemRenderer.ItemRenderType type, um item, Object... data) {}
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/ItemRenderItemMulti.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */