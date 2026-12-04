package fun.cookieworld.concertsmoke;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.math.BlockPos;

public class LaserContainer extends MachineContainer {
    public LaserContainer(int id, PlayerInventory inventory, BlockPos pos) {
        super(ConcertSmoke.LASER_CONTAINER.get(), id, inventory, pos);
    }

    @Override
    protected Block block() {
        return ConcertSmoke.LASER_PROJECTOR.get();
    }
}
