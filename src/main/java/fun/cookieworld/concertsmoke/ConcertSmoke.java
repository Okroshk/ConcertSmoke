package fun.cookieworld.concertsmoke;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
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

@Mod(ConcertSmoke.MOD_ID)
public class ConcertSmoke {
    public static final String MOD_ID = "concertsmoke";
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<TileEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, MOD_ID);
    private static final DeferredRegister<ContainerType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.CONTAINERS, MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MOD_ID);

    private static AbstractBlock.Properties metal() {
        return AbstractBlock.Properties.of(Material.METAL).strength(2.0F).requiresCorrectToolForDrops()
                .harvestTool(ToolType.PICKAXE).sound(SoundType.METAL);
    }

    public static final RegistryObject<Block> SMOKE_MACHINE =
            BLOCKS.register("smoke_machine", () -> new SmokeMachineBlock(metal()));
    public static final RegistryObject<Block> LASER_PROJECTOR =
            BLOCKS.register("laser_projector", () -> new LaserProjectorBlock(metal()));

    public static final RegistryObject<Item> SMOKE_MACHINE_ITEM = ITEMS.register("smoke_machine",
            () -> new BlockItem(SMOKE_MACHINE.get(), new Item.Properties().tab(ItemGroup.TAB_REDSTONE)));
    public static final RegistryObject<Item> LASER_PROJECTOR_ITEM = ITEMS.register("laser_projector",
            () -> new BlockItem(LASER_PROJECTOR.get(), new Item.Properties().tab(ItemGroup.TAB_REDSTONE)));

    public static final RegistryObject<TileEntityType<SmokeMachineTile>> SMOKE_TILE = TILES.register("smoke_machine",
            () -> TileEntityType.Builder.of(SmokeMachineTile::new, SMOKE_MACHINE.get()).build(null));
    public static final RegistryObject<TileEntityType<LaserTile>> LASER_TILE = TILES.register("laser_projector",
            () -> TileEntityType.Builder.of(LaserTile::new, LASER_PROJECTOR.get()).build(null));

    public static final RegistryObject<ContainerType<SmokeContainer>> SMOKE_CONTAINER = CONTAINERS.register("smoke_machine",
            () -> IForgeContainerType.create((id, inventory, buf) -> new SmokeContainer(id, inventory, buf.readBlockPos())));
    public static final RegistryObject<ContainerType<LaserContainer>> LASER_CONTAINER = CONTAINERS.register("laser_projector",
            () -> IForgeContainerType.create((id, inventory, buf) -> new LaserContainer(id, inventory, buf.readBlockPos())));

    public static final RegistryObject<BasicParticleType> SMOKE_PUFF =
            PARTICLES.register("smoke_puff", () -> new BasicParticleType(false));

    public ConcertSmoke() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        CONTAINERS.register(bus);
        PARTICLES.register(bus);
        CHANNEL.registerMessage(0, SmokeSettings.class, SmokeSettings::encode, SmokeSettings::decode, SmokeSettings::handle);
        CHANNEL.registerMessage(1, LaserSettings.class, LaserSettings::encode, LaserSettings::decode, LaserSettings::handle);
    }
}
