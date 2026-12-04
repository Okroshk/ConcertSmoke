package fun.cookieworld.concertdisplay.registry;

import fun.cookieworld.concertdisplay.ConcertDisplay;
import fun.cookieworld.concertdisplay.tile.DisplayTileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModTileEntities {
    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, ConcertDisplay.MODID);
    public static final RegistryObject<TileEntityType<DisplayTileEntity>> DISPLAY = TILE_ENTITIES.register("led_display", () -> TileEntityType.Builder.create(DisplayTileEntity::new, ModBlocks.LED_DISPLAY.get()).build(null));
}
