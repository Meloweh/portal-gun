package gnu.trove.map.hash;

import java.util.HashMap;
import java.util.Map;

public class TIntIntHashMap {
  private final Map<Integer, Integer> values = new HashMap<>();

  public int get(int key) {
    Integer value = this.values.get(key);
    return value == null ? 0 : value.intValue();
  }

  public void put(int key, int value) {
    this.values.put(key, value);
  }

  public boolean containsKey(int key) {
    return this.values.containsKey(key);
  }

  public void clear() {
    this.values.clear();
  }
}
