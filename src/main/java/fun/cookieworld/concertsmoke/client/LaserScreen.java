package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.LaserMenu;
import fun.cookieworld.concertsmoke.LaserMode;
import fun.cookieworld.concertsmoke.LaserProjectorBlockEntity;
import fun.cookieworld.concertsmoke.LaserSettingsPayload;
import fun.cookieworld.concertsmoke.SettingsPayload;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class LaserScreen extends AbstractContainerScreen<LaserMenu> {
    private static final int[] PRESETS = {0xFFFFFF, 0xFF2020, 0x30FF60, 0x3080FF, 0xB040FF, 0xFF40B0, 0xFFC020, 0x20E8E8};

    private final Button[] modeButtons = new Button[LaserMode.values().length];
    private LaserMode mode = LaserMode.FAN;
    private int color = 0x30FF60;
    private int beams = 7;
    private int range = 24;
    private int speed = 35;
    private int aim = 0;
    private int thickness = 3;
    private boolean loaded = false;
    private boolean dirty = false;

    public LaserScreen(LaserMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 220;
        imageHeight = 214;
    }

    @Override
    protected void init() {
        super.init();
        if (!loaded && minecraft.level.getBlockEntity(menu.pos()) instanceof LaserProjectorBlockEntity laser) {
            mode = laser.mode();
            color = laser.color();
            beams = laser.beams();
            range = laser.range();
            speed = laser.speed();
            aim = laser.aim();
            thickness = laser.thickness();
            loaded = true;
        }
        int x = leftPos + 10;
        for (LaserMode value : LaserMode.values()) {
            modeButtons[value.ordinal()] = addRenderableWidget(Button.builder(
                            Component.translatable(value.translationKey()), button -> {
                                mode = value;
                                dirty = true;
                                updateModeButtons();
                            })
                    .bounds(x + value.ordinal() * 67, topPos + 20, 66, 20).build());
        }
        updateModeButtons();

        addSlider(42, 1, LaserProjectorBlockEntity.MAX_BEAMS, beams, v -> beams = v,
                v -> Component.translatable("gui.concertsmoke.laser.beams", v));
        addSlider(64, LaserProjectorBlockEntity.MIN_RANGE, LaserProjectorBlockEntity.MAX_RANGE, range, v -> range = v,
                v -> Component.translatable("gui.concertsmoke.laser.range", v));
        addSlider(86, 0, 100, speed, v -> speed = v,
                v -> Component.translatable("gui.concertsmoke.laser.speed", v));

        addSlider(108, 1, LaserProjectorBlockEntity.MAX_THICKNESS, thickness, v -> thickness = v,
                v -> Component.translatable("gui.concertsmoke.laser.thickness", v));
        addRenderableWidget(Button.builder(aimLabel(), button -> {
            aim = (aim + 1) % (LaserProjectorBlockEntity.AIM_ALL + 1);
            dirty = true;
            button.setMessage(aimLabel());
        }).bounds(x, topPos + 130, 200, 20).build());

        for (int i = 0; i < PRESETS.length; i++) {
            int preset = PRESETS[i];
            addRenderableWidget(Button.builder(Component.literal("\u25A0").withColor(preset), button -> {
                color = preset;
                dirty = true;
            }).bounds(x + i * 25, topPos + 154, 24, 20).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("gui.concertsmoke.start"),
                button -> send(SettingsPayload.START)).bounds(x, topPos + 186, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.concertsmoke.stop"),
                button -> send(SettingsPayload.STOP)).bounds(x + 102, topPos + 186, 98, 20).build());
    }

    private Component aimLabel() {
        return Component.translatable("gui.concertsmoke.laser.aim." + aim);
    }

    private void updateModeButtons() {
        for (LaserMode value : LaserMode.values()) {
            modeButtons[value.ordinal()].active = value != mode;
        }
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
        PacketDistributor.sendToServer(new LaserSettingsPayload(menu.pos(), mode.ordinal(), color, beams, range,
                speed, aim, thickness, action));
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
        graphics.fill(leftPos + 10, topPos + 177, leftPos + 210, topPos + 184, 0xFF000000 | color);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 7, 0xFFFFFF, false);
        Component state = Component.translatable(menu.running() ? "gui.concertsmoke.on" : "gui.concertsmoke.off");
        graphics.drawString(font, state, imageWidth - 10 - font.width(state), 7,
                menu.running() ? 0x55FF55 : 0xFF6666, false);
    }
}
