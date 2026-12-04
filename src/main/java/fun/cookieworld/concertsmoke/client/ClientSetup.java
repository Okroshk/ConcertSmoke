package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.ConcertSmoke;
import fun.cookieworld.concertsmoke.LaserTile;
import fun.cookieworld.concertsmoke.SmokeMachineTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ConcertSmoke.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        SmokeMachineTile.clientTicker = SmokeEmitter::tick;
        LaserTile.clientTicker = LaserRenderer::updateLengths;
        ClientRegistry.bindTileEntityRenderer(ConcertSmoke.LASER_TILE.get(), LaserRenderer::new);
        event.enqueueWork(() -> {
            ScreenManager.register(ConcertSmoke.SMOKE_CONTAINER.get(), SmokeScreen::new);
            ScreenManager.register(ConcertSmoke.LASER_CONTAINER.get(), LaserScreen::new);
        });
    }

    @SubscribeEvent
    public static void particles(ParticleFactoryRegisterEvent event) {
        Minecraft.getInstance().particleEngine.register(ConcertSmoke.SMOKE_PUFF.get(), SmokeEmitter::createFactory);
    }
}
