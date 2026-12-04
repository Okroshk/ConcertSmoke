package fun.cookieworld.concertsmoke;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LaserSettingsPayload(BlockPos pos, int mode, int color, int beams, int range, int speed,
                                   int aim, int thickness, int action) implements CustomPacketPayload {
    public static final Type<LaserSettingsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ConcertSmoke.MOD_ID, "laser_settings"));

    public static final StreamCodec<FriendlyByteBuf, LaserSettingsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos);
                buf.writeVarInt(p.mode);
                buf.writeInt(p.color);
                buf.writeVarInt(p.beams);
                buf.writeVarInt(p.range);
                buf.writeVarInt(p.speed);
                buf.writeVarInt(p.aim);
                buf.writeVarInt(p.thickness);
                buf.writeVarInt(p.action);
            },
            buf -> new LaserSettingsPayload(buf.readBlockPos(), buf.readVarInt(), buf.readInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

    @Override
    public Type<LaserSettingsPayload> type() {
        return TYPE;
    }

    public static void handle(LaserSettingsPayload payload, IPayloadContext context) {
        if (context.player().containerMenu instanceof LaserMenu menu
                && menu.pos().equals(payload.pos)
                && menu.stillValid(context.player())
                && context.player().level().getBlockEntity(payload.pos) instanceof LaserProjectorBlockEntity laser) {
            laser.apply(LaserMode.byId(payload.mode), payload.color, payload.beams, payload.range,
                    payload.speed, payload.aim, payload.thickness);
            if (payload.action == SettingsPayload.START) {
                laser.setRunning(true);
            } else if (payload.action == SettingsPayload.STOP) {
                laser.setRunning(false);
            }
        }
    }
}
