package net.minecraftforge.fml.relauncher;

/** Compatibility enum for the pre-1.13 FML side type used internally here. */
public enum Side
{
  CLIENT,
  SERVER;

  public boolean isClient()
  {
    return this == CLIENT;
  }

  public boolean isServer()
  {
    return this == SERVER;
  }
}
