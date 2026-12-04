package fun.cookieworld.concertsmoke;

import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LaserProjectorBlockEntity extends BlockEntity implements RedstoneControlled {
    public static final int MAX_BEAMS = 16;
    public static final int MIN_RANGE = 4;
    public static final int MAX_RANGE = 48;
    public static final int AIM_UP = 0;
    public static final int AIM_FRONT = 1;
    public static final int AIM_ALL = 6;
    public static final int MAX_THICKNESS = 10;
    public static Consumer<LaserProjectorBlockEntity> clientTicker = laser -> {};

    private LaserMode mode = LaserMode.FAN;
    private int color = 0x30FF60;
    private int beams = 7;
    private int range = 24;
    private int speed = 35;
    private int aim = AIM_UP;
    private int thickness = 3;
    private boolean running = false;
    private boolean powered = false;
    /** Client-side cache of beam lengths after hitting walls, not saved. */
    public final float[] beamLengths = new float[MAX_BEAMS];

    public LaserProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ConcertSmoke.LASER_PROJECTOR_ENTITY.get(), pos, state);
        Arrays.fill(beamLengths, -1F);
    }

    public LaserMode mode() { return mode; }
    public int color() { return color; }
    public int beams() { return beams; }
    public int range() { return range; }
    public int speed() { return speed; }
    public int aim() { return aim; }
    public int thickness() { return thickness; }
    public boolean running() { return running; }

    public void apply(LaserMode newMode, int newColor, int newBeams, int newRange, int newSpeed, int newAim, int newThickness) {
        mode = newMode;
        color = newColor & 0xFFFFFF;
        beams = Mth.clamp(newBeams, 1, MAX_BEAMS);
        range = Mth.clamp(newRange, MIN_RANGE, MAX_RANGE);
        speed = Mth.clamp(newSpeed, 0, 100);
        aim = Mth.clamp(newAim, AIM_UP, AIM_ALL);
        thickness = Mth.clamp(newThickness, 1, MAX_THICKNESS);
        sync();
    }

    public void setRunning(boolean value) {
        running = value;
        sync();
    }

    @Override
    public void updatePower(boolean value) {
        if (value != powered) {
            powered = value;
            setRunning(value);
        }
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Mode", mode.ordinal());
        tag.putInt("Color", color);
        tag.putInt("Beams", beams);
        tag.putInt("Range", range);
        tag.putInt("Speed", speed);
        tag.putInt("Aim", aim);
        tag.putInt("Thickness", thickness);
        tag.putBoolean("Running", running);
        tag.putBoolean("Powered", powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = LaserMode.byId(tag.getInt("Mode"));
        color = tag.contains("Color") ? tag.getInt("Color") & 0xFFFFFF : 0x30FF60;
        beams = tag.contains("Beams") ? Mth.clamp(tag.getInt("Beams"), 1, MAX_BEAMS) : 7;
        range = tag.contains("Range") ? Mth.clamp(tag.getInt("Range"), MIN_RANGE, MAX_RANGE) : 24;
        speed = tag.contains("Speed") ? Mth.clamp(tag.getInt("Speed"), 0, 100) : 35;
        // Worlds from 1.1.x stored only "up or forward".
        aim = tag.contains("Aim") ? Mth.clamp(tag.getInt("Aim"), AIM_UP, AIM_ALL)
                : tag.contains("AimUp") && !tag.getBoolean("AimUp") ? AIM_FRONT : AIM_UP;
        thickness = tag.contains("Thickness") ? Mth.clamp(tag.getInt("Thickness"), 1, MAX_THICKNESS) : 3;
        running = tag.getBoolean("Running");
        powered = tag.getBoolean("Powered");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
