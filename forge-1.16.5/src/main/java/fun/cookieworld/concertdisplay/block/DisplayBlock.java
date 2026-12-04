package fun.cookieworld.concertdisplay.block;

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
import javax.annotation.Nullable;

public class DisplayBlock extends Block {
    public DisplayBlock(Properties properties) { super(properties); }
    @Override public boolean hasTileEntity(BlockState state) { return true; }
    @Nullable @Override public TileEntity createTileEntity(BlockState state, net.minecraft.world.IBlockReader world) { return ModTileEntities.DISPLAY.get().create(); }
    @Override public ActionResultType onBlockActivated(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (!world.isRemote && world.getTileEntity(pos) instanceof DisplayTileEntity) {
            DisplayTileEntity tile = (DisplayTileEntity) world.getTileEntity(pos);
            player.sendMessage(new net.minecraft.util.text.StringTextComponent("Откройте редактирование дисплея через предмет настройки в следующем обновлении."), player.getUniqueID());
        }
        return ActionResultType.SUCCESS;
    }
}
