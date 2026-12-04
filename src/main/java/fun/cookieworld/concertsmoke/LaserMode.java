package fun.cookieworld.concertsmoke;

public enum LaserMode {
    FAN, CONE, SHOW;

    public static LaserMode byId(int id) {
        LaserMode[] values = values();
        return id >= 0 && id < values.length ? values[id] : FAN;
    }

    public String translationKey() {
        return "gui.concertsmoke.laser.mode." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
