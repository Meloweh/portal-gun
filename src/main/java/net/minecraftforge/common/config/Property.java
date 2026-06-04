package net.minecraftforge.common.config;

public class Property
{
  private final Configuration owner;
  private final String key;
  private String value;

  Property(Configuration owner, String key, String value)
  {
    this.owner = owner;
    this.key = key;
    this.value = value;
  }

  public void set(int value)
  {
    set(Integer.toString(value));
  }

  public void set(String value)
  {
    if (!this.value.equals(value))
    {
      this.value = value;
      this.owner.setValue(this.key, value);
    }
  }

  String getString()
  {
    return this.value;
  }
}
