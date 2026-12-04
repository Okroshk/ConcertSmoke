package fun.cookieworld.concertsmoke;

import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

public class LaserSettings {
    private final BlockPos pos;
    private final int mode, color, beams, range, speed, action;
    private final int aim, thickness;

    public LaserSettings(BlockPos pos, int mode, int color, int beams, int range, int speed, int aim, int thickness, int action) {
        this.pos = pos;
        this.mode = mode;
        this.color = color;
        this.beams = beams;
        this.range = range;
        this.speed = speed;
        this.aim = aim;
        this.thickness = thickness;
        this.action = action;
    }

    static void encode(LaserSettings m, PacketBuffer buf) {
        buf.writeBlockPos(m.pos);
        buf.writeVarInt(m.mode);
        buf.writeInt(m.color);
        buf.writeVarInt(m.beams);
        buf.writeVarInt(m.range);
        buf.writeVarInt(m.speed);
        buf.writeVarInt(m.aim);
        buf.writeVarInt(m.thickness);
        buf.writeVarInt(m.action);
    }

    static LaserSettings decode(PacketBuffer buf) {
        return new LaserSettings(buf.readBlockPos(), buf.readVarInt(), buf.readInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    static void handle(LaserSettings m, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player == null || !(player.containerMenu instanceof LaserContainer)) {
                return;
            }
            LaserContainer menu = (LaserContainer) player.containerMenu;
            if (!menu.pos().equals(m.pos) || !menu.stillValid(player)) {
                return;
            }
            TileEntity tile = player.level.getBlockEntity(m.pos);
            if (tile instanceof LaserTile) {
                LaserTile laser = (LaserTile) tile;
                laser.apply(LaserMode.byId(m.mode), m.color, m.beams, m.range, m.speed, m.aim, m.thickness);
                if (m.action != SmokeSettings.KEEP) {
                    laser.setRunning(m.action == SmokeSettings.START);
                }
            }
        });
        context.get().setPacketHandled(true);
    }
}
