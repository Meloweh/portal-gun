package gnu.trove.map.hash;

import java.util.HashMap;
import java.util.Map;

public class TIntFloatHashMap {
  private final Map<Integer, Float> values = new HashMap<>();

  public float get(int key) {
    Float value = this.values.get(key);
    return value == null ? 0.0F : value.floatValue();
  }

  public void put(int key, float value) {
    this.values.put(key, value);
  }

  public boolean containsKey(int key) {
    return this.values.containsKey(key);
  }

  public void clear() {
    this.values.clear();
  }
}
