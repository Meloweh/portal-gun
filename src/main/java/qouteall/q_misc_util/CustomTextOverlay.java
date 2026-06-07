package qouteall.q_misc_util;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class CustomTextOverlay {
    public static void putText(Component component, double durationSeconds, String key) {
        Helper.LOGGER.info(component.getString());
    }
    
    public static void putText(Component component, double durationSeconds) {
        putText(component, durationSeconds, "5_defaultKey");
    }
    
    public static void putText(Component component, String key) {
        putText(component, 0.2, key);
    }
    
    public static void putText(Component component) {
        putText(component, 0.2, "5_defaultKey");
    }
    
    public static boolean remove(String key) {
        return false;
    }
    
    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }
}
