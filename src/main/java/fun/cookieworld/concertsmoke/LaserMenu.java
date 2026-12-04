package fun.cookieworld.concertsmoke;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LaserMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final Level level;
    private final DataSlot running;

    public LaserMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(ConcertSmoke.LASER_PROJECTOR_MENU.get(), containerId);
        this.pos = pos;
        this.level = inventory.player.level();
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LaserProjectorBlockEntity laser) {
            running = new DataSlot() {
                @Override
                public int get() {
                    return laser.running() ? 1 : 0;
                }

                @Override
                public void set(int value) {
                }
            };
        } else {
            running = DataSlot.standalone();
        }
        addDataSlot(running);
    }

    public BlockPos pos() { return pos; }
    public boolean running() { return running.get() == 1; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, pos), player, ConcertSmoke.LASER_PROJECTOR.get());
    }
}
