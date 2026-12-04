package fun.cookieworld.concertsmoke;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server: new settings and an optional start/stop command. */
public record SettingsPayload(BlockPos pos, int mode, int color, int density, int duration, int action)
        implements CustomPacketPayload {
    public static final int KEEP = 0;
    public static final int START = 1;
    public static final int STOP = 2;

    public static final Type<SettingsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ConcertSmoke.MOD_ID, "settings"));

    public static final StreamCodec<FriendlyByteBuf, SettingsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos);
                buf.writeVarInt(p.mode);
                buf.writeInt(p.color);
                buf.writeVarInt(p.density);
                buf.writeVarInt(p.duration);
                buf.writeVarInt(p.action);
            },
            buf -> new SettingsPayload(buf.readBlockPos(), buf.readVarInt(), buf.readInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

    @Override
    public Type<SettingsPayload> type() {
        return TYPE;
    }

    public static void handle(SettingsPayload payload, IPayloadContext context) {
        // Only accept changes for the machine whose menu this player has open and can still reach.
        if (context.player().containerMenu instanceof SmokeMachineMenu menu
                && menu.pos().equals(payload.pos)
                && menu.stillValid(context.player())
                && context.player().level().getBlockEntity(payload.pos) instanceof SmokeMachineBlockEntity machine) {
            machine.apply(SmokeMode.byId(payload.mode), payload.color, payload.density, payload.duration);
            if (payload.action == START) {
                machine.setRunning(true);
            } else if (payload.action == STOP) {
                machine.setRunning(false);
            }
        }
    }
}
