package github.meloweh.portalgun.entity;

public enum TurretVariant {
  SENTRY,
  ORACLE,
  DEFECTIVE;

  public static TurretVariant byId(int id) {
    TurretVariant[] values = values();
    return values[Math.floorMod(id, values.length)];
  }
}
