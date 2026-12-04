package fun.cookieworld.concertdisplay.network;

import fun.cookieworld.concertdisplay.ConcertDisplay;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public final class DisplayNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ConcertDisplay.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int id = 0;
    private DisplayNetwork() {}
    public static void init() { CHANNEL.registerMessage(id++, SetDisplayTextPacket.class, SetDisplayTextPacket::encode, SetDisplayTextPacket::decode, SetDisplayTextPacket::handle); }
}
