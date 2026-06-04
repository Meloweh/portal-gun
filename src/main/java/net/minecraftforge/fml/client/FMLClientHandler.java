package net.minecraftforge.fml.client;

public final class FMLClientHandler {
  private static final FMLClientHandler INSTANCE = new FMLClientHandler();

  private FMLClientHandler() {}

  public static FMLClientHandler instance() {
    return INSTANCE;
  }

  public boolean hasOptifine() {
    return false;
  }
}
