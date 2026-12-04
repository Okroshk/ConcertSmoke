package fun.cookieworld.concertdisplay.network;

import fun.cookieworld.concertdisplay.tile.DisplayTileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;
import java.util.function.Supplier;

public class SetDisplayTextPacket {
    private final BlockPos pos;
    private final String text;
    public SetDisplayTextPacket(BlockPos pos, String text) { this.pos = pos; this.text = text; }
    public static void encode(SetDisplayTextPacket msg, PacketBuffer buf) { buf.writeBlockPos(msg.pos); buf.writeString(msg.text, 64); }
    public static SetDisplayTextPacket decode(PacketBuffer buf) { return new SetDisplayTextPacket(buf.readBlockPos(), buf.readString(64)); }
    public static void handle(SetDisplayTextPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraft.entity.player.ServerPlayerEntity player = ctx.get().getSender();
            if (player != null && player.world.isBlockLoaded(msg.pos) && player.getDistanceSq(msg.pos.getX()+0.5, msg.pos.getY()+0.5, msg.pos.getZ()+0.5) < 64.0) {
                if (player.world.getTileEntity(msg.pos) instanceof DisplayTileEntity) ((DisplayTileEntity) player.world.getTileEntity(msg.pos)).setDisplayText(msg.text);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
