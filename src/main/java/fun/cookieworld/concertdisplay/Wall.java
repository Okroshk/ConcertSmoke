package fun.cookieworld.concertdisplay;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;

/** A flat rectangle of screens facing the same way acts as one big screen. */
public final class Wall {
    public static final int MAX_WIDTH = 16;
    public static final int MAX_HEIGHT = 9;

    public final BlockPos origin; // bottom left as seen by the audience
    public final Direction right;
    public final int width;
    public final int height;

    private Wall(BlockPos origin, Direction right, int width, int height) {
        this.origin = origin;
        this.right = right;
        this.width = width;
        this.height = height;
    }

    private static boolean matches(IBlockReader world, BlockPos pos, Direction facing) {
        BlockState state = world.getBlockState(pos);
        return state.getBlock() instanceof ScreenBlock && state.getValue(HorizontalBlock.FACING) == facing;
    }

    /** The rectangle containing this block; an uneven shape falls back to the single block. */
    public static Wall find(IBlockReader world, BlockPos pos) {
        Direction facing = world.getBlockState(pos).getValue(HorizontalBlock.FACING);
        Direction right = facing.getCounterClockWise();
        Direction left = right.getOpposite();
        BlockPos origin = pos;
        for (int i = 1; i < MAX_WIDTH && matches(world, origin.relative(left), facing); i++) {
            origin = origin.relative(left);
        }
        for (int i = 1; i < MAX_HEIGHT && matches(world, origin.below(), facing); i++) {
            origin = origin.below();
        }
        int width = 1;
        while (width < MAX_WIDTH && matches(world, origin.relative(right, width), facing)) {
            width++;
        }
        int height = 1;
        while (height < MAX_HEIGHT && matches(world, origin.above(height), facing)) {
            height++;
        }
        Wall wall = new Wall(origin, right, width, height);
        for (BlockPos part : wall.positions()) {
            if (!matches(world, part, facing)) {
                return new Wall(pos, right, 1, 1);
            }
        }
        return wall.positions().contains(pos) ? wall : new Wall(pos, right, 1, 1);
    }

    public List<BlockPos> positions() {
        List<BlockPos> result = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                result.add(origin.relative(right, x).above(y));
            }
        }
        return result;
    }
}
