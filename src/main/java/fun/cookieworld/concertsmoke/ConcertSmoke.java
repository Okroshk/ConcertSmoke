package fun.cookieworld.concertsmoke;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ConcertSmoke.MOD_ID)
public class ConcertSmoke {
    public static final String MOD_ID = "concertsmoke";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, MOD_ID);

    public static final DeferredBlock<SmokeMachineBlock> SMOKE_MACHINE = BLOCKS.registerBlock(
            "smoke_machine", SmokeMachineBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL));

    public static final DeferredItem<BlockItem> SMOKE_MACHINE_ITEM = ITEMS.registerSimpleBlockItem(SMOKE_MACHINE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmokeMachineBlockEntity>> SMOKE_MACHINE_ENTITY =
            BLOCK_ENTITIES.register("smoke_machine",
                    () -> new BlockEntityType<>(SmokeMachineBlockEntity::new, SMOKE_MACHINE.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<SmokeMachineMenu>> SMOKE_MACHINE_MENU =
            MENUS.register("smoke_machine",
                    () -> IMenuTypeExtension.create((id, inventory, buf) -> new SmokeMachineMenu(id, inventory, buf.readBlockPos())));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SMOKE_PUFF =
            PARTICLES.register("smoke_puff", () -> new SimpleParticleType(false));

    public static final DeferredBlock<LaserProjectorBlock> LASER_PROJECTOR = BLOCKS.registerBlock(
            "laser_projector", LaserProjectorBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL));

    public static final DeferredItem<BlockItem> LASER_PROJECTOR_ITEM = ITEMS.registerSimpleBlockItem(LASER_PROJECTOR);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaserProjectorBlockEntity>> LASER_PROJECTOR_ENTITY =
            BLOCK_ENTITIES.register("laser_projector",
                    () -> new BlockEntityType<>(LaserProjectorBlockEntity::new, LASER_PROJECTOR.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<LaserMenu>> LASER_PROJECTOR_MENU =
            MENUS.register("laser_projector",
                    () -> IMenuTypeExtension.create((id, inventory, buf) -> new LaserMenu(id, inventory, buf.readBlockPos())));

    public ConcertSmoke(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        PARTICLES.register(modBus);
        modBus.addListener(this::addCreativeItems);
        modBus.addListener(this::registerPayloads);
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(SMOKE_MACHINE_ITEM.get());
            event.accept(LASER_PROJECTOR_ITEM.get());
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playToServer(SettingsPayload.TYPE, SettingsPayload.STREAM_CODEC, SettingsPayload::handle);
        registrar.playToServer(LaserSettingsPayload.TYPE, LaserSettingsPayload.STREAM_CODEC, LaserSettingsPayload::handle);
    }
}
