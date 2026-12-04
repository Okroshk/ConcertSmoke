package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.SettingsPayload;
import fun.cookieworld.concertsmoke.SmokeMachineBlockEntity;
import fun.cookieworld.concertsmoke.SmokeMachineMenu;
import fun.cookieworld.concertsmoke.SmokeMode;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class SmokeMachineScreen extends AbstractContainerScreen<SmokeMachineMenu> {
    private static final int[] PRESETS = {0xFFFFFF, 0xFF3030, 0x30FF60, 0x3080FF, 0xB040FF, 0xFF40B0, 0xFFC020, 0x20E8E8};

    private final Button[] modeButtons = new Button[SmokeMode.values().length];
    private SmokeMode mode = SmokeMode.FLOOR_FOG;
    private int color = 0xFFFFFF;
    private int density = 60;
    private int duration = 0;
    private boolean loaded = false;
    private boolean dirty = false;

    public SmokeMachineScreen(SmokeMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 220;
        imageHeight = 214;
    }

    @Override
    protected void init() {
        super.init();
        if (!loaded && minecraft.level.getBlockEntity(menu.pos()) instanceof SmokeMachineBlockEntity machine) {
            mode = machine.mode();
            color = machine.color();
            density = machine.density();
            duration = machine.duration();
            loaded = true;
        }

        int x = leftPos + 10;
        for (SmokeMode value : SmokeMode.values()) {
            modeButtons[value.ordinal()] = addRenderableWidget(Button.builder(
                            Component.translatable(value.translationKey()), button -> {
                                mode = value;
                                dirty = true;
                                updateModeButtons();
                            })
                    .bounds(x + value.ordinal() * 67, topPos + 20, 66, 20).build());
        }
        updateModeButtons();

        addSlider(44, 1, 100, density, v -> density = v,
                v -> Component.translatable("gui.concertsmoke.density", v));
        addSlider(66, 0, SmokeMachineBlockEntity.MAX_DURATION_SECONDS / 5, duration / 5, v -> duration = v * 5,
                v -> v == 0 ? Component.translatable("gui.concertsmoke.duration.endless")
                        : Component.translatable("gui.concertsmoke.duration", v * 5));
        addColorSlider(88, 16, "gui.concertsmoke.red");
        addColorSlider(110, 8, "gui.concertsmoke.green");
        addColorSlider(132, 0, "gui.concertsmoke.blue");

        for (int i = 0; i < PRESETS.length; i++) {
            int preset = PRESETS[i];
            addRenderableWidget(Button.builder(
                            Component.literal("■").withColor(preset), button -> {
                                color = preset;
                                dirty = true;
                                rebuildWidgets();
                            })
                    .bounds(x + i * 25, topPos + 156, 24, 18).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("gui.concertsmoke.start"),
                button -> send(SettingsPayload.START)).bounds(x, topPos + 188, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.concertsmoke.stop"),
                button -> send(SettingsPayload.STOP)).bounds(x + 102, topPos + 188, 98, 20).build());
    }

    private void updateModeButtons() {
        for (SmokeMode value : SmokeMode.values()) {
            modeButtons[value.ordinal()].active = value != mode;
        }
    }

    private void addColorSlider(int y, int shift, String key) {
        addSlider(y, 0, 255, color >> shift & 255,
                v -> color = color & ~(255 << shift) | v << shift,
                v -> Component.translatable(key, v));
    }

    private void addSlider(int y, int min, int max, int initial, IntConsumer setter, IntFunction<Component> label) {
        addRenderableWidget(new AbstractSliderButton(leftPos + 10, topPos + y, 200, 20,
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

    private void send(int action) {
        PacketDistributor.sendToServer(new SettingsPayload(menu.pos(), mode.ordinal(), color, density, duration, action));
        dirty = false;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (dirty) {
            send(SettingsPayload.KEEP);
        }
    }

    @Override
    public void onClose() {
        if (dirty) {
            send(SettingsPayload.KEEP);
        }
        super.onClose();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        // Container screens do not forward drags to widgets, which sliders need.
        if (getFocused() != null && isDragging() && button == 0) {
            return getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF6A6A80);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xF0181820);
        // Preview of the chosen smoke color.
        graphics.fill(leftPos + 10, topPos + 177, leftPos + 210, topPos + 184, 0xFF000000 | color);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 7, 0xFFFFFF, false);
        Component state = !menu.running() ? Component.translatable("gui.concertsmoke.off")
                : menu.remainingSeconds() > 0 ? Component.translatable("gui.concertsmoke.on_timed", menu.remainingSeconds())
                : Component.translatable("gui.concertsmoke.on");
        graphics.drawString(font, state, imageWidth - 10 - font.width(state), 7,
                menu.running() ? 0x55FF55 : 0xFF6666, false);
    }
}
