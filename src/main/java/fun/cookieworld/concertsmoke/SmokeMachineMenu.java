package fun.cookieworld.concertsmoke;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SmokeMachineMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final Level level;
    private final ContainerData status;

    public SmokeMachineMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(ConcertSmoke.SMOKE_MACHINE_MENU.get(), containerId);
        this.pos = pos;
        this.level = inventory.player.level();
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SmokeMachineBlockEntity machine) {
            status = new ContainerData() {
                @Override
                public int get(int index) {
                    return index == 0 ? (machine.running() ? 1 : 0) : machine.remainingSeconds();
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
            status = new SimpleContainerData(2);
        }
        addDataSlots(status);
    }

    public BlockPos pos() { return pos; }
    public boolean running() { return status.get(0) == 1; }
    public int remainingSeconds() { return status.get(1); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, pos), player, ConcertSmoke.SMOKE_MACHINE.get());
    }
}
