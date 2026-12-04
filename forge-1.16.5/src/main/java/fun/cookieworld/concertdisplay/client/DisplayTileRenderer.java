package fun.cookieworld.concertdisplay.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fun.cookieworld.concertdisplay.tile.DisplayTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.math.vector.Vector3f;

public class DisplayTileRenderer extends TileEntityRenderer<DisplayTileEntity> {
    public DisplayTileRenderer(TileEntityRendererDispatcher dispatcher) { super(dispatcher); }
    @Override public void render(DisplayTileEntity tile, float partialTicks, MatrixStack matrix, IRenderTypeBuffer buffers, int light, int overlay) {
        String text = tile.getDisplayText();
        if (text == null || text.isEmpty()) return;
        matrix.push();
        matrix.translate(0.5D, 0.5D, 0.501D);
        matrix.rotate(Vector3f.YP.rotationDegrees(180));
        matrix.scale(-0.0125F, -0.0125F, 0.0125F);
        int width = Minecraft.getInstance().fontRenderer.getStringWidth(text);
        Minecraft.getInstance().fontRenderer.renderString(text, -width / 2.0F, -4.0F, 0xFFFFFF, false, matrix.getLast().getMatrix(), buffers, false, 0, light);
        matrix.pop();
    }
}
