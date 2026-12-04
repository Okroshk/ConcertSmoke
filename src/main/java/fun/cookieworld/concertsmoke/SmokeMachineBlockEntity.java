package fun.cookieworld.concertsmoke;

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

public class SmokeMachineBlockEntity extends BlockEntity implements RedstoneControlled {
    public static final int MAX_DURATION_SECONDS = 600;
    /** Replaced by the client entry point; does nothing on a dedicated server. */
    public static Consumer<SmokeMachineBlockEntity> clientTicker = machine -> {};

    private SmokeMode mode = SmokeMode.FLOOR_FOG;
    private int color = 0xFFFFFF;
    private int density = 60;
    private int duration = 0; // seconds, 0 = until stopped
    private int remaining = 0; // ticks
    private boolean running = false;
    private boolean powered = false;
    /** Client-side animation clock, not saved. */
    public int emitterAge = 0;

    public SmokeMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ConcertSmoke.SMOKE_MACHINE_ENTITY.get(), pos, state);
    }

    public SmokeMode mode() { return mode; }
    public int color() { return color; }
    public int density() { return density; }
    public int duration() { return duration; }
    public boolean running() { return running; }
    public int remainingSeconds() { return (remaining + 19) / 20; }

    public void apply(SmokeMode newMode, int newColor, int newDensity, int newDuration) {
        int clamped = Mth.clamp(newDuration, 0, MAX_DURATION_SECONDS);
        if (clamped != duration) {
            duration = clamped;
            remaining = running ? clamped * 20 : 0;
        }
        mode = newMode;
        color = newColor & 0xFFFFFF;
        density = Mth.clamp(newDensity, 1, 100);
        sync();
    }

    public void setRunning(boolean value) {
        running = value;
        remaining = value ? duration * 20 : 0;
        sync();
    }

    @Override
    public void updatePower(boolean value) {
        if (value != powered) {
            powered = value;
            setRunning(value);
        }
    }

    public void serverTick() {
        if (running && duration > 0) {
            if (--remaining <= 0) {
                setRunning(false);
            } else {
                setChanged();
            }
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
        tag.putInt("Density", density);
        tag.putInt("Duration", duration);
        tag.putInt("Remaining", remaining);
        tag.putBoolean("Running", running);
        tag.putBoolean("Powered", powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = SmokeMode.byId(tag.getInt("Mode"));
        color = tag.contains("Color") ? tag.getInt("Color") & 0xFFFFFF : 0xFFFFFF;
        density = tag.contains("Density") ? Mth.clamp(tag.getInt("Density"), 1, 100) : 60;
        duration = Mth.clamp(tag.getInt("Duration"), 0, MAX_DURATION_SECONDS);
        remaining = Math.max(0, tag.getInt("Remaining"));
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
