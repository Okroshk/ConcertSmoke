package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.ConcertSmoke;
import fun.cookieworld.concertsmoke.SmokeContainer;
import fun.cookieworld.concertsmoke.SmokeMachineTile;
import fun.cookieworld.concertsmoke.SmokeMode;
import fun.cookieworld.concertsmoke.SmokeSettings;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class SmokeScreen extends MachineScreen<SmokeContainer> {
    private final Button[] modeButtons = new Button[SmokeMode.values().length];
    private SmokeMode mode = SmokeMode.FLOOR_FOG;
    private int color = 0xFFFFFF;
    private int density = 60;
    private int duration = 0;
    private boolean loaded = false;

    public SmokeScreen(SmokeContainer menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        TileEntity tile = minecraft.level.getBlockEntity(menu.pos());
        if (!loaded && tile instanceof SmokeMachineTile) {
            SmokeMachineTile machine = (SmokeMachineTile) tile;
            mode = machine.mode();
            color = machine.color();
            density = machine.density();
            duration = machine.duration();
            loaded = true;
        }
        for (SmokeMode value : SmokeMode.values()) {
            modeButtons[value.ordinal()] = addButton(new Button(leftPos + 10 + value.ordinal() * 67, topPos + 20, 66, 20,
                    new TranslationTextComponent(value.translationKey()), button -> {
                mode = value;
                dirty = true;
                updateModeButtons();
            }));
        }
        updateModeButtons();
        addSlider(44, 1, 100, density, v -> density = v,
                v -> new TranslationTextComponent("gui.concertsmoke.density", v));
        addSlider(66, 0, SmokeMachineTile.MAX_DURATION_SECONDS / 5, duration / 5, v -> duration = v * 5,
                v -> v == 0 ? new TranslationTextComponent("gui.concertsmoke.duration.endless")
                        : new TranslationTextComponent("gui.concertsmoke.duration", v * 5));
        addColorSlider(88, 16, "gui.concertsmoke.red");
        addColorSlider(110, 8, "gui.concertsmoke.green");
        addColorSlider(132, 0, "gui.concertsmoke.blue");
        addPresets(156, preset -> {
            color = preset;
            // Rebuild so the color sliders show the preset.
            this.init(minecraft, width, height);
        });
        addStartStop();
    }

    private void addColorSlider(int y, int shift, String key) {
        addSlider(y, 0, 255, color >> shift & 255, v -> color = color & ~(255 << shift) | v << shift,
                v -> new TranslationTextComponent(key, v));
    }

    private void updateModeButtons() {
        for (SmokeMode value : SmokeMode.values()) {
            modeButtons[value.ordinal()].active = value != mode;
        }
    }

    @Override
    protected void send(int action) {
        ConcertSmoke.CHANNEL.sendToServer(new SmokeSettings(menu.pos(), mode.ordinal(), color, density, duration, action));
        dirty = false;
    }

    @Override
    protected int color() {
        return color;
    }

    @Override
    protected int previewY() {
        return 177;
    }
}
