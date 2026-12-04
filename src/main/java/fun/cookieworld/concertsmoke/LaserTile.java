package fun.cookieworld.concertsmoke;

import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class LaserTile extends MachineTile implements ITickableTileEntity {
    public static final int MAX_BEAMS = 16;
    public static final int MIN_RANGE = 4;
    public static final int MAX_RANGE = 48;
    public static Consumer<LaserTile> clientTicker = tile -> {};

    private LaserMode mode = LaserMode.FAN;
    private int color = 0x30FF60;
    private int beams = 7;
    private int range = 24;
    private int speed = 35;
    private boolean aimUp = true;
    public final float[] beamLengths = new float[MAX_BEAMS];

    public LaserTile() {
        super(ConcertSmoke.LASER_TILE.get());
        Arrays.fill(beamLengths, -1F);
    }

    public LaserMode mode() { return mode; }
    public int color() { return color; }
    public int beams() { return beams; }
    public int range() { return range; }
    public int speed() { return speed; }
    public boolean aimUp() { return aimUp; }

    public void apply(LaserMode newMode, int newColor, int newBeams, int newRange, int newSpeed, boolean newAimUp) {
        mode = newMode;
        color = newColor & 0xFFFFFF;
        beams = MathHelper.clamp(newBeams, 1, MAX_BEAMS);
        range = MathHelper.clamp(newRange, MIN_RANGE, MAX_RANGE);
        speed = MathHelper.clamp(newSpeed, 0, 100);
        aimUp = newAimUp;
        sync();
    }

    @Override
    public void tick() {
        if (level != null && level.isClientSide) {
            clientTicker.accept(this);
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(worldPosition).inflate(range + 1);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public double getViewDistance() {
        return 128;
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("Mode", mode.ordinal());
        tag.putInt("Color", color);
        tag.putInt("Beams", beams);
        tag.putInt("Range", range);
        tag.putInt("Speed", speed);
        tag.putBoolean("AimUp", aimUp);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        mode = LaserMode.byId(tag.getInt("Mode"));
        color = tag.contains("Color") ? tag.getInt("Color") & 0xFFFFFF : 0x30FF60;
        beams = tag.contains("Beams") ? MathHelper.clamp(tag.getInt("Beams"), 1, MAX_BEAMS) : 7;
        range = tag.contains("Range") ? MathHelper.clamp(tag.getInt("Range"), MIN_RANGE, MAX_RANGE) : 24;
        speed = tag.contains("Speed") ? MathHelper.clamp(tag.getInt("Speed"), 0, 100) : 35;
        aimUp = !tag.contains("AimUp") || tag.getBoolean("AimUp");
    }
}
