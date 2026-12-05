package fun.cookieworld.concertdisplay.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fun.cookieworld.concertdisplay.ScreenData;
import fun.cookieworld.concertdisplay.ScreenTile;
import fun.cookieworld.concertdisplay.Wall;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;

/** Draws the glowing dots on the front of the wall. The bottom left block draws for all of them. */
public class ScreenRenderer extends TileEntityRenderer<ScreenTile> {
    public ScreenRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(ScreenTile tile, float partialTick, MatrixStack matrices, IRenderTypeBuffer buffers,
                       int light, int overlay) {
        ScreenData data = tile.data();
        if (tile.getLevel() == null || !data.running || data.text.isEmpty()
                || !tile.getBlockState().hasProperty(HorizontalBlock.FACING)) {
            return;
        }
        Wall wall = Wall.find(tile.getLevel(), tile.getBlockPos());
        if (!wall.origin.equals(tile.getBlockPos())) {
            return;
        }
        LedFont font = LedFont.get(data.font);
        String[] lines = LedFont.lines(data.text);
        float dot = Math.min((wall.width - 0.1F) / font.widest(lines), (wall.height - 0.08F) / (lines.length * LedFont.ROWS))
                * data.size / 100F;
        float centerX = (wall.width - 1) / 2F;
        float centerY = (wall.height - 1) / 2F;
        float top = centerY + lines.length * LedFont.ROWS * dot / 2F;
        double time = tile.getLevel().getGameTime() % 24000L + partialTick;
        float bright = data.brightness / 100F;

        matrices.pushPose();
        matrices.translate(0.5, 0.5, 0.5);
        Direction facing = tile.getBlockState().getValue(HorizontalBlock.FACING);
        matrices.mulPose(Vector3f.YP.rotationDegrees(-facing.toYRot()));
        IVertexBuilder out = buffers.getBuffer(RenderType.lightning());
        Matrix4f matrix = matrices.last().pose();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            float left = centerX - font.width(line) * dot / 2F;
            float lineTop = top - i * LedFont.ROWS * dot;
            font.forEachRun(line, (x, y, length) -> {
                float x0 = left + x * dot;
                float x1 = x0 + length * dot;
                float y1 = lineTop - y * dot;
                float y0 = y1 - dot;
                int color = data.rainbow ? rainbow(time, x) : data.color;
                int r = (int) ((color >> 16 & 255) * bright);
                int g = (int) ((color >> 8 & 255) * bright);
                int b = (int) ((color & 255) * bright);
                // Soft halo behind, then one separate square per LED.
                quad(out, matrix, x0 - dot * 0.8F, y0 - dot * 0.8F, x1 + dot * 0.8F, y1 + dot * 0.8F, 0.503F, r, g, b, 28);
                for (int k = 0; k < length; k++) {
                    float dx = x0 + k * dot;
                    quad(out, matrix, dx + dot * 0.08F, y0 + dot * 0.08F, dx + dot * 0.92F, y1 - dot * 0.08F,
                            0.506F, r, g, b, 255);
                }
            });
        }
        matrices.popPose();
    }

    static int rainbow(double time, int x) {
        double hue = (time * 0.01 + x * 0.006) % 1.0;
        return MathHelper.hsvToRgb((float) hue, 1F, 1F);
    }

    private static void quad(IVertexBuilder out, Matrix4f m, float x0, float y0, float x1, float y1, float z,
                             int r, int g, int b, int a) {
        out.vertex(m, x0, y0, z).color(r, g, b, a).endVertex();
        out.vertex(m, x1, y0, z).color(r, g, b, a).endVertex();
        out.vertex(m, x1, y1, z).color(r, g, b, a).endVertex();
        out.vertex(m, x0, y1, z).color(r, g, b, a).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(ScreenTile tile) {
        return true;
    }
}
