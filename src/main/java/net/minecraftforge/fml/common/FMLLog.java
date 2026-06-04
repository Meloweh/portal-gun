package net.minecraftforge.fml.common;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class FMLLog
{
  private static final Logger LOGGER = LogManager.getLogger("FML");

  private FMLLog() {}

  public static void log(Level level, Throwable throwable, String message, Object... args)
  {
    LOGGER.log(level, String.format(message, args), throwable);
  }
}
