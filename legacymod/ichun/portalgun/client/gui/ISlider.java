package portalgun.client.gui;

import cpw.mods.fml.common.Side;
import cpw.mods.fml.common.asm.SideOnly;

@SideOnly(Side.CLIENT)
public interface ISlider {
  void onChangeSliderValue(GuiSlider paramGuiSlider);
}


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/gui/ISlider.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */