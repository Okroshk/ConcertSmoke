package fun.cookieworld.concertsmoke.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fun.cookieworld.concertsmoke.LaserProjectorBlock;
import fun.cookieworld.concertsmoke.LaserProjectorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix4f;

/** Draws glowing beams with additive blending. Beams are decorative and harmless. */
public class LaserRenderer implements BlockEntityRenderer<LaserProjectorBlockEntity> {

    /** Once per tick: shorten each beam where it hits a block. */
    static void updateLengths(LaserProjectorBlockEntity laser) {
        Level level = laser.getLevel();
        if (level == null || !laser.running()) {
            return;
        }
        Vec3 origin = origin(laser);
        Vec3 start = Vec3.atLowerCornerOf(laser.getBlockPos()).add(origin);
        for (int i = 0; i < laser.beams(); i++) {
            Vec3 end = start.add(direction(laser, i, time(level, 0F)).scale(laser.range()));
            HitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.VISUAL,
                    ClipContext.Fluid.NONE, CollisionContext.empty()));
            laser.beamLengths[i] = (float) hit.getLocation().distanceTo(start);
        }
    }

    private static double time(Level level, float partialTick) {
        return level.getGameTime() % 240000L + partialTick;
    }

    private static Direction facing(LaserProjectorBlockEntity laser) {
        return laser.getBlockState().getOptionalValue(LaserProjectorBlock.FACING).orElse(Direction.NORTH);
    }

    /** Beam start relative to the block corner, just outside the block. */
    private static Vec3 origin(LaserProjectorBlockEntity laser) {
        Direction facing = facing(laser);
        return laser.aimUp() ? new Vec3(0.5, 1.02, 0.5)
                : new Vec3(0.5 + facing.getStepX() * 0.52, 0.5, 0.5 + facing.getStepZ() * 0.52);
    }

    private static Vec3 direction(LaserProjectorBlockEntity laser, int index, double time) {
        Direction facing = facing(laser);
        Direction side = facing.getClockWise();
        Vec3 front = new Vec3(facing.getStepX(), 0, facing.getStepZ());
        Vec3 forward = laser.aimUp() ? new Vec3(0, 1, 0) : front;
        Vec3 up = laser.aimUp() ? front : new Vec3(0, 1, 0);
        Vec3 right = new Vec3(side.getStepX(), 0, side.getStepZ());
        double t = time * laser.speed() * 0.0015;
        int count = laser.beams();
        return switch (laser.mode()) {
            case FAN -> {
                double spread = count == 1 ? 0 : (index / (double) (count - 1) - 0.5) * 1.6;
                double angle = spread + 0.5 * Math.sin(t);
                yield forward.scale(Math.cos(angle)).add(right.scale(Math.sin(angle)));
            }
            case CONE -> {
                double phi = t + index * Math.PI * 2 / count;
                Vec3 ring = right.scale(Math.cos(phi)).add(up.scale(Math.sin(phi)));
                yield forward.scale(Math.cos(0.45)).add(ring.scale(Math.sin(0.45)));
            }
            case SHOW -> forward
                    .add(right.scale(Math.sin(t * 0.9 + index * 2.4)))
                    .add(up.scale(0.55 * Math.sin(t * 1.3 + index * 1.7)))
                    .normalize();
        };
    }

    @Override
    public void render(LaserProjectorBlockEntity laser, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Level level = laser.getLevel();
        if (level == null || !laser.running()) {
            return;
        }
        double time = time(level, partialTick);
        VertexConsumer consumer = buffers.getBuffer(RenderType.lightning());
        Matrix4f matrix = poseStack.last().pose();
        Vec3 start = origin(laser);

        for (int i = 0; i < laser.beams(); i++) {
            float length = laser.beamLengths[i] < 0 ? laser.range() : laser.beamLengths[i];
            Vec3 dir = direction(laser, i, time);
            Vec3 end = start.add(dir.scale(length));
            int color = laser.color();
            if (laser.mode() == fun.cookieworld.concertsmoke.LaserMode.SHOW) {
                float hue = (float) ((time * 0.008 + i / (double) laser.beams()) % 1.0);
                color = Mth.hsvToRgb(hue, 1F, 1F);
            }
            Vec3 helper = Math.abs(dir.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
            Vec3 a = dir.cross(helper).normalize();
            Vec3 b = dir.cross(a).normalize();
            // Wide faint halo and a thin bright core, each as two crossed ribbons.
            ribbon(consumer, matrix, start, end, a.scale(0.07), color, 60);
            ribbon(consumer, matrix, start, end, b.scale(0.07), color, 60);
            ribbon(consumer, matrix, start, end, a.scale(0.022), color, 220);
            ribbon(consumer, matrix, start, end, b.scale(0.022), color, 220);
        }
    }

    private static void ribbon(VertexConsumer consumer, Matrix4f matrix, Vec3 start, Vec3 end, Vec3 half,
                               int color, int alpha) {
        Vec3 p1 = start.add(half);
        Vec3 p2 = start.subtract(half);
        Vec3 p3 = end.subtract(half);
        Vec3 p4 = end.add(half);
        // Both windings, so the ribbon is visible from either side.
        for (Vec3 p : new Vec3[] {p1, p2, p3, p4, p4, p3, p2, p1}) {
            consumer.addVertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                    .setColor(color >> 16 & 255, color >> 8 & 255, color & 255, alpha);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(LaserProjectorBlockEntity laser) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(LaserProjectorBlockEntity laser) {
        BlockPos pos = laser.getBlockPos();
        return new AABB(pos).inflate(laser.range() + 1);
    }
}
