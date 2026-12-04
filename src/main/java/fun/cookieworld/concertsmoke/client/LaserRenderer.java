package fun.cookieworld.concertsmoke.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fun.cookieworld.concertsmoke.LaserMode;
import fun.cookieworld.concertsmoke.LaserTile;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class LaserRenderer extends TileEntityRenderer<LaserTile> {
    public LaserRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    static void updateLengths(LaserTile laser) {
        World level = laser.getLevel();
        if (level == null || !laser.running() || Minecraft.getInstance().player == null) {
            return;
        }
        Vector3d start = Vector3d.atLowerCornerOf(laser.getBlockPos()).add(origin(laser));
        for (int i = 0; i < laser.beams(); i++) {
            Vector3d end = start.add(direction(laser, i, time(level, 0F)).scale(laser.range()));
            RayTraceResult hit = level.clip(new RayTraceContext(start, end, RayTraceContext.BlockMode.VISUAL,
                    RayTraceContext.FluidMode.NONE, Minecraft.getInstance().player));
            laser.beamLengths[i] = (float) hit.getLocation().distanceTo(start);
        }
    }

    private static double time(World level, float partialTick) {
        return level.getGameTime() % 240000L + partialTick;
    }

    private static Direction facing(LaserTile laser) {
        return laser.getBlockState().hasProperty(HorizontalBlock.FACING)
                ? laser.getBlockState().getValue(HorizontalBlock.FACING) : Direction.NORTH;
    }

    private static Vector3d origin(LaserTile laser) {
        Direction facing = facing(laser);
        return laser.aimUp() ? new Vector3d(0.5, 1.02, 0.5)
                : new Vector3d(0.5 + facing.getStepX() * 0.52, 0.5, 0.5 + facing.getStepZ() * 0.52);
    }

    private static Vector3d direction(LaserTile laser, int index, double time) {
        Direction facing = facing(laser);
        Direction side = facing.getClockWise();
        Vector3d front = new Vector3d(facing.getStepX(), 0, facing.getStepZ());
        Vector3d forward = laser.aimUp() ? new Vector3d(0, 1, 0) : front;
        Vector3d up = laser.aimUp() ? front : new Vector3d(0, 1, 0);
        Vector3d right = new Vector3d(side.getStepX(), 0, side.getStepZ());
        double t = time * laser.speed() * 0.0015;
        int count = laser.beams();
        if (laser.mode() == LaserMode.FAN) {
            double spread = count == 1 ? 0 : (index / (double) (count - 1) - 0.5) * 1.6;
            double angle = spread + 0.5 * Math.sin(t);
            return forward.scale(Math.cos(angle)).add(right.scale(Math.sin(angle)));
        }
        if (laser.mode() == LaserMode.CONE) {
            double phi = t + index * Math.PI * 2 / count;
            Vector3d ring = right.scale(Math.cos(phi)).add(up.scale(Math.sin(phi)));
            return forward.scale(Math.cos(0.45)).add(ring.scale(Math.sin(0.45)));
        }
        return forward.add(right.scale(Math.sin(t * 0.9 + index * 2.4)))
                .add(up.scale(0.55 * Math.sin(t * 1.3 + index * 1.7))).normalize();
    }

    @Override
    public void render(LaserTile laser, float partialTick, MatrixStack matrices, IRenderTypeBuffer buffers,
                       int light, int overlay) {
        World level = laser.getLevel();
        if (level == null || !laser.running()) {
            return;
        }
        double time = time(level, partialTick);
        IVertexBuilder consumer = buffers.getBuffer(RenderType.lightning());
        Matrix4f matrix = matrices.last().pose();
        Vector3d start = origin(laser);

        for (int i = 0; i < laser.beams(); i++) {
            float length = laser.beamLengths[i] < 0 ? laser.range() : laser.beamLengths[i];
            Vector3d dir = direction(laser, i, time);
            Vector3d end = start.add(dir.scale(length));
            int color = laser.color();
            if (laser.mode() == LaserMode.SHOW) {
                color = MathHelper.hsvToRgb((float) ((time * 0.008 + i / (double) laser.beams()) % 1.0), 1F, 1F);
            }
            Vector3d helper = Math.abs(dir.y) < 0.9 ? new Vector3d(0, 1, 0) : new Vector3d(1, 0, 0);
            Vector3d a = dir.cross(helper).normalize();
            Vector3d b = dir.cross(a).normalize();
            ribbon(consumer, matrix, start, end, a.scale(0.07), color, 60);
            ribbon(consumer, matrix, start, end, b.scale(0.07), color, 60);
            ribbon(consumer, matrix, start, end, a.scale(0.022), color, 220);
            ribbon(consumer, matrix, start, end, b.scale(0.022), color, 220);
        }
    }

    private static void ribbon(IVertexBuilder consumer, Matrix4f matrix, Vector3d start, Vector3d end, Vector3d half,
                               int color, int alpha) {
        Vector3d p1 = start.add(half);
        Vector3d p2 = start.subtract(half);
        Vector3d p3 = end.subtract(half);
        Vector3d p4 = end.add(half);
        for (Vector3d p : new Vector3d[] {p1, p2, p3, p4, p4, p3, p2, p1}) {
            consumer.vertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                    .color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha)
                    .endVertex();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(LaserTile laser) {
        return true;
    }
}
