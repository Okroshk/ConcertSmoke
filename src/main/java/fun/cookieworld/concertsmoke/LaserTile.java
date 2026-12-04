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
    public static final int AIM_UP = 0;
    public static final int AIM_FRONT = 1;
    public static final int AIM_ALL = 6;
    public static final int MAX_THICKNESS = 10;
    public static Consumer<LaserTile> clientTicker = tile -> {};

    private LaserMode mode = LaserMode.FAN;
    private int color = 0x30FF60;
    private int beams = 7;
    private int range = 24;
    private int speed = 35;
    private int aim = AIM_UP;
    private int thickness = 3;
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
    public int aim() { return aim; }
    public int thickness() { return thickness; }

    public void apply(LaserMode newMode, int newColor, int newBeams, int newRange, int newSpeed, int newAim, int newThickness) {
        mode = newMode;
        color = newColor & 0xFFFFFF;
        beams = MathHelper.clamp(newBeams, 1, MAX_BEAMS);
        range = MathHelper.clamp(newRange, MIN_RANGE, MAX_RANGE);
        speed = MathHelper.clamp(newSpeed, 0, 100);
        aim = MathHelper.clamp(newAim, AIM_UP, AIM_ALL);
        thickness = MathHelper.clamp(newThickness, 1, MAX_THICKNESS);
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
        tag.putInt("Aim", aim);
        tag.putInt("Thickness", thickness);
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
        // Worlds from 1.1.x stored only "up or forward".
        aim = tag.contains("Aim") ? MathHelper.clamp(tag.getInt("Aim"), AIM_UP, AIM_ALL)
                : tag.contains("AimUp") && !tag.getBoolean("AimUp") ? AIM_FRONT : AIM_UP;
        thickness = tag.contains("Thickness") ? MathHelper.clamp(tag.getInt("Thickness"), 1, MAX_THICKNESS) : 3;
    }
}
