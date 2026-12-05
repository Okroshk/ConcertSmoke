package fun.cookieworld.concertdisplay;

import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

/** Client to server: new content for the whole wall. */
public class ScreenSettings {
    private final BlockPos pos;
    private final ScreenData data;

    public ScreenSettings(BlockPos pos, ScreenData data) {
        this.pos = pos;
        this.data = data;
    }

    static void encode(ScreenSettings message, PacketBuffer buf) {
        buf.writeBlockPos(message.pos);
        message.data.write(buf);
    }

    static ScreenSettings decode(PacketBuffer buf) {
        return new ScreenSettings(buf.readBlockPos(), ScreenData.read(buf));
    }

    static void handle(ScreenSettings message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player == null || !(player.containerMenu instanceof ScreenContainer)) {
                return;
            }
            ScreenContainer menu = (ScreenContainer) player.containerMenu;
            if (!menu.pos().equals(message.pos) || !menu.stillValid(player)) {
                return;
            }
            for (BlockPos part : Wall.find(player.level, message.pos).positions()) {
                TileEntity tile = player.level.getBlockEntity(part);
                if (tile instanceof ScreenTile) {
                    ((ScreenTile) tile).apply(message.data);
                }
            }
        });
        context.get().setPacketHandled(true);
    }
}
