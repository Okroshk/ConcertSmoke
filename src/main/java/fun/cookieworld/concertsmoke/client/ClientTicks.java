package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.ConcertSmoke;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ConcertSmoke.MOD_ID, value = Dist.CLIENT)
public final class ClientTicks {
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            SmokeEmitter.cleanUp();
        }
    }
}
