package fun.cookieworld.concertsmoke;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.IntArray;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class MachineContainer extends Container {
    private final BlockPos pos;
    private final World level;
    private final IIntArray status;

    protected MachineContainer(ContainerType<?> type, int id, PlayerInventory inventory, BlockPos pos) {
        super(type, id);
        this.pos = pos;
        this.level = inventory.player.level;
        TileEntity tile = level.getBlockEntity(pos);
        if (!level.isClientSide && tile instanceof MachineTile) {
            final MachineTile machine = (MachineTile) tile;
            status = new IIntArray() {
                @Override
                public int get(int index) {
                    if (index == 0) {
                        return machine.running() ? 1 : 0;
                    }
                    return machine instanceof SmokeMachineTile ? ((SmokeMachineTile) machine).remainingSeconds() : 0;
                }

                @Override
                public void set(int index, int value) {
                }

                @Override
                public int getCount() {
                    return 2;
                }
            };
        } else {
            status = new IntArray(2);
        }
        addDataSlots(status);
    }

    protected abstract Block block();

    public BlockPos pos() { return pos; }
    public boolean running() { return status.get(0) == 1; }
    public int remainingSeconds() { return status.get(1); }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return stillValid(IWorldPosCallable.create(level, pos), player, block());
    }
}
