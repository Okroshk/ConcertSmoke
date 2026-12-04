package fun.cookieworld.concertdisplay.tile;

import fun.cookieworld.concertdisplay.registry.ModTileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;

public class DisplayTileEntity extends TileEntity {
    private String displayText = "CONCERT";
    public DisplayTileEntity() { super(ModTileEntities.DISPLAY.get()); }
    public String getDisplayText() { return displayText; }
    public void setDisplayText(String text) {
        displayText = text == null ? "" : text.substring(0, Math.min(64, text.length()));
        markDirty();
        if (world != null) world.notifyBlockUpdate(pos, getBlockState(), getBlockState(), 3);
    }
    @Override public CompoundNBT write(CompoundNBT tag) {
        super.write(tag);
        tag.putString("DisplayText", displayText);
        return tag;
    }
    @Override public void read(BlockState state, CompoundNBT tag) {
        super.read(state, tag);
        displayText = tag.getString("DisplayText");
    }
    @Override public CompoundNBT getUpdateTag() { return write(new CompoundNBT()); }
    @Override public void handleUpdateTag(BlockState state, CompoundNBT tag) { read(state, tag); }
    @Override public SUpdateTileEntityPacket getUpdatePacket() { return new SUpdateTileEntityPacket(pos, 0, getUpdateTag()); }
    @Override public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket pkt) { handleUpdateTag(getBlockState(), pkt.getNbtCompound()); }
}
