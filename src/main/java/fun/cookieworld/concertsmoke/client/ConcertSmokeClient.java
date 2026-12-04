package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.ConcertSmoke;
import fun.cookieworld.concertsmoke.LaserProjectorBlockEntity;
import fun.cookieworld.concertsmoke.SmokeMachineBlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ConcertSmoke.MOD_ID, dist = Dist.CLIENT)
public class ConcertSmokeClient {
    public ConcertSmokeClient(IEventBus modBus) {
        modBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(ConcertSmoke.SMOKE_MACHINE_MENU.get(), SmokeMachineScreen::new));
        modBus.addListener((RegisterParticleProvidersEvent event) ->
                event.registerSpriteSet(ConcertSmoke.SMOKE_PUFF.get(), SmokeEmitter::createProvider));
        modBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(ConcertSmoke.LASER_PROJECTOR_MENU.get(), LaserScreen::new));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(ConcertSmoke.LASER_PROJECTOR_ENTITY.get(), context -> new LaserRenderer()));
        LaserProjectorBlockEntity.clientTicker = LaserRenderer::updateLengths;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> SmokeEmitter.cleanUp());
        SmokeMachineBlockEntity.clientTicker = SmokeEmitter::tick;
    }
}
