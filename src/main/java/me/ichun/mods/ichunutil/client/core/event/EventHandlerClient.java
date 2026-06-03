package me.ichun.mods.ichunutil.client.core.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import me.ichun.mods.ichunutil.client.keybind.KeyBind;
import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;

public class EventHandlerClient {
  public int ticks;
  public float renderTick;
  public boolean hasScreen;
  public ArrayList<KeyBind> keyBindList = new ArrayList<>();
  public HashMap<KeyBinding, KeyBind> mcKeyBindList = new HashMap<>();
  private WorldClient renderGlobalWorldInstance;

  @SubscribeEvent
  public void onRenderSpecificHand(RenderSpecificHandEvent event) {
    ItemRenderingHelper.onRenderSpecificHand(event);
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    Minecraft mc = Minecraft.getMinecraft();
    this.renderTick = event.renderTickTime;
    if (event.phase == TickEvent.Phase.START) {
      ItemRenderingHelper.handlePreRender(mc);
      this.renderGlobalWorldInstance = mc.world;
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    Minecraft mc = Minecraft.getMinecraft();
    this.hasScreen = mc.currentScreen != null;
    if (mc.world != null) {
      for (KeyBind bind : this.keyBindList) {
        bind.tick();
      }
      for (Map.Entry<KeyBinding, KeyBind> e : this.mcKeyBindList.entrySet()) {
        if (e.getValue().keyIndex != e.getKey().getKeyCode()) {
          e.setValue(new KeyBind(e.getKey().getKeyCode(), false, false, false, true).setIsMinecraftBind());
        }
        e.getValue().tick();
      }
      if (!mc.isGamePaused()) {
        GrabHandler.tick(Side.CLIENT);
      }
    }
    this.ticks++;
  }

  @SubscribeEvent
  public void onPlayerTick(TickEvent.PlayerTickEvent event) {
    if (event.side.isClient() && event.phase == TickEvent.Phase.END) {
      ItemRenderingHelper.handlePlayerTick(Minecraft.getMinecraft(), event.player);
    }
  }

  @SubscribeEvent
  public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
    Minecraft.getMinecraft().addScheduledTask((Runnable)this::onClientDisconnect);
  }

  public void onClientDisconnect() {
    GrabHandler.grabbedEntities.get(Side.CLIENT).clear();
  }

  public WorldClient getRenderGlobalWorldInstance() {
    return this.renderGlobalWorldInstance;
  }
}
