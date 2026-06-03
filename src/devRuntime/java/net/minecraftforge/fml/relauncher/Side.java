package net.minecraftforge.fml.relauncher;

/**
 * Dev-runtime override for a ForgeGradle 1.12.x generation bug that can add a
 * bogus BUKKIT enum value and crash FML network channel setup.
 */
public enum Side
{
    CLIENT,
    SERVER;

    public boolean isServer()
    {
        return this == SERVER;
    }

    public boolean isClient()
    {
        return this == CLIENT;
    }
}
