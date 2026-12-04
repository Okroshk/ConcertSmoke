package fun.cookieworld.concertsmoke;

import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.util.math.MathHelper;

public class SmokeMachineTile extends MachineTile implements ITickableTileEntity {
    public static final int MAX_DURATION_SECONDS = 600;
    public static Consumer<SmokeMachineTile> clientTicker = tile -> {};

    private SmokeMode mode = SmokeMode.FLOOR_FOG;
    private int color = 0xFFFFFF;
    private int density = 60;
    private int duration = 0;
    private int remaining = 0;

    public SmokeMachineTile() {
        super(ConcertSmoke.SMOKE_TILE.get());
    }

    public SmokeMode mode() { return mode; }
    public int color() { return color; }
    public int density() { return density; }
    public int duration() { return duration; }
    public int remainingSeconds() { return (remaining + 19) / 20; }

    public void apply(SmokeMode newMode, int newColor, int newDensity, int newDuration) {
        int clamped = MathHelper.clamp(newDuration, 0, MAX_DURATION_SECONDS);
        if (clamped != duration) {
            duration = clamped;
            remaining = running ? clamped * 20 : 0;
        }
        mode = newMode;
        color = newColor & 0xFFFFFF;
        density = MathHelper.clamp(newDensity, 1, 100);
        sync();
    }

    @Override
    public void setRunning(boolean value) {
        remaining = value ? duration * 20 : 0;
        super.setRunning(value);
    }

    @Override
    public void tick() {
        if (level == null) {
            return;
        }
        if (level.isClientSide) {
            clientTicker.accept(this);
        } else if (running && duration > 0) {
            if (--remaining <= 0) {
                setRunning(false);
            } else {
                setChanged();
            }
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("Mode", mode.ordinal());
        tag.putInt("Color", color);
        tag.putInt("Density", density);
        tag.putInt("Duration", duration);
        tag.putInt("Remaining", remaining);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        mode = SmokeMode.byId(tag.getInt("Mode"));
        color = tag.contains("Color") ? tag.getInt("Color") & 0xFFFFFF : 0xFFFFFF;
        density = tag.contains("Density") ? MathHelper.clamp(tag.getInt("Density"), 1, 100) : 60;
        duration = MathHelper.clamp(tag.getInt("Duration"), 0, MAX_DURATION_SECONDS);
        remaining = Math.max(0, tag.getInt("Remaining"));
    }
}
