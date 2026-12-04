package fun.cookieworld.concertsmoke;

public enum SmokeMode {
    FLOOR_FOG, CANNON, CLOUD;

    public static SmokeMode byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : FLOOR_FOG;
    }

    public String translationKey() {
        return "gui.concertsmoke.mode." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
