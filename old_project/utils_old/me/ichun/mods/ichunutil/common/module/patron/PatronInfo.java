/*    */ package me.ichun.mods.ichunutil.common.module.patron;
/*    */ 
/*    */ 
/*    */ public class PatronInfo
/*    */ {
/*    */   public final String id;
/*    */   public int effectType;
/*    */   public boolean showEffect;
/*    */   
/*    */   public PatronInfo(String id, int effectType, boolean showEffect) {
/* 11 */     this.id = id;
/* 12 */     this.effectType = effectType;
/* 13 */     this.showEffect = showEffect;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean equals(Object obj) {
/* 19 */     return (obj instanceof PatronInfo && ((PatronInfo)obj).id.equals(this.id));
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public int hashCode() {
/* 25 */     return this.id.hashCode();
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/patron/PatronInfo.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */