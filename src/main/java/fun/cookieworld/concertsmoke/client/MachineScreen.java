package fun.cookieworld.concertsmoke.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fun.cookieworld.concertsmoke.MachineContainer;
import fun.cookieworld.concertsmoke.SmokeSettings;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.Color;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TranslationTextComponent;

/** Common layout and behaviour of both menus. */
public abstract class MachineScreen<T extends MachineContainer> extends ContainerScreen<T> {
    protected static final int[] PRESETS = {0xFFFFFF, 0xFF2020, 0x30FF60, 0x3080FF, 0xB040FF, 0xFF40B0, 0xFFC020, 0x20E8E8};
    protected boolean dirty = false;

    protected MachineScreen(T menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
        imageWidth = 220;
        imageHeight = 214;
    }

    protected abstract void send(int action);

    protected abstract int color();

    protected abstract int previewY();

    protected void addStartStop() {
        addButton(new Button(leftPos + 10, topPos + 188, 98, 20, new TranslationTextComponent("gui.concertsmoke.start"),
                button -> send(SmokeSettings.START)));
        addButton(new Button(leftPos + 112, topPos + 188, 98, 20, new TranslationTextComponent("gui.concertsmoke.stop"),
                button -> send(SmokeSettings.STOP)));
    }

    protected void addPresets(int y, IntConsumer setter) {
        for (int i = 0; i < PRESETS.length; i++) {
            final int preset = PRESETS[i];
            ITextComponent label = new StringTextComponent("■")
                    .setStyle(Style.EMPTY.withColor(Color.fromRgb(preset)));
            addButton(new Button(leftPos + 10 + i * 25, topPos + y, 24, 18, label, button -> {
                setter.accept(preset);
                dirty = true;
            }));
        }
    }

    protected void addSlider(int y, int min, int max, int initial, IntConsumer setter, IntFunction<ITextComponent> label) {
        addButton(new AbstractSlider(leftPos + 10, topPos + y, 200, 20,
                label.apply(initial), (double) (initial - min) / (max - min)) {
            private int current() {
                return min + (int) Math.round(value * (max - min));
            }

            @Override
            protected void updateMessage() {
                setMessage(label.apply(current()));
            }

            @Override
            protected void applyValue() {
                setter.accept(current());
                dirty = true;
            }
        });
    }

    private void flush() {
        if (dirty) {
            send(SmokeSettings.KEEP);
        }
    }

    @Override
    public void tick() {
        super.tick();
        flush();
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean result = super.mouseReleased(mouseX, mouseY, button);
        flush();
        return result;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (getFocused() != null && isDragging() && button == 0) {
            return getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float partialTick) {
        renderBackground(matrices);
        super.render(matrices, mouseX, mouseY, partialTick);
        renderTooltip(matrices, mouseX, mouseY);
    }

    @Override
    protected void renderBg(MatrixStack matrices, float partialTick, int mouseX, int mouseY) {
        fill(matrices, leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF6A6A80);
        fill(matrices, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xF0181820);
        fill(matrices, leftPos + 10, topPos + previewY(), leftPos + 210, topPos + previewY() + 7, 0xFF000000 | color());
    }

    @Override
    protected void renderLabels(MatrixStack matrices, int mouseX, int mouseY) {
        font.draw(matrices, title, 10, 7, 0xFFFFFF);
        ITextComponent state = !menu.running() ? new TranslationTextComponent("gui.concertsmoke.off")
                : menu.remainingSeconds() > 0
                ? new TranslationTextComponent("gui.concertsmoke.on_timed", menu.remainingSeconds())
                : new TranslationTextComponent("gui.concertsmoke.on");
        font.draw(matrices, state, imageWidth - 10 - font.width(state), 7, menu.running() ? 0x55FF55 : 0xFF6666);
    }
}
