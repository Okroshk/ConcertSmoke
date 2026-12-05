package fun.cookieworld.concertdisplay.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;

/** Flat dark button of the control desk. */
class FlatButton extends Button {
    private final int accent;
    private final BooleanSupplier selected;

    FlatButton(int x, int y, int w, int h, ITextComponent text, int accent, BooleanSupplier selected, IPressable action) {
        super(x, y, w, h, text, action);
        this.accent = accent;
        this.selected = selected;
    }

    @Override
    public void renderButton(MatrixStack matrices, int mouseX, int mouseY, float partialTick) {
        boolean on = selected.getAsBoolean();
        fill(matrices, x, y, x + width, y + height, on || isHovered() ? 0xFF000000 | accent : 0xFF3A3E55);
        fill(matrices, x + 1, y + 1, x + width - 1, y + height - 1, on ? 0xFF000000 | accent : 0xFF222431);
        drawCenteredString(matrices, Minecraft.getInstance().font, getMessage(), x + width / 2, y + (height - 8) / 2,
                on ? 0x000000 : 0xE6E8F2);
    }
}
