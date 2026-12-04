package fun.cookieworld.concertsmoke;

import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

public class SmokeSettings {
    public static final int KEEP = 0;
    public static final int START = 1;
    public static final int STOP = 2;

    private final BlockPos pos;
    private final int mode, color, density, duration, action;

    public SmokeSettings(BlockPos pos, int mode, int color, int density, int duration, int action) {
        this.pos = pos;
        this.mode = mode;
        this.color = color;
        this.density = density;
        this.duration = duration;
        this.action = action;
    }

    static void encode(SmokeSettings m, PacketBuffer buf) {
        buf.writeBlockPos(m.pos);
        buf.writeVarInt(m.mode);
        buf.writeInt(m.color);
        buf.writeVarInt(m.density);
        buf.writeVarInt(m.duration);
        buf.writeVarInt(m.action);
    }

    static SmokeSettings decode(PacketBuffer buf) {
        return new SmokeSettings(buf.readBlockPos(), buf.readVarInt(), buf.readInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    static void handle(SmokeSettings m, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player == null || !(player.containerMenu instanceof SmokeContainer)) {
                return;
            }
            SmokeContainer menu = (SmokeContainer) player.containerMenu;
            if (!menu.pos().equals(m.pos) || !menu.stillValid(player)) {
                return;
            }
            TileEntity tile = player.level.getBlockEntity(m.pos);
            if (tile instanceof SmokeMachineTile) {
                SmokeMachineTile machine = (SmokeMachineTile) tile;
                machine.apply(SmokeMode.byId(m.mode), m.color, m.density, m.duration);
                if (m.action != KEEP) {
                    machine.setRunning(m.action == START);
                }
            }
        });
        context.get().setPacketHandled(true);
    }
}
