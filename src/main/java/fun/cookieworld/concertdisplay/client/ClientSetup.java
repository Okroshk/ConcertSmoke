package fun.cookieworld.concertdisplay.client;

import fun.cookieworld.concertdisplay.ConcertDisplay;
import net.minecraft.client.gui.ScreenManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ConcertDisplay.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        ClientRegistry.bindTileEntityRenderer(ConcertDisplay.SCREEN_TILE.get(), ScreenRenderer::new);
        event.enqueueWork(() -> ScreenManager.register(ConcertDisplay.SCREEN_CONTAINER.get(), ControlScreen::new));
    }
}
