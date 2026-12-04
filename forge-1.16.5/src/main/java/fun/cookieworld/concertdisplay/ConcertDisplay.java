package fun.cookieworld.concertdisplay;

import fun.cookieworld.concertdisplay.registry.ModBlocks;
import fun.cookieworld.concertdisplay.registry.ModTileEntities;
import fun.cookieworld.concertdisplay.network.DisplayNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ConcertDisplay.MODID)
public class ConcertDisplay {
    public static final String MODID = "concertdisplay";
    public ConcertDisplay() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModBlocks.ITEMS.register(bus);
        ModTileEntities.TILE_ENTITIES.register(bus);
        DisplayNetwork.init();
    }
}
