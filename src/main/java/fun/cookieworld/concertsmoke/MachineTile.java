package fun.cookieworld.concertsmoke;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;

/** Shared running state, redstone control and client synchronization. */
public abstract class MachineTile extends TileEntity {
    protected boolean running = false;
    private boolean powered = false;

    protected MachineTile(TileEntityType<?> type) {
        super(type);
    }

    public boolean running() {
        return running;
    }

    public void setRunning(boolean value) {
        running = value;
        sync();
    }

    public void updatePower(boolean value) {
        if (value != powered) {
            powered = value;
            setRunning(value);
        }
    }

    protected void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putBoolean("Running", running);
        tag.putBoolean("Powered", powered);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        running = tag.getBoolean("Running");
        powered = tag.getBoolean("Powered");
    }

    @Override
    public CompoundNBT getUpdateTag() {
        return save(new CompoundNBT());
    }

    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(worldPosition, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket packet) {
        load(getBlockState(), packet.getTag());
    }
}
