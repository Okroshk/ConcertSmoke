package fun.cookieworld.concertdisplay.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fun.cookieworld.concertdisplay.ConcertDisplay;
import fun.cookieworld.concertdisplay.ScreenContainer;
import fun.cookieworld.concertdisplay.ScreenData;
import fun.cookieworld.concertdisplay.ScreenSettings;
import fun.cookieworld.concertdisplay.ScreenTile;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class ControlScreen extends ContainerScreen<ScreenContainer> {
    private static final int ACCENT = 0x00D2FF;
    private static final int[] COLORS = {0xFF2020, 0x2060FF, 0x20FF50, 0xFFFFFF, 0xA030FF, 0xFFDC20, 0xFF30B0};

    private ScreenData data = new ScreenData();
    private boolean loaded = false;
    private TextFieldWidget textField;
    private TextFieldWidget hexField;
    private int savedTicks = 0;

    public ControlScreen(ScreenContainer menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
        imageWidth = 300;
        imageHeight = 224;
    }

    private static ITextComponent tr(String key, Object... args) {
        return new TranslationTextComponent("gui.concertdisplay." + key, args);
    }

    @Override
    protected void init() {
        super.init();
        TileEntity tile = minecraft.level.getBlockEntity(menu.pos());
        if (!loaded && tile instanceof ScreenTile) {
            data = ((ScreenTile) tile).data().copy();
            loaded = true;
        }
        minecraft.keyboardHandler.setSendRepeatsToGui(true);

        textField = new TextFieldWidget(font, leftPos + 9, topPos + 84, 282, 16, tr("text"));
        textField.setMaxLength(ScreenData.MAX_TEXT);
        textField.setValue(data.text);
        textField.setResponder(value -> data.text = value);
        addWidget(textField);
        setInitialFocus(textField);

        for (int i = 0; i < COLORS.length; i++) {
            final int color = COLORS[i];
            addButton(new FlatButton(leftPos + 8 + i * 22, topPos + 116, 20, 16,
                    new StringTextComponent(""), color, () -> true, b -> {
                data.color = color;
                data.rainbow = false;
                hexField.setValue(String.format("%06X", color));
            }));
        }
        addButton(new FlatButton(leftPos + 164, topPos + 116, 40, 16, new StringTextComponent("RGB"), ACCENT,
                () -> data.rainbow, b -> data.rainbow = !data.rainbow));
        hexField = new TextFieldWidget(font, leftPos + 237, topPos + 116, 54, 16, tr("hex"));
        hexField.setMaxLength(6);
        hexField.setValue(String.format("%06X", data.color));
        hexField.setResponder(value -> {
            if (value.matches("[0-9a-fA-F]{6}")) {
                int parsed = Integer.parseInt(value, 16);
                if (parsed != data.color) {
                    data.color = parsed;
                    data.rainbow = false;
                }
            }
        });
        addWidget(hexField);

        addButton(new FlatButton(leftPos + 8, topPos + 138, 92, 20, fontLabel(), ACCENT, () -> false, b -> {
            data.font = (data.font + 1) % ScreenData.FONTS.length;
            b.setMessage(fontLabel());
        }));
        addSlider(104, 20, 100, data.size, "size", v -> data.size = v);
        addSlider(199, 10, 100, data.brightness, "brightness", v -> data.brightness = v);

        addButton(new FlatButton(leftPos + 8, topPos + 170, 140, 20, tr("start"), 0x46FF82, () -> data.running, b -> {
            data.running = true;
            send();
        }));
        addButton(new FlatButton(leftPos + 152, topPos + 170, 140, 20, tr("stop"), 0xFF505A, () -> !data.running, b -> {
            data.running = false;
            send();
        }));
        addButton(new FlatButton(leftPos + 8, topPos + 196, 140, 20, tr("save"), ACCENT, () -> false, b -> send()));
        addButton(new FlatButton(leftPos + 152, topPos + 196, 140, 20, tr("clear"), ACCENT, () -> false, b -> {
            textField.setValue("");
            data.text = "";
            send();
        }));
    }

    private ITextComponent fontLabel() {
        return tr("font." + ScreenData.FONTS[data.font]);
    }

    private void addSlider(int x, int min, int max, int initial, String key, IntConsumer setter) {
        addButton(new AbstractSlider(leftPos + x, topPos + 138, 93, 20, tr(key, initial),
                (double) (initial - min) / (max - min)) {
            private int current() {
                return min + (int) Math.round(value * (max - min));
            }

            @Override
            protected void updateMessage() {
                setMessage(tr(key, current()));
            }

            @Override
            protected void applyValue() {
                setter.accept(current());
            }
        });
    }

    private void send() {
        ConcertDisplay.CHANNEL.sendToServer(new ScreenSettings(menu.pos(), data));
        savedTicks = 30;
    }

    @Override
    public void tick() {
        super.tick();
        textField.tick();
        hexField.tick();
        if (savedTicks > 0) {
            savedTicks--;
        }
    }

    @Override
    public void removed() {
        super.removed();
        minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        // While typing, the inventory key must not close the window. Escape still does.
        if (key != 256 && getFocused() instanceof TextFieldWidget && ((TextFieldWidget) getFocused()).isFocused()) {
            if (key == 257 || key == 335) {
                send();
                return true;
            }
            ((TextFieldWidget) getFocused()).keyPressed(key, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean result = super.mouseClicked(mouseX, mouseY, button);
        textField.setFocus(getFocused() == textField);
        hexField.setFocus(getFocused() == hexField);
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
        textField.render(matrices, mouseX, mouseY, partialTick);
        hexField.render(matrices, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(MatrixStack matrices, float partialTick, int mouseX, int mouseY) {
        fill(matrices, leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF343748);
        fill(matrices, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xF612131A);
        renderPreview(matrices, leftPos + 8, topPos + 18, 284, 54);
    }

    private void renderPreview(MatrixStack matrices, int x, int y, int w, int h) {
        fill(matrices, x, y, x + w, y + h, 0xFF050508);
        if (data.text.isEmpty()) {
            return;
        }
        LedFont led = LedFont.get(data.font);
        String[] lines = LedFont.lines(data.text);
        float dot = Math.min((w - 6F) / led.widest(lines), (h - 2F) / (lines.length * LedFont.ROWS)) * data.size / 100F;
        float top = y + (h - lines.length * LedFont.ROWS * dot) / 2F;
        double time = minecraft.level.getGameTime() % 24000L;
        float bright = data.brightness / 100F;
        for (int i = 0; i < lines.length; i++) {
            matrices.pushPose();
            matrices.translate(x + (w - led.width(lines[i]) * dot) / 2F, top + i * LedFont.ROWS * dot, 0);
            matrices.scale(dot / 4F, dot / 4F, 1F);
            led.forEachRun(lines[i], (rx, ry, length) -> {
                int color = data.rainbow ? ScreenRenderer.rainbow(time, rx) : data.color;
                int argb = 0xFF000000 | (int) ((color >> 16 & 255) * bright) << 16
                        | (int) ((color >> 8 & 255) * bright) << 8 | (int) ((color & 255) * bright);
                fill(matrices, rx * 4, ry * 4, (rx + length) * 4, ry * 4 + 4, argb);
            });
            matrices.popPose();
        }
    }

    @Override
    protected void renderLabels(MatrixStack matrices, int mouseX, int mouseY) {
        font.draw(matrices, "CONCERT DISPLAY", 8, 6, ACCENT);
        ITextComponent state = tr(savedTicks > 0 ? "sent" : data.running ? "on" : "off");
        font.draw(matrices, state, imageWidth - 8 - font.width(state), 6, data.running ? 0x46FF82 : 0xFF505A);
        font.draw(matrices, tr("text_hint", textField.getValue().length(), ScreenData.MAX_TEXT), 8, 74, 0x8A90AA);
        font.draw(matrices, tr("color"), 8, 105, 0x8A90AA);
        font.draw(matrices, "#", 228, 120, 0x8A90AA);
    }
}
