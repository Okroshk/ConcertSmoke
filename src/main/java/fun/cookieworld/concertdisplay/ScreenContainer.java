package fun.cookieworld.concertdisplay;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ScreenContainer extends Container {
    private final BlockPos pos;
    private final World level;

    public ScreenContainer(int id, PlayerInventory inventory, BlockPos pos) {
        super(ConcertDisplay.SCREEN_CONTAINER.get(), id);
        this.pos = pos;
        this.level = inventory.player.level;
    }

    public BlockPos pos() {
        return pos;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return stillValid(IWorldPosCallable.create(level, pos), player, ConcertDisplay.LED_SCREEN.get());
    }
}
