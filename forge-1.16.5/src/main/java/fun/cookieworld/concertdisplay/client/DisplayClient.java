package fun.cookieworld.concertdisplay.client;

import fun.cookieworld.concertdisplay.ConcertDisplay;
import fun.cookieworld.concertdisplay.registry.ModTileEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ConcertDisplay.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DisplayClient {
    private DisplayClient() {}
    @SubscribeEvent public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ClientRegistry.bindTileEntityRenderer(ModTileEntities.DISPLAY.get(), DisplayTileRenderer::new));
    }
}
