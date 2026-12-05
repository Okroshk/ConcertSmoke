package fun.cookieworld.concertdisplay;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

public class ScreenBlock extends HorizontalBlock {
    public ScreenBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new ScreenTile();
    }

    /** A block added to an existing wall takes over the wall's text and settings. */
    @Override
    public void setPlacedBy(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (world.isClientSide) {
            return;
        }
        TileEntity own = world.getBlockEntity(pos);
        if (!(own instanceof ScreenTile)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        for (Direction side : new Direction[] {facing.getClockWise(), facing.getCounterClockWise(), Direction.DOWN, Direction.UP}) {
            BlockPos other = pos.relative(side);
            BlockState neighbour = world.getBlockState(other);
            TileEntity tile = world.getBlockEntity(other);
            if (tile instanceof ScreenTile && neighbour.getValue(FACING) == facing) {
                ((ScreenTile) own).apply(((ScreenTile) tile).data());
                return;
            }
        }
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand,
                                BlockRayTraceResult hit) {
        // Holding another screen means the player is building the wall.
        if (player.getItemInHand(hand).getItem() == ConcertDisplay.LED_SCREEN_ITEM.get()) {
            return ActionResultType.PASS;
        }
        if (player instanceof ServerPlayerEntity && world.getBlockEntity(pos) instanceof ScreenTile) {
            NetworkHooks.openGui((ServerPlayerEntity) player, new SimpleNamedContainerProvider(
                    (id, inventory, p) -> new ScreenContainer(id, inventory, pos),
                    new TranslationTextComponent("block.concertdisplay.led_screen")), pos);
        }
        return ActionResultType.SUCCESS;
    }
}
