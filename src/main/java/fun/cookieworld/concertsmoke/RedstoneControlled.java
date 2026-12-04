package fun.cookieworld.concertsmoke;

/** Block entities that start on a rising redstone signal and stop on a falling one. */
public interface RedstoneControlled {
    void updatePower(boolean powered);
}
