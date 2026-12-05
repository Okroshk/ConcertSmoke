package fun.cookieworld.concertdisplay;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(ConcertDisplay.MOD_ID)
public class ConcertDisplay {
    public static final String MOD_ID = "concertdisplay";
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<TileEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, MOD_ID);
    private static final DeferredRegister<ContainerType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.CONTAINERS, MOD_ID);

    public static final RegistryObject<Block> LED_SCREEN = BLOCKS.register("led_screen", () -> new ScreenBlock(
            AbstractBlock.Properties.of(Material.METAL).strength(2.0F).requiresCorrectToolForDrops()
                    .harvestTool(ToolType.PICKAXE).sound(SoundType.METAL)));
    public static final RegistryObject<Item> LED_SCREEN_ITEM = ITEMS.register("led_screen",
            () -> new BlockItem(LED_SCREEN.get(), new Item.Properties().tab(ItemGroup.TAB_REDSTONE)));
    public static final RegistryObject<TileEntityType<ScreenTile>> SCREEN_TILE = TILES.register("led_screen",
            () -> TileEntityType.Builder.of(ScreenTile::new, LED_SCREEN.get()).build(null));
    public static final RegistryObject<ContainerType<ScreenContainer>> SCREEN_CONTAINER = CONTAINERS.register("led_screen",
            () -> IForgeContainerType.create((id, inventory, buf) -> new ScreenContainer(id, inventory, buf.readBlockPos())));

    public ConcertDisplay() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        CONTAINERS.register(bus);
        CHANNEL.registerMessage(0, ScreenSettings.class, ScreenSettings::encode, ScreenSettings::decode, ScreenSettings::handle);
    }
}
