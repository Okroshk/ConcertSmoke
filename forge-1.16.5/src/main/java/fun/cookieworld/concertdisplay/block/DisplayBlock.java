package fun.cookieworld.concertdisplay.block;

import fun.cookieworld.concertdisplay.client.ClientDisplayOpener;
import fun.cookieworld.concertdisplay.registry.ModTileEntities;
import fun.cookieworld.concertdisplay.tile.DisplayTileEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import javax.annotation.Nullable;

public class DisplayBlock extends Block {
    public DisplayBlock(Properties properties) { super(properties); }
    @Override public boolean hasTileEntity(BlockState state) { return true; }
    @Nullable @Override public TileEntity createTileEntity(BlockState state, net.minecraft.world.IBlockReader world) { return ModTileEntities.DISPLAY.get().create(); }
    @Override public ActionResultType onBlockActivated(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (hand != Hand.MAIN_HAND) return ActionResultType.SUCCESS;
        if (world.isRemote) {
            TileEntity raw = world.getTileEntity(pos);
            if (raw instanceof DisplayTileEntity) {
                DisplayTileEntity tile = (DisplayTileEntity) raw;
                DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> () -> ClientDisplayOpener.open(pos, tile.getDisplayText()));
            }
        }
        return ActionResultType.SUCCESS;
    }
}
