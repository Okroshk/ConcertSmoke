package fun.cookieworld.concertsmoke;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.math.BlockPos;

public class SmokeContainer extends MachineContainer {
    public SmokeContainer(int id, PlayerInventory inventory, BlockPos pos) {
        super(ConcertSmoke.SMOKE_CONTAINER.get(), id, inventory, pos);
    }

    @Override
    protected Block block() {
        return ConcertSmoke.SMOKE_MACHINE.get();
    }
}
