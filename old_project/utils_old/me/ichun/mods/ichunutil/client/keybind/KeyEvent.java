/*    */ package me.ichun.mods.ichunutil.client.keybind;
/*    */ 
/*    */ import net.minecraftforge.fml.common.eventhandler.Event;
/*    */ 
/*    */ public class KeyEvent
/*    */   extends Event
/*    */ {
/*    */   public final KeyBind keyBind;
/*    */   
/*    */   public KeyEvent(KeyBind keyBind) {
/* 11 */     this.keyBind = keyBind;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/client/keybind/KeyEvent.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */